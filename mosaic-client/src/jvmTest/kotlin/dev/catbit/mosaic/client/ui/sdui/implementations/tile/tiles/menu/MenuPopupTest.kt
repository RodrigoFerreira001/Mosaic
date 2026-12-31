package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.menu

import androidx.compose.foundation.lazy.grid.items
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isPopup
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.menu.MenuTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/**
 * Apart from `MenuTileTest` because Robolectric does not draw the shadow of what is in a popup's window, nor decides
 * which window gets the back key.
 */
@OptIn(ExperimentalTestApi::class)
class MenuPopupTest : PlatformUiTest() {

    private fun menu(shadow: Int = 0, focusable: Boolean? = null) = MenuTileSchema(
        id = TILE,
        events = null,
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        tiles = persistentListOf(),
        items = persistentListOf(MenuTileSchema.MenuItem("a", "Apple")),
        expanded = true,
        focusable = focusable,
        shadowElevation = ElevationSchema.Dp(shadow)
    )

    @Test
    fun theShadowElevationIsTheShadowAroundTheMenu() = tileScreenTest {
        suspend fun TileScreen.dropdown(shadow: Int): PixelMap {
            show(menu(shadow))
            return onNode(isPopup()).captureToImage().toPixelMap()
        }

        val result = whenever { dropdown(0).sameAs(dropdown(12)) }

        then { assertFalse(result) }
    }

    @Test
    fun goingBackReachesOnlyAFocusableMenu() = tileScreenTest {
        suspend fun TileScreen.closes(focusable: Boolean?): Boolean {
            show(menu(focusable = focusable))
            goBack()
            return onAllNodes(isPopup()).fetchSemanticsNodes().isEmpty()
        }

        val results = whenever { listOf(closes(null), closes(true), closes(false)) }

        then { assertEquals(listOf(true, true, false), results) }
    }
}
