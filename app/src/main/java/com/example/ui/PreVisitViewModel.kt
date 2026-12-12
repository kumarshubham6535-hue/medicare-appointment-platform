package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GeminiExplainerRepository
import com.example.data.PreVisitFirestoreRepository
import com.example.domain.Appointment
import com.example.domain.AuditLog
import com.example.domain.ChecklistItem
import com.example.domain.LabTestDefinition
import com.example.domain.PatientLanguage
import com.example.domain.PatientPreparationPlan
import com.example.domain.PreparationRuleEngine
import com.example.domain.ProcedureRule
import com.example.domain.SeedData
import com.example.domain.StaffAnalytics
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "PreVisitViewModel"

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Streaming(val text: String) : AiResponseState
    data class Success(val text: String) : AiResponseState
    data class Error(val message: String) : AiResponseState
}

data class QaMessage(
    val isFromPatient: Boolean,
    val text: String
)

class PreVisitViewModel(
    val currentUserId: String?,
    val currentUserDisplayName: String?,
    private val firestoreRepository: PreVisitFirestoreRepository?,
    private val geminiRepository: GeminiExplainerRepository = GeminiExplainerRepository()
) : ViewModel() {

    private val localAppointments = MutableStateFlow(SeedData.defaultAppointments("demo"))
    private val localRules = MutableStateFlow(SeedData.defaultProcedureRules("demo"))
    private val localLabTests = MutableStateFlow(SeedData.defaultLabTests("demo"))
    private val localAuditLogs = MutableStateFlow(SeedData.defaultAuditLogs("demo"))

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _explainState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val explainState: StateFlow<AiResponseState> = _explainState.asStateFlow()

    private val _explainTargetItem = MutableStateFlow<ChecklistItem?>(null)
    val explainTargetItem: StateFlow<ChecklistItem?> = _explainTargetItem.asStateFlow()

    private val _qaState = MutableStateFlow<AiResponseState>(AiResponseState.Idle)
    val qaState: StateFlow<AiResponseState> = _qaState.asStateFlow()

    private val _qaHistory = MutableStateFlow<List<QaMessage>>(emptyList())
    val qaHistory: StateFlow<List<QaMessage>> = _qaHistory.asStateFlow()

    private var explainJob: Job? = null
    private var qaJob: Job? = null

    val rules: StateFlow<List<ProcedureRule>> =
        if (currentUserId != null && firestoreRepository != null) {
            firestoreRepository.observeProcedureRules()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _syncError.value = (firestoreError ?: error).localizedMessage ?: "Failed to sync rules"
                    emit(localRules.value)
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), localRules.value)
        } else {
            localRules.asStateFlow()
        }

    val appointments: StateFlow<List<Appointment>> =
        if (currentUserId != null && firestoreRepository != null) {
            firestoreRepository.observeAppointments()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _syncError.value = (firestoreError ?: error).localizedMessage ?: "Failed to sync appointments"
                    emit(localAppointments.value)
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), localAppointments.value)
        } else {
            localAppointments.asStateFlow()
        }

    val auditLogs: StateFlow<List<AuditLog>> =
        if (currentUserId != null && firestoreRepository != null) {
            firestoreRepository.observeAuditLogs()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _syncError.value = (firestoreError ?: error).localizedMessage ?: "Failed to sync audit logs"
                    emit(localAuditLogs.value)
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), localAuditLogs.value)
        } else {
            localAuditLogs.asStateFlow()
        }

    val labTests: StateFlow<List<LabTestDefinition>> =
        if (currentUserId != null && firestoreRepository != null) {
            firestoreRepository.observeLabTests()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    _syncError.value = (firestoreError ?: error).localizedMessage ?: "Failed to sync lab test catalog"
                    emit(localLabTests.value)
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), localLabTests.value)
        } else {
            localLabTests.asStateFlow()
        }

    val preparationPlans: StateFlow<List<PatientPreparationPlan>> =
        combine(appointments, rules, labTests) { apptList, ruleList, labTestList ->
            val ruleMap = ruleList.associateBy { it.procedureCode }
            val fallbackRules = SeedData.defaultProcedureRules().associateBy { it.procedureCode }
            val mergedLabCatalog = SeedData.defaultLabTests().associateBy { it.testCode } +
                labTestList.associateBy { it.testCode }
            val now = System.currentTimeMillis()
            apptList.map { appt ->
                val rule = ruleMap[appt.procedureId]
                    ?: fallbackRules[appt.procedureId]
                    ?: fallbackRules.values.first()
                PreparationRuleEngine.generatePlan(
                    appointment = appt,
                    rule = rule,
                    nowEpochMs = now,
                    labTestCatalog = mergedLabCatalog
                )
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val staffAnalytics: StateFlow<StaffAnalytics> =
        combine(preparationPlans) { arr ->
            PreparationRuleEngine.computeAnalytics(arr[0])
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            StaffAnalytics(0, 0, 0, 0, 0, emptyList())
        )

    init {
        if (currentUserId != null && firestoreRepository != null) {
            viewModelScope.launch {
                val res = firestoreRepository.seedDemoDataIfEmpty()
                res.onFailure { e ->
                    _syncError.value = e.localizedMessage ?: "Cloud initialization issue"
                }
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun clearSyncError() {
        _syncError.value = null
    }

    fun verifyPatient(phone: String, dob: String): Appointment? {
        val cleanPhone = phone.filter { it.isDigit() }
        val cleanDob = dob.trim()
        return appointments.value.firstOrNull { appt ->
            val apptPhone = appt.patientPhone.filter { it.isDigit() }
            (apptPhone == cleanPhone || apptPhone.endsWith(cleanPhone) && cleanPhone.length >= 6) &&
                appt.patientDob.equals(cleanDob, ignoreCase = true)
        }
    }

    fun findAppointmentById(id: String): Appointment? =
        appointments.value.firstOrNull { it.id == id }

    fun markPortalOpened(appointmentId: String) {
        val appt = findAppointmentById(appointmentId) ?: return
        if (appt.portalOpened) return
        updateProgressInternal(
            appt = appt,
            portalOpened = true,
            completedIds = appt.completedItemIds,
            uploadedDocs = appt.uploadedDocuments,
            language = appt.language
        )
    }

    fun toggleChecklistItem(appointmentId: String, itemId: String) {
        val appt = findAppointmentById(appointmentId) ?: return
        val updated = if (itemId in appt.completedItemIds) {
            appt.completedItemIds - itemId
        } else {
            appt.completedItemIds + itemId
        }
        updateProgressInternal(
            appt = appt,
            portalOpened = true,
            completedIds = updated,
            uploadedDocs = appt.uploadedDocuments,
            language = appt.language
        )
    }

    fun attachDocument(appointmentId: String, itemId: String, fileName: String) {
        val appt = findAppointmentById(appointmentId) ?: return
        val filteredDocs = appt.uploadedDocuments.filterNot { it.startsWith("$itemId|") }
        val newEntry = "$itemId|${fileName.replace("|", "_")}|${System.currentTimeMillis()}"
        val updatedDocs = filteredDocs + newEntry
        val updatedCompleted = if (itemId in appt.completedItemIds) {
            appt.completedItemIds
        } else {
            appt.completedItemIds + itemId
        }
        updateProgressInternal(
            appt = appt,
            portalOpened = true,
            completedIds = updatedCompleted,
            uploadedDocs = updatedDocs,
            language = appt.language
        )
        _snackbarMessage.value = "Uploaded $fileName for verification."
    }

    fun updatePatientLanguage(appointmentId: String, language: PatientLanguage) {
        val appt = findAppointmentById(appointmentId) ?: return
        updateProgressInternal(
            appt = appt,
            portalOpened = true,
            completedIds = appt.completedItemIds,
            uploadedDocs = appt.uploadedDocuments,
            language = language.name
        )
    }

    private fun updateProgressInternal(
        appt: Appointment,
        portalOpened: Boolean,
        completedIds: List<String>,
        uploadedDocs: List<String>,
        language: String
    ) {
        if (currentUserId != null && firestoreRepository != null) {
            viewModelScope.launch {
                val result = firestoreRepository.updatePatientProgress(
                    appointmentId = appt.id,
                    portalOpened = portalOpened,
                    completedItemIds = completedIds,
                    uploadedDocuments = uploadedDocs,
                    language = language
                )
                result.onFailure { e ->
                    _snackbarMessage.value = e.localizedMessage ?: "Unable to sync progress."
                }
            }
        } else {
            localAppointments.value = localAppointments.value.map { item ->
                if (item.id == appt.id) {
                    item.copy(
                        portalOpened = portalOpened,
                        completedItemIds = completedIds,
                        uploadedDocuments = uploadedDocs,
                        language = language
                    )
                } else {
                    item
                }
            }
        }
    }

    fun submitRescheduleRequest(appointmentId: String, reason: String, preferredSlot: String) {
        val cleanReason = reason.trim().ifBlank { "Unable to follow preparation instructions" }
        val cleanSlot = preferredSlot.trim().ifBlank { "Next available morning slot" }
        if (currentUserId != null && firestoreRepository != null) {
            viewModelScope.launch {
                val res = firestoreRepository.submitRescheduleRequest(
                    appointmentId = appointmentId,
                    requested = true,
                    reason = cleanReason,
                    preferredSlot = cleanSlot
                )
                res.onSuccess {
                    _snackbarMessage.value = "Care team alerted! A nurse will contact you to reschedule."
                }.onFailure { e ->
                    _snackbarMessage.value = e.localizedMessage ?: "Failed to submit reschedule request."
                }
            }
        } else {
            localAppointments.value = localAppointments.value.map { item ->
                if (item.id == appointmentId) {
                    item.copy(
                        rescheduleRequested = true,
                        rescheduleReason = cleanReason,
                        reschedulePreferredSlot = cleanSlot
                    )
                } else {
                    item
                }
            }
            _snackbarMessage.value = "Care team alerted! A nurse will contact you to reschedule."
        }
    }

    fun sendStaffReminder(appointmentId: String, channelNote: String) {
        val appt = findAppointmentById(appointmentId) ?: return
        val nextCount = appt.remindersSentCount + 1
        if (currentUserId != null && firestoreRepository != null) {
            viewModelScope.launch {
                val res = firestoreRepository.logStaffReminder(appointmentId, nextCount, channelNote)
                res.onSuccess {
                    _snackbarMessage.value = "Reminder logged for ${appt.patientName}: $channelNote"
                }.onFailure { e ->
                    _snackbarMessage.value = e.localizedMessage ?: "Could not log reminder."
                }
            }
        } else {
            localAppointments.value = localAppointments.value.map { item ->
                if (item.id == appointmentId) {
                    item.copy(remindersSentCount = nextCount, lastReminderNote = channelNote)
                } else {
                    item
                }
            }
            _snackbarMessage.value = "Reminder logged for ${appt.patientName}: $channelNote"
        }
    }

    fun createAppointment(appointment: Appointment, onCreated: (String) -> Unit) {
        if (currentUserId != null && firestoreRepository != null) {
            viewModelScope.launch {
                val res = firestoreRepository.createAppointment(appointment)
                res.onSuccess { newId ->
                    _snackbarMessage.value = "Appointment created for ${appointment.patientName} (Code ${appointment.accessCode})."
                    onCreated(newId)
                }.onFailure { e ->
                    _snackbarMessage.value = e.localizedMessage ?: "Could not create appointment."
                }
            }
        } else {
            val newId = "appt_${System.currentTimeMillis()}"
            localAppointments.value = localAppointments.value + appointment.copy(id = newId)
            _snackbarMessage.value = "Appointment created for ${appointment.patientName}."
            onCreated(newId)
        }
    }

    fun saveProcedureRule(updatedRule: ProcedureRule, changeSummary: String, onSaved: () -> Unit = {}) {
        val actor = currentUserDisplayName?.takeIf { it.isNotBlank() } ?: "Clinical Coordinator"
        if (currentUserId != null && firestoreRepository != null) {
            viewModelScope.launch {
                val res = firestoreRepository.updateProcedureRule(updatedRule, actor, changeSummary)
                res.onSuccess {
                    _snackbarMessage.value = "Saved rule for ${updatedRule.procedureName} & recorded audit entry."
                    onSaved()
                }.onFailure { e ->
                    _snackbarMessage.value = e.localizedMessage ?: "Failed to save rule."
                }
            }
        } else {
            val existingIdx = localRules.value.indexOfFirst { it.procedureCode == updatedRule.procedureCode }
            localRules.value = if (existingIdx >= 0) {
                localRules.value.toMutableList().apply { set(existingIdx, updatedRule) }
            } else {
                localRules.value + updatedRule
            }
            val log = AuditLog(
                id = "audit_${System.currentTimeMillis()}",
                userId = "demo",
                actorName = actor,
                procedureCode = updatedRule.procedureCode,
                procedureName = updatedRule.procedureName,
                changeSummary = changeSummary,
                createdAt = Timestamp.now()
            )
            localAuditLogs.value = listOf(log) + localAuditLogs.value
            _snackbarMessage.value = "Saved rule for ${updatedRule.procedureName}."
            onSaved()
        }
    }

    fun saveLabTestDefinition(
        updatedTest: LabTestDefinition,
        changeSummary: String,
        onSaved: () -> Unit = {}
    ) {
        val actor = currentUserDisplayName?.takeIf { it.isNotBlank() } ?: "Clinical Coordinator"
        if (currentUserId != null && firestoreRepository != null) {
            viewModelScope.launch {
                val res = firestoreRepository.updateLabTestDefinition(updatedTest, actor, changeSummary)
                res.onSuccess {
                    _snackbarMessage.value = "Saved lab test ${updatedTest.displayName} & recorded audit entry."
                    onSaved()
                }.onFailure { e ->
                    _snackbarMessage.value = e.localizedMessage ?: "Failed to save lab test."
                }
            }
        } else {
            val cleanCode = updatedTest.testCode.trim()
            val normalized = updatedTest.copy(id = updatedTest.id.ifBlank { cleanCode }, testCode = cleanCode)
            val existingIdx = localLabTests.value.indexOfFirst { it.testCode.equals(cleanCode, ignoreCase = true) }
            localLabTests.value = if (existingIdx >= 0) {
                localLabTests.value.toMutableList().apply { set(existingIdx, normalized) }
            } else {
                localLabTests.value + normalized
            }
            val log = AuditLog(
                id = "audit_${System.currentTimeMillis()}",
                userId = "demo",
                actorName = actor,
                procedureCode = cleanCode,
                procedureName = "Lab Test: ${normalized.displayName}",
                changeSummary = changeSummary,
                createdAt = Timestamp.now()
            )
            localAuditLogs.value = listOf(log) + localAuditLogs.value
            _snackbarMessage.value = "Saved lab test ${normalized.displayName}."
            onSaved()
        }
    }

    fun explainChecklistItem(
        item: ChecklistItem,
        procedureName: String,
        doctorName: String,
        language: PatientLanguage
    ) {
        explainJob?.cancel()
        _explainTargetItem.value = item
        _explainState.value = AiResponseState.Loading

        explainJob = viewModelScope.launch {
            try {
                var latestText = ""
                geminiRepository.explainItemStream(item, procedureName, doctorName, language)
                    .collect { partial ->
                        latestText = partial
                        _explainState.value = AiResponseState.Streaming(partial)
                    }
                if (latestText.isNotBlank()) {
                    _explainState.value = AiResponseState.Success(latestText)
                } else {
                    _explainState.value = AiResponseState.Error("No explanation returned. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Explain timed out", e)
                _explainState.value = AiResponseState.Error("The explanation request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Explain failed", e)
                _explainState.value = AiResponseState.Error(
                    e.localizedMessage ?: "Could not generate explanation right now."
                )
            }
        }
    }

    fun dismissExplanation() {
        explainJob?.cancel()
        _explainTargetItem.value = null
        _explainState.value = AiResponseState.Idle
    }

    fun askPatientQuestion(question: String, plan: PatientPreparationPlan, language: PatientLanguage) {
        val cleanQ = question.trim()
        if (cleanQ.isBlank()) return
        qaJob?.cancel()

        _qaHistory.value = _qaHistory.value + QaMessage(isFromPatient = true, text = cleanQ)
        _qaState.value = AiResponseState.Loading

        qaJob = viewModelScope.launch {
            try {
                var latestText = ""
                geminiRepository.answerQuestionStream(cleanQ, plan, language)
                    .collect { partial ->
                        latestText = partial
                        _qaState.value = AiResponseState.Streaming(partial)
                    }
                if (latestText.isNotBlank()) {
                    _qaHistory.value = _qaHistory.value + QaMessage(isFromPatient = false, text = latestText)
                    _qaState.value = AiResponseState.Success(latestText)
                } else {
                    _qaState.value = AiResponseState.Error("No answer returned. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Q&A timed out", e)
                _qaState.value = AiResponseState.Error("Request timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Q&A failed", e)
                _qaState.value = AiResponseState.Error(
                    e.localizedMessage ?: "Unable to answer right now."
                )
            }
        }
    }

    fun clearQaForPatient() {
        qaJob?.cancel()
        _qaHistory.value = emptyList()
        _qaState.value = AiResponseState.Idle
    }
}
