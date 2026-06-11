package com.kmp.cineverse.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data class DetailsRoute(val movieId: String)

@Serializable
data object SearchRoute
