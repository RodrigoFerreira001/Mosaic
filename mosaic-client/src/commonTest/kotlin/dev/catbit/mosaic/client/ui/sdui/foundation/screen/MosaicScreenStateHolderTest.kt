package dev.catbit.mosaic.client.ui.sdui.foundation.screen

import dev.catbit.mosaic.client.test.support.RecordingLogger
import dev.catbit.mosaic.client.test.support.ScriptedEvent
import dev.catbit.mosaic.client.test.support.scriptedEvents
import dev.catbit.mosaic.client.test.support.TestScreen
import dev.catbit.mosaic.client.test.support.addTilesEvent
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.radio
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventDefinition
import dev.catbit.mosaic.client.ui.sdui.foundation.events.MosaicRuntimeObserver
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.checkbox.CheckboxTileEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.radio_button.RadioButtonTileGroupEvents
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema
import dev.catbit.mosaic.core.data.models.screen.ScreenModel
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.RadioButtonTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MosaicScreenStateHolderTest {

    private class RecordingObserver : MosaicRuntimeObserver {
        val calls = mutableListOf<String>()

        override fun onTileTriggered(screenId: String, tileId: String, trigger: EventTrigger) {
            calls += "tile $screenId $tileId ${trigger::class.simpleName}"
        }

        override fun onEventStarted(screenId: String, event: EventSchema, originTileId: String?) {
            calls += "start $screenId ${event.id} $originTileId"
        }

        override fun onEventFinished(screenId: String, event: EventSchema) {
            calls += "finish $screenId ${event.id}"
        }
    }

    private object Ping : ScreenTilesBroadcastData {
        override val tileId = "target"
    }

    @BeforeTest
    fun useATestMainDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun restoreTheMainDispatcher() {
        Dispatchers.resetMain()
    }

    private fun screen(
        observer: MosaicRuntimeObserver? = null,
        initialTiles: List<TileSchema> = listOf(checkbox("initial")),
        data: Map<String, Any>? = null,
        eventDefinitions: List<EventDefinition<out EventSchema>> = emptyList()
    ): Pair<MosaicScreenStateHolder, RecordingLogger> =
        TestScreen(observer, initialTiles, data = data, eventDefinitions = eventDefinitions).let { it.holder to it.logger }

    private val MosaicScreenStateHolder.root get() = uiState.value.rootTile as ScreenTileSchema

    private fun MosaicScreenStateHolder.find(id: String, tiles: List<TileSchema> = root.tiles): TileSchema? =
        tiles.firstNotNullOfOrNull { if (it.id == id) it else (it as? ColumnTileSchema)?.let { column -> find(id, column.tiles) } }

    private fun MosaicScreenStateHolder.send(event: UIEvent) = onEvent(Event.OnUIEvent(event))

    @Test
    fun aNewScreenShowsItsInitialTiles() {
        val (holder, _) = screen()

        assertIs<State.Initial>(holder.uiState.value)
        assertEquals(listOf("initial"), holder.root.tiles.map { it.id })
        assertEquals(ScreenTileSchema.State.INITIAL, holder.root.state)
    }

    @Test
    fun eachScreenStateShowsItsOwnTiles() {
        val (holder, _) = screen()
        val loaded = ScreenModel(
            tiles = persistentListOf(checkbox("loaded")),
            navigationDrawerTiles = persistentListOf(checkbox("drawer")),
            events = null
        )

        holder.setState(ScreenBehaviorsHolder.State.Success(loaded))
        assertIs<State.Displaying>(holder.uiState.value)
        assertEquals(listOf("loaded"), holder.root.tiles.map { it.id })
        assertEquals(listOf("drawer"), holder.root.navigationDrawerTiles?.map { it.id })
        assertEquals(ScreenTileSchema.State.DISPLAYING, holder.root.state)

        holder.setState(ScreenBehaviorsHolder.State.Failure)
        assertIs<State.Failure>(holder.uiState.value)
        assertEquals(listOf("failed"), holder.root.tiles.map { it.id })
        assertEquals(ScreenTileSchema.State.FAILURE, holder.root.state)

        holder.setState(ScreenBehaviorsHolder.State.Initial)
        assertIs<State.Initial>(holder.uiState.value)
        assertEquals(listOf("initial"), holder.root.tiles.map { it.id })
    }

    @Test
    fun aTileUpdateKeepsTheStateTheScreenIsIn() {
        val (holder, _) = screen()

        holder.setState(ScreenBehaviorsHolder.State.Failure)
        holder.send(UIEvent.TileEventHolderUIEvent("failed", CheckboxTileEvents.OnCheckChanged(true)))
        assertIs<State.Failure>(holder.uiState.value)
        assertTrue((holder.find("failed") as CheckboxTileSchema).checked)

        holder.setState(ScreenBehaviorsHolder.State.Success(ScreenModel(persistentListOf(checkbox("loaded")), null, null)))
        holder.send(UIEvent.TileEventHolderUIEvent("loaded", CheckboxTileEvents.OnCheckChanged(true)))
        assertIs<State.Displaying>(holder.uiState.value)
        assertTrue((holder.find("loaded") as CheckboxTileSchema).checked)
    }

    @Test
    fun localTileAndGroupEventsChangeTheTiles() {
        val (holder, _) = screen(initialTiles = listOf(checkbox("c"), radio("r1", "g", selected = true), radio("r2", "g")))

        holder.send(UIEvent.TileEventHolderUIEvent("c", CheckboxTileEvents.OnCheckChanged(true)))
        holder.send(UIEvent.TileGroupEventHolderUIEvent(RadioButtonTileGroupEvents.OnRadioSelected("r2", "g")))

        assertTrue((holder.find("c") as CheckboxTileSchema).checked)
        assertFalse((holder.find("r1") as RadioButtonTileSchema).selected)
        assertTrue((holder.find("r2") as RadioButtonTileSchema).selected)
    }

    @Test
    fun eventsFromATileRunAndTheObserverSeesTheTileAndEachEvent() = runTest {
        val observer = RecordingObserver()
        val (holder, _) = screen(observer, initialTiles = listOf(column("group")))
        val first = addTilesEvent("first", "group", checkbox("a"))
        val second = addTilesEvent("second", "group", checkbox("b"))

        holder.send(UIEvent.EventSchemaHolderUIEvent(listOf(first, second), data = null, originTileId = "button"))

        assertEquals(listOf("a", "b"), (holder.find("group") as ColumnTileSchema).tiles.map { it.id })
        assertEquals(
            listOf(
                "tile home button OnClickEventTrigger",
                "start home first button",
                "finish home first",
                "start home second button",
                "finish home second"
            ),
            observer.calls
        )
    }

    @Test
    fun anExplicitTriggerIsReportedInsteadOfTheFirstEventTrigger() = runTest {
        val observer = RecordingObserver()
        val (holder, _) = screen(observer)

        holder.send(UIEvent.EventSchemaHolderUIEvent(emptyList(), data = null, originTileId = "field", trigger = EventTriggers.onTextChanged()))

        assertEquals(listOf("tile home field OnTextChangedEventTrigger"), observer.calls)
    }

    @Test
    fun withoutAnOriginTileOrATriggerNothingIsReportedButTheEventsStillRun() = runTest {
        val observer = RecordingObserver()
        val (holder, _) = screen(observer, initialTiles = listOf(column("group")))

        holder.send(UIEvent.EventSchemaHolderUIEvent(emptyList(), data = null, originTileId = "field"))
        holder.send(UIEvent.EventSchemaHolderUIEvent(listOf(addTilesEvent("add", "group", checkbox("a"))), data = null))

        assertEquals(listOf("start home add null", "finish home add"), observer.calls)
        assertEquals(listOf("a"), (holder.find("group") as ColumnTileSchema).tiles.map { it.id })
    }

    @Test
    fun anEventWithNoRunnerIsLoggedAndTheNextEventsStillRun() = runTest {
        val observer = RecordingObserver()
        val (holder, logger) = screen(observer, initialTiles = listOf(column("group")))

        holder.send(UIEvent.EventSchemaHolderUIEvent(listOf(ScriptedEvent("unknown"), addTilesEvent("add", "group", checkbox("a"))), data = null))

        assertEquals(listOf("start home unknown null", "finish home unknown", "start home add null", "finish home add"), observer.calls)
        assertTrue(logger.errors.single().startsWith("EventRunnerManager: Couldn't find a runner for"), logger.errors.toString())
        assertEquals(listOf("a"), (holder.find("group") as ColumnTileSchema).tiles.map { it.id })
    }

    @Test
    fun aRunnerThatThrowsIsLoggedAndTheNextEventsStillRun() = runTest {
        val observer = RecordingObserver()
        val (holder, logger) = screen(observer, initialTiles = listOf(column("group")), eventDefinitions = listOf(scriptedEvents { throw IllegalStateException("runner failed") }))

        holder.send(UIEvent.EventSchemaHolderUIEvent(listOf(ScriptedEvent("boom"), addTilesEvent("add", "group", checkbox("a"))), data = null))

        assertEquals(listOf("start home boom null", "finish home boom", "start home add null", "finish home add"), observer.calls)
        assertTrue(logger.errors.single().startsWith("EventManager.runEvent:"), logger.errors.toString())
        assertTrue("runner failed" in logger.errors.single(), logger.errors.toString())
        assertEquals(listOf("a"), (holder.find("group") as ColumnTileSchema).tiles.map { it.id })
    }

    @Test
    fun broadcastDataReachesTheScreenChannel() = runTest {
        val (holder, _) = screen()
        val received = async(UnconfinedTestDispatcher(testScheduler)) { holder.screenBroadcastChannel.channel.first() }

        holder.broadcastData(Ping)

        assertSame(Ping, received.await())
    }

    @Test
    fun theNavigationDataIsTheScreenData() {
        val (holder, _) = screen(data = mapOf("id" to "42"))

        assertEquals("42", holder.getNavigationData("id"))
        assertEquals(mapOf<String, Any>("id" to "42"), holder.getAllNavigationData())
    }
}
