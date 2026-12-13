package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AcademicRecordRepository
import com.example.data.UserPreferencesRepository
import com.example.data.local.LocalRecordRepository
import com.example.domain.ConsolidatedSummary
import com.example.domain.DepartmentCatalog
import com.example.domain.NuGradingEngine
import com.example.model.AcademicRecord
import com.example.model.AcademicYearEntry
import com.example.model.CalculationMode
import com.example.model.CourseEntry
import com.example.model.NuDepartment
import com.example.model.NuGrade
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

sealed interface RecordsUiState {
    data object Loading : RecordsUiState
    data class Success(
        val records: List<AcademicRecord>,
        val activeRecord: AcademicRecord?,
        val summary: ConsolidatedSummary?
    ) : RecordsUiState
    data class Error(val message: String) : RecordsUiState
}

class CgpaViewModel(
    private val localRepository: LocalRecordRepository,
    private val cloudRepository: AcademicRecordRepository?,
    private val prefsRepository: UserPreferencesRepository,
    private val currentUserId: String?
) : ViewModel() {

    private val ownerScope: String
        get() = currentUserId ?: LocalRecordRepository.LOCAL_OWNER_ID

    private val _selectedRecordId = MutableStateFlow<String?>(null)
    private val _simulatedRecord = MutableStateFlow<AcademicRecord?>(null)
    val simulatedRecord: StateFlow<AcademicRecord?> = _simulatedRecord.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    init {
        viewModelScope.launch {
            prefsRepository.activeRecordIdFlow.collect { savedId ->
                if (_selectedRecordId.value == null && savedId != null) {
                    _selectedRecordId.value = savedId
                }
            }
        }
        if (currentUserId != null && cloudRepository != null) {
            syncLocalRecordsToCloud(currentUserId, cloudRepository)
        }
    }

    private fun syncLocalRecordsToCloud(uid: String, cloud: AcademicRecordRepository) {
        viewModelScope.launch {
            try {
                val localOnly = localRepository.getLocalOnlyRecords()
                for (rec in localOnly) {
                    cloud.createRecord(rec.copy(userId = uid))
                        .onSuccess { newCloudId ->
                            localRepository.deleteRecord(rec.id)
                            localRepository.saveRecord(rec.copy(id = newCloudId, userId = uid), uid)
                        }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Local-to-cloud migration deferred: ${e.message}")
            }
        }
    }

    private val sourceRecordsFlow = if (currentUserId != null && cloudRepository != null) {
        cloudRepository.observeRecords(currentUserId)
            .onEach { cloudRecords ->
                cloudRecords.forEach { rec ->
                    localRepository.saveRecord(rec, currentUserId)
                }
            }
    } else {
        localRepository.observeRecords(LocalRecordRepository.LOCAL_OWNER_ID)
    }

    val uiState: StateFlow<RecordsUiState> = combine(
        sourceRecordsFlow,
        _selectedRecordId
    ) { records, selectedId ->
        val active = records.firstOrNull { it.id == selectedId } ?: records.firstOrNull()
        val summary = active?.let { NuGradingEngine.computeConsolidated(it) }
        RecordsUiState.Success(
            records = records,
            activeRecord = active,
            summary = summary
        ) as RecordsUiState
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing academic records", rootError)
        emit(RecordsUiState.Error(rootError.message ?: "Failed to load records"))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = RecordsUiState.Loading
    )

    fun selectRecord(recordId: String) {
        _selectedRecordId.value = recordId
        _simulatedRecord.value = null
        viewModelScope.launch {
            prefsRepository.setActiveRecordId(recordId)
        }
    }

    fun dismissActionMessage() {
        _actionMessage.value = null
    }

    fun createRecordFromDepartment(
        department: NuDepartment,
        profileName: String,
        sessionLabel: String
    ) {
        viewModelScope.launch {
            _isMutating.value = true
            val years = DepartmentCatalog.buildDefaultYears(department)
            val record = AcademicRecord(
                userId = ownerScope,
                profileName = profileName.trim().ifBlank { "${department.degreeCode} • ${department.nameEn}" },
                facultyId = department.facultyId,
                departmentId = department.id,
                departmentNameEn = department.nameEn,
                departmentNameBn = department.nameBn,
                sessionLabel = sessionLabel.trim(),
                calculationMode = CalculationMode.PAPER_WISE.name,
                years = years
            )
            if (currentUserId != null && cloudRepository != null) {
                cloudRepository.createRecord(record)
                    .onSuccess { newId ->
                        localRepository.saveRecord(record.copy(id = newId, userId = currentUserId), currentUserId)
                        _selectedRecordId.value = newId
                        _simulatedRecord.value = null
                        prefsRepository.setActiveRecordId(newId)
                    }
                    .onFailure { err ->
                        _actionMessage.value = err.localizedMessage ?: "Failed to create record"
                    }
            } else {
                localRepository.saveRecord(record, LocalRecordRepository.LOCAL_OWNER_ID)
                    .onSuccess { newId ->
                        _selectedRecordId.value = newId
                        _simulatedRecord.value = null
                        prefsRepository.setActiveRecordId(newId)
                    }
                    .onFailure { err ->
                        _actionMessage.value = err.localizedMessage ?: "Failed to save local record"
                    }
            }
            _isMutating.value = false
        }
    }

    fun loadOfficialNuExample() {
        viewModelScope.launch {
            _isMutating.value = true
            val example = DepartmentCatalog.createOfficialNuExampleRecord(ownerScope)
            if (currentUserId != null && cloudRepository != null) {
                cloudRepository.createRecord(example)
                    .onSuccess { newId ->
                        localRepository.saveRecord(example.copy(id = newId, userId = currentUserId), currentUserId)
                        _selectedRecordId.value = newId
                        _simulatedRecord.value = null
                        prefsRepository.setActiveRecordId(newId)
                    }
                    .onFailure { err ->
                        _actionMessage.value = err.localizedMessage ?: "Failed to load NU sample"
                    }
            } else {
                localRepository.saveRecord(example, LocalRecordRepository.LOCAL_OWNER_ID)
                    .onSuccess { newId ->
                        _selectedRecordId.value = newId
                        _simulatedRecord.value = null
                        prefsRepository.setActiveRecordId(newId)
                    }
                    .onFailure { err ->
                        _actionMessage.value = err.localizedMessage ?: "Failed to save NU sample"
                    }
            }
            _isMutating.value = false
        }
    }

    fun switchCalculationMode(mode: CalculationMode) {
        val current = (uiState.value as? RecordsUiState.Success)?.activeRecord ?: return
        if (current.modeEnum == mode) return
        persistUpdate(current.copy(calculationMode = mode.name))
    }

    fun updateCourseGrade(
        yearNumber: Int,
        courseId: String,
        letterGrade: String,
        marksPercent: Int? = null
    ) {
        val current = (uiState.value as? RecordsUiState.Success)?.activeRecord ?: return
        val updatedYears = current.years.map { year ->
            if (year.yearNumber != yearNumber) year
            else {
                val updatedCourses = year.courses.map { course ->
                    if (course.courseId != courseId) course
                    else course.copy(letterGrade = letterGrade, marksPercent = marksPercent)
                }
                val paperSummary = NuGradingEngine.computeYearSummary(
                    year.copy(courses = updatedCourses),
                    CalculationMode.PAPER_WISE
                )
                year.copy(
                    courses = updatedCourses,
                    quickTotalCredits = paperSummary.gradedCredits.takeIf { it > 0.0 } ?: year.quickTotalCredits,
                    quickEarnedPoints = paperSummary.earnedPoints.takeIf { paperSummary.gradedCredits > 0.0 } ?: year.quickEarnedPoints
                )
            }
        }
        persistUpdate(current.copy(years = updatedYears))
    }

    fun upsertCourse(yearNumber: Int, course: CourseEntry) {
        val current = (uiState.value as? RecordsUiState.Success)?.activeRecord ?: return
        val updatedYears = current.years.map { year ->
            if (year.yearNumber != yearNumber) year
            else {
                val exists = year.courses.any { it.courseId == course.courseId }
                val updatedCourses = if (exists) {
                    year.courses.map { if (it.courseId == course.courseId) course else it }
                } else {
                    year.courses + course
                }
                year.copy(courses = updatedCourses)
            }
        }
        persistUpdate(current.copy(years = updatedYears))
    }

    fun deleteCourse(yearNumber: Int, courseId: String) {
        val current = (uiState.value as? RecordsUiState.Success)?.activeRecord ?: return
        val updatedYears = current.years.map { year ->
            if (year.yearNumber != yearNumber) year
            else year.copy(courses = year.courses.filterNot { it.courseId == courseId })
        }
        persistUpdate(current.copy(years = updatedYears))
    }

    fun updateQuickYear(yearNumber: Int, credits: Double, earnedPoints: Double, confirmationMessage: String? = null) {
        val current = (uiState.value as? RecordsUiState.Success)?.activeRecord ?: return
        val updatedYears = current.years.map { year ->
            if (year.yearNumber != yearNumber) year
            else year.copy(
                quickTotalCredits = credits.coerceAtLeast(0.0),
                quickEarnedPoints = earnedPoints.coerceAtLeast(0.0)
            )
        }
        persistUpdate(current.copy(years = updatedYears), confirmationMessage)
    }

    fun saveYearResultExplicitly(yearNumber: Int, confirmationMessage: String) {
        val current = (uiState.value as? RecordsUiState.Success)?.activeRecord ?: return
        val targetYear = current.years.firstOrNull { it.yearNumber == yearNumber } ?: return
        viewModelScope.launch {
            _isMutating.value = true
            localRepository.saveYearResult(current.id, targetYear)
                .onSuccess {
                    if (currentUserId != null && cloudRepository != null) {
                        cloudRepository.updateRecord(current)
                            .onSuccess { _actionMessage.value = confirmationMessage }
                            .onFailure { err ->
                                _actionMessage.value = err.localizedMessage ?: "Cloud sync failed; saved locally."
                            }
                    } else {
                        _actionMessage.value = confirmationMessage
                    }
                }
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "Failed to save year result"
                }
            _isMutating.value = false
        }
    }

    fun deleteRecord(recordId: String) {
        viewModelScope.launch {
            _isMutating.value = true
            localRepository.deleteRecord(recordId)
            if (currentUserId != null && cloudRepository != null) {
                cloudRepository.deleteRecord(recordId)
                    .onFailure { err ->
                        _actionMessage.value = err.localizedMessage ?: "Failed to delete cloud record"
                    }
            }
            if (_selectedRecordId.value == recordId) {
                _selectedRecordId.value = null
                _simulatedRecord.value = null
                prefsRepository.setActiveRecordId(null)
            }
            _isMutating.value = false
        }
    }

    // --- What-If / Improvement Simulator ---

    fun ensureSimulationDraft() {
        val active = (uiState.value as? RecordsUiState.Success)?.activeRecord ?: return
        if (_simulatedRecord.value?.id != active.id) {
            _simulatedRecord.value = active
        }
    }

    fun updateSimulatedGrade(yearNumber: Int, courseId: String, grade: NuGrade?) {
        val base = _simulatedRecord.value
            ?: (uiState.value as? RecordsUiState.Success)?.activeRecord
            ?: return
        val updatedYears = base.years.map { year ->
            if (year.yearNumber != yearNumber) year
            else year.copy(
                courses = year.courses.map { c ->
                    if (c.courseId != courseId) c
                    else c.copy(letterGrade = grade?.code ?: "", marksPercent = null)
                }
            )
        }
        _simulatedRecord.value = base.copy(years = updatedYears)
    }

    fun resetSimulation() {
        _simulatedRecord.value = (uiState.value as? RecordsUiState.Success)?.activeRecord
    }

    fun applySimulationToSaved() {
        val draft = _simulatedRecord.value ?: return
        persistUpdate(draft)
    }

    private fun persistUpdate(updated: AcademicRecord, successMessage: String? = null) {
        viewModelScope.launch {
            _isMutating.value = true
            localRepository.saveRecord(updated, ownerScope)
                .onFailure { err ->
                    _actionMessage.value = err.localizedMessage ?: "Failed to save locally"
                }
            if (currentUserId != null && cloudRepository != null) {
                cloudRepository.updateRecord(updated)
                    .onSuccess {
                        if (successMessage != null) _actionMessage.value = successMessage
                    }
                    .onFailure { err ->
                        _actionMessage.value = err.localizedMessage ?: "Failed to sync changes"
                    }
            } else if (successMessage != null) {
                _actionMessage.value = successMessage
            }
            _isMutating.value = false
        }
    }

    private companion object {
        const val TAG = "CgpaVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
