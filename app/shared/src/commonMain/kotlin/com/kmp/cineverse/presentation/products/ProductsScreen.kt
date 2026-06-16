package com.kmp.cineverse.presentation.products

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.ProductUiModel
import com.kmp.cineverse.presentation.state.formatPrice
import com.kmp.cineverse.presentation.state.formatRating
import kotlin.math.absoluteValue

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ProductsScreen(
    uiState: ProductsUiState,
    onProductClick: (String) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onRetry: () -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    modifier: Modifier = Modifier,
) {
    val columns = if (isWideLayoutPlatform) 4 else 2
    val listState = uiState.listState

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
                    listState.items.isEmpty() -> EmptyState("No products", "Check back later.")
                    else -> {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 88.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            item {
                                ShopHeroBanner(productCount = listState.items.size)
                            }
                            item {
                                ShopCategoryTabs(
                                    categories = uiState.categories,
                                    selected = uiState.selectedCategory,
                                    onCategorySelected = onCategorySelected,
                                )
                            }
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 12.dp),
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
                            item {
                                Column(
                                    modifier = Modifier.padding(horizontal = if (isWideLayoutPlatform) 20.dp else 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    uiState.filteredItems.chunked(columns).forEach { rowItems ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(IntrinsicSize.Max),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            rowItems.forEach { product ->
                                                ShopProductCard(
                                                    product = product,
                                                    onClick = { onProductClick(product.id) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .fillMaxHeight(),
                                                )
                                            }
                                            repeat(columns - rowItems.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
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
            .padding(horizontal = 16.dp, vertical = 12.dp)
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
            .padding(horizontal = 16.dp, vertical = 8.dp),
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

@Composable
private fun ShopProductCard(
    product: ProductUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val discount = ((product.id.hashCode().absoluteValue % 35) + 15)
    val originalPrice = product.price * (1 + discount / 100.0)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ShopSurface)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(12.dp)),
            )
            if (discount >= 20) {
                Text(
                    text = "$discount% OFF",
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
            modifier = Modifier.height(40.dp),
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
                    text = originalPrice.formatPrice(),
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
            text = "${(product.id.hashCode().absoluteValue % 400) + 50} Reviews",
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
fun ProductDetailsScreen(
    uiState: ContentDetailUiState<ProductUiModel>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentWidth = if (isWideLayoutPlatform) {
        Modifier.fillMaxWidth().widthIn(max = 520.dp)
    } else {
        Modifier.fillMaxWidth()
    }
    val horizontalPadding = if (isWideLayoutPlatform) 48.dp else 20.dp

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ShopBackground)
            .statusBarsPadding(),
    ) {
        BackHeader("Product", onBack)
        when (uiState) {
            ContentDetailUiState.Loading -> LoadingState(modifier = Modifier.fillMaxSize())
            is ContentDetailUiState.Error -> ErrorState(uiState.message, onRetry, modifier = Modifier.fillMaxSize())
            is ContentDetailUiState.Success -> {
                val p = uiState.item
                val discount = ((p.id.hashCode().absoluteValue % 35) + 15)
                val originalPrice = p.price * (1 + discount / 100.0)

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
                            AsyncImage(
                                model = p.imageUrl,
                                contentDescription = p.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.2f)
                                    .clip(RoundedCornerShape(20.dp)),
                                contentScale = ContentScale.Crop,
                            )
                            Text(
                                text = p.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ShopTextPrimary,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = p.price.formatPrice(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = ShopGreen,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = originalPrice.formatPrice(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ShopTextMuted,
                                    textDecoration = TextDecoration.LineThrough,
                                )
                                Text(
                                    text = "★ ${p.rating.formatRating()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ShopTextSecondary,
                                )
                            }
                            Text(
                                text = p.category,
                                style = MaterialTheme.typography.labelLarge,
                                color = ShopGreenLight,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ShopCream)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                            Text(
                                text = "In stock: ${p.stock} units",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ShopTextSecondary,
                            )
                            Text(
                                text = p.description,
                                style = MaterialTheme.typography.bodyLarge,
                                color = ShopTextSecondary,
                            )
                            Text(
                                text = "By ${p.manufacturer}",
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
                        }
                    }
                }
            }
        }
    }
}
