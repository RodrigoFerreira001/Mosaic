package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink

import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema

/** A deep link that matched: the declared link and the arguments its pattern captured, typed per placeholder. */
internal data class DeepLinkMatch(
    val deepLink: DeepLinkSchema,
    val arguments: Map<String, Any>,
)

/**
 * Picks, among [deepLinks] in declaration order, the one a link opens: the pattern with the most
 * literal parts wins, then the one with the most captured arguments, then the one declared first.
 * A pattern with an unknown placeholder type is ignored.
 */
internal class DeepLinkMatcher(deepLinks: List<DeepLinkSchema>) {

    private val candidates = deepLinks.mapNotNull { deepLink ->
        DeepLinkPattern.parse(deepLink.pattern)?.let { deepLink to it }
    }

    fun match(link: String): DeepLinkMatch? {
        val url = DeepLinkUrl.parse(link)
        var best: Triple<DeepLinkSchema, PatternMatch, Int>? = null
        candidates.forEachIndexed { index, (deepLink, pattern) ->
            val match = pattern.match(url) ?: return@forEachIndexed
            val current = best
            val better = current == null ||
                match.literalCount > current.second.literalCount ||
                (match.literalCount == current.second.literalCount && match.captureCount > current.second.captureCount)
            if (better) best = Triple(deepLink, match, index)
        }
        return best?.let { (deepLink, match, _) -> DeepLinkMatch(deepLink, match.arguments) }
    }
}
