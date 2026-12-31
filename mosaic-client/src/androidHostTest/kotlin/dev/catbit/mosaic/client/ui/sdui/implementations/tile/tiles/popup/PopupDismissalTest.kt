package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.popup

import android.os.SystemClock
import android.view.MotionEvent
import android.view.inspector.WindowInspector
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isPopup
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.popup.PopupTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

/** Only on Android, where the system can hand a popup two taps outside it before the frame that removes it. */
@OptIn(ExperimentalTestApi::class)
class PopupDismissalTest : PlatformUiTest() {

    @Test
    fun twoTapsOutsideBeforeTheNextFrameCloseIt() = tileScreenTest {
        given {
            show(
                PopupTileSchema(
                    id = TILE,
                    events = null,
                    style = wrapStyle,
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    tiles = persistentListOf(),
                    popupTiles = persistentListOf(checkbox("content")),
                    expanded = true,
                    alignment = AlignmentSchema.TwoDimensional.BottomStart,
                    offsetX = 0,
                    offsetY = 0,
                    focusable = true,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true
                )
            )
        }

        whenever {
            runOnIdle {
                val window = WindowInspector.getGlobalWindowViews().last()
                repeat(2) {
                    val now = SystemClock.uptimeMillis()
                    val tap = MotionEvent.obtain(now, now, MotionEvent.ACTION_OUTSIDE, 700f, 600f, 0)
                    window.dispatchTouchEvent(tap)
                    tap.recycle()
                }
            }
            waitForIdle()
        }

        then { assertEquals(emptyList(), onAllNodes(isPopup()).fetchSemanticsNodes()) }
    }
}
