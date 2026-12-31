package dev.catbit.mosaic.server.builder.tile.builders.image

import dev.catbit.mosaic.core.data.schemas.tile.style.ColorFilterSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.AsyncImageTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.ImageTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceVariant
import dev.catbit.mosaic.server.builder.style.blendModeMultiply
import dev.catbit.mosaic.server.builder.style.colorPainter
import dev.catbit.mosaic.server.builder.style.filterQualityHigh
import dev.catbit.mosaic.server.builder.style.resourcePainter
import dev.catbit.mosaic.server.builder.style.tintColorFilter
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class ImageAppearanceBuildersTest {

    private val serializer = MosaicSerializer()

    private inline fun <reified T> build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as T

    @Test
    fun untouchedImageTilesHaveNoOptionalFields() = testCase {
        val image = given { build<ImageTileSchema> { Image(resourceName = "logo") } }

        val async = whenever { build<AsyncImageTileSchema> { AsyncImage(model = urlImageModel("u")) } }

        then {
            assertNull(image.colorFilter)
            assertNull(async.colorFilter)
            assertNull(async.filterQuality)
            assertNull(async.placeholder)
            assertNull(async.error)
            assertNull(async.fallback)
            val json = serializer.json.encodeToString(AsyncImageTileSchema.serializer(), async)
            listOf("colorFilter", "filterQuality", "placeholder", "error", "fallback").forEach { assertFalse(json.contains("\"$it\""), json) }
        }
    }

    @Test
    fun theImageColorFilterReachesTheSchema() = testCase {
        val filter = given { tintColorFilter(color(themeColorPrimary()), blendModeMultiply()) }

        val image = whenever { build<ImageTileSchema> { Image(resourceName = "logo", colorFilter = filter) } }

        then {
            assertEquals(filter, image.colorFilter)
            assertEquals(ColorFilterSchema.Tint(color(themeColorPrimary()), dev.catbit.mosaic.core.data.schemas.tile.style.BlendModeSchema.MULTIPLY), image.colorFilter)
        }
    }

    @Test
    fun everyAsyncImageParameterReachesTheSchema() = testCase {
        val filter = given { tintColorFilter(color(themeColorPrimary())) }

        val async = whenever {
            build<AsyncImageTileSchema> {
                AsyncImage(
                    model = urlImageModel("u"),
                    colorFilter = filter,
                    filterQuality = filterQualityHigh(),
                    placeholder = colorPainter(color(themeColorSurfaceVariant())),
                    error = resourcePainter("broken"),
                    fallback = resourcePainter("empty")
                )
            }
        }

        then {
            assertEquals(filter, async.colorFilter)
            assertEquals(filterQualityHigh(), async.filterQuality)
            assertEquals(colorPainter(color(themeColorSurfaceVariant())), async.placeholder)
            assertEquals(resourcePainter("broken"), async.error)
            assertEquals(resourcePainter("empty"), async.fallback)
        }
    }
}
