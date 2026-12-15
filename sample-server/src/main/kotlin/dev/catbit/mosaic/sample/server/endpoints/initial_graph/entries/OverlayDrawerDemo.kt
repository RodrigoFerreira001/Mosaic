package dev.catbit.mosaic.sample.server.endpoints.initial_graph.entries

import dev.catbit.mosaic.server.builder.graph.GraphEntryBuilderScope

fun GraphEntryBuilderScope.OverlayDrawerDemo() {
    entry(
        screenId = "overlayDrawerDemo",
        initialTiles = { LoadingTiles() }
    )
}
