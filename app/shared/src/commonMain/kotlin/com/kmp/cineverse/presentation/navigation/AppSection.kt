package com.kmp.cineverse.presentation.navigation

import com.kmp.cineverse.presentation.state.PhotoUiModel
import com.kmp.cineverse.presentation.state.ProductUiModel

enum class AppSection {
    Movies,
    Users,
    Todos,
    Products,
    Carts,
    Photos,
    Jobs,
    Blogs,
    Explore,
    GlobalSearch,
}

enum class MobileNavTab {
    Movies,
    Products,
    Explore,
    Jobs,
    Profile,
}

fun MobileNavTab.toAppSection(): AppSection = when (this) {
    MobileNavTab.Movies -> AppSection.Movies
    MobileNavTab.Products -> AppSection.Products
    MobileNavTab.Jobs -> AppSection.Jobs
    MobileNavTab.Explore -> AppSection.Explore
    MobileNavTab.Profile -> AppSection.GlobalSearch
}

sealed class DetailOverlay {
    data class Movie(val id: String) : DetailOverlay()
    data class User(val id: String) : DetailOverlay()
    data class Product(val id: String, val preview: ProductUiModel? = null) : DetailOverlay()
    data class Photo(val id: String, val gallery: List<PhotoUiModel> = emptyList()) : DetailOverlay()
    data class Job(val id: String) : DetailOverlay()
    data class Blog(val id: String) : DetailOverlay()
}
