package com.example.data

import android.content.Context
import com.example.R
import com.example.domain.Appointment
import com.example.domain.AuditLog
import com.example.domain.LabTestDefinition
import com.example.domain.ProcedureRule
import com.example.domain.SeedData
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PreVisitFirestoreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Staff sign-in with Google is required before accessing Firestore.")
        }
        return uid
    }

    fun observeAppointments(): Flow<List<Appointment>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/appointments"
        emitAll(
            db.collection("users").document(uid).collection("appointments")
                .snapshots()
                .map { snap ->
                    snap.toObjects(Appointment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.appointmentEpochMs }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeProcedureRules(): Flow<List<ProcedureRule>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/procedure_rules"
        emitAll(
            db.collection("users").document(uid).collection("procedure_rules")
                .snapshots()
                .map { snap ->
                    snap.toObjects(ProcedureRule::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.procedureName }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAuditLogs(): Flow<List<AuditLog>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/audit_logs"
        emitAll(
            db.collection("users").document(uid).collection("audit_logs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLabTests(): Flow<List<LabTestDefinition>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/lab_tests"
        emitAll(
            db.collection("users").document(uid).collection("lab_tests")
                .snapshots()
                .map { snap ->
                    snap.toObjects(LabTestDefinition::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.displayName }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun seedDemoDataIfEmpty(): Result<Unit> {
        var currentPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val rulesCol = db.collection("users").document(uid).collection("procedure_rules")
            currentPath = rulesCol.path
            val existingRules = rulesCol.limit(1).get().await()
            if (existingRules.isEmpty) {
                val batch = db.batch()
                SeedData.defaultProcedureRules(uid).forEach { rule ->
                    val docRef = rulesCol.document(rule.procedureCode)
                    batch.set(docRef, rule.toCreateMap(uid))
                }
                val apptCol = db.collection("users").document(uid).collection("appointments")
                SeedData.defaultAppointments(uid).forEach { appt ->
                    val docRef = apptCol.document(appt.id)
                    batch.set(docRef, appt.toCreateMap(uid))
                }
                val auditCol = db.collection("users").document(uid).collection("audit_logs")
                SeedData.defaultAuditLogs(uid).forEach { log ->
                    val docRef = auditCol.document(log.id)
                    batch.set(docRef, log.toCreateMap(uid))
                }
                batch.commit().await()
            }

            // Seed any missing Lab Test Catalog entries without overwriting admin-edited tests
            val labTestsCol = db.collection("users").document(uid).collection("lab_tests")
            currentPath = labTestsCol.path
            val existingLabTestIds = labTestsCol.get().await().documents.map { it.id }.toSet()
            val missingTests = SeedData.missingLabTests(
                existingIds = existingLabTestIds,
                seedTests = SeedData.defaultLabTests(uid)
            )
            if (missingTests.isNotEmpty()) {
                val labBatch = db.batch()
                missingTests.forEach { test ->
                    val docRef = labTestsCol.document(test.testCode)
                    labBatch.set(docRef, test.toCreateMap(uid))
                }
                labBatch.commit().await()
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun createAppointment(appointment: Appointment): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/appointments"
        return try {
            val uid = requireUserId()
            val colRef = db.collection("users").document(uid).collection("appointments")
            val docRef = colRef.document()
            docPath = docRef.path
            docRef.set(appointment.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePatientProgress(
        appointmentId: String,
        portalOpened: Boolean,
        completedItemIds: List<String>,
        uploadedDocuments: List<String>,
        language: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/appointments/$appointmentId"
        return try {
            val uid = requireUserId()
            require(appointmentId.isNotBlank()) { "Appointment ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("appointments").document(appointmentId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "portalOpened" to portalOpened,
                    "completedItemIds" to completedItemIds.take(80),
                    "uploadedDocuments" to uploadedDocuments.take(30),
                    "language" to language,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitRescheduleRequest(
        appointmentId: String,
        requested: Boolean,
        reason: String,
        preferredSlot: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/appointments/$appointmentId"
        return try {
            val uid = requireUserId()
            require(appointmentId.isNotBlank()) { "Appointment ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("appointments").document(appointmentId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "rescheduleRequested" to requested,
                    "rescheduleReason" to reason.take(400),
                    "reschedulePreferredSlot" to preferredSlot.take(120),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun logStaffReminder(
        appointmentId: String,
        newCount: Int,
        note: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/appointments/$appointmentId"
        return try {
            val uid = requireUserId()
            require(appointmentId.isNotBlank()) { "Appointment ID cannot be blank" }
            val docRef = db.collection("users").document(uid).collection("appointments").document(appointmentId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "remindersSentCount" to newCount.coerceIn(0, 100),
                    "lastReminderNote" to note.take(240),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProcedureRule(
        rule: ProcedureRule,
        actorName: String,
        changeSummary: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/procedure_rules/${rule.id}"
        return try {
            val uid = requireUserId()
            val ruleId = rule.id.ifBlank { rule.procedureCode }
            require(ruleId.isNotBlank()) { "Rule ID cannot be blank" }
            val ruleRef = db.collection("users").document(uid).collection("procedure_rules").document(ruleId)
            docPath = ruleRef.path

            val existing = ruleRef.get().await()
            if (existing.exists()) {
                ruleRef.update(
                    mapOf(
                        "procedureName" to rule.procedureName.take(120),
                        "department" to rule.department.take(100),
                        "fastingNoFoodHours" to rule.fastingNoFoodHours.coerceIn(0, 72),
                        "fastingWaterUntilHours" to rule.fastingWaterUntilHours.coerceIn(0, 48),
                        "fastingNote" to rule.fastingNote.take(400),
                        "requiredLabs" to rule.requiredLabs.take(15),
                        "medicationRules" to rule.medicationRules.take(20),
                        "requiredDocuments" to rule.requiredDocuments.take(20),
                        "logistics" to rule.logistics.take(20),
                        "arriveEarlyMinutes" to rule.arriveEarlyMinutes.coerceIn(0, 240),
                        "escortRequired" to rule.escortRequired,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ruleRef.set(rule.toCreateMap(uid)).await()
            }

            val logRef = db.collection("users").document(uid).collection("audit_logs").document()
            docPath = logRef.path
            val auditLog = AuditLog(
                userId = uid,
                actorName = actorName.ifBlank { "Clinical Admin" }.take(100),
                procedureCode = rule.procedureCode.take(64),
                procedureName = rule.procedureName.take(120),
                changeSummary = changeSummary.take(500)
            )
            logRef.set(auditLog.toCreateMap(uid)).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateLabTestDefinition(
        test: LabTestDefinition,
        actorName: String,
        changeSummary: String
    ): Result<Unit> {
        val cleanCode = test.testCode.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
        val testId = test.id.ifBlank { cleanCode }
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/lab_tests/$testId"
        return try {
            val uid = requireUserId()
            require(testId.isNotBlank()) { "Lab test code cannot be blank" }
            val testRef = db.collection("users").document(uid).collection("lab_tests").document(testId)
            docPath = testRef.path

            val minWake = test.wakeToDrawMinHours.coerceIn(0, 12)
            val maxWake = test.wakeToDrawMaxHours.coerceIn(minWake, 12)
            val cleanAliases = test.aliases.map { it.trim().take(80) }.filter { it.isNotEmpty() }.take(15)

            val existing = testRef.get().await()
            if (existing.exists()) {
                testRef.update(
                    mapOf(
                        "displayName" to test.displayName.trim().take(120).ifBlank { testId },
                        "aliases" to cleanAliases,
                        "fastingPolicy" to test.parsedFastingPolicy().name,
                        "fastingHours" to test.fastingHours.coerceIn(0, 72),
                        "waterAllowed" to test.waterAllowed,
                        "collectionWindow" to test.parsedCollectionWindow().name,
                        "wakeToDrawMinHours" to minWake,
                        "wakeToDrawMaxHours" to maxWake,
                        "requiresClinicalIndication" to test.requiresClinicalIndication,
                        "patientNote" to test.patientNote.trim().take(400),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                testRef.set(test.copy(testCode = cleanCode).toCreateMap(uid)).await()
            }

            val logRef = db.collection("users").document(uid).collection("audit_logs").document()
            docPath = logRef.path
            val auditLog = AuditLog(
                userId = uid,
                actorName = actorName.ifBlank { "Clinical Admin" }.take(100),
                procedureCode = cleanCode.take(64),
                procedureName = "Lab Test: ${test.displayName.trim().ifBlank { cleanCode }}".take(120),
                changeSummary = changeSummary.take(500)
            )
            logRef.set(auditLog.toCreateMap(uid)).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private fun Appointment.toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "accessCode" to accessCode.take(24).ifBlank { "PV-1000" },
        "patientName" to patientName.take(120).ifBlank { "Patient" },
        "patientAge" to patientAge.coerceIn(0, 125),
        "patientDob" to patientDob.take(20).ifBlank { "1970-01-01" },
        "patientPhone" to patientPhone.take(25).ifBlank { "9999999999" },
        "language" to language,
        "procedureId" to procedureId.take(64),
        "procedureName" to procedureName.take(120),
        "testCodes" to testCodes.map { it.trim().take(64) }.filter { it.isNotEmpty() }.take(20),
        "appointmentEpochMs" to appointmentEpochMs.coerceAtLeast(1L),
        "department" to department.take(100).ifBlank { "Outpatient" },
        "doctorName" to doctorName.take(100).ifBlank { "Attending Physician" },
        "medications" to medications.take(25),
        "conditions" to conditions.take(25),
        "allergies" to allergies.take(300),
        "pregnantStatus" to pregnantStatus,
        "mobilityNeeds" to mobilityNeeds.take(200),
        "portalOpened" to portalOpened,
        "completedItemIds" to completedItemIds.take(80),
        "uploadedDocuments" to uploadedDocuments.take(30),
        "rescheduleRequested" to rescheduleRequested,
        "rescheduleReason" to rescheduleReason.take(400),
        "reschedulePreferredSlot" to reschedulePreferredSlot.take(120),
        "remindersSentCount" to remindersSentCount.coerceIn(0, 100),
        "lastReminderNote" to lastReminderNote.take(240),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun ProcedureRule.toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "procedureCode" to procedureCode.take(64),
        "procedureName" to procedureName.take(120),
        "department" to department.take(100),
        "fastingNoFoodHours" to fastingNoFoodHours.coerceIn(0, 72),
        "fastingWaterUntilHours" to fastingWaterUntilHours.coerceIn(0, 48),
        "fastingNote" to fastingNote.take(400),
        "requiredLabs" to requiredLabs.take(15),
        "medicationRules" to medicationRules.take(20),
        "requiredDocuments" to requiredDocuments.take(20),
        "logistics" to logistics.take(20),
        "arriveEarlyMinutes" to arriveEarlyMinutes.coerceIn(0, 240),
        "escortRequired" to escortRequired,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun LabTestDefinition.toCreateMap(uid: String): Map<String, Any> {
        val minWake = wakeToDrawMinHours.coerceIn(0, 12)
        val maxWake = wakeToDrawMaxHours.coerceIn(minWake, 12)
        val cleanCode = testCode.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(64)
        return mapOf(
            "userId" to uid,
            "testCode" to cleanCode,
            "displayName" to displayName.trim().take(120).ifBlank { cleanCode },
            "aliases" to aliases.map { it.trim().take(80) }.filter { it.isNotEmpty() }.take(15),
            "fastingPolicy" to parsedFastingPolicy().name,
            "fastingHours" to fastingHours.coerceIn(0, 72),
            "waterAllowed" to waterAllowed,
            "collectionWindow" to parsedCollectionWindow().name,
            "wakeToDrawMinHours" to minWake,
            "wakeToDrawMaxHours" to maxWake,
            "requiresClinicalIndication" to requiresClinicalIndication,
            "patientNote" to patientNote.trim().take(400),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    private fun AuditLog.toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "actorName" to actorName.take(100),
        "procedureCode" to procedureCode.take(64),
        "procedureName" to procedureName.take(120),
        "changeSummary" to changeSummary.take(500),
        "createdAt" to FieldValue.serverTimestamp()
    )
}
