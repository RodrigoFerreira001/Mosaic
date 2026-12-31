package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.divider

import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.click
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.isNotInteractive
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MarginSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.divider.HorizontalDividerTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class HorizontalDividerTileTest : PlatformUiTest() {

    private fun divider(
        thickness: Int? = null,
        color: ColorSchema? = null,
        style: StyleSchema = wrapStyle,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = HorizontalDividerTileSchema(TILE, persistentListOf(listener("click", EventTriggers.onClick()), listener("long", EventTriggers.onLongPress())), style, null, visibility, thickness, color)

    private suspend fun TileScreen.inParent(divider: HorizontalDividerTileSchema): PixelMap {
        show(column("parent", divider).copy(style = fixedStyle(width = 100)))
        return pixels("parent")
    }

    @Test
    fun byDefaultItIsOneDpOfTheThemesDividerColorAsWideAsItsParent() = tileScreenTest {
        val result = whenever { inParent(divider()).boundsOf(themeColor { outlineVariant }) }

        then { assertEquals(listOf(0, 0, 99, 0), result) }
    }

    @Test
    fun thicknessAndColorPaintThatBand() = tileScreenTest {
        val result = whenever { inParent(divider(thickness = 4, color = ColorSchema.Hex("#FF0000"))).boundsOf(redColor) }

        then { assertEquals(listOf(0, 0, 99, 3), result) }
    }

    @Test
    fun aThicknessOfZeroDrawsNoLine() = tileScreenTest {
        val marked = given {
            divider(thickness = 0, color = ColorSchema.Hex("#FF0000"), style = fixedStyle(width = 100).copy(margin = MarginSchema(4, 4, 4, 4)))
        }

        val drawn = whenever { inParent(marked) }

        then { assertEquals(null, drawn.boundsOf(redColor)) }
    }

    @Test
    fun aMarginInTheStyleInsetsTheLine() = tileScreenTest {
        val inset = given {
            divider(thickness = 2, color = ColorSchema.Hex("#FF0000"), style = wrapStyle.copy(margin = MarginSchema(top = 0, end = 10, bottom = 0, start = 10)))
        }

        val drawn = whenever { inParent(inset) }

        then { assertEquals(listOf(10, 0, 89, 1), drawn.boundsOf(redColor)) }
    }

    @Test
    fun itsEventsNeverFire() = tileScreenTest {
        given {
            show(divider(thickness = 40))
            node().assert(isNotInteractive)
        }

        whenever { node().performTouchInput { click() }.performTouchInput { longClick() } }

        then { assertEquals(emptyList(), harness.ran) }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { divider(thickness = 4, visibility = it, style = fixedStyle(width = 40, height = 20)) }
    }
}
