package dev.catbit.mosaic.client.extensions

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import kotlin.math.sign

/**
 * Observes this [LazyListState]'s scroll position and calls [onScrollForward]/[onScrollBackward]
 * every time the scroll direction actually changes (not on every scroll delta) — the real mechanism
 * behind `LazyColumn`/`LazyRow`'s `OnScrolled` trigger (`ScrollDirection.Bottom`/`End` maps to
 * [onScrollForward], `ScrollDirection.Top`/`Start` to [onScrollBackward]).
 *
 * Direction is derived by comparing the current `firstVisibleItemIndex`/`firstVisibleItemScrollOffset`
 * pair against the previous one. The first movement calls the callback of its direction, and from then
 * on only a movement the other way does: scrolling again the same way calls neither. Items added or
 * removed before the first visible one change its index without moving it, so while it is the same item
 * only its offset counts.
 *
 * @param onScrollForward called when the list's first visible item moves later (scrolling toward the
 * end of the list) and it was not already moving that way.
 * @param onScrollBackward called when it moves earlier (scrolling toward the start) and it was not
 * already moving that way.
 */
@Composable
fun LazyListState.ObserveScrollDirection(
    onScrollForward: () -> Unit,
    onScrollBackward: () -> Unit,
) = ObserveDirectionChanges(
    state = this,
    position = {
        ScrollPosition(
            index = firstVisibleItemIndex,
            offset = firstVisibleItemScrollOffset,
            itemKey = layoutInfo.visibleItemsInfo.firstOrNull { it.index == firstVisibleItemIndex }?.key
        )
    },
    onForward = onScrollForward,
    onBackward = onScrollBackward
)

/**
 * Same as the [LazyListState] overload above, for a plain (non-lazy) [ScrollState] — the mechanism
 * behind `Column`/`Row`'s own `OnScrolled` trigger when `scrollable = true`. Direction is derived by
 * comparing the current scroll offset ([ScrollState.value]) against the previous one.
 *
 * @param onScrollForward called when the scroll offset starts to increase.
 * @param onScrollBackward called when it starts to decrease.
 */
@Composable
fun ScrollState.ObserveScrollDirection(
    onScrollForward: () -> Unit,
    onScrollBackward: () -> Unit,
) = ObserveDirectionChanges(
    state = this,
    position = { ScrollPosition(index = 0, offset = value) },
    onForward = onScrollForward,
    onBackward = onScrollBackward
)

private data class ScrollPosition(val index: Int, val offset: Int, val itemKey: Any? = null) {

    fun directionFrom(previous: ScrollPosition): Int {
        val isSameItem = itemKey != null && itemKey == previous.itemKey
        val indexChange = if (isSameItem) 0 else index.compareTo(previous.index)
        return (if (indexChange != 0) indexChange else offset.compareTo(previous.offset)).sign
    }
}

@Composable
private fun ObserveDirectionChanges(
    state: Any,
    position: () -> ScrollPosition,
    onForward: () -> Unit,
    onBackward: () -> Unit
) {
    val currentOnForward by rememberUpdatedState(onForward)
    val currentOnBackward by rememberUpdatedState(onBackward)

    LaunchedEffect(state) {
        var previous = position()
        var lastDirection = 0
        snapshotFlow(position).collect { current ->
            val direction = current.directionFrom(previous)
            previous = current
            if (direction != 0 && direction != lastDirection) {
                lastDirection = direction
                if (direction > 0) currentOnForward() else currentOnBackward()
            }
        }
    }
}
