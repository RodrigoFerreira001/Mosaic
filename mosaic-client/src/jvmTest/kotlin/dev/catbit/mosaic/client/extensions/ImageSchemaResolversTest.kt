package dev.catbit.mosaic.client.extensions

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlendModeColorFilter
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrixColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.LightingColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.generated.resources.Res
import dev.catbit.mosaic.client.generated.resources.ic_mosaic_logo
import dev.catbit.mosaic.client.ui.sdui.foundation.resources.DrawableResourcesHolder
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlendModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorFilterSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterQualitySchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PainterSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ImageSchemaResolversTest {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val redColor = Color(0xFFFF0000)
    private val blueColor = Color(0xFF0000FF)

    private fun <T> composed(block: @Composable () -> T): T {
        var result: T? = null
        runComposeUiTest { setContent { result = block() } }
        @Suppress("UNCHECKED_CAST")
        return result as T
    }

    @Test
    fun everyBlendModeMapsToTheComposeModeOfTheSameName() {
        BlendModeSchema.entries.forEach { schema ->
            val expected = schema.name.replace("_", "")
            assertEquals(expected, schema.toBlendMode().toString().uppercase(), schema.name)
        }
    }

    @Test
    fun aTintWithoutABlendModeUsesSrcIn() {
        val filter = composed { ColorFilterSchema.Tint(red).toColorFilter() } as BlendModeColorFilter

        assertEquals(redColor, filter.color)
        assertEquals(BlendMode.SrcIn, filter.blendMode)
    }

    @Test
    fun aTintKeepsItsBlendMode() {
        val filter = composed { ColorFilterSchema.Tint(blue, BlendModeSchema.MULTIPLY).toColorFilter() } as BlendModeColorFilter

        assertEquals(blueColor, filter.color)
        assertEquals(BlendMode.Multiply, filter.blendMode)
    }

    @Test
    fun aColorMatrixIsAColorMatrixFilter() {
        val filter = composed { ColorFilterSchema.ColorMatrix(List(20) { it * 0.25f }).toColorFilter() }

        assertTrue(filter is ColorMatrixColorFilter)
    }

    @Test
    fun aLightingFilterKeepsBothColors() {
        val filter = composed { ColorFilterSchema.Lighting(red, blue).toColorFilter() } as LightingColorFilter

        assertEquals(redColor, filter.multiply)
        assertEquals(blueColor, filter.add)
    }

    @Test
    fun everyFilterQualityMapsToItsComposeQuality() {
        assertEquals(FilterQuality.None, FilterQualitySchema.NONE.toFilterQuality())
        assertEquals(FilterQuality.Low, FilterQualitySchema.LOW.toFilterQuality())
        assertEquals(FilterQuality.Medium, FilterQualitySchema.MEDIUM.toFilterQuality())
        assertEquals(FilterQuality.High, FilterQualitySchema.HIGH.toFilterQuality())
    }

    @Test
    fun aColorPainterIsASolidColor() {
        val painter = composed { PainterSchema.Color(red).toPainter(DrawableResourcesHolder(emptyMap())) }

        assertTrue(painter is ColorPainter)
        assertEquals(redColor, (painter as ColorPainter).color)
    }

    @Test
    fun aResourcePainterIsNullWhenTheNameIsUnknown() {
        val painter: Painter? = composed { PainterSchema.Resource("missing").toPainter(DrawableResourcesHolder(emptyMap())) }

        assertNull(painter)
    }

    @Test
    fun aResourcePainterResolvesARegisteredDrawable() {
        val holder = DrawableResourcesHolder(mapOf("logo" to Res.drawable.ic_mosaic_logo))
        val painter: Painter? = composed { PainterSchema.Resource("logo").toPainter(holder) }

        assertNotNull(painter)
    }

    @Test
    fun aColorFilterIsAColorFilter() {
        val filter: ColorFilter = composed { ColorFilterSchema.Tint(red).toColorFilter() }

        assertTrue(filter is BlendModeColorFilter)
    }
}
