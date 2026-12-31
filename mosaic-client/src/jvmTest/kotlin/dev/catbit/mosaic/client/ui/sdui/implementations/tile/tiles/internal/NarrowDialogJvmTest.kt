package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.block
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.sized
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.square
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog.DisplayDialogEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

@OptIn(ExperimentalTestApi::class)
class NarrowDialogJvmTest {

    @Test
    fun aNarrowWindowIsFilledOrLeftWithAMargin() = runSkikoComposeUiTest(size = Size(390f, 844f)) {
        val screen = TileScreen(this, 1f)
        suspend fun width(platformWidth: Boolean): Int {
            screen.show(square("behind"))
            screen.run(DisplayDialogEventSchema("open", EventTriggers.onClick(), null, "o", persistentListOf(block("inside", 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fixed(20)))), true, platformWidth))
            return screen.node("inside").fetchSemanticsNode().size.width + 48
        }
        assertEquals(listOf(390, 320), listOf(width(false), width(true)))
    }
}
