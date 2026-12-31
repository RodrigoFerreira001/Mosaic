package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import androidx.compose.ui.graphics.Color
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.REQUIRED
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.place
import androidx.compose.foundation.layout.height
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.isNotInteractive
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.plainText
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationRailItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationRailTileSchema
import io.ktor.client.request.header
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NavigationRailTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val surface = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)
    private val primary = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY)

    private fun rail(
        items: List<Destination> = listOf(Destination("a"), Destination("b")),
        selected: String = "a",
        events: List<EventSchema> = emptyList()
    ) = NavigationRailTileSchema(
        id = TILE, events = events.toPersistentList(), style = fixedStyle(height = 400), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, selectedItemId = selected,
        items = items.map {
            NavigationRailTileSchema.NavigationRailItem(it.id, it.icon, it.label, it.enabled, it.badgeText, it.selectedIcon, it.screenId, it.navigatorId)
        }.toPersistentList()
    )

    private val tile = DestinationsTile(::rail, EventTriggers::onNavigationRailItemClick, { (it as NavigationRailTileSchema).selectedItemId })

    @Test
    fun aTapSelectsAndTells() = tileScreenTest {
        aTapSelectsAndTells(tile)
    }

    @Test
    fun anEventOfTheTapDecidesTheSelection() = tileScreenTest {
        anEventOfTheTapDecidesTheSelection(tile)
    }

    @Test
    fun aDisabledItemDoesNothing() = tileScreenTest {
        aDisabledItemDoesNothing(tile)
    }

    @Test
    fun theBadgeIsNothingADotOrAText() = tileScreenTest {
        theBadgeIsNothingADotOrAText(tile)
    }

    @Test
    fun theSelectedItemHasItsOwnIcon() = tileScreenTest(density = 2f) {
        theSelectedItemHasItsOwnIcon(tile)
    }

    @Test
    fun theSelectionFollowsTheNavigator() = tileScreenTest { theSelectionFollowsTheNavigator(tile) }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { rail().copy(visibility = it) }
    }

    @Test
    fun aSelectedItemThatIsNotThereSelectsNone() = tileScreenTest {
        whenever { show(tile.make(tile.two, selected = "gone")) }

        then { onlySelected("gone") }
    }

    @Test
    fun aLabelLeftOutIsNotDrawn() = tileScreenTest {
        whenever { show(tile.make(listOf(Destination("a", label = null), Destination("b")))) }

        then {
            onNodeWithText("a", useUnmergedTree = true).assertDoesNotExist()
            onNodeWithText("b", useUnmergedTree = true).assertIsDisplayed()
        }
    }

    @Test
    fun itHasNoGestureOfItsOwn() = tileScreenTest {
        whenever { show(rail(tile.two, events = gestures)) }

        then { node().assert(isNotInteractive) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        whenever { show(decodeTile("""{"type":"NavigationRail",$REQUIRED,"items":[{"id":"a","icon":{"name":"home"}}],"selectedItemId":"a"}""")) }

        then { node(item("a")).assertIsSelected().assertIsEnabled() }
    }

    @Test
    fun theItemsGoDownTheRail() = tileScreenTest {
        whenever { show(rail()) }

        then { assertTrue(itemPlace("a").bottom <= itemPlace("b").top) }
    }

    @Test
    fun updateTilesReachesItsSlots() = tileScreenTest {
        given { show(rail().copy(header = checkbox("header"), footer = checkbox("footer"))) }

        forEachCase(listOf("header", "footer")) { slot ->
            given { node(slot).assertIsOff() }

            whenever { update("checked" to true, id = slot) }

            then { node(slot).assertIsOn() }
        }
    }

    @Test
    fun eachItemColorPaintsOnlyItsPart() = tileScreenTest(density = 2f) {
        eachItemColorPaintsOnlyItsPart(
            reds = listOf(
                RedColor("selectedIconColor", NavigationRailItemColorsSchema(selectedIconColor = red), setOf(DestinationPart.ICON), setOf(DestinationState.SELECTED)),
                RedColor("selectedTextColor", NavigationRailItemColorsSchema(selectedTextColor = red), setOf(DestinationPart.LABEL), setOf(DestinationState.SELECTED)),
                RedColor("indicatorColor", NavigationRailItemColorsSchema(indicatorColor = red), setOf(DestinationPart.INDICATOR), setOf(DestinationState.SELECTED)),
                RedColor("unselectedIconColor", NavigationRailItemColorsSchema(unselectedIconColor = red), setOf(DestinationPart.ICON), setOf(DestinationState.UNSELECTED)),
                RedColor("unselectedTextColor", NavigationRailItemColorsSchema(unselectedTextColor = red), setOf(DestinationPart.LABEL), setOf(DestinationState.UNSELECTED)),
                RedColor("disabledIconColor", NavigationRailItemColorsSchema(disabledIconColor = red), setOf(DestinationPart.ICON), setOf(DestinationState.DISABLED)),
                RedColor("disabledTextColor", NavigationRailItemColorsSchema(disabledTextColor = red), setOf(DestinationPart.LABEL), setOf(DestinationState.DISABLED))
            ),
            make = { items, selected, colors -> rail(items, selected).copy(colors = colors) }
        )
    }

    @Test
    fun alwaysShowLabelFalseLeavesOnlyTheLabelOfTheSelectedItem() = tileScreenTest {
        val colors = given { NavigationRailItemColorsSchema(unselectedTextColor = red, selectedTextColor = red) }

        forEachCase(mapOf(null to listOf(true, true), true to listOf(true, true), false to listOf(true, false))) { (always, expected) ->
            whenever { show(rail().copy(alwaysShowLabel = always, colors = colors)) }

            then { assertEquals(expected, listOf("a", "b").map { pixels(item(it)).reddish() > 0 }) }
        }
    }

    @Test
    fun theHeaderIsAboveTheItemsAndTheFooterAtTheBottom() = tileScreenTest {
        whenever { show(rail().copy(header = checkbox("header"), footer = checkbox("footer"))) }

        then {
            assertTrue(place("header").bottom <= itemPlace("a").top)
            assertTrue(place("footer").top > itemPlace("b").bottom)
            assertTrue(place("footer").bottom > 370, "${place("footer")}")
        }
    }

    @Test
    fun theContainerAndTheContentTakeTheirColors() = tileScreenTest {
        val text = given { rail().copy(header = plainText("text")) }

        given {
            assertSameColor(themeColor { surface }, looks(text).at(6, 12), "the default container")
            assertSameColor(themeColor { onSurface }, label("text").layoutInput.style.color, "the default content")
            assertSameColor(themeColor { primary }, looks(text.copy(containerColor = primary)).at(6, 12), "the container")
            assertSameColor(themeColor { onPrimary }, label("text").layoutInput.style.color, "the content that goes with it")
        }

        whenever { show(text.copy(containerColor = primary, contentColor = red)) }

        then { assertEquals(redColor, label("text").layoutInput.style.color) }
    }

    @Test
    fun theRailKeepsAMarginAroundItself() = tileScreenTest {
        val pixels = whenever { looks(rail().copy(containerColor = red)) }

        then { assertEquals(listOf(4, 8, pixels.width - 5, pixels.height - 9), pixels.boundsOf(redColor)) }
    }
}
