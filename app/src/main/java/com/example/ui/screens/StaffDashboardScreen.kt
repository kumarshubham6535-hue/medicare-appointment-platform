package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.AppointmentStatus
import com.example.domain.PatientPreparationPlan
import com.example.domain.PreparationRuleEngine
import com.example.domain.ReadinessStatus
import com.example.domain.StaffAnalytics
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.ReadinessBadge
import com.example.ui.components.SafetyBannerCard
import com.example.ui.theme.StatusPartialBg
import com.example.ui.theme.StatusPartialFg
import com.example.ui.theme.StatusReadyBg
import com.example.ui.theme.StatusReadyFg
import com.example.ui.theme.StatusRiskBg
import com.example.ui.theme.StatusRiskFg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffDashboardScreen(
    staffName: String?,
    plans: List<PatientPreparationPlan>,
    analytics: StaffAnalytics,
    syncError: String?,
    onDismissSyncError: () -> Unit,
    onOpenPatientDetail: (appointmentId: String) -> Unit,
    onOpenCreateAppointment: () -> Unit,
    onOpenRuleEditor: () -> Unit,
    onSendReminder: (appointmentId: String, note: String) -> Unit,
    onSignOut: () -> Unit,
    onBackToLanding: () -> Unit
) {
    var statusFilter by remember { mutableStateOf<ReadinessStatus?>(null) }
    var callTargetPlan by remember { mutableStateOf<PatientPreparationPlan?>(null) }

    val filteredPlans = remember(plans, statusFilter) {
        val base = if (statusFilter == null) plans else plans.filter { it.readinessStatus == statusFilter }
        base.sortedWith(
            compareBy<PatientPreparationPlan> {
                when (it.readinessStatus) {
                    ReadinessStatus.AT_RISK -> 0
                    ReadinessStatus.NOT_OPENED -> 1
                    ReadinessStatus.PARTIALLY_READY -> 2
                    ReadinessStatus.READY -> 3
                }
            }.thenBy { it.appointment.appointmentEpochMs }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Staff Readiness Dashboard", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = staffName?.takeIf { it.isNotBlank() } ?: "Nurse Coordinator",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackToLanding,
                        modifier = Modifier.testTag("staff_dashboard_home")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Home")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onOpenRuleEditor,
                        modifier = Modifier.testTag("staff_open_rules_button")
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = "Rule Editor & Audit Log")
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier.testTag("staff_sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign out")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onOpenCreateAppointment,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("New Appointment") },
                modifier = Modifier.testTag("fab_new_appointment"),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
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
                    .widthIn(max = 840.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (syncError != null) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Sync notice: $syncError",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onDismissSyncError) { Text("Dismiss") }
                            }
                        }
                    }
                }

                item { SafetyBannerCard() }

                // Analytics Grid
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AnalyticsMetricCard(
                            label = "Ready (24-48h)",
                            value = "${analytics.readyPercentWithin24h}%",
                            accentBg = StatusReadyBg,
                            accentFg = StatusReadyFg,
                            modifier = Modifier.weight(1f)
                        )
                        AnalyticsMetricCard(
                            label = "Est. Cancellations Avoided",
                            value = "${analytics.estimatedCancellationsAvoided}",
                            accentBg = MaterialTheme.colorScheme.primaryContainer,
                            accentFg = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        AnalyticsMetricCard(
                            label = "At-Risk Flagged",
                            value = "${analytics.highRiskCount}",
                            accentBg = StatusRiskBg,
                            accentFg = StatusRiskFg,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Booking Statistics Strip
                item {
                    val confirmedCount = plans.count {
                        val st = it.appointment.parsedBookingStatus()
                        st == AppointmentStatus.CONFIRMED || st == AppointmentStatus.RESCHEDULED || st == AppointmentStatus.PENDING
                    }
                    val completedCount = plans.count { it.appointment.parsedBookingStatus() == AppointmentStatus.COMPLETED }
                    val cancelledCount = plans.count { it.appointment.parsedBookingStatus() == AppointmentStatus.CANCELLED }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Booking Stats", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            Text(
                                text = "Active: $confirmedCount • Completed: $completedCount • Cancelled: $cancelledCount",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Most Commonly Missed Items Card
                if (analytics.topMissedItems.isNotEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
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
                                    Text(
                                        text = "Most Commonly Missed Prep Items",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    TextButton(onClick = onOpenRuleEditor) {
                                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Edit Rules")
                                    }
                                }
                                analytics.topMissedItems.forEach { (label, count) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "$count pending",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = StatusPartialFg
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Filter Chips
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = statusFilter == null,
                                onClick = { statusFilter = null },
                                label = { Text("All (${plans.size})") }
                            )
                        }
                        items(ReadinessStatus.entries) { status ->
                            val count = plans.count { it.readinessStatus == status }
                            FilterChip(
                                selected = statusFilter == status,
                                onClick = { statusFilter = if (statusFilter == status) null else status },
                                label = { Text("${status.label} ($count)") },
                                modifier = Modifier.testTag("filter_status_${status.name}")
                            )
                        }
                    }
                }

                // Patient Readiness List
                items(filteredPlans, key = { it.appointment.id }) { plan ->
                    StaffAppointmentCard(
                        plan = plan,
                        onOpenDetail = { onOpenPatientDetail(plan.appointment.id) },
                        onSendReminder = {
                            onSendReminder(
                                plan.appointment.id,
                                "One-click WhatsApp/SMS reminder sent (${plan.readinessPercent}% ready)"
                            )
                        },
                        onCallPatient = { callTargetPlan = plan }
                    )
                }
            }
        }
    }

    val callTarget = callTargetPlan
    if (callTarget != null) {
        val appt = callTarget.appointment
        AlertDialog(
            onDismissRequest = { callTargetPlan = null },
            title = { Text("Call ${appt.patientName} (Simulated)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Phone: ${appt.patientPhone}\nLanguage: ${appt.parsedLanguage().displayName}\nProcedure: ${appt.procedureName}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (callTarget.riskFlags.isNotEmpty()) {
                        Surface(shape = RoundedCornerShape(10.dp), color = StatusRiskBg) {
                            Text(
                                text = "Talking points: ${callTarget.riskFlags.joinToString("; ") { it.reason }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusRiskFg,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSendReminder(appt.id, "Nurse phone outreach logged (${appt.patientPhone})")
                        callTargetPlan = null
                    }
                ) {
                    Text("Log Call Completed")
                }
            },
            dismissButton = {
                TextButton(onClick = { callTargetPlan = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun AnalyticsMetricCard(
    label: String,
    value: String,
    accentBg: Color,
    accentFg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = accentBg
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = accentFg
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = accentFg.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
private fun StaffAppointmentCard(
    plan: PatientPreparationPlan,
    onOpenDetail: () -> Unit,
    onSendReminder: () -> Unit,
    onCallPatient: () -> Unit
) {
    val appt = plan.appointment
    val isHighRisk = plan.readinessStatus == ReadinessStatus.AT_RISK

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("staff_appt_card_${appt.accessCode}")
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpenDetail),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isHighRisk) 1.5.dp else 1.dp,
            color = if (isHighRisk) StatusRiskFg.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${appt.patientName} (${appt.patientAge}y)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${appt.procedureName} • ${PreparationRuleEngine.formatDateTime(appt.appointmentEpochMs)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${appt.doctorName} • ${appt.department} • ${appt.parsedLanguage().displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BookingStatusBadge(status = appt.parsedBookingStatus())
                    ReadinessBadge(status = plan.readinessStatus)
                }
            }

            // Progress bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Checklist Progress",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${plan.readinessPercent}% (${plan.items.count { it.completed }}/${plan.items.size})",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
                LinearProgressIndicator(
                    progress = { plan.readinessPercent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = when (plan.readinessStatus) {
                        ReadinessStatus.READY -> StatusReadyFg
                        ReadinessStatus.AT_RISK -> StatusRiskFg
                        ReadinessStatus.PARTIALLY_READY -> MaterialTheme.colorScheme.primary
                        ReadinessStatus.NOT_OPENED -> MaterialTheme.colorScheme.outline
                    }
                )
            }

            // Auto-flagged risk warnings
            plan.riskFlags.forEach { flag ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (flag.severity == com.example.domain.RiskSeverity.CRITICAL) StatusRiskBg else StatusPartialBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = "High risk flag",
                            tint = if (flag.severity == com.example.domain.RiskSeverity.CRITICAL) StatusRiskFg else StatusPartialFg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = flag.reason,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (flag.severity == com.example.domain.RiskSeverity.CRITICAL) StatusRiskFg else StatusPartialFg
                        )
                    }
                }
            }

            // Quick Staff Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onSendReminder,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("staff_remind_${appt.accessCode}"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Send Reminder", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onCallPatient,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("staff_call_${appt.accessCode}"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Call Patient", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
