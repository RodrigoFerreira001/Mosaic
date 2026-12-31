package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import dev.catbit.mosaic.test.TestCase
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/** The parts of a text field that have a color of their own. */
enum class FieldPart { CONTAINER, INDICATOR, TEXT, LABEL, PLACEHOLDER, LEADING_ICON, TRAILING_ICON, PREFIX, SUFFIX, SUPPORTING_TEXT }

/** The states a text field has colors for. */
enum class FieldState(val enabled: Boolean = true, val error: Boolean = false, val focused: Boolean = false) {
    UNFOCUSED, FOCUSED(focused = true), DISABLED(enabled = false), ERROR(error = true)
}

/** The colors of a field that paint [parts] while it is in one of [states]. */
fun fieldColors(color: ColorSchema, parts: Set<FieldPart>, states: Set<FieldState>): TextFieldColorsSchema {
    fun of(part: FieldPart, state: FieldState) = color.takeIf { part in parts && state in states }
    fun TextFieldColorsSchema.with(state: FieldState) = FieldPart.entries.map { of(it, state) }.let { (container, indicator, text, label, placeholder) ->
        val leading = of(FieldPart.LEADING_ICON, state)
        val trailing = of(FieldPart.TRAILING_ICON, state)
        val prefix = of(FieldPart.PREFIX, state)
        val suffix = of(FieldPart.SUFFIX, state)
        val supporting = of(FieldPart.SUPPORTING_TEXT, state)
        when (state) {
            FieldState.UNFOCUSED -> copy(
                unfocusedContainerColor = container, unfocusedIndicatorColor = indicator, unfocusedTextColor = text, unfocusedLabelColor = label,
                unfocusedPlaceholderColor = placeholder, unfocusedLeadingIconColor = leading, unfocusedTrailingIconColor = trailing,
                unfocusedPrefixColor = prefix, unfocusedSuffixColor = suffix, unfocusedSupportingTextColor = supporting
            )
            FieldState.FOCUSED -> copy(
                focusedContainerColor = container, focusedIndicatorColor = indicator, focusedTextColor = text, focusedLabelColor = label,
                focusedPlaceholderColor = placeholder, focusedLeadingIconColor = leading, focusedTrailingIconColor = trailing,
                focusedPrefixColor = prefix, focusedSuffixColor = suffix, focusedSupportingTextColor = supporting
            )
            FieldState.DISABLED -> copy(
                disabledContainerColor = container, disabledIndicatorColor = indicator, disabledTextColor = text, disabledLabelColor = label,
                disabledPlaceholderColor = placeholder, disabledLeadingIconColor = leading, disabledTrailingIconColor = trailing,
                disabledPrefixColor = prefix, disabledSuffixColor = suffix, disabledSupportingTextColor = supporting
            )
            FieldState.ERROR -> copy(
                errorContainerColor = container, errorIndicatorColor = indicator, errorTextColor = text, errorLabelColor = label,
                errorPlaceholderColor = placeholder, errorLeadingIconColor = leading, errorTrailingIconColor = trailing,
                errorPrefixColor = prefix, errorSuffixColor = suffix, errorSupportingTextColor = supporting
            )
        }
    }
    return FieldState.entries.fold(TextFieldColorsSchema()) { colors, state -> colors.with(state) }
}

/** Checks that the shape and the colors of the field [make] builds are the ones it is given, in each of [states]. */
suspend fun TestCase<TileScreen>.theFieldTakesItsShapeAndColors(states: List<FieldState>, make: (FieldState, ShapeSchema?, TextFieldColorsSchema?) -> TileSchema) {
    fun TileScreen.container() = pixels().let { it.at(it.width - 6, it.height / 2) }

    val red = given { ColorSchema.Hex("#FF0000") }

    forEachCase(states) { state ->
        given { show(make(state, null, null)) }

        val default = given { container() }

        case("its own color") {
            whenever { show(make(state, null, fieldColors(red, setOf(FieldPart.CONTAINER), setOf(state)))) }

            then { assertEquals(redColor, container(), "$state") }
        }

        case("the colors of the other states") {
            whenever { show(make(state, null, fieldColors(red, setOf(FieldPart.CONTAINER), FieldState.entries.toSet() - state))) }

            then { assertEquals(default, container(), "$state ignores the colors of the other states") }
        }
    }

    case("the shape") {
        val colors = given { fieldColors(red, setOf(FieldPart.CONTAINER, FieldPart.INDICATOR), setOf(states.first())) }

        val (square, default) = whenever { listOf(ShapeSchema.Rectangle, null).map { looks(make(states.first(), it, colors)).at(0, 0) } }

        then {
            assertEquals(redColor, square)
            assertNotEquals(redColor, default, "the default shape is rounded")
        }
    }
}

/** Whether the tile on screen shows [text] anywhere in it. */
fun TileScreen.shows(text: String): Boolean = onAllNodes(hasText(text), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

/** The node of the field's value. */
val isField = SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText)

/** The value the field on screen has. */
fun TileScreen.fieldValue(): String = node().fetchSemanticsNode().config[SemanticsProperties.EditableText].text

/** Whether the field on screen tells it is in error. */
fun TileScreen.isInError(): Boolean = SemanticsProperties.Error in node().fetchSemanticsNode().config
