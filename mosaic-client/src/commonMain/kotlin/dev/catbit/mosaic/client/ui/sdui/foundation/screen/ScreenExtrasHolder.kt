package dev.catbit.mosaic.client.ui.sdui.foundation.screen

import androidx.compose.runtime.Stable
import dev.catbit.mosaic.core.data.schemas.animation.ContentTransitionSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import kotlinx.collections.immutable.ImmutableList

/**
 * Decouples "a navigation graph loaded" from "this specific screen was opened": caches each graph
 * entry's initial/failure tiles and events and its transitions as soon as the graph is known, ready
 * for whenever the screen opens. A single Koin `single`.
 *
 * Extras are kept per navigator, so the root graph and a nested graph (or two nested graphs) can
 * each declare an entry with the same screen id without one overwriting or removing the other's.
 * Reach one navigator's extras through [forNavigator].
 */
@Stable
class ScreenExtrasHolder {

    private val extrasByNavigator = mutableMapOf<String, MutableMap<String, Extra>>()

    /**
     * Returns the extras of one navigator — the view the code that owns that navigator's backstack
     * registers entries on and reads transitions and loading content from.
     *
     * @param navigatorId the navigator the extras belong to; `"root"` for the app's own graph.
     */
    fun forNavigator(navigatorId: String) = Scope(navigatorId)

    /** One navigator's slice of the [ScreenExtrasHolder], keyed by screen id. */
    inner class Scope internal constructor(
        private val navigatorId: String
    ) {

        private val extras get() = extrasByNavigator.getOrPut(navigatorId) { mutableMapOf() }

        fun registerExtra(
            screenId: String,
            initialTiles: ImmutableList<TileSchema>,
            initialEvents: ImmutableList<EventSchema>,
            failureTiles: ImmutableList<TileSchema>,
            failureEvents: ImmutableList<EventSchema>,
            transition: ContentTransitionSchema? = null,
            popTransition: ContentTransitionSchema? = null,
            predictivePopTransition: ContentTransitionSchema? = null,
        ) {
            extras[screenId] = Extra(
                initialTiles = initialTiles,
                initialEvents = initialEvents,
                failureTiles = failureTiles,
                failureEvents = failureEvents,
                transition = transition,
                popTransition = popTransition,
                predictivePopTransition = predictivePopTransition,
            )
        }

        fun getExtra(screenId: String) = extras.getValue(screenId)

        fun getExtraOrNull(screenId: String) = extras[screenId]

        fun removeExtra(screenId: String) {
            extras.remove(screenId)
        }
    }

    data class Extra(
        val initialTiles: ImmutableList<TileSchema>,
        val initialEvents: ImmutableList<EventSchema>,
        val failureTiles: ImmutableList<TileSchema>,
        val failureEvents: ImmutableList<EventSchema>,
        val transition: ContentTransitionSchema? = null,
        val popTransition: ContentTransitionSchema? = null,
        val predictivePopTransition: ContentTransitionSchema? = null
    )
}
