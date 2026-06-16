package com.kmp.cineverse.presentation.users

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.ContentCard
import com.kmp.cineverse.presentation.components.EllipsisText
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.GridSkeleton
import com.kmp.cineverse.presentation.components.ListSkeleton
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.components.SectionHeader
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.components.UniformCardSizes
import com.kmp.cineverse.presentation.state.UserUiModel

@Composable
fun UsersScreen(
    uiState: ContentListUiState<UserUiModel>,
    onUserClick: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().background(BackgroundDark).statusBarsPadding(),
    ) {
        SectionHeader(title = "Users", subtitle = "Team members & contacts")
        when (uiState) {
            ContentListUiState.Loading -> if (isWideLayoutPlatform) GridSkeleton() else ListSkeleton()
            is ContentListUiState.Error -> ErrorState(message = uiState.message, onRetry = onRetry)
            is ContentListUiState.Success -> {
                if (uiState.items.isEmpty()) {
                    EmptyState("No users", "No users found.")
                } else if (isWideLayoutPlatform) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(220.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize().padding(bottom = 16.dp),
                    ) {
                        items(uiState.items, key = { it.id }) { user ->
                            UserCard(user, onClick = { onUserClick(user.id) })
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize().padding(bottom = 88.dp),
                    ) {
                        items(uiState.items, key = { it.id }) { user ->
                            UserCard(user, onClick = { onUserClick(user.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserCard(user: UserUiModel, onClick: () -> Unit) {
    ContentCard(
        modifier = Modifier
            .height(UniformCardSizes.userCardHeight)
            .clickable(onClick = onClick),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(
                model = user.avatarUrl,
                contentDescription = user.fullName,
                modifier = Modifier.size(56.dp).clip(CircleShape),
                contentScale = ContentScale.Crop,
            )
            Column(modifier = Modifier.weight(1f)) {
                EllipsisText(text = user.fullName, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                EllipsisText(text = user.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                EllipsisText(text = user.company, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 2.dp), maxLines = 1)
            }
        }
    }
}

@Composable
fun UserDetailsScreen(
    uiState: ContentDetailUiState<UserUiModel>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(BackgroundDark)) {
        com.kmp.cineverse.presentation.components.BackHeader("Profile", onBack)
        when (uiState) {
            ContentDetailUiState.Loading -> LoadingState()
            is ContentDetailUiState.Error -> ErrorState(uiState.message, onRetry)
            is ContentDetailUiState.Success -> {
                val user = uiState.item
                LazyColumn(
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            AsyncImage(
                                model = user.avatarUrl,
                                contentDescription = null,
                                modifier = Modifier.size(120.dp).clip(CircleShape),
                                contentScale = ContentScale.Crop,
                            )
                            Text(text = user.fullName, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(top = 16.dp))
                            Text(text = user.company, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                        }
                    }
                    item { DetailSection("Contact", listOf("Email: ${user.email}", "Phone: ${user.phone}")) }
                    item { DetailSection("Address", listOf(user.addressLine)) }
                    item { DetailSection("Company", listOf(user.company)) }
                }
            }
        }
    }
}

@Composable
private fun DetailSection(title: String, lines: List<String>) {
    ContentCard {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        lines.forEach { line ->
            Text(text = line, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.padding(top = 8.dp))
        }
    }
}
