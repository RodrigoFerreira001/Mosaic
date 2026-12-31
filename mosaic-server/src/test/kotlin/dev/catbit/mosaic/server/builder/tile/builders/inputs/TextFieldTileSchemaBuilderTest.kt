package dev.catbit.mosaic.server.builder.tile.builders.inputs

import dev.catbit.mosaic.core.data.schemas.text.FontFamilySchema
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TextFieldTileSchema
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeMedium
import dev.catbit.mosaic.server.builder.style.textFieldColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class TextFieldTileSchemaBuilderTest {

    private val serializer = MosaicSerializer()

    private fun build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as TextFieldTileSchema

    @Test
    fun aFieldWithoutAppearanceHasNoOptionalFields() = testCase {
        val tile = whenever { build { TextField(value = "hi") } }

        then {
            assertNull(tile.shape)
            assertNull(tile.colors)
            assertNull(tile.readOnly)
            assertNull(tile.color)
            assertNull(tile.typography)
            assertNull(tile.fontSize)
            assertNull(tile.fontStyle)
            assertNull(tile.fontWeight)
            assertNull(tile.fontFamily)
            assertNull(tile.letterSpacing)
            assertNull(tile.textDecoration)
            assertNull(tile.textAlign)
            assertNull(tile.lineHeight)
            val json = serializer.json.encodeToString(TextFieldTileSchema.serializer(), tile)
            listOf("shape", "colors", "readOnly", "typography", "fontWeight", "lineHeight").forEach { assertFalse(json.contains("\"$it\""), json) }
        }
    }

    @Test
    fun everyNewParameterReachesTheSchema() = testCase {
        val tile = whenever {
            build {
                TextField(
                    value = "hi",
                    shape = themeShape(themeShapeMedium()),
                    colors = textFieldColors(focusedContainerColor = color(themeColorPrimary())),
                    readOnly = true,
                    color = color(themeColorTertiary()),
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
        }

        then {
            assertEquals(themeShape(themeShapeMedium()), tile.shape)
            assertEquals(TextFieldColorsSchema(focusedContainerColor = color(themeColorPrimary())), tile.colors)
            assertEquals(true, tile.readOnly)
            assertEquals(color(themeColorTertiary()), tile.color)
            assertEquals(TypographySchema.BODY_LARGE, tile.typography)
            assertEquals(18f, tile.fontSize)
            assertEquals(FontStyleSchema.ITALIC, tile.fontStyle)
            assertEquals(FontWeightSchema.BOLD, tile.fontWeight)
            assertEquals(FontFamilySchema.MONOSPACE, tile.fontFamily)
            assertEquals(1.5f, tile.letterSpacing)
            assertEquals(TextDecorationSchema.UNDERLINE, tile.textDecoration)
            assertEquals(TextAlignSchema.CENTER, tile.textAlign)
            assertEquals(24f, tile.lineHeight)
        }
    }
}
