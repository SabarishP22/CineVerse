package com.kmp.cineverse.presentation.products

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.ShopBackground
import com.kmp.cineverse.core.designsystem.ShopCream
import com.kmp.cineverse.core.designsystem.ShopDiscountBadge
import com.kmp.cineverse.core.designsystem.ShopGreen
import com.kmp.cineverse.core.designsystem.ShopGreenLight
import com.kmp.cineverse.core.designsystem.ShopOrange
import com.kmp.cineverse.core.designsystem.ShopTextMuted
import com.kmp.cineverse.core.designsystem.ShopTextPrimary
import com.kmp.cineverse.core.designsystem.ShopTextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.BackHeader
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.LoadingState
import com.kmp.cineverse.presentation.state.ContentDetailUiState
import com.kmp.cineverse.presentation.state.ProductUiModel
import com.kmp.cineverse.presentation.state.formatPrice
import com.kmp.cineverse.presentation.state.formatRating

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ProductDetailScreen(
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
                    ProductDetailBody(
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
                ProductDetailBody(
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

/** @see ProductDetailScreen */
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
) = ProductDetailScreen(
    uiState = uiState,
    productId = productId,
    previewProduct = previewProduct,
    onBack = onBack,
    onRetry = onRetry,
    sharedTransitionScope = sharedTransitionScope,
    animatedVisibilityScope = animatedVisibilityScope,
    modifier = modifier,
)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun ProductDetailBody(
    product: ProductUiModel,
    productId: String,
    contentWidth: Modifier,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    showLoadingFooter: Boolean,
) {
    val listState = rememberLazyListState()

    val containerModifier = productSharedModifier(
        scope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
    ) { avScope ->
        productContainerModifier(productId, avScope)
    }

    val imageModifier = productSharedModifier(
        scope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
    ) { avScope ->
        productImageModifier(
            productId = productId,
            animatedVisibilityScope = avScope,
            clipShape = ProductSharedTransition.heroImageShape,
        )
    }

    val titleModifier = productSharedModifier(
        scope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
    ) { avScope ->
        productTitleModifier(productId, avScope)
    }

    val priceModifier = productSharedModifier(
        scope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
    ) { avScope ->
        productPriceModifier(productId, avScope)
    }

    val ratingModifier = productSharedModifier(
        scope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
    ) { avScope ->
        productRatingModifier(productId, avScope)
    }

    val discountModifier = productSharedModifier(
        scope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
    ) { avScope ->
        productDiscountModifier(productId, avScope)
    }

    val detailEnterExit = if (animatedVisibilityScope != null) {
        with(animatedVisibilityScope) {
            productDetailEnterExitModifier()
        }
    } else {
        Modifier
    }

    val isTransitionActive = sharedTransitionScope?.isTransitionActive == true
    val heroParallaxScale = if (isTransitionActive) 1.04f else 1f

    LazyColumn(
        state = listState,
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
        item(key = "product-detail-$productId") {
            Column(
                modifier = contentWidth
                    .then(containerModifier)
                    .clip(ProductSharedTransition.cardShape),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box {
                    ProductHeroImage(
                        url = product.imageUrl,
                        contentDescription = product.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.2f)
                            .graphicsLayer {
                                scaleX = heroParallaxScale
                                scaleY = heroParallaxScale
                            }
                            .then(imageModifier),
                    )
                    if (product.discountPercent >= 20) {
                        Text(
                            text = "${product.discountPercent}% OFF",
                            style = MaterialTheme.typography.labelMedium,
                            color = ShopTextPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(16.dp)
                                .then(discountModifier)
                                .clip(ProductSharedTransition.discountShape)
                                .background(ShopDiscountBadge)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }

                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = ShopTextPrimary,
                    fontWeight = FontWeight.Bold,
                    modifier = titleModifier,
                )

                if (!showLoadingFooter) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = product.price.formatPrice(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = ShopGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = priceModifier,
                        )
                        Text(
                            text = product.originalPrice.formatPrice(),
                            style = MaterialTheme.typography.titleMedium,
                            color = ShopTextMuted,
                            textDecoration = TextDecoration.LineThrough,
                            modifier = detailEnterExit,
                        )
                        Text(
                            text = "★ ${product.rating.formatRating()}",
                            style = MaterialTheme.typography.titleMedium,
                            color = ShopTextSecondary,
                            modifier = ratingModifier,
                        )
                    }

                    Text(
                        text = product.category,
                        style = MaterialTheme.typography.labelLarge,
                        color = ShopGreenLight,
                        modifier = detailEnterExit
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                            .background(ShopCream)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    )

                    Text(
                        text = "In stock: ${product.stock} units",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ShopTextSecondary,
                        modifier = detailEnterExit,
                    )

                    Text(
                        text = product.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ShopTextSecondary,
                        modifier = detailEnterExit,
                    )

                    Text(
                        text = "By ${product.manufacturer}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ShopTextMuted,
                        modifier = detailEnterExit,
                    )

                    Box(
                        modifier = detailEnterExit
                            .fillMaxWidth()
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(24.dp))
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
                        modifier = detailEnterExit
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        message = "Loading product details...",
                    )
                }
            }
        }
    }
}
