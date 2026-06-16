package com.kmp.cineverse.presentation.navigation

enum class AppSection {
    Movies,
    Users,
    Todos,
    Products,
    Carts,
    Photos,
    Jobs,
    Games,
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
    data class Product(val id: String) : DetailOverlay()
    data class Photo(val id: String) : DetailOverlay()
    data class Job(val id: String) : DetailOverlay()
    data class Game(val id: String) : DetailOverlay()
    data class Blog(val id: String) : DetailOverlay()
}
