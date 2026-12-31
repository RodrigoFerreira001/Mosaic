package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.tile.style.BlurEdgeTreatmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurRadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.OffsetSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StyleSchemaBuilderBlurTest {

    private fun style(block: StyleSchemaBuilderScope.() -> Unit) = StyleSchemaBuilderScope().apply(block).buildStyle()

    @Test
    fun anUntouchedStyleHasNoBlur() = testCase {
        val result = whenever { style { }.blur }

        then { assertNull(result) }
    }

    @Test
    fun theRadiusShorthandIsAUniformBlur() = testCase {
        val result = whenever { style { blur(8) }.blur }

        then { assertEquals(BlurSchema(BlurRadiusSchema.Uniform(8)), result) }
    }

    @Test
    fun theSetterTakesTheRadiusAndTheEdgeTreatment() = testCase {
        val s = whenever { style { blur(radius = uniformBlur(12, 2), edgeTreatment = shapeBlurEdge(circleShape())) } }

        then {
            assertEquals(
                BlurSchema(BlurRadiusSchema.Uniform(12, 2), BlurEdgeTreatmentSchema.Shape(ShapeSchema.Circle)),
                s.blur
            )
        }
    }

    @Test
    fun callingBlurTwiceKeepsTheLastOne() = testCase {
        val result = whenever { style { blur(8); blur(3) }.blur?.radius }

        then { assertEquals(BlurRadiusSchema.Uniform(3), result) }
    }

    @Test
    fun theStartAndEndFormsBuildTwoStops() = testCase {
        val expected = given { listOf(BlurStopSchema(0f, 2), BlurStopSchema(1f, 20)) }

        val results = whenever { listOf(verticalBlurGradient(2, 20), horizontalBlurGradient(2, 20), linearBlurGradient(2, 20), radialBlurGradient(2, 20)) }

        then {
            assertEquals(
                listOf(
                    BlurRadiusSchema.VerticalGradient(expected),
                    BlurRadiusSchema.HorizontalGradient(expected),
                    BlurRadiusSchema.LinearGradient(expected, OffsetSchema.Zero, null),
                    BlurRadiusSchema.RadialGradient(expected, null, null)
                ),
                results
            )
        }
    }

    @Test
    fun theGradientsKeepTheirGeometry() = testCase {
        val stops = given { listOf(blurStop(0f, 0), blurStop(0.5f, 10), blurStop(1f, 0)) }

        val results = whenever { listOf(linearBlurGradient(stops, offset(1, 2), offset(30, 40)), radialBlurGradient(stops, offset(5, 6), 70)) }

        then {
            assertEquals(
                listOf(
                    BlurRadiusSchema.LinearGradient(stops, offset(1, 2), offset(30, 40)),
                    BlurRadiusSchema.RadialGradient(stops, offset(5, 6), 70)
                ),
                results
            )
        }
    }

    @Test
    fun theEdgeHelpersMapTheVariants() = testCase {
        val results = whenever { listOf(rectangleBlurEdge(), unboundedBlurEdge(), shapeBlurEdge(ShapeSchema.Circle)) }

        then {
            assertEquals(
                listOf(
                    BlurEdgeTreatmentSchema.Rectangle,
                    BlurEdgeTreatmentSchema.Unbounded,
                    BlurEdgeTreatmentSchema.Shape(ShapeSchema.Circle)
                ),
                results
            )
        }
    }
}
