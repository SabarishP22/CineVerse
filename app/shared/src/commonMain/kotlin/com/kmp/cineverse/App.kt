package com.kmp.cineverse

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import coil3.ImageLoader
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.setSingletonImageLoaderFactory
import coil3.network.ktor3.KtorNetworkFetcherFactory
import com.kmp.cineverse.core.CineVerseContainer
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.CineVerseTheme
import com.kmp.cineverse.core.network.createHttpClient
import com.kmp.cineverse.presentation.navigation.CineVerseNavGraph
import com.kmp.cineverse.presentation.saved.SavedMoviesStore

@OptIn(ExperimentalCoilApi::class)
@Composable
fun App(onExitApp: () -> Unit = {}) {
    val container = remember { CineVerseContainer() }
    val savedMoviesStore = remember { SavedMoviesStore() }

    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components {
                add(KtorNetworkFetcherFactory(createHttpClient()))
            }
            .build()
    }

    CineVerseTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = BackgroundDark,
        ) {
            CineVerseNavGraph(
                container = container,
                savedMoviesStore = savedMoviesStore,
                onExitApp = onExitApp,
            )
        }
    }
}
