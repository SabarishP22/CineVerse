package com.kmp.cineverse.presentation.products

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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.sp
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.AccentPurpleLight
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.CardDark
import com.kmp.cineverse.core.designsystem.GlassBorder
import com.kmp.cineverse.core.designsystem.ShopOrange
import com.kmp.cineverse.core.designsystem.SurfacePurple
import com.kmp.cineverse.core.designsystem.TextMuted
import com.kmp.cineverse.core.designsystem.TextPrimary
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.GridSkeleton
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.ProductUiModel

@Composable
fun ProductListScreen(
    uiState: ProductsUiState,
    onProductClick: (ProductUiModel) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onRetry: () -> Unit,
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
            .background(BackgroundDark)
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
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "Sort: Best Matches",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextMuted,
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
    val isCompact = !isWideLayoutPlatform

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardDark)
            .padding(
                horizontal = if (isCompact) 16.dp else 20.dp,
                vertical = if (isCompact) 12.dp else 14.dp,
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 10.dp else 6.dp),
        ) {
            if (isCompact) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AccentPurple),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("🐾", style = MaterialTheme.typography.titleMedium)
                }
            } else {
                Text("🐾", style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = "Shopping",
                style = if (isCompact) {
                    MaterialTheme.typography.headlineSmall
                } else {
                    MaterialTheme.typography.titleLarge
                },
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
        }
        if (isWideLayoutPlatform) {
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                listOf("Home", "Shop", "Brand", "About").forEach { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (label == "Shop") AccentPurpleLight else TextSecondary,
                        fontWeight = if (label == "Shop") FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
        Box(
            modifier = if (isCompact) {
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfacePurple)
            } else {
                Modifier
            },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "🛒",
                style = if (isCompact) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.titleMedium
                },
            )
        }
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
                    colors = listOf(SurfacePurple, AccentPurple.copy(alpha = 0.85f)),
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
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(ShopOrange)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Shop Premium Collection",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.White,
                        lineHeight = 22.sp,
                    ),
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
        color = if (selected) Color.White else TextSecondary,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(if (selected) AccentPurple else CardDark)
            .border(
                width = if (selected) 0.dp else 1.dp,
                color = if (selected) Color.Transparent else GlassBorder,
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
    modifier: Modifier = Modifier,
) = ProductListScreen(
    uiState = uiState,
    onProductClick = onProductClick,
    onCategorySelected = onCategorySelected,
    onRetry = onRetry,
    modifier = modifier,
)
