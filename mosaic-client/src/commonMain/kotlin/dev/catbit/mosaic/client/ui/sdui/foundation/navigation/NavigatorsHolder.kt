package dev.catbit.mosaic.client.ui.sdui.foundation.navigation

import androidx.compose.runtime.mutableStateMapOf
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshotCodec

/**
 * App-wide lookup table of [NavigationController]s by `navigatorId` — lets `Navigate`/`NavigateUp`/
 * `NavigateClearingStack` trigger navigation on any registered backstack by name, from any event
 * chain, without the backstack itself (which only really exists near the top of the Compose tree)
 * being threaded down as a parameter. A single Koin `single`. `MosaicApplication` registers the app's
 * own root backstack under the conventional id `"root"`; a custom container tile hosting its own
 * nested navigation graph (the way `NestedNavigationGraph` does) registers its own backstack the
 * same way, under whatever `navigatorId` the DSL author chose for it.
 */
class NavigatorsHolder(
    private val routeRegistry: NavigationRouteRegistry = NavigationRouteRegistry()
) {
    private val navigators = mutableStateMapOf<String, NavigationController>()

    /**
     * Registers [navigationController] under [navigatorId], so `Navigate`/`NavigateUp`/
     * `NavigateClearingStack` events targeting that id can find it. Overwrites any controller
     * previously registered under the same id.
     */
    fun registerNavigator(
        navigatorId: String,
        navigationController: NavigationController
    ) {
        navigators[navigatorId] = navigationController
    }

    /**
     * Removes whatever [NavigationController] is registered under [navigatorId], if any — called
     * when the owning backstack (a `NestedNavigationGraph` tile, or the app root) leaves composition,
     * so navigation events targeting it correctly fail afterward instead of reaching a stale
     * controller.
     *
     * @param owner when given, the controller is removed only if it is still the one registered
     * under [navigatorId] — a host replaced by a new one for the same id disposes after the new one
     * registered, and must not take the new registration away.
     * @return `true` when a registration was removed, `false` when [owner] no longer held it.
     */
    fun unregisterNavigator(
        navigatorId: String,
        owner: NavigationController? = null
    ): Boolean {
        if (owner != null && navigators[navigatorId] !== owner) return false
        return navigators.remove(navigatorId) != null
    }

    /**
     * Looks up the [NavigationController] registered under [navigatorId].
     *
     * @return the matching controller, or `null` if nothing is currently registered under that id —
     * the case every navigation event's own `OnFailure` handling guards against.
     */
    operator fun get(navigatorId: String) = navigators[navigatorId]

    /**
     * Id of the screen on top of the back stack registered under [navigatorId]. Reads Compose state,
     * so a composable calling it recomposes when that stack changes or the navigator is registered
     * or removed — what lets a bar, rail or tab row highlight the item of the screen being shown.
     *
     * @return the top screen id, or `null` when nothing is registered under [navigatorId] or its stack is empty.
     */
    fun topScreenId(navigatorId: String = ROOT_NAVIGATOR_ID): String? =
        navigators[navigatorId]?.backStack?.lastOrNull()?.id

    /**
     * Ids of the screens in the back stack registered under [navigatorId], the top one first. Reads
     * Compose state like [topScreenId].
     *
     * @return the ids, empty when nothing is registered under [navigatorId].
     */
    fun screenIdsFromTop(navigatorId: String = ROOT_NAVIGATOR_ID): List<String> =
        navigators[navigatorId]?.backStack?.map { it.id }?.asReversed().orEmpty()

    /**
     * Captures the whole navigator tree: the backstack registered under [ROOT_NAVIGATOR_ID] and
     * every other registered navigator's, each under its own id.
     *
     * @return the snapshot, with an empty root when no root navigator is registered.
     */
    fun snapshot(): NavigationSnapshot = NavigationSnapshot(
        root = navigators[ROOT_NAVIGATOR_ID]?.snapshot().orEmpty(),
        nested = navigators
            .filterKeys { it != ROOT_NAVIGATOR_ID }
            .mapValues { (_, controller) -> controller.snapshot() }
    )

    /**
     * Installs [snapshot] on the live tree: the root navigator is reset at once, a nested
     * navigator that is registered is reset at once, and one that is not yet registered gets its
     * entries parked in the [NavigationRouteRegistry] for when it appears. Whatever was parked
     * before is discarded first, so an older request can never leak into the new tree.
     *
     * @param hostsRecreated `true` when the root entries are new entries (fresh identities), so the
     * screens hosting nested navigators are rebuilt: every nested entry list is then parked for the
     * new host instead of resetting the registered navigator that is about to be disposed.
     */
    fun apply(snapshot: NavigationSnapshot, hostsRecreated: Boolean = false) {
        routeRegistry.clear()
        navigators[ROOT_NAVIGATOR_ID]?.reset(snapshot.root)
        snapshot.nested.forEach { (navigatorId, entries) ->
            val controller = navigators[navigatorId].takeUnless { hostsRecreated }
            if (controller != null) {
                controller.reset(entries)
            } else {
                routeRegistry.park(navigatorId, entries)
            }
        }
    }

    /**
     * Installs a location that came from the browser's history. When its root entries are exactly the
     * live ones (same instances), the screens hosting nested navigators survive and every registered
     * nested navigator is reset at once; otherwise the hosts are new and the nested entries are parked
     * for them, as [apply] does with `hostsRecreated = true`.
     */
    fun applyLocation(snapshot: NavigationSnapshot) {
        val live = navigators[ROOT_NAVIGATOR_ID]?.snapshot().orEmpty().map { it.instanceId }
        val hostsSurvive = live.isNotEmpty() && live == snapshot.root.map { it.instanceId }
        apply(snapshot, hostsRecreated = !hostsSurvive)
    }

    /**
     * Takes the entries that were parked for [navigatorId] while it did not exist — what a
     * navigator-hosting tile calls when it creates its backstack, to start from them instead of its
     * start entry.
     *
     * @return the parked entries, or `null` when none wait.
     */
    fun consumePending(navigatorId: String) = routeRegistry.consume(navigatorId)

    /**
     * Pops the innermost navigator that can pop — a nested navigator before the root one, as the
     * system back gesture does — so the browser's back button behaves like it.
     *
     * @return `true` when something was popped, `false` when no navigator can pop.
     */
    fun goBackInnermost(): Boolean {
        val target = navigators
            .filterKeys { it != ROOT_NAVIGATOR_ID }.values.lastOrNull { it.canGoBack() }
            ?: navigators[ROOT_NAVIGATOR_ID]?.takeIf { it.canGoBack() }
            ?: return false
        target.goBack()
        return true
    }

    /**
     * Encodes the parked entries, for saving across a recreation of the app.
     *
     * @return the encoded entries, or `null` when nothing is parked.
     */
    fun encodePending(): String? = routeRegistry.snapshot().takeIf { it.isNotEmpty() }?.let {
        NavigationSnapshotCodec.encode(NavigationSnapshot(root = emptyList(), nested = it))
    }

    /**
     * Parks again the entries [encoded] by [encodePending]; unreadable text is ignored.
     */
    fun restorePending(encoded: String) {
        NavigationSnapshotCodec.decode(encoded).onSuccess { routeRegistry.restore(it.nested) }
    }

    /** Drops every parked entry list — called when the screen that would have hosted them is gone. */
    fun clearPending() {
        routeRegistry.clear()
    }

    companion object {
        /** The id the app's own backstack is registered under. */
        const val ROOT_NAVIGATOR_ID = "root"
    }
}
