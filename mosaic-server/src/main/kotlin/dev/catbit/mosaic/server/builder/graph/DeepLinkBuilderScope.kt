package dev.catbit.mosaic.server.builder.graph

import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.core.data.schemas.navigation.RouteStep

/** Scope of the `deepLinks` block of a `Graph` entry, collecting every URL that opens the entry. */
class DeepLinkBuilderScope internal constructor(private val entryScreenId: String) {

    private val links = mutableListOf<DeepLinkSchema>()

    /**
     * Declares a URL that opens this entry.
     *
     * Without a [route] block the link opens this entry alone, on the `root` navigator, receiving
     * every argument the pattern captures. With a block, the declared steps are the whole route:
     * parents first, the target last, which receives the captured arguments.
     *
     * @param pattern URL pattern: literal segments, `{name}` or typed `{name:int|long|double|boolean}` placeholders, optional query keys.
     * @param route Steps of the route, declared with `step`. Defaults to a single step opening this entry.
     */
    fun deepLink(pattern: String, route: RouteBuilderScope.() -> Unit = {}) {
        val steps = RouteBuilderScope().apply(route).steps
        links += DeepLinkSchema(
            pattern = pattern,
            route = steps.ifEmpty { listOf(RouteStep(screenId = entryScreenId)) }
        )
    }

    internal fun build(): List<DeepLinkSchema> = links.toList()
}

/** Scope of a deep link's route, collecting its steps in order. */
class RouteBuilderScope internal constructor() {

    internal val steps = mutableListOf<RouteStep>()

    /**
     * Adds one step to the route.
     *
     * @param screenId Screen to open.
     * @param navigatorId Navigator the step belongs to. Defaults to `root`; a nested navigator's id holds the step until that navigator is created.
     * @param arguments Extra navigation arguments: a literal, or `{name}` to take the captured argument `name`. The last step also receives every captured argument.
     */
    fun step(
        screenId: String,
        navigatorId: String = "root",
        arguments: Map<String, String> = emptyMap(),
    ) {
        steps += RouteStep(screenId = screenId, navigatorId = navigatorId, arguments = arguments)
    }
}
