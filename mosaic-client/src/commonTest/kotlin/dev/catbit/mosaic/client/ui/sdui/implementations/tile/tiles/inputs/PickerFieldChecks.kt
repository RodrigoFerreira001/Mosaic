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
import dev.catbit.mosaic.test.TestCase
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

    suspend fun TestCase<TileScreen>.aTapOpensTheDialogAndEachWayOutClosesItOnce() {
        val waysOut = given {
            mapOf<String, TileScreen.() -> Unit>(
                "cancel" to { tapButton("Cancel") },
                "outside" to { tapOutsidePopup(Offset(2f, 2f)); waitForIdle() }
            )
        }

        forEachCase(listOf(false, true)) { filled ->
            forEachCase(waysOut) { (name, leave) ->
                case("a tap") {
                    given {
                        show(make(PickerField(filled = filled)))
                        assertFalse(isDialogOpen())
                    }

                    whenever { tapField() }

                    then { assertTrue(isDialogOpen(), name) }
                }

                case("the way out") {
                    whenever { leave() }

                    then {
                        assertFalse(isDialogOpen(), name)
                        assertEquals(listOf("open", "close"), harness.ran, name)
                        assertEquals(value, fieldValue(), name)
                    }
                }

                case("another tap") {
                    whenever { tapField() }

                    then { assertTrue(isDialogOpen(), "it opens again after $name") }
                }
            }
        }
    }

    suspend fun TestCase<TileScreen>.confirmingKeepsTheValueAndTellsIt() {
        forEachCase(listOf(false, true)) { filled ->
            given { show(make(PickerField(filled = filled))) }

            val read = given { valuesReadBy("pick") }

            given { tapField() }

            whenever { tapButton("OK") }

            then {
                assertFalse(isDialogOpen())
                assertEquals<List<Pair<String, Any?>>>(listOf("open" to null, "pick" to value, "close" to null), harness.received)
                assertEquals<List<Any?>>(listOf(value), read, "its events already read the chosen value")
            }
        }
    }

    suspend fun TestCase<TileScreen>.aTapOutsideKeepsItOpenWhenToldNotToDismiss() {
        given { show(make(PickerField(expanded = true, dismissOnClickOutside = false))) }

        whenever {
            tapOutsidePopup(Offset(2f, 2f))
            waitForIdle()
        }

        then {
            assertTrue(isDialogOpen())
            assertEquals(emptyList(), harness.ran)
        }
    }

    suspend fun TestCase<TileScreen>.aDisabledOneDoesNotOpen() {
        forEachCase(listOf(false, true)) { filled ->
            given {
                show(make(PickerField(filled = filled, enabled = false)))
                node().assertIsNotEnabled()
            }

            whenever { tapField() }

            then {
                assertFalse(isDialogOpen())
                assertEquals(emptyList(), harness.ran)
            }
        }
    }

    suspend fun TestCase<TileScreen>.theServerOpensAndClosesItWithoutFiringAnything() {
        case("the server opens it") {
            given { show(make(PickerField())) }

            whenever { update("expanded" to true) }

            then { assertTrue(isDialogOpen()) }
        }

        case("the server closes it") {
            whenever { update("expanded" to false) }

            then {
                assertFalse(isDialogOpen())
                assertEquals(emptyList(), harness.ran - "update")
            }
        }
    }

    suspend fun TestCase<TileScreen>.withoutAValueTheFieldIsEmptyAndThereIsNothingToRead() {
        given { show(make(PickerField(empty = true))) }

        val found = given { mutableListOf<Any?>() }

        whenever {
            harness.scripts["ask"] = { found += tilesValueProducer.getValueWithKey(TILE, "value") }
            run(listener("ask", EventTriggers.onClick()))
        }

        then {
            assertEquals("", fieldValue())
            assertNull(found.single())
        }
    }

    suspend fun TestCase<TileScreen>.theFieldTextsShowOnlyWhenSetAndOnlyTheErrorStateIsAnError() {
        forEachCase(listOf(false, true)) { filled ->
            case("without texts") {
                whenever { show(make(PickerField(filled = filled, empty = true))) }

                then {
                    listOf("When", "Any", "Help").forEach { assertFalse(shows(it), it) }
                    assertFalse(isInError())
                    node().assert(SemanticsMatcher.keyNotDefined(SemanticsActions.SetText))
                }
            }

            case("in error, with its texts") {
                whenever { show(make(PickerField(filled = filled, label = "When", supportingText = "Help", error = true))) }

                then {
                    assertTrue(shows("When") && shows("Help"))
                    assertTrue(isInError())
                }
            }

            case("empty, with a placeholder") {
                whenever { show(make(PickerField(filled = filled, empty = true, placeholder = "Any"))) }

                then { assertTrue(shows("Any")) }
            }
        }
    }

    suspend fun TestCase<TileScreen>.theShapeAndTheColorsOfTheFieldAreItsOwn() {
        forEachCase(listOf(false, true)) { filled ->
            theFieldTakesItsShapeAndColors(listOf(FieldState.UNFOCUSED, FieldState.DISABLED, FieldState.ERROR)) { state, shape, colors ->
                make(PickerField(filled = filled, enabled = state.enabled, error = state.error, shape = shape, colors = colors))
            }
        }
    }

    /** Draws the field with each of its [styles] of icon, which are all different but for the pairs in [alike], whose glyphs are the same. */
    suspend fun <S> TestCase<TileScreen>.eachIconStyleHasItsOwnGlyph(styles: List<S>, alike: Set<Pair<S, S>> = emptySet(), styled: (S, filled: Boolean) -> TileSchema) {
        forEachCase(listOf(false, true)) { filled ->
            val icons = whenever { styles.associateWith { looks(styled(it, filled)) } }

            then {
                styles.forEachIndexed { index, one ->
                    styles.drop(index + 1).forEach { other -> assertEquals((one to other) in alike, icons.getValue(one).sameAs(icons.getValue(other)), "$one $other") }
                }
            }
        }
    }
}
