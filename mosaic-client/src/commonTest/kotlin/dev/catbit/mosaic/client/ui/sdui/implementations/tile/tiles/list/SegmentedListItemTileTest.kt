package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list

import androidx.compose.foundation.layout.Row
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.SegmentedListItemTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.toPersistentList

@OptIn(ExperimentalTestApi::class)
class SegmentedListItemTileTest : PlatformUiTest() {

    private fun row(row: Row = Row()): TileSchema = SegmentedListItemTileSchema(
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
        shapes = row.shapes ?: ListItemShapesSchema(),
        colors = row.colors,
        elevation = row.elevation,
        enabled = row.enabled,
        selected = row.selected,
        checked = row.checked,
        verticalAlignment = row.verticalAlignment,
        contentPadding = row.contentPadding,
        onLongClickLabel = row.onLongClickLabel
    )

    private fun slotsOf(tile: TileSchema?) = (tile as SegmentedListItemTileSchema).let { listOf(it.leading, it.overline, it.headline, it.supporting, it.trailing) }

    private fun checkedOf(tile: TileSchema?) = (tile as SegmentedListItemTileSchema).checked

    @Test
    fun theSlotsAreAroundTheHeadlineAndOneLeftOutTakesNoSpace() = tileScreenTest {
        theSlotsAreAroundTheHeadline(::row)
    }

    @Test
    fun theSlotsAreTilesOfTheirOwn() = tileScreenTest {
        theSlotsAreTilesOfTheirOwn(::slotsOf, ::row)
    }

    @Test
    fun eachStateHasItsDefaultLooks() = tileScreenTest {
        eachStateHasItsDefaultLooks(::row)
    }

    @Test
    fun eachColorPaintsOnlyItsPartInARowThatIsNotSelected() = tileScreenTest { eachRowColorPaintsOnlyItsPart(plainStates, ::row) }

    @Test
    fun eachColorPaintsOnlyItsPartInASelectedRow() = tileScreenTest { eachRowColorPaintsOnlyItsPart(selectedStates, ::row) }

    @Test
    fun eachColorPaintsOnlyItsPartInADisabledRow() = tileScreenTest { eachRowColorPaintsOnlyItsPart(disabledStates, ::row) }

    @Test
    fun eachInteractionAndBeingSelectedHaveTheirOwnShape() = tileScreenTest {
        eachInteractionHasItsOwnShape(::row)
    }

    @Test
    fun theElevationIsItsShadow() = tileScreenTest {
        theElevationIsItsShadow(::row)
    }

    @Test
    fun theContentPaddingIsTheSpaceAroundTheSlots() = tileScreenTest {
        theContentPaddingIsTheSpaceAroundTheSlots(::row)
    }

    @Test
    fun theSideSlotsAreAlignedAsToldOrByTheHeightOfTheRow() = tileScreenTest {
        theSideSlotsAreAligned(::row)
    }

    @Test
    fun itFiresTheGesturesItDeclares() = tileScreenTest {
        firesItsGesturesInBothForms(::row)
    }

    @Test
    fun aToggleableRowExposesWhetherItIsChecked() = tileScreenTest {
        exposesWhetherItIsChecked(::row)
    }

    @Test
    fun aToggleableRowFlipsAndThenTells() = tileScreenTest {
        flipsAndThenTells(::checkedOf, ::row)
    }

    @Test
    fun anEventCanRefuseTheCheck() = tileScreenTest {
        anEventCanRefuseTheCheck(::row)
    }

    @Test
    fun aDisabledRowIgnoresTheUser() = tileScreenTest {
        isDisabledInEveryForm(::row)
    }

    @Test
    fun theLongPressHasItsLabel() = tileScreenTest {
        theLongPressHasItsLabel(::row)
    }

    @Test
    fun withoutEventsItOffersATapThatDoesNothing() = tileScreenTest {
        given { show(row(Row(events = emptyList()))) }

        whenever {
            node().assertHasClickAction().performTouchInput { click() }
            waitForIdle()
        }

        then { assertEquals(emptyList(), harness.fired) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAPlainSegment() = tileScreenTest {
        val expected = given { looks(row(Row(events = emptyList(), slots = false, style = wrapStyle))) }

        val decoded = whenever { looks(rowPayload("SegmentedListItem", ""","shapes":{}""")) }

        then {
            node().assertHasClickAction()
            assertTrue(decoded.sameAs(expected))
            assertEquals(themeColor { surface }, decoded.at(decoded.width / 2, 2))
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        case("interactive") { followsTheBaseContract { row(Row(visibility = it)) } }
        case("without events") { followsTheBaseContract { row(Row(events = emptyList(), visibility = it)) } }
    }
}
