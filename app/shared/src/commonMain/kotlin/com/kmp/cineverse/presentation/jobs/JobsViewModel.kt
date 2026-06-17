package com.kmp.cineverse.presentation.jobs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.usecase.GetJobDetailsUseCase
import com.kmp.cineverse.domain.usecase.GetJobsUseCase
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.JobUiModel
import com.kmp.cineverse.presentation.state.toUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class JobSort { LastUpdated, SalaryHigh, SalaryLow, Title }

val WorkingScheduleFilters = listOf(
    "Full time",
    "Part time",
    "Internship",
    "Project work",
    "Volunteering",
)

val EmploymentTypeFilters = listOf(
    "Full day",
    "Flexible schedule",
    "Shift work",
    "Distant work",
    "Shift method",
)

data class JobsUiState(
    val listState: ContentListUiState<JobUiModel> = ContentListUiState.Loading,
    val query: String = "",
    val locationQuery: String = "",
    val experienceQuery: String = "",
    val remoteOnly: Boolean = false,
    val sort: JobSort = JobSort.LastUpdated,
    val salaryMin: Int = 0,
    val salaryMax: Int = 20_000,
    val salaryRangeMin: Int = 0,
    val salaryRangeMax: Int = 20_000,
    val selectedSchedules: Set<String> = emptySet(),
    val selectedEmploymentTypes: Set<String> = emptySet(),
    val savedJobIds: Set<String> = emptySet(),
    val showMobileFilters: Boolean = false,
    val filtered: List<JobUiModel> = emptyList(),
)

class JobsViewModel(private val getJobsUseCase: GetJobsUseCase) : ViewModel() {
    private val allJobs = mutableListOf<JobUiModel>()
    private val _uiState = MutableStateFlow(JobsUiState())
    val uiState: StateFlow<JobsUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        val hasCached = allJobs.isNotEmpty()
        if (!hasCached) {
            _uiState.update { it.copy(listState = ContentListUiState.Loading) }
        }
        when (val result = getJobsUseCase()) {
            is AppResult.Success -> {
                allJobs.clear()
                allJobs.addAll(result.data.map { it.toUiModel() })
                val minSalary = allJobs.minOfOrNull { it.salaryFrom } ?: 0
                val maxSalary = allJobs.maxOfOrNull { it.salaryTo } ?: 20_000
                _uiState.update {
                    it.copy(
                        salaryMin = minSalary,
                        salaryMax = maxSalary,
                        salaryRangeMin = minSalary,
                        salaryRangeMax = maxSalary.coerceAtLeast(minSalary + 1),
                    )
                }
                publish()
            }
            is AppResult.Error -> {
                if (!hasCached) {
                    _uiState.update { it.copy(listState = ContentListUiState.Error(result.message)) }
                }
            }
            AppResult.Empty -> {
                allJobs.clear()
                publish()
            }
            AppResult.Loading -> Unit
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        publish()
    }

    fun onLocationChange(location: String) {
        _uiState.update { it.copy(locationQuery = location) }
        publish()
    }

    fun onExperienceChange(experience: String) {
        _uiState.update { it.copy(experienceQuery = experience) }
        publish()
    }

    fun onRemoteToggle(remoteOnly: Boolean) {
        _uiState.update { it.copy(remoteOnly = remoteOnly) }
        publish()
    }

    fun onSortChange(sort: JobSort) {
        _uiState.update { it.copy(sort = sort) }
        publish()
    }

    fun onSalaryRangeChange(min: Int, max: Int) {
        _uiState.update { it.copy(salaryMin = min, salaryMax = max) }
        publish()
    }

    fun onScheduleToggle(schedule: String) {
        _uiState.update { state ->
            val updated = state.selectedSchedules.toMutableSet()
            if (schedule in updated) updated.remove(schedule) else updated.add(schedule)
            state.copy(selectedSchedules = updated)
        }
        publish()
    }

    fun onEmploymentTypeToggle(type: String) {
        _uiState.update { state ->
            val updated = state.selectedEmploymentTypes.toMutableSet()
            if (type in updated) updated.remove(type) else updated.add(type)
            state.copy(selectedEmploymentTypes = updated)
        }
        publish()
    }

    fun onBookmarkToggle(jobId: String) {
        _uiState.update { state ->
            val updated = state.savedJobIds.toMutableSet()
            if (jobId in updated) updated.remove(jobId) else updated.add(jobId)
            state.copy(savedJobIds = updated)
        }
    }

    fun onMobileFiltersToggle(show: Boolean) {
        _uiState.update { it.copy(showMobileFilters = show) }
    }

    private fun publish() {
        val state = _uiState.value
        var items: List<JobUiModel> = allJobs

        if (state.query.isNotBlank()) {
            val q = state.query.lowercase()
            items = items.filter {
                it.title.lowercase().contains(q) || it.company.lowercase().contains(q)
            }
        }
        if (state.locationQuery.isNotBlank()) {
            val q = state.locationQuery.lowercase()
            items = items.filter { it.location.lowercase().contains(q) }
        }
        if (state.experienceQuery.isNotBlank()) {
            val q = state.experienceQuery.lowercase()
            items = items.filter {
                it.title.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.employmentType.lowercase().contains(q)
            }
        }
        if (state.remoteOnly) {
            items = items.filter { it.isRemote }
        }
        items = items.filter { job ->
            job.salaryTo >= state.salaryMin && job.salaryFrom <= state.salaryMax
        }
        if (state.selectedSchedules.isNotEmpty()) {
            items = items.filter { it.matchesSchedule(state.selectedSchedules) }
        }
        if (state.selectedEmploymentTypes.isNotEmpty()) {
            items = items.filter { it.matchesEmploymentType(state.selectedEmploymentTypes) }
        }

        items = when (state.sort) {
            JobSort.LastUpdated -> items
            JobSort.Title -> items.sortedBy { it.title }
            JobSort.SalaryHigh -> items.sortedByDescending { it.salaryTo }
            JobSort.SalaryLow -> items.sortedBy { it.salaryFrom }
        }

        _uiState.update {
            it.copy(
                listState = ContentListUiState.Success(allJobs),
                filtered = items,
            )
        }
    }

    fun retry() = load()
}

private fun JobUiModel.matchesSchedule(schedules: Set<String>): Boolean {
    val type = employmentType.lowercase()
    return schedules.any { schedule ->
        when (schedule) {
            "Full time" -> type.contains("full")
            "Part time" -> type.contains("part")
            "Internship" -> type.contains("intern")
            "Project work" -> type.contains("project") || type.contains("contract")
            "Volunteering" -> type.contains("volunteer")
            else -> false
        }
    }
}

private fun JobUiModel.matchesEmploymentType(types: Set<String>): Boolean {
    val type = employmentType.lowercase()
    return types.any { filter ->
        when (filter) {
            "Full day" -> type.contains("full")
            "Flexible schedule" -> type.contains("flex") || category.lowercase().contains("flex")
            "Shift work", "Shift method" -> type.contains("shift")
            "Distant work" -> isRemote
            else -> false
        }
    }
}

class JobDetailsViewModel(
    private val jobId: String,
    private val getJobDetailsUseCase: GetJobDetailsUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ContentDetailUiState<com.kmp.cineverse.domain.jobs.Job>>(ContentDetailUiState.Loading)
    val uiState: StateFlow<ContentDetailUiState<com.kmp.cineverse.domain.jobs.Job>> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _uiState.value = ContentDetailUiState.Loading
        when (val result = getJobDetailsUseCase(jobId)) {
            is AppResult.Success -> _uiState.value = ContentDetailUiState.Success(result.data)
            is AppResult.Error -> _uiState.value = ContentDetailUiState.Error(result.message)
            AppResult.Empty, AppResult.Loading -> _uiState.value = ContentDetailUiState.Error("Job not found")
        }
    }

    fun retry() = load()
}
