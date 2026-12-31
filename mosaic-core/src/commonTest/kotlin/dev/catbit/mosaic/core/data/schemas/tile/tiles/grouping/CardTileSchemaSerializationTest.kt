package dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CardElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CardTileSchemaSerializationTest {

    private val serializer = MosaicSerializer()

    private fun encode(tile: CardTileSchema) = serializer.json.encodeToString(CardTileSchema.serializer(), tile)

    private fun decode(json: String) = serializer.json.decodeFromString(CardTileSchema.serializer(), json)

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private fun card(
        shape: ShapeSchema? = null,
        colors: CardColorsSchema? = null,
        elevation: CardElevationSchema? = null,
        border: BorderStrokeSchema? = null,
        enabled: Boolean? = null
    ) = CardTileSchema(
        id = "card",
        tiles = persistentListOf(),
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        kind = CardTileSchema.Kind.OUTLINED,
        shape = shape,
        colors = colors,
        elevation = elevation,
        border = border,
        enabled = enabled
    )

    @Test
    fun anUntouchedCardEncodesNoneOfTheNewKeys() = testCase {
        val json = given { encode(card()) }

        forEachCase(listOf("shape", "colors", "elevation", "border", "enabled")) { key ->
            val result = whenever { json.contains("\"$key\"") }

            then { assertFalse(result, "$key in $json") }
        }
    }

    @Test
    fun aCardWithEveryNewFieldRoundTrips() = testCase {
        val tile = given {
            card(
                shape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.LARGE),
                colors = CardColorsSchema(containerColor = ColorSchema.Hex("#112233")),
                elevation = CardElevationSchema(pressedElevation = ElevationSchema.Dp(4)),
                border = BorderStrokeSchema(ColorSchema.Hex("#445566"), 2),
                enabled = false
            )
        }

        val result = whenever { decode(encode(tile)) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun aCardWithoutTheOptionalFieldsDecodes() = testCase {
        val before = given {
            """{"id":"card","tiles":[],"style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","kind":"ELEVATED"}"""
        }

        val decoded = whenever { decode(before) }

        then {
            assertEquals(CardTileSchema.Kind.ELEVATED, decoded.kind)
            assertNull(decoded.shape)
            assertNull(decoded.colors)
            assertNull(decoded.elevation)
            assertNull(decoded.border)
            assertNull(decoded.enabled)
        }
    }

    @Test
    fun theRegistryListsOnClickAndOnLongPressForTheCard() = testCase {
        val fired = whenever { assertNotNull(BuiltInTriggerRegistry["Card"]).fired.map { it.trigger } }

        then { assertTrue(fired.containsAll(listOf("OnClick", "OnLongPress")), "$fired") }
    }
}
