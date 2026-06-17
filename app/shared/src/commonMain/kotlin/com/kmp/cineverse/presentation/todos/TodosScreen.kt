package com.kmp.cineverse.presentation.todos

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.AccentPurpleLight
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.CardDark
import com.kmp.cineverse.core.designsystem.GlassBorder
import com.kmp.cineverse.core.designsystem.RatingGold
import com.kmp.cineverse.core.designsystem.SurfacePurple
import com.kmp.cineverse.core.designsystem.TextMuted
import com.kmp.cineverse.core.designsystem.TextPrimary
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.presentation.components.CategoryChip
import com.kmp.cineverse.presentation.components.CineVerseSearchField
import com.kmp.cineverse.presentation.components.EllipsisText
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.ListSkeleton
import com.kmp.cineverse.presentation.components.screenTopHorizontalInsets
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.TodoUiModel

private val todoCardShape = RoundedCornerShape(18.dp)
private val todoStatShape = RoundedCornerShape(16.dp)
private val todoDoneGreen = Color(0xFF2BBBAD)
private val todoPendingOrange = Color(0xFFE76F2C)

@Composable
fun TodosScreen(
    uiState: TodosUiState,
    onQueryChange: (String) -> Unit,
    onFilterChange: (TodoFilter) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF12182A),
                        BackgroundDark,
                        BackgroundDark,
                    ),
                ),
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            todoDoneGreen.copy(alpha = 0.14f),
                            Color.Transparent,
                        ),
                        radius = 480f,
                    ),
                ),
        )

        when (val listState = uiState.listState) {
            ContentListUiState.Loading -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    TodosHeader()
                    ListSkeleton()
                }
            }
            is ContentListUiState.Error -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    TodosHeader()
                    ErrorState(listState.message, onRetry)
                }
            }
            is ContentListUiState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 100.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item { TodosHeader() }

                    item {
                        TodosProgressCard(
                            total = uiState.total,
                            completed = uiState.completed,
                            pending = uiState.pending,
                        )
                    }

                    item {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            TodoStatCard(
                                label = "Total",
                                value = uiState.total.toString(),
                                gradient = Brush.linearGradient(
                                    listOf(Color(0xFF4F46E5), AccentPurple),
                                ),
                                glowColor = AccentPurple.copy(alpha = 0.35f),
                                modifier = Modifier.weight(1f),
                            )
                            TodoStatCard(
                                label = "Done",
                                value = uiState.completed.toString(),
                                gradient = Brush.linearGradient(
                                    listOf(Color(0xFF1A9B8E), todoDoneGreen),
                                ),
                                glowColor = todoDoneGreen.copy(alpha = 0.35f),
                                modifier = Modifier.weight(1f),
                            )
                            TodoStatCard(
                                label = "Pending",
                                value = uiState.pending.toString(),
                                gradient = Brush.linearGradient(
                                    listOf(Color(0xFFC45A1F), todoPendingOrange),
                                ),
                                glowColor = todoPendingOrange.copy(alpha = 0.35f),
                                modifier = Modifier.weight(1f),
                            )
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
                                CategoryChip(
                                    label = filter.label(),
                                    selected = uiState.filter == filter,
                                    onClick = { onFilterChange(filter) },
                                )
                            }
                        }
                    }

                    if (uiState.filtered.isEmpty()) {
                        item { EmptyState("No tasks", "Try adjusting your search or filter.") }
                    } else {
                        item {
                            Text(
                                text = "${uiState.filtered.size} tasks",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextMuted,
                                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
                            )
                        }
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
private fun TodosHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .screenTopHorizontalInsets()
            .padding(bottom = 4.dp),
    ) {
        Text(
            text = "Todos",
            style = MaterialTheme.typography.displaySmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Tasks & productivity",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun TodosProgressCard(
    total: Int,
    completed: Int,
    pending: Int,
) {
    val progress = if (total > 0) completed.toFloat() / total else 0f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(22.dp),
                clip = false,
                ambientColor = AccentPurple.copy(alpha = 0.3f),
                spotColor = AccentPurple.copy(alpha = 0.4f),
            )
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        SurfacePurple,
                        CardDark,
                        Color(0xFF141020),
                    ),
                ),
            )
            .border(1.dp, GlassBorder, RoundedCornerShape(22.dp))
            .padding(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Your progress",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "$completed of $total tasks completed",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .shadow(6.dp, CircleShape, clip = false)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(AccentPurple, AccentPurpleLight),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = todoDoneGreen,
                trackColor = SurfacePurple,
                strokeCap = StrokeCap.Round,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "$pending pending",
                    style = MaterialTheme.typography.labelMedium,
                    color = todoPendingOrange,
                )
                Text(
                    text = "$completed done",
                    style = MaterialTheme.typography.labelMedium,
                    color = todoDoneGreen,
                )
            }
        }
    }
}

@Composable
private fun TodoStatCard(
    label: String,
    value: String,
    gradient: Brush,
    glowColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(88.dp)
            .shadow(
                elevation = 8.dp,
                shape = todoStatShape,
                clip = false,
                spotColor = glowColor,
            )
            .clip(todoStatShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(CardDark, Color(0xFF141020)),
                ),
            )
            .border(1.dp, GlassBorder, todoStatShape)
            .padding(14.dp),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(40.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(glowColor, Color.Transparent),
                    ),
                    CircleShape,
                ),
        )
        Column(
            modifier = Modifier.align(Alignment.BottomStart),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(gradient),
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                    modifier = Modifier.padding(start = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun TodoCard(todo: TodoUiModel) {
    val priorityStyle = todo.priorityStyle()
    val accentColor = if (todo.completed) todoDoneGreen else priorityStyle.color

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (todo.completed) 4.dp else 8.dp,
                shape = todoCardShape,
                clip = false,
                spotColor = accentColor.copy(alpha = 0.25f),
            )
            .clip(todoCardShape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (todo.completed) 0.12f else 0.22f),
                        CardDark,
                        Color(0xFF141020),
                    ),
                ),
            )
            .border(1.dp, GlassBorder, todoCardShape)
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        TodoStatusIndicator(completed = todo.completed, accentColor = accentColor)

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EllipsisText(
                    text = todo.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (todo.completed) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    color = if (todo.completed) TextMuted else TextPrimary,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                TodoPriorityBadge(
                    label = priorityStyle.label,
                    color = if (todo.completed) TextMuted else priorityStyle.color,
                )
            }

            if (todo.description.isNotBlank()) {
                EllipsisText(
                    text = todo.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (todo.completed) TextMuted.copy(alpha = 0.8f) else TextSecondary,
                    maxLines = 2,
                )
            }

            Text(
                text = if (todo.completed) "Completed" else "In progress",
                style = MaterialTheme.typography.labelSmall,
                color = if (todo.completed) todoDoneGreen else todoPendingOrange,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun TodoStatusIndicator(
    completed: Boolean,
    accentColor: Color,
) {
    Box(
        modifier = Modifier
            .padding(top = 2.dp)
            .size(28.dp)
            .shadow(if (completed) 4.dp else 0.dp, CircleShape, clip = false)
            .clip(CircleShape)
            .background(
                if (completed) {
                    Brush.linearGradient(listOf(todoDoneGreen, Color(0xFF1A9B8E)))
                } else {
                    Brush.linearGradient(listOf(SurfacePurple, CardDark))
                },
            )
            .border(
                width = if (completed) 0.dp else 1.5.dp,
                color = if (completed) Color.Transparent else accentColor.copy(alpha = 0.6f),
                shape = CircleShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (completed) {
            Text(
                text = "✓",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun TodoPriorityBadge(
    label: String,
    color: Color,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .padding(start = 8.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}

private data class TodoPriorityStyle(
    val label: String,
    val color: Color,
)

private fun TodoUiModel.priorityStyle(): TodoPriorityStyle = when (priority.lowercase()) {
    "high", "urgent" -> TodoPriorityStyle("High", Color(0xFFFF4D6D))
    "medium", "normal" -> TodoPriorityStyle("Medium", RatingGold)
    "low" -> TodoPriorityStyle("Low", AccentPurpleLight)
    else -> TodoPriorityStyle(
        label = priority.replaceFirstChar { it.uppercase() }.ifBlank { "Normal" },
        color = AccentPurpleLight,
    )
}

private fun TodoFilter.label(): String = when (this) {
    TodoFilter.All -> "All"
    TodoFilter.Completed -> "Done"
    TodoFilter.Pending -> "To Do"
}
