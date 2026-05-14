package com.nammaskill.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammaskill.data.model.*
import com.nammaskill.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ─── Home / Courses ViewModel ────────────────────────────────────────────────
@HiltViewModel
class CourseViewModel @Inject constructor(
    private val courseRepository: CourseRepository,
    private val genAIRepository: GenAIRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _filter = MutableStateFlow(CourseFilter())
    val filter: StateFlow<CourseFilter> = _filter.asStateFlow()

    // Sample data to ensure "output" is visible immediately even if Firebase is slow/not configured
    private val mockBatches = listOf(
        CourseBatch(id = "1", tradeName = "Electrician", centerName = "Skill Center Bengaluru", district = "Bengaluru", availableSeats = 12, durationMonths = 6),
        CourseBatch(id = "2", tradeName = "Solar Technician", centerName = "Solar Hub Mysuru", district = "Mysuru", availableSeats = 5, durationMonths = 3),
        CourseBatch(id = "3", tradeName = "Data Entry", centerName = "IT Hub Hubli", district = "Dharwad", availableSeats = 20, durationMonths = 4)
    )

    val batches: StateFlow<List<CourseBatch>> = _filter.flatMapLatest { f ->
        courseRepository.getBatchesFlow(f)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), mockBatches)

    private val _recommendations = MutableStateFlow<List<CourseRecommendation>>(emptyList())
    val recommendations: StateFlow<List<CourseRecommendation>> = _recommendations.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableSharedFlow<String>()
    val error: SharedFlow<String> = _error.asSharedFlow()

    fun updateFilter(filter: CourseFilter) { _filter.value = filter }

    fun loadRecommendations(candidate: Candidate) {
        viewModelScope.launch {
            _isLoading.value = true
            genAIRepository.getRecommendations(candidate, batches.value, candidate.languagePref)
                .onSuccess { _recommendations.value = it }
                .onFailure { _error.emit(it.message ?: "Recommendation error") }
            _isLoading.value = false
        }
    }

    fun clearFilter() { _filter.value = CourseFilter() }
}

// ─── Application ViewModel ───────────────────────────────────────────────────
@HiltViewModel
class ApplicationViewModel @Inject constructor(
    private val applicationRepository: ApplicationRepository,
    private val genAIRepository: GenAIRepository
) : ViewModel() {

    private val _summaryState = MutableStateFlow<SummaryState>(SummaryState.Idle)
    val summaryState: StateFlow<SummaryState> = _summaryState.asStateFlow()

    private val _applicationState = MutableStateFlow<ApplyState>(ApplyState.Idle)
    val applicationState: StateFlow<ApplyState> = _applicationState.asStateFlow()

    fun generateSummary(candidate: Candidate, batch: CourseBatch) {
        viewModelScope.launch {
            _summaryState.value = SummaryState.Loading
            genAIRepository.generateCandidateSummary(candidate, batch, candidate.languagePref)
                .onSuccess { _summaryState.value = SummaryState.Success(it) }
                .onFailure { _summaryState.value = SummaryState.Error(it.message ?: "Failed") }
        }
    }

    fun submitApplication(application: CourseApplication) {
        viewModelScope.launch {
            _applicationState.value = ApplyState.Loading
            applicationRepository.submitApplication(application)
                .onSuccess { _applicationState.value = ApplyState.Success(it) }
                .onFailure { _applicationState.value = ApplyState.Error(it.message ?: "Failed") }
        }
    }

    fun sendInterestPing(ping: InterestPing) {
        viewModelScope.launch {
            applicationRepository.sendInterestPing(ping)
        }
    }

    sealed class SummaryState {
        object Idle : SummaryState()
        object Loading : SummaryState()
        data class Success(val summary: String) : SummaryState()
        data class Error(val message: String) : SummaryState()
    }

    sealed class ApplyState {
        object Idle : ApplyState()
        object Loading : ApplyState()
        data class Success(val applicationId: String) : ApplyState()
        data class Error(val message: String) : ApplyState()
    }
}

// ─── Stories ViewModel ───────────────────────────────────────────────────────
@HiltViewModel
class StoriesViewModel @Inject constructor(
    private val storiesRepository: StoriesRepository
) : ViewModel() {

    private val mockStories = listOf(
        SuccessStory(id = "s1", candidateName = "Rahul Kumar", tradeName = "Electrician", shortQuote = "Got a job at a top firm!"),
        SuccessStory(id = "s2", candidateName = "Ananya S", tradeName = "Data Entry", shortQuote = "Now supporting my family.")
    )

    val stories: StateFlow<List<SuccessStory>> = storiesRepository.getStoriesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), mockStories)
}

// ─── Map / Location ViewModel ────────────────────────────────────────────────
@HiltViewModel
class MapViewModel @Inject constructor(
    private val courseRepository: CourseRepository
) : ViewModel() {

    val centers: StateFlow<List<SkillCenter>> = courseRepository.getCentersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _nearestCenters = MutableStateFlow<List<SkillCenter>>(emptyList())
    val nearestCenters: StateFlow<List<SkillCenter>> = _nearestCenters.asStateFlow()

    fun findNearestCenters(lat: Double, lng: Double, radiusKm: Double = 50.0) {
        viewModelScope.launch {
            val sorted = centers.value.filter { center ->
                haversineDistance(lat, lng, center.latitude, center.longitude) <= radiusKm
            }.sortedBy { center ->
                haversineDistance(lat, lng, center.latitude, center.longitude)
            }
            _nearestCenters.value = sorted
        }
    }

    private fun haversineDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = Math.sin(dLat / 2).let { it * it } +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2).let { it * it }
        return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    }
}

// ─── Admin ViewModel ─────────────────────────────────────────────────────────
@HiltViewModel
class AdminViewModel @Inject constructor(
    private val courseRepository: CourseRepository
) : ViewModel() {

    val batches: StateFlow<List<CourseBatch>> = courseRepository.getBatchesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _operationState = MutableStateFlow<OperationState>(OperationState.Idle)
    val operationState: StateFlow<OperationState> = _operationState.asStateFlow()

    fun postBatch(batch: CourseBatch) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            courseRepository.postBatch(batch)
                .onSuccess { _operationState.value = OperationState.Success("Batch posted: $it") }
                .onFailure { _operationState.value = OperationState.Error(it.message ?: "Failed") }
        }
    }

    fun updateBatch(batch: CourseBatch) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            courseRepository.updateBatch(batch)
                .onSuccess { _operationState.value = OperationState.Success("Batch updated") }
                .onFailure { _operationState.value = OperationState.Error(it.message ?: "Failed") }
        }
    }

    fun deleteBatch(batchId: String) {
        viewModelScope.launch {
            courseRepository.deleteBatch(batchId)
        }
    }

    sealed class OperationState {
        object Idle : OperationState()
        object Loading : OperationState()
        data class Success(val message: String) : OperationState()
        data class Error(val message: String) : OperationState()
    }
}
