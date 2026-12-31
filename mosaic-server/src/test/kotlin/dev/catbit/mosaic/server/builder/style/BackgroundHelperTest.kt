package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.OffsetSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TileModeSchema
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class BackgroundHelperTest {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val stops = listOf(ColorStopSchema(color = red, stop = 0.2f), ColorStopSchema(color = blue, stop = 0.9f))
    private val even = listOf(ColorStopSchema(color = red, stop = null), ColorStopSchema(color = blue, stop = null))
    private val from = OffsetSchema(x = 1, y = 2)
    private val to = OffsetSchema(x = 3, y = 4)

    @Test
    fun solidColorAndOffsetCarryTheirValues() = testCase {
        val results = whenever { listOf(solidColor(red, alpha = 0.4f), solidColor(red), offset(x = 5, y = 6), offset()) }

        then {
            assertEquals(
                listOf(
                    BackgroundSchema.SolidColor(color = red, alpha = 0.4f),
                    BackgroundSchema.SolidColor(color = red, alpha = 1f),
                    OffsetSchema(x = 5, y = 6),
                    OffsetSchema(x = null, y = null)
                ),
                results
            )
        }
    }

    @Test
    fun theStopFormsKeepEachStopAndTheListFormsLeaveTheStopsEven() = testCase {
        val results = whenever {
            listOf(
                linearGradient(0.2f to red, 0.9f to blue, start = from, end = to, tileMode = TileModeSchema.MIRROR, alpha = 0.5f),
                linearGradient(listOf(red, blue), start = from, end = to, tileMode = TileModeSchema.REPEATED, alpha = 0.6f),
                horizontalGradient(0.2f to red, 0.9f to blue, startX = 10, endX = 20, tileMode = TileModeSchema.DECAL, alpha = 0.7f),
                horizontalGradient(listOf(red, blue), startX = 11, endX = 21, tileMode = TileModeSchema.MIRROR, alpha = 0.8f),
                verticalGradient(0.2f to red, 0.9f to blue, startY = 12, endY = 22, tileMode = TileModeSchema.REPEATED, alpha = 0.3f),
                verticalGradient(listOf(red, blue), startY = 13, endY = 23, tileMode = TileModeSchema.DECAL, alpha = 0.2f),
                radialGradient(0.2f to red, 0.9f to blue, center = from, radius = 30, tileMode = TileModeSchema.MIRROR, alpha = 0.1f),
                radialGradient(listOf(red, blue), center = to, radius = 31, tileMode = TileModeSchema.REPEATED, alpha = 0.9f),
                sweepGradient(0.2f to red, 0.9f to blue, center = from, alpha = 0.45f),
                sweepGradient(listOf(red, blue), center = to, alpha = 0.55f)
            )
        }

        then {
            assertEquals(
                listOf(
                    BackgroundSchema.LinearGradient(colorStops = stops, start = from, end = to, tileMode = TileModeSchema.MIRROR, alpha = 0.5f),
                    BackgroundSchema.LinearGradient(colorStops = even, start = from, end = to, tileMode = TileModeSchema.REPEATED, alpha = 0.6f),
                    BackgroundSchema.HorizontalGradient(colorStops = stops, startX = 10, endX = 20, tileMode = TileModeSchema.DECAL, alpha = 0.7f),
                    BackgroundSchema.HorizontalGradient(colorStops = even, startX = 11, endX = 21, tileMode = TileModeSchema.MIRROR, alpha = 0.8f),
                    BackgroundSchema.VerticalGradient(colorStops = stops, startY = 12, endY = 22, tileMode = TileModeSchema.REPEATED, alpha = 0.3f),
                    BackgroundSchema.VerticalGradient(colorStops = even, startY = 13, endY = 23, tileMode = TileModeSchema.DECAL, alpha = 0.2f),
                    BackgroundSchema.RadialGradient(colorStops = stops, center = from, radius = 30, tileMode = TileModeSchema.MIRROR, alpha = 0.1f),
                    BackgroundSchema.RadialGradient(colorStops = even, center = to, radius = 31, tileMode = TileModeSchema.REPEATED, alpha = 0.9f),
                    BackgroundSchema.SweepGradient(colorStops = stops, center = from, alpha = 0.45f),
                    BackgroundSchema.SweepGradient(colorStops = even, center = to, alpha = 0.55f)
                ),
                results
            )
        }
    }

    @Test
    fun theGradientsStartAtZeroClampAndAreOpaqueByDefault() = testCase {
        val values = whenever {
            listOf<Pair<Any?, Any?>>(
                linearGradient(0.2f to red, 0.9f to blue) to BackgroundSchema.LinearGradient(colorStops = stops, start = OffsetSchema.Zero, end = null, tileMode = TileModeSchema.CLAMP, alpha = 1f),
                linearGradient(listOf(red, blue)) to BackgroundSchema.LinearGradient(colorStops = even, start = OffsetSchema.Zero, end = null, tileMode = TileModeSchema.CLAMP, alpha = 1f),
                horizontalGradient(0.2f to red, 0.9f to blue) to BackgroundSchema.HorizontalGradient(colorStops = stops, startX = 0, endX = null, tileMode = TileModeSchema.CLAMP, alpha = 1f),
                horizontalGradient(listOf(red, blue)) to BackgroundSchema.HorizontalGradient(colorStops = even, startX = 0, endX = null, tileMode = TileModeSchema.CLAMP, alpha = 1f),
                verticalGradient(0.2f to red, 0.9f to blue) to BackgroundSchema.VerticalGradient(colorStops = stops, startY = 0, endY = null, tileMode = TileModeSchema.CLAMP, alpha = 1f),
                verticalGradient(listOf(red, blue)) to BackgroundSchema.VerticalGradient(colorStops = even, startY = 0, endY = null, tileMode = TileModeSchema.CLAMP, alpha = 1f),
                radialGradient(0.2f to red, 0.9f to blue) to BackgroundSchema.RadialGradient(colorStops = stops, center = null, radius = null, tileMode = TileModeSchema.CLAMP, alpha = 1f),
                radialGradient(listOf(red, blue)) to BackgroundSchema.RadialGradient(colorStops = even, center = null, radius = null, tileMode = TileModeSchema.CLAMP, alpha = 1f),
                sweepGradient(0.2f to red, 0.9f to blue) to BackgroundSchema.SweepGradient(colorStops = stops, center = null, alpha = 1f),
                sweepGradient(listOf(red, blue)) to BackgroundSchema.SweepGradient(colorStops = even, center = null, alpha = 1f)
            )
        }

        then { values.forEach { (built, expected) -> assertEquals(expected, built) } }
    }
}
