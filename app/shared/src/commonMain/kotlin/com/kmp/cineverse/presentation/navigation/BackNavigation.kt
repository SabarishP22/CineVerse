package com.kmp.cineverse.presentation.navigation

enum class NavigationBackAction {
    CloseDetail,
    CloseMovieSearch,
    CloseSaved,
    GoToExplore,
    GoToHome,
    ExitApp,
}

private val exploreSubSections = setOf(
    AppSection.Users,
    AppSection.Todos,
    AppSection.Carts,
    AppSection.Photos,
    AppSection.Blogs,
)

private val mobileRootTabs = setOf(
    AppSection.Products,
    AppSection.Explore,
    AppSection.Jobs,
    AppSection.GlobalSearch,
)

fun resolveNavigationBackAction(
    detailOverlay: DetailOverlay?,
    showMovieSearch: Boolean,
    showSaved: Boolean,
    selectedSection: AppSection,
): NavigationBackAction = when {
    detailOverlay != null -> NavigationBackAction.CloseDetail
    showMovieSearch -> NavigationBackAction.CloseMovieSearch
    showSaved -> NavigationBackAction.CloseSaved
    selectedSection in exploreSubSections -> NavigationBackAction.GoToExplore
    selectedSection in mobileRootTabs -> NavigationBackAction.GoToHome
    else -> NavigationBackAction.ExitApp
}

fun applyNavigationBackAction(
    action: NavigationBackAction,
    onDetailClose: () -> Unit,
    onShowMovieSearchChange: (Boolean) -> Unit,
    onShowSavedChange: (Boolean) -> Unit,
    onSectionSelected: (AppSection) -> Unit,
    onExitApp: () -> Unit,
) {
    when (action) {
        NavigationBackAction.CloseDetail -> onDetailClose()
        NavigationBackAction.CloseMovieSearch -> onShowMovieSearchChange(false)
        NavigationBackAction.CloseSaved -> onShowSavedChange(false)
        NavigationBackAction.GoToExplore -> onSectionSelected(AppSection.Explore)
        NavigationBackAction.GoToHome -> onSectionSelected(AppSection.Movies)
        NavigationBackAction.ExitApp -> onExitApp()
    }
}
