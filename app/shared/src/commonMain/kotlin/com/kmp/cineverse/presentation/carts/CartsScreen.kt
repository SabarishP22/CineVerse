package com.kmp.cineverse.presentation.carts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kmp.cineverse.core.designsystem.AccentPurple
import com.kmp.cineverse.core.designsystem.BackgroundDark
import com.kmp.cineverse.core.designsystem.TextSecondary
import com.kmp.cineverse.isWideLayoutPlatform
import com.kmp.cineverse.presentation.components.ContentCard
import com.kmp.cineverse.presentation.components.EmptyState
import com.kmp.cineverse.presentation.components.ErrorState
import com.kmp.cineverse.presentation.components.ListSkeleton
import com.kmp.cineverse.presentation.components.EllipsisText
import com.kmp.cineverse.presentation.components.SectionHeader
import com.kmp.cineverse.presentation.components.UniformCardSizes
import com.kmp.cineverse.presentation.state.CartUiModel
import com.kmp.cineverse.presentation.state.ContentListUiState
import com.kmp.cineverse.presentation.state.formatPrice

@Composable
fun CartsScreen(
    uiState: ContentListUiState<CartUiModel>,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(BackgroundDark).statusBarsPadding()) {
        SectionHeader(title = "Carts", subtitle = "Order summaries")
        when (uiState) {
            ContentListUiState.Loading -> ListSkeleton()
            is ContentListUiState.Error -> ErrorState(uiState.message, onRetry)
            is ContentListUiState.Success -> {
                if (uiState.items.isEmpty()) EmptyState("No carts", "No cart data available.")
                else if (isWideLayoutPlatform) CartsTable(uiState.items)
                else LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize().padding(bottom = 16.dp),
                ) {
                    items(uiState.items, key = { it.id }) { cart -> ExpandableCartCard(cart) }
                }
            }
        }
    }
}

@Composable
private fun CartsTable(carts: List<CartUiModel>) {
    ContentCard(modifier = Modifier.padding(16.dp)) {
        Column {
            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
            Text("Order ID", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            Text("Products", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(2f))
            Text("Qty", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(0.5f))
            Text("Total", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
        }
        HorizontalDivider()
        carts.forEach { cart ->
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                EllipsisText("#${cart.orderId}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                EllipsisText(cart.productNames, style = MaterialTheme.typography.bodySmall, color = TextSecondary, modifier = Modifier.weight(2f), maxLines = 1)
                Text("${cart.totalQuantity}", modifier = Modifier.weight(0.5f))
                Text(cart.totalAmount.formatPrice(), color = AccentPurple, modifier = Modifier.weight(1f))
            }
            HorizontalDivider()
        }
        }
    }
}

@Composable
private fun ExpandableCartCard(cart: CartUiModel) {
    var expanded by remember { mutableStateOf(false) }
    ContentCard(
        modifier = Modifier
            .heightIn(min = UniformCardSizes.cartCardHeight)
            .clickable { expanded = !expanded },
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    EllipsisText("Cart #${cart.orderId}", style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    EllipsisText("${cart.itemCount} products · ${cart.totalQuantity} items", style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                }
                EllipsisText(cart.totalAmount.formatPrice(), style = MaterialTheme.typography.titleMedium, color = AccentPurple, maxLines = 1)
            }
            AnimatedVisibility(expanded) {
                EllipsisText(
                    text = cart.productNames,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(top = 12.dp),
                    maxLines = 3,
                )
            }
        }
    }
}
