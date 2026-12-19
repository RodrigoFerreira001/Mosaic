package dev.catbit.mosaic.server.builder.graph

import dev.catbit.mosaic.core.data.schemas.event.events.screen.ChangeScreenStateEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.screen.GetScreenEventSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NestedNavigationGraphTileSchema
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NestedNavigationGraph
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class GraphEntryDefaultEventsTest {

    private fun defaultEvents() = Graph(startEntryId = "home") { entry(screenId = "home") }
        .entries.single().initialEvents.orEmpty()

    @Test
    fun `the default events of an entry have ids derived from the entry`() {
        val getScreen = assertIs<GetScreenEventSchema>(defaultEvents().single())
        val change = assertIs<ChangeScreenStateEventSchema>(getScreen.events.orEmpty().single())

        assertEquals("home::getScreen", getScreen.id)
        assertEquals("home::changeScreenState", change.id)
    }

    @Test
    fun `the default ids are the same in every build`() {
        assertEquals(defaultEvents(), defaultEvents())
    }

    @Test
    fun `a nested graph entry has the same default ids`() {
        val graph = TileSchemaBuilderScope().apply {
            NestedNavigationGraph(navigatorId = "tabs", startEntryId = "feed") { entry(screenId = "feed") }
        }.build().single() as NestedNavigationGraphTileSchema
        val getScreen = assertIs<GetScreenEventSchema>(graph.entries.single().initialEvents.single())

        assertEquals("feed::getScreen", getScreen.id)
        assertEquals("feed::changeScreenState", getScreen.events.orEmpty().single().id)
    }
}
