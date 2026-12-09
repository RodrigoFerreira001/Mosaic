package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.tile.style.BlurEdgeTreatmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurRadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.OffsetSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StyleSchemaBuilderBlurTest {

    private fun style(block: StyleSchemaBuilderScope.() -> Unit) = StyleSchemaBuilderScope().apply(block).buildStyle()

    @Test
    fun anUntouchedStyleHasNoBlur() {
        assertNull(style { }.blur)
    }

    @Test
    fun theRadiusShorthandIsAUniformBlur() {
        assertEquals(BlurSchema(BlurRadiusSchema.Uniform(8)), style { blur(8) }.blur)
    }

    @Test
    fun theSetterTakesTheRadiusAndTheEdgeTreatment() {
        val s = style { blur(radius = uniformBlur(12, 2), edgeTreatment = shapeBlurEdge(circleShape())) }

        assertEquals(
            BlurSchema(BlurRadiusSchema.Uniform(12, 2), BlurEdgeTreatmentSchema.Shape(ShapeSchema.Circle)),
            s.blur
        )
    }

    @Test
    fun callingBlurTwiceKeepsTheLastOne() {
        assertEquals(BlurRadiusSchema.Uniform(3), style { blur(8); blur(3) }.blur?.radius)
    }

    @Test
    fun theStartAndEndFormsBuildTwoStops() {
        val expected = listOf(BlurStopSchema(0f, 2), BlurStopSchema(1f, 20))

        assertEquals(BlurRadiusSchema.VerticalGradient(expected), verticalBlurGradient(2, 20))
        assertEquals(BlurRadiusSchema.HorizontalGradient(expected), horizontalBlurGradient(2, 20))
        assertEquals(BlurRadiusSchema.LinearGradient(expected, OffsetSchema.Zero, null), linearBlurGradient(2, 20))
        assertEquals(BlurRadiusSchema.RadialGradient(expected, null, null), radialBlurGradient(2, 20))
    }

    @Test
    fun theGradientsKeepTheirGeometry() {
        val stops = listOf(blurStop(0f, 0), blurStop(0.5f, 10), blurStop(1f, 0))

        assertEquals(
            BlurRadiusSchema.LinearGradient(stops, offset(1, 2), offset(30, 40)),
            linearBlurGradient(stops, offset(1, 2), offset(30, 40))
        )
        assertEquals(
            BlurRadiusSchema.RadialGradient(stops, offset(5, 6), 70),
            radialBlurGradient(stops, offset(5, 6), 70)
        )
    }

    @Test
    fun theEdgeHelpersMapTheVariants() {
        assertEquals(BlurEdgeTreatmentSchema.Rectangle, rectangleBlurEdge())
        assertEquals(BlurEdgeTreatmentSchema.Unbounded, unboundedBlurEdge())
        assertEquals(BlurEdgeTreatmentSchema.Shape(ShapeSchema.Circle), shapeBlurEdge(ShapeSchema.Circle))
    }
}
