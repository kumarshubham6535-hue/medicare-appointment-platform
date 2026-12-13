package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.Appointment
import com.example.domain.AppointmentSlot
import com.example.domain.AppointmentStatus
import com.example.domain.HospitalDoctor
import com.example.domain.LabTestDefinition
import com.example.domain.PatientLanguage
import com.example.domain.PatientPreparationPlan
import com.example.domain.PatientProfile
import com.example.domain.PreparationRuleEngine
import com.example.domain.ProcedureRule
import com.example.domain.SeedData
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.FastingCountdownCard
import com.example.ui.components.SafetyBannerCard
import com.example.ui.theme.StatusReadyBg
import com.example.ui.theme.StatusReadyFg
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SmartBookAppointmentScreen(
    profile: PatientProfile,
    doctors: List<HospitalDoctor>,
    slots: List<AppointmentSlot>,
    rules: List<ProcedureRule>,
    labTests: List<LabTestDefinition>,
    onConfirmBooking: (
        appointment: Appointment,
        slotId: String?,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onOpenBookedPrepGuide: (String) -> Unit,
    onBack: () -> Unit
) {
    val activeDoctors = remember(doctors) { doctors.filter { it.active }.ifEmpty { SeedData.defaultDoctors() } }
    val hospitals = remember(activeDoctors) {
        (SeedData.HOSPITAL_CENTRES.map { it.first } + activeDoctors.map { it.hospitalName }).distinct()
    }
    val departments = remember(activeDoctors, rules) {
        (activeDoctors.map { it.department } + rules.map { it.department }).distinct().sorted()
    }

    var selectedHospital by remember(hospitals) { mutableStateOf(hospitals.firstOrNull() ?: "DSU Hospital") }
    var selectedDepartment by remember(departments) { mutableStateOf(departments.firstOrNull() ?: "Pathology & Lab") }

    val matchingDoctors = remember(activeDoctors, selectedDepartment) {
        activeDoctors.filter { it.department.equals(selectedDepartment, ignoreCase = true) }
            .ifEmpty { activeDoctors }
    }
    var selectedDoctorId by remember(matchingDoctors) { mutableStateOf(matchingDoctors.firstOrNull()?.id.orEmpty()) }
    val selectedDoctor = matchingDoctors.firstOrNull { it.id == selectedDoctorId } ?: matchingDoctors.firstOrNull()

    val matchingRules = remember(rules, selectedDepartment) {
        val exact = rules.filter { it.department.equals(selectedDepartment, ignoreCase = true) }
        exact.ifEmpty { rules }
    }
    var selectedProcedureCode by remember(matchingRules) {
        mutableStateOf(matchingRules.firstOrNull()?.procedureCode ?: rules.firstOrNull()?.procedureCode.orEmpty())
    }
    val selectedRule = rules.firstOrNull { it.procedureCode == selectedProcedureCode } ?: rules.firstOrNull()

    var selectedTestCodes by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedDateLabel by remember { mutableStateOf<String?>(null) }
    var selectedSlotId by remember { mutableStateOf<String?>(null) }
    var notes by remember { mutableStateOf("") }
    var bookingError by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) }

    // Confirmation state after successful booking
    var confirmedPlan by remember { mutableStateOf<PatientPreparationPlan?>(null) }

    // Filter slots by department or doctor (fallback to all upcoming slots so user always has bookable options)
    val relevantSlots = remember(slots, selectedDepartment, selectedDoctor) {
        val byDoc = slots.filter {
            it.doctorId == selectedDoctor?.id ||
                it.doctorName.equals(selectedDoctor?.fullName, ignoreCase = true)
        }
        val byDept = slots.filter { it.department.equals(selectedDepartment, ignoreCase = true) }
        when {
            byDoc.isNotEmpty() -> byDoc
            byDept.isNotEmpty() -> byDept
            else -> slots
        }.sortedBy { it.slotEpochMs }
    }

    val availableDates = remember(relevantSlots) {
        relevantSlots.map { it.dateLabel }.distinct()
    }
    val effectiveDate = selectedDateLabel?.takeIf { it in availableDates } ?: availableDates.firstOrNull()
    val slotsForDate = remember(relevantSlots, effectiveDate) {
        if (effectiveDate == null) relevantSlots else relevantSlots.filter { it.dateLabel == effectiveDate }
    }
    val selectedSlot = relevantSlots.firstOrNull { it.id == selectedSlotId && !it.booked }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (confirmedPlan != null) "Booking Confirmed" else "Book New Appointment",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("smart_booking_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            val donePlan = confirmedPlan
            if (donePlan != null) {
                BookingConfirmationContent(
                    plan = donePlan,
                    onOpenFullPrepGuide = { onOpenBookedPrepGuide(donePlan.appointment.id) },
                    onDone = onBack
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item { SafetyBannerCard() }

                    // 1. Hospital / Diagnostic Centre
                    item {
                        BookingSectionCard(stepNumber = "1", title = "Select Hospital / Diagnostic Centre") {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                hospitals.forEach { hospital ->
                                    FilterChip(
                                        selected = selectedHospital == hospital,
                                        onClick = { selectedHospital = hospital },
                                        label = { Text(hospital) }
                                    )
                                }
                            }
                        }
                    }

                    // 2. Department & Doctor
                    item {
                        BookingSectionCard(stepNumber = "2", title = "Select Department & Doctor") {
                            Text("Department / Specialty", style = MaterialTheme.typography.labelMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(departments) { dept ->
                                    FilterChip(
                                        selected = selectedDepartment == dept,
                                        onClick = {
                                            selectedDepartment = dept
                                            selectedSlotId = null
                                            selectedDateLabel = null
                                        },
                                        label = { Text(dept) },
                                        modifier = Modifier.testTag("dept_chip_$dept")
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("Doctor / Care Lead", style = MaterialTheme.typography.labelMedium)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                matchingDoctors.forEach { doc ->
                                    val isSel = doc.id == selectedDoctor?.id
                                    Surface(
                                        onClick = {
                                            selectedDoctorId = doc.id
                                            selectedHospital = doc.hospitalName
                                            selectedSlotId = null
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSel) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        border = BorderStroke(
                                            if (isSel) 1.5.dp else 1.dp,
                                            if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MedicalServices,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(doc.fullName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                                Text(
                                                    text = "${doc.specialty} • ${doc.roomLocation}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Procedure / Medical Test(s)
                    item {
                        BookingSectionCard(stepNumber = "3", title = "Select Procedure or Medical Test(s)") {
                            Text("Procedure / Visit Protocol", style = MaterialTheme.typography.labelMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(rules, key = { it.procedureCode }) { rule ->
                                    FilterChip(
                                        selected = selectedRule?.procedureCode == rule.procedureCode,
                                        onClick = { selectedProcedureCode = rule.procedureCode },
                                        label = { Text(rule.procedureName) },
                                        modifier = Modifier.testTag("proc_chip_${rule.procedureCode}")
                                    )
                                }
                            }
                            if (labTests.isNotEmpty()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Add Specific Lab Tests (Optional — applies per-test fasting rules)",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    labTests.take(12).forEach { test ->
                                        val isPicked = test.testCode in selectedTestCodes
                                        FilterChip(
                                            selected = isPicked,
                                            onClick = {
                                                selectedTestCodes = if (isPicked) {
                                                    selectedTestCodes - test.testCode
                                                } else {
                                                    selectedTestCodes + test.testCode
                                                }
                                            },
                                            label = { Text(test.testCode) },
                                            modifier = Modifier.testTag("book_test_${test.testCode}")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Available Dates & Time Slots (Double-booking prevention)
                    item {
                        BookingSectionCard(stepNumber = "4", title = "Select Available Date & Time Slot") {
                            if (availableDates.isEmpty()) {
                                Text(
                                    text = "No open slots published yet. Ask staff to add slots in the Admin panel.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else {
                                Text("Date", style = MaterialTheme.typography.labelMedium)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(availableDates) { dateLbl ->
                                        FilterChip(
                                            selected = effectiveDate == dateLbl,
                                            onClick = {
                                                selectedDateLabel = dateLbl
                                                selectedSlotId = null
                                            },
                                            label = { Text(dateLbl) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text("Available Time Slots (Booked slots are locked)", style = MaterialTheme.typography.labelMedium)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    slotsForDate.forEach { slot ->
                                        val isSelected = selectedSlotId == slot.id && !slot.booked
                                        FilterChip(
                                            selected = isSelected,
                                            enabled = !slot.booked,
                                            onClick = {
                                                selectedSlotId = slot.id
                                                bookingError = null
                                            },
                                            label = {
                                                Text(
                                                    if (slot.booked) "${slot.timeLabel} (Booked)"
                                                    else "${slot.timeLabel} • ${slot.doctorName.substringAfterLast(" ")}"
                                                )
                                            },
                                            modifier = Modifier.testTag("slot_chip_${slot.id}")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Additional Notes & Confirm
                    item {
                        BookingSectionCard(stepNumber = "5", title = "Additional Notes & Confirm Booking") {
                            OutlinedTextField(
                                value = notes,
                                onValueChange = { notes = it },
                                label = { Text("Additional Notes (symptoms, wheelchair need, etc.)") },
                                minLines = 2,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("booking_notes_input")
                            )

                            if (bookingError != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.errorContainer
                                ) {
                                    Text(
                                        text = bookingError.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    val rule = selectedRule
                                    val slot = selectedSlot
                                    if (rule == null) {
                                        bookingError = "Please select a procedure or test."
                                        return@Button
                                    }
                                    if (slot == null) {
                                        bookingError = "Please select an available time slot."
                                        return@Button
                                    }
                                    isSubmitting = true
                                    bookingError = null
                                    val accessCode = "PV-${Random.nextInt(1000, 9999)}"
                                    val computedAge = profile.calculatedAgeYears() ?: 45
                                    val newAppt = Appointment(
                                        accessCode = accessCode,
                                        patientName = profile.fullName.ifBlank { "Patient" },
                                        patientAge = computedAge,
                                        patientDob = profile.dateOfBirth.ifBlank { "1980-01-01" },
                                        patientPhone = profile.mobileNumber.ifBlank { "9999999999" },
                                        language = PatientLanguage.ENGLISH.name,
                                        procedureId = rule.procedureCode,
                                        procedureName = rule.procedureName,
                                        testCodes = selectedTestCodes,
                                        appointmentEpochMs = slot.slotEpochMs,
                                        department = rule.department.ifBlank { slot.department },
                                        doctorName = selectedDoctor?.fullName ?: slot.doctorName,
                                        hospitalName = selectedHospital.ifBlank { slot.hospitalName },
                                        location = selectedDoctor?.roomLocation?.ifBlank { slot.location } ?: slot.location,
                                        bookingStatus = AppointmentStatus.CONFIRMED.name,
                                        slotId = slot.id,
                                        notes = notes.trim(),
                                        medications = profile.currentMedications,
                                        conditions = profile.existingConditions,
                                        allergies = profile.knownAllergies.ifBlank { "None" },
                                        portalOpened = true
                                    )
                                    onConfirmBooking(
                                        newAppt,
                                        slot.id,
                                        { createdId ->
                                            isSubmitting = false
                                            val catalog = SeedData.defaultLabTests().associateBy { it.testCode } +
                                                labTests.associateBy { it.testCode }
                                            confirmedPlan = PreparationRuleEngine.generatePlan(
                                                appointment = newAppt.copy(id = createdId),
                                                rule = rule,
                                                labTestCatalog = catalog
                                            )
                                        },
                                        { err ->
                                            isSubmitting = false
                                            bookingError = err
                                        }
                                    )
                                },
                                enabled = !isSubmitting,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("confirm_smart_booking_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isSubmitting) "Confirming Slot..." else "Confirm Appointment",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }
}

@Composable
private fun BookingSectionCard(
    stepNumber: String,
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = stepNumber,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
            content()
        }
    }
}

@Composable
private fun BookingConfirmationContent(
    plan: PatientPreparationPlan,
    onOpenFullPrepGuide: () -> Unit,
    onDone: () -> Unit
) {
    val appt = plan.appointment
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Confirmation Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("booking_confirmation_card"),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, StatusReadyFg.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StatusReadyFg)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Appointment Confirmed",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = StatusReadyFg
                            )
                        }
                        BookingStatusBadge(appt.parsedBookingStatus())
                    }
                    HorizontalDivider()
                    ConfirmationDetailRow("Patient Name", appt.patientName)
                    ConfirmationDetailRow("Appointment ID / Code", "${appt.accessCode} (${appt.id.take(10)})")
                    ConfirmationDetailRow("Hospital / Centre", appt.hospitalName.ifBlank { "DSU Hospital" })
                    ConfirmationDetailRow("Doctor / Department", "${appt.doctorName} • ${appt.department}")
                    ConfirmationDetailRow("Procedure / Test", appt.procedureName)
                    if (appt.testCodes.isNotEmpty()) {
                        ConfirmationDetailRow("Selected Lab Tests", appt.testCodes.joinToString(", "))
                    }
                    ConfirmationDetailRow("Date & Time", PreparationRuleEngine.formatDateTime(appt.appointmentEpochMs))
                    ConfirmationDetailRow("Location", appt.location.ifBlank { appt.department })
                }
            }
        }

        // Before Your Visit — Automatic Preparation Guide
        item {
            FastingCountdownCard(fastingWindow = plan.fastingWindow)
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Before Your Visit — Important Things to Remember",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    plan.items.take(6).forEach { item ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = if (item.requiresDoctorConfirmation) Icons.Rounded.WarningAmber else Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = if (item.requiresDoctorConfirmation) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 2.dp).size(16.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(item.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                Text(
                                    text = "${item.formattedDueTime} — ${item.detail}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenFullPrepGuide,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("open_confirmed_prep_guide_button")
                ) {
                    Text("Open Interactive Checklist")
                }
                OutlinedButton(
                    onClick = onDone,
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("done_booking_button")
                ) {
                    Text("Dashboard")
                }
            }
        }
    }
}

@Composable
private fun ConfirmationDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
