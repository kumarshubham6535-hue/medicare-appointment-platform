package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.domain.AppointmentStatus
import com.example.domain.MedicalReport
import com.example.domain.PatientPreparationPlan
import com.example.domain.PreparationRuleEngine
import com.example.domain.ReportStatus
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.ReadinessBadge
import com.example.ui.components.ReadinessProgressRing
import com.example.ui.components.ReportStatusBadge
import com.example.ui.theme.StatusReadyBg
import com.example.ui.theme.StatusReadyFg
import com.example.ui.theme.StatusRiskBg
import com.example.ui.theme.StatusRiskFg

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StaffPatientDetailScreen(
    plan: PatientPreparationPlan,
    onSendReminder: (String) -> Unit,
    onUpdateStaffRecord: (
        bookingStatus: String,
        reportStatus: String,
        followUpDateText: String,
        followUpInstructions: String,
        doctorNotes: String
    ) -> Unit = { _, _, _, _, _ -> },
    onPublishReport: (MedicalReport) -> Unit = {},
    onPreviewAsPatient: () -> Unit,
    onBack: () -> Unit
) {
    val appt = plan.appointment
    var selectedBookingStatus by remember(appt) { mutableStateOf(appt.parsedBookingStatus()) }
    var selectedReportStatus by remember(appt) { mutableStateOf(appt.parsedReportStatus()) }
    var followUpDate by remember(appt) { mutableStateOf(appt.followUpDateText) }
    var followUpInstructions by remember(appt) { mutableStateOf(appt.followUpInstructions) }
    var doctorNotes by remember(appt) { mutableStateOf(appt.doctorNotes) }
    var newReportTitle by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(appt.patientName) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("staff_detail_back")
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
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ReadinessProgressRing(
                                    percent = plan.readinessPercent,
                                    status = plan.readinessStatus
                                )
                                Spacer(Modifier.width(16.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        BookingStatusBadge(status = appt.parsedBookingStatus())
                                        ReadinessBadge(status = plan.readinessStatus)
                                    }
                                    Text(appt.procedureName, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = PreparationRuleEngine.formatDateTime(appt.appointmentEpochMs),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${appt.doctorName} • ${appt.department}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("Clinical Profile", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Age: ${appt.patientAge} • DOB: ${appt.patientDob} • Phone: ${appt.patientPhone}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Visit Code: ${appt.accessCode} • Language: ${appt.parsedLanguage().displayName}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Medications: ${appt.medications.ifEmpty { listOf("None") }.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Conditions: ${appt.conditions.ifEmpty { listOf("None") }.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Allergies: ${appt.allergies.ifBlank { "None" }} • Pregnancy: ${appt.parsedPregnantStatus().label}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Text(
                                        text = "Mobility: ${appt.mobilityNeeds.ifBlank { "None" }} • Reminders sent: ${appt.remindersSentCount}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onSendReminder("Coordinator direct reminder sent for pending items") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("detail_send_reminder"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Send Reminder")
                                }
                                OutlinedButton(
                                    onClick = onPreviewAsPatient,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("detail_preview_patient"),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Patient View")
                                }
                            }
                        }
                    }
                }

                if (plan.riskFlags.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = StatusRiskBg),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = StatusRiskFg)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = "Auto-Flagged High-Risk Alerts",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = StatusRiskFg
                                    )
                                }
                                plan.riskFlags.forEach { flag ->
                                    Text(
                                        text = "• ${flag.reason}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = StatusRiskFg
                                    )
                                }
                            }
                        }
                    }
                }

                // Authorized Staff: Status, Report & Post-Visit Follow-Up Panel
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Clinical Status, Report & Follow-Up",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                ReportStatusBadge(selectedReportStatus)
                            }
                            Text("Appointment Status", style = MaterialTheme.typography.labelMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AppointmentStatus.entries.forEach { st ->
                                    FilterChip(
                                        selected = selectedBookingStatus == st,
                                        onClick = { selectedBookingStatus = st },
                                        label = { Text(st.label) }
                                    )
                                }
                            }
                            Text("Test Report Status", style = MaterialTheme.typography.labelMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ReportStatus.entries.forEach { rst ->
                                    FilterChip(
                                        selected = selectedReportStatus == rst,
                                        onClick = { selectedReportStatus = rst },
                                        label = { Text(rst.label) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = followUpDate,
                                onValueChange = { followUpDate = it },
                                label = { Text("Recommended Follow-Up Date / Time") },
                                placeholder = { Text("e.g., 28 Dec • 10:30 AM") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = followUpInstructions,
                                onValueChange = { followUpInstructions = it },
                                label = { Text("Authorized Follow-Up Instructions") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = doctorNotes,
                                onValueChange = { doctorNotes = it },
                                label = { Text("Doctor's Notes (Visible Read-Only to Patient)") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onUpdateStaffRecord(
                                        selectedBookingStatus.name,
                                        selectedReportStatus.name,
                                        followUpDate,
                                        followUpInstructions,
                                        doctorNotes
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("staff_save_clinical_record_button")
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Save Status & Follow-Up")
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newReportTitle,
                                    onValueChange = { newReportTitle = it },
                                    label = { Text("Publish Hospital Test Report Title") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = {
                                        val clean = newReportTitle.trim().ifBlank { "${appt.procedureName} Official Report" }
                                        onPublishReport(
                                            MedicalReport(
                                                appointmentId = appt.id,
                                                title = clean,
                                                category = "Lab Report",
                                                fileName = "${clean.replace(" ", "_")}.pdf",
                                                mimeType = "application/pdf",
                                                fileUri = "",
                                                status = selectedReportStatus.name,
                                                uploadedBy = appt.doctorName.ifBlank { "DSU Hospital Staff" },
                                                uploadedEpochMs = System.currentTimeMillis(),
                                                notes = doctorNotes.ifBlank { "Published by authorized DSU Hospital clinical team." }
                                            )
                                        )
                                        newReportTitle = ""
                                    },
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Icon(Icons.Rounded.UploadFile, contentDescription = "Publish report", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Checklist Verification Status (${plan.items.count { it.completed }}/${plan.items.size} Done)",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                items(plan.items, key = { it.id }) { item ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            CategoryIconBadge(category = item.category)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.phase.label} • ${item.formattedDueTime}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(item.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = item.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (item.uploadedFileName != null) {
                                    Spacer(Modifier.height(4.dp))
                                    Surface(shape = RoundedCornerShape(8.dp), color = StatusReadyBg) {
                                        Text(
                                            text = "Attachment: ${item.uploadedFileName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = StatusReadyFg,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = if (item.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = if (item.completed) "Done" else "Pending",
                                tint = if (item.completed) StatusReadyFg else MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
