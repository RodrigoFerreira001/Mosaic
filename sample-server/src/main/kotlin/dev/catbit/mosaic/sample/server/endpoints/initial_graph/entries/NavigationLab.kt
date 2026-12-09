package dev.catbit.mosaic.sample.server.endpoints.initial_graph.entries

import dev.catbit.mosaic.server.builder.graph.GraphEntryBuilderScope

fun GraphEntryBuilderScope.NavigationLab() {
    entry(
        screenId = "navigationLab",
        initialTiles = { LoadingTiles() },
        deepLinks = {
            deepLink("lab") {
                step("home")
                step("navigationLab")
            }
            listOf("a" to "labA", "b" to "labB", "c" to "labC").forEach { (path, screenId) ->
                deepLink("lab/$path") {
                    step("home")
                    step("navigationLab")
                    step(screenId, navigatorId = "lab")
                }
            }
            deepLink("lab/b/detail") {
                step("home")
                step("navigationLab")
                step("labB", navigatorId = "lab")
                step("labDetail", navigatorId = "lab")
            }
        }
    )
}
