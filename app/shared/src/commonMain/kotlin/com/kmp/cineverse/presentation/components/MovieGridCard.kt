package com.kmp.cineverse.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.CardDark
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.presentation.state.MovieUiModel

@Composable
fun MovieGridCard(
    movie: MovieUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .height(UniformCardSizes.movieGridHeight)
            .clip(RoundedCornerShape(20.dp))
            .background(CardDark)
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {
        MoviePoster(
            url = movie.posterUrl,
            contentDescription = movie.title,
            modifier = Modifier.fillMaxWidth(),
            height = 180.dp,
        )
        Spacer(modifier = Modifier.height(8.dp))
        EllipsisText(
            text = movie.title,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            modifier = Modifier.height(44.dp),
        )
        EllipsisText(
            text = movie.language.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            maxLines = 1,
        )
    }
}
