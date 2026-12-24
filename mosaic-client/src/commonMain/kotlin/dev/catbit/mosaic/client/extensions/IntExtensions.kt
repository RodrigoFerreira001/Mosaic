package dev.catbit.mosaic.client.extensions

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.filterNotNull

/**
 * Fires [onThresholdReached] when the last visible item of [lazyListState] comes within this many
 * items of the end of the list — the infinite-scroll pagination guard behind `LazyColumn`/`LazyRow`'s
 * `scrollThreshold` and their `OnScrollThresholdReached` trigger. Public and reusable outside the
 * built-in lazy tiles for a custom lazy-list-style tile that wants the same pagination behavior.
 *
 * It fires once per item count, never again on a mere recomposition:
 *
 * - **On reaching the threshold**, when the list has more items than when it last fired.
 * - **While it stays within the threshold**, each time the list grows past that count, so a page too
 *   short to push the end away asks for the next one by itself.
 * - **After a failed page**, whose loading placeholder is swapped for an error tile (`RemoveTiles` then
 *   `AddTiles`, no net growth), it does not fire again by itself, which would repeat a failing request
 *   endlessly. It fires when the user scrolls away from the end and back, with an error tile there or
 *   not. A swap made within a single
 *   frame leaves the count unchanged, so it is only noticed when [itemCount] and [lastItemKey] are given.
 * - **After the list is cut** to at least two items fewer than when it fired (a refresh, a new search),
 *   it starts over.
 *
 * @receiver the threshold: how many items from the end of the list counts as "reached". Its latest
 * value is always the one used.
 * @param lazyListState the list's own scroll state to observe.
 * @param considerLoadingItemAtEnd when `true` (the default), requires the list to have grown by more
 * than one item since the last fire before firing again — accounting for a trailing loading
 * placeholder that would otherwise count as "growth" on its own.
 * @param itemCount how many items the list has in the current composition.
 * @param lastItemKey what identifies the last of them.
 * @param onThresholdReached called (from a `LaunchedEffect`) when the threshold is newly reached.
 */
@Composable
fun Int.ThresholdReachedEffect(
    lazyListState: LazyListState,
    considerLoadingItemAtEnd: Boolean = true,
    itemCount: Int? = null,
    lastItemKey: Any? = null,
    onThresholdReached: () -> Unit
) {
    val threshold by rememberUpdatedState(this)
    val currentConsiderLoadingItemAtEnd by rememberUpdatedState(considerLoadingItemAtEnd)
    val currentItemCount by rememberUpdatedState(itemCount)
    val currentLastItemKey by rememberUpdatedState(lastItemKey)
    val currentOnThresholdReached by rememberUpdatedState(onThresholdReached)

    LaunchedEffect(lazyListState) {
        var itemCountWhenFired = 0
        var itemCountToFireOnReturn = 0
        var previousItemCount = 0
        var previousLastItemKey: Any? = null
        var wasReached = false

        snapshotFlow {
            val layoutInfo = lazyListState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val isLaidOut = currentItemCount == null || currentItemCount == totalItems

            Triple(totalItems, currentLastItemKey, totalItems > 0 && totalItems - lastVisibleIndex <= threshold).takeIf { isLaidOut }
        }.filterNotNull().collect { (totalItems, lastKey, reached) ->
            val lastItemWasRemoved = totalItems < previousItemCount || (totalItems == previousItemCount && lastKey != previousLastItemKey)
            if (lastItemWasRemoved) {
                itemCountToFireOnReturn = minOf(itemCountToFireOnReturn, totalItems - 2)
            }
            if (totalItems < itemCountWhenFired - 1) {
                itemCountWhenFired = 0
                itemCountToFireOnReturn = 0
            }
            if (reached) {
                val cameBackByScrolling = !wasReached && totalItems == previousItemCount
                val baseline = if (cameBackByScrolling) itemCountToFireOnReturn else itemCountWhenFired
                if (totalItems > baseline + if (currentConsiderLoadingItemAtEnd) 1 else 0) {
                    itemCountWhenFired = totalItems
                    itemCountToFireOnReturn = totalItems
                    currentOnThresholdReached()
                }
            }
            previousItemCount = totalItems
            previousLastItemKey = lastKey
            wasReached = reached
        }
    }
}
