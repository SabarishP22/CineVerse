package com.kmp.cineverse.presentation.compose

import com.kmp.cineverse.domain.model.Movie
import com.kmp.cineverse.presentation.state.MovieUiModel

fun List<MovieUiModel>.dedupeUiMoviesForCompose(
    screen: String,
    scope: String,
): List<MovieUiModel> = ComposeListKeys.dedupeByIdPreservingOrder(screen, scope, this) { it.id }

fun List<Movie>.dedupeDomainMoviesForCompose(
    screen: String,
    scope: String,
): List<Movie> = ComposeListKeys.dedupeByIdPreservingOrder(screen, scope, this) { it.id }
