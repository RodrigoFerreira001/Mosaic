package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TimePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TimePickerTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TimePickerTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")

    private fun picker(
        field: PickerField = PickerField(expanded = true),
        time: String? = "09:30",
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = TimePickerTileSchema(
        id = TILE,
        events = persistentListOf(
            listener("open", EventTriggers.onTimePickerOpen()), listener("pick", EventTriggers.onTimeSelected()),
            listener("close", EventTriggers.onTimePickerClose())
        ),
        style = StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(280), SizeSchema.Behavior.Vertical.Wrap)),
        searchableTerms = null,
        visibility = visibility,
        expanded = field.expanded,
        selectedTime = time.takeUnless { field.empty },
        enabled = field.enabled,
        kind = if (field.filled) TimePickerTileSchema.Kind.FILLED else TimePickerTileSchema.Kind.OUTLINED,
        confirmLabel = "OK",
        cancelLabel = "Cancel",
        supportingText = field.supportingText,
        state = if (field.error) TimePickerTileSchema.State.ERROR else TimePickerTileSchema.State.NORMAL,
        iconStyle = TimePickerTileSchema.Style.OUTLINED,
        label = field.label,
        placeholder = field.placeholder,
        shape = field.shape,
        colors = field.colors,
        dialogDismissOnClickOutside = field.dismissOnClickOutside
    )

    private val field = PickerFieldChecks("09:30") { picker(it) }

    @Test
    fun aTapOpensTheDialogAndEachWayOutClosesItOnce() = tileScreenTest { with(field) { aTapOpensTheDialogAndEachWayOutClosesItOnce() } }

    @Test
    fun confirmingKeepsTheTimeAndTellsIt() = tileScreenTest { with(field) { confirmingKeepsTheValueAndTellsIt() } }

    @Test
    fun aTapOutsideKeepsItOpenWhenToldNotToDismiss() = tileScreenTest { with(field) { aTapOutsideKeepsItOpenWhenToldNotToDismiss() } }

    @Test
    fun aDisabledOneDoesNotOpen() = tileScreenTest { with(field) { aDisabledOneDoesNotOpen() } }

    @Test
    fun theServerOpensAndClosesItWithoutFiringAnything() = tileScreenTest { with(field) { theServerOpensAndClosesItWithoutFiringAnything() } }

    @Test
    fun withoutATimeTheFieldIsEmptyAndThereIsNothingToRead() = tileScreenTest { with(field) { withoutAValueTheFieldIsEmptyAndThereIsNothingToRead() } }

    @Test
    fun theFieldTextsShowOnlyWhenSetAndOnlyTheErrorStateIsAnError() =
        tileScreenTest { with(field) { theFieldTextsShowOnlyWhenSetAndOnlyTheErrorStateIsAnError() } }

    @Test
    fun theShapeAndTheColorsOfTheFieldAreItsOwn() = tileScreenTest { with(field) { theShapeAndTheColorsOfTheFieldAreItsOwn() } }

    @Test
    fun eachIconStyleHasItsOwnGlyph() = tileScreenTest(density = 4f) {
        with(field) { eachIconStyleHasItsOwnGlyph(TimePickerTileSchema.Style.entries, setOf(TimePickerTileSchema.Style.OUTLINED to TimePickerTileSchema.Style.SHARP)) { style, filled -> picker(PickerField(filled = filled)).copy(iconStyle = style) } }
    }

    @Test
    fun withoutATimeOrWithOneThatDoesNotParseItOpensAtMidnight() = tileScreenTest {
        forEachCase(listOf(null, "noon", "9", "a:b", "25:70", "-1:00")) { text ->
            given { show(picker(time = text)) }

            whenever { tapButton("OK") }

            then { assertEquals("00:00", fieldValue(), "$text") }
        }
    }

    @Test
    fun theTimeKeptIsAlwaysTheIsoOneWhateverTheClock() = tileScreenTest {
        forEachCase(mapOf(null to 0, true to 0, false to 1)) { (is24Hour, choices) ->
            given {
                show(picker(time = "21:05").copy(is24Hour = is24Hour))
                assertEquals(choices, onAllNodes(hasText("PM")).fetchSemanticsNodes().size)
            }

            whenever { tapButton("OK") }

            then { assertEquals("21:05", fieldValue()) }
        }

        case("a change to AM") {
            given { show(picker(time = "21:05").copy(is24Hour = false)) }

            whenever {
                onNode(hasText("AM")).performClick()
                waitForIdle()
                tapButton("OK")
            }

            then { assertEquals("09:05", fieldValue()) }
        }
    }

    @Test
    fun theDialogHasATitleOnlyWhenSet() = tileScreenTest {
        given {
            show(picker())
            assertFalse(shows("Set the alarm"))
        }

        whenever { show(picker().copy(dialogTitle = "Set the alarm")) }

        then { assertTrue(shows("Set the alarm")) }
    }

    @Test
    fun theDialogTakesItsColorAndShape() = tileScreenTest {
        suspend fun TileScreen.cornerIsFilled(shape: ShapeSchema?): Boolean {
            show(picker().copy(dialogShape = shape, dialogContainerColor = red))
            val pixels = dialogPixels()
            val (left, top) = assertNotNull(pixels.boundsOf(redColor))
            return pixels.at(left, top) == redColor
        }

        given {
            assertTrue(cornerIsFilled(ShapeSchema.Rectangle))
            assertFalse(cornerIsFilled(null))
        }

        whenever { show(picker()) }

        then { assertNull(dialogPixels().boundsOf(redColor)) }
    }

    @Test
    fun theColorsReachTheClock() = tileScreenTest {
        val table = given {
            listOf(
                TimePickerColorsSchema(clockDialColor = red), TimePickerColorsSchema(selectorColor = red),
                TimePickerColorsSchema(timeSelectorSelectedContainerColor = red), TimePickerColorsSchema(timeSelectorUnselectedContainerColor = red)
            )
        }

        given {
            show(picker())
            assertNull(dialogPixels().boundsOf(redColor))
        }

        forEachCase(table) { colors ->
            whenever { show(picker().copy(pickerColors = colors)) }

            then { assertNotNull(dialogPixels().boundsOf(redColor)) }
        }
    }

    @Test
    fun theHorizontalLayoutIsWiderAndTheDefaultIsVertical() = tileScreenTest {
        suspend fun TileScreen.size(layout: TimePickerTileSchema.LayoutType?): Pair<Int, Int> {
            show(picker().copy(pickerLayoutType = layout, dialogContainerColor = red))
            val (left, top, right, bottom) = assertNotNull(dialogPixels().boundsOf(redColor))
            return right - left to bottom - top
        }

        val vertical = given { size(TimePickerTileSchema.LayoutType.VERTICAL) }

        given { assertEquals(vertical, size(null)) }

        val horizontal = whenever { size(TimePickerTileSchema.LayoutType.HORIZONTAL) }

        then { assertTrue(horizontal.first > vertical.first, "$horizontal $vertical") }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAClosedPickerWithTheDefaultLooks() = tileScreenTest {
        val expected = given { looks(picker(PickerField()).copy(style = wrapStyle)) }

        val decoded = whenever {
            looks(
                plainPayload(
                    "TimePicker",
                    """"expanded":false,"selectedTime":"09:30","enabled":true,"kind":"OUTLINED","confirmLabel":"OK","cancelLabel":"Cancel",
                    "supportingText":null,"state":"NORMAL","iconStyle":"OUTLINED""""
                )
            )
        }

        then {
            assertFalse(isDialogOpen())
            assertTrue(expected.sameAs(decoded))
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { picker(PickerField(), visibility = it) }
    }
}
