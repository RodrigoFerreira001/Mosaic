package dev.catbit.mosaic.client.extensions

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlendModeColorFilter
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrixColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.LightingColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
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
import kotlinx.coroutines.test.TestResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ImageSchemaResolversTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val redColor = Color(0xFFFF0000)
    private val blueColor = Color(0xFF0000FF)

    private fun <T> composed(produce: @Composable () -> T, verify: (T) -> Unit) = runComposeUiTest {
        val produced = mutableListOf<T>()
        setContent { produced += produce() }
        waitForIdle()
        verify(produced.last())
    }

    @Test
    fun everyBlendModeMapsToTheComposeModeOfTheSameName() {
        BlendModeSchema.entries.forEach { schema ->
            val expected = schema.name.replace("_", "")
            assertEquals(expected, schema.toBlendMode().toString().uppercase(), schema.name)
        }
    }

    @Test
    fun aTintWithoutABlendModeUsesSrcIn() = composed({ ColorFilterSchema.Tint(red).toColorFilter() }) {
        val filter = it as BlendModeColorFilter
        assertEquals(redColor, filter.color)
        assertEquals(BlendMode.SrcIn, filter.blendMode)
    }

    @Test
    fun aTintKeepsItsBlendMode() = composed({ ColorFilterSchema.Tint(blue, BlendModeSchema.MULTIPLY).toColorFilter() }) {
        val filter = it as BlendModeColorFilter
        assertEquals(blueColor, filter.color)
        assertEquals(BlendMode.Multiply, filter.blendMode)
    }

    @Test
    fun aColorMatrixIsAColorMatrixFilter() = composed({ ColorFilterSchema.ColorMatrix(List(20) { it * 0.25f }).toColorFilter() }) {
        assertTrue(it is ColorMatrixColorFilter)
    }

    @Test
    fun aLightingFilterKeepsBothColors() = composed({ ColorFilterSchema.Lighting(red, blue).toColorFilter() }) {
        val filter = it as LightingColorFilter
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
    fun aColorPainterIsASolidColor() = composed({ PainterSchema.Color(red).toPainter(DrawableResourcesHolder(emptyMap())) }) {
        assertTrue(it is ColorPainter)
        assertEquals(redColor, it.color)
    }

    @Test
    fun aResourcePainterIsNullWhenTheNameIsUnknown() = composed({ PainterSchema.Resource("missing").toPainter(DrawableResourcesHolder(emptyMap())) }) {
        assertNull(it)
    }

    @Test
    fun aResourcePainterResolvesARegisteredDrawable(): TestResult {
        val holder = DrawableResourcesHolder(mapOf("logo" to Res.drawable.ic_mosaic_logo))
        return composed({ PainterSchema.Resource("logo").toPainter(holder) }) { assertNotNull(it) }
    }

    @Test
    fun aColorFilterIsAColorFilter() = composed({ ColorFilterSchema.Tint(red).toColorFilter() }) {
        assertTrue(it is BlendModeColorFilter)
    }
}
