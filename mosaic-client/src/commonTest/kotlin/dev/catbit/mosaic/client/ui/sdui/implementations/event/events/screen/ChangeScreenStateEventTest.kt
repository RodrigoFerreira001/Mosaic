package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.screen

import dev.catbit.mosaic.client.test.support.addTilesEvent
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema
import dev.catbit.mosaic.core.data.models.screen.ScreenModel
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.screen.ChangeScreenStateEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.screen.ChangeScreenStateEventSchema.State
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ChangeScreenStateEventTest {

    private fun change(state: State, events: List<EventSchema> = outcomes()) =
        ChangeScreenStateEventSchema("change", EventTriggers.onClick(), events.toPersistentList(), state)

    private val shown = listener("shown", EventTriggers.onDisplay())

    @Test
    fun successWithDataDisplaysItsTilesDrawerAndEventsAndOnSuccessFiresWithoutData() = eventTest { harness ->
        harness.run(
            change(State.Success(State.Success.ScreenData(persistentListOf(checkbox("a"), checkbox("b")), persistentListOf(checkbox("drawer")), persistentListOf(shown)))),
            data = "ignored"
        )

        val root = harness.screen.root
        assertEquals(ScreenTileSchema.State.DISPLAYING, root.state)
        assertEquals(listOf("a", "b"), root.tiles.map { it.id })
        assertEquals(listOf("drawer"), root.navigationDrawerTiles?.map { it.id })
        assertEquals(listOf("shown"), root.events?.map { it.id })
        assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
    }

    @Test
    fun successWithoutDataDisplaysTheScreenModelItReceived() = eventTest { harness ->
        harness.run(change(State.Success(null)), data = ScreenModel(persistentListOf(checkbox("fetched")), null, null))

        assertEquals(ScreenTileSchema.State.DISPLAYING, harness.screen.root.state)
        assertEquals(listOf("fetched"), harness.screen.root.tiles.map { it.id })
        assertEquals(listOf("onSuccess"), harness.ran)
    }

    @Test
    fun successWithoutDataNorAScreenModelFailsWithoutDataLogsAndLeavesTheScreen() = eventTest { harness ->
        harness.run(change(State.Success(null)), data = mapOf("tiles" to emptyList<Any>()))

        assertEquals(ScreenTileSchema.State.INITIAL, harness.screen.root.state)
        assertEquals(listOf("group"), harness.screen.root.tiles.map { it.id })
        assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
        harness.screen.logger.errors.single().let { assertTrue(it.startsWith("ChangeScreenStateEventRunner") && "ChangeScreenState needs a valid ScreenModel" in it, it) }
    }

    @Test
    fun failureAndInitialShowTheScreensFailureAndInitialTiles() = eventTest { harness ->
        harness.run(change(State.Failure))
        assertEquals(ScreenTileSchema.State.FAILURE, harness.screen.root.state)
        assertEquals(listOf("failed"), harness.screen.root.tiles.map { it.id })

        harness.run(change(State.Initial))
        assertEquals(ScreenTileSchema.State.INITIAL, harness.screen.root.state)
        assertEquals(listOf("group"), harness.screen.root.tiles.map { it.id })
        assertEquals(List(2) { "onSuccess" }, harness.ran)
    }

    @Test
    fun theSameStateAgainRebuildsTheTilesFromScratch() = eventTest { harness ->
        harness.run(addTilesEvent("add", "group", checkbox("added")))
        assertEquals(listOf("added"), harness.screen.childIds("group"))

        harness.run(change(State.Initial))

        assertEquals(emptyList(), harness.screen.childIds("group"))
    }

    @Test
    fun childEventsRunAfterTheStateIsApplied() = eventTest { harness ->
        val seen = mutableListOf<ScreenTileSchema.State>()
        harness.scripts["onSuccess"] = { seen += harness.screen.root.state }

        harness.run(change(State.Failure))

        assertEquals(listOf(ScreenTileSchema.State.FAILURE), seen)
    }
}
