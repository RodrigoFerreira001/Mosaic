package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.menu

import dev.catbit.mosaic.core.data.schemas.event.events.menu.ToggleMenuEventSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.menu.MenuTileSchema
import dev.catbit.mosaic.client.exceptions.TileNotFoundException
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

private val closedMenu = MenuTileSchema(
    id = "menu", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
    tiles = persistentListOf(checkbox("anchor")), expanded = false,
    items = persistentListOf(MenuTileSchema.MenuItem("a", "Alpha"))
)

class ToggleMenuEventTest {

    private fun toggle(id: String) = ToggleMenuEventSchema("toggle", EventTriggers.onClick(), outcomes().toPersistentList(), id)

    private val dev.catbit.mosaic.client.test.support.EventHarness.expanded
        get() = assertIs<MenuTileSchema>(screen.find("menu")).expanded

    @Test
    fun eachToggleFlipsTheMenuAndOnSuccessFiresWithoutData() = eventTest(listOf(closedMenu)) { harness ->
        given {
            harness.run(toggle("menu"))
            assertTrue(harness.expanded)
        }

        whenever { harness.run(toggle("menu")) }

        then {
            assertFalse(harness.expanded)
            assertEquals<List<Pair<String, Any?>>>(List(2) { "onSuccess" to null }, harness.received)
        }
    }

    @Test
    fun aTileOfAnotherTypeIgnoresTheToggleAndOnSuccessStillFires() = eventTest(listOf(closedMenu, checkbox("leaf", checked = true))) { harness ->
        whenever { harness.run(toggle("leaf")) }

        then {
            assertEquals(checkbox("leaf", checked = true), assertIs<CheckboxTileSchema>(harness.screen.find("leaf")).copy(events = null))
            assertFalse(harness.expanded)
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun anUnknownIdFiresOnFailureWithTheError() = eventTest(listOf(closedMenu)) { harness ->
        whenever { harness.run(toggle("missing")) }

        then {
            assertEquals("No tile with id 'missing' found", assertIs<TileNotFoundException>(harness.dataOf("onFailure")).message)
            assertEquals(listOf("onFailure"), harness.ran)
            assertFalse(harness.expanded)
        }
    }
}
