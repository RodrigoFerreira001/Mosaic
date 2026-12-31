package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class DropdownListTileSchemaSerializationTest {

    private val serializer = MosaicSerializer()

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private val newKeys = listOf(
        "placeholder", "shape", "colors", "menuShape", "menuContainerColor", "menuTonalElevation",
        "menuShadowElevation", "menuBorder", "menuMatchAnchorWidth", "itemColors", "itemContentPadding",
        "leadingIcon", "trailingIcon"
    )

    private fun encode(tile: DropdownListTileSchema) = serializer.json.encodeToString(DropdownListTileSchema.serializer(), tile)

    private fun decode(json: String) = serializer.json.decodeFromString(DropdownListTileSchema.serializer(), json)

    private fun dropdown() = DropdownListTileSchema(
        id = "dropdown",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        expanded = false,
        options = persistentListOf(
            DropdownListTileSchema.SelectOption(id = "a", label = "A"),
            DropdownListTileSchema.SelectOption(id = "b", label = "B")
        ),
        selectedOptionId = "a",
        enabled = true,
        kind = DropdownListTileSchema.Kind.OUTLINED,
        supportingText = null,
        state = DropdownListTileSchema.State.NORMAL
    )

    @Test
    fun anUntouchedDropdownEncodesNoneOfTheNewKeys() = testCase {
        val json = whenever { encode(dropdown()) }

        then { newKeys.forEach { key -> assertFalse(json.contains("\"$key\""), "$key in $json") } }
    }

    @Test
    fun aDropdownWithEveryNewFieldRoundTrips() = testCase {
        val tile = given {
            dropdown().copy(
                options = persistentListOf(
                    DropdownListTileSchema.SelectOption(
                        id = "a",
                        label = "A",
                        leadingIcon = IconSchema(name = "star"),
                        trailingIcon = IconSchema(name = "check")
                    )
                ),
                label = "Plan",
                placeholder = "Pick one",
                shape = ShapeSchema.Rectangle,
                colors = TextFieldColorsSchema(unfocusedContainerColor = ColorSchema.Hex("#FF0000")),
                menuShape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.LARGE),
                menuContainerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE_VARIANT),
                menuTonalElevation = ElevationSchema.Dp(3),
                menuShadowElevation = ElevationSchema.Dp(6),
                menuBorder = BorderStrokeSchema(ColorSchema.Theme(ColorSchema.Theme.Color.OUTLINE), 1),
                menuMatchAnchorWidth = false,
                itemColors = MenuItemColorsSchema(textColor = ColorSchema.Hex("#0000FF")),
                itemContentPadding = PaddingSchema(top = 4, end = 16, bottom = 4, start = 16)
            )
        }

        val result = whenever { decode(encode(tile)) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun aPayloadWithoutTheOptionalFieldsDecodes() = testCase {
        val before = given {
            """{"type":"DropdownList","id":"d","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","expanded":false,"options":[{"id":"a","label":"A"}],"selectedOptionId":"a","enabled":true,"kind":"FILLED","state":"NORMAL"}"""
        }

        val decoded = whenever { serializer.decodeTileFromJsonElement(serializer.json.parseToJsonElement(before)) as DropdownListTileSchema }

        then {
            assertEquals("a", decoded.selectedOptionId)
            assertEquals(null, decoded.label)
            assertEquals(null, decoded.colors)
            assertEquals(null, decoded.menuShape)
            assertEquals(null, decoded.menuMatchAnchorWidth)
            assertEquals(null, decoded.itemColors)
            assertEquals(null, decoded.options.single().leadingIcon)
            assertEquals(null, decoded.options.single().trailingIcon)
        }
    }
}
