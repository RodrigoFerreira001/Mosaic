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
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

@OptIn(ExperimentalTestApi::class)
class NarrowDialogJvmTest {

    @Test
    fun aNarrowWindowIsFilledOrLeftWithAMargin() = runSkikoComposeUiTest(size = Size(390f, 844f)) {
        testCase(TileScreen(this, 1f)) {
            val inside = given { block("inside", 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fixed(20))) }

            forEachCase(mapOf(false to 390, true to 320)) { (platformWidth, expected) ->
                given { show(square("behind")) }

                whenever { run(DisplayDialogEventSchema("open", EventTriggers.onClick(), null, "o", persistentListOf(inside), true, platformWidth)) }

                then { assertEquals(expected, node("inside").fetchSemanticsNode().size.width + 48) }
            }
        }
    }
}
