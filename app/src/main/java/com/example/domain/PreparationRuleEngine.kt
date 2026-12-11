package com.example.domain

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

/**
 * Deterministic, unit-testable clinical preparation rule engine.
 * Never uses AI to generate or alter medical instructions.
 */
object PreparationRuleEngine {

    private const val HOUR_MS = 3_600_000L
    private const val MINUTE_MS = 60_000L
    private const val DAY_MS = 24 * HOUR_MS

    private val BLOOD_THINNER_KEYWORDS = listOf(
        "warfarin", "clopidogrel", "apixaban", "rivaroxaban", "dabigatran", "heparin", "blood thinner"
    )

    fun formatDateTime(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val sdf = SimpleDateFormat("h:mm a 'on' d MMM", Locale.ENGLISH)
        sdf.timeZone = timeZone
        return sdf.format(Date(epochMs))
    }

    fun formatDateOnly(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val sdf = SimpleDateFormat("EEE, d MMM", Locale.ENGLISH)
        sdf.timeZone = timeZone
        return sdf.format(Date(epochMs))
    }

    fun formatTimeOnly(epochMs: Long, timeZone: TimeZone = TimeZone.getDefault()): String {
        val sdf = SimpleDateFormat("h:mm a", Locale.ENGLISH)
        sdf.timeZone = timeZone
        return sdf.format(Date(epochMs))
    }

    fun phaseForOffsetMs(appointmentEpochMs: Long, dueEpochMs: Long): TimelinePhase {
        val hoursBefore = (appointmentEpochMs - dueEpochMs).toDouble() / HOUR_MS.toDouble()
        return when {
            hoursBefore > 36.0 -> TimelinePhase.SEVEN_DAYS_BEFORE
            hoursBefore > 12.0 -> TimelinePhase.ONE_DAY_BEFORE
            hoursBefore > 1.0 -> TimelinePhase.MORNING_OF
            else -> TimelinePhase.AT_HOSPITAL
        }
    }

    fun generatePlan(
        appointment: Appointment,
        rule: ProcedureRule,
        nowEpochMs: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): PatientPreparationPlan {
        val apptMs = appointment.appointmentEpochMs
        val completedSet = appointment.completedItemIds.toSet()
        val items = mutableListOf<ChecklistItem>()

        // 1. Fasting Window Items
        val stopFoodMs = apptMs - rule.fastingNoFoodHours * HOUR_MS
        val stopWaterMs = apptMs - rule.fastingWaterUntilHours * HOUR_MS
        val hasFasting = rule.fastingNoFoodHours > 0

        val fastingInfo = FastingWindowInfo(
            hasFasting = hasFasting,
            stopFoodEpochMs = stopFoodMs,
            stopWaterEpochMs = stopWaterMs,
            formattedStopFood = if (hasFasting) formatDateTime(stopFoodMs, timeZone) else "No fasting required",
            formattedStopWater = if (rule.fastingWaterUntilHours > 0) formatDateTime(stopWaterMs, timeZone) else "Allowed until check-in",
            fastingNote = rule.fastingNote
        )

        if (hasFasting) {
            val foodId = "fasting_food_${rule.procedureCode}"
            items.add(
                ChecklistItem(
                    id = foodId,
                    title = "Stop eating solid food by ${formatTimeOnly(stopFoodMs, timeZone)}",
                    detail = "No solid food, milk, or heavy drinks after ${formatDateTime(stopFoodMs, timeZone)} (${rule.fastingNoFoodHours}h before procedure). ${rule.fastingNote}".trim(),
                    category = ChecklistCategory.FASTING,
                    phase = phaseForOffsetMs(apptMs, stopFoodMs),
                    dueEpochMs = stopFoodMs,
                    formattedDueTime = formatDateTime(stopFoodMs, timeZone),
                    completed = foodId in completedSet
                )
            )
            if (rule.fastingWaterUntilHours > 0) {
                val waterId = "fasting_water_${rule.procedureCode}"
                items.add(
                    ChecklistItem(
                        id = waterId,
                        title = "Stop drinking water by ${formatTimeOnly(stopWaterMs, timeZone)}",
                        detail = "Plain clear water is allowed until ${formatDateTime(stopWaterMs, timeZone)} (${rule.fastingWaterUntilHours}h before procedure). After that, keep your stomach completely empty.",
                        category = ChecklistCategory.FASTING,
                        phase = TimelinePhase.MORNING_OF,
                        dueEpochMs = stopWaterMs,
                        formattedDueTime = formatDateTime(stopWaterMs, timeZone),
                        completed = waterId in completedSet
                    )
                )
            }
        }

        // 2. Pre-visit Labs & Tests (conditional on patient conditions or ALL)
        val normalizedConditions = appointment.conditions.map { it.trim().lowercase(Locale.ENGLISH) }
        val normalizedMeds = appointment.medications.map { it.trim().lowercase(Locale.ENGLISH) }

        rule.parsedLabs().forEachIndexed { idx, lab ->
            val filter = lab.conditionFilter.trim().lowercase(Locale.ENGLISH)
            val applies = filter.isEmpty() ||
                filter == "all" ||
                normalizedConditions.any { it.contains(filter) || filter.contains(it) } ||
                (filter.contains("kidney") && appointment.patientAge >= 60)

            if (applies) {
                val dueMs = apptMs - lab.deadlineDaysBefore * DAY_MS
                val itemId = "lab_${rule.procedureCode}_$idx"
                val uploaded = appointment.uploadedFileForItem(itemId)
                items.add(
                    ChecklistItem(
                        id = itemId,
                        title = "Complete ${lab.labName}",
                        detail = "${lab.details} Complete at least ${lab.deadlineDaysBefore} day(s) before your visit (by ${formatDateOnly(dueMs, timeZone)}) and upload your report.",
                        category = ChecklistCategory.LABS,
                        phase = if (lab.deadlineDaysBefore >= 2) TimelinePhase.SEVEN_DAYS_BEFORE else TimelinePhase.ONE_DAY_BEFORE,
                        dueEpochMs = dueMs,
                        formattedDueTime = "By ${formatDateOnly(dueMs, timeZone)}",
                        requiresUpload = true,
                        highRisk = filter.contains("kidney") || lab.labName.contains("creatinine", ignoreCase = true) || lab.labName.contains("inr", ignoreCase = true),
                        completed = itemId in completedSet || uploaded != null,
                        uploadedFileName = uploaded
                    )
                )
            }
        }

        // 3. Conditional Medication Adjustments (ALWAYS marked requiresDoctorConfirmation = true)
        rule.parsedMedicationRules().forEachIndexed { idx, medRule ->
            val trigger = medRule.triggerMedOrCondition.trim().lowercase(Locale.ENGLISH)
            val matchesMed = normalizedMeds.any { it.contains(trigger) || trigger.contains(it) }
            val matchesCond = normalizedConditions.any { it.contains(trigger) || trigger.contains(it) }

            if (trigger.isNotEmpty() && (matchesMed || matchesCond)) {
                val dueMs = if (medRule.daysBefore == 0) {
                    apptMs - 4 * HOUR_MS
                } else {
                    apptMs - medRule.daysBefore * DAY_MS
                }
                val itemId = "med_${rule.procedureCode}_$idx"
                val phase = when {
                    medRule.daysBefore >= 2 -> TimelinePhase.SEVEN_DAYS_BEFORE
                    medRule.daysBefore == 1 -> TimelinePhase.ONE_DAY_BEFORE
                    else -> TimelinePhase.MORNING_OF
                }
                val timingLabel = when (medRule.daysBefore) {
                    0 -> "Morning of ${formatDateOnly(apptMs, timeZone)}"
                    1 -> "1 day before (${formatDateOnly(dueMs, timeZone)})"
                    else -> "${medRule.daysBefore} days before (${formatDateOnly(dueMs, timeZone)})"
                }
                items.add(
                    ChecklistItem(
                        id = itemId,
                        title = "${medRule.triggerMedOrCondition}: ${medRule.actionSummary}",
                        detail = "Personalized for your medication profile (${medRule.triggerMedOrCondition}). Target timing: $timingLabel. Confirm exact dosing or hold schedule with ${appointment.doctorName}.",
                        category = ChecklistCategory.MEDICATION,
                        phase = phase,
                        dueEpochMs = dueMs,
                        formattedDueTime = timingLabel,
                        requiresDoctorConfirmation = true,
                        highRisk = medRule.highRisk || BLOOD_THINNER_KEYWORDS.any { trigger.contains(it) },
                        completed = itemId in completedSet
                    )
                )
            }
        }

        // 4. Safety Profile Alerts (Pregnancy, Allergies, Mobility)
        if (appointment.parsedPregnantStatus() == PregnantStatus.YES) {
            val pregId = "safety_pregnancy_${rule.procedureCode}"
            val dueMs = apptMs - 2 * DAY_MS
            items.add(
                ChecklistItem(
                    id = pregId,
                    title = "Notify radiology/procedure team of pregnancy",
                    detail = "Call ${appointment.department} before your appointment so ${appointment.doctorName} can confirm safe imaging or sedation protocols during pregnancy.",
                    category = ChecklistCategory.MEDICATION,
                    phase = TimelinePhase.SEVEN_DAYS_BEFORE,
                    dueEpochMs = dueMs,
                    formattedDueTime = "Before ${formatDateOnly(dueMs, timeZone)}",
                    requiresDoctorConfirmation = true,
                    highRisk = true,
                    completed = pregId in completedSet
                )
            )
        }

        val allergyClean = appointment.allergies.trim()
        if (allergyClean.isNotEmpty() && !allergyClean.equals("none", ignoreCase = true)) {
            val allergyId = "safety_allergy_${rule.procedureCode}"
            val dueMs = apptMs - DAY_MS
            items.add(
                ChecklistItem(
                    id = allergyId,
                    title = "Confirm allergy alert ($allergyClean) with care team",
                    detail = "Your profile lists allergy: $allergyClean. Verify pre-medication or alternative dye/latex-free supplies with ${appointment.doctorName}.",
                    category = ChecklistCategory.MEDICATION,
                    phase = TimelinePhase.ONE_DAY_BEFORE,
                    dueEpochMs = dueMs,
                    formattedDueTime = "By ${formatDateOnly(dueMs, timeZone)}",
                    requiresDoctorConfirmation = true,
                    highRisk = allergyClean.contains("contrast", ignoreCase = true) || allergyClean.contains("iodine", ignoreCase = true),
                    completed = allergyId in completedSet
                )
            )
        }

        // 5. Required Documents
        rule.requiredDocuments.forEachIndexed { idx, docName ->
            val itemId = "doc_${rule.procedureCode}_$idx"
            val dueMs = apptMs - 16 * HOUR_MS
            val needsUpload = docName.contains("ID", ignoreCase = true) ||
                docName.contains("report", ignoreCase = true) ||
                docName.contains("insurance", ignoreCase = true) ||
                docName.contains("referral", ignoreCase = true)
            val uploaded = appointment.uploadedFileForItem(itemId)
            items.add(
                ChecklistItem(
                    id = itemId,
                    title = "Prepare: $docName",
                    detail = "Keep your $docName ready in your visit folder (or upload a copy ahead of time for faster check-in at ${appointment.department}).",
                    category = ChecklistCategory.DOCUMENTS,
                    phase = TimelinePhase.ONE_DAY_BEFORE,
                    dueEpochMs = dueMs,
                    formattedDueTime = "Pack by ${formatDateOnly(dueMs, timeZone)}",
                    requiresUpload = needsUpload,
                    completed = itemId in completedSet || uploaded != null,
                    uploadedFileName = uploaded
                )
            )
        }

        // 6. Arrival & Logistics
        val arrivalMs = apptMs - rule.arriveEarlyMinutes * MINUTE_MS
        val arriveId = "log_arrive_${rule.procedureCode}"
        items.add(
            ChecklistItem(
                id = arriveId,
                title = "Arrive by ${formatTimeOnly(arrivalMs, timeZone)} (${rule.arriveEarlyMinutes} min early)",
                detail = "Check in at ${appointment.department} reception with ${appointment.doctorName}'s team by ${formatDateTime(arrivalMs, timeZone)}.",
                category = ChecklistCategory.LOGISTICS,
                phase = TimelinePhase.AT_HOSPITAL,
                dueEpochMs = arrivalMs,
                formattedDueTime = formatDateTime(arrivalMs, timeZone),
                completed = arriveId in completedSet
            )
        )

        if (rule.escortRequired) {
            val escortId = "log_escort_${rule.procedureCode}"
            items.add(
                ChecklistItem(
                    id = escortId,
                    title = "Arrange an adult escort for discharge",
                    detail = "Sedation or eye drops are used for ${rule.procedureName}. You cannot drive yourself home; bring a family member or caregiver.",
                    category = ChecklistCategory.LOGISTICS,
                    phase = TimelinePhase.ONE_DAY_BEFORE,
                    dueEpochMs = apptMs - DAY_MS,
                    formattedDueTime = "Confirm by ${formatDateOnly(apptMs - DAY_MS, timeZone)}",
                    completed = escortId in completedSet
                )
            )
        }

        rule.logistics.forEachIndexed { idx, tip ->
            val itemId = "log_${rule.procedureCode}_$idx"
            val dueMs = apptMs - 2 * HOUR_MS
            items.add(
                ChecklistItem(
                    id = itemId,
                    title = tip,
                    detail = "Day-of preparation step for ${rule.procedureName}.",
                    category = ChecklistCategory.LOGISTICS,
                    phase = TimelinePhase.MORNING_OF,
                    dueEpochMs = dueMs,
                    formattedDueTime = "Morning of ${formatDateOnly(apptMs, timeZone)}",
                    completed = itemId in completedSet
                )
            )
        }

        val mobilityClean = appointment.mobilityNeeds.trim()
        if (mobilityClean.isNotEmpty() && !mobilityClean.equals("none", ignoreCase = true)) {
            val mobId = "log_mobility_${rule.procedureCode}"
            items.add(
                ChecklistItem(
                    id = mobId,
                    title = "Mobility support requested: $mobilityClean",
                    detail = "Hospital reception has been alerted to arrange $mobilityClean upon your arrival at ${formatTimeOnly(arrivalMs, timeZone)}.",
                    category = ChecklistCategory.LOGISTICS,
                    phase = TimelinePhase.AT_HOSPITAL,
                    dueEpochMs = arrivalMs,
                    formattedDueTime = formatTimeOnly(arrivalMs, timeZone),
                    completed = mobId in completedSet
                )
            )
        }

        // Chronological sorting (phase first, then dueEpochMs)
        val sortedItems = items.sortedWith(compareBy<ChecklistItem> { it.phase.order }.thenBy { it.dueEpochMs })

        // Readiness %
        val totalCount = sortedItems.size.coerceAtLeast(1)
        val doneCount = sortedItems.count { it.completed }
        val readinessPercent = ((doneCount.toDouble() / totalCount.toDouble()) * 100.0).roundToInt()

        // High-Risk Auto-Flagging
        val riskFlags = evaluateRiskFlags(appointment, sortedItems, nowEpochMs)

        // Overall Readiness Status Badge
        val status = when {
            appointment.rescheduleRequested -> ReadinessStatus.AT_RISK
            riskFlags.any { it.severity == RiskSeverity.CRITICAL } -> ReadinessStatus.AT_RISK
            !appointment.portalOpened && doneCount == 0 -> ReadinessStatus.NOT_OPENED
            readinessPercent == 100 -> ReadinessStatus.READY
            else -> ReadinessStatus.PARTIALLY_READY
        }

        // Reminder simulation schedule (T-7d, T-2d, T-1d, T-3h)
        val reminders = buildSimulatedReminders(appointment, fastingInfo, sortedItems, nowEpochMs, timeZone)

        return PatientPreparationPlan(
            appointment = appointment,
            rule = rule,
            items = sortedItems,
            fastingWindow = fastingInfo,
            readinessPercent = readinessPercent,
            readinessStatus = status,
            riskFlags = riskFlags,
            simulatedReminders = reminders
        )
    }

    fun evaluateRiskFlags(
        appointment: Appointment,
        items: List<ChecklistItem>,
        nowEpochMs: Long
    ): List<RiskFlag> {
        val flags = mutableListOf<RiskFlag>()
        val hoursUntilAppt = (appointment.appointmentEpochMs - nowEpochMs).toDouble() / HOUR_MS.toDouble()

        if (appointment.rescheduleRequested) {
            val detail = appointment.rescheduleReason.ifBlank { "Patient reported difficulty following preparation" }
            flags.add(RiskFlag(RiskSeverity.CRITICAL, "Reschedule requested: $detail"))
        }

        // Blood thinner unconfirmed
        val onBloodThinner = appointment.medications.any { med ->
            val lower = med.lowercase(Locale.ENGLISH)
            BLOOD_THINNER_KEYWORDS.any { lower.contains(it) }
        }
        val unconfirmedHighRiskMeds = items.filter { it.category == ChecklistCategory.MEDICATION && it.highRisk && !it.completed }
        if (onBloodThinner && unconfirmedHighRiskMeds.isNotEmpty()) {
            flags.add(
                RiskFlag(
                    RiskSeverity.CRITICAL,
                    "On blood thinner (${appointment.medications.joinToString()}) with no doctor confirmation"
                )
            )
        } else if (unconfirmedHighRiskMeds.isNotEmpty() && hoursUntilAppt <= 48.0) {
            flags.add(
                RiskFlag(
                    RiskSeverity.CRITICAL,
                    "High-risk medication adjustment unconfirmed within 48h (${unconfirmedHighRiskMeds.first().title})"
                )
            )
        }

        // Labs not uploaded within 48h
        val pendingLabs = items.filter { it.category == ChecklistCategory.LABS && it.uploadedFileName == null && !it.completed }
        if (pendingLabs.isNotEmpty() && hoursUntilAppt <= 48.0) {
            flags.add(
                RiskFlag(
                    RiskSeverity.CRITICAL,
                    "Required lab (${pendingLabs.first().title}) not uploaded within 48h of procedure"
                )
            )
        }

        // Portal not opened within 24h
        if (!appointment.portalOpened && hoursUntilAppt <= 24.0) {
            flags.add(
                RiskFlag(
                    RiskSeverity.CRITICAL,
                    "Patient has not opened preparation guide (<24h to appointment)"
                )
            )
        } else if (!appointment.portalOpened && hoursUntilAppt <= 48.0) {
            flags.add(
                RiskFlag(
                    RiskSeverity.WARNING,
                    "Preparation link not yet opened"
                )
            )
        }

        return flags
    }

    private fun buildSimulatedReminders(
        appointment: Appointment,
        fastingInfo: FastingWindowInfo,
        items: List<ChecklistItem>,
        nowEpochMs: Long,
        timeZone: TimeZone
    ): List<ReminderSimulationItem> {
        val apptMs = appointment.appointmentEpochMs
        val firstLab = items.firstOrNull { it.category == ChecklistCategory.LABS }?.title
        val firstMed = items.firstOrNull { it.category == ChecklistCategory.MEDICATION }?.title

        val entries = listOf(
            Triple(
                "T-7d",
                apptMs - 7 * DAY_MS,
                Pair(
                    "WhatsApp",
                    "Hi ${appointment.patientName}, your ${appointment.procedureName} is in 7 days (${formatDateOnly(apptMs, timeZone)}). ${firstLab ?: "Open your PreVisit checklist"} & review medications with ${appointment.doctorName}."
                )
            ),
            Triple(
                "T-2d",
                apptMs - 2 * DAY_MS,
                Pair(
                    "SMS",
                    "PreVisit Reminder: 2 days until ${appointment.procedureName}. ${firstMed ?: "Please upload lab reports and pack your ID/insurance card."} Code: ${appointment.accessCode}."
                )
            ),
            Triple(
                "T-1d",
                apptMs - DAY_MS,
                Pair(
                    "WhatsApp",
                    "Tomorrow is your ${appointment.procedureName}. ${if (fastingInfo.hasFasting) "Fasting starts: stop eating by ${fastingInfo.formattedStopFood}." else "No fasting needed."} Tap PreVisit to confirm."
                )
            ),
            Triple(
                "T-3h",
                apptMs - 3 * HOUR_MS,
                Pair(
                    "SMS",
                    "See you soon! ${if (fastingInfo.hasFasting) "Water cutoff: ${fastingInfo.formattedStopWater}. " else ""}Check in at ${appointment.department} for ${appointment.procedureName}."
                )
            )
        )

        return entries.map { (offset, scheduledMs, channelMsg) ->
            ReminderSimulationItem(
                offsetLabel = offset,
                channel = channelMsg.first,
                scheduledEpochMs = scheduledMs,
                scheduledTimeText = formatDateTime(scheduledMs, timeZone),
                messagePreview = channelMsg.second,
                delivered = scheduledMs <= nowEpochMs
            )
        }
    }

    fun computeAnalytics(plans: List<PatientPreparationPlan>, nowEpochMs: Long = System.currentTimeMillis()): StaffAnalytics {
        if (plans.isEmpty()) {
            return StaffAnalytics(0, 0, 0, 0, 0, emptyList())
        }
        val within24h = plans.filter { (it.appointment.appointmentEpochMs - nowEpochMs) <= 48 * HOUR_MS }
        val pool = within24h.ifEmpty { plans }
        val readyCount = pool.count { it.readinessStatus == ReadinessStatus.READY || it.readinessPercent >= 75 }
        val readyPct = ((readyCount.toDouble() / pool.size.toDouble()) * 100.0).roundToInt()

        val highRisk = plans.count { it.readinessStatus == ReadinessStatus.AT_RISK }
        val reschedules = plans.count { it.appointment.rescheduleRequested }
        val avoided = plans.count { it.readinessPercent >= 50 || it.riskFlags.isNotEmpty() }.coerceAtLeast(1)

        val missedFrequency = mutableMapOf<String, Int>()
        plans.forEach { plan ->
            plan.items.filter { !it.completed }.forEach { item ->
                val bucket = when (item.category) {
                    ChecklistCategory.LABS -> "Pre-visit lab upload"
                    ChecklistCategory.MEDICATION -> "Medication doctor confirmation"
                    ChecklistCategory.FASTING -> "Fasting window acknowledgment"
                    ChecklistCategory.DOCUMENTS -> "ID / Insurance document prep"
                    ChecklistCategory.LOGISTICS -> "Arrival & escort arrangement"
                }
                missedFrequency[bucket] = (missedFrequency[bucket] ?: 0) + 1
            }
        }

        val topMissed = missedFrequency.entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key to it.value }

        return StaffAnalytics(
            totalUpcoming = plans.size,
            readyPercentWithin24h = readyPct,
            estimatedCancellationsAvoided = avoided,
            highRiskCount = highRisk,
            rescheduleCount = reschedules,
            topMissedItems = topMissed
        )
    }
}
