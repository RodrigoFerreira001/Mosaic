package dev.catbit.mosaic.sample.server.endpoints.initial_graph.entries

import dev.catbit.mosaic.server.builder.graph.GraphEntryBuilderScope

fun GraphEntryBuilderScope.EventDetails() {
    entry(
        screenId = "eventDetails",
        initialTiles = { LoadingTiles() },
        deepLinks = {
            deepLink("events/{event}") {
                step("home")
                step("events", navigatorId = "home")
                step("eventDetails")
            }
        }
    )
}
