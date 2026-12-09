package dev.catbit.mosaic.sample.server.endpoints.initial_graph.entries

import dev.catbit.mosaic.sample.server.endpoints.screen.screens.home.HomeEntries
import dev.catbit.mosaic.server.builder.graph.GraphEntryBuilderScope

fun GraphEntryBuilderScope.Home() {
    entry(
        screenId = "home",
        initialTiles = { LoadingTiles() },
        deepLinks = {
            deepLink("home")
            HomeEntries.entries.forEach { tab ->
                deepLink("home/${tab.id}") {
                    step("home")
                    step(tab.id, navigatorId = "home")
                }
            }
        }
    )
}
