package com.kmp.cineverse.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.GlassBorder
import com.kmp.cineverse.core.designsystem.GlassWhite
import com.kmp.cineverse.core.designsystem.TextPrimary
import com.kmp.cineverse.core.designsystem.TextSecondary

object UniformCardSizes {
    val movieGridHeight = 268.dp
    val exploreTileHeight = 96.dp
    val listCardMinHeight = 88.dp
    val carouselBlogWidth = 280.dp
    val carouselBlogHeight = 300.dp
    val carouselProductWidth = 180.dp
    val carouselProductHeight = 268.dp
    val carouselJobWidth = 260.dp
    val carouselJobHeight = 132.dp
    val carouselPhotoWidth = 160.dp
    val carouselPhotoImageHeight = 140.dp
    val carouselPhotoCaptionHeight = 40.dp
    val productGridHeight = 268.dp
    val blogGridHeight = 160.dp
    val userCardHeight = 96.dp
    val todoCardHeight = 88.dp
    val jobListCardHeight = 128.dp
    val cartCardHeight = 88.dp
}

@Composable
fun EllipsisText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    maxLines: Int = 1,
) {
    Text(
        text = text,
        style = style,
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@Composable
fun ContentCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GlassWhite)
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
            .padding(16.dp),
        content = content,
    )
}

@Composable
fun FixedContentCard(
    width: Dp,
    height: Dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    ContentCard(
        modifier = modifier
            .width(width)
            .height(height)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        content = content,
    )
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    ContentCard(modifier = modifier.height(UniformCardSizes.listCardMinHeight)) {
        EllipsisText(text = value, style = MaterialTheme.typography.headlineMedium, maxLines = 1)
        EllipsisText(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(top = 4.dp),
            maxLines = 1,
        )
    }
}

@Composable
fun BackHeader(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Row(
        modifier = modifier
            .fillMaxWidth()
            .background(BackgroundDark)
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            BackIcon(tint = TextPrimary)
        }
        EllipsisText(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary,
            modifier = Modifier.padding(start = 4.dp).weight(1f),
            maxLines = 1,
        )
    }
}
