package dev.catbit.mosaic.sample.server.endpoints.initial_graph.entries

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNavigation
import dev.catbit.mosaic.server.builder.graph.GraphEntryBuilderScope

fun GraphEntryBuilderScope.DocPage() {
    entry(
        screenId = "docPage",
        initialTiles = { LoadingTiles() },
        deepLinks = {
            deepLink("docs/{page}") {
                step("home")
                step("docPage")
            }
        }
    )
    entry(
        screenId = ShowroomNavigation.alternateOf("docPage"),
        initialTiles = { LoadingTiles() }
    )
}
