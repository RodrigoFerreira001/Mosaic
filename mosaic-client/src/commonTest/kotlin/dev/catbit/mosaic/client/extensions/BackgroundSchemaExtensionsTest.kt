package dev.catbit.mosaic.client.extensions

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.Density
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.test.support.composing
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema.HorizontalGradient
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema.LinearGradient
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema.RadialGradient
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema.SweepGradient
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema.VerticalGradient
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.OffsetSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TileModeSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class BackgroundSchemaExtensionsTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")

    private val spread = persistentListOf(ColorStopSchema(red), ColorStopSchema(blue), ColorStopSchema(red))
    private val spreadColors = listOf(Color.Red, Color.Blue, Color.Red)

    private val placed = persistentListOf(ColorStopSchema(red, 0.2f), ColorStopSchema(blue), ColorStopSchema(red, 0.9f))
    private val placedStops = arrayOf(0.2f to Color.Red, 0.5f to Color.Blue, 0.9f to Color.Red)

    private val infinity = Float.POSITIVE_INFINITY

    /** The brush of [background] on a screen of 2 pixels per dp. */
    private fun ComposeUiTest.brushOf(background: BackgroundSchema): Brush = composing {
        val brushes = mutableListOf<Brush>()
        CompositionLocalProvider(LocalDensity provides Density(2f)) { brushes += background.toBrush() }
        brushes.single()
    }

    private fun isTheBrush(background: BackgroundSchema, expected: Brush) = composeTestCase {
        val brush = whenever { brushOf(background) }

        then { assertEquals(expected, brush) }
    }

    @Test
    fun aSolidColor() = isTheBrush(BackgroundSchema.SolidColor(red), SolidColor(Color.Red))

    @Test
    fun aLinearGradientGoesFromCornerToCornerWhenNothingIsTold() =
        isTheBrush(LinearGradient(spread), Brush.linearGradient(spreadColors, Offset.Zero, Offset.Infinite))

    @Test
    fun aLinearGradientWithItsOwnStopsAndEnds() = isTheBrush(
        LinearGradient(placed, start = OffsetSchema(1, 2), end = OffsetSchema(30, null), tileMode = TileModeSchema.MIRROR),
        Brush.linearGradient(*placedStops, start = Offset(2f, 4f), end = Offset(60f, infinity), tileMode = TileMode.Mirror)
    )

    @Test
    fun aHorizontalGradientFillsTheWidthWhenNothingIsTold() =
        isTheBrush(HorizontalGradient(spread), Brush.horizontalGradient(spreadColors, 0f, infinity))

    @Test
    fun aHorizontalGradientWithItsOwnStopsAndEnds() = isTheBrush(
        HorizontalGradient(placed, startX = 5, endX = 50, tileMode = TileModeSchema.REPEATED),
        Brush.horizontalGradient(*placedStops, startX = 10f, endX = 100f, tileMode = TileMode.Repeated)
    )

    @Test
    fun aVerticalGradientFillsTheHeightWhenNothingIsTold() =
        isTheBrush(VerticalGradient(spread), Brush.verticalGradient(spreadColors, 0f, infinity))

    @Test
    fun aVerticalGradientWithItsOwnStopsAndEnds() = isTheBrush(
        VerticalGradient(placed, startY = 5, endY = 50, tileMode = TileModeSchema.DECAL),
        Brush.verticalGradient(*placedStops, startY = 10f, endY = 100f, tileMode = TileMode.Decal)
    )

    @Test
    fun aRadialGradientReachesTheFarthestSideFromTheCenterWhenNothingIsTold() =
        isTheBrush(RadialGradient(spread), Brush.radialGradient(spreadColors, Offset.Unspecified, infinity))

    @Test
    fun aRadialGradientWithItsOwnStopsCenterAndRadius() = isTheBrush(
        RadialGradient(placed, center = OffsetSchema(10, 20), radius = 15),
        Brush.radialGradient(*placedStops, center = Offset(20f, 40f), radius = 30f)
    )

    @Test
    fun aSweepGradientTurnsAroundTheCenterWhenNothingIsTold() =
        isTheBrush(SweepGradient(spread), Brush.sweepGradient(spreadColors, Offset.Unspecified))

    @Test
    fun aSweepGradientWithItsOwnStopsAndCenter() = isTheBrush(
        SweepGradient(placed, center = OffsetSchema(10, 20)),
        Brush.sweepGradient(*placedStops, center = Offset(20f, 40f))
    )
}
