package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.tooltip

import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.tooltip.TooltipTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Apart from `TooltipTileTest` because Robolectric neither draws the shadow and the caret outside a popup's window nor decides which window gets a tap. */
@OptIn(ExperimentalTestApi::class)
class TooltipPopupTest : PlatformUiTest() {

    private fun tooltip(shadow: Int? = null, focusable: Boolean? = null, hasAction: Boolean? = null) = TooltipTileSchema(
        id = TILE, events = null, style = wrapStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        tiles = persistentListOf(checkbox("anchor")), text = "Hint", position = TooltipTileSchema.Position.BELOW, spacing = null, showCaret = false,
        maxWidth = null, shape = null, contentColor = null, containerColor = null,
        shadowElevation = shadow?.let { ElevationSchema.Dp(it) }, focusable = focusable, hasAction = hasAction
    )

    private suspend fun TileScreen.hover(tile: TooltipTileSchema) {
        show(column("root", checkbox("other"), tile))
        node("anchor").performMouseInput { moveTo(center) }
        mainClock.advanceTimeBy(1_000)
        waitForIdle()
    }

    @Test
    fun theShadowElevationIsTheShadowAroundIt() = tileScreenTest {
        suspend fun TileScreen.surface(shadow: Int?): PixelMap {
            hover(tooltip(shadow))
            return onNode(isPopup()).captureToImage().toPixelMap()
        }

        val results = whenever { listOf(surface(0).sameAs(surface(null)), surface(0).sameAs(surface(12))) }

        then { assertEquals(listOf(true, false), results) }
    }

    @Test
    fun theCaretIsDrawnOnlyWhenAsked() = tileScreenTest {
        suspend fun TileScreen.height(caret: Boolean): Int {
            hover(tooltip().copy(containerColor = ColorSchema.Hex("#FF0000"), spacing = 20, showCaret = caret))
            return assertNotNull(onNode(isPopup()).captureToImage().toPixelMap().boundsOf(redColor)).let { it[3] - it[1] }
        }

        val result = whenever { height(caret = true) > height(caret = false) }

        then { assertTrue(result) }
    }

    @Test
    fun aTapReachesWhatIsAroundItEvenWhenFocusable() = tileScreenTest {
        forEachCase(listOf(null to null, true to null, null to true)) { (focusable, hasAction) ->
            whenever {
                hover(tooltip(focusable = focusable, hasAction = hasAction))
                node("other").performTouchInput { click() }
                waitForIdle()
            }

            then { node("other").assertIsOn() }
        }
    }
}
