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
import dev.catbit.mosaic.client.test.support.fixedStyle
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
import kotlin.test.assertFalse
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
        val determinate = looks(indicator(progress = 0.5f, containerColor = red, indicatorColor = blue))
        val morphing = looks(indicator(containerColor = red, indicatorColor = blue), afterMillis = 700)

        listOf(determinate, morphing).forEach {
            val container = assertNotNull(it.boundsOf(redColor))
            val inner = assertNotNull(it.boundsOf(blueColor))
            assertTrue(container[0] < inner[0] && container[2] > inner[2], "the indicator is inside the container: $container $inner")
        }
    }

    @Test
    fun withoutColorsBothFormsUseTheTheme() = tileScreenTest {
        listOf(looks(indicator(progress = 0.5f)), looks(indicator(), afterMillis = 700)).forEach {
            assertNotNull(it.boundsOf(themeColor { primaryContainer }))
            assertNotNull(it.boundsOf(themeColor { onPrimaryContainer }))
        }
    }

    @Test
    fun containerShapeCutsTheContainerInBothFormsAndDefaultsToACircle() = tileScreenTest {
        suspend fun corners(progress: Float?, shape: ShapeSchema?) =
            looks(indicator(progress = progress, containerColor = red, indicatorColor = blue, containerShape = shape), afterMillis = 700).at(0, 0) == redColor

        listOf(0.5f, null).forEach { progress ->
            assertTrue(corners(progress, ShapeSchema.Rectangle))
            assertFalse(corners(progress, ShapeSchema.Circle))
            assertFalse(corners(progress, null))
        }
    }

    @Test
    fun progressMakesItDeterminateAndUpdateTilesMovesIt() = tileScreenTest {
        mainClock.autoAdvance = false
        show(indicator())
        node().assertRangeInfoEquals(ProgressBarRangeInfo.Indeterminate)
        mainClock.autoAdvance = true

        show(indicator(progress = 0.25f))
        node().assertRangeInfoEquals(ProgressBarRangeInfo(0.25f, 0f..1f))

        update("progress" to 0.75f)
        node().assertRangeInfoEquals(ProgressBarRangeInfo(0.75f, 0f..1f))
    }

    @Test
    fun itsEventsNeverFire() = tileScreenTest {
        show(indicator(progress = 0.5f))

        node().assert(isNotInteractive).performTouchInput { click() }
        waitForIdle()

        assertEquals(emptyList(), harness.ran)
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { indicator(progress = 0.5f, visibility = it) }
    }
}
