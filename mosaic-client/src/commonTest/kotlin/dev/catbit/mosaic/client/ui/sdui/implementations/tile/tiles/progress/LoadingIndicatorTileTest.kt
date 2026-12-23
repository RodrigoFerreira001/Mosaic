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
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.progress.LoadingIndicatorTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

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
        assertNotNull(looks(indicator(progress = 0.5f, color = red)).boundsOf(redColor))
        assertNotNull(looks(indicator(color = red), afterMillis = 700).boundsOf(redColor))
        assertNotNull(looks(indicator(progress = 0.5f)).boundsOf(themeColor { primary }))
        assertNotNull(looks(indicator(), afterMillis = 700).boundsOf(themeColor { primary }))
    }

    @Test
    fun progressChangesTheShapeAndWithoutItTheShapeKeepsMorphing() = tileScreenTest {
        assertFalse(looks(indicator(progress = 0f, color = red)).sameAs(looks(indicator(progress = 1f, color = red))))
        assertFalse(looks(indicator(color = red), afterMillis = 300).sameAs(looks(indicator(color = red), afterMillis = 1000)))
        assertTrue(looks(indicator(progress = 0.5f, color = red), afterMillis = 300).sameAs(looks(indicator(progress = 0.5f, color = red), afterMillis = 1000)))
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
