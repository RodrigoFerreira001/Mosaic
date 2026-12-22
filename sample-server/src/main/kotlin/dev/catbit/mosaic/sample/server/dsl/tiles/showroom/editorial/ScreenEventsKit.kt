package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.events.screen.ChangeScreenStateEventSchema.State.Success.ScreenData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.screen_demo.SCREEN_DEMO_ID
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.screen.ChangeScreenState
import dev.catbit.mosaic.server.builder.event.builders.screen.initialState
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NestedNavigationGraph
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NestedNavigationGraphEntryBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy

internal fun TileSchemaBuilderScope.screenPanel(
    prefix: String,
    title: String,
    line: String = "Nothing sent yet",
    content: TileSchemaBuilderScope.() -> Unit,
) {
    Column(
        arrangement = arrangeVerticallySpacedBy(8),
        scrollable = true,
        style = { size(width = fillHorizontally(), height = fillVertically()); padding(16) }
    ) {
        SimpleText(id = "${prefix}_state", text = title, typography = typographyTitleMedium())
        SimpleText(id = "${prefix}_result", text = line, typography = typographyBodyMedium())
        content()
    }
}

internal fun TileSchemaBuilderScope.failurePanel(prefix: String) {
    screenPanel(prefix, "Failure state", "The screen is showing its failureTiles") {
        editButtons {
            editButton("Back to initial") { ChangeScreenState(trigger = EventTriggers.onClick(), state = initialState()) }
        }
    }
}

internal fun NestedNavigationGraphEntryBuilderScope.screenEntry(
    prefix: String,
    screenId: String = SCREEN_DEMO_ID,
    initialTiles: TileSchemaBuilderScope.() -> Unit,
    failureTiles: TileSchemaBuilderScope.() -> Unit = { failurePanel(prefix) },
    initialEvents: EventSchemaBuilderScope.() -> Unit = {},
) {
    entry(
        screenId = screenId,
        initialEvents = initialEvents,
        initialTiles = initialTiles,
        failureTiles = failureTiles
    )
}

internal fun TileSchemaBuilderScope.screenFrame(
    prefix: String,
    startEntryId: String = SCREEN_DEMO_ID,
    height: Int = 240,
    entries: NestedNavigationGraphEntryBuilderScope.() -> Unit,
) {
    Column(
        style = {
            size(width = fillHorizontally(), height = fixedVertically(height))
            background(color(themeColorSurfaceContainerHighest()))
            clip(roundedCornerShape(20))
        }
    ) {
        NestedNavigationGraph(
            id = "${prefix}_graph",
            navigatorId = "${prefix}_nav",
            startEntryId = startEntryId,
            style = { size(width = fillHorizontally(), height = fillVertically()) },
            entries = entries
        )
    }
}

internal fun TileSchemaBuilderScope.simpleScreenFrame(
    prefix: String,
    screenId: String = SCREEN_DEMO_ID,
    initialEvents: EventSchemaBuilderScope.() -> Unit = {},
    initialTiles: TileSchemaBuilderScope.() -> Unit,
) {
    screenFrame(prefix, startEntryId = screenId) {
        screenEntry(prefix, screenId = screenId, initialTiles = initialTiles, initialEvents = initialEvents)
    }
}

internal fun screenData(
    tiles: TileSchemaBuilderScope.() -> Unit,
    navigationDrawerTiles: (TileSchemaBuilderScope.() -> Unit)? = null,
    events: (EventSchemaBuilderScope.() -> Unit)? = null,
) = ScreenData(
    tiles = TileSchemaBuilderScope().apply(tiles).build(),
    navigationDrawerTiles = navigationDrawerTiles?.let { TileSchemaBuilderScope().apply(it).build() },
    events = events?.let { EventSchemaBuilderScope().apply(it).build() }
)
