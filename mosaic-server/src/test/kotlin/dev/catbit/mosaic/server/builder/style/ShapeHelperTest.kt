package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.tile.style.CornerPercentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema.Theme.Shape
import kotlin.test.Test
import kotlin.test.assertEquals

class ShapeHelperTest {

    private val radius = RadiusSchema(topStart = 8, topEnd = 4, bottomStart = 0, bottomEnd = 16)

    @Test
    fun cutCornerShapeOverloadsBuildTheSameSchema() {
        assertEquals(ShapeSchema.CutCornerRectangle(radius), cutCornerShape(radius))
        assertEquals(
            ShapeSchema.CutCornerRectangle(radius),
            cutCornerShape(topStart = 8, topEnd = 4, bottomStart = 0, bottomEnd = 16)
        )
        assertEquals(
            ShapeSchema.CutCornerRectangle(RadiusSchema(6, 6, 6, 6)),
            cutCornerShape(all = 6)
        )
    }

    @Test
    fun cornerPercentDefaultsEveryCornerToZero() {
        assertEquals(CornerPercentSchema(0, 0, 0, 0), cornerPercent())
        assertEquals(CornerPercentSchema(25, 25, 0, 0), cornerPercent(topStart = 25, topEnd = 25))
        assertEquals(CornerPercentSchema(50, 50, 50, 50), cornerPercent(all = 50))
    }

    @Test
    fun percentShapesWrapTheirCornerPercent() {
        val percent = cornerPercent(topStart = 50, topEnd = 25, bottomStart = 0, bottomEnd = 100)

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

    @Test
    fun themeShapeTokensMapToTheirEnumValue() {
        val tokens = mapOf(
            themeShapeExtraSmall() to Shape.EXTRA_SMALL,
            themeShapeSmall() to Shape.SMALL,
            themeShapeMedium() to Shape.MEDIUM,
            themeShapeLarge() to Shape.LARGE,
            themeShapeLargeIncreased() to Shape.LARGE_INCREASED,
            themeShapeExtraLarge() to Shape.EXTRA_LARGE,
            themeShapeExtraLargeIncreased() to Shape.EXTRA_LARGE_INCREASED,
            themeShapeExtraExtraLarge() to Shape.EXTRA_EXTRA_LARGE
        )

        tokens.forEach { (actual, expected) -> assertEquals(expected, actual) }
        assertEquals(Shape.entries.toSet(), tokens.keys)
        assertEquals(ShapeSchema.Theme(Shape.MEDIUM), themeShape(themeShapeMedium()))
    }

    private fun clippedTo(block: StyleSchemaBuilderScope.() -> ShapeSchema) =
        StyleSchemaBuilderScope().apply { clip(block()) }.buildStyle().clip?.shape

    @Test
    fun clipInsideStyleAcceptsEveryNewVariant() {
        assertEquals(ShapeSchema.CutCornerRectangle(RadiusSchema(4, 4, 4, 4)), clippedTo { cutCornerShape(all = 4) })
        assertEquals(
            ShapeSchema.RoundedCornerPercentRectangle(CornerPercentSchema(50, 50, 50, 50)),
            clippedTo { roundedCornerPercentShape(all = 50) }
        )
        assertEquals(
            ShapeSchema.CutCornerPercentRectangle(CornerPercentSchema(25, 25, 25, 25)),
            clippedTo { cutCornerPercentShape(all = 25) }
        )
        assertEquals(ShapeSchema.Theme(Shape.LARGE), clippedTo { themeShape(themeShapeLarge()) })
    }

    @Test
    fun scopeHelpersMatchTheTopLevelOnes() {
        StyleSchemaBuilderScope().apply {
            assertEquals(dev.catbit.mosaic.server.builder.style.cutCornerShape(all = 3), cutCornerShape(all = 3))
            assertEquals(dev.catbit.mosaic.server.builder.style.cornerPercent(all = 1), cornerPercent(all = 1))
            assertEquals(dev.catbit.mosaic.server.builder.style.themeShapeSmall(), themeShapeSmall())
        }
    }
}
