package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.tooltip

import android.view.WindowManager
import android.view.inspector.WindowInspector
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performMouseInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.tooltip.TooltipTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

/** Only on Android, where the popup of a tooltip is a window that takes the input or lets it through. */
@OptIn(ExperimentalTestApi::class)
class TooltipWindowTest : PlatformUiTest() {

    @Test
    fun onlyAFocusableOneTakesTheInputFromTheScreen() = tileScreenTest {
        val table = given { listOf(Triple(null, null, false), Triple(true, null, true), Triple(null, true, false)) }

        forEachCase(table) { (focusable, hasAction, takesTheInput) ->
            given {
                show(
                    TooltipTileSchema(
                        id = TILE, events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
                        tiles = persistentListOf(checkbox("anchor")), text = "Hint", position = TooltipTileSchema.Position.BELOW, spacing = null,
                        showCaret = false, maxWidth = null, shape = null, contentColor = null, containerColor = null, focusable = focusable, hasAction = hasAction
                    )
                )
            }

            whenever {
                node("anchor").performMouseInput { moveTo(center) }
                mainClock.advanceTimeBy(1_000)
                waitForIdle()
            }

            then {
                assertEquals(2, WindowInspector.getGlobalWindowViews().size, "the screen and the tooltip")
                val window = WindowInspector.getGlobalWindowViews().last().layoutParams as WindowManager.LayoutParams
                assertEquals(takesTheInput, window.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE == 0, "an action matters only to assistive technology")
            }
        }
    }
}
