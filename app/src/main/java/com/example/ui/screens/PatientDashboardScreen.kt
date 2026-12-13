package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AppointmentSlot
import com.example.domain.AppointmentStatus
import com.example.domain.MedicalReport
import com.example.domain.PatientDashboardSummary
import com.example.domain.PatientPreparationPlan
import com.example.domain.PatientProfile
import com.example.domain.PreparationRuleEngine
import com.example.domain.ReportStatus
import com.example.domain.SmartNotificationItem
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.ReadinessBadge
import com.example.ui.components.ReportStatusBadge
import com.example.ui.components.SafetyBannerCard

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PatientDashboardScreen(
    profile: PatientProfile,
    summary: PatientDashboardSummary,
    plans: List<PatientPreparationPlan>,
    reports: List<MedicalReport>,
    slots: List<AppointmentSlot>,
    smartNotifications: List<SmartNotificationItem>,
    onBookNewAppointment: () -> Unit,
    onOpenPreparationGuide: (String) -> Unit,
    onOpenAccessCodeVerify: () -> Unit,
    onSaveProfile: (PatientProfile) -> Unit,
    onUploadMedicalReport: (MedicalReport) -> Unit,
    onCancelAppointment: (appointmentId: String, slotId: String?) -> Unit,
    onRescheduleToSlot: (appointmentId: String, oldSlotId: String?, newSlot: AppointmentSlot) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Appointments", "Reports & Follow-Up", "Reminders", "My Profile")

    var pendingCancelPlan by remember { mutableStateOf<PatientPreparationPlan?>(null) }
    var pendingReschedulePlan by remember { mutableStateOf<PatientPreparationPlan?>(null) }
    var showUploadDialog by remember { mutableStateOf(false) }
    var pickedFileName by remember { mutableStateOf("") }
    var pickedMimeType by remember { mutableStateOf("application/pdf") }
    var pickedFileUri by remember { mutableStateOf("") }
    var reportTitle by remember { mutableStateOf("") }
    var reportCategory by remember { mutableStateOf("Lab Report") }

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            var resolvedName = "Medical_Report.pdf"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) {
                    resolvedName = cursor.getString(idx) ?: resolvedName
                }
            }
            pickedFileName = resolvedName
            pickedMimeType = context.contentResolver.getType(uri) ?: "application/pdf"
            pickedFileUri = uri.toString()
            if (reportTitle.isBlank()) {
                reportTitle = resolvedName.substringBeforeLast(".")
            }
        }
    }

    val upcomingPlans = remember(plans) {
        plans.filter {
            val st = it.appointment.parsedBookingStatus()
            st != AppointmentStatus.CANCELLED && st != AppointmentStatus.COMPLETED
        }.sortedBy { it.appointment.appointmentEpochMs }
    }
    val completedPlans = remember(plans) {
        plans.filter { it.appointment.parsedBookingStatus() == AppointmentStatus.COMPLETED }
            .sortedByDescending { it.appointment.appointmentEpochMs }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "DSU Hospital • Patient Hub",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "Health Profile, Booking & Smart Reminders",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("patient_dashboard_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenAccessCodeVerify,
                        modifier = Modifier.testTag("open_qr_verify_button")
                    ) {
                        Icon(Icons.Rounded.QrCode2, contentDescription = "Verify with Pass Code or DOB")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
            ) {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 16.dp,
                    containerColor = MaterialTheme.colorScheme.background
                ) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            modifier = Modifier.testTag("patient_tab_$idx"),
                            text = { Text(title, maxLines = 1) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item { Spacer(Modifier.height(4.dp)) }

                    when (selectedTab) {
                        0 -> {
                            // OVERVIEW TAB
                            item {
                                WelcomeHeroCard(
                                    patientName = profile.fullName.ifBlank { "Patient" },
                                    profileCompletion = profile.completionPercent(),
                                    onBookNewAppointment = onBookNewAppointment,
                                    onOpenProfile = { selectedTab = 4 }
                                )
                            }

                            item {
                                // 4 KPI Cards (responsive FlowRow)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    DashboardKpiCard(
                                        label = "Total Appointments",
                                        value = summary.totalAppointments.toString(),
                                        accent = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    DashboardKpiCard(
                                        label = "Upcoming",
                                        value = summary.upcomingAppointments.toString(),
                                        accent = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    DashboardKpiCard(
                                        label = "Completed Tests",
                                        value = summary.completedTests.toString(),
                                        accent = Color(0xFF15803D),
                                        modifier = Modifier.weight(1f)
                                    )
                                    DashboardKpiCard(
                                        label = "Pending Reports",
                                        value = summary.pendingReports.toString(),
                                        accent = Color(0xFFB45309),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            item { SafetyBannerCard() }

                            // Upcoming Appointments Section
                            item {
                                SectionHeaderRow(
                                    title = "Upcoming Appointments (${upcomingPlans.size})",
                                    actionLabel = "See All",
                                    onAction = { selectedTab = 1 }
                                )
                            }
                            if (upcomingPlans.isEmpty()) {
                                item {
                                    EmptyStateCard(
                                        title = "No upcoming appointments",
                                        subtitle = "Book a new appointment to automatically receive your personalized 'Before Your Visit' preparation guide.",
                                        ctaLabel = "Book New Appointment",
                                        onCta = onBookNewAppointment
                                    )
                                }
                            } else {
                                items(upcomingPlans.take(3), key = { "ov_${it.appointment.id}" }) { plan ->
                                    PatientAppointmentCard(
                                        plan = plan,
                                        onOpenPrep = { onOpenPreparationGuide(plan.appointment.id) },
                                        onReschedule = { pendingReschedulePlan = plan },
                                        onCancel = { pendingCancelPlan = plan }
                                    )
                                }
                            }

                            // Active Smart Reminders Preview
                            item {
                                SectionHeaderRow(
                                    title = "Upcoming Reminders (${smartNotifications.size})",
                                    actionLabel = "Preferences",
                                    onAction = { selectedTab = 3 }
                                )
                            }
                            if (smartNotifications.isEmpty()) {
                                item {
                                    Text(
                                        text = "No active reminders scheduled.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                items(smartNotifications.take(3), key = { "ov_n_${it.id}" }) { notif ->
                                    SmartNotificationCard(notif)
                                }
                            }

                            // Recent Medical Activity / Follow-Up
                            item {
                                SectionHeaderRow(
                                    title = "Recent Reports & Follow-Ups",
                                    actionLabel = "View Reports",
                                    onAction = { selectedTab = 2 }
                                )
                            }
                            items(reports.take(2), key = { "ov_r_${it.id}" }) { report ->
                                MedicalReportCard(
                                    report = report,
                                    onOpenFile = { uriText ->
                                        if (uriText.isNotBlank()) {
                                            runCatching {
                                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriText)).apply {
                                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                }
                                                context.startActivity(intent)
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        1 -> {
                            // APPOINTMENTS & HISTORY TAB
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "All Appointments (${plans.size})",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Button(
                                        onClick = onBookNewAppointment,
                                        modifier = Modifier.testTag("appointments_tab_book_button")
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Book")
                                    }
                                }
                            }
                            if (plans.isEmpty()) {
                                item {
                                    EmptyStateCard(
                                        title = "No appointments found",
                                        subtitle = "Start by booking your first appointment or test.",
                                        ctaLabel = "Book New Appointment",
                                        onCta = onBookNewAppointment
                                    )
                                }
                            } else {
                                items(plans.sortedByDescending { it.appointment.appointmentEpochMs }, key = { it.appointment.id }) { plan ->
                                    PatientAppointmentCard(
                                        plan = plan,
                                        onOpenPrep = { onOpenPreparationGuide(plan.appointment.id) },
                                        onReschedule = { pendingReschedulePlan = plan },
                                        onCancel = { pendingCancelPlan = plan }
                                    )
                                }
                            }
                        }

                        2 -> {
                            // REPORTS & POST-APPOINTMENT FOLLOW-UP TAB
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Medical Reports & Follow-Up",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            text = "Reports are reviewed by your doctor. PreVisit never auto-diagnoses.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(
                                        onClick = { showUploadDialog = true },
                                        modifier = Modifier.testTag("reports_tab_upload_button")
                                    ) {
                                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Upload")
                                    }
                                }
                            }

                            if (completedPlans.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "Completed Visits & Doctor Follow-Up",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                items(completedPlans, key = { "fu_${it.appointment.id}" }) { plan ->
                                    CompletedFollowUpCard(
                                        plan = plan,
                                        onBookFollowUp = onBookNewAppointment
                                    )
                                }
                            }

                            item {
                                Text(
                                    text = "Test Reports (${reports.size})",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (reports.isEmpty()) {
                                item {
                                    EmptyStateCard(
                                        title = "No reports uploaded yet",
                                        subtitle = "Upload previous lab results or imaging PDFs/photos to keep your health timeline organized.",
                                        ctaLabel = "Upload Report",
                                        onCta = { showUploadDialog = true }
                                    )
                                }
                            } else {
                                items(reports, key = { it.id }) { report ->
                                    MedicalReportCard(
                                        report = report,
                                        onOpenFile = { uriText ->
                                            if (uriText.isNotBlank()) {
                                                runCatching {
                                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriText)).apply {
                                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                    }
                                                    context.startActivity(intent)
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        3 -> {
                            // REMINDERS & NOTIFICATION PREFERENCES TAB
                            item {
                                NotificationPreferencesCard(
                                    profile = profile,
                                    onUpdatePrefs = { inApp, push, sms, email ->
                                        onSaveProfile(
                                            profile.copy(
                                                notifyInApp = inApp,
                                                notifyPush = push,
                                                notifySms = sms,
                                                notifyEmail = email
                                            )
                                        )
                                    }
                                )
                            }
                            item {
                                Text(
                                    text = "Smart Reminder Schedule (${smartNotifications.size})",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Automatic 4-stage cadence: On Booking, 24–48h Before, Night Before, 2–3h Before, plus Follow-Up. Cancelled appointments never send reminders.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (smartNotifications.isEmpty()) {
                                item {
                                    EmptyStateCard(
                                        title = "No active reminders",
                                        subtitle = "When you have upcoming confirmed appointments or follow-ups, timed reminders appear here automatically.",
                                        ctaLabel = "Book New Appointment",
                                        onCta = onBookNewAppointment
                                    )
                                }
                            } else {
                                items(smartNotifications, key = { it.id }) { notif ->
                                    SmartNotificationCard(notif)
                                }
                            }
                        }

                        4 -> {
                            // MY PROFILE TAB
                            item {
                                PatientProfileTabContent(
                                    profile = profile,
                                    reports = reports,
                                    onSaveProfile = onSaveProfile,
                                    onUploadReportClick = { showUploadDialog = true }
                                )
                            }
                        }
                    }

                    item { Spacer(Modifier.height(24.dp)) }
                }
            }
        }
    }

    // Cancel Confirmation Dialog
    val cancelTarget = pendingCancelPlan
    if (cancelTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingCancelPlan = null },
            title = { Text("Cancel Appointment?") },
            text = {
                Text(
                    "Cancel ${cancelTarget.appointment.procedureName} on ${PreparationRuleEngine.formatDateTime(cancelTarget.appointment.appointmentEpochMs)}? Your time slot will be released and all scheduled reminders will stop automatically."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelAppointment(cancelTarget.appointment.id, cancelTarget.appointment.slotId)
                        pendingCancelPlan = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_cancel_appointment_button")
                ) {
                    Text("Cancel Appointment")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancelPlan = null }) {
                    Text("Keep Appointment")
                }
            }
        )
    }

    // Reschedule to Available Slot Dialog
    val rescheduleTarget = pendingReschedulePlan
    if (rescheduleTarget != null) {
        val openSlots = slots.filter { !it.booked }
        AlertDialog(
            onDismissRequest = { pendingReschedulePlan = null },
            title = { Text("Reschedule to an Open Slot") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Choose a new available slot for ${rescheduleTarget.appointment.procedureName}:",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (openSlots.isEmpty()) {
                        Text(
                            text = "No open slots available right now. Please contact DSU Hospital reception.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    } else {
                        openSlots.take(6).forEach { slot ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onRescheduleToSlot(
                                            rescheduleTarget.appointment.id,
                                            rescheduleTarget.appointment.slotId,
                                            slot
                                        )
                                        pendingReschedulePlan = null
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "${slot.dateLabel} • ${slot.timeLabel}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${slot.doctorName} (${slot.department}) • ${slot.hospitalName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { pendingReschedulePlan = null }) {
                    Text("Close")
                }
            }
        )
    }

    // Upload Medical Report Dialog (Zero-permission OpenDocument)
    if (showUploadDialog) {
        val categories = listOf("Lab Report", "Imaging / Scan", "Prescription", "Discharge Summary")
        AlertDialog(
            onDismissRequest = { showUploadDialog = false },
            title = { Text("Upload Medical Report (PDF / Image)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = reportTitle,
                        onValueChange = { reportTitle = it },
                        label = { Text("Report Title *") },
                        placeholder = { Text("e.g., Fasting Lipid Profile - Dec") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("upload_report_title_input")
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.forEach { cat ->
                            FilterChip(
                                selected = reportCategory == cat,
                                onClick = { reportCategory = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            documentPicker.launch(arrayOf("application/pdf", "image/*"))
                        },
                        modifier = Modifier.fillMaxWidth().testTag("pick_report_file_button")
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (pickedFileName.isBlank()) "Choose PDF or Image File" else pickedFileName)
                    }
                    Text(
                        text = "Your uploaded report is stored securely for your care team. Never rely on automated diagnosis; always review results with your doctor.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val finalTitle = reportTitle.trim().ifBlank { "Patient Uploaded Report" }
                        val finalFile = pickedFileName.ifBlank { "${finalTitle.replace(" ", "_")}.pdf" }
                        onUploadMedicalReport(
                            MedicalReport(
                                appointmentId = upcomingPlans.firstOrNull()?.appointment?.id.orEmpty(),
                                title = finalTitle,
                                category = reportCategory,
                                fileName = finalFile,
                                mimeType = pickedMimeType,
                                fileUri = pickedFileUri,
                                status = ReportStatus.AVAILABLE.name,
                                uploadedBy = "Patient Upload",
                                uploadedEpochMs = System.currentTimeMillis(),
                                notes = "Uploaded by patient via Health Dashboard."
                            )
                        )
                        reportTitle = ""
                        pickedFileName = ""
                        pickedFileUri = ""
                        showUploadDialog = false
                    },
                    modifier = Modifier.testTag("confirm_upload_report_button")
                ) {
                    Text("Save Report")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUploadDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun WelcomeHeroCard(
    patientName: String,
    profileCompletion: Int,
    onBookNewAppointment: () -> Unit,
    onOpenProfile: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0F766E), Color(0xFF0369A1))
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Welcome back, $patientName",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
                Text(
                    text = "Manage your health profile, book hospital visits, follow personalized prep guides, and track reports in one place.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFE0F2FE)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onBookNewAppointment,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF0F766E)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("book_new_appointment_cta")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Book New Appointment", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onOpenProfile,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        modifier = Modifier.testTag("hero_profile_chip")
                    ) {
                        Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("$profileCompletion%")
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardKpiCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = accent
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        TextButton(onClick = onAction) {
            Text(actionLabel)
        }
    }
}

@Composable
private fun PatientAppointmentCard(
    plan: PatientPreparationPlan,
    onOpenPrep: () -> Unit,
    onReschedule: () -> Unit,
    onCancel: () -> Unit
) {
    val appt = plan.appointment
    val bookingStatus = appt.parsedBookingStatus()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_appt_card_${appt.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BookingStatusBadge(bookingStatus)
                ReadinessBadge(plan.readinessStatus)
            }
            Text(
                text = appt.procedureName,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = "${appt.doctorName} • ${appt.department} • ${appt.hospitalName.ifBlank { "DSU Hospital" }}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "${PreparationRuleEngine.formatDateTime(appt.appointmentEpochMs)} • Code ${appt.accessCode}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (appt.location.isNotBlank()) {
                Text(
                    text = "Location: ${appt.location}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (plan.fastingWindow.hasFasting && bookingStatus != AppointmentStatus.CANCELLED && bookingStatus != AppointmentStatus.COMPLETED) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = "Prep Alert: Stop eating by ${plan.fastingWindow.formattedStopFood} (${plan.readinessPercent}% checklist ready)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenPrep,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_prep_guide_${appt.id}")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Before Your Visit")
                }
                if (bookingStatus != AppointmentStatus.CANCELLED && bookingStatus != AppointmentStatus.COMPLETED) {
                    OutlinedButton(
                        onClick = onReschedule,
                        modifier = Modifier.testTag("reschedule_slot_${appt.id}")
                    ) {
                        Icon(Icons.Rounded.EventRepeat, contentDescription = "Reschedule", modifier = Modifier.size(16.dp))
                    }
                    OutlinedButton(
                        onClick = onCancel,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("cancel_appt_${appt.id}")
                    ) {
                        Icon(Icons.Rounded.Cancel, contentDescription = "Cancel appointment", modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CompletedFollowUpCard(
    plan: PatientPreparationPlan,
    onBookFollowUp: () -> Unit
) {
    val appt = plan.appointment
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = appt.procedureName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                ReportStatusBadge(appt.parsedReportStatus())
            }
            Text(
                text = "Completed on ${PreparationRuleEngine.formatDateOnly(appt.appointmentEpochMs)} • ${appt.doctorName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (appt.followUpDateText.isNotBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Recommended Follow-Up: ${appt.followUpDateText}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (appt.followUpInstructions.isNotBlank()) {
                Text(
                    text = "Follow-Up Instructions: ${appt.followUpInstructions}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (appt.doctorNotes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = "Doctor's Note: ${appt.doctorNotes}",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            OutlinedButton(
                onClick = onBookFollowUp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.MedicalServices, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Book Follow-Up Visit")
            }
        }
    }
}

@Composable
private fun MedicalReportCard(
    report: MedicalReport,
    onOpenFile: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = report.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                ReportStatusBadge(report.parsedStatus())
            }
            Text(
                text = "${report.category} • ${report.fileName} • By ${report.uploadedBy}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (report.notes.isNotBlank()) {
                Text(
                    text = report.notes,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (report.fileUri.isNotBlank()) {
                TextButton(
                    onClick = { onOpenFile(report.fileUri) }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Open Attached Document")
                }
            }
        }
    }
}

@Composable
private fun NotificationPreferencesCard(
    profile: PatientProfile,
    onUpdatePrefs: (inApp: Boolean, push: Boolean, sms: Boolean, email: Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Notification Channel Preferences",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
            HorizontalDivider()
            ChannelSwitchRow("In-App Notifications", profile.notifyInApp, "pref_in_app") {
                onUpdatePrefs(it, profile.notifyPush, profile.notifySms, profile.notifyEmail)
            }
            ChannelSwitchRow("Push Notifications", profile.notifyPush, "pref_push") {
                onUpdatePrefs(profile.notifyInApp, it, profile.notifySms, profile.notifyEmail)
            }
            ChannelSwitchRow("SMS Alerts", profile.notifySms, "pref_sms") {
                onUpdatePrefs(profile.notifyInApp, profile.notifyPush, it, profile.notifyEmail)
            }
            ChannelSwitchRow("Email Reminders", profile.notifyEmail, "pref_email") {
                onUpdatePrefs(profile.notifyInApp, profile.notifyPush, profile.notifySms, it)
            }
        }
    }
}

@Composable
private fun ChannelSwitchRow(
    label: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}

@Composable
private fun SmartNotificationCard(item: SmartNotificationItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isFollowUp) {
                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = item.stageLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = item.scheduledTimeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "${item.appointmentTitle} — ${item.title}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
            Text(
                text = item.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Channels: ${item.channels.joinToString(", ")} • ${if (item.sent) "Sent" else "Scheduled"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun EmptyStateCard(
    title: String,
    subtitle: String,
    ctaLabel: String,
    onCta: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onCta) {
                Text(ctaLabel)
            }
        }
    }
}
