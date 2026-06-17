package com.kmp.cineverse.presentation.products

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPurpleLight
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.CardDark
import com.kmp.cineverse.core.designsystem.ShopDiscountBadge
import com.kmp.cineverse.core.designsystem.ShopOrange
import com.kmp.cineverse.core.designsystem.SurfacePurple
import com.kmp.cineverse.core.designsystem.TextMuted
import com.kmp.cineverse.core.designsystem.TextPrimary
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.BackHeader
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ProductUiModel
import com.kmp.cineverse.presentation.state.formatPrice
import com.kmp.cineverse.presentation.state.formatRating

private val detailCardShape = RoundedCornerShape(0.dp)
private val discountShape = RoundedCornerShape(8.dp)
private val wideImageShape = RoundedCornerShape(24.dp)

@Composable
fun ProductDetailScreen(
    uiState: ContentDetailUiState<ProductUiModel>,
    productId: String,
    previewProduct: ProductUiModel? = null,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val displayProduct = (uiState as? ContentDetailUiState.Success)?.item ?: previewProduct

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark),
    ) {
        BackHeader("Product", onBack)

        when (uiState) {
            ContentDetailUiState.Loading -> {
                if (displayProduct != null) {
                    ProductDetailContent(
                        product = displayProduct,
                        productId = productId,
                        showLoadingFooter = true,
                    )
                } else {
                    LoadingState(modifier = Modifier.fillMaxSize())
                }
            }
            is ContentDetailUiState.Error -> ErrorState(uiState.message, onRetry, modifier = Modifier.fillMaxSize())
            is ContentDetailUiState.Success -> {
                ProductDetailContent(
                    product = uiState.item,
                    productId = productId,
                    showLoadingFooter = false,
                )
            }
        }
    }
}

/** @see ProductDetailScreen */
@Composable
fun ProductDetailsScreen(
    uiState: ContentDetailUiState<ProductUiModel>,
    productId: String,
    previewProduct: ProductUiModel? = null,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) = ProductDetailScreen(
    uiState = uiState,
    productId = productId,
    previewProduct = previewProduct,
    onBack = onBack,
    onRetry = onRetry,
    modifier = modifier,
)

@Composable
private fun ProductDetailContent(
    product: ProductUiModel,
    productId: String,
    showLoadingFooter: Boolean,
) {
    if (isWideLayoutPlatform) {
        ProductDetailWideBody(
            product = product,
            showLoadingFooter = showLoadingFooter,
        )
    } else {
        ProductDetailMobileBody(
            product = product,
            productId = productId,
            showLoadingFooter = showLoadingFooter,
        )
    }
}

@Composable
private fun ProductDetailWideBody(
    product: ProductUiModel,
    showLoadingFooter: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(0.44f)
                .fillMaxHeight()
                .clip(wideImageShape)
                .background(CardDark),
        ) {
            ProductHeroImage(
                url = product.imageUrl,
                contentDescription = product.name,
                modifier = Modifier.fillMaxSize(),
            )
            ProductDiscountBadge(
                discountPercent = product.discountPercent,
                modifier = Modifier.align(Alignment.TopStart),
            )
        }

        Column(
            modifier = Modifier
                .weight(0.56f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = product.category,
                    style = MaterialTheme.typography.labelLarge,
                    color = AccentPurpleLight,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfacePurple)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                )

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                ProductPriceRow(product = product)

                if (!showLoadingFooter) {
                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "In stock: ${product.stock} units",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                        Text(
                            text = "By ${product.manufacturer}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                        )
                    }
                } else {
                    LoadingState(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        message = "Loading product details...",
                    )
                }
            }

            if (!showLoadingFooter) {
                ProductAddToCartButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                )
            }
        }
    }
}

@Composable
private fun ProductDetailMobileBody(
    product: ProductUiModel,
    productId: String,
    showLoadingFooter: Boolean,
) {
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 16.dp,
            bottom = 32.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        item(key = "product-detail-$productId") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(detailCardShape)
                    .background(CardDark),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box {
                    ProductHeroImage(
                        url = product.imageUrl,
                        contentDescription = product.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.2f),
                    )
                    ProductDiscountBadge(
                        discountPercent = product.discountPercent,
                        modifier = Modifier.align(Alignment.TopStart),
                    )
                }

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )

                    ProductPriceRow(product = product)

                    if (!showLoadingFooter) {
                        Text(
                            text = product.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                        )

                        Text(
                            text = "In stock: ${product.stock} units",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )

                        Text(
                            text = product.category,
                            style = MaterialTheme.typography.labelLarge,
                            color = AccentPurpleLight,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(SurfacePurple)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        )

                        Text(
                            text = "By ${product.manufacturer}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted,
                        )

                        ProductAddToCartButton(modifier = Modifier.fillMaxWidth())
                    } else {
                        LoadingState(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            message = "Loading product details...",
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ProductDiscountBadge(
    discountPercent: Int,
    modifier: Modifier = Modifier,
) {
    if (discountPercent < 20) return

    Text(
        text = "$discountPercent% OFF",
        style = MaterialTheme.typography.labelMedium,
        color = Color(0xFF1B4332),
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .padding(16.dp)
            .clip(discountShape)
            .background(ShopDiscountBadge)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
private fun ProductPriceRow(product: ProductUiModel) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = product.price.formatPrice(),
            style = MaterialTheme.typography.headlineSmall,
            color = AccentPurpleLight,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = product.originalPrice.formatPrice(),
            style = MaterialTheme.typography.titleMedium,
            color = TextMuted,
            textDecoration = TextDecoration.LineThrough,
        )
        Text(
            text = "★ ${product.rating.formatRating()}",
            style = MaterialTheme.typography.titleMedium,
            color = TextSecondary,
        )
    }
}

@Composable
private fun ProductAddToCartButton(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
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
