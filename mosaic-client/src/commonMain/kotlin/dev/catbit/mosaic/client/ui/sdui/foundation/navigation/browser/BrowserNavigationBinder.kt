package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

import dev.catbit.mosaic.client.application.BrowserNavigationMode
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

/** What the binder needs from the live navigator tree. */
internal interface NavigationTreePort {

    /** Replaces the whole tree with [snapshot]. */
    fun apply(snapshot: NavigationSnapshot)

    /** Pops the innermost navigator that can pop; `false` when none can. */
    fun goBackInnermost(): Boolean
}

/**
 * Keeps the browser's history and the navigator tree in step.
 *
 * Every settled change of the tree is written as the URL fragment of its location: in
 * [BrowserNavigationMode.Chronological] as a new history entry, in
 * [BrowserNavigationMode.Hierarchical] over the current entry. A change that comes from the
 * browser — back, forward, or an edited address — is applied to the tree without writing anything
 * back, except to normalise an edited address or to put the address bar back when it matched no
 * location.
 *
 * Hierarchical mode keeps exactly two entries of its own, a `base` and the current `top`. Back
 * lands on `base`, which the binder turns into "go up": it pops the innermost navigator that can
 * and puts `top` back, or, when nothing can pop, lets the browser leave the page. Every `top`
 * entry carries a number, and one that is not the current number is a leftover of an edited
 * address; it is treated the same way, so Back never stops on it.
 */
@OptIn(FlowPreview::class)
internal class BrowserNavigationBinder(
    private val api: BrowserApi,
    private val mode: BrowserNavigationMode,
    private val codec: NavigationFragmentCodec,
    private val tree: NavigationTreePort,
    private val settleMillis: Long = 40
) {

    private val locationsByEntry = mutableMapOf<Int, NavigationSnapshot>()
    private var nextEntry = 0
    private var lastFragment: String? = null
    private var lastLocation: NavigationSnapshot? = null
    private var firstLocation = true
    private var justApplied = false
    private var topId = 0

    suspend fun run(locations: Flow<NavigationSnapshot>) = coroutineScope {
        launch {
            locations.debounce(settleMillis).collect { onLocation(it) }
        }
        launch {
            api.changes.collect { onBrowserChange() }
        }
    }

    private fun onLocation(location: NavigationSnapshot) {
        if (location.root.isEmpty()) return
        val fragment = codec.encode(location)
        val initial = firstLocation
        firstLocation = false
        val replaceOnly = initial || justApplied || onlyRegisteredNavigators(lastLocation, location)
        justApplied = false
        lastLocation = location
        if (!initial && fragment == lastFragment) return
        lastFragment = fragment
        when (mode) {
            BrowserNavigationMode.Chronological -> writeChronological(fragment, location, replaceOnly, initial)
            BrowserNavigationMode.Hierarchical -> writeHierarchical(fragment, initial)
        }
    }

    private fun onlyRegisteredNavigators(previous: NavigationSnapshot?, current: NavigationSnapshot): Boolean =
        previous != null &&
            previous.root == current.root &&
            current.nested.size > previous.nested.size &&
            previous.nested.all { (id, entries) -> current.nested[id] == entries }

    private fun writeChronological(
        fragment: String,
        location: NavigationSnapshot,
        replaceOnly: Boolean,
        initial: Boolean
    ) {
        val entryState = api.state?.let(::chronologicalEntry)
        if (initial && entryState != null) {
            nextEntry = entryState + 1
            return
        }
        val entry = nextEntry++
        locationsByEntry[entry] = location
        if (replaceOnly) api.replace(fragment, chronologicalMarker(entry)) else api.push(fragment, chronologicalMarker(entry))
    }

    private fun writeHierarchical(fragment: String, initial: Boolean) {
        val existingTop = api.state?.let(::topEntry)
        if (initial && existingTop != null) {
            topId = existingTop
            api.replace(fragment, topMarker())
            return
        }
        if (initial) {
            api.replace(fragment, BASE)
            pushTop(fragment)
            return
        }
        api.replace(fragment, topMarker())
    }

    private fun onBrowserChange() {
        val fragment = api.fragment
        val state = api.state
        when (mode) {
            BrowserNavigationMode.Chronological -> onChronologicalChange(fragment, state)
            BrowserNavigationMode.Hierarchical -> onHierarchicalChange(fragment, state)
        }
    }

    private fun onChronologicalChange(fragment: String, state: String?) {
        val entry = state?.let(::chronologicalEntry)
        if (entry != null) {
            if (fragment == lastFragment) return
            val snapshot = locationsByEntry[entry] ?: codec.decode(fragment)
            if (snapshot != null) apply(snapshot, fragment)
            return
        }
        val decoded = codec.decode(fragment)
        if (decoded != null) {
            val normalised = codec.encode(decoded)
            val newEntry = nextEntry++
            locationsByEntry[newEntry] = decoded
            api.replace(normalised, chronologicalMarker(newEntry))
            apply(decoded, normalised)
        } else {
            restoreAddressBar()
        }
    }

    private fun onHierarchicalChange(fragment: String, state: String?) {
        val entry = state?.let(::topEntry)
        when {
            state == BASE -> goUp(fragment)
            entry != null -> if (entry != topId) goUp(fragment)
            else -> {
                val decoded = codec.decode(fragment)
                if (decoded != null) {
                    val normalised = codec.encode(decoded)
                    api.replace(normalised, BASE)
                    pushTop(normalised)
                    apply(decoded, normalised)
                } else {
                    restoreAddressBar()
                }
            }
        }
    }

    private fun goUp(fragment: String) {
        val current = lastFragment ?: fragment
        if (tree.goBackInnermost()) {
            pushTop(current)
        } else {
            api.go(-1)
        }
    }

    private fun apply(snapshot: NavigationSnapshot, fragment: String) {
        lastFragment = fragment
        lastLocation = snapshot
        justApplied = true
        tree.apply(snapshot)
    }

    private fun restoreAddressBar() {
        val fragment = lastFragment ?: return
        when (mode) {
            BrowserNavigationMode.Chronological -> {
                val entry = nextEntry++
                lastLocation?.let { locationsByEntry[entry] = it }
                api.replace(fragment, chronologicalMarker(entry))
            }
            BrowserNavigationMode.Hierarchical -> {
                api.replace(fragment, BASE)
                pushTop(fragment)
            }
        }
    }

    private fun pushTop(fragment: String) {
        topId++
        api.push(fragment, topMarker())
    }

    private fun topMarker() = "$TOP_PREFIX$topId"

    private fun topEntry(state: String) =
        state.takeIf { it.startsWith(TOP_PREFIX) }?.removePrefix(TOP_PREFIX)?.toIntOrNull()

    private fun chronologicalMarker(entry: Int) = "$CHRONOLOGICAL_PREFIX$entry"

    private fun chronologicalEntry(state: String) =
        state.takeIf { it.startsWith(CHRONOLOGICAL_PREFIX) }?.removePrefix(CHRONOLOGICAL_PREFIX)?.toIntOrNull()

    private companion object {
        const val BASE = "base"
        const val TOP_PREFIX = "top:"
        const val CHRONOLOGICAL_PREFIX = "c:"
    }
}
