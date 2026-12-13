package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.domain.AppointmentSlot
import com.example.domain.HospitalDoctor
import com.example.domain.NotificationTemplate
import com.example.domain.PreparationRuleEngine
import com.example.ui.theme.StatusReadyBg
import com.example.ui.theme.StatusReadyFg
import com.example.ui.theme.StatusRiskBg
import com.example.ui.theme.StatusRiskFg
import java.util.Calendar

@Composable
fun DoctorsAndSlotsAdminTab(
    doctors: List<HospitalDoctor>,
    slots: List<AppointmentSlot>,
    onSaveDoctor: (HospitalDoctor) -> Unit,
    onSaveSlot: (AppointmentSlot) -> Unit
) {
    var docName by remember { mutableStateOf("") }
    var docDept by remember { mutableStateOf("Pathology & Lab") }
    var docSpecialty by remember { mutableStateOf("") }
    var docHospital by remember { mutableStateOf("DSU Hospital") }
    var docRoom by remember { mutableStateOf("") }

    var slotDoctorName by remember(doctors) { mutableStateOf(doctors.firstOrNull()?.fullName ?: "Dr. Meera Nair") }
    var slotDept by remember(doctors) { mutableStateOf(doctors.firstOrNull()?.department ?: "Gastroenterology") }
    var slotHospital by remember(doctors) { mutableStateOf(doctors.firstOrNull()?.hospitalName ?: "DSU Hospital") }
    var slotDaysAhead by remember { mutableStateOf("2") }
    var slotHour24 by remember { mutableStateOf("10") }
    var slotLocation by remember { mutableStateOf("Tower A, 2nd Floor") }

    LazyColumn(
        modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Add Doctor Form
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MedicalServices, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Doctors & Departments (${doctors.size})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    OutlinedTextField(
                        value = docName,
                        onValueChange = { docName = it },
                        label = { Text("Doctor Full Name") },
                        placeholder = { Text("e.g., Dr. Kavya Shetty") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("admin_add_doctor_name")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = docDept,
                            onValueChange = { docDept = it },
                            label = { Text("Department") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = docHospital,
                            onValueChange = { docHospital = it },
                            label = { Text("Hospital / Wing") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = docSpecialty,
                            onValueChange = { docSpecialty = it },
                            label = { Text("Specialty") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = docRoom,
                            onValueChange = { docRoom = it },
                            label = { Text("Room / Suite") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            if (docName.isNotBlank()) {
                                onSaveDoctor(
                                    HospitalDoctor(
                                        fullName = docName.trim(),
                                        department = docDept.trim().ifBlank { "General Medicine" },
                                        specialty = docSpecialty.trim().ifBlank { "Consultant Physician" },
                                        hospitalName = docHospital.trim().ifBlank { "DSU Hospital" },
                                        roomLocation = docRoom.trim().ifBlank { "Main OPD" },
                                        availableDays = "Mon – Sat",
                                        active = true
                                    )
                                )
                                docName = ""
                                docSpecialty = ""
                                docRoom = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_save_doctor_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Doctor")
                    }
                }
            }
        }

        items(doctors, key = { it.id.ifBlank { it.fullName } }) { doc ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(doc.fullName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text(
                            text = "${doc.department} • ${doc.hospitalName} • ${doc.roomLocation}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = doc.active,
                        onCheckedChange = { onSaveDoctor(doc.copy(active = it)) }
                    )
                }
            }
        }

        // Appointment Slots Manager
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(8.dp))
                        Text("Appointment Time Slots (${slots.size})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = slotDoctorName,
                            onValueChange = { slotDoctorName = it },
                            label = { Text("Doctor") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = slotDept,
                            onValueChange = { slotDept = it },
                            label = { Text("Department") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = slotDaysAhead,
                            onValueChange = { slotDaysAhead = it.filter(Char::isDigit).take(2) },
                            label = { Text("Days Ahead") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = slotHour24,
                            onValueChange = { slotHour24 = it.filter(Char::isDigit).take(2) },
                            label = { Text("Hour (0-23)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = slotHospital,
                            onValueChange = { slotHospital = it },
                            label = { Text("Hospital") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = slotLocation,
                            onValueChange = { slotLocation = it },
                            label = { Text("Room / Suite") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = {
                            val days = slotDaysAhead.toIntOrNull()?.coerceIn(0, 60) ?: 2
                            val hr = slotHour24.toIntOrNull()?.coerceIn(6, 20) ?: 10
                            val cal = Calendar.getInstance(PreparationRuleEngine.HOSPITAL_TIME_ZONE).apply {
                                add(Calendar.DAY_OF_YEAR, days)
                                set(Calendar.HOUR_OF_DAY, hr)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }
                            val epoch = cal.timeInMillis
                            val matchingDoc = doctors.firstOrNull { it.fullName.equals(slotDoctorName.trim(), ignoreCase = true) }
                            onSaveSlot(
                                AppointmentSlot(
                                    hospitalName = slotHospital.trim().ifBlank { "DSU Hospital" },
                                    department = slotDept.trim().ifBlank { "Outpatient" },
                                    doctorId = matchingDoc?.id.orEmpty(),
                                    doctorName = slotDoctorName.trim().ifBlank { "Attending Doctor" },
                                    location = slotLocation.trim().ifBlank { "Main Campus" },
                                    slotEpochMs = epoch,
                                    dateLabel = PreparationRuleEngine.formatDateOnly(epoch),
                                    timeLabel = PreparationRuleEngine.formatTimeOnly(epoch),
                                    booked = false,
                                    bookedAppointmentId = ""
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("admin_add_slot_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Publish Open Slot")
                    }
                }
            }
        }

        items(slots, key = { it.id.ifBlank { "${it.slotEpochMs}_${it.doctorName}" } }) { slot ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${slot.dateLabel} • ${slot.timeLabel}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "${slot.doctorName} (${slot.department}) • ${slot.hospitalName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (slot.booked) StatusRiskBg else StatusReadyBg
                    ) {
                        Text(
                            text = if (slot.booked) "Booked" else "Open",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (slot.booked) StatusRiskFg else StatusReadyFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    if (slot.booked) {
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { onSaveSlot(slot.copy(booked = false, bookedAppointmentId = "")) }
                        ) {
                            Text("Reopen")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationTemplatesAdminTab(
    templates: List<NotificationTemplate>,
    onSaveTemplate: (NotificationTemplate) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 760.dp)
            .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Smart Notification Templates",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Placeholders: {procedure}, {doctor}, {hospital}, {location}, {dateTime}, {code}, {fastingSummary}, {waterSummary}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        items(templates, key = { it.id.ifBlank { it.stageKey } }) { tpl ->
            var title by remember(tpl) { mutableStateOf(tpl.title) }
            var body by remember(tpl) { mutableStateOf(tpl.bodyTemplate) }
            var enabled by remember(tpl) { mutableStateOf(tpl.enabled) }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tpl.stageKey,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Switch(checked = enabled, onCheckedChange = { enabled = it })
                    }
                    HorizontalDivider()
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Template Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("Message Body Template") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSaveTemplate(
                                tpl.copy(
                                    title = title.trim(),
                                    bodyTemplate = body.trim(),
                                    enabled = enabled
                                )
                            )
                        },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save Template")
                    }
                }
            }
        }
    }
}
