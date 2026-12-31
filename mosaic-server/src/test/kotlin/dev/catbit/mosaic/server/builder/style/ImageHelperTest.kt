package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlendModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorFilterSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterQualitySchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PainterSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class ImageHelperTest {

    private val primary = color(themeColorPrimary())

    @Test
    fun aTintWithoutABlendModeLeavesItNull() = testCase {
        val filter = whenever { tintColorFilter(primary) }

        then {
            assertEquals(ColorFilterSchema.Tint(primary, null), filter)
            assertNull(filter.blendMode)
        }
    }

    @Test
    fun aTintCarriesItsBlendMode() = testCase {
        val result = whenever { tintColorFilter(primary, blendModeMultiply()).blendMode }

        then { assertEquals(BlendModeSchema.MULTIPLY, result) }
    }

    @Test
    fun aColorMatrixKeepsItsValues() = testCase {
        val values = given { List(20) { it * 0.5f } }

        val filter = whenever { colorMatrixFilter(values) }

        then { assertEquals(values, filter.values) }
    }

    @Test
    fun aColorMatrixRejectsAnotherCount() = testCase {
        val failure = whenever { failureOf { colorMatrixFilter(listOf(1f)) } }

        then { assertIs<IllegalArgumentException>(failure) }
    }

    @Test
    fun aLightingFilterKeepsBothColors() = testCase {
        val add = given { ColorSchema.Hex("#101010") }

        val result = whenever { lightingColorFilter(multiply = primary, add = add) }

        then { assertEquals(ColorFilterSchema.Lighting(primary, add), result) }
    }

    @Test
    fun everyFilterQualityHelperReturnsItsConstant() = testCase {
        val results = whenever { listOf(filterQualityNone(), filterQualityLow(), filterQualityMedium(), filterQualityHigh()) }

        then {
            assertEquals(listOf(FilterQualitySchema.NONE, FilterQualitySchema.LOW, FilterQualitySchema.MEDIUM, FilterQualitySchema.HIGH), results)
        }
    }

    @Test
    fun theBlendModeHelpersCoverEveryMode() = testCase {
        val helpers = whenever {
            listOf(
                blendModeClear(), blendModeSrc(), blendModeDst(), blendModeSrcOver(), blendModeDstOver(), blendModeSrcIn(),
                blendModeDstIn(), blendModeSrcOut(), blendModeDstOut(), blendModeSrcAtop(), blendModeDstAtop(), blendModeXor(),
                blendModePlus(), blendModeModulate(), blendModeScreen(), blendModeOverlay(), blendModeDarken(), blendModeLighten(),
                blendModeColorDodge(), blendModeColorBurn(), blendModeHardlight(), blendModeSoftlight(), blendModeDifference(),
                blendModeExclusion(), blendModeMultiply(), blendModeHue(), blendModeSaturation(), blendModeColor(), blendModeLuminosity()
            )
        }

        then { assertEquals(BlendModeSchema.entries, helpers) }
    }

    @Test
    fun thePaintersCarryTheirValues() = testCase {
        val results = whenever { listOf(resourcePainter("placeholder"), colorPainter(primary)) }

        then { assertEquals(listOf(PainterSchema.Resource("placeholder"), PainterSchema.Color(primary)), results) }
    }
}
