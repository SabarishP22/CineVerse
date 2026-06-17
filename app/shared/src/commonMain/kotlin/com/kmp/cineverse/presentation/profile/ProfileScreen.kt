package com.kmp.cineverse.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.kmp.cineverse.presentation.components.screenTopHorizontalInsets
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentGradient
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.GlassBorder
import com.kmp.cineverse.core.designsystem.GlassWhite
import com.kmp.cineverse.core.designsystem.TextMuted
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.presentation.components.ProfileIcon

@Composable
fun ProfileScreen(
    savedCount: Int,
    onSavedClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
    ) {
        Text(
            text = "Profile",
            style = MaterialTheme.typography.displayMedium,
            modifier = Modifier
                .fillMaxWidth()
                .screenTopHorizontalInsets()
                .padding(bottom = 8.dp),
        )

        Column(modifier = Modifier.padding(horizontal = 10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            AccentPurple.copy(alpha = 0.35f),
                            Color(0xFF2A2340),
                        ),
                    ),
                )
                .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                .padding(24.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(AccentGradient),
                    contentAlignment = Alignment.Center,
                ) {
                    ProfileIcon(tint = Color.White, size = 36.dp, filled = true)
                }
                Column {
                    Text(
                        text = "Movie Lover",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = "CineVerse Member",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        ProfileStatCard(label = "Saved Movies", value = savedCount.toString(), onClick = onSavedClick)
        Spacer(modifier = Modifier.height(12.dp))
        ProfileStatCard(label = "Watchlist", value = "Coming soon")
        Spacer(modifier = Modifier.height(12.dp))
        ProfileStatCard(label = "App Version", value = "1.0.0")
        }
    }
}

@Composable
private fun ProfileStatCard(
    label: String,
    value: String,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GlassWhite)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = AccentPurple,
        )
    }
}
