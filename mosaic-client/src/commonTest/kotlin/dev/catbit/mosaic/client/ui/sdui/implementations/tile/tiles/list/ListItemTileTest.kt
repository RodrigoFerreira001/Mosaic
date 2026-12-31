package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.checkListeners
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.isNotInteractive
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.shadowOf
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.ListItemTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.collections.immutable.toPersistentList

@OptIn(ExperimentalTestApi::class)
class ListItemTileTest : PlatformUiTest() {

    private fun row(row: Row = Row()): TileSchema = ListItemTileSchema(
        id = TILE,
        events = row.events.toPersistentList(),
        style = row.style,
        searchableTerms = null,
        visibility = row.visibility,
        headline = plainText("Headline"),
        overline = row.slot("Overline"),
        supporting = row.supporting ?: row.slot("Supporting"),
        leading = row.leading ?: row.slot("Lead"),
        trailing = row.trailing ?: row.slot("Trail"),
        shapes = row.shapes,
        colors = row.colors,
        elevation = row.elevation,
        enabled = row.enabled,
        selected = row.selected,
        checked = row.checked,
        verticalAlignment = row.verticalAlignment,
        contentPadding = row.contentPadding,
        onLongClickLabel = row.onLongClickLabel
    )

    private fun slotsOf(tile: TileSchema?) = (tile as ListItemTileSchema).let { listOf(it.leading, it.overline, it.headline, it.supporting, it.trailing) }

    private fun checkedOf(tile: TileSchema?) = (tile as ListItemTileSchema).checked

    @Test
    fun theSlotsAreAroundTheHeadlineAndOneLeftOutTakesNoSpace() = tileScreenTest { theSlotsAreAroundTheHeadline(::row) }

    @Test
    fun theSlotsAreTilesOfTheirOwn() = tileScreenTest { theSlotsAreTilesOfTheirOwn(::slotsOf, ::row) }

    @Test
    fun eachStateHasItsDefaultLooks() = tileScreenTest { eachStateHasItsDefaultLooks(::row) }

    @Test
    fun eachColorPaintsOnlyItsPartInARowThatIsNotSelected() = tileScreenTest { eachRowColorPaintsOnlyItsPart(plainStates, ::row) }

    @Test
    fun eachColorPaintsOnlyItsPartInASelectedRow() = tileScreenTest { eachRowColorPaintsOnlyItsPart(selectedStates, ::row) }

    @Test
    fun eachColorPaintsOnlyItsPartInADisabledRow() = tileScreenTest { eachRowColorPaintsOnlyItsPart(disabledStates, ::row) }

    @Test
    fun eachInteractionAndBeingSelectedHaveTheirOwnShape() = tileScreenTest { eachInteractionHasItsOwnShape(::row) }

    @Test
    fun theElevationIsItsShadow() = tileScreenTest { theElevationIsItsShadow(::row) }

    @Test
    fun theContentPaddingIsTheSpaceAroundTheSlots() = tileScreenTest { theContentPaddingIsTheSpaceAroundTheSlots(::row) }

    @Test
    fun theSideSlotsAreAlignedAsToldOrByTheHeightOfTheRow() = tileScreenTest { theSideSlotsAreAligned(::row) }

    @Test
    fun itFiresTheGesturesItDeclares() = tileScreenTest { firesItsGesturesInBothForms(::row) }

    @Test
    fun aToggleableRowExposesWhetherItIsChecked() = tileScreenTest { exposesWhetherItIsChecked(::row) }

    @Test
    fun aToggleableRowFlipsAndThenTells() = tileScreenTest { flipsAndThenTells(::checkedOf, ::row) }

    @Test
    fun anEventCanRefuseTheCheck() = tileScreenTest { anEventCanRefuseTheCheck(::row) }

    @Test
    fun aDisabledRowIgnoresTheUser() = tileScreenTest { isDisabledInEveryForm(::row) }

    @Test
    fun theLongPressHasItsLabel() = tileScreenTest { theLongPressHasItsLabel(::row) }

    @Test
    fun withNoGestureAndNoStateItIsNotInteractive() = tileScreenTest {
        show(row(Row(events = checkListeners)))
        node().assert(isNotInteractive).performTouchInput { click() }
        waitForIdle()
        assertEquals(emptyList(), harness.ran)

        listOf(Row(events = clickListeners.take(1)), Row(events = clickListeners.drop(1)), Row(events = emptyList(), selected = false), Row(events = emptyList(), checked = false)).forEach {
            show(row(it))
            node().assertHasClickAction()
        }
    }

    @Test
    fun theStableFormHasOnlyThePlainColorsAndElevations() = tileScreenTest {
        fun stable(colors: ListItemColorsSchema? = null) = row(Row(events = emptyList(), colors = colors))
        val plain = setOf("containerColor", "contentColor", "leadingContentColor", "trailingContentColor", "overlineContentColor", "supportingContentColor")
        val reds = rowReds.map { RedColor(it.name, it.colors, it.parts, if (it.name in plain) setOf(Unit) else emptySet()) }

        eachColorPaintsOnlyItsPart(listOf(Unit), reds, { rowColors() }) { _, colors -> stable(colors) }
    }

    @Test
    fun theStableFormTintsAndRaisesWhatTheInteractiveOnesIgnore() = tileScreenTest {
        val high = ElevationSchema.Dp(12)
        fun elevated(events: List<EventSchema>, tonal: ElevationSchema?, shadow: ElevationSchema?) =
            (row(Row(events, slots = false, style = fixedStyle(width = 160))) as ListItemTileSchema).copy(tonalElevation = tonal, shadowElevation = shadow)

        assertFalse(looks(elevated(emptyList(), high, null)).sameAs(looks(elevated(emptyList(), null, null))))
        assertEquals(0, shadowOf(elevated(emptyList(), high, null)))
        assertTrue(shadowOf(elevated(emptyList(), null, high)) > 0)
        assertTrue(looks(elevated(clickListeners, high, null)).sameAs(looks(elevated(clickListeners, null, null))))
        assertEquals(0, shadowOf(elevated(clickListeners, null, high)))
    }

    @Test
    fun theStableFormIgnoresWhatIsOfTheInteractiveOnes() = tileScreenTest {
        val plain = Row(events = emptyList())
        val dressed = plain.copy(
            enabled = false, shapes = ListItemShapesSchema(shape = ShapeSchema.Circle), elevation = ListItemElevationSchema(ElevationSchema.Dp(12)),
            verticalAlignment = AlignmentSchema.Vertical.Bottom, contentPadding = PaddingSchema(40, 40, 40, 40), onLongClickLabel = "Show more"
        )

        assertTrue(looks(row(plain)).sameAs(looks(row(dressed))))
        node().assert(isNotInteractive)
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAPlainRow() = tileScreenTest {
        val decoded = looks(rowPayload("ListItem"))
        node().assert(isNotInteractive)

        assertTrue(decoded.sameAs(looks(row(Row(events = emptyList(), slots = false, style = wrapStyle)))))
        assertEquals(themeColor { surface }, decoded.at(2, 2))
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { row(Row(visibility = it)) }
        followsTheBaseContract { row(Row(events = emptyList(), visibility = it)) }
    }
}
