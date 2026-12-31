package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import dev.catbit.mosaic.client.extensions.dialogProperties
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
import dev.catbit.mosaic.core.data.schemas.tile.style.DatePickerColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DatePickerTileSchema
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DatePickerTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")

    private fun picker(
        field: PickerField = PickerField(expanded = true),
        date: String? = "2026-03-05",
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = DatePickerTileSchema(
        id = TILE,
        events = persistentListOf(
            listener("open", EventTriggers.onDatePickerOpen()), listener("pick", EventTriggers.onDateSelected()),
            listener("close", EventTriggers.onDatePickerClose())
        ),
        style = StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(280), SizeSchema.Behavior.Vertical.Wrap)),
        searchableTerms = null,
        visibility = visibility,
        expanded = field.expanded,
        selectedDate = date.takeUnless { field.empty },
        enabled = field.enabled,
        kind = if (field.filled) DatePickerTileSchema.Kind.FILLED else DatePickerTileSchema.Kind.OUTLINED,
        confirmLabel = "OK",
        cancelLabel = "Cancel",
        supportingText = field.supportingText,
        state = if (field.error) DatePickerTileSchema.State.ERROR else DatePickerTileSchema.State.NORMAL,
        iconStyle = DatePickerTileSchema.Style.OUTLINED,
        label = field.label,
        placeholder = field.placeholder,
        shape = field.shape,
        colors = field.colors,
        dialogDismissOnClickOutside = field.dismissOnClickOutside
    )

    private val field = PickerFieldChecks("2026-03-05") { picker(it) }

    @Test
    fun aTapOpensTheDialogAndEachWayOutClosesItOnce() = tileScreenTest { with(field) { aTapOpensTheDialogAndEachWayOutClosesItOnce() } }

    @Test
    fun confirmingKeepsTheDateAndTellsIt() = tileScreenTest { with(field) { confirmingKeepsTheValueAndTellsIt() } }

    @Test
    fun aTapOutsideKeepsItOpenWhenToldNotToDismiss() = tileScreenTest { with(field) { aTapOutsideKeepsItOpenWhenToldNotToDismiss() } }

    @Test
    fun aDisabledOneDoesNotOpen() = tileScreenTest { with(field) { aDisabledOneDoesNotOpen() } }

    @Test
    fun theServerOpensAndClosesItWithoutFiringAnything() = tileScreenTest { with(field) { theServerOpensAndClosesItWithoutFiringAnything() } }

    @Test
    fun withoutADateTheFieldIsEmptyAndThereIsNothingToRead() = tileScreenTest { with(field) { withoutAValueTheFieldIsEmptyAndThereIsNothingToRead() } }

    @Test
    fun theFieldTextsShowOnlyWhenSetAndOnlyTheErrorStateIsAnError() =
        tileScreenTest { with(field) { theFieldTextsShowOnlyWhenSetAndOnlyTheErrorStateIsAnError() } }

    @Test
    fun theShapeAndTheColorsOfTheFieldAreItsOwn() = tileScreenTest { with(field) { theShapeAndTheColorsOfTheFieldAreItsOwn() } }

    @Test
    fun eachIconStyleHasItsOwnGlyph() = tileScreenTest(density = 4f) {
        with(field) { eachIconStyleHasItsOwnGlyph(DatePickerTileSchema.Style.entries) { style, filled -> picker(PickerField(filled = filled)).copy(iconStyle = style) } }
    }

    @Test
    fun pickingADayChangesTheFieldOnlyOnceConfirmed() = tileScreenTest {
        given {
            show(picker())
            tapMarch(11)
            assertEquals("2026-03-05", fieldValue())
            assertEquals(emptyList(), harness.ran)
        }

        whenever { tapButton("OK") }

        then {
            assertEquals("2026-03-11", fieldValue())
            assertEquals<List<Pair<String, Any?>>>(listOf("pick" to "2026-03-11", "close" to null), harness.received)
        }
    }

    @Test
    fun aCanceledDayIsForgotten() = tileScreenTest {
        given { show(picker()) }

        whenever {
            tapMarch(11)
            tapButton("Cancel")
            update("expanded" to true)
        }

        then {
            march(5).assertIsSelected()
            march(11).assertIsNotSelected()
        }
    }

    @Test
    fun nothingCanBeConfirmedUntilADayIsPicked() = tileScreenTest {
        forEachCase(listOf(null, "not a date")) { text ->
            whenever { show(picker(date = text)) }

            then { onNode(hasText("OK") and hasClickAction()).assertIsNotEnabled() }
        }
    }

    @Test
    fun theTitleAndTheHeadlineAreMaterialsUnlessSet() = tileScreenTest {
        given {
            show(picker())
            assertTrue(shows("Select date") && (shows("Mar 5, 2026") || shows("5 Mar 2026")))
        }

        whenever { show(picker().copy(pickerTitle = "Choose a day", pickerHeadline = "Your birthday")) }

        then {
            assertTrue(shows("Choose a day") && shows("Your birthday"))
            assertFalse(shows("Select date") || shows("Mar 5, 2026") || shows("5 Mar 2026"))
        }
    }

    @Test
    fun theColorsReachTheCalendar() = tileScreenTest {
        theColorsReachTheCalendar(exact = false) { show(picker().copy(pickerTitle = "HTH", pickerHeadline = "HDH", pickerColors = it)) }
    }

    @Test
    fun theContainerColorPaintsTheDialog() = tileScreenTest {
        given {
            show(picker())
            assertNull(dialogPixels().boundsOf(redColor))
        }

        whenever { show(picker().copy(pickerColors = DatePickerColorsSchema(containerColor = red))) }

        then { assertNotNull(dialogPixels().boundsOf(redColor)) }
    }

    @Test
    fun theDialogTakesItsShape() = tileScreenTest {
        suspend fun TileScreen.cornerIsFilled(shape: ShapeSchema?): Boolean {
            show(picker().copy(dialogShape = shape, pickerColors = DatePickerColorsSchema(containerColor = red)))
            val pixels = dialogPixels()
            val (left, top) = assertNotNull(pixels.boundsOf(redColor))
            return pixels.at(left, top) == redColor
        }

        val results = whenever { listOf(cornerIsFilled(ShapeSchema.Rectangle), cornerIsFilled(null)) }

        then { assertEquals(listOf(true, false), results) }
    }

    @Test
    fun theTonalElevationTintsASurfaceColoredDialog() = tileScreenTest {
        suspend fun TileScreen.tinted(dp: Int): PixelMap {
            show(picker().copy(dialogTonalElevation = ElevationSchema.Dp(dp), pickerColors = DatePickerColorsSchema(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE))))
            return dialogPixels()
        }

        val result = whenever { tinted(0).sameAs(tinted(12)) }

        then { assertFalse(result) }
    }

    @Test
    fun theYearRangeLimitsTheYears() = tileScreenTest {
        given {
            show(picker().copy(yearRange = DatePickerTileSchema.YearRange(2025, 2027)))
            openYears()
            assertTrue(offersYear(2027))
            assertFalse(offersYear(2028))
            show(picker())
        }

        whenever { openYears() }

        then { assertTrue(offersYear(2028)) }
    }

    @Test
    fun aYearRangeThatEndsBeforeItStartsIsIgnored() = tileScreenTest {
        whenever { show(picker().copy(yearRange = DatePickerTileSchema.YearRange(2027, 2025))) }

        then { march(5).assertIsSelected() }
    }

    @Test
    fun theDisplayModeIsTheOneItOpensIn() = tileScreenTest {
        given { show(picker()) }

        val fields = given { onAllNodes(isField).fetchSemanticsNodes().size }

        given {
            show(picker().copy(displayMode = DatePickerTileSchema.DisplayMode.PICKER))
            assertEquals(fields, onAllNodes(isField).fetchSemanticsNodes().size, "the calendar, as by default")
        }

        whenever { show(picker().copy(displayMode = DatePickerTileSchema.DisplayMode.INPUT)) }

        then { assertEquals(fields + 1, onAllNodes(isField).fetchSemanticsNodes().size, "the field of the date") }
    }

    @Test
    fun theModeToggleIsThereUnlessItIsHidden() = tileScreenTest {
        forEachCase(mapOf(null to true, true to true, false to false)) { (shown, expected) ->
            whenever { show(picker().copy(pickerShowModeToggle = shown)) }

            then { assertEquals(expected, hasModeToggle(), "showModeToggle $shown") }
        }
    }

    @Test
    fun theDialogDismissesOnBothWaysUnlessToldNotTo() = testCase {
        fun ways(back: Boolean?, outside: Boolean?) = dialogProperties(back, outside).let { it.dismissOnBackPress to it.dismissOnClickOutside }

        val results = whenever { listOf(ways(null, null), ways(false, true), ways(true, false)) }

        then { assertEquals(listOf(true to true, false to true, true to false), results) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAClosedPickerWithTheDefaultLooks() = tileScreenTest {
        val expected = given { looks(picker(PickerField()).copy(style = wrapStyle)) }

        val decoded = whenever {
            looks(
                plainPayload(
                    "DatePicker",
                    """"expanded":false,"selectedDate":"2026-03-05","enabled":true,"kind":"OUTLINED","confirmLabel":"OK","cancelLabel":"Cancel",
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
