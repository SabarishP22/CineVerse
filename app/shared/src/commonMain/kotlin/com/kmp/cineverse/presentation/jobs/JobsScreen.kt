package com.kmp.cineverse.presentation.jobs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.presentation.components.BackHeader
import com.kmp.cineverse.presentation.components.CineVerseSearchField
import com.kmp.cineverse.presentation.components.ContentCard
import com.kmp.cineverse.presentation.components.EllipsisText
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.ListSkeleton
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.components.SectionHeader
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.components.UniformCardSizes
import com.kmp.cineverse.presentation.state.JobUiModel
import androidx.compose.foundation.layout.fillMaxWidth

@Composable
fun JobsScreen(
    uiState: JobsUiState,
    onQueryChange: (String) -> Unit,
    onRemoteToggle: (Boolean) -> Unit,
    onSortChange: (JobSort) -> Unit,
    onJobClick: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(BackgroundDark).statusBarsPadding()) {
        SectionHeader(title = "Jobs", subtitle = "Find your next role")
        when (val listState = uiState.listState) {
            ContentListUiState.Loading -> ListSkeleton()
            is ContentListUiState.Error -> ErrorState(listState.message, onRetry)
            is ContentListUiState.Success -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize().padding(bottom = 88.dp),
                ) {
                    item {
                        CineVerseSearchField(uiState.query, onQueryChange, placeholder = "Search jobs...", modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = uiState.remoteOnly,
                                onClick = { onRemoteToggle(!uiState.remoteOnly) },
                                label = { Text("Remote only") },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AccentPurple.copy(alpha = 0.3f)),
                            )
                        }
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(JobSort.entries) { sort ->
                                SuggestionChip(onClick = { onSortChange(sort) }, label = { Text(sort.name) })
                            }
                        }
                    }
                    if (uiState.filtered.isEmpty()) {
                        item { EmptyState("No jobs", "Try different search criteria.") }
                    } else {
                        items(uiState.filtered, key = { it.id }) { job ->
                            JobCard(job, onClick = { onJobClick(job.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JobCard(job: JobUiModel, onClick: () -> Unit) {
    ContentCard(modifier = Modifier.height(UniformCardSizes.jobListCardHeight).clickable(onClick = onClick)) {
        EllipsisText(text = job.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, modifier = Modifier.height(44.dp))
        EllipsisText(text = job.company, style = MaterialTheme.typography.bodyLarge, color = AccentPurple, modifier = Modifier.padding(top = 4.dp), maxLines = 1)
        EllipsisText(text = job.location, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            EllipsisText(text = job.employmentType, style = MaterialTheme.typography.labelMedium, maxLines = 1, modifier = Modifier.weight(1f))
            EllipsisText(text = job.salaryRange, style = MaterialTheme.typography.labelMedium, color = AccentPurple, maxLines = 1)
        }
        if (job.isRemote) {
            EllipsisText("🌐 Remote", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp), maxLines = 1)
        }
    }
}

@Composable
fun JobDetailsScreen(
    uiState: ContentDetailUiState<com.kmp.cineverse.domain.jobs.Job>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(BackgroundDark).statusBarsPadding()) {
        BackHeader("Job Details", onBack)
        when (uiState) {
            ContentDetailUiState.Loading -> LoadingState()
            is ContentDetailUiState.Error -> ErrorState(uiState.message, onRetry)
            is ContentDetailUiState.Success -> {
                val job = uiState.item
                LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    item {
                        Text(job.title, style = MaterialTheme.typography.headlineMedium)
                        Text(job.company, style = MaterialTheme.typography.titleLarge, color = AccentPurple)
                        Text("${job.location} · ${job.employmentType}", color = TextSecondary)
                        Text("$${job.salaryFrom} – $${job.salaryTo}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
                    }
                    item { DetailBlock("Description", job.description) }
                    item { DetailBlock("Requirements", job.qualifications.joinToString("\n• ", prefix = "• ")) }
                    item { DetailBlock("Benefits", "Competitive salary, flexible hours, remote options available.") }
                    item { DetailBlock("Company", "${job.company} — ${job.openings} openings · Contact: ${job.contact}") }
                }
            }
        }
    }
}

@Composable
private fun DetailBlock(title: String, body: String) {
    ContentCard {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.padding(top = 8.dp))
    }
}
