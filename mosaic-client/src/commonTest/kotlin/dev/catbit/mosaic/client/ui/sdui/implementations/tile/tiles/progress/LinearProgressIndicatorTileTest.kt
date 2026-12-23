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
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StrokeCapSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LinearProgressIndicatorTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class LinearProgressIndicatorTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    private fun indicator(
        progress: Float? = null,
        color: ColorSchema? = null,
        trackColor: ColorSchema? = null,
        strokeCap: StrokeCapSchema? = null,
        style: StyleSchema = fixedStyle(200, 12),
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = LinearProgressIndicatorTileSchema(TILE, persistentListOf(listener("click", EventTriggers.onClick())), style, null, visibility, progress, color, trackColor, strokeCap)

    @Test
    fun progressIsTheFilledFraction() = tileScreenTest {
        suspend fun filled(progress: Float) = looks(indicator(progress = progress, color = red, strokeCap = StrokeCapSchema.BUTT)).let { map ->
            (0 until map.width / 2).count { x -> map.at(x, 6) == redColor } + (map.width / 2 until map.width - 12).count { x -> map.at(x, 6) == redColor }
        }

        assertEquals(0, filled(0f))
        assertTrue(filled(0.25f) in 48..52, "${filled(0.25f)}")
        assertTrue(filled(0.75f) in 148..152, "${filled(0.75f)}")
    }

    @Test
    fun colorAndTrackColorPaintBothForms() = tileScreenTest {
        val determinate = looks(indicator(progress = 0.5f, color = red, trackColor = blue))
        val sweeping = looks(indicator(color = red, trackColor = blue), afterMillis = 700)

        listOf(determinate, sweeping).forEach {
            assertNotNull(it.boundsOf(redColor))
            assertNotNull(it.boundsOf(blueColor))
        }
    }

    @Test
    fun withoutColorsBothFormsUseTheTheme() = tileScreenTest {
        listOf(looks(indicator(progress = 0.5f)), looks(indicator(), afterMillis = 700)).forEach {
            assertNotNull(it.boundsOf(themeColor { primary }))
            assertNotNull(it.boundsOf(themeColor { secondaryContainer }))
        }
    }

    @Test
    fun strokeCapDrawsTheEndsAndItsDefaultIsRoundInBothForms() = tileScreenTest(density = 4f) {
        suspend fun ends(cap: StrokeCapSchema?) = looks(indicator(progress = 0.5f, color = red, strokeCap = cap))
        val butt = ends(StrokeCapSchema.BUTT)
        val round = ends(StrokeCapSchema.ROUND)
        val square = ends(StrokeCapSchema.SQUARE)

        assertFalse(butt.sameAs(round))
        assertFalse(round.sameAs(square))
        assertFalse(butt.sameAs(square))
        assertTrue(round.sameAs(ends(null)))

        suspend fun sweeping(cap: StrokeCapSchema?) = looks(indicator(color = red, strokeCap = cap), afterMillis = 700)
        assertFalse(sweeping(StrokeCapSchema.BUTT).sameAs(sweeping(StrokeCapSchema.ROUND)))
        assertTrue(sweeping(null).sameAs(sweeping(StrokeCapSchema.ROUND)))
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
