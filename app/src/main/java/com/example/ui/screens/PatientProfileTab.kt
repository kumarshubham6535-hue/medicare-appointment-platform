package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ContactPhone
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MedicalInformation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.MedicalReport
import com.example.domain.PatientProfile
import com.example.domain.PreparationRuleEngine
import com.example.ui.components.ReportStatusBadge

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PatientProfileTabContent(
    profile: PatientProfile,
    reports: List<MedicalReport>,
    onSaveProfile: (PatientProfile) -> Unit,
    onUploadReportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onSaveProfile(profile.copy(photoUri = uri.toString()))
        }
    }

    val ageYears = profile.calculatedAgeYears()
    val completionPct = profile.completionPercent()
    val lastUpdatedLabel = PreparationRuleEngine.formatDateTime(profile.lastUpdatedEpochMs)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header + Photo + Completion Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        if (profile.photoUri.isNotBlank()) {
                            AsyncImage(
                                model = profile.photoUri,
                                contentDescription = "Patient profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "Default patient avatar",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.fullName.ifBlank { "Patient Profile" },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        )
                        val meta = buildList {
                            if (ageYears != null) add("$ageYears yrs")
                            if (profile.gender.isNotBlank()) add(profile.gender)
                            if (profile.bloodGroup.isNotBlank()) add("Blood ${profile.bloodGroup}")
                        }.joinToString(" • ")
                        if (meta.isNotBlank()) {
                            Text(
                                text = meta,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "Last updated: $lastUpdatedLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Profile Completion Indicator
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Profile Completion",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            text = "$completionPct%",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (completionPct / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showEditDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_patient_profile_button")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Profile")
                    }
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("change_profile_photo_button")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = "Update profile photo", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Photo")
                    }
                }
            }
        }

        // Personal Information Card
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
                    Icon(
                        imageVector = Icons.Rounded.ContactPhone,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Personal Information",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                HorizontalDivider()
                ProfileInfoRow("Full Name", profile.fullName)
                ProfileInfoRow("Date of Birth", "${profile.dateOfBirth.ifBlank { "Not set" }}${if (ageYears != null) " (Age: $ageYears)" else ""}")
                ProfileInfoRow("Gender", profile.gender)
                ProfileInfoRow("Mobile Number", profile.mobileNumber)
                ProfileInfoRow("Email Address", profile.email)
                ProfileInfoRow("Residential Address", profile.residentialAddress)
                ProfileInfoRow(
                    "Emergency Contact",
                    listOf(profile.emergencyContactName, profile.emergencyContactNumber)
                        .filter { it.isNotBlank() }
                        .joinToString(" • ")
                )
            }
        }

        // Medical Information Card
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
                    Icon(
                        imageVector = Icons.Rounded.MedicalInformation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Medical Information",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                HorizontalDivider()
                ProfileInfoRow("Blood Group", profile.bloodGroup)
                ProfileInfoRow("Known Allergies", profile.knownAllergies)
                ProfileInfoRow(
                    "Existing Medical Conditions",
                    profile.existingConditions.joinToString(", ").ifBlank { "None recorded" }
                )
                ProfileInfoRow(
                    "Current Medications",
                    profile.currentMedications.joinToString(", ").ifBlank { "None recorded" }
                )
                ProfileInfoRow("Previous Surgeries", profile.previousSurgeries)
                ProfileInfoRow("Medical History", profile.medicalHistory)
                ProfileInfoRow("Family Medical History", profile.familyMedicalHistory)
            }
        }

        // Authorized Doctor's Notes (Read-only for Patient)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Read-only doctor notes",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Doctor's Notes (Authorized Staff Only)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Text(
                    text = profile.doctorNotes.ifBlank { "No doctor's notes have been added yet." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Previous Test Reports Preview + Upload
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Previous Test Reports (${reports.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                    OutlinedButton(
                        onClick = onUploadReportClick,
                        modifier = Modifier.testTag("profile_upload_report_button")
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Upload")
                    }
                }
                if (reports.isEmpty()) {
                    Text(
                        text = "No medical reports uploaded yet. Upload previous PDF or image lab reports for faster clinical review.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    reports.take(4).forEach { rep ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rep.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                                    )
                                    Text(
                                        text = "${rep.fileName} • ${rep.uploadedBy}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                ReportStatusBadge(rep.parsedStatus())
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditPatientProfileDialog(
            initial = profile,
            onDismiss = { showEditDialog = false },
            onSave = { updated ->
                onSaveProfile(updated)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value.ifBlank { "Not provided" },
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditPatientProfileDialog(
    initial: PatientProfile,
    onDismiss: () -> Unit,
    onSave: (PatientProfile) -> Unit
) {
    var fullName by remember { mutableStateOf(initial.fullName) }
    var dob by remember { mutableStateOf(initial.dateOfBirth) }
    var gender by remember { mutableStateOf(initial.gender) }
    var mobile by remember { mutableStateOf(initial.mobileNumber) }
    var email by remember { mutableStateOf(initial.email) }
    var address by remember { mutableStateOf(initial.residentialAddress) }
    var emergencyName by remember { mutableStateOf(initial.emergencyContactName) }
    var emergencyNumber by remember { mutableStateOf(initial.emergencyContactNumber) }
    var bloodGroup by remember { mutableStateOf(initial.bloodGroup) }
    var allergies by remember { mutableStateOf(initial.knownAllergies) }
    var conditionsCsv by remember { mutableStateOf(initial.existingConditions.joinToString(", ")) }
    var medsCsv by remember { mutableStateOf(initial.currentMedications.joinToString(", ")) }
    var surgeries by remember { mutableStateOf(initial.previousSurgeries) }
    var medHistory by remember { mutableStateOf(initial.medicalHistory) }
    var familyHistory by remember { mutableStateOf(initial.familyMedicalHistory) }

    val previewAge = PreparationRuleEngine.calculateAgeFromDob(dob)
    val bloodGroups = listOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-")
    val genders = listOf("Female", "Male", "Other")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Patient Health Profile") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_profile_name_input")
                )
                OutlinedTextField(
                    value = dob,
                    onValueChange = { dob = it },
                    label = { Text("Date of Birth (YYYY-MM-DD)") },
                    supportingText = {
                        Text(
                            if (previewAge != null) "Auto-calculated Age: $previewAge years"
                            else "Enter YYYY-MM-DD to auto-calculate age"
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_profile_dob_input")
                )
                Text("Gender", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    genders.forEach { g ->
                        FilterChip(
                            selected = gender.equals(g, ignoreCase = true),
                            onClick = { gender = g },
                            label = { Text(g) }
                        )
                    }
                }
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text("Mobile Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Residential Address") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = emergencyName,
                    onValueChange = { emergencyName = it },
                    label = { Text("Emergency Contact Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = emergencyNumber,
                    onValueChange = { emergencyNumber = it },
                    label = { Text("Emergency Contact Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bloodtype, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Blood Group", style = MaterialTheme.typography.labelMedium)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    bloodGroups.forEach { bg ->
                        FilterChip(
                            selected = bloodGroup.equals(bg, ignoreCase = true),
                            onClick = { bloodGroup = bg },
                            label = { Text(bg) }
                        )
                    }
                }
                OutlinedTextField(
                    value = allergies,
                    onValueChange = { allergies = it },
                    label = { Text("Known Allergies") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = conditionsCsv,
                    onValueChange = { conditionsCsv = it },
                    label = { Text("Existing Conditions (comma-separated)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = medsCsv,
                    onValueChange = { medsCsv = it },
                    label = { Text("Current Medications (comma-separated)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = surgeries,
                    onValueChange = { surgeries = it },
                    label = { Text("Previous Surgeries") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = medHistory,
                    onValueChange = { medHistory = it },
                    label = { Text("Medical History") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = familyHistory,
                    onValueChange = { familyHistory = it },
                    label = { Text("Family Medical History") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = fullName.trim().ifBlank { initial.fullName.ifBlank { "Patient" } }
                    val parsedConds = conditionsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val parsedMeds = medsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    onSave(
                        initial.copy(
                            fullName = cleanName,
                            dateOfBirth = dob.trim(),
                            gender = gender.trim(),
                            mobileNumber = mobile.trim(),
                            email = email.trim(),
                            residentialAddress = address.trim(),
                            emergencyContactName = emergencyName.trim(),
                            emergencyContactNumber = emergencyNumber.trim(),
                            bloodGroup = bloodGroup.trim(),
                            knownAllergies = allergies.trim(),
                            existingConditions = parsedConds,
                            currentMedications = parsedMeds,
                            previousSurgeries = surgeries.trim(),
                            medicalHistory = medHistory.trim(),
                            familyMedicalHistory = familyHistory.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("save_patient_profile_button")
            ) {
                Text("Save Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
