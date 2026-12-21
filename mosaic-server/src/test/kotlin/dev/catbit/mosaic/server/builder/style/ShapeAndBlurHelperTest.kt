package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.tile.style.BlurEdgeTreatmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurRadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CornerPercentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.OffsetSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import kotlin.test.Test
import kotlin.test.assertEquals

class ShapeAndBlurHelperTest {

    private val corners = RadiusSchema(topStart = 1, topEnd = 2, bottomStart = 3, bottomEnd = 4)
    private val percents = CornerPercentSchema(topStart = 5, topEnd = 6, bottomStart = 7, bottomEnd = 8)

    @Test
    fun radiusAndCornerPercentFillEachCornerAndDefaultToZero() {
        assertEquals(corners, radius(topStart = 1, topEnd = 2, bottomStart = 3, bottomEnd = 4))
        assertEquals(RadiusSchema(topStart = 0, topEnd = 0, bottomStart = 0, bottomEnd = 0), radius())
        assertEquals(percents, cornerPercent(topStart = 5, topEnd = 6, bottomStart = 7, bottomEnd = 8))
        assertEquals(CornerPercentSchema(topStart = 0, topEnd = 0, bottomStart = 0, bottomEnd = 0), cornerPercent())
        assertEquals(CornerPercentSchema(topStart = 9, topEnd = 9, bottomStart = 9, bottomEnd = 9), cornerPercent(all = 9))
    }

    @Test
    fun everyCornerShapeTakesTheCornersAsASchemaOneByOneOrAllAtOnce() {
        val all = RadiusSchema(topStart = 12, topEnd = 12, bottomStart = 12, bottomEnd = 12)
        val allPercent = CornerPercentSchema(topStart = 50, topEnd = 50, bottomStart = 50, bottomEnd = 50)
        assertEquals(
            listOf<ShapeSchema>(
                ShapeSchema.RoundedCornerRectangle(corners), ShapeSchema.RoundedCornerRectangle(corners), ShapeSchema.RoundedCornerRectangle(all),
                ShapeSchema.CutCornerRectangle(corners), ShapeSchema.CutCornerRectangle(corners), ShapeSchema.CutCornerRectangle(all),
                ShapeSchema.RoundedCornerPercentRectangle(percents), ShapeSchema.RoundedCornerPercentRectangle(percents), ShapeSchema.RoundedCornerPercentRectangle(allPercent),
                ShapeSchema.CutCornerPercentRectangle(percents), ShapeSchema.CutCornerPercentRectangle(percents), ShapeSchema.CutCornerPercentRectangle(allPercent),
                ShapeSchema.Circle, ShapeSchema.Rectangle, ShapeSchema.Theme(ShapeSchema.Theme.Shape.LARGE)
            ),
            listOf(
                roundedCornerShape(corners), roundedCornerShape(1, 2, 3, 4), roundedCornerShape(12),
                cutCornerShape(corners), cutCornerShape(1, 2, 3, 4), cutCornerShape(12),
                roundedCornerPercentShape(percents), roundedCornerPercentShape(5, 6, 7, 8), roundedCornerPercentShape(50),
                cutCornerPercentShape(percents), cutCornerPercentShape(5, 6, 7, 8), cutCornerPercentShape(50),
                circleShape(), rectangleShape(), themeShape(ShapeSchema.Theme.Shape.LARGE)
            )
        )
    }

    @Test
    fun theBlurGradientsTakeStopsOrAStartAndEndRadius() {
        val stops = listOf(BlurStopSchema(fraction = 0.1f, radius = 2), BlurStopSchema(fraction = 0.8f, radius = 9))
        val ends = listOf(BlurStopSchema(fraction = 0f, radius = 3), BlurStopSchema(fraction = 1f, radius = 11))
        val from = OffsetSchema(x = 1, y = 2)
        val to = OffsetSchema(x = 3, y = 4)
        assertEquals(
            listOf<BlurRadiusSchema>(
                BlurRadiusSchema.Uniform(radius = 4, radiusY = 6), BlurRadiusSchema.Uniform(radius = 4, radiusY = null),
                BlurRadiusSchema.VerticalGradient(stops = stops), BlurRadiusSchema.VerticalGradient(stops = ends),
                BlurRadiusSchema.HorizontalGradient(stops = stops), BlurRadiusSchema.HorizontalGradient(stops = ends),
                BlurRadiusSchema.LinearGradient(stops = stops, start = from, end = to), BlurRadiusSchema.LinearGradient(stops = stops, start = OffsetSchema.Zero, end = null),
                BlurRadiusSchema.LinearGradient(stops = ends, start = to, end = from), BlurRadiusSchema.LinearGradient(stops = ends, start = OffsetSchema.Zero, end = null),
                BlurRadiusSchema.RadialGradient(stops = stops, center = from, fallOffRadius = 40), BlurRadiusSchema.RadialGradient(stops = stops, center = null, fallOffRadius = null),
                BlurRadiusSchema.RadialGradient(stops = ends, center = to, fallOffRadius = 41), BlurRadiusSchema.RadialGradient(stops = ends, center = null, fallOffRadius = null)
            ),
            listOf(
                uniformBlur(4, radiusY = 6), uniformBlur(4),
                verticalBlurGradient(listOf(blurStop(0.1f, 2), blurStop(0.8f, 9))), verticalBlurGradient(startRadius = 3, endRadius = 11),
                horizontalBlurGradient(stops), horizontalBlurGradient(startRadius = 3, endRadius = 11),
                linearBlurGradient(stops, start = from, end = to), linearBlurGradient(stops),
                linearBlurGradient(startRadius = 3, endRadius = 11, start = to, end = from), linearBlurGradient(startRadius = 3, endRadius = 11),
                radialBlurGradient(stops, center = from, fallOffRadius = 40), radialBlurGradient(stops),
                radialBlurGradient(startRadius = 3, endRadius = 11, center = to, fallOffRadius = 41), radialBlurGradient(startRadius = 3, endRadius = 11)
            )
        )
    }

    @Test
    fun theBlurEdgesNameTheirTreatment() {
        assertEquals(
            listOf(BlurEdgeTreatmentSchema.Rectangle, BlurEdgeTreatmentSchema.Unbounded, BlurEdgeTreatmentSchema.Shape(shape = ShapeSchema.Circle)),
            listOf(rectangleBlurEdge(), unboundedBlurEdge(), shapeBlurEdge(ShapeSchema.Circle))
        )
    }
}
