package dev.catbit.mosaic.server.builder.screen

import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.graph.Graph
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class ScreenBuilderTest {

    private val body = TileSchemaBuilderScope().apply { SimpleText(id = "body", text = "Body") }.build()
    private val drawer = TileSchemaBuilderScope().apply { SimpleText(id = "drawer", text = "Drawer") }.build()
    private val onLoad = EventSchemaBuilderScope().apply { TriggerEvent(id = "load", trigger = EventTriggers.onSuccess(), eventId = "x") }.build()

    @Test
    fun aScreenPutsEachBlockInItsOwnFieldAndWritesTheTtlAsIsoText() = testCase {
        val screen = whenever {
            Screen(
                id = "home",
                events = { TriggerEvent(id = "load", trigger = EventTriggers.onSuccess(), eventId = "x") },
                navigationDrawerTiles = { SimpleText(id = "drawer", text = "Drawer") },
                ttl = LocalDateTime(2026, 12, 21, 10, 30)
            ) { SimpleText(id = "body", text = "Body") }
        }

        then { assertEquals(ScreenResponse(id = "home", tiles = body, navigationDrawerTiles = drawer, events = onLoad, ttl = "2026-12-21T10:30"), screen) }
    }

    @Test
    fun aScreenWithOnlyAnIdHasNoTilesNoEventsNoDrawerAndNoTtl() = testCase {
        val screen = whenever { Screen(id = "empty") }

        then {
            assertEquals(
                ScreenResponse(id = "empty", tiles = persistentListOf(), navigationDrawerTiles = null, events = persistentListOf(), ttl = null),
                screen
            )
        }
    }

    @Test
    fun aDrawerDeclaredEmptyIsAnEmptyListNotAMissingDrawer() = testCase {
        val screen = whenever { Screen(id = "home", navigationDrawerTiles = {}) }

        then { assertEquals(persistentListOf(), screen.navigationDrawerTiles) }
    }

    @Test
    fun aGraphWritesItsTtlAsIsoText() = testCase {
        val results = whenever {
            listOf(
                Graph(startEntryId = "home", ttl = LocalDateTime(2026, 12, 21, 10, 30)) { entry(screenId = "home") }.ttl,
                Graph(startEntryId = "home") { entry(screenId = "home") }.ttl
            )
        }

        then { assertEquals(listOf("2026-12-21T10:30", null), results) }
    }
}
