package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.progress

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertRangeInfoEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.colorsAmong
import dev.catbit.mosaic.client.test.support.TILE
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
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LoadingIndicatorTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class LoadingIndicatorTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    private fun indicator(
        progress: Float? = null,
        color: ColorSchema? = null,
        style: StyleSchema = fixedStyle(80, 80),
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = LoadingIndicatorTileSchema(TILE, persistentListOf(listener("click", EventTriggers.onClick())), style, null, visibility, progress, color)

    @Test
    fun colorPaintsBothFormsAndDefaultsToTheTheme() = tileScreenTest {
        val primary = given { themeColor { primary } }

        forEachCase(mapOf(0.5f to null, null to 700L)) { (progress, afterMillis) ->
            val (colored, default) = whenever { listOf(red, null).map { looks(indicator(progress = progress, color = it), afterMillis) } }

            then {
                assertEquals(setOf(redColor), colored.colorsAmong(setOf(redColor, primary)))
                assertEquals(setOf(primary), default.colorsAmong(setOf(redColor, primary)))
            }
        }
    }

    @Test
    fun progressChangesTheShapeAndWithoutItTheShapeKeepsMorphing() = tileScreenTest {
        val results = whenever {
            listOf(
                looks(indicator(progress = 0f, color = red)).sameAs(looks(indicator(progress = 1f, color = red))),
                looks(indicator(color = red), afterMillis = 300).sameAs(looks(indicator(color = red), afterMillis = 1000)),
                looks(indicator(progress = 0.5f, color = red), afterMillis = 300).sameAs(looks(indicator(progress = 0.5f, color = red), afterMillis = 1000))
            )
        }

        then { assertEquals(listOf(false, false, true), results) }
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
