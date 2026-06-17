package com.kmp.cineverse.presentation.products

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.presentation.compose.ComposeListKeys

/**
 * Shared transition configuration and modifier helpers for product list ↔ detail navigation.
 */
object ProductSharedTransition {

    val cardShape: Shape = RoundedCornerShape(16.dp)
    val cardImageShape: Shape = RoundedCornerShape(12.dp)
    val heroImageShape: Shape = RoundedCornerShape(20.dp)
    val discountShape: Shape = RoundedCornerShape(8.dp)

    val motionSpring = spring<Float>(
        dampingRatio = 0.85f,
        stiffness = Spring.StiffnessLow,
    )

    private val motionSpringOffset = spring<IntOffset>(
        dampingRatio = 0.85f,
        stiffness = Spring.StiffnessLow,
    )

    val detailContentEnter = fadeIn(motionSpring) + slideInVertically(
        initialOffsetY = { it / 5 },
        animationSpec = motionSpringOffset,
    )

    val detailContentExit = fadeOut(motionSpring) + slideOutVertically(
        targetOffsetY = { it / 5 },
        animationSpec = motionSpringOffset,
    )
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.productImageModifier(
    productId: String,
    animatedVisibilityScope: AnimatedVisibilityScope,
    clipShape: Shape = ProductSharedTransition.cardImageShape,
): Modifier = Modifier.sharedElement(
    sharedContentState = rememberSharedContentState(
        key = ComposeListKeys.sharedProductImageKey(productId),
    ),
    animatedVisibilityScope = animatedVisibilityScope,
    clipInOverlayDuringTransition = OverlayClip(clipShape),
)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.productTitleModifier(
    productId: String,
    animatedVisibilityScope: AnimatedVisibilityScope,
): Modifier = Modifier.sharedBounds(
    sharedContentState = rememberSharedContentState(
        key = ComposeListKeys.sharedProductTitleKey(productId),
    ),
    animatedVisibilityScope = animatedVisibilityScope,
    resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
    clipInOverlayDuringTransition = OverlayClip(RoundedCornerShape(4.dp)),
)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.productPriceModifier(
    productId: String,
    animatedVisibilityScope: AnimatedVisibilityScope,
): Modifier = Modifier.sharedBounds(
    sharedContentState = rememberSharedContentState(
        key = ComposeListKeys.sharedProductPriceKey(productId),
    ),
    animatedVisibilityScope = animatedVisibilityScope,
    resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.productRatingModifier(
    productId: String,
    animatedVisibilityScope: AnimatedVisibilityScope,
): Modifier = Modifier.sharedBounds(
    sharedContentState = rememberSharedContentState(
        key = ComposeListKeys.sharedProductRatingKey(productId),
    ),
    animatedVisibilityScope = animatedVisibilityScope,
    enter = fadeIn(ProductSharedTransition.motionSpring),
    exit = fadeOut(ProductSharedTransition.motionSpring),
    resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.productDiscountModifier(
    productId: String,
    animatedVisibilityScope: AnimatedVisibilityScope,
): Modifier = Modifier.sharedBounds(
    sharedContentState = rememberSharedContentState(
        key = ComposeListKeys.sharedProductDiscountKey(productId),
    ),
    animatedVisibilityScope = animatedVisibilityScope,
    enter = fadeIn(ProductSharedTransition.motionSpring),
    exit = fadeOut(ProductSharedTransition.motionSpring),
    resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
    clipInOverlayDuringTransition = OverlayClip(ProductSharedTransition.discountShape),
)

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun SharedTransitionScope.productContainerModifier(
    productId: String,
    animatedVisibilityScope: AnimatedVisibilityScope,
): Modifier = Modifier.sharedBounds(
    sharedContentState = rememberSharedContentState(
        key = ComposeListKeys.sharedProductContainerKey(productId),
    ),
    animatedVisibilityScope = animatedVisibilityScope,
    enter = fadeIn(ProductSharedTransition.motionSpring),
    exit = fadeOut(ProductSharedTransition.motionSpring),
    resizeMode = SharedTransitionScope.ResizeMode.scaleToBounds(),
    clipInOverlayDuringTransition = OverlayClip(ProductSharedTransition.cardShape),
)

@Composable
fun AnimatedVisibilityScope.productDetailEnterExitModifier(): Modifier =
    Modifier.animateEnterExit(
        enter = ProductSharedTransition.detailContentEnter,
        exit = ProductSharedTransition.detailContentExit,
    )

@Composable
fun productSharedModifier(
    scope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    builder: @Composable SharedTransitionScope.(AnimatedVisibilityScope) -> Modifier,
): Modifier {
    if (scope == null || animatedVisibilityScope == null) return Modifier
    return with(scope) { builder(animatedVisibilityScope) }
}
