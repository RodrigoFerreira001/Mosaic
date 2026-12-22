package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink

import dev.catbit.mosaic.client.logger.MosaicLogger
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.GraphUIState
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser.NavigationFragmentCodec
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationStateStore
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.StartupNavigation

/**
 * Applies deep links to the navigator tree. At cold start it turns the initial link into the
 * root stack the first `NavDisplay` is built from; once the app is displaying it replaces the
 * whole tree with the route of every link it receives, and holds a link that arrives before the
 * root navigator exists until it does. A link that is not a usable deep link is logged and changes
 * nothing.
 */
class NavigationLinkHandler internal constructor(
    private val navigatorsHolder: NavigatorsHolder,
    private val logger: MosaicLogger,
    private val store: NavigationStateStore
) {

    private var resolver: DeepLinkResolver? = null

    /** Converts between locations and URL fragments for the loaded graph; `null` until [startWith] ran. */
    internal var fragmentCodec: NavigationFragmentCodec? = null
        private set
    private var heldLink: String? = null

    /**
     * Cold start: learns the deep links of [graph] and resolves the link to open first — the one
     * held from before the graph loaded, else [initialLink]. Nested steps of the route are parked
     * for their hosts; the root steps are returned.
     *
     * What the [NavigationStateStore] remembers takes part as described in [StartupNavigation].
     *
     * @return the root stack to start from, or `null` to start from the graph's start entry.
     */
    internal fun startWith(graph: GraphUIState, initialLink: String?): List<ScreenNavKey>? {
        val newResolver = DeepLinkResolver(graph).also { resolver = it }
        fragmentCodec = NavigationFragmentCodec(newResolver, graph.entries.flatMap { it.deepLinks })
        val link = heldLink ?: initialLink
        heldLink = null
        val linkTree = link?.let { resolveLink(it, newResolver) }
        val tree = StartupNavigation.choose(
            linkTree = linkTree,
            stored = store.read(),
            rootScreenIds = graph.entries.map { it.screenId }.toSet(),
            store = store,
            logger = logger
        ) ?: return null
        navigatorsHolder.apply(tree, hostsRecreated = true)
        return tree.root.map { it.toKey() }
    }

    /** Applies [link] to the running app, or holds it until the root navigator is registered. */
    fun receive(link: String) {
        val resolver = resolver
        if (resolver == null || navigatorsHolder[NavigatorsHolder.ROOT_NAVIGATOR_ID] == null) {
            heldLink = link
            return
        }
        resolveLink(link, resolver)?.let { navigatorsHolder.apply(it, hostsRecreated = true) }
    }

    private fun resolveLink(link: String, resolver: DeepLinkResolver): NavigationSnapshot? {
        val codec = fragmentCodec
        if (codec != null && link.removePrefix("/").startsWith(NavigationFragmentCodec.RESERVED_PREFIX)) {
            return codec.decode(link).also {
                if (it == null) logger.warn("Deep link ignored: the stored location in \"$link\" cannot be read")
            }
        }
        return when (val resolution = resolver.resolve(link)) {
            is DeepLinkResolution.Resolved -> {
                logger.info("Deep link \"$link\" opens ${resolution.pattern}")
                resolution.snapshot
            }
            is DeepLinkResolution.Unresolved -> {
                logger.warn("Deep link ignored: ${resolution.reason}")
                null
            }
        }
    }

    /** Applies the link held while the root navigator did not exist yet, if any. */
    internal fun flushHeldLink() {
        heldLink?.let { held ->
            heldLink = null
            receive(held)
        }
    }
}
