package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FloatingActionButtonElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class FloatingActionButtonTileSchemaSerializationTest {

    private val serializer = MosaicSerializer()

    private fun encode(tile: FloatingActionButtonTileSchema) = serializer.json.encodeToString(FloatingActionButtonTileSchema.serializer(), tile)

    private fun decode(json: String) = serializer.json.decodeFromString(FloatingActionButtonTileSchema.serializer(), json)

    private fun decodePolymorphic(json: String) =
        serializer.decodeTileFromJsonElement(serializer.json.parseToJsonElement(json))

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private fun fab(
        shape: ShapeSchema? = null,
        containerColor: ColorSchema? = null,
        contentColor: ColorSchema? = null,
        elevation: FloatingActionButtonElevationSchema? = null
    ) = FloatingActionButtonTileSchema(
        id = "fab",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        icon = IconSchema(name = "add"),
        size = FloatingActionButtonTileSchema.Size.MEDIUM,
        shape = shape,
        containerColor = containerColor,
        contentColor = contentColor,
        elevation = elevation
    )

    @Test
    fun untouchedFabEncodesNoneOfTheNewKeys() = testCase {
        val json = given { encode(fab()) }

        forEachCase(listOf("shape", "containerColor", "contentColor", "elevation")) { key ->
            val result = whenever { json.contains("\"$key\"") }

            then { assertFalse(result, "$key in $json") }
        }
    }

    @Test
    fun fabWithEveryNewFieldRoundTrips() = testCase {
        val tile = given {
            fab(
                shape = ShapeSchema.CutCornerPercentRectangle(
                    dev.catbit.mosaic.core.data.schemas.tile.style.CornerPercentSchema(25, 25, 25, 25)
                ),
                containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.TERTIARY_CONTAINER),
                contentColor = ColorSchema.Hex("#FFFFFF"),
                elevation = FloatingActionButtonElevationSchema(hoveredElevation = ElevationSchema.Dp(10))
            )
        }

        val result = whenever { decode(encode(tile)) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun aPayloadWithoutTheOptionalFieldsDecodes() = testCase {
        val before = given {
            """{"type":"FloatingActionButton","id":"f","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","icon":{"name":"add","style":"OUTLINED"},"size":"LARGE"}"""
        }

        val decoded = whenever { decodePolymorphic(before) as FloatingActionButtonTileSchema }

        then {
            assertEquals(FloatingActionButtonTileSchema.Size.LARGE, decoded.size)
            assertEquals(null, decoded.shape)
            assertEquals(null, decoded.containerColor)
            assertEquals(null, decoded.contentColor)
            assertEquals(null, decoded.elevation)
        }
    }
}
