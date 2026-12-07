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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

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
    fun untouchedImageTilesEncodeNoneOfTheNewKeys() {
        val image = encode(image())
        val async = encode(asyncImage())

        newImageKeys.forEach { assertFalse(image.contains("\"$it\""), image) }
        newAsyncKeys.forEach { assertFalse(async.contains("\"$it\""), async) }
    }

    @Test
    fun anImageWithAColorFilterRoundTrips() {
        val tile = image().copy(colorFilter = ColorFilterSchema.Tint(ColorSchema.Hex("#FF0000"), BlendModeSchema.MULTIPLY))

        assertEquals(tile, serializer.json.decodeFromString(ImageTileSchema.serializer(), encode(tile)))
    }

    @Test
    fun anAsyncImageWithEveryNewFieldRoundTrips() {
        val tile = asyncImage().copy(
            colorFilter = ColorFilterSchema.Lighting(ColorSchema.Hex("#808080"), ColorSchema.Hex("#101010")),
            filterQuality = FilterQualitySchema.HIGH,
            placeholder = PainterSchema.Color(ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE_VARIANT)),
            error = PainterSchema.Resource("broken"),
            fallback = PainterSchema.Resource("empty")
        )

        assertEquals(tile, serializer.json.decodeFromString(AsyncImageTileSchema.serializer(), encode(tile)))
    }

    @Test
    fun payloadsWrittenBeforeTheNewFieldsStillDecode() {
        val image = serializer.decodeTileFromJsonElement(
            serializer.json.parseToJsonElement(encode(image()).replaceFirst("{", "{\"type\":\"Image\","))
        )
        val async = serializer.decodeTileFromJsonElement(
            serializer.json.parseToJsonElement(encode(asyncImage()).replaceFirst("{", "{\"type\":\"AsyncImage\","))
        )

        assertEquals(null, (image as ImageTileSchema).colorFilter)
        async as AsyncImageTileSchema
        assertEquals(null, async.colorFilter)
        assertEquals(null, async.filterQuality)
        assertEquals(null, async.placeholder)
        assertEquals(null, async.error)
        assertEquals(null, async.fallback)
    }
}
