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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kmp.cineverse.core.designsystem.ShopBackground
import com.kmp.cineverse.core.designsystem.ShopCream
import com.kmp.cineverse.core.designsystem.ShopDiscountBadge
import com.kmp.cineverse.core.designsystem.ShopGreen
import com.kmp.cineverse.core.designsystem.ShopGreenLight
import com.kmp.cineverse.core.designsystem.ShopOrange
import com.kmp.cineverse.core.designsystem.ShopSurface
import com.kmp.cineverse.core.designsystem.ShopTextMuted
import com.kmp.cineverse.core.designsystem.ShopTextPrimary
import com.kmp.cineverse.core.designsystem.ShopTextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.BackHeader
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.GridSkeleton
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.compose.ComposeListKeys
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.ProductUiModel
import com.kmp.cineverse.presentation.state.formatPrice
import com.kmp.cineverse.presentation.state.formatRating

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ProductsScreen(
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
        ShopTopBar()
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
                                ShopHeroBanner(productCount = uiState.allItems.size)
                            }
                            item(key = "categories", span = { GridItemSpan(maxLineSpan) }) {
                                ShopCategoryTabs(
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
                                ShopProductCard(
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
private fun ShopTopBar() {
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
private fun ShopHeroBanner(productCount: Int) {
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
private fun ShopCategoryTabs(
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
        ShopCategoryChip(label = "All", selected = selected == null, onClick = { onCategorySelected(null) })
        categories.forEach { category ->
            ShopCategoryChip(
                label = category,
                selected = selected == category,
                onClick = { onCategorySelected(category) },
            )
        }
    }
}

@Composable
private fun ShopCategoryChip(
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

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun ShopProductCard(
    product: ProductUiModel,
    onClick: () -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier,
) {
    val imageModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                rememberSharedContentState(key = ComposeListKeys.sharedProductImageKey(product.id)),
                animatedVisibilityScope = animatedVisibilityScope,
            )
        }
    } else {
        Modifier
    }
    val titleModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                rememberSharedContentState(key = ComposeListKeys.sharedProductTitleKey(product.id)),
                animatedVisibilityScope = animatedVisibilityScope,
            )
        }
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ShopSurface)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box {
            ShopProductImage(
                url = product.imageUrl,
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .then(imageModifier),
            )
            if (product.discountPercent >= 20) {
                Text(
                    text = "${product.discountPercent}% OFF",
                    style = MaterialTheme.typography.labelSmall,
                    color = ShopTextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(ShopDiscountBadge)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
        Text(
            text = product.name,
            style = MaterialTheme.typography.titleSmall,
            color = ShopTextPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = titleModifier.height(40.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = product.price.formatPrice(),
                    style = MaterialTheme.typography.titleMedium,
                    color = ShopGreen,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = product.originalPrice.formatPrice(),
                    style = MaterialTheme.typography.labelSmall,
                    color = ShopTextMuted,
                    textDecoration = TextDecoration.LineThrough,
                )
            }
            Text(
                text = "★ ${product.rating.formatRating()}",
                style = MaterialTheme.typography.labelMedium,
                color = ShopTextSecondary,
            )
        }
        Text(
            text = "${product.reviewCount} Reviews",
            style = MaterialTheme.typography.labelSmall,
            color = ShopTextMuted,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(ShopOrange)
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Add to cart",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun ShopProductImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
) {
    AsyncImage(
        model = ImageRequest.Builder(LocalPlatformContext.current)
            .data(url)
            .crossfade(true)
            .memoryCacheKey(url)
            .build(),
        contentDescription = contentDescription,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ShopCream),
    )
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ProductDetailsScreen(
    uiState: ContentDetailUiState<ProductUiModel>,
    productId: String,
    previewProduct: ProductUiModel? = null,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier,
) {
    val contentWidth = if (isWideLayoutPlatform) {
        Modifier.fillMaxWidth().widthIn(max = 520.dp)
    } else {
        Modifier.fillMaxWidth()
    }
    val horizontalPadding = if (isWideLayoutPlatform) 48.dp else 20.dp
    val displayProduct = (uiState as? ContentDetailUiState.Success)?.item ?: previewProduct

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ShopBackground)
            .statusBarsPadding(),
    ) {
        BackHeader("Product", onBack)
        when (uiState) {
            ContentDetailUiState.Loading -> {
                if (displayProduct != null) {
                    ProductDetailsBody(
                        product = displayProduct,
                        productId = productId,
                        contentWidth = contentWidth,
                        horizontalPadding = horizontalPadding,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        showLoadingFooter = true,
                    )
                } else {
                    LoadingState(modifier = Modifier.fillMaxSize())
                }
            }
            is ContentDetailUiState.Error -> ErrorState(uiState.message, onRetry, modifier = Modifier.fillMaxSize())
            is ContentDetailUiState.Success -> {
                ProductDetailsBody(
                    product = uiState.item,
                    productId = productId,
                    contentWidth = contentWidth,
                    horizontalPadding = horizontalPadding,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    showLoadingFooter = false,
                )
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun ProductDetailsBody(
    product: ProductUiModel,
    productId: String,
    contentWidth: Modifier,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    showLoadingFooter: Boolean,
) {
    val imageModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedElement(
                rememberSharedContentState(key = ComposeListKeys.sharedProductImageKey(productId)),
                animatedVisibilityScope = animatedVisibilityScope,
            )
        }
    } else {
        Modifier
    }
    val titleModifier = if (sharedTransitionScope != null && animatedVisibilityScope != null) {
        with(sharedTransitionScope) {
            Modifier.sharedBounds(
                rememberSharedContentState(key = ComposeListKeys.sharedProductTitleKey(productId)),
                animatedVisibilityScope = animatedVisibilityScope,
            )
        }
    } else {
        Modifier
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = 16.dp,
            bottom = 32.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        item {
            Column(
                modifier = contentWidth,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ShopProductImage(
                    url = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.2f)
                        .then(imageModifier),
                )
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ShopTextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = titleModifier,
                )
                if (!showLoadingFooter) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = product.price.formatPrice(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = ShopGreen,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = product.originalPrice.formatPrice(),
                            style = MaterialTheme.typography.titleMedium,
                            color = ShopTextMuted,
                            textDecoration = TextDecoration.LineThrough,
                        )
                        Text(
                            text = "★ ${product.rating.formatRating()}",
                            style = MaterialTheme.typography.titleMedium,
                            color = ShopTextSecondary,
                        )
                    }
                    Text(
                        text = product.category,
                        style = MaterialTheme.typography.labelLarge,
                        color = ShopGreenLight,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(ShopCream)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                    Text(
                        text = "In stock: ${product.stock} units",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ShopTextSecondary,
                    )
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ShopTextSecondary,
                    )
                    Text(
                        text = "By ${product.manufacturer}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ShopTextMuted,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(ShopOrange)
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Add to cart",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                } else {
                    LoadingState(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        message = "Loading product details...",
                    )
                }
            }
        }
    }
}
