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
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.boundsOf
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
        show(picker())
        tapMarch(11)
        assertEquals("2026-03-05", fieldValue())
        assertEquals(emptyList(), harness.ran)

        tapButton("OK")

        assertEquals("2026-03-11", fieldValue())
        assertEquals<List<Pair<String, Any?>>>(listOf("pick" to "2026-03-11", "close" to null), harness.received)
    }

    @Test
    fun aCanceledDayIsForgotten() = tileScreenTest {
        show(picker())
        tapMarch(11)
        tapButton("Cancel")
        update("expanded" to true)

        march(5).assertIsSelected()
        march(11).assertIsNotSelected()
    }

    @Test
    fun nothingCanBeConfirmedUntilADayIsPicked() = tileScreenTest {
        listOf(null, "not a date").forEach {
            show(picker(date = it))
            onNode(hasText("OK") and hasClickAction()).assertIsNotEnabled()
        }
    }

    @Test
    fun theTitleAndTheHeadlineAreMaterialsUnlessSet() = tileScreenTest {
        show(picker())
        assertTrue(shows("Select date") && (shows("Mar 5, 2026") || shows("5 Mar 2026")))

        show(picker().copy(pickerTitle = "Choose a day", pickerHeadline = "Your birthday"))
        assertTrue(shows("Choose a day") && shows("Your birthday"))
        assertFalse(shows("Select date") || shows("Mar 5, 2026") || shows("5 Mar 2026"))
    }

    @Test
    fun theColorsReachTheCalendarAndTheDialog() = tileScreenTest {
        theColorsReachTheCalendar(exact = false) { show(picker().copy(pickerTitle = "HTH", pickerHeadline = "HDH", pickerColors = it)) }

        show(picker())
        assertNull(dialogPixels().boundsOf(redColor))
        show(picker().copy(pickerColors = DatePickerColorsSchema(containerColor = red)))
        assertNotNull(dialogPixels().boundsOf(redColor))
    }

    @Test
    fun theDialogTakesItsShape() = tileScreenTest {
        suspend fun cornerIsFilled(shape: ShapeSchema?): Boolean {
            show(picker().copy(dialogShape = shape, pickerColors = DatePickerColorsSchema(containerColor = red)))
            val pixels = dialogPixels()
            val (left, top) = assertNotNull(pixels.boundsOf(redColor))
            return pixels.at(left, top) == redColor
        }

        assertTrue(cornerIsFilled(ShapeSchema.Rectangle))
        assertFalse(cornerIsFilled(null))
    }

    @Test
    fun theTonalElevationTintsASurfaceColoredDialog() = tileScreenTest {
        suspend fun tinted(dp: Int): PixelMap {
            show(picker().copy(dialogTonalElevation = ElevationSchema.Dp(dp), pickerColors = DatePickerColorsSchema(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE))))
            return dialogPixels()
        }

        assertFalse(tinted(0).sameAs(tinted(12)))
    }

    @Test
    fun theYearRangeLimitsTheYears() = tileScreenTest {
        show(picker().copy(yearRange = DatePickerTileSchema.YearRange(2025, 2027)))
        openYears()
        assertTrue(offersYear(2027))
        assertFalse(offersYear(2028))

        show(picker())
        openYears()
        assertTrue(offersYear(2028))
    }

    @Test
    fun aYearRangeThatEndsBeforeItStartsIsIgnored() = tileScreenTest {
        show(picker().copy(yearRange = DatePickerTileSchema.YearRange(2027, 2025)))

        march(5).assertIsSelected()
    }

    @Test
    fun theDisplayModeIsTheOneItOpensInAndTheToggleCanBeHidden() = tileScreenTest {
        show(picker())
        val fields = onAllNodes(isField).fetchSemanticsNodes().size
        assertTrue(hasModeToggle())
        show(picker().copy(displayMode = DatePickerTileSchema.DisplayMode.PICKER, pickerShowModeToggle = true))
        assertEquals(fields, onAllNodes(isField).fetchSemanticsNodes().size)
        assertTrue(hasModeToggle())

        show(picker().copy(displayMode = DatePickerTileSchema.DisplayMode.INPUT, pickerShowModeToggle = false))
        assertEquals(fields + 1, onAllNodes(isField).fetchSemanticsNodes().size)
        assertFalse(hasModeToggle())
    }

    @Test
    fun theDialogDismissesOnBothWaysUnlessToldNotTo() {
        fun ways(back: Boolean?, outside: Boolean?) = dialogProperties(back, outside).let { it.dismissOnBackPress to it.dismissOnClickOutside }

        assertEquals(true to true, ways(null, null))
        assertEquals(false to true, ways(false, true))
        assertEquals(true to false, ways(true, false))
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAClosedPickerWithTheDefaultLooks() = tileScreenTest {
        val decoded = looks(
            plainPayload(
                "DatePicker",
                """"expanded":false,"selectedDate":"2026-03-05","enabled":true,"kind":"OUTLINED","confirmLabel":"OK","cancelLabel":"Cancel",
                "supportingText":null,"state":"NORMAL","iconStyle":"OUTLINED""""
            )
        )

        assertFalse(isDialogOpen())
        assertTrue(looks(picker(PickerField()).copy(style = wrapStyle)).sameAs(decoded))
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { picker(PickerField(), visibility = it) } }
}
