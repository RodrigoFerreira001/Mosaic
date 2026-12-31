package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.popup

import dev.catbit.mosaic.core.data.schemas.event.events.popup.TogglePopupEventSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.popup.PopupTileSchema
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

private val closedPopup = PopupTileSchema(
    id = "popup", events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
    tiles = persistentListOf(checkbox("anchor")), popupTiles = persistentListOf(checkbox("content")), expanded = false,
    alignment = AlignmentSchema.TwoDimensional.Center, offsetX = 0, offsetY = 0,
    focusable = true, dismissOnBackPress = true, dismissOnClickOutside = true
)

class TogglePopupEventTest {

    private fun toggle(id: String) = TogglePopupEventSchema("toggle", EventTriggers.onClick(), outcomes().toPersistentList(), id)

    private val dev.catbit.mosaic.client.test.support.EventHarness.expanded
        get() = assertIs<PopupTileSchema>(screen.find("popup")).expanded

    @Test
    fun eachToggleFlipsThePopupAndOnSuccessFiresWithoutData() = eventTest(listOf(closedPopup)) { harness ->
        given {
            harness.run(toggle("popup"))
            assertTrue(harness.expanded)
        }

        whenever { harness.run(toggle("popup")) }

        then {
            assertFalse(harness.expanded)
            assertEquals<List<Pair<String, Any?>>>(List(2) { "onSuccess" to null }, harness.received)
        }
    }

    @Test
    fun aTileOfAnotherTypeIgnoresTheToggleAndOnSuccessStillFires() = eventTest(listOf(closedPopup, checkbox("leaf", checked = true))) { harness ->
        whenever { harness.run(toggle("leaf")) }

        then {
            assertEquals(checkbox("leaf", checked = true), assertIs<CheckboxTileSchema>(harness.screen.find("leaf")).copy(events = null))
            assertFalse(harness.expanded)
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun anUnknownIdFiresOnFailureWithTheError() = eventTest(listOf(closedPopup)) { harness ->
        whenever { harness.run(toggle("missing")) }

        then {
            assertEquals("No tile with id 'missing' found", assertIs<TileNotFoundException>(harness.dataOf("onFailure")).message)
            assertEquals(listOf("onFailure"), harness.ran)
            assertFalse(harness.expanded)
        }
    }
}
