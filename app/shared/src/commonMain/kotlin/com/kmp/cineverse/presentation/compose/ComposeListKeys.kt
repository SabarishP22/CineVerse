package com.kmp.cineverse.presentation.compose

/**
 * Utilities for stable, globally-unique Compose lazy-list keys and shared-transition keys.
 *
 * Nested [LazyRow]s inside a parent [LazyColumn] can share a key namespace on some targets
 * (notably Web/Wasm). Always prefix keys with a [scope] and include [index] as a fallback.
 */
object ComposeListKeys {

    fun lazyItemKey(scope: String, id: String, index: Int): String = "${scope}_${id}_$index"

    fun sharedProductImageKey(productId: String): String = "image-$productId"

    fun sharedProductTitleKey(productId: String): String = "title-$productId"

    fun sharedProductPriceKey(productId: String): String = "price-$productId"

    fun sharedProductRatingKey(productId: String): String = "rating-$productId"

    fun sharedProductDiscountKey(productId: String): String = "discount-$productId"

    fun sharedProductContainerKey(productId: String): String = "container-$productId"

    fun sharedPosterKey(movieId: String): String = "poster-$movieId"

    fun sharedTitleKey(movieId: String): String = "title-$movieId"

    fun sharedRatingKey(movieId: String): String = "rating-$movieId"

    fun animatedContentKey(scope: String, id: String): String = "${scope}_animated_$id"

    fun logListDiagnostics(
        screen: String,
        scope: String,
        ids: List<String>,
    ) {
        val duplicateIds = ids
            .groupingBy { it }
            .eachCount()
            .filter { (_, count) -> count > 1 }
            .keys
            .toList()

        if (duplicateIds.isNotEmpty()) {
            println(
                "[ComposeKey] DUPLICATE screen=$screen scope=$scope " +
                    "listSize=${ids.size} duplicateIds=$duplicateIds " +
                    "generatedKeys=${ids.mapIndexed { index, id -> lazyItemKey(scope, id, index) }}",
            )
        }
    }

    fun <T> dedupeByIdPreservingOrder(
        screen: String,
        scope: String,
        items: List<T>,
        idSelector: (T) -> String,
    ): List<T> {
        val ids = items.map(idSelector)
        logListDiagnostics(screen, scope, ids)

        val seen = mutableSetOf<String>()
        val deduped = items.filter { seen.add(idSelector(it)) }

        if (deduped.size != items.size) {
            val duplicateIds = ids.groupingBy { it }.eachCount().filter { it.value > 1 }.keys
            println(
                "[ComposeKey] DEDUPED screen=$screen scope=$scope " +
                    "before=${items.size} after=${deduped.size} duplicateIds=$duplicateIds",
            )
        }

        return deduped
    }
}

/**
 * Ensures only one simultaneously-visible composable owns a shared-transition key.
 * Reserve hero / priority items before horizontal sections compose.
 */
class SharedTransitionClaimTracker {
    private val claimed = mutableSetOf<String>()

    fun reset() {
        claimed.clear()
    }

    fun reserve(movieId: String) {
        claimed.add(movieId)
    }

    /**
     * @return true when this [movieId] is the first claimant and shared transitions may be used.
     */
    fun claim(movieId: String): Boolean = claimed.add(movieId)
}
