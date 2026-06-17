package com.kmp.cineverse.presentation.jobs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.kmp.cineverse.presentation.platform.PlatformBackHandler
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.BackgroundElevated
import com.kmp.cineverse.core.designsystem.CardDark
import com.kmp.cineverse.core.designsystem.GlassBorder
import com.kmp.cineverse.core.designsystem.JobAccentBlue
import com.kmp.cineverse.core.designsystem.JobBackground
import com.kmp.cineverse.core.designsystem.JobBorder
import com.kmp.cineverse.core.designsystem.JobCardPastels
import com.kmp.cineverse.core.designsystem.JobHeaderDark
import com.kmp.cineverse.core.designsystem.JobHeaderSurface
import com.kmp.cineverse.core.designsystem.JobPromoDark
import com.kmp.cineverse.core.designsystem.JobSurface
import com.kmp.cineverse.core.designsystem.JobTagBackground
import com.kmp.cineverse.core.designsystem.JobTextMuted
import com.kmp.cineverse.core.designsystem.JobTextPrimary
import com.kmp.cineverse.core.designsystem.JobTextSecondary
import com.kmp.cineverse.core.designsystem.SurfacePurple
import com.kmp.cineverse.core.designsystem.TextMuted
import com.kmp.cineverse.core.designsystem.TextPrimary
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.presentation.components.BackHeader
import com.kmp.cineverse.presentation.components.BellIcon
import com.kmp.cineverse.presentation.components.ContentCard
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.GridSkeleton
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.components.ProfileIcon
import com.kmp.cineverse.presentation.components.SavedIcon
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.JobUiModel
import com.kmp.cineverse.core.designsystem.AccentPurple

private enum class JobsLayoutMode { Compact, Medium, Expanded }

private fun Dp.toJobsLayoutMode(): JobsLayoutMode = when {
    this < 720.dp -> JobsLayoutMode.Compact
    this < 1100.dp -> JobsLayoutMode.Medium
    else -> JobsLayoutMode.Expanded
}

@Composable
fun JobsScreen(
    uiState: JobsUiState,
    onQueryChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onExperienceChange: (String) -> Unit,
    onRemoteToggle: (Boolean) -> Unit,
    onSortChange: (JobSort) -> Unit,
    onSalaryRangeChange: (Int, Int) -> Unit,
    onScheduleToggle: (String) -> Unit,
    onEmploymentTypeToggle: (String) -> Unit,
    onBookmarkToggle: (String) -> Unit,
    onMobileFiltersToggle: (Boolean) -> Unit,
    onMobileFiltersVisibilityChange: (Boolean) -> Unit = {},
    onJobClick: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        val layoutMode = maxWidth.toJobsLayoutMode()
        val isCompact = layoutMode == JobsLayoutMode.Compact
        val gridColumns = when (layoutMode) {
            JobsLayoutMode.Compact -> 1
            JobsLayoutMode.Medium -> 2
            JobsLayoutMode.Expanded -> 3
        }
        val showSidebar = layoutMode != JobsLayoutMode.Compact

        SideEffect {
            onMobileFiltersVisibilityChange(isCompact && uiState.showMobileFilters)
        }

        if (isCompact && uiState.showMobileFilters) {
            PlatformBackHandler(enabled = true) {
                onMobileFiltersToggle(false)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isCompact) BackgroundDark else JobBackground),
        ) {
            JobSearchHeader(
                uiState = uiState,
                layoutMode = layoutMode,
                onQueryChange = onQueryChange,
                onLocationChange = onLocationChange,
                onExperienceChange = onExperienceChange,
                onSalaryRangeChange = onSalaryRangeChange,
                onMobileFiltersToggle = onMobileFiltersToggle,
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (val listState = uiState.listState) {
                    ContentListUiState.Loading -> GridSkeleton(columns = gridColumns)
                    is ContentListUiState.Error -> ErrorState(listState.message, onRetry)
                    is ContentListUiState.Success -> {
                        Row(modifier = Modifier.fillMaxSize()) {
                            if (showSidebar) {
                                JobFiltersSidebar(
                                    uiState = uiState,
                                    onScheduleToggle = onScheduleToggle,
                                    onEmploymentTypeToggle = onEmploymentTypeToggle,
                                    modifier = Modifier
                                        .width(260.dp)
                                        .fillMaxHeight()
                                        .padding(start = 24.dp, top = 24.dp, bottom = 24.dp),
                                )
                            }

                            JobResultsContent(
                                uiState = uiState,
                                gridColumns = gridColumns,
                                layoutMode = layoutMode,
                                onSortChange = onSortChange,
                                onBookmarkToggle = onBookmarkToggle,
                                onJobClick = onJobClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                    }
                }
            }
        }

        if (isCompact) {
            JobMobileFiltersOverlay(
                visible = uiState.showMobileFilters,
                uiState = uiState,
                onQueryChange = onQueryChange,
                onSalaryRangeChange = onSalaryRangeChange,
                onScheduleToggle = onScheduleToggle,
                onEmploymentTypeToggle = onEmploymentTypeToggle,
                onDismiss = { onMobileFiltersToggle(false) },
            )
        }
    }
}

@Composable
private fun JobSearchHeader(
    uiState: JobsUiState,
    layoutMode: JobsLayoutMode,
    onQueryChange: (String) -> Unit,
    onLocationChange: (String) -> Unit,
    onExperienceChange: (String) -> Unit,
    onSalaryRangeChange: (Int, Int) -> Unit,
    onMobileFiltersToggle: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(JobHeaderDark),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (layoutMode == JobsLayoutMode.Compact) 16.dp else 24.dp,
                    vertical = if (layoutMode == JobsLayoutMode.Compact) 12.dp else 16.dp,
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(if (layoutMode == JobsLayoutMode.Compact) 40.dp else 32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(JobAccentBlue),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "✦",
                        color = Color.White,
                        style = if (layoutMode == JobsLayoutMode.Compact) {
                            MaterialTheme.typography.titleMedium
                        } else {
                            MaterialTheme.typography.labelMedium
                        },
                    )
                }
                Text(
                    text = if (layoutMode == JobsLayoutMode.Compact) "Jobs" else "CineJobs",
                    style = if (layoutMode == JobsLayoutMode.Compact) {
                        MaterialTheme.typography.headlineSmall
                    } else {
                        MaterialTheme.typography.titleLarge
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (layoutMode != JobsLayoutMode.Compact) {
                Row(horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                    listOf("Find job", "Messages", "Hiring", "Community", "FAQ").forEach { label ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (label == "Find job") Color.White else JobTextMuted,
                                fontWeight = if (label == "Find job") FontWeight.SemiBold else FontWeight.Normal,
                            )
                            if (label == "Find job") {
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(24.dp)
                                        .height(2.dp)
                                        .background(Color.White, RoundedCornerShape(1.dp)),
                                )
                            }
                        }
                    }
                }
            }

            if (layoutMode != JobsLayoutMode.Compact) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "New York, NY",
                        style = MaterialTheme.typography.bodySmall,
                        color = JobTextMuted,
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(JobHeaderSurface),
                        contentAlignment = Alignment.Center,
                    ) {
                        ProfileIcon(tint = Color.White, size = 18.dp)
                    }
                    Text("⚙", color = JobTextMuted, style = MaterialTheme.typography.bodyMedium)
                    BellIcon(tint = JobTextMuted, size = 20.dp)
                }
            }
        }

        if (layoutMode == JobsLayoutMode.Compact) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JobMobileSearchBar(
                    query = uiState.query,
                    onQueryChange = onQueryChange,
                    modifier = Modifier.weight(1f),
                )
                JobMobileFilterIconButton(
                    activeFilterCount = uiState.compactActiveFilterCount(),
                    onClick = { onMobileFiltersToggle(true) },
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(JobHeaderSurface)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    JobSearchField(
                        value = uiState.query,
                        onValueChange = onQueryChange,
                        label = "Job Title",
                        icon = "🔍",
                        placeholder = "Designer",
                        modifier = Modifier.weight(1f),
                    )
                    JobSearchField(
                        value = uiState.locationQuery,
                        onValueChange = onLocationChange,
                        label = "Work Location",
                        icon = "📍",
                        placeholder = "City or remote",
                        modifier = Modifier.weight(1f),
                    )
                    JobSearchField(
                        value = uiState.experienceQuery,
                        onValueChange = onExperienceChange,
                        label = "Experience",
                        icon = "💼",
                        placeholder = "Senior, Mid, Junior",
                        modifier = Modifier.weight(1f),
                    )
                    JobSearchField(
                        value = "Per month",
                        onValueChange = {},
                        label = "Pay Frequency",
                        icon = "🪙",
                        placeholder = "Per month",
                        readOnly = true,
                        modifier = Modifier.weight(1f),
                    )
                    JobSalaryRangeSlider(
                        minBound = uiState.salaryRangeMin,
                        maxBound = uiState.salaryRangeMax,
                        selectedMin = uiState.salaryMin,
                        selectedMax = uiState.salaryMax,
                        onRangeChange = onSalaryRangeChange,
                        modifier = Modifier.width(220.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun JobMobileSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = TextPrimary,
            lineHeight = 22.sp,
        ),
        placeholder = {
            Text(
                "Search jobs, companies...",
                color = TextMuted,
                style = MaterialTheme.typography.bodyLarge,
            )
        },
        leadingIcon = {
            Text("🔍", style = MaterialTheme.typography.titleMedium)
        },
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clip(RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = CardDark,
            unfocusedContainerColor = CardDark,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = JobAccentBlue,
        ),
    )
}

@Composable
private fun JobMobileFilterIconButton(
    activeFilterCount: Int,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CardDark)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text("☰", color = TextPrimary, style = MaterialTheme.typography.headlineSmall)
        if (activeFilterCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(JobAccentBlue),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = activeFilterCount.coerceAtMost(9).let {
                        if (activeFilterCount > 9) "9+" else it.toString()
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

private fun JobsUiState.compactActiveFilterCount(): Int {
    var count = selectedSchedules.size + selectedEmploymentTypes.size
    if (salaryMin > salaryRangeMin || salaryMax < salaryRangeMax) count++
    return count
}

@Composable
private fun JobDarkSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        TextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            singleLine = true,
            placeholder = {
                Text(placeholder, color = TextMuted, style = MaterialTheme.typography.bodyMedium)
            },
            leadingIcon = {
                Text(icon, style = MaterialTheme.typography.bodyMedium)
            },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = CardDark,
                unfocusedContainerColor = CardDark,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = JobAccentBlue,
            ),
        )
    }
}

@Composable
private fun JobSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = JobTextMuted,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        TextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            singleLine = true,
            placeholder = {
                Text(placeholder, color = JobTextMuted, style = MaterialTheme.typography.bodyMedium)
            },
            leadingIcon = {
                Text(icon, style = MaterialTheme.typography.bodyMedium)
            },
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = JobHeaderDark,
                unfocusedContainerColor = JobHeaderDark,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = JobAccentBlue,
            ),
        )
    }
}

@Composable
private fun JobSalaryRangeSlider(
    minBound: Int,
    maxBound: Int,
    selectedMin: Int,
    selectedMax: Int,
    onRangeChange: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = false,
) {
    val rangeSpan = (maxBound - minBound).coerceAtLeast(1).toFloat()
    var sliderMin by remember(selectedMin, minBound, maxBound) {
        mutableFloatStateOf((selectedMin - minBound) / rangeSpan)
    }
    var sliderMax by remember(selectedMax, minBound, maxBound) {
        mutableFloatStateOf((selectedMax - minBound) / rangeSpan)
    }
    val labelColor = if (darkTheme) TextMuted else JobTextMuted
    val valueColor = if (darkTheme) TextPrimary else Color.White
    val inactiveTrack = if (darkTheme) CardDark else JobHeaderDark

    Column(modifier = modifier) {
        Text(
            text = "Salary Range",
            style = MaterialTheme.typography.labelSmall,
            color = labelColor,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Text(
            text = "$${selectedMin.formatSalary()} – $${selectedMax.formatSalary()}",
            style = MaterialTheme.typography.labelMedium,
            color = valueColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        RangeSlider(
            value = sliderMin..sliderMax,
            onValueChange = { range ->
                sliderMin = range.start
                sliderMax = range.endInclusive
                val newMin = minBound + (range.start * rangeSpan).toInt()
                val newMax = minBound + (range.endInclusive * rangeSpan).toInt()
                onRangeChange(newMin.coerceAtMost(newMax), newMax.coerceAtLeast(newMin))
            },
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = JobAccentBlue,
                activeTrackColor = JobAccentBlue,
                inactiveTrackColor = inactiveTrack,
            ),
        )
    }
}

@Composable
private fun JobFiltersSidebar(
    uiState: JobsUiState,
    onScheduleToggle: (String) -> Unit,
    onEmploymentTypeToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        JobPromoCard()
        JobFilterSection(
            title = "Working Schedule",
            options = WorkingScheduleFilters,
            selected = uiState.selectedSchedules,
            onToggle = onScheduleToggle,
        )
        JobFilterSection(
            title = "Employment Type",
            options = EmploymentTypeFilters,
            selected = uiState.selectedEmploymentTypes,
            onToggle = onEmploymentTypeToggle,
        )
    }
}

@Composable
private fun JobPromoCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(JobPromoDark)
            .padding(20.dp),
    ) {
        Text(
            text = "Get Your best profession with CineJobs",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
        )
        Box(
            modifier = Modifier
                .padding(top = 16.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(JobAccentBlue)
                .clickable { }
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Text(
                text = "Learn more",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun JobFilterSection(
    title: String,
    options: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    darkTheme: Boolean = false,
) {
    val surfaceColor = if (darkTheme) CardDark else JobSurface
    val borderColor = if (darkTheme) GlassBorder else JobBorder
    val titleColor = if (darkTheme) TextPrimary else JobTextPrimary
    val optionColor = if (darkTheme) TextSecondary else JobTextSecondary
    val mutedColor = if (darkTheme) TextMuted else JobTextMuted

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(surfaceColor)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = titleColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 12.dp),
        )
        options.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(option) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = option in selected,
                    onCheckedChange = { onToggle(option) },
                    colors = CheckboxDefaults.colors(
                        checkedColor = JobAccentBlue,
                        uncheckedColor = mutedColor,
                        checkmarkColor = Color.White,
                    ),
                )
                Text(
                    text = option,
                    style = MaterialTheme.typography.bodyMedium,
                    color = optionColor,
                )
            }
        }
    }
}

@Composable
private fun JobResultsContent(
    uiState: JobsUiState,
    gridColumns: Int,
    layoutMode: JobsLayoutMode,
    onSortChange: (JobSort) -> Unit,
    onBookmarkToggle: (String) -> Unit,
    onJobClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val horizontalPadding = if (layoutMode == JobsLayoutMode.Compact) 16.dp else 24.dp
    val isCompact = layoutMode == JobsLayoutMode.Compact

    LazyVerticalGrid(
        columns = GridCells.Fixed(gridColumns),
        contentPadding = PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = if (isCompact) 12.dp else 24.dp,
            bottom = 88.dp,
        ),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier,
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            JobResultsHeader(
                count = uiState.filtered.size,
                sort = uiState.sort,
                onSortChange = onSortChange,
                darkTheme = isCompact,
            )
        }

        if (uiState.filtered.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyState("No jobs found", "Try adjusting your search or filters.")
            }
        } else {
            items(uiState.filtered, key = { it.id }) { job ->
                LuckyJobCard(
                    job = job,
                    isSaved = job.id in uiState.savedJobIds,
                    onBookmarkToggle = { onBookmarkToggle(job.id) },
                    onClick = { onJobClick(job.id) },
                    darkTheme = isCompact,
                )
            }
        }
    }
}

@Composable
private fun JobResultsHeader(
    count: Int,
    sort: JobSort,
    onSortChange: (JobSort) -> Unit,
    darkTheme: Boolean = false,
) {
    val titleColor = if (darkTheme) TextPrimary else JobTextPrimary
    val badgeBg = if (darkTheme) SurfacePurple else JobTagBackground
    val badgeBorder = if (darkTheme) GlassBorder else JobBorder
    val badgeText = if (darkTheme) TextSecondary else JobTextSecondary
    val sortText = if (darkTheme) TextSecondary else JobTextSecondary
    val sortIcon = if (darkTheme) TextMuted else JobTextMuted

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Recommended jobs",
                style = MaterialTheme.typography.titleLarge,
                color = titleColor,
                fontWeight = FontWeight.Bold,
            )
            Box(
                modifier = Modifier
                    .padding(start = 10.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(badgeBg)
                    .border(1.dp, badgeBorder, RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = badgeText,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable {
                    val next = when (sort) {
                        JobSort.LastUpdated -> JobSort.SalaryHigh
                        JobSort.SalaryHigh -> JobSort.SalaryLow
                        JobSort.SalaryLow -> JobSort.Title
                        JobSort.Title -> JobSort.LastUpdated
                    }
                    onSortChange(next)
                }
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("☰", color = sortIcon, style = MaterialTheme.typography.bodySmall)
            Text(
                text = "Sort by: ${sort.displayLabel()}",
                style = MaterialTheme.typography.labelMedium,
                color = sortText,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LuckyJobCard(
    job: JobUiModel,
    isSaved: Boolean,
    onBookmarkToggle: () -> Unit,
    onClick: () -> Unit,
    darkTheme: Boolean = false,
) {
    val cardColor = if (darkTheme) {
        CardDark
    } else {
        JobCardPastels[job.cardTintIndex % JobCardPastels.size]
    }
    val dateColor = if (darkTheme) TextMuted else JobTextMuted
    val companyColor = if (darkTheme) TextSecondary else JobTextSecondary
    val titleColor = if (darkTheme) TextPrimary else JobTextPrimary
    val avatarBg = if (darkTheme) SurfacePurple else JobSurface
    val avatarText = if (darkTheme) TextPrimary else JobTextPrimary
    val tagBg = if (darkTheme) SurfacePurple.copy(alpha = 0.6f) else JobSurface.copy(alpha = 0.85f)
    val tagText = if (darkTheme) TextSecondary else JobTextSecondary
    val salaryColor = if (darkTheme) TextPrimary else JobTextPrimary
    val locationColor = if (darkTheme) TextMuted else JobTextMuted
    val bookmarkTint = if (isSaved) JobAccentBlue else if (darkTheme) TextMuted else JobTextMuted
    val cardBorder = if (darkTheme) GlassBorder else Color.Transparent
    val tags = job.buildTags()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(cardColor)
            .then(
                if (darkTheme) Modifier.border(1.dp, cardBorder, RoundedCornerShape(20.dp))
                else Modifier,
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = job.postedDate,
                style = MaterialTheme.typography.labelSmall,
                color = dateColor,
            )
            SavedIcon(
                tint = bookmarkTint,
                size = 20.dp,
                filled = isSaved,
                modifier = Modifier.clickable(onClick = onBookmarkToggle),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = job.company,
                    style = MaterialTheme.typography.labelMedium,
                    color = companyColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = job.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(avatarBg),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = job.company.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                    style = MaterialTheme.typography.titleMedium,
                    color = avatarText,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        FlowRow(
            modifier = Modifier.padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            tags.forEach { tag ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(tagBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = tagText,
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = job.salaryRange,
                    style = MaterialTheme.typography.titleSmall,
                    color = salaryColor,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = job.location,
                    style = MaterialTheme.typography.labelSmall,
                    color = locationColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (darkTheme) JobAccentBlue else JobPromoDark)
                    .clickable(onClick = onClick)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text(
                    text = "Details",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun JobMobileFiltersOverlay(
    visible: Boolean,
    uiState: JobsUiState,
    onQueryChange: (String) -> Unit,
    onSalaryRangeChange: (Int, Int) -> Unit,
    onScheduleToggle: (String) -> Unit,
    onEmploymentTypeToggle: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = Modifier
            .fillMaxSize()
            .zIndex(10f),
        enter = fadeIn(animationSpec = tween(220)) + slideInVertically(
            animationSpec = spring(
                dampingRatio = 0.85f,
                stiffness = Spring.StiffnessMediumLow,
            ),
            initialOffsetY = { it },
        ),
        exit = fadeOut(animationSpec = tween(180)) + slideOutVertically(
            animationSpec = tween(240),
            targetOffsetY = { it },
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .clickable(onClick = onDismiss),
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(0.9f)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(BackgroundElevated)
                    .clickable(
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() },
                        onClick = {},
                    )
                    .padding(24.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Filters",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Apply",
                        style = MaterialTheme.typography.labelLarge,
                        color = JobAccentBlue,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable(onClick = onDismiss),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    JobDarkSearchField(
                        value = uiState.query,
                        onValueChange = onQueryChange,
                        label = "Job Title",
                        icon = "🔍",
                        placeholder = "Designer",
                    )
                    JobDarkSearchField(
                        value = "Per month",
                        onValueChange = {},
                        label = "Pay Frequency",
                        icon = "🪙",
                        placeholder = "Per month",
                        readOnly = true,
                    )
                    JobSalaryRangeSlider(
                        minBound = uiState.salaryRangeMin,
                        maxBound = uiState.salaryRangeMax,
                        selectedMin = uiState.salaryMin,
                        selectedMax = uiState.salaryMax,
                        onRangeChange = onSalaryRangeChange,
                        modifier = Modifier.fillMaxWidth(),
                        darkTheme = true,
                    )
                    JobFilterSection(
                        title = "Working Schedule",
                        options = WorkingScheduleFilters,
                        selected = uiState.selectedSchedules,
                        onToggle = onScheduleToggle,
                        darkTheme = true,
                    )
                    JobFilterSection(
                        title = "Employment Type",
                        options = EmploymentTypeFilters,
                        selected = uiState.selectedEmploymentTypes,
                        onToggle = onEmploymentTypeToggle,
                        darkTheme = true,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

private fun JobSort.displayLabel(): String = when (this) {
    JobSort.LastUpdated -> "Last updated"
    JobSort.SalaryHigh -> "Salary: High to Low"
    JobSort.SalaryLow -> "Salary: Low to High"
    JobSort.Title -> "Title"
}

private fun JobUiModel.buildTags(): List<String> {
    val tags = mutableListOf<String>()
    val type = employmentType.lowercase()
    when {
        type.contains("part") -> tags.add("Part time")
        type.contains("full") -> tags.add("Full time")
        type.contains("intern") -> tags.add("Internship")
        type.contains("contract") || type.contains("project") -> tags.add("Project work")
    }
    when {
        title.lowercase().contains("senior") -> tags.add("Senior level")
        title.lowercase().contains("junior") -> tags.add("Junior level")
        title.lowercase().contains("lead") -> tags.add("Lead level")
    }
    if (isRemote) tags.add("Distant")
    if (category.isNotBlank()) tags.add(category)
    return tags.distinct().take(4)
}

private fun Int.formatSalary(): String =
    toString().reversed().chunked(3).joinToString(",").reversed()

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
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(job.title, style = MaterialTheme.typography.headlineMedium)
                    Text(job.company, style = MaterialTheme.typography.titleLarge, color = AccentPurple)
                    Text("${job.location} · ${job.employmentType}", color = TextSecondary)
                    Text(
                        "$${job.salaryFrom.formatSalary()} – $${job.salaryTo.formatSalary()}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    DetailBlock("Description", job.description)
                    DetailBlock("Requirements", job.qualifications.joinToString("\n• ", prefix = "• "))
                    DetailBlock("Benefits", "Competitive salary, flexible hours, remote options available.")
                    DetailBlock("Company", "${job.company} — ${job.openings} openings · Contact: ${job.contact}")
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
