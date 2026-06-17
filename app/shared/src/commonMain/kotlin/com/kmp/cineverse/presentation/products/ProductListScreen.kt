package com.kmp.cineverse.presentation.products

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.ShopBackground
import com.kmp.cineverse.core.designsystem.ShopCream
import com.kmp.cineverse.core.designsystem.ShopGreen
import com.kmp.cineverse.core.designsystem.ShopGreenLight
import com.kmp.cineverse.core.designsystem.ShopOrange
import com.kmp.cineverse.core.designsystem.ShopSurface
import com.kmp.cineverse.core.designsystem.ShopTextMuted
import com.kmp.cineverse.core.designsystem.ShopTextPrimary
import com.kmp.cineverse.core.designsystem.ShopTextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.GridSkeleton
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.ProductUiModel

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ProductListScreen(
    uiState: ProductsUiState,
    onProductClick: (ProductUiModel) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onRetry: () -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier,
) {
    val columns = if (isWideLayoutPlatform) 4 else 2
    val listState = uiState.listState
    val gridState = rememberLazyGridState()

    LaunchedEffect(uiState.selectedCategory) {
        gridState.animateScrollToItem(0)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ShopBackground)
            .statusBarsPadding(),
    ) {
        ProductListTopBar()
        when (listState) {
            ContentListUiState.Loading -> GridSkeleton(columns = columns)
            is ContentListUiState.Error -> ErrorState(listState.message, onRetry)
            is ContentListUiState.Success -> {
                when {
                    uiState.allItems.isEmpty() -> EmptyState("No products", "Check back later.")
                    uiState.filteredItems.isEmpty() -> EmptyState(
                        "No products in this category",
                        "Try another category.",
                    )
                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(columns),
                            state = gridState,
                            contentPadding = PaddingValues(
                                start = if (isWideLayoutPlatform) 20.dp else 16.dp,
                                end = if (isWideLayoutPlatform) 20.dp else 16.dp,
                                bottom = 88.dp,
                            ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            item(key = "hero", span = { GridItemSpan(maxLineSpan) }) {
                                ProductListHeroBanner(productCount = uiState.allItems.size)
                            }
                            item(key = "categories", span = { GridItemSpan(maxLineSpan) }) {
                                ProductCategoryTabs(
                                    categories = uiState.categories,
                                    selected = uiState.selectedCategory,
                                    onCategorySelected = onCategorySelected,
                                )
                            }
                            item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Our Bestsellers",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = ShopTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "Sort: Best Matches",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ShopTextMuted,
                                    )
                                }
                            }
                            items(
                                items = uiState.filteredItems,
                                key = { it.id },
                            ) { product ->
                                ProductCard(
                                    product = product,
                                    onClick = { onProductClick(product) },
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductListTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ShopSurface)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("🐾", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "CineShop",
                style = MaterialTheme.typography.titleLarge,
                color = ShopGreen,
                fontWeight = FontWeight.Bold,
            )
        }
        if (isWideLayoutPlatform) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                listOf("Home", "Shop", "Brand", "About").forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (label == "Shop") ShopGreen else ShopTextSecondary,
                        fontWeight = if (label == "Shop") FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
        Text(
            text = "🛒",
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
private fun ProductListHeroBanner(productCount: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
            .height(if (isWideLayoutPlatform) 200.dp else 180.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(ShopGreen, ShopGreenLight),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(24.dp)
                .fillMaxWidth(0.65f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Everything You Need For A Better Experience",
                style = if (isWideLayoutPlatform) {
                    MaterialTheme.typography.headlineMedium
                } else {
                    MaterialTheme.typography.titleLarge
                },
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Premium collection · $productCount products available",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.8f),
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(ShopOrange)
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                Text(
                    text = "Shop Premium Collection",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Text(
            text = "🐾",
            style = MaterialTheme.typography.displayLarge,
            color = Color.White.copy(alpha = 0.08f),
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 32.dp),
        )
    }
}

@Composable
private fun ProductCategoryTabs(
    categories: List<String>,
    selected: String?,
    onCategorySelected: (String?) -> Unit,
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ProductCategoryChip(label = "All", selected = selected == null, onClick = { onCategorySelected(null) })
        categories.forEach { category ->
            ProductCategoryChip(
                label = category,
                selected = selected == category,
                onClick = { onCategorySelected(category) },
            )
        }
    }
}

@Composable
private fun ProductCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) Color.White else ShopTextSecondary,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(if (selected) ShopGreen else ShopCream)
            .border(
                width = if (selected) 0.dp else 1.dp,
                color = ShopTextMuted.copy(alpha = 0.3f),
                shape = RoundedCornerShape(24.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    )
}

/** @see ProductListScreen */
@Composable
fun ProductsScreen(
    uiState: ProductsUiState,
    onProductClick: (ProductUiModel) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onRetry: () -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier,
) = ProductListScreen(
    uiState = uiState,
    onProductClick = onProductClick,
    onCategorySelected = onCategorySelected,
    onRetry = onRetry,
    sharedTransitionScope = sharedTransitionScope,
    animatedVisibilityScope = animatedVisibilityScope,
    modifier = modifier,
)
