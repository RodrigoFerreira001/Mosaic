package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.colorsAmong
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.isNotInteractive
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.ContainedLoadingIndicatorTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ContainedLoadingIndicatorTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    private fun indicator(
        progress: Float? = null,
        containerColor: ColorSchema? = null,
        indicatorColor: ColorSchema? = null,
        containerShape: ShapeSchema? = null,
        style: StyleSchema = fixedStyle(80, 80),
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = ContainedLoadingIndicatorTileSchema(TILE, persistentListOf(listener("click", EventTriggers.onClick())), style, null, visibility, progress, containerColor, indicatorColor, containerShape)

    @Test
    fun containerColorAndIndicatorColorPaintBothForms() = tileScreenTest {
        forEachCase(mapOf(0.5f to null, null to 700L)) { (progress, afterMillis) ->
            val drawn = whenever { looks(indicator(progress = progress, containerColor = red, indicatorColor = blue), afterMillis) }

            then {
                val container = assertNotNull(drawn.boundsOf(redColor))
                val inner = assertNotNull(drawn.boundsOf(blueColor))
                assertTrue(container[0] < inner[0] && container[2] > inner[2], "the indicator is inside the container: $container $inner")
            }
        }
    }

    @Test
    fun withoutColorsBothFormsUseTheTheme() = tileScreenTest {
        val theme = given { setOf(themeColor { primaryContainer }, themeColor { onPrimaryContainer }) }

        forEachCase(mapOf(0.5f to null, null to 700L)) { (progress, afterMillis) ->
            val drawn = whenever { looks(indicator(progress = progress), afterMillis) }

            then { assertEquals(theme, drawn.colorsAmong(theme)) }
        }
    }

    @Test
    fun containerShapeCutsTheContainerInBothFormsAndDefaultsToACircle() = tileScreenTest {
        forEachCase(listOf(0.5f, null)) { progress ->
            val reachesTheCorner = whenever {
                listOf(ShapeSchema.Rectangle, ShapeSchema.Circle, null).map {
                    looks(indicator(progress = progress, containerColor = red, indicatorColor = blue, containerShape = it), afterMillis = 700).at(0, 0) == redColor
                }
            }

            then { assertEquals(listOf(true, false, false), reachesTheCorner) }
        }
    }

    @Test
    fun withoutProgressItIsIndeterminate() = tileScreenTest {
        whenever {
            mainClock.autoAdvance = false
            show(indicator())
        }

        then { node().assertRangeInfoEquals(ProgressBarRangeInfo.Indeterminate) }
    }

    @Test
    fun theProgressIsAnnouncedAndFollowsAnUpdate() = tileScreenTest {
        given {
            show(indicator(progress = 0.25f))
            node().assertRangeInfoEquals(ProgressBarRangeInfo(0.25f, 0f..1f))
        }

        whenever { update("progress" to 0.75f) }

        then { node().assertRangeInfoEquals(ProgressBarRangeInfo(0.75f, 0f..1f)) }
    }

    @Test
    fun itsEventsNeverFire() = tileScreenTest {
        given { show(indicator(progress = 0.5f)) }

        whenever {
            node().assert(isNotInteractive).performTouchInput { click() }
            waitForIdle()
        }

        then { assertEquals(emptyList(), harness.ran) }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { indicator(progress = 0.5f, visibility = it) }
    }
}
