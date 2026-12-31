package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.tile.style.CornerPercentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema.Theme.Shape
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ShapeHelperTest {

    private val radius = RadiusSchema(topStart = 8, topEnd = 4, bottomStart = 0, bottomEnd = 16)

    @Test
    fun cutCornerShapeOverloadsBuildTheSameSchema() = testCase {
        val results = whenever {
            listOf(
                cutCornerShape(radius),
                cutCornerShape(topStart = 8, topEnd = 4, bottomStart = 0, bottomEnd = 16),
                cutCornerShape(all = 6)
            )
        }

        then {
            assertEquals(
                listOf(
                    ShapeSchema.CutCornerRectangle(radius),
                    ShapeSchema.CutCornerRectangle(radius),
                    ShapeSchema.CutCornerRectangle(RadiusSchema(6, 6, 6, 6))
                ),
                results
            )
        }
    }

    @Test
    fun cornerPercentDefaultsEveryCornerToZero() = testCase {
        val results = whenever { listOf(cornerPercent(), cornerPercent(topStart = 25, topEnd = 25), cornerPercent(all = 50)) }

        then {
            assertEquals(listOf(CornerPercentSchema(0, 0, 0, 0), CornerPercentSchema(25, 25, 0, 0), CornerPercentSchema(50, 50, 50, 50)), results)
        }
    }

    @Test
    fun percentShapesWrapTheirCornerPercent() = testCase {
        val percent = whenever { cornerPercent(topStart = 50, topEnd = 25, bottomStart = 0, bottomEnd = 100) }

        then {
            assertEquals(ShapeSchema.RoundedCornerPercentRectangle(percent), roundedCornerPercentShape(percent))
            assertEquals(ShapeSchema.CutCornerPercentRectangle(percent), cutCornerPercentShape(percent))
            assertEquals(
                ShapeSchema.RoundedCornerPercentRectangle(CornerPercentSchema(50, 50, 50, 50)),
                roundedCornerPercentShape(all = 50)
            )
            assertEquals(
                ShapeSchema.RoundedCornerPercentRectangle(CornerPercentSchema(1, 2, 3, 4)),
                roundedCornerPercentShape(topStart = 1, topEnd = 2, bottomStart = 3, bottomEnd = 4)
            )
            assertEquals(
                ShapeSchema.CutCornerPercentRectangle(CornerPercentSchema(25, 25, 0, 0)),
                cutCornerPercentShape(topStart = 25, topEnd = 25, bottomStart = 0, bottomEnd = 0)
            )
            assertEquals(
                ShapeSchema.CutCornerPercentRectangle(CornerPercentSchema(10, 10, 10, 10)),
                cutCornerPercentShape(all = 10)
            )
        }
    }

    @Test
    fun themeShapeTokensMapToTheirEnumValue() = testCase {
        val tokens = whenever {
            mapOf(
                themeShapeExtraSmall() to Shape.EXTRA_SMALL,
                themeShapeSmall() to Shape.SMALL,
                themeShapeMedium() to Shape.MEDIUM,
                themeShapeLarge() to Shape.LARGE,
                themeShapeLargeIncreased() to Shape.LARGE_INCREASED,
                themeShapeExtraLarge() to Shape.EXTRA_LARGE,
                themeShapeExtraLargeIncreased() to Shape.EXTRA_LARGE_INCREASED,
                themeShapeExtraExtraLarge() to Shape.EXTRA_EXTRA_LARGE
            )
        }

        then {
            tokens.forEach { (actual, expected) -> assertEquals(expected, actual) }
            assertEquals(Shape.entries.toSet(), tokens.keys)
        }
    }

    @Test
    fun aThemeShapeCarriesItsToken() = testCase {
        val shape = whenever { themeShape(themeShapeMedium()) }

        then { assertEquals(ShapeSchema.Theme(Shape.MEDIUM), shape) }
    }

    private fun clippedTo(block: StyleSchemaBuilderScope.() -> ShapeSchema) =
        StyleSchemaBuilderScope().apply { clip(block()) }.buildStyle().clip?.shape

    @Test
    fun clipInsideStyleAcceptsEveryNewVariant() = testCase {
        val results = whenever {
            listOf(
                clippedTo { cutCornerShape(all = 4) },
                clippedTo { roundedCornerPercentShape(all = 50) },
                clippedTo { cutCornerPercentShape(all = 25) },
                clippedTo { themeShape(themeShapeLarge()) }
            )
        }

        then {
            assertEquals(
                listOf(
                    ShapeSchema.CutCornerRectangle(RadiusSchema(4, 4, 4, 4)),
                    ShapeSchema.RoundedCornerPercentRectangle(CornerPercentSchema(50, 50, 50, 50)),
                    ShapeSchema.CutCornerPercentRectangle(CornerPercentSchema(25, 25, 25, 25)),
                    ShapeSchema.Theme(Shape.LARGE)
                ),
                results
            )
        }
    }

    @Test
    fun scopeHelpersMatchTheTopLevelOnes() = testCase {
        val ofTheScope = whenever { with(StyleSchemaBuilderScope()) { listOf(cutCornerShape(all = 3), cornerPercent(all = 1), themeShapeSmall()) } }

        then {
            assertEquals(
                listOf(
                    dev.catbit.mosaic.server.builder.style.cutCornerShape(all = 3),
                    dev.catbit.mosaic.server.builder.style.cornerPercent(all = 1),
                    dev.catbit.mosaic.server.builder.style.themeShapeSmall()
                ),
                ofTheScope
            )
        }
    }
}
