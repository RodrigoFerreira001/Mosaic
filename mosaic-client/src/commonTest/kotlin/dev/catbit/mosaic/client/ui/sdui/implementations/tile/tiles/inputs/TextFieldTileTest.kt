package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Typography
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.sp
import dev.catbit.mosaic.client.extensions.keyboardOptions
import dev.catbit.mosaic.client.extensions.visualTransformation
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.drawnOver
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.valuesReadBy
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.text.FontFamilySchema
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextSelectionColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TextFieldTileSchema
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The height, in dp, of the container of a field with one line. */
private const val FILLED_HEIGHT = 56

@OptIn(ExperimentalTestApi::class)
class TextFieldTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")

    private val listeners = listOf(
        listener("text", EventTriggers.onTextChanged()), listener("leading", EventTriggers.onLeadingIconClick()),
        listener("trailing", EventTriggers.onTrailingIconClick()), listener("done", EventTriggers.onKeyboardDone()),
        listener("go", EventTriggers.onKeyboardGo()), listener("next", EventTriggers.onKeyboardNext()),
        listener("previous", EventTriggers.onKeyboardPrevious()), listener("search", EventTriggers.onKeyboardSearch()),
        listener("send", EventTriggers.onKeyboardSend())
    )

    private fun field(
        value: String = "abc",
        kind: TextFieldTileSchema.Kind = TextFieldTileSchema.Kind.FILLED,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = TextFieldTileSchema(
        id = TILE,
        events = listeners.toPersistentList(),
        style = StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(280), SizeSchema.Behavior.Vertical.Wrap)),
        searchableTerms = null,
        visibility = visibility,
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
        visualTransformation = null
    )

    private suspend fun TileScreen.onEachKind(check: suspend (TextFieldTileSchema.Kind) -> Unit) = TextFieldTileSchema.Kind.entries.forEach { check(it) }

    private fun TileScreen.typedStyle() = typedLayout().layoutInput.style

    private fun TileScreen.typedLayout(): TextLayoutResult = mutableListOf<TextLayoutResult>().also {
        node().fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(it)
    }.first()

    private fun TileScreen.heard() = harness.received.filter { it.first == "text" }.map { it.second }

    @Test
    fun theOutlinedKindHasAnOutlineAndTheFilledOneAContainer() = tileScreenTest {
        val filled = looks(field())
        val outlined = looks(field(kind = TextFieldTileSchema.Kind.OUTLINED))

        assertEquals(themeColor { surfaceContainerHighest }, filled.at(filled.width - 6, filled.height / 2))
        assertEquals(themeColor { background }, outlined.at(outlined.width - 6, outlined.height / 2))
        assertEquals(themeColor { outline }, outlined.at(0, outlined.height / 2))
    }

    @Test
    fun theTextsAroundTheValueShowOnlyWhenSet() = tileScreenTest {
        val texts = listOf("Label", "Prefix", "Suffix", "Help")
        onEachKind { kind ->
            show(field(kind = kind))
            texts.forEach { assertFalse(shows(it), "$kind $it") }
            show(field(kind = kind).copy(label = "Label", prefixText = "Prefix", suffixText = "Suffix", supportingText = "Help"))
            texts.forEach { assertTrue(shows(it), "$kind $it") }
        }
    }

    @Test
    fun thePlaceholderShowsOnlyWhileTheValueIsEmpty() = tileScreenTest {
        onEachKind { kind ->
            show(field("", kind).copy(placeholder = "Hint"))
            assertTrue(shows("Hint"), "$kind")
            show(field("a", kind).copy(placeholder = "Hint"))
            assertFalse(shows("Hint"), "$kind")
        }
    }

    @Test
    fun typingKeepsEachTextAndTellsIt() = tileScreenTest {
        onEachKind { kind ->
            show(field("", kind))
            val read = valuesReadBy("text")

            node().performTextInput("a")
            waitForIdle()
            node().performTextInput("b")
            waitForIdle()

            assertEquals<List<Any?>>(listOf("a", "ab"), heard(), "$kind")
            assertEquals<List<Any?>>(listOf("a", "ab"), read, "each event already reads the text it is told")
            assertEquals("ab", fieldValue())
        }
    }

    @Test
    fun theTextIsTypedWhereTheCaretIsAndMovingItTellsNothing() = tileScreenTest {
        show(field("ad"))
        node().performTextInputSelection(TextRange(1))
        waitForIdle()
        assertEquals(emptyList(), harness.ran)

        node().performTextInput("b")
        waitForIdle()
        node().performTextInput("c")
        waitForIdle()

        assertEquals("abcd", fieldValue())
        assertEquals<List<Any?>>(listOf("abd", "abcd"), heard())
    }

    @Test
    fun anEmptyFieldHasNoValueToRead() = tileScreenTest {
        show(field("a"))
        val found = mutableListOf<Map<String, Any?>?>()
        harness.scripts["text"] = { found += tilesValueProducer.getValueWithKey(TILE, "value") }

        node().performTextClearance()
        waitForIdle()

        assertEquals<List<Any?>>(listOf(""), heard())
        assertNull(found.single())
    }

    @Test
    fun aTextFromTheServerReplacesTheTypedOneAndPutsTheCaretAtItsEnd() = tileScreenTest {
        show(field(""))
        node().performTextInput("typed")
        node().performTextInputSelection(TextRange(0))
        waitForIdle()
        val before = heard()

        update("value" to "server")

        assertEquals("server", fieldValue())
        assertEquals(TextRange(6), node().fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange])
        assertEquals(before, heard(), "a change from the server fires nothing")
        node().performTextInput("!")
        waitForIdle()
        assertEquals<Any?>("server!", heard().last())
    }

    @Test
    fun aReadOnlyFieldTakesTheFocusButNoText() = tileScreenTest {
        onEachKind { kind ->
            show(field(kind = kind).copy(readOnly = true))
            node().assert(SemanticsMatcher.keyNotDefined(SemanticsActions.SetText)).requestFocus()
            waitForIdle()
            node().assertIsFocused()

            listOf(null, false).forEach {
                show(field(kind = kind).copy(readOnly = it))
                node().assert(SemanticsMatcher.keyIsDefined(SemanticsActions.SetText))
            }
        }
    }

    @Test
    fun aDisabledFieldTakesNeitherFocusNorText() = tileScreenTest {
        onEachKind { kind ->
            show(field(kind = kind).copy(enabled = false))
            node().assertIsNotEnabled().performTouchInput { click() }
            waitForIdle()

            node().assert(!isFocused()).assert(SemanticsMatcher.keyNotDefined(SemanticsActions.SetText))
        }
    }

    @Test
    fun onlyTheErrorStateIsAnError() = tileScreenTest {
        onEachKind { kind ->
            show(field(kind = kind))
            assertFalse(isInError(), "$kind")
            show(field(kind = kind).copy(state = TextFieldTileSchema.State.ERROR))
            assertTrue(isInError(), "$kind")
        }
    }

    @Test
    fun anIconIsAButtonOnlyWhenItIsClickable() = tileScreenTest {
        val buttons = hasClickAction() and !isField
        onEachKind { kind ->
            val icons = field(kind = kind).copy(leadingIcon = IconSchema("search"), trailingIcon = IconSchema("close"))
            show(icons)
            onAllNodes(buttons, useUnmergedTree = true).assertCountEquals(0)

            show(icons.copy(clickableLeadingIcon = true, clickableTrailingIcon = true))
            onAllNodes(buttons, useUnmergedTree = true).assertCountEquals(2)
            node().performTouchInput { click(Offset(24f, centerY)) }
            waitForIdle()
            node().performTouchInput { click(Offset(width - 24f, centerY)) }
            waitForIdle()
            assertEquals<List<Pair<String, Any?>>>(listOf("leading" to null, "trailing" to null), harness.received, "$kind")

            show(field(kind = kind).copy(clickableLeadingIcon = true, clickableTrailingIcon = true))
            onAllNodes(buttons, useUnmergedTree = true).assertCountEquals(0)
        }
    }

    @Test
    fun theKeyboardIsAskedForWithTheOptionsItIsGiven() {
        fun options(edit: TextFieldTileSchema.KeyboardOptions.() -> TextFieldTileSchema.KeyboardOptions) =
            field().copy(keyboardOptions = keyboard(TextFieldTileSchema.KeyboardOptions.ImeAction.Unspecified).edit()).keyboardOptions()

        assertEquals(KeyboardOptions.Default, field().keyboardOptions())
        listOf(true, false, null).forEach {
            assertEquals(KeyboardOptions(autoCorrectEnabled = it), options { copy(autoCorrectEnabled = it) })
            assertEquals(KeyboardOptions(showKeyboardOnFocus = it), options { copy(showKeyboardOnFocus = it) })
        }
        mapOf(
            TextFieldTileSchema.KeyboardOptions.KeyboardCapitalization.Unspecified to KeyboardCapitalization.Unspecified,
            TextFieldTileSchema.KeyboardOptions.KeyboardCapitalization.None to KeyboardCapitalization.None,
            TextFieldTileSchema.KeyboardOptions.KeyboardCapitalization.Characters to KeyboardCapitalization.Characters,
            TextFieldTileSchema.KeyboardOptions.KeyboardCapitalization.Words to KeyboardCapitalization.Words,
            TextFieldTileSchema.KeyboardOptions.KeyboardCapitalization.Sentences to KeyboardCapitalization.Sentences
        ).forEach { (schema, compose) -> assertEquals(KeyboardOptions(capitalization = compose), options { copy(capitalization = schema) }) }
        mapOf(
            TextFieldTileSchema.KeyboardOptions.KeyboardType.Unspecified to KeyboardType.Unspecified,
            TextFieldTileSchema.KeyboardOptions.KeyboardType.Text to KeyboardType.Text,
            TextFieldTileSchema.KeyboardOptions.KeyboardType.Ascii to KeyboardType.Ascii,
            TextFieldTileSchema.KeyboardOptions.KeyboardType.Number to KeyboardType.Number,
            TextFieldTileSchema.KeyboardOptions.KeyboardType.Phone to KeyboardType.Phone,
            TextFieldTileSchema.KeyboardOptions.KeyboardType.Uri to KeyboardType.Uri,
            TextFieldTileSchema.KeyboardOptions.KeyboardType.Email to KeyboardType.Email,
            TextFieldTileSchema.KeyboardOptions.KeyboardType.Password to KeyboardType.Password,
            TextFieldTileSchema.KeyboardOptions.KeyboardType.NumberPassword to KeyboardType.NumberPassword,
            TextFieldTileSchema.KeyboardOptions.KeyboardType.Decimal to KeyboardType.Decimal
        ).forEach { (schema, compose) -> assertEquals(KeyboardOptions(keyboardType = compose), options { copy(keyboardType = schema) }) }
        mapOf(
            TextFieldTileSchema.KeyboardOptions.ImeAction.Unspecified to ImeAction.Unspecified,
            TextFieldTileSchema.KeyboardOptions.ImeAction.Default to ImeAction.Default,
            TextFieldTileSchema.KeyboardOptions.ImeAction.None to ImeAction.None,
            TextFieldTileSchema.KeyboardOptions.ImeAction.Go to ImeAction.Go,
            TextFieldTileSchema.KeyboardOptions.ImeAction.Search to ImeAction.Search,
            TextFieldTileSchema.KeyboardOptions.ImeAction.Send to ImeAction.Send,
            TextFieldTileSchema.KeyboardOptions.ImeAction.Previous to ImeAction.Previous,
            TextFieldTileSchema.KeyboardOptions.ImeAction.Next to ImeAction.Next,
            TextFieldTileSchema.KeyboardOptions.ImeAction.Done to ImeAction.Done
        ).forEach { (schema, compose) -> assertEquals(KeyboardOptions(imeAction = compose), options { copy(imeAction = schema) }) }
    }

    @Test
    fun theLeadingIconIsBeforeTheTextAndTheTrailingOneAfterIt() = tileScreenTest {
        val leading = looks(field().copy(leadingIcon = IconSchema("star", red)))
        val trailing = looks(field().copy(trailingIcon = IconSchema("star", red)))

        assertTrue(assertNotNull(leading.boundsOf(redColor))[2] < 48)
        assertTrue(assertNotNull(trailing.boundsOf(redColor))[0] >= trailing.width - 48)
    }

    @Test
    fun minLinesReservesRoomAndMaxLinesLimitsItButNotTheText() = tileScreenTest {
        val text = "1\n2\n3\n4\n5"
        suspend fun height(value: String, min: Int, max: Int, kind: TextFieldTileSchema.Kind) = looks(field(value, kind).copy(minLines = min, maxLines = max)).height
        onEachKind { kind ->
            val one = height("a", 1, 9, kind)
            val four = height("a", 4, 9, kind)
            assertTrue(four > one, "$kind: $one $four")
            assertEquals(four, height("1\n2\n3\n4", 1, 9, kind), "$kind")
            assertEquals(four, height(text, 1, 4, kind), "$kind")
            assertEquals(text, fieldValue())
        }
    }

    @Test
    fun eachKeyboardActionFiresItsOwnTrigger() = tileScreenTest {
        val actions = mapOf(
            TextFieldTileSchema.KeyboardOptions.ImeAction.Done to "done", TextFieldTileSchema.KeyboardOptions.ImeAction.Go to "go",
            TextFieldTileSchema.KeyboardOptions.ImeAction.Next to "next", TextFieldTileSchema.KeyboardOptions.ImeAction.Previous to "previous",
            TextFieldTileSchema.KeyboardOptions.ImeAction.Search to "search", TextFieldTileSchema.KeyboardOptions.ImeAction.Send to "send"
        )
        onEachKind { kind ->
            actions.forEach { (action, fired) ->
                show(field(kind = kind).copy(keyboardOptions = keyboard(action)))
                node().performImeAction()
                waitForIdle()
                assertEquals<List<Pair<String, Any?>>>(listOf(fired to null), harness.received, "$kind $action")
            }
        }
    }

    private fun keyboard(action: TextFieldTileSchema.KeyboardOptions.ImeAction) = TextFieldTileSchema.KeyboardOptions(
        autoCorrectEnabled = null,
        showKeyboardOnFocus = null,
        capitalization = TextFieldTileSchema.KeyboardOptions.KeyboardCapitalization.Unspecified,
        keyboardType = TextFieldTileSchema.KeyboardOptions.KeyboardType.Unspecified,
        imeAction = action
    )

    @Test
    fun aPasswordShowsDotsAndKeepsItsText() = tileScreenTest {
        onEachKind { kind ->
            show(field("", kind).copy(visualTransformation = TextFieldTileSchema.VisualTransformation.Password))
            node().performTextInput("abc")
            waitForIdle()

            assertEquals("•••", typedLayout().layoutInput.text.text, "$kind")
            assertEquals<Any?>("abc", heard().last())
        }
    }

    @Test
    fun aMaskShapesWhatIsShownAndNotTheText() = tileScreenTest {
        onEachKind { kind ->
            show(field("", kind).copy(visualTransformation = TextFieldTileSchema.VisualTransformation.Custom("(##) ##-#")))
            node().performTextInput("12")
            waitForIdle()
            node().performTextInput("34")
            waitForIdle()

            assertTrue(typedLayout().layoutInput.text.text.startsWith("(12) 34"), typedLayout().layoutInput.text.text)
            assertEquals<List<Any?>>(listOf("12", "1234"), heard(), "$kind")

            node().performTextInput("567")
            waitForIdle()
            assertEquals("(12) 34-5", typedLayout().layoutInput.text.text, "it shows no more than the mask has room for")
            assertEquals<Any?>("1234567", heard().last(), "but the text has it all")
        }
    }

    @Test
    fun theShapeAndTheContainerColorsAreItsOwn() = tileScreenTest {
        onEachKind { kind ->
            theFieldTakesItsShapeAndColors(listOf(FieldState.UNFOCUSED, FieldState.DISABLED, FieldState.ERROR)) { state, shape, colors ->
                stateful(kind, state).copy(shape = shape, colors = colors)
            }
        }
    }

    private fun stateful(kind: TextFieldTileSchema.Kind, state: FieldState, value: String = "HHHH") = field(value, kind).copy(
        enabled = state.enabled,
        state = if (state.error) TextFieldTileSchema.State.ERROR else TextFieldTileSchema.State.NORMAL
    )

    @Test
    fun eachColorOfAFilledFieldPaintsOnlyItsPartInItsState() = eachColorPaintsOnlyItsPart(TextFieldTileSchema.Kind.FILLED)

    @Test
    fun eachColorOfAnOutlinedFieldPaintsOnlyItsPartInItsState() = eachColorPaintsOnlyItsPart(TextFieldTileSchema.Kind.OUTLINED)

    private fun eachColorPaintsOnlyItsPart(kind: TextFieldTileSchema.Kind) = tileScreenTest(density = 4f) {
        FieldState.entries.forEach { state ->
            colorsPaint(kind, state, FieldPart.entries - FieldPart.PLACEHOLDER) {
                stateful(kind, state).copy(
                    label = "HHLL", prefixText = "HPH", suffixText = "HSH", supportingText = "HTH", leadingIcon = IconSchema("stop"),
                    trailingIcon = IconSchema("stop"), colors = it
                )
            }
            colorsPaint(kind, state, listOf(FieldPart.PLACEHOLDER)) { stateful(kind, state, "").copy(placeholder = "HHOH", colors = it) }
        }
    }

    private suspend fun TileScreen.colorsPaint(kind: TextFieldTileSchema.Kind, state: FieldState, parts: List<FieldPart>, make: (TextFieldColorsSchema?) -> TileSchema) {
        suspend fun shown(colors: TextFieldColorsSchema?): Map<FieldPart, Color> {
            show(make(colors))
            if (state.focused) node().requestFocus()
            waitForIdle()
            return colorsOf(kind, parts)
        }

        val default = shown(null)
        val others = shown(fieldColors(red, FieldPart.entries.toSet(), FieldState.entries.toSet() - state))
        parts.forEach { assertSameColor(default.getValue(it), others.getValue(it), "$it while $state, with the other states red") }
        parts.forEach { painted ->
            val colored = shown(fieldColors(red, setOf(painted), setOf(state)))
            assertSameColor(redColor, colored.getValue(painted), "$painted while $state")
            if (painted != FieldPart.CONTAINER) (parts - painted).forEach { assertSameColor(default.getValue(it), colored.getValue(it), "$painted while $state leaves $it") }
        }
    }

    /** The color of each of [parts] of the field shown now, at a density of 4. */
    private fun TileScreen.colorsOf(kind: TextFieldTileSchema.Kind, parts: List<FieldPart>): Map<FieldPart, Color> {
        val pixels = pixels()
        val label = if (kind == TextFieldTileSchema.Kind.OUTLINED && FieldPart.LABEL in parts) 8 else 0
        val middle = (label + FILLED_HEIGHT / 2) * 4
        fun ink(left: Int, top: Int, right: Int, bottom: Int) = pixels.drawnOver(pixels.at(right - 1, top), left until right, top until bottom)
        fun ink(text: String): Color {
            val bounds = onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            return ink(bounds.left.toInt(), bounds.top.toInt(), bounds.right.toInt(), bounds.bottom.toInt())
        }
        return parts.associateWith { part ->
            when (part) {
                FieldPart.CONTAINER -> pixels.at(pixels.width * 3 / 5, middle)
                FieldPart.INDICATOR -> if (kind == TextFieldTileSchema.Kind.OUTLINED) pixels.at(1, middle) else pixels.at(pixels.width / 2, FILLED_HEIGHT * 4 - 2)
                FieldPart.TEXT -> onNodeWithText("HPH", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.let {
                    ink(it.right.toInt() + 8, it.top.toInt(), it.right.toInt() + 80, it.bottom.toInt())
                }
                FieldPart.LABEL -> ink("HHLL")
                FieldPart.PLACEHOLDER -> ink("HHOH")
                FieldPart.LEADING_ICON -> ink(14 * 4, middle - 10 * 4, 34 * 4, middle + 10 * 4)
                FieldPart.TRAILING_ICON -> ink(pixels.width - 34 * 4, middle - 10 * 4, pixels.width - 14 * 4, middle + 10 * 4)
                FieldPart.PREFIX -> ink("HPH")
                FieldPart.SUFFIX -> ink("HSH")
                FieldPart.SUPPORTING_TEXT -> ink("HTH")
            }
        }
    }

    @Test
    fun theCursorAndTheSelectionTakeTheirColors() = tileScreenTest {
        val yellow = Color(0xFFFFFF00)
        suspend fun focused(state: FieldState, colors: TextFieldColorsSchema): PixelMap {
            show(stateful(TextFieldTileSchema.Kind.FILLED, state).copy(colors = colors))
            node().requestFocus()
            waitForIdle()
            return pixels()
        }

        assertNotNull(focused(FieldState.FOCUSED, TextFieldColorsSchema(cursorColor = red)).boundsOf(redColor))
        assertNull(focused(FieldState.FOCUSED, TextFieldColorsSchema(errorCursorColor = red)).boundsOf(redColor))
        assertNotNull(focused(FieldState.ERROR, TextFieldColorsSchema(errorCursorColor = red)).boundsOf(redColor))
        assertNull(focused(FieldState.ERROR, TextFieldColorsSchema(cursorColor = red)).boundsOf(redColor))

        focused(FieldState.FOCUSED, TextFieldColorsSchema(selectionColors = TextSelectionColorsSchema(backgroundColor = ColorSchema.Hex("#FFFF00"))))
        node().performTextInputSelection(TextRange(0, 4))
        waitForIdle()
        assertNotNull(pixels().boundsOf(yellow))
    }

    @Test
    fun theTypedTextHasTheTypographyWithEachOverrideOnTop() = tileScreenTest {
        onEachKind { kind ->
            show(field(kind = kind).copy(typography = TypographySchema.DISPLAY_SMALL, fontWeight = FontWeightSchema.BOLD))
            assertEquals(Typography().displaySmall.fontSize, typedStyle().fontSize)
            assertEquals(FontWeight.Bold, typedStyle().fontWeight)

            show(
                field(kind = kind).copy(
                    color = red, fontSize = 20f, fontStyle = FontStyleSchema.ITALIC, fontWeight = FontWeightSchema.EXTRA_BOLD, letterSpacing = 2f,
                    fontFamily = FontFamilySchema.MONOSPACE, textDecoration = TextDecorationSchema.UNDERLINE, textAlign = TextAlignSchema.CENTER, lineHeight = 30f
                )
            )
            val style = typedStyle()
            assertEquals(redColor, style.color)
            assertEquals(listOf(20.sp, 2.sp, 30.sp), listOf(style.fontSize, style.letterSpacing, style.lineHeight))
            assertEquals(FontStyle.Italic, style.fontStyle)
            assertEquals(FontWeight.ExtraBold, style.fontWeight)
            assertEquals<Any?>(FontFamily.Monospace, style.fontFamily)
            assertEquals(TextDecoration.Underline, style.textDecoration)
            assertEquals(TextAlign.Center, style.textAlign)

            show(field(kind = kind))
            assertEquals(Typography().bodyLarge.fontSize, typedStyle().fontSize)
            assertEquals(Typography().bodyLarge.fontWeight, typedStyle().fontWeight)
        }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAnEditableFieldWithTheDefaultLooks() = tileScreenTest {
        val decoded = looks(
            plainPayload(
                "TextField",
                """"value":"abc","enabled":true,"clickableLeadingIcon":false,"clickableTrailingIcon":false,"leadingIcon":null,"trailingIcon":null,
                "prefixText":null,"suffixText":null,"placeholder":null,"label":null,"supportingText":null,"minLines":1,"maxLines":1,
                "kind":"FILLED","state":"NORMAL","keyboardOptions":null,"visualTransformation":null"""
            )
        )

        node().assert(SemanticsMatcher.keyIsDefined(SemanticsActions.SetText))
        val plain = field().copy(
            style = wrapStyle, shape = null, colors = null, readOnly = null, color = null, typography = null, fontSize = null, fontStyle = null,
            fontWeight = null, fontFamily = null, letterSpacing = null, textDecoration = null, textAlign = null, lineHeight = null
        )
        assertTrue(looks(plain).sameAs(decoded))
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { field(visibility = it) } }
}
