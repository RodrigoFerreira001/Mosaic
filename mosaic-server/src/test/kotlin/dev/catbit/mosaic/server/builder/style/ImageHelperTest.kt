package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlendModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorFilterSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterQualitySchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PainterSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class ImageHelperTest {

    private val primary = color(themeColorPrimary())

    @Test
    fun aTintWithoutABlendModeLeavesItNull() {
        val filter = tintColorFilter(primary)

        assertEquals(ColorFilterSchema.Tint(primary, null), filter)
        assertNull(filter.blendMode)
    }

    @Test
    fun aTintCarriesItsBlendMode() {
        assertEquals(BlendModeSchema.MULTIPLY, tintColorFilter(primary, blendModeMultiply()).blendMode)
    }

    @Test
    fun aColorMatrixKeepsItsValuesAndRejectsAnotherCount() {
        val values = List(20) { it * 0.5f }

        assertEquals(values, colorMatrixFilter(values).values)
        assertFailsWith<IllegalArgumentException> { colorMatrixFilter(listOf(1f)) }
    }

    @Test
    fun aLightingFilterKeepsBothColors() {
        val add = ColorSchema.Hex("#101010")

        assertEquals(ColorFilterSchema.Lighting(primary, add), lightingColorFilter(multiply = primary, add = add))
    }

    @Test
    fun everyFilterQualityHelperReturnsItsConstant() {
        assertEquals(FilterQualitySchema.NONE, filterQualityNone())
        assertEquals(FilterQualitySchema.LOW, filterQualityLow())
        assertEquals(FilterQualitySchema.MEDIUM, filterQualityMedium())
        assertEquals(FilterQualitySchema.HIGH, filterQualityHigh())
    }

    @Test
    fun theBlendModeHelpersCoverEveryMode() {
        val helpers = listOf(
            blendModeClear(), blendModeSrc(), blendModeDst(), blendModeSrcOver(), blendModeDstOver(), blendModeSrcIn(),
            blendModeDstIn(), blendModeSrcOut(), blendModeDstOut(), blendModeSrcAtop(), blendModeDstAtop(), blendModeXor(),
            blendModePlus(), blendModeModulate(), blendModeScreen(), blendModeOverlay(), blendModeDarken(), blendModeLighten(),
            blendModeColorDodge(), blendModeColorBurn(), blendModeHardlight(), blendModeSoftlight(), blendModeDifference(),
            blendModeExclusion(), blendModeMultiply(), blendModeHue(), blendModeSaturation(), blendModeColor(), blendModeLuminosity()
        )

        assertEquals(BlendModeSchema.entries, helpers)
    }

    @Test
    fun thePaintersCarryTheirValues() {
        assertEquals(PainterSchema.Resource("placeholder"), resourcePainter("placeholder"))
        assertEquals(PainterSchema.Color(primary), colorPainter(primary))
    }
}
