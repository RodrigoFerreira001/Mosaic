package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.tiles

import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update.UpdateData
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private val boxes = listOf(checkbox("a"), checkbox("b"))

class UpdateTilesEventTest {

    private fun update(vararg updates: Update) =
        UpdateTilesEventSchema("update", EventTriggers.onClick(), outcomes().toPersistentList(), updates.toList().toPersistentList())

    private fun EventHarness.checked(id: String) = assertIs<CheckboxTileSchema>(screen.find(id)).checked

    @Test
    fun anInlineMapIsMergedIntoTheTileAndOnSuccessFiresWithoutData() = eventTest(boxes) { harness ->
        whenever { harness.run(update(Update("a", UpdateData.Inline(mapOf("checked" to true)))), data = mapOf("checked" to false)) }

        then {
            assertTrue(harness.checked("a"))
            assertEquals(false, harness.checked("b"))
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun onlyTheListedFieldsChange() = eventTest(boxes) { harness ->
        val before = given { assertIs<CheckboxTileSchema>(harness.screen.find("a")) }

        whenever { harness.run(update(Update("a", UpdateData.Inline(mapOf("checked" to true))))) }

        then { assertEquals(before.copy(checked = true), assertIs<CheckboxTileSchema>(harness.screen.find("a")).copy(events = null)) }
    }

    @Test
    fun incomingUsesTheIncomingMapAsIs() = eventTest(boxes) { harness ->
        whenever { harness.run(update(Update("b", UpdateData.Incoming)), data = mapOf("checked" to true)) }

        then {
            assertTrue(harness.checked("b"))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun incomingDataThatIsNotAMapSkipsTheUpdateAndFiresOnFailure() = eventTest(boxes) { harness ->
        whenever { harness.run(update(Update("a", UpdateData.Incoming), Update("b", UpdateData.Inline(mapOf("checked" to true)))), data = "on") }

        then {
            assertEquals(false, harness.checked("a"))
            assertTrue(harness.checked("b"))
            assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
            assertTrue(harness.screen.logger.errors.any { "incomingData is not a map, nothing to update on tile 'a'" in it }, "${harness.screen.logger.errors}")
        }
    }

    @Test
    fun mappedAppliesEachTemplateToTheIncomingData() = eventTest(boxes) { harness ->
        whenever {
            harness.run(update(Update("a", UpdateData.Mapped(mapOf("checked" to "<|state.on|>")))), data = mapOf("state" to mapOf("on" to true)))
        }

        then {
            assertTrue(harness.checked("a"))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun aMappedTemplateThatThrowsSkipsTheUpdateAndFiresOnFailure() = eventTest(boxes) { harness ->
        whenever { harness.run(update(Update("a", UpdateData.Mapped(mapOf("checked" to "is </missing/>")))), data = emptyMap<String, Any?>()) }

        then {
            assertEquals(false, harness.checked("a"))
            assertEquals(listOf("onFailure"), harness.ran)
            assertTrue(harness.screen.logger.errors.any { "missing" in it }, "${harness.screen.logger.errors}")
        }
    }

    @Test
    fun anUnknownTileFailsOnceAtTheEndAfterTheOtherUpdates() = eventTest(boxes) { harness ->
        whenever {
            harness.run(update(Update("missing", UpdateData.Inline(mapOf("checked" to true))), Update("b", UpdateData.Inline(mapOf("checked" to true)))))
        }

        then {
            assertTrue(harness.checked("b"))
            assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
            assertTrue(harness.screen.logger.errors.any { "No tile with id 'missing' found" in it }, "${harness.screen.logger.errors}")
        }
    }

    @Test
    fun aValueOfTheWrongTypeLeavesTheTileAsItWasAndFiresOnFailure() = eventTest(boxes) { harness ->
        val before = given { harness.screen.find("a") }

        whenever { harness.run(update(Update("a", UpdateData.Inline(mapOf("checked" to listOf(1)))))) }

        then {
            assertEquals(before, harness.screen.find("a"))
            assertEquals(listOf("onFailure"), harness.ran)
        }
    }

    @Test
    fun withNoUpdatesOnSuccessFires() = eventTest(boxes) { harness ->
        whenever { harness.run(update()) }

        then { assertEquals(listOf("onSuccess"), harness.ran) }
    }
}
