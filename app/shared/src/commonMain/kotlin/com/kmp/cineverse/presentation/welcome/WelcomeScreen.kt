package com.kmp.cineverse.presentation.welcome

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kmp.cineverse.core.designsystem.AccentGradient
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.WelcomeGradient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun WelcomeScreen(
    posterUrls: List<String>,
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentAlpha = remember { Animatable(0f) }
    val contentOffset = remember { Animatable(40f) }
    val buttonScale = remember { Animatable(0.9f) }

    LaunchedEffect(Unit) {
        launch {
            contentAlpha.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
        }
        launch {
            contentOffset.animateTo(0f, tween(900, easing = FastOutSlowInEasing))
        }
        delay(500)
        buttonScale.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
    ) {
        PosterCollageBackground(posterUrls = posterUrls)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(WelcomeGradient),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 28.dp, vertical = 32.dp)
                .graphicsLayer {
                    alpha = contentAlpha.value
                    translationY = contentOffset.value
                },
            verticalArrangement = Arrangement.Bottom,
        ) {
            Text(
                text = "Welcome to",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White.copy(alpha = 0.85f),
            )
            Text(
                text = "CineVerse",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "The best movie streaming app to make your days great!",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.75f),
                textAlign = TextAlign.Start,
            )
            Spacer(modifier = Modifier.height(36.dp))
            Button(
                onClick = onGetStarted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .graphicsLayer { scaleX = buttonScale.value; scaleY = buttonScale.value }
                    .clip(RoundedCornerShape(28.dp))
                    .background(AccentGradient),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            ) {
                Text(
                    text = "Get Started",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PosterCollageBackground(
    posterUrls: List<String>,
    modifier: Modifier = Modifier,
) {
    val urls = remember(posterUrls) {
        if (posterUrls.isEmpty()) {
            List(12) { null as String? }
        } else {
            List(12) { index -> posterUrls[index % posterUrls.size] }
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
    ) {
        val columns = 3
        val rows = 4
        val cellWidth = maxWidth / columns
        val cellHeight = maxHeight / rows

        urls.forEachIndexed { index, url ->
            val col = index % columns
            val row = index / columns
            val rotation = if (index % 2 == 0) -8f else 8f

            Box(
                modifier = Modifier
                    .padding(
                        start = cellWidth * col + 4.dp,
                        top = cellHeight * row + 4.dp,
                    )
                    .rotate(rotation)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AccentPurple.copy(alpha = 0.15f)),
            ) {
                if (url != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalPlatformContext.current)
                            .data(url)
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .height(cellHeight - 8.dp)
                            .fillMaxWidth(0.32f),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .height(cellHeight - 8.dp)
                            .fillMaxWidth(0.32f)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        AccentPurple.copy(alpha = 0.3f),
                                        BackgroundDark.copy(alpha = 0.6f),
                                    ),
                                ),
                            ),
                    )
                }
            }
        }
    }
}
