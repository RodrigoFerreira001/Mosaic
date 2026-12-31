package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.colorsAmong
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
        forEachCase(mapOf(0f to 0..0, 0.25f to 48..52, 0.75f to 148..152)) { (progress, expected) ->
            val map = whenever { looks(indicator(progress = progress, color = red, strokeCap = StrokeCapSchema.BUTT)) }

            then {
                val filled = (0 until map.width - 12).count { x -> map.at(x, 6) == redColor }
                assertTrue(filled in expected, "$filled")
            }
        }
    }

    @Test
    fun colorAndTrackColorPaintBothForms() = tileScreenTest {
        val determinate = given { looks(indicator(progress = 0.5f, color = red, trackColor = blue)) }

        val sweeping = whenever { looks(indicator(color = red, trackColor = blue), afterMillis = 700) }

        then {
            listOf(determinate, sweeping).forEachIndexed { form, shown ->
                assertEquals(setOf(redColor, blueColor), shown.colorsAmong(setOf(redColor, blueColor, themeColor { primary }, themeColor { secondaryContainer })), "form $form")
            }
        }
    }

    @Test
    fun withoutColorsBothFormsUseTheTheme() = tileScreenTest {
        val theme = given { setOf(themeColor { primary }, themeColor { secondaryContainer }) }

        forEachCase(mapOf(0.5f to null, null to 700L)) { (progress, afterMillis) ->
            val drawn = whenever { looks(indicator(progress = progress), afterMillis) }

            then { assertEquals(theme, drawn.colorsAmong(theme)) }
        }
    }

    @Test
    fun strokeCapDrawsTheEndsAndItsDefaultIsRoundInBothForms() = tileScreenTest(density = 4f) {
        suspend fun TileScreen.ends(cap: StrokeCapSchema?) = looks(indicator(progress = 0.5f, color = red, strokeCap = cap))

        suspend fun TileScreen.sweeping(cap: StrokeCapSchema?) = looks(indicator(color = red, strokeCap = cap), afterMillis = 700)

        val butt = given { ends(StrokeCapSchema.BUTT) }
        val round = given { ends(StrokeCapSchema.ROUND) }

        val square = whenever { ends(StrokeCapSchema.SQUARE) }

        then {
            assertFalse(butt.sameAs(round))
            assertFalse(round.sameAs(square))
            assertFalse(butt.sameAs(square))
            assertTrue(round.sameAs(ends(null)))
            assertFalse(sweeping(StrokeCapSchema.BUTT).sameAs(sweeping(StrokeCapSchema.ROUND)))
            assertTrue(sweeping(null).sameAs(sweeping(StrokeCapSchema.ROUND)))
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
