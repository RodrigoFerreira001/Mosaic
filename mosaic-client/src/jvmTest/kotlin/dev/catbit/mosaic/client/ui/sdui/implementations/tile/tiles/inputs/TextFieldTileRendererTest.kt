package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.text_field.TextFieldTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.redColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.themeColor
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TextFieldTileSchema
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TextFieldTileRendererTest {

    private val red = ColorSchema.Hex("#FF0000")
    private val editable = SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText)

    private fun textField(
        kind: TextFieldTileSchema.Kind = TextFieldTileSchema.Kind.FILLED,
        value: String = "abc",
        events: List<EventSchema>? = null,
        shape: ShapeSchema? = null,
        colors: TextFieldColorsSchema? = null,
        readOnly: Boolean? = null,
        color: ColorSchema? = null,
        typography: TypographySchema? = null,
        fontSize: Float? = null,
        fontStyle: FontStyleSchema? = null,
        fontWeight: FontWeightSchema? = null,
        letterSpacing: Float? = null,
        textDecoration: TextDecorationSchema? = null,
        textAlign: TextAlignSchema? = null,
        lineHeight: Float? = null
    ) = TextFieldTileSchema(
        id = "text_field",
        events = events?.let { persistentListOf(*it.toTypedArray()) },
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        value = value,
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
        kind = kind,
        state = TextFieldTileSchema.State.NORMAL,
        keyboardOptions = null,
        visualTransformation = null,
        shape = shape,
        colors = colors,
        readOnly = readOnly,
        color = color,
        typography = typography,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight
    )

    private fun pixelsOf(tile: TextFieldTileSchema): PixelMap {
        lateinit var pixels: PixelMap
        runComposeUiTest {
            renderTile(TextFieldTileRenderer, tile)
            pixels = onNode(editable).captureToImage().toPixelMap()
        }
        return pixels
    }

    private fun typedTextStyleOf(tile: TextFieldTileSchema): TextStyle {
        lateinit var style: TextStyle
        runComposeUiTest {
            renderTile(TextFieldTileRenderer, tile)
            style = typedTextStyle()
        }
        return style
    }

    private fun ComposeUiTest.typedTextStyle(): TextStyle {
        val results = mutableListOf<TextLayoutResult>()
        onNode(editable).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        return results.first().layoutInput.style
    }

    @Test
    fun theUnfocusedContainerColorPaintsTheFilledField() {
        val pixels = pixelsOf(textField(colors = TextFieldColorsSchema(unfocusedContainerColor = red)))

        assertEquals(redColor, pixels.at(pixels.width - 6, pixels.height / 2))
    }

    @Test
    fun theUnfocusedContainerColorPaintsTheOutlinedField() {
        val pixels = pixelsOf(
            textField(kind = TextFieldTileSchema.Kind.OUTLINED, colors = TextFieldColorsSchema(unfocusedContainerColor = red))
        )

        assertEquals(redColor, pixels.at(pixels.width - 6, pixels.height / 2))
    }

    @Test
    fun aFieldWithoutColorsKeepsTheDefaultContainerColor() {
        val default = themeColor { surfaceContainerHighest }
        val pixels = pixelsOf(textField(colors = TextFieldColorsSchema(focusedContainerColor = red)))

        assertEquals(default, pixels.at(pixels.width - 6, pixels.height / 2))
    }

    @Test
    fun aRectangleShapeReachesTheFilledCorner() {
        val colors = TextFieldColorsSchema(unfocusedContainerColor = red)
        val rectangle = pixelsOf(textField(shape = ShapeSchema.Rectangle, colors = colors))
        val default = pixelsOf(textField(colors = colors))

        assertEquals(redColor, rectangle.at(0, 0))
        assertNotEquals(redColor, default.at(0, 0))
    }

    @Test
    fun aReadOnlyFieldHasNoSetTextAction() {
        runComposeUiTest {
            renderTile(TextFieldTileRenderer, textField(readOnly = true))
            onNode(editable).assert(SemanticsMatcher.keyNotDefined(SemanticsActions.SetText))
        }
    }

    @Test
    fun aFieldWithoutReadOnlyIsEditable() {
        runComposeUiTest {
            renderTile(TextFieldTileRenderer, textField())
            onNode(editable).assert(SemanticsMatcher.keyIsDefined(SemanticsActions.SetText))
        }
    }

    @Test
    fun aFieldExplicitlyNotReadOnlyIsEditable() {
        runComposeUiTest {
            renderTile(TextFieldTileRenderer, textField(readOnly = false))
            onNode(editable).assert(SemanticsMatcher.keyIsDefined(SemanticsActions.SetText))
        }
    }

    @Test
    fun aTypographyTokenWithAFontWeightOverrideReachesTheTextLayout() {
        var token = TextStyle.Default
        runComposeUiTest { setContent { MaterialTheme { token = MaterialTheme.typography.displaySmall } } }

        val style = typedTextStyleOf(textField(typography = TypographySchema.DISPLAY_SMALL, fontWeight = FontWeightSchema.BOLD))

        assertEquals(token.fontSize, style.fontSize)
        assertEquals(FontWeight.Bold, style.fontWeight)
    }

    @Test
    fun everyTextStyleOverrideReachesTheTextLayout() {
        val style = typedTextStyleOf(
            textField(
                color = red,
                fontSize = 20f,
                fontStyle = FontStyleSchema.ITALIC,
                fontWeight = FontWeightSchema.EXTRA_BOLD,
                letterSpacing = 2f,
                textDecoration = TextDecorationSchema.UNDERLINE,
                textAlign = TextAlignSchema.CENTER,
                lineHeight = 30f
            )
        )

        assertEquals(redColor, style.color)
        assertEquals(20.sp, style.fontSize)
        assertEquals(FontStyle.Italic, style.fontStyle)
        assertEquals(FontWeight.ExtraBold, style.fontWeight)
        assertEquals(2.sp, style.letterSpacing)
        assertEquals(TextDecoration.Underline, style.textDecoration)
        assertEquals(TextAlign.Center, style.textAlign)
        assertEquals(30.sp, style.lineHeight)
    }

    @Test
    fun aFieldWithoutATextStyleKeepsTheAmbientStyle() {
        var ambient = TextStyle.Default
        runComposeUiTest { setContent { MaterialTheme { ambient = androidx.compose.material3.LocalTextStyle.current } } }

        val style = typedTextStyleOf(textField())

        assertEquals(ambient.fontSize, style.fontSize)
        assertEquals(ambient.fontWeight, style.fontWeight)
        assertEquals(ambient.letterSpacing, style.letterSpacing)
    }

    @Test
    fun typingInAStyledFieldStillFiresOnTextChanged() {
        val received = mutableListOf<UIEvent>()
        val onTextChanged = TriggerEventEventSchema("e", EventTriggers.onTextChanged(), null, "target")

        runComposeUiTest {
            renderTile(
                TextFieldTileRenderer,
                textField(value = "", events = listOf(onTextChanged), colors = TextFieldColorsSchema(unfocusedContainerColor = red), fontWeight = FontWeightSchema.BOLD),
                onEvent = { received += it }
            )
            onNode(editable).performTextInput("x")
        }

        val fired = received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().filter { it.events.toList().isNotEmpty() }
        assertTrue(fired.isNotEmpty())
        fired.forEach { assertEquals(listOf<EventSchema>(onTextChanged), it.events.toList()) }
    }
}
