package dev.catbit.mosaic.client.ui.sdui.foundation.screen

import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileGroupEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import androidx.compose.runtime.Composable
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
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** A tile of a host app whose own state code fails. */
@Serializable
@SerialName("Broken")
private data class BrokenTile(override val id: String) : TileSchema {
    override val events: SerializableImmutableList<EventSchema>? = null
    override val style = StyleSchema.default()
    override val visibility = TileSchema.Visibility.VISIBLE
    override val searchableTerms: SerializableImmutableList<String>? = null
}

private data object Touched : TileEvent

private data object AllTouched : TileGroupEvent

private class BrokenTileHolder(override var tile: BrokenTile) : TileHolder<BrokenTile>() {
    override val id = tile.id
    override val events = mutableListOf<EventHolder<*>>()
    override val tiles: MutableList<TileHolder<*>>? = null

    override fun getTileSchema() = tile

    override fun TileEventScope.onTileEvent(event: TileEvent): Unit = error("one failed")

    override fun handlesGroupEvent(event: TileGroupEvent) = event is AllTouched

    override fun TileEventScope.onTileGroupEvent(event: TileGroupEvent): Unit = error("all failed")
}

private object BrokenTileDefinition : TileDefinition<BrokenTile> {
    override val tileSchemaClass = BrokenTile::class
    override val tileRenderer = object : TileRenderer<BrokenTile> {
        @Composable
        override fun TileRenderingScope.Render(tileSchema: BrokenTile) = Unit
    }
    override val tileHolderBuilder = object : TileHolderBuilder<BrokenTile, BrokenTileHolder> {
        override fun BuilderScope.build(tileModel: BrokenTile) = BrokenTileHolder(tileModel)
    }
}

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
    fun aNewScreenShowsItsInitialTiles() = testCase {
        val (holder, _) = whenever { screen() }

        then {
            assertIs<State.Initial>(holder.uiState.value)
            assertEquals(listOf("initial"), holder.root.tiles.map { it.id })
            assertEquals(ScreenTileSchema.State.INITIAL, holder.root.state)
        }
    }

    @Test
    fun aLoadedScreenShowsItsTiles() = testCase {
        val (holder, _) = given { screen() }

        val loaded = given {
            ScreenModel(
                tiles = persistentListOf(checkbox("loaded")),
                navigationDrawerTiles = persistentListOf(checkbox("drawer")),
                events = null
            )
        }

        whenever { holder.setState(ScreenBehaviorsHolder.State.Success(loaded)) }

        then {
            assertIs<State.Displaying>(holder.uiState.value)
            assertEquals(listOf("loaded"), holder.root.tiles.map { it.id })
            assertEquals(listOf("drawer"), holder.root.navigationDrawerTiles?.map { it.id })
            assertEquals(ScreenTileSchema.State.DISPLAYING, holder.root.state)
        }
    }

    @Test
    fun aFailureShowsTheFailureTiles() = testCase {
        val (holder, _) = given { screen() }

        val loaded = given {
            ScreenModel(
                tiles = persistentListOf(checkbox("loaded")),
                navigationDrawerTiles = persistentListOf(checkbox("drawer")),
                events = null
            )
        }

        given { holder.setState(ScreenBehaviorsHolder.State.Success(loaded)) }

        whenever { holder.setState(ScreenBehaviorsHolder.State.Failure) }

        then {
            assertIs<State.Failure>(holder.uiState.value)
            assertEquals(listOf("failed"), holder.root.tiles.map { it.id })
            assertEquals(ScreenTileSchema.State.FAILURE, holder.root.state)
        }
    }

    @Test
    fun goingBackToTheInitialStateShowsTheInitialTiles() = testCase {
        val (holder, _) = given { screen() }

        val loaded = given {
            ScreenModel(
                tiles = persistentListOf(checkbox("loaded")),
                navigationDrawerTiles = persistentListOf(checkbox("drawer")),
                events = null
            )
        }

        given {
            holder.setState(ScreenBehaviorsHolder.State.Success(loaded))
            holder.setState(ScreenBehaviorsHolder.State.Failure)
        }

        whenever { holder.setState(ScreenBehaviorsHolder.State.Initial) }

        then {
            assertIs<State.Initial>(holder.uiState.value)
            assertEquals(listOf("initial"), holder.root.tiles.map { it.id })
        }
    }

    @Test
    fun aTileUpdateKeepsTheStateTheScreenIsIn() = testCase {
        val (holder, _) = given { screen() }

        given {
            holder.setState(ScreenBehaviorsHolder.State.Failure)
            holder.send(UIEvent.TileEventHolderUIEvent("failed", CheckboxTileEvents.OnCheckChanged(true)))
            assertIs<State.Failure>(holder.uiState.value)
            assertTrue((holder.find("failed") as CheckboxTileSchema).checked)
        }

        whenever {
            holder.setState(ScreenBehaviorsHolder.State.Success(ScreenModel(persistentListOf(checkbox("loaded")), null, null)))
            holder.send(UIEvent.TileEventHolderUIEvent("loaded", CheckboxTileEvents.OnCheckChanged(true)))
        }

        then {
            assertIs<State.Displaying>(holder.uiState.value)
            assertTrue((holder.find("loaded") as CheckboxTileSchema).checked)
        }
    }

    @Test
    fun localTileAndGroupEventsChangeTheTiles() = testCase {
        val (holder, _) = given { screen(initialTiles = listOf(checkbox("c"), radio("r1", "g", selected = true), radio("r2", "g"))) }

        whenever {
            holder.send(UIEvent.TileEventHolderUIEvent("c", CheckboxTileEvents.OnCheckChanged(true)))
            holder.send(UIEvent.TileGroupEventHolderUIEvent(RadioButtonTileGroupEvents.OnRadioSelected("r2", "g")))
        }

        then {
            assertTrue((holder.find("c") as CheckboxTileSchema).checked)
            assertFalse((holder.find("r1") as RadioButtonTileSchema).selected)
            assertTrue((holder.find("r2") as RadioButtonTileSchema).selected)
        }
    }

    @Test
    fun eventsFromATileRunAndTheObserverSeesTheTileAndEachEvent() = coroutineTestCase {
        val observer = given { RecordingObserver() }
        val (holder, _) = given { screen(observer, initialTiles = listOf(column("group"))) }
        val first = given { addTilesEvent("first", "group", checkbox("a")) }
        val second = given { addTilesEvent("second", "group", checkbox("b")) }

        whenever { holder.send(UIEvent.EventSchemaHolderUIEvent(listOf(first, second), data = null, originTileId = "button")) }

        then {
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
    }

    @Test
    fun anExplicitTriggerIsReportedInsteadOfTheFirstEventTrigger() = coroutineTestCase {
        val observer = given { RecordingObserver() }
        val (holder, _) = given { screen(observer) }

        whenever {
            holder.send(UIEvent.EventSchemaHolderUIEvent(emptyList(), data = null, originTileId = "field", trigger = EventTriggers.onTextChanged()))
        }

        then { assertEquals(listOf("tile home field OnTextChangedEventTrigger"), observer.calls) }
    }

    @Test
    fun withoutAnOriginTileOrATriggerNothingIsReportedButTheEventsStillRun() = coroutineTestCase {
        val observer = given { RecordingObserver() }
        val (holder, _) = given { screen(observer, initialTiles = listOf(column("group"))) }

        whenever {
            holder.send(UIEvent.EventSchemaHolderUIEvent(emptyList(), data = null, originTileId = "field"))
            holder.send(UIEvent.EventSchemaHolderUIEvent(listOf(addTilesEvent("add", "group", checkbox("a"))), data = null))
        }

        then {
            assertEquals(listOf("start home add null", "finish home add"), observer.calls)
            assertEquals(listOf("a"), (holder.find("group") as ColumnTileSchema).tiles.map { it.id })
        }
    }

    @Test
    fun anEventWithNoRunnerIsLoggedAndTheNextEventsStillRun() = coroutineTestCase {
        val observer = given { RecordingObserver() }
        val (holder, logger) = given { screen(observer, initialTiles = listOf(column("group"))) }

        whenever {
            holder.send(UIEvent.EventSchemaHolderUIEvent(listOf(ScriptedEvent("unknown"), addTilesEvent("add", "group", checkbox("a"))), data = null))
        }

        then {
            assertEquals(listOf("start home unknown null", "finish home unknown", "start home add null", "finish home add"), observer.calls)
            assertTrue(logger.errors.single().startsWith("EventRunnerManager: Couldn't find a runner for"), logger.errors.toString())
            assertEquals(listOf("a"), (holder.find("group") as ColumnTileSchema).tiles.map { it.id })
        }
    }

    @Test
    fun aRunnerThatThrowsIsLoggedAndTheNextEventsStillRun() = coroutineTestCase {
        val observer = given { RecordingObserver() }

        val (holder, logger) = given {
            screen(observer, initialTiles = listOf(column("group")), eventDefinitions = listOf(scriptedEvents { throw IllegalStateException("runner failed") }))
        }

        whenever {
            holder.send(UIEvent.EventSchemaHolderUIEvent(listOf(ScriptedEvent("boom"), addTilesEvent("add", "group", checkbox("a"))), data = null))
        }

        then {
            assertEquals(listOf("start home boom null", "finish home boom", "start home add null", "finish home add"), observer.calls)
            assertTrue(logger.errors.single().startsWith("EventManager.runEvent:"), logger.errors.toString())
            assertTrue("runner failed" in logger.errors.single(), logger.errors.toString())
            assertEquals(listOf("a"), (holder.find("group") as ColumnTileSchema).tiles.map { it.id })
        }
    }

    @Test
    fun anErrorInTheStateCodeOfATileIsLoggedAndTheScreenStays() = testCase {
        val screen = given { TestScreen(initialTiles = listOf(BrokenTile("broken")), tileDefinitions = listOf(BrokenTileDefinition)) }

        whenever {
            screen.holder.send(UIEvent.TileEventHolderUIEvent("broken", Touched))
            screen.holder.send(UIEvent.TileGroupEventHolderUIEvent(AllTouched))
        }

        then {
            val (one, all) = screen.logger.errors
            assertTrue(one.startsWith("TilesManager.onTileEvent") && "one failed" in one, one)
            assertTrue(all.startsWith("TilesManager.onTileEvent") && "all failed" in all, all)
            assertEquals(listOf<TileSchema>(BrokenTile("broken")), screen.root.tiles.toList())
        }
    }

    @Test
    fun anEventOfATileThatAlreadyLeftIsNotAnError() = testCase {
        val (holder, logger) = given { screen() }

        whenever { holder.send(UIEvent.TileEventHolderUIEvent("gone", CheckboxTileEvents.OnCheckChanged(true))) }

        then { assertEquals(emptyList(), logger.errors) }
    }

    @Test
    fun broadcastDataReachesTheScreenChannel() = coroutineTestCase {
        val (holder, _) = given { screen() }
        val received = given { async(UnconfinedTestDispatcher(testScheduler)) { holder.screenBroadcastChannel.channel.first() } }

        whenever { holder.broadcastData(Ping) }

        then { assertSame(Ping, received.await()) }
    }

    @Test
    fun theNavigationDataIsTheScreenData() = testCase {
        val (holder, _) = whenever { screen(data = mapOf("id" to "42")) }

        then {
            assertEquals("42", holder.getNavigationData("id"))
            assertEquals(mapOf<String, Any>("id" to "42"), holder.getAllNavigationData())
        }
    }
}
