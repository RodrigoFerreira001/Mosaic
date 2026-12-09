package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink.DeepLinkPattern
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink.DeepLinkResolution
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink.DeepLinkResolver
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshotCodec
import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema

/**
 * Converts a navigator tree to the URL fragment that describes its current location, and a
 * fragment back to a tree.
 *
 * A location that a declared deep link describes is written as that link with its values filled
 * in (`tiles/Button`): the link must resolve back to the same active screen and arguments, and to
 * the same active screen in every live nested navigator, so two locations never share a fragment. Any other location is written in the
 * reserved form `~/` followed by the percent-encoded snapshot, which round-trips every argument.
 */
internal class NavigationFragmentCodec(
    private val resolver: DeepLinkResolver,
    deepLinks: List<DeepLinkSchema>
) {

    private val patterns = deepLinks.map { it.pattern }.distinct()

    fun encode(location: NavigationSnapshot): String {
        val top = location.root.lastOrNull() ?: return ""
        patterns.forEach { pattern ->
            val filled = DeepLinkPattern.parse(pattern)?.fill(top.arguments) ?: return@forEach
            val resolved = (resolver.resolve(filled) as? DeepLinkResolution.Resolved)?.snapshot ?: return@forEach
            if (describesSameLocation(resolved, location)) return filled
        }
        return RESERVED_PREFIX + PercentEncoding.encode(NavigationSnapshotCodec.encode(location))
    }

    fun decode(fragment: String): NavigationSnapshot? {
        val text = fragment.removePrefix("/")
        if (text.isEmpty()) return null
        if (text.startsWith(RESERVED_PREFIX)) {
            val snapshot = NavigationSnapshotCodec
                .decode(PercentEncoding.decode(text.removePrefix(RESERVED_PREFIX)))
                .getOrNull()
            return snapshot?.takeIf { it.root.isNotEmpty() }
        }
        return (resolver.resolve(text) as? DeepLinkResolution.Resolved)?.snapshot
    }

    private fun describesSameLocation(link: NavigationSnapshot, location: NavigationSnapshot): Boolean {
        val linkTop = link.root.lastOrNull() ?: return false
        val top = location.root.lastOrNull() ?: return false
        if (linkTop.screenId != top.screenId || linkTop.arguments != top.arguments) return false
        return location.nested.all { (navigatorId, entries) ->
            entries.isEmpty() || link.nested[navigatorId]?.lastOrNull()?.screenId == entries.last().screenId
        }
    }

    companion object {
        const val RESERVED_PREFIX = "~/"
    }
}
