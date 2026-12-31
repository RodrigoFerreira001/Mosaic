package dev.catbit.mosaic.client.extensions

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlendModeColorFilter
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorMatrixColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.LightingColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.generated.resources.Res
import dev.catbit.mosaic.client.generated.resources.ic_mosaic_logo
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.test.support.composing
import dev.catbit.mosaic.client.ui.sdui.foundation.resources.DrawableResourcesHolder
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlendModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorFilterSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterQualitySchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PainterSchema
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalTestApi::class)
class ImageSchemaResolversTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val redColor = Color(0xFFFF0000)
    private val blueColor = Color(0xFF0000FF)

    @Test
    fun everyBlendModeMapsToTheComposeModeOfTheSameName() = testCase {
        forEachCase(BlendModeSchema.entries) { schema ->
            val expected = whenever { schema.name.replace("_", "") }

            then { assertEquals(expected, schema.toBlendMode().toString().uppercase(), schema.name) }
        }
    }

    @Test
    fun aTintWithoutABlendModeUsesSrcIn() = composeTestCase {
        val filter = whenever { composing { ColorFilterSchema.Tint(red).toColorFilter() } }

        then {
            assertIs<BlendModeColorFilter>(filter)
            assertEquals(redColor, filter.color)
            assertEquals(BlendMode.SrcIn, filter.blendMode)
        }
    }

    @Test
    fun aTintKeepsItsBlendMode() = composeTestCase {
        val filter = whenever { composing { ColorFilterSchema.Tint(blue, BlendModeSchema.MULTIPLY).toColorFilter() } }

        then {
            assertIs<BlendModeColorFilter>(filter)
            assertEquals(blueColor, filter.color)
            assertEquals(BlendMode.Multiply, filter.blendMode)
        }
    }

    @Test
    fun aColorMatrixIsAColorMatrixFilter() = composeTestCase {
        val values = given { List(20) { it * 0.25f } }

        val filter = whenever { composing { ColorFilterSchema.ColorMatrix(values).toColorFilter() } }

        then { assertEquals(values, assertIs<ColorMatrixColorFilter>(filter).copyColorMatrix().values.toList()) }
    }

    @Test
    fun aLightingFilterKeepsBothColors() = composeTestCase {
        val filter = whenever { composing { ColorFilterSchema.Lighting(red, blue).toColorFilter() } }

        then {
            assertIs<LightingColorFilter>(filter)
            assertEquals(redColor, filter.multiply)
            assertEquals(blueColor, filter.add)
        }
    }

    @Test
    fun everyFilterQualityMapsToItsComposeQuality() = testCase {
        val qualities = whenever { FilterQualitySchema.entries.associateWith { it.toFilterQuality() } }

        then {
            assertEquals(
                mapOf(
                    FilterQualitySchema.NONE to FilterQuality.None,
                    FilterQualitySchema.LOW to FilterQuality.Low,
                    FilterQualitySchema.MEDIUM to FilterQuality.Medium,
                    FilterQualitySchema.HIGH to FilterQuality.High
                ),
                qualities
            )
        }
    }

    @Test
    fun aColorPainterIsASolidColor() = composeTestCase {
        val painter = whenever { composing { PainterSchema.Color(red).toPainter(DrawableResourcesHolder(emptyMap())) } }

        then { assertEquals(redColor, assertIs<ColorPainter>(painter).color) }
    }

    @Test
    fun aResourcePainterIsNullWhenTheNameIsUnknown() = composeTestCase {
        val painter = whenever { composing { PainterSchema.Resource("missing").toPainter(DrawableResourcesHolder(emptyMap())) } }

        then { assertNull(painter) }
    }

    @Test
    fun aResourcePainterResolvesARegisteredDrawable() = composeTestCase {
        val holder = given { DrawableResourcesHolder(mapOf("logo" to Res.drawable.ic_mosaic_logo)) }

        val (resolved, logo) = whenever {
            composing { PainterSchema.Resource("logo").toPainter(holder) to painterResource(Res.drawable.ic_mosaic_logo) }
        }

        then { assertEquals(logo.intrinsicSize, assertNotNull(resolved).intrinsicSize) }
    }

    @Test
    fun aColorFilterIsAColorFilter() = composeTestCase {
        val filter = whenever { composing { ColorFilterSchema.Tint(red).toColorFilter() } }

        then { assertIs<BlendModeColorFilter>(filter) }
    }
}
