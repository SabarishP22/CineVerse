package com.kmp.cineverse.presentation.products

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.ShopDiscountBadge
import com.kmp.cineverse.core.designsystem.ShopGreen
import com.kmp.cineverse.core.designsystem.ShopOrange
import com.kmp.cineverse.core.designsystem.ShopSurface
import com.kmp.cineverse.core.designsystem.ShopTextMuted
import com.kmp.cineverse.core.designsystem.ShopTextPrimary
import com.kmp.cineverse.core.designsystem.ShopTextSecondary
import com.kmp.cineverse.presentation.state.ProductUiModel
import com.kmp.cineverse.presentation.state.formatPrice
import com.kmp.cineverse.presentation.state.formatRating

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun ProductCard(
    product: ProductUiModel,
    onClick: () -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier,
) {
    val containerModifier = productSharedModifier(
        scope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
    ) { avScope ->
        productContainerModifier(product.id, avScope)
            .shadow(
                elevation = 4.dp,
                shape = ProductSharedTransition.cardShape,
                clip = false,
            )
            .clip(ProductSharedTransition.cardShape)
            .background(ShopSurface)
    }

    val imageModifier = productSharedModifier(
        scope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
    ) { avScope ->
        productImageModifier(
            productId = product.id,
            animatedVisibilityScope = avScope,
            clipShape = ProductSharedTransition.cardImageShape,
        )
    }

    val titleModifier = productSharedModifier(
        scope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
    ) { avScope ->
        productTitleModifier(product.id, avScope)
    }

    val priceModifier = productSharedModifier(
        scope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
    ) { avScope ->
        productPriceModifier(product.id, avScope)
    }

    val ratingModifier = productSharedModifier(
        scope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
    ) { avScope ->
        productRatingModifier(product.id, avScope)
    }

    val discountModifier = productSharedModifier(
        scope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
    ) { avScope ->
        productDiscountModifier(product.id, avScope)
    }

    val isTransitionActive = sharedTransitionScope?.isTransitionActive == true
    val travelScale = if (isTransitionActive) 0.98f else 1f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(containerModifier)
            .graphicsLayer {
                scaleX = travelScale
                scaleY = travelScale
            }
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box {
            ProductCardImage(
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
                        .then(discountModifier)
                        .clip(ProductSharedTransition.discountShape)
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
                    modifier = priceModifier,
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
                modifier = ratingModifier,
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
                color = androidx.compose.ui.graphics.Color.White,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
