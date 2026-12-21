package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayDisplayCallbackHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKey
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKind
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class OverlayDisplayCallbackHolderTest : PlatformUiTest() {

    private val holder = OverlayDisplayCallbackHolder()
    private val fired = mutableListOf<String>()

    private fun key(kind: OverlayKind, id: String = "x") = OverlayKey(kind, id)

    private fun register(kind: OverlayKind, id: String = "x") = holder.register(key(kind, id)) { fired += "${kind.name}:$id" }

    @Test
    fun firingOneKindRunsOnlyItsOwnCallbackWhenTheIdIsShared() = runComposeUiTest {
        OverlayKind.entries.forEach { register(it) }

        holder.fire(key(OverlayKind.MODAL_BOTTOM_SHEET))
        waitForIdle()

        assertEquals(listOf("MODAL_BOTTOM_SHEET:x"), fired)
    }

    @Test
    fun cancellingOneKindLeavesTheOthersWithTheSameIdArmed() = runComposeUiTest {
        OverlayKind.entries.forEach { register(it) }

        holder.cancel(key(OverlayKind.DIALOG))
        OverlayKind.entries.forEach { holder.fire(key(it)) }
        waitForIdle()

        assertEquals(listOf("BOTTOM_SHEET:x", "MODAL_BOTTOM_SHEET:x"), fired.sorted())
    }

    @Test
    fun aCallbackRunsAtMostOnce() = runComposeUiTest {
        register(OverlayKind.DIALOG)

        holder.fire(key(OverlayKind.DIALOG))
        holder.fire(key(OverlayKind.DIALOG))
        waitForIdle()

        assertEquals(listOf("DIALOG:x"), fired)
    }

    @Test
    fun aCancelledCallbackNeverRuns() = runComposeUiTest {
        register(OverlayKind.BOTTOM_SHEET)

        holder.cancel(key(OverlayKind.BOTTOM_SHEET))
        holder.fire(key(OverlayKind.BOTTOM_SHEET))
        waitForIdle()

        assertEquals(emptyList(), fired)
    }

    @Test
    fun firingOrCancellingSomethingNeverRegisteredIsHarmless() = runComposeUiTest {
        holder.fire(key(OverlayKind.DIALOG, "ghost"))
        holder.cancel(key(OverlayKind.DIALOG, "ghost"))
        waitForIdle()

        assertEquals(emptyList(), fired)
    }

    @Test
    fun registeringAgainReplacesTheCallbackOfThatKindAndId() = runComposeUiTest {
        holder.register(key(OverlayKind.DIALOG)) { fired += "old" }
        holder.register(key(OverlayKind.DIALOG)) { fired += "new" }

        holder.fire(key(OverlayKind.DIALOG))
        waitForIdle()

        assertEquals(listOf("new"), fired)
    }
}
