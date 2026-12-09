package dev.catbit.mosaic.client.ui.sdui.foundation.navigation

import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.EntrySnapshot

/**
 * Holds the initial stacks of nested navigators that were requested (by a deep link or a restored
 * location) before the navigator exists. A nested navigator only exists once the screen hosting it
 * has loaded and composed, so a route that targets it cannot be applied immediately: its steps wait
 * here until the navigator asks for them. A single Koin `single`, used by `NavigatorsHolder` and by
 * every tile that hosts a nested navigator.
 */
class NavigationRouteRegistry {

    private val pending = mutableMapOf<String, List<EntrySnapshot>>()

    /**
     * Keeps [entries] as the initial stack of the navigator [navigatorId], replacing whatever was
     * pending for it.
     */
    fun park(
        navigatorId: String,
        entries: List<EntrySnapshot>
    ) {
        pending[navigatorId] = entries
    }

    /**
     * Takes the pending entries of [navigatorId]; a second call returns `null` until something is
     * parked again.
     *
     * @return the pending entries, or `null` when nothing waits for that navigator.
     */
    fun consume(navigatorId: String): List<EntrySnapshot>? = pending.remove(navigatorId)

    /** What is pending right now, by navigator — what must be saved so that a route that targets a
     * host that has not composed yet survives a recreation of the app. */
    fun snapshot(): Map<String, List<EntrySnapshot>> = pending.toMap()

    /** Replaces everything that is pending with [entries]. */
    fun restore(entries: Map<String, List<EntrySnapshot>>) {
        pending.clear()
        pending.putAll(entries)
    }

    /** Drops everything that is pending — used when the screen tree that would have hosted the
     * navigators is gone. */
    fun clear() {
        pending.clear()
    }
}
