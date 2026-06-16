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

enum class JobSort { Relevance, SalaryHigh, SalaryLow, Title }

data class JobsUiState(
    val listState: ContentListUiState<JobUiModel> = ContentListUiState.Loading,
    val query: String = "",
    val remoteOnly: Boolean = false,
    val sort: JobSort = JobSort.Relevance,
    val filtered: List<JobUiModel> = emptyList(),
)

class JobsViewModel(private val getJobsUseCase: GetJobsUseCase) : ViewModel() {
    private val allJobs = mutableListOf<JobUiModel>()
    private val _uiState = MutableStateFlow(JobsUiState())
    val uiState: StateFlow<JobsUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _uiState.update { it.copy(listState = ContentListUiState.Loading) }
        when (val result = getJobsUseCase()) {
            is AppResult.Success -> {
                allJobs.clear()
                allJobs.addAll(result.data.map { it.toUiModel() })
                publish()
            }
            is AppResult.Error -> _uiState.update { it.copy(listState = ContentListUiState.Error(result.message)) }
            AppResult.Empty -> { allJobs.clear(); publish() }
            AppResult.Loading -> Unit
        }
    }

    fun onQueryChange(query: String) { _uiState.update { it.copy(query = query) }; publish() }
    fun onRemoteToggle(remoteOnly: Boolean) { _uiState.update { it.copy(remoteOnly = remoteOnly) }; publish() }
    fun onSortChange(sort: JobSort) { _uiState.update { it.copy(sort = sort) }; publish() }

    private fun publish() {
        val state = _uiState.value
        var items: List<JobUiModel> = allJobs
        if (state.query.isNotBlank()) {
            val q = state.query.lowercase()
            items = items.filter {
                it.title.lowercase().contains(q) || it.company.lowercase().contains(q)
            }
        }
        if (state.remoteOnly) items = items.filter { it.isRemote }
        items = when (state.sort) {
            JobSort.Relevance -> items
            JobSort.Title -> items.sortedBy { it.title }
            JobSort.SalaryHigh -> items.sortedByDescending { it.salaryRange }
            JobSort.SalaryLow -> items.sortedBy { it.salaryRange }
        }
        _uiState.update { it.copy(listState = ContentListUiState.Success(allJobs), filtered = items) }
    }

    fun retry() = load()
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
