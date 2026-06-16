package com.kmp.cineverse.presentation.products

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Alignment
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.BackHeader
import com.kmp.cineverse.presentation.components.ContentCard
import com.kmp.cineverse.presentation.components.EllipsisText
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.GridSkeleton
import com.kmp.cineverse.presentation.components.HorizontalCarouselSection
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.components.SectionHeader
import com.kmp.cineverse.presentation.components.UniformCardSizes
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.ProductUiModel
import com.kmp.cineverse.presentation.state.formatPrice
import com.kmp.cineverse.presentation.state.formatRating

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ProductsScreen(
    uiState: ContentListUiState<ProductUiModel>,
    onProductClick: (String) -> Unit,
    onRetry: () -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    modifier: Modifier = Modifier,
) {
    val columns = if (isWideLayoutPlatform) 4 else 2
    Column(modifier = modifier.fillMaxSize().background(BackgroundDark).statusBarsPadding()) {
        SectionHeader(title = "Products", subtitle = "Shop the collection")
        when (uiState) {
            ContentListUiState.Loading -> GridSkeleton(columns = columns)
            is ContentListUiState.Error -> ErrorState(uiState.message, onRetry)
            is ContentListUiState.Success -> {
                when {
                    uiState.items.isEmpty() -> EmptyState("No products", "Check back later.")
                    !isWideLayoutPlatform -> {
                        LazyColumn(
                            contentPadding = PaddingValues(bottom = 88.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            item {
                                HorizontalCarouselSection(
                                    title = "Trending Products",
                                    items = uiState.items.take(12),
                                    key = { it.id },
                                ) { product ->
                                    ProductGridItem(
                                        product = product,
                                        onClick = { onProductClick(product.id) },
                                        modifier = Modifier.width(UniformCardSizes.carouselProductWidth),
                                    )
                                }
                            }
                            item { SectionHeader(title = "All Products") }
                            item {
                                Column(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    uiState.items.chunked(2).forEach { rowItems ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        ) {
                                            rowItems.forEach { product ->
                                                ProductGridItem(
                                                    product = product,
                                                    onClick = { onProductClick(product.id) },
                                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                                )
                                            }
                                            if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(columns),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(uiState.items, key = { it.id }) { product ->
                                ProductGridItem(
                                    product = product,
                                    onClick = { onProductClick(product.id) },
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
private fun ProductGridItem(
    product: ProductUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ContentCard(
        modifier = modifier
            .height(UniformCardSizes.productGridHeight)
            .clickable(onClick = onClick),
    ) {
        AsyncImage(
            model = product.imageUrl,
            contentDescription = product.name,
            modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop,
        )
        EllipsisText(
            text = product.name,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(top = 8.dp).height(40.dp),
            maxLines = 2,
        )
        Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            EllipsisText(text = product.price.formatPrice(), style = MaterialTheme.typography.titleMedium, color = AccentPurple, maxLines = 1, modifier = Modifier.weight(1f))
            EllipsisText(text = "★ ${product.rating.formatRating()}", style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
        EllipsisText(text = product.category, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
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
            .background(BackgroundDark)
            .statusBarsPadding(),
    ) {
        BackHeader("Product", onBack)
        when (uiState) {
            ContentDetailUiState.Loading -> LoadingState(modifier = Modifier.fillMaxSize())
            is ContentDetailUiState.Error -> ErrorState(uiState.message, onRetry, modifier = Modifier.fillMaxSize())
            is ContentDetailUiState.Success -> {
                val p = uiState.item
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
                            Text(text = p.name, style = MaterialTheme.typography.headlineMedium)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text(
                                    text = p.price.formatPrice(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = AccentPurple,
                                )
                                Text(
                                    text = "★ ${p.rating.formatRating()}",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                            }
                            Text(text = p.category, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                            Text(text = "In stock: ${p.stock} units", style = MaterialTheme.typography.bodyMedium)
                            Text(text = p.description, style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                            Text(text = "By ${p.manufacturer}", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}
