package dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.text.FontFamilySchema
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class TextFieldTileSchemaSerializationTest {

    private val serializer = MosaicSerializer()

    private val style = StyleSchema(
        size = SizeSchema(
            width = SizeSchema.Behavior.Horizontal.Wrap,
            height = SizeSchema.Behavior.Vertical.Wrap
        )
    )

    private val newKeys = listOf(
        "shape", "colors", "readOnly", "color", "typography", "fontSize", "fontStyle",
        "fontWeight", "fontFamily", "letterSpacing", "textDecoration", "textAlign", "lineHeight"
    )

    private fun encode(tile: TextFieldTileSchema) = serializer.json.encodeToString(TextFieldTileSchema.serializer(), tile)

    private fun decode(json: String) = serializer.json.decodeFromString(TextFieldTileSchema.serializer(), json)

    private fun textField() = TextFieldTileSchema(
        id = "text_field",
        events = null,
        style = style,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        value = "hello",
        enabled = true,
        leadingIcon = null,
        clickableLeadingIcon = false,
        trailingIcon = null,
        clickableTrailingIcon = false,
        prefixText = null,
        suffixText = null,
        placeholder = null,
        label = null,
        supportingText = null,
        minLines = 1,
        maxLines = 1,
        kind = TextFieldTileSchema.Kind.OUTLINED,
        state = TextFieldTileSchema.State.NORMAL,
        keyboardOptions = null,
        visualTransformation = null
    )

    @Test
    fun anUntouchedFieldEncodesNoneOfTheNewKeys() = testCase {
        val json = whenever { encode(textField()) }

        then { newKeys.forEach { key -> assertFalse(json.contains("\"$key\""), "$key in $json") } }
    }

    @Test
    fun aFieldWithEveryNewFieldRoundTrips() = testCase {
        val tile = given {
            textField().copy(
                shape = ShapeSchema.Rectangle,
                colors = TextFieldColorsSchema(focusedContainerColor = ColorSchema.Hex("#FF0000")),
                readOnly = true,
                color = ColorSchema.Theme(ColorSchema.Theme.Color.TERTIARY),
                typography = TypographySchema.BODY_LARGE,
                fontSize = 18f,
                fontStyle = FontStyleSchema.ITALIC,
                fontWeight = FontWeightSchema.BOLD,
                fontFamily = FontFamilySchema.MONOSPACE,
                letterSpacing = 1.5f,
                textDecoration = TextDecorationSchema.UNDERLINE,
                textAlign = TextAlignSchema.CENTER,
                lineHeight = 24f
            )
        }

        val result = whenever { decode(encode(tile)) }

        then { assertEquals(tile, result) }
    }

    @Test
    fun aPayloadWithoutTheOptionalFieldsDecodes() = testCase {
        val before = given {
            """{"type":"TextField","id":"t","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","value":"v","enabled":true,"clickableLeadingIcon":false,"clickableTrailingIcon":false,"minLines":1,"maxLines":3,"kind":"FILLED","state":"NORMAL"}"""
        }

        val decoded = whenever { serializer.decodeTileFromJsonElement(serializer.json.parseToJsonElement(before)) as TextFieldTileSchema }

        then {
            assertEquals("v", decoded.value)
            assertEquals(3, decoded.maxLines)
            assertEquals(null, decoded.shape)
            assertEquals(null, decoded.colors)
            assertEquals(null, decoded.readOnly)
            assertEquals(null, decoded.typography)
            assertEquals(null, decoded.fontWeight)
            assertEquals(null, decoded.lineHeight)
        }
    }
}
