package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tapOutsidePopup
import dev.catbit.mosaic.client.test.support.valuesReadBy
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TextFieldColorsSchema
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** What the field of a `DatePicker` or a `TimePicker` is given, whatever the picker. */
data class PickerField(
    val expanded: Boolean = false,
    val filled: Boolean = false,
    val enabled: Boolean = true,
    val error: Boolean = false,
    val label: String? = null,
    val placeholder: String? = null,
    val supportingText: String? = null,
    val shape: ShapeSchema? = null,
    val colors: TextFieldColorsSchema? = null,
    val dismissOnClickOutside: Boolean? = null,
    val empty: Boolean = false
)

/** Whether the picker's dialog is on screen. */
fun TileScreen.isDialogOpen(): Boolean = onAllNodes(isDialog()).fetchSemanticsNodes().isNotEmpty()

/** What the picker's dialog shows. */
fun TileScreen.dialogPixels(): PixelMap = onNode(isDialog()).captureToImage().toPixelMap()

/** Taps the button of the dialog called [name]. */
fun TileScreen.tapButton(name: String) {
    onNode(hasText(name) and hasClickAction()).performClick()
    waitForIdle()
}

/** Taps the field, long enough after the last tap for the two not to be a double tap, which selects its text. */
private fun TileScreen.tapField() {
    mainClock.advanceTimeBy(1_000)
    node().performTouchInput { click() }
    waitForIdle()
}

/**
 * The contract the fields of the two pickers share. [make] builds one listening to its opening, choice and closing as
 * `open`, `pick` and `close`, with the buttons `OK` and `Cancel` and, unless [PickerField.empty], the value [value].
 */
class PickerFieldChecks(private val value: String, private val make: (PickerField) -> TileSchema) {

    suspend fun TileScreen.aTapOpensTheDialogAndEachWayOutClosesItOnce() = listOf(false, true).forEach { filled ->
        val waysOut = mapOf<String, TileScreen.() -> Unit>(
            "cancel" to { tapButton("Cancel") },
            "outside" to { tapOutsidePopup(Offset(2f, 2f)); waitForIdle() }
        )
        waysOut.forEach { (name, leave) ->
            show(make(PickerField(filled = filled)))
            assertFalse(isDialogOpen())
            tapField()
            assertTrue(isDialogOpen(), name)

            leave()

            assertFalse(isDialogOpen(), name)
            assertEquals(listOf("open", "close"), harness.ran, name)
            assertEquals(value, fieldValue(), name)
            tapField()
            assertTrue(isDialogOpen(), "it opens again after $name")
        }
    }

    suspend fun TileScreen.confirmingKeepsTheValueAndTellsIt() = listOf(false, true).forEach { filled ->
        show(make(PickerField(filled = filled)))
        val read = valuesReadBy("pick")
        tapField()

        tapButton("OK")

        assertFalse(isDialogOpen())
        assertEquals<List<Pair<String, Any?>>>(listOf("open" to null, "pick" to value, "close" to null), harness.received)
        assertEquals<List<Any?>>(listOf(value), read, "its events already read the chosen value")
    }

    suspend fun TileScreen.aTapOutsideKeepsItOpenWhenToldNotToDismiss() {
        show(make(PickerField(expanded = true, dismissOnClickOutside = false)))
        tapOutsidePopup(Offset(2f, 2f))
        waitForIdle()

        assertTrue(isDialogOpen())
        assertEquals(emptyList(), harness.ran)
    }

    suspend fun TileScreen.aDisabledOneDoesNotOpen() = listOf(false, true).forEach { filled ->
        show(make(PickerField(filled = filled, enabled = false)))
        node().assertIsNotEnabled()
        tapField()

        assertFalse(isDialogOpen())
        assertEquals(emptyList(), harness.ran)
    }

    suspend fun TileScreen.theServerOpensAndClosesItWithoutFiringAnything() {
        show(make(PickerField()))
        update("expanded" to true)
        assertTrue(isDialogOpen())
        update("expanded" to false)
        assertFalse(isDialogOpen())
        assertEquals(emptyList(), harness.ran - "update")
    }

    suspend fun TileScreen.withoutAValueTheFieldIsEmptyAndThereIsNothingToRead() {
        show(make(PickerField(empty = true)))
        val found = mutableListOf<Any?>()
        harness.scripts["ask"] = { found += tilesValueProducer.getValueWithKey(TILE, "value") }
        run(listener("ask", EventTriggers.onClick()))

        assertEquals("", fieldValue())
        assertNull(found.single())
    }

    suspend fun TileScreen.theFieldTextsShowOnlyWhenSetAndOnlyTheErrorStateIsAnError() = listOf(false, true).forEach { filled ->
        show(make(PickerField(filled = filled, empty = true)))
        listOf("When", "Any", "Help").forEach { assertFalse(shows(it), it) }
        assertFalse(isInError())
        node().assert(SemanticsMatcher.keyNotDefined(SemanticsActions.SetText))

        show(make(PickerField(filled = filled, label = "When", supportingText = "Help", error = true)))
        assertTrue(shows("When") && shows("Help"))
        assertTrue(isInError())
        show(make(PickerField(filled = filled, empty = true, placeholder = "Any")))
        assertTrue(shows("Any"))
    }

    suspend fun TileScreen.theShapeAndTheColorsOfTheFieldAreItsOwn() = listOf(false, true).forEach { filled ->
        theFieldTakesItsShapeAndColors(listOf(FieldState.UNFOCUSED, FieldState.DISABLED, FieldState.ERROR)) { state, shape, colors ->
            make(PickerField(filled = filled, enabled = state.enabled, error = state.error, shape = shape, colors = colors))
        }
    }

    /** Draws the field with each of its [styles] of icon, which are all different but for the pairs in [alike], whose glyphs are the same. */
    suspend fun <S> TileScreen.eachIconStyleHasItsOwnGlyph(styles: List<S>, alike: Set<Pair<S, S>> = emptySet(), styled: (S, filled: Boolean) -> TileSchema) = listOf(false, true).forEach { filled ->
        val icons = styles.associateWith { looks(styled(it, filled)) }
        styles.forEachIndexed { index, one ->
            styles.drop(index + 1).forEach { other -> assertEquals((one to other) in alike, icons.getValue(one).sameAs(icons.getValue(other)), "$one $other") }
        }
    }
}
