package com.kmp.cineverse.presentation.todos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.presentation.components.CineVerseSearchField
import com.kmp.cineverse.presentation.components.ContentCard
import com.kmp.cineverse.presentation.components.EllipsisText
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.ListSkeleton
import com.kmp.cineverse.presentation.components.SectionHeader
import com.kmp.cineverse.presentation.components.StatCard
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.components.UniformCardSizes
import com.kmp.cineverse.presentation.state.TodoUiModel

@Composable
fun TodosScreen(
    uiState: TodosUiState,
    onQueryChange: (String) -> Unit,
    onFilterChange: (TodoFilter) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(BackgroundDark).statusBarsPadding()) {
        SectionHeader(title = "Todos", subtitle = "Tasks & productivity")
        when (val listState = uiState.listState) {
            ContentListUiState.Loading -> ListSkeleton()
            is ContentListUiState.Error -> ErrorState(listState.message, onRetry)
            is ContentListUiState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize().padding(bottom = 16.dp),
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            StatCard("Total", uiState.total.toString(), modifier = Modifier.weight(1f))
                            StatCard("Done", uiState.completed.toString(), modifier = Modifier.weight(1f))
                            StatCard("Pending", uiState.pending.toString(), modifier = Modifier.weight(1f))
                        }
                    }
                    item {
                        CineVerseSearchField(
                            query = uiState.query,
                            onQueryChange = onQueryChange,
                            placeholder = "Search tasks...",
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(TodoFilter.entries) { filter ->
                                FilterChip(
                                    selected = uiState.filter == filter,
                                    onClick = { onFilterChange(filter) },
                                    label = { Text(filter.name) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentPurple.copy(alpha = 0.3f)),
                                )
                            }
                        }
                    }
                    if (uiState.filtered.isEmpty()) {
                        item { EmptyState("No tasks", "Try adjusting your search or filter.") }
                    } else {
                        items(uiState.filtered, key = { it.id }) { todo ->
                            TodoCard(todo)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TodoCard(todo: TodoUiModel) {
    ContentCard(modifier = Modifier.height(UniformCardSizes.todoCardHeight)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = todo.completed,
                onCheckedChange = null,
                enabled = false,
                colors = CheckboxDefaults.colors(checkedColor = AccentPurple),
            )
            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                EllipsisText(
                    text = todo.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (todo.completed) TextSecondary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                if (todo.description.isNotBlank()) {
                    EllipsisText(
                        text = todo.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 2,
                    )
                }
            }
        }
    }
}
