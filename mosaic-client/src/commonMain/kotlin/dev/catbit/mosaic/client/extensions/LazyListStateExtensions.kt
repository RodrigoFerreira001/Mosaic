package dev.catbit.mosaic.client.extensions

import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState

/**
 * Scrolls to the very end of the list: the last item, and then what is left of it when it is longer
 * than the viewport, content padding included. Does nothing on an empty list.
 *
 * @param smoothly animates instead of jumping.
 */
internal suspend fun LazyListState.scrollToEnd(smoothly: Boolean) {
    val lastIndex = layoutInfo.totalItemsCount - 1
    if (lastIndex < 0) return

    if (smoothly) animateScrollToItem(lastIndex) else scrollToItem(lastIndex)

    val remaining = with(layoutInfo) {
        val lastItem = visibleItemsInfo.lastOrNull { it.index == lastIndex } ?: return
        (lastItem.offset + lastItem.size + afterContentPadding - viewportEndOffset).toFloat()
    }
    if (remaining > 0f) {
        if (smoothly) animateScrollBy(remaining) else scrollBy(remaining)
    }
}
