package dev.catbit.mosaic.sample.server.endpoints.initial_graph.entries

import dev.catbit.mosaic.server.builder.graph.GraphEntryBuilderScope

fun GraphEntryBuilderScope.PaginationSample() {
    entry(
        screenId = "paginationSample",
        initialTiles = { LoadingTiles() },
        deepLinks = {
            deepLink("pagination") {
                step("home")
                step("paginationSample")
            }
        }
    )
}
