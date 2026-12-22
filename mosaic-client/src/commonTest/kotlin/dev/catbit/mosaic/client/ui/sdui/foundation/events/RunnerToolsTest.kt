package dev.catbit.mosaic.client.ui.sdui.foundation.events

import dev.catbit.mosaic.client.test.support.ScriptedEvent
import dev.catbit.mosaic.client.test.support.TestScreen
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.scriptedEvents
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.Event
import dev.catbit.mosaic.client.ui.sdui.foundation.system_broadcast.SystemBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.system_broadcast.SystemBroadcastData
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema.StackableOverlay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.koin.dsl.module
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class RunnerToolsTest {

    private val done = mutableListOf<String>()

    @BeforeTest
    fun useATestMainDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun restoreTheMainDispatcher() {
        Dispatchers.resetMain()
    }

    private fun screenRunning(
        clock: MosaicEventClock? = null,
        script: suspend EventRunningScope.(ScriptedEvent) -> Unit
    ) = TestScreen(
        initialTiles = listOf(checkbox("first"), column("group", checkbox("inside"))),
        eventDefinitions = listOf(scriptedEvents(script = script)),
        additionalModule = module { if (clock != null) single<MosaicEventClock> { clock } }
    ).also { it.holder.onEvent(Event.OnUIEvent(UIEvent.EventSchemaHolderUIEvent(listOf(ScriptedEvent("run")), null))) }

    @Test
    fun tilesAreAddedAtTheEndUnlessAPositionIsGiven() {
        val screen = screenRunning {
            tilesEditor.addTile(checkbox("a"))
            tilesEditor.addTiles(listOf(checkbox("b"), checkbox("c")))
            tilesEditor.addTile(checkbox("d"), "group")
            tilesEditor.addTiles(listOf(checkbox("e"), checkbox("f")), "group")
        }

        assertEquals(listOf("first", "group", "a", "b", "c"), screen.root.tiles.map { it.id })
        assertEquals(listOf("inside", "d", "e", "f"), screen.childIds("group"))
    }

    @Test
    fun overlaysOpenWithTheDefaultAppearanceUnlessOneIsGiven() {
        val screen = screenRunning {
            tilesOverlaysEditor.addBottomSheet("sheet", isCancellable = true, fill = false, allowsPartialExpansion = true, tileSchemas = listOf(checkbox("s")))
            tilesOverlaysEditor.addModalBottomSheet("modal", isCancellable = false, fill = true, allowsPartialExpansion = false, tileSchemas = listOf(checkbox("m")))
            tilesOverlaysEditor.addDialog("dialog", isCancellable = true, usePlatformDefaultWidth = false, tileSchemas = listOf(checkbox("d")))
        }

        val (sheet, modal, dialog) = screen.root.stackableOverlays.map { it.overlay }
        assertNull(assertIs<StackableOverlay.BottomSheet>(sheet).appearance)
        assertNull(assertIs<StackableOverlay.ModalBottomSheet>(modal).appearance)
        assertNull(assertIs<StackableOverlay.Dialog>(dialog).appearance)
        assertEquals(listOf("sheet", "modal", "dialog"), screen.root.stackableOverlays.map { it.id })
    }

    @Test
    fun withoutABoundClockTheEventWaitsInCoroutineTime() = runTest {
        screenRunning {
            eventClock().delay(5.seconds)
            done += "waited"
        }

        advanceTimeBy(5.seconds - 1.milliseconds)
        assertEquals(emptyList(), done)
        advanceTimeBy(2.milliseconds)
        assertEquals(listOf("waited"), done)
    }

    @Test
    fun aBoundClockDecidesHowTheEventWaits() {
        val asked = mutableListOf<Duration>()

        screenRunning(clock = { asked += it }) {
            eventClock().delay(5.seconds)
            done += "waited"
        }

        assertEquals(listOf(5.seconds), asked)
        assertEquals(listOf("waited"), done)
    }

    @Test
    fun aSystemBroadcastReachesEveryListenerWithItsIdAndData() = runTest {
        val channel = TestScreen().koin.get<SystemBroadcastChannel>()
        val received = async(UnconfinedTestDispatcher(testScheduler)) { channel.channel.first() }

        channel.broadcast("push", mapOf("title" to "Hi"))

        assertEquals(SystemBroadcastData("push", mapOf("title" to "Hi")), received.await())
    }
}
