package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.popup

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isPopup
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.tapOutsidePopup
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.events.popup.TogglePopupEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.popup.PopupTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Apart from `PopupTileTest` because Robolectric does not decide which window gets the back key, nor passes on a tap outside. */
@OptIn(ExperimentalTestApi::class)
class PopupFocusTest : PlatformUiTest() {

    private fun popup(focusable: Boolean) = PopupTileSchema(
        id = TILE,
        events = null,
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        tiles = persistentListOf(checkbox("anchor", events = listOf(TogglePopupEventSchema("open", EventTriggers.onCheckChanged(), null, TILE)))),
        popupTiles = persistentListOf(checkbox("content")),
        expanded = true,
        alignment = AlignmentSchema.TwoDimensional.BottomStart,
        offsetX = 0,
        offsetY = 100,
        focusable = focusable,
        dismissOnBackPress = true,
        dismissOnClickOutside = true
    )

    private fun TileScreen.isOpen() = onAllNodes(isPopup()).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun goingBackReachesOnlyAFocusableOne() = tileScreenTest {
        given {
            show(popup(focusable = false))
            goBack()
            assertTrue(isOpen())
            show(popup(focusable = true))
        }

        whenever { goBack() }

        then { assertFalse(isOpen()) }
    }

    @Test
    fun aTapOnTheAnchorClosesAFocusableOneAndReopensOneThatIsNot() = tileScreenTest {
        suspend fun TileScreen.tapTheAnchorOf(popup: PopupTileSchema) {
            show(popup)
            tapOutsidePopup(node("anchor").fetchSemanticsNode().boundsInRoot.center)
        }

        given {
            tapTheAnchorOf(popup(focusable = true))
            assertFalse(isOpen())
            node("anchor").assertIsOff()
        }

        whenever { tapTheAnchorOf(popup(focusable = false)) }

        then {
            assertTrue(isOpen())
            node("anchor").assertIsOn()
        }
    }
}
