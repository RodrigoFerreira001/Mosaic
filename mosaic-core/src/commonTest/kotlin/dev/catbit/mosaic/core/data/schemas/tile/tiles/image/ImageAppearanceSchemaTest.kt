package dev.catbit.mosaic.core.data.schemas.tile.tiles.image

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlendModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorFilterSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterQualitySchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PainterSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull

class ImageAppearanceSchemaTest {

    private val serializer = MosaicSerializer()

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private val newImageKeys = listOf("colorFilter")
    private val newAsyncKeys = listOf("colorFilter", "filterQuality", "placeholder", "error", "fallback")

    private fun image() = ImageTileSchema(
        id = "image",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        resourceName = "logo",
        contentDescription = null,
        contentScale = ImageTileSchema.ContentScale.FIT,
        alpha = 1f,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun asyncImage() = AsyncImageTileSchema(
        id = "async_image",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        model = AsyncImageTileSchema.Model.Url("https://example.com/a.png"),
        contentDescription = null,
        contentScale = AsyncImageTileSchema.ContentScale.FIT,
        alpha = 1f,
        clipToBounds = true,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun encode(tile: ImageTileSchema) = serializer.json.encodeToString(ImageTileSchema.serializer(), tile)

    private fun encode(tile: AsyncImageTileSchema) = serializer.json.encodeToString(AsyncImageTileSchema.serializer(), tile)

    @Test
    fun untouchedImageTilesEncodeNoneOfTheNewKeys() = testCase {
        val image = given { encode(image()) }

        val async = whenever { encode(asyncImage()) }

        then {
            newImageKeys.forEach { assertFalse(image.contains("\"$it\""), image) }
            newAsyncKeys.forEach { assertFalse(async.contains("\"$it\""), async) }
        }
    }

    @Test
    fun anImageWithAColorFilterRoundTrips() = testCase {
        val tile = given { image().copy(colorFilter = ColorFilterSchema.Tint(ColorSchema.Hex("#FF0000"), BlendModeSchema.MULTIPLY)) }

        val result = whenever { serializer.json.decodeFromString(ImageTileSchema.serializer(), encode(tile)) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun anAsyncImageWithEveryNewFieldRoundTrips() = testCase {
        val tile = given {
            asyncImage().copy(
                colorFilter = ColorFilterSchema.Lighting(ColorSchema.Hex("#808080"), ColorSchema.Hex("#101010")),
                filterQuality = FilterQualitySchema.HIGH,
                placeholder = PainterSchema.Color(ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE_VARIANT)),
                error = PainterSchema.Resource("broken"),
                fallback = PainterSchema.Resource("empty")
            )
        }

        val result = whenever { serializer.json.decodeFromString(AsyncImageTileSchema.serializer(), encode(tile)) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun payloadsWithoutTheOptionalFieldsDecode() = testCase {
        val payloads = given { listOf(encode(image()) to "Image", encode(asyncImage()) to "AsyncImage") }

        val (image, async) = whenever {
            payloads.map { (fields, type) -> serializer.decodeTileFromJsonElement(serializer.json.parseToJsonElement(fields.replaceFirst("{", "{\"type\":\"$type\","))) }
        }

        then {
            assertNull(assertIs<ImageTileSchema>(image).colorFilter)
            assertIs<AsyncImageTileSchema>(async)
            assertEquals(List(5) { null }, listOf(async.colorFilter, async.filterQuality, async.placeholder, async.error, async.fallback))
        }
    }
}
