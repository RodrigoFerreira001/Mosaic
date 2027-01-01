package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.pager

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive

/**
 * Turns the commands a pager or a carousel receives into the page to go to. A command that arrives while another one is
 * still moving counts from the page that one was going to, so several "next page" in a row advance one page each.
 */
internal class PageCommands {

    private var movingTo: Int? = null

    suspend fun run(data: PagerTileScreenTilesBroadcastData, currentPage: Int, lastPage: Int, move: suspend (page: Int) -> Unit) {
        val from = movingTo ?: currentPage
        val target = when (data) {
            is PagerTileScreenTilesBroadcastData.ScrollToBegin -> 0
            is PagerTileScreenTilesBroadcastData.ScrollToEnd -> lastPage
            is PagerTileScreenTilesBroadcastData.ScrollToNextPage -> from + 1
            is PagerTileScreenTilesBroadcastData.ScrollToPreviousPage -> from - 1
        }.coerceIn(0, lastPage.coerceAtLeast(0))

        movingTo = target
        try {
            move(target)
            movingTo = null
        } catch (e: CancellationException) {
            // Still active, it was the user who took over the page; otherwise, a newer command, which starts from this one.
            if (currentCoroutineContext().isActive) movingTo = null
            throw e
        }
    }
}
