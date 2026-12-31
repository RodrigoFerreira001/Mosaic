package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress

import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.ui.graphics.StrokeCap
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
import dev.catbit.mosaic.client.test.support.boundsOf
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
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.CircularProgressIndicatorTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class CircularProgressIndicatorTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    private fun indicator(
        progress: Float? = null,
        color: ColorSchema? = null,
        trackColor: ColorSchema? = null,
        strokeWidth: Int? = null,
        strokeCap: StrokeCapSchema? = null,
        style: StyleSchema = fixedStyle(80, 80),
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = CircularProgressIndicatorTileSchema(TILE, persistentListOf(listener("click", EventTriggers.onClick())), style, null, visibility, progress, color, trackColor, strokeWidth, strokeCap)

    @Test
    fun colorAndTrackColorPaintBothForms() = tileScreenTest {
        val determinate = given { looks(indicator(progress = 0.5f, color = red, trackColor = blue)) }

        val spinning = whenever { looks(indicator(color = red, trackColor = blue), afterMillis = 700) }

        then {
            listOf(determinate, spinning).forEachIndexed { form, shown ->
                assertEquals(setOf(redColor, blueColor), shown.colorsAmong(setOf(redColor, blueColor, themeColor { primary }, themeColor { secondaryContainer })), "form $form")
            }
        }
    }

    @Test
    fun withoutColorsItUsesTheThemeAndOnlyTheDeterminateFormHasAVisibleTrack() = tileScreenTest {
        val determinate = given { looks(indicator(progress = 0.5f)) }

        val spinning = whenever { looks(indicator(), afterMillis = 700) }

        then {
            assertNotNull(determinate.boundsOf(themeColor { primary }))
            assertNotNull(determinate.boundsOf(themeColor { secondaryContainer }))
            assertNotNull(spinning.boundsOf(themeColor { primary }))
            assertNull(spinning.boundsOf(themeColor { secondaryContainer }))
        }
    }

    @Test
    fun strokeWidthIsTheThicknessOfTheRingInBothForms() = tileScreenTest {
        val widths = given { listOf(ProgressIndicatorDefaults.CircularStrokeWidth.value.toInt(), null, 12) }

        case("the determinate form") {
            val (default, omitted, thick) = whenever {
                widths.map { width ->
                    looks(indicator(progress = 1f, color = red, strokeWidth = width)).let { map -> (0 until 40).count { x -> map.at(x, 40) == redColor } }
                }
            }

            then {
                assertTrue(thick in 11..12, "$thick")
                assertEquals(default, omitted)
                assertTrue(omitted < thick)
            }
        }

        case("the indeterminate form") {
            val (default, omitted, thick) = whenever { widths.map { looks(indicator(color = red, strokeWidth = it), afterMillis = 700) } }

            then {
                assertTrue(default.sameAs(omitted))
                assertFalse(thick.sameAs(omitted))
            }
        }
    }

    @Test
    fun strokeCapDrawsTheEndsAndItsDefaultIsRoundInTheDeterminateForm() = tileScreenTest(density = 4f) {
        suspend fun TileScreen.ends(cap: StrokeCapSchema?) = looks(indicator(progress = 0.5f, color = red, strokeCap = cap, strokeWidth = 12))

        val butt = given { ends(StrokeCapSchema.BUTT) }
        val round = given { ends(StrokeCapSchema.ROUND) }

        val square = whenever { ends(StrokeCapSchema.SQUARE) }

        then {
            assertFalse(butt.sameAs(round))
            assertFalse(round.sameAs(square))
            assertFalse(butt.sameAs(square))
            assertTrue(round.sameAs(ends(null)))
        }
    }

    @Test
    fun strokeCapAppliesToTheIndeterminateFormToo() = tileScreenTest(density = 4f) {
        suspend fun TileScreen.ends(cap: StrokeCapSchema?) = looks(indicator(color = red, strokeCap = cap, strokeWidth = 12), afterMillis = 700)

        val square = whenever { ends(StrokeCapSchema.SQUARE) }

        then {
            assertFalse(square.sameAs(ends(StrokeCapSchema.BUTT)))
            assertFalse(square.sameAs(ends(StrokeCapSchema.ROUND)))
            assertTrue(ends(null).sameAs(ends(ProgressIndicatorDefaults.CircularIndeterminateStrokeCap.asSchema())))
        }
    }

    private fun StrokeCap.asSchema() = when (this) {
        StrokeCap.Butt -> StrokeCapSchema.BUTT
        StrokeCap.Round -> StrokeCapSchema.ROUND
        else -> StrokeCapSchema.SQUARE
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
