package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink

import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.EntrySnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.GraphUIState
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.core.data.schemas.navigation.RouteStep
import dev.catbit.mosaic.core.extensions.randomId

/** What a link turned into: a navigator tree to apply, or the reason it is not a usable deep link. */
internal sealed interface DeepLinkResolution {
    data class Resolved(val pattern: String, val snapshot: NavigationSnapshot) : DeepLinkResolution
    data class Unresolved(val reason: String) : DeepLinkResolution
}

/**
 * Turns a link into the navigator tree it opens, using the deep links declared on the entries of
 * the root [graph]. Root steps become the root stack; steps for a nested navigator become that
 * navigator's pending stack. The last step of the route receives every captured argument, and any
 * step can add arguments of its own.
 */
internal class DeepLinkResolver(
    private val rootScreenIds: Set<String>,
    deepLinks: List<DeepLinkSchema>
) {

    constructor(graph: GraphModel) : this(
        rootScreenIds = graph.entries.map { it.screenId }.toSet(),
        deepLinks = graph.entries.flatMap { it.deepLinks }
    )

    constructor(graph: GraphUIState) : this(
        rootScreenIds = graph.entries.map { it.screenId }.toSet(),
        deepLinks = graph.entries.flatMap { it.deepLinks }
    )

    private val matcher = DeepLinkMatcher(deepLinks)

    fun resolve(link: String): DeepLinkResolution {
        val match = matcher.match(link) ?: return DeepLinkResolution.Unresolved("no deep link matches \"$link\"")
        val route = match.deepLink.route
        if (route.isEmpty()) return DeepLinkResolution.Unresolved("\"${match.deepLink.pattern}\" declares an empty route")

        val unknown = route.firstOrNull { it.navigatorId == NavigatorsHolder.ROOT_NAVIGATOR_ID && it.screenId !in rootScreenIds }
        if (unknown != null) {
            return DeepLinkResolution.Unresolved("\"${match.deepLink.pattern}\" opens unknown screen \"${unknown.screenId}\"")
        }
        if (route.none { it.navigatorId == NavigatorsHolder.ROOT_NAVIGATOR_ID }) {
            return DeepLinkResolution.Unresolved("\"${match.deepLink.pattern}\" has no step on the root navigator")
        }

        val entries = route.mapIndexed { index, step ->
            step.navigatorId to EntrySnapshot(
                screenId = step.screenId,
                arguments = argumentsOf(step, match.arguments, isTarget = index == route.lastIndex),
                instanceId = randomId()
            )
        }
        val byNavigator = entries.groupBy({ it.first }, { it.second })
        return DeepLinkResolution.Resolved(
            pattern = match.deepLink.pattern,
            snapshot = NavigationSnapshot(
                root = byNavigator.getValue(NavigatorsHolder.ROOT_NAVIGATOR_ID),
                nested = byNavigator.filterKeys { it != NavigatorsHolder.ROOT_NAVIGATOR_ID }
            )
        )
    }

    private fun argumentsOf(step: RouteStep, captured: Map<String, Any>, isTarget: Boolean): Map<String, Any> {
        val explicit = step.arguments.mapNotNull { (name, value) ->
            val placeholder = value.takeIf { it.startsWith("{") && it.endsWith("}") }?.substring(1, value.length - 1)
            val resolved: Any? = if (placeholder != null) captured[placeholder] else value
            resolved?.let { name to it }
        }.toMap()
        return (if (isTarget) captured else emptyMap()) + explicit
    }
}
