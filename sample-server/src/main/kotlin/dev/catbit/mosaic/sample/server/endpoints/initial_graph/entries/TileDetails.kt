package dev.catbit.mosaic.sample.server.endpoints.initial_graph.entries

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNavigation
import dev.catbit.mosaic.server.builder.graph.GraphEntryBuilderScope

fun GraphEntryBuilderScope.TileDetails() {
    entry(
        screenId = "tileDetails",
        initialTiles = { LoadingTiles() },
        deepLinks = {
            deepLink("tiles/{event}") {
                step("home")
                step("tiles", navigatorId = "home")
                step("tileDetails")
            }
        }
    )
    entry(
        screenId = ShowroomNavigation.alternateOf("tileDetails"),
        initialTiles = { LoadingTiles() }
    )
}
