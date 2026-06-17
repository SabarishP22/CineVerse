package com.kmp.cineverse.presentation.todos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kmp.cineverse.core.common.AppResult
import com.kmp.cineverse.domain.usecase.GetTodosUseCase
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.TodoUiModel
import com.kmp.cineverse.presentation.state.toUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class TodoFilter { All, Completed, Pending }

data class TodosUiState(
    val listState: ContentListUiState<TodoUiModel> = ContentListUiState.Loading,
    val query: String = "",
    val filter: TodoFilter = TodoFilter.All,
    val total: Int = 0,
    val completed: Int = 0,
    val pending: Int = 0,
    val filtered: List<TodoUiModel> = emptyList(),
)

class TodosViewModel(private val getTodosUseCase: GetTodosUseCase) : ViewModel() {
    private val allTodos = mutableListOf<TodoUiModel>()
    private val _uiState = MutableStateFlow(TodosUiState())
    val uiState: StateFlow<TodosUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        val hasCached = allTodos.isNotEmpty()
        if (!hasCached) {
            _uiState.update { it.copy(listState = ContentListUiState.Loading) }
        }
        when (val result = getTodosUseCase()) {
            is AppResult.Success -> {
                allTodos.clear()
                allTodos.addAll(result.data.map { it.toUiModel() })
                publish()
            }
            is AppResult.Error -> {
                if (!hasCached) {
                    _uiState.update { it.copy(listState = ContentListUiState.Error(result.message)) }
                }
            }
            AppResult.Empty -> { allTodos.clear(); publish() }
            AppResult.Loading -> Unit
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        publish()
    }

    fun onFilterChange(filter: TodoFilter) {
        _uiState.update { it.copy(filter = filter) }
        publish()
    }

    private fun publish() {
        val state = _uiState.value
        var items: List<TodoUiModel> = allTodos
        if (state.query.isNotBlank()) {
            val q = state.query.lowercase()
            items = items.filter { it.title.lowercase().contains(q) }
        }
        items = when (state.filter) {
            TodoFilter.All -> items
            TodoFilter.Completed -> items.filter { it.completed }
            TodoFilter.Pending -> items.filter { !it.completed }
        }
        _uiState.update {
            it.copy(
                listState = ContentListUiState.Success(allTodos),
                filtered = items,
                total = allTodos.size,
                completed = allTodos.count { t -> t.completed },
                pending = allTodos.count { t -> !t.completed },
            )
        }
    }

    fun retry() = load()
}
