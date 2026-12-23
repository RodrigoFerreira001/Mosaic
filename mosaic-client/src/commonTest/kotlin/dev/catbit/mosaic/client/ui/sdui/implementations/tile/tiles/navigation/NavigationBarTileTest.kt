package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import androidx.compose.ui.graphics.Color
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.REQUIRED
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import androidx.compose.foundation.layout.width
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.isNotInteractive
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationBarItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationBarTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class NavigationBarTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val surface = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)
    private val primary = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY)

    private fun bar(
        items: List<Destination> = listOf(Destination("a"), Destination("b")),
        selected: String = "a",
        events: List<EventSchema> = emptyList()
    ) = NavigationBarTileSchema(
        id = TILE, events = events.toPersistentList(), style = fixedStyle(width = 400), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, selectedItemId = selected,
        items = items.map {
            NavigationBarTileSchema.NavigationBarItem(it.id, it.icon, it.label, it.enabled, it.badgeText, it.selectedIcon, it.screenId, it.navigatorId)
        }.toPersistentList()
    )

    private val tile = DestinationsTile(::bar, EventTriggers::onNavigationBarItemClick, { (it as NavigationBarTileSchema).selectedItemId })

    @Test
    fun aTapSelectsAndTells() = tileScreenTest { aTapSelectsAndTells(tile) }

    @Test
    fun anEventOfTheTapDecidesTheSelection() = tileScreenTest { anEventOfTheTapDecidesTheSelection(tile) }

    @Test
    fun aDisabledItemDoesNothing() = tileScreenTest { aDisabledItemDoesNothing(tile) }

    @Test
    fun theBadgeIsNothingADotOrAText() = tileScreenTest { theBadgeIsNothingADotOrAText(tile) }

    @Test
    fun theSelectedItemHasItsOwnIcon() = tileScreenTest(density = 2f) { theSelectedItemHasItsOwnIcon(tile) }

    @Test
    fun theSelectionFollowsTheNavigator() = tileScreenTest { theSelectionFollowsTheNavigator(tile) }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { bar().copy(visibility = it) } }

    @Test
    fun aSelectedItemThatIsNotThereSelectsNone() = tileScreenTest {
        show(tile.make(tile.two, selected = "gone"))
        onlySelected("gone")
    }

    @Test
    fun aLabelLeftOutIsNotDrawn() = tileScreenTest {
        show(tile.make(listOf(Destination("a", label = null), Destination("b"))))
        onNodeWithText("a", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithText("b", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun itHasNoGestureOfItsOwn() = tileScreenTest {
        show(bar(tile.two, events = gestures))
        node().assert(isNotInteractive)
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        show(decodeTile("""{"type":"NavigationBar",$REQUIRED,"items":[{"id":"a","icon":{"name":"home"}}],"selectedItemId":"a"}"""))
        node(item("a")).assertIsSelected().assertIsEnabled()
    }

    @Test
    fun theItemsShareTheWidth() = tileScreenTest { theItemsShareTheWidth({ bar().copy(style = it) }) { (it - 8f) / 2 } }

    @Test
    fun eachItemColorPaintsOnlyItsPart() = tileScreenTest(density = 2f) {
        eachItemColorPaintsOnlyItsPart(
            reds = listOf(
                RedColor("selectedIconColor", NavigationBarItemColorsSchema(selectedIconColor = red), setOf(DestinationPart.ICON), setOf(DestinationState.SELECTED)),
                RedColor("selectedTextColor", NavigationBarItemColorsSchema(selectedTextColor = red), setOf(DestinationPart.LABEL), setOf(DestinationState.SELECTED)),
                RedColor("indicatorColor", NavigationBarItemColorsSchema(indicatorColor = red), setOf(DestinationPart.INDICATOR), setOf(DestinationState.SELECTED)),
                RedColor("unselectedIconColor", NavigationBarItemColorsSchema(unselectedIconColor = red), setOf(DestinationPart.ICON), setOf(DestinationState.UNSELECTED)),
                RedColor("unselectedTextColor", NavigationBarItemColorsSchema(unselectedTextColor = red), setOf(DestinationPart.LABEL), setOf(DestinationState.UNSELECTED)),
                RedColor("disabledIconColor", NavigationBarItemColorsSchema(disabledIconColor = red), setOf(DestinationPart.ICON), setOf(DestinationState.DISABLED)),
                RedColor("disabledTextColor", NavigationBarItemColorsSchema(disabledTextColor = red), setOf(DestinationPart.LABEL), setOf(DestinationState.DISABLED))
            ),
            make = { items, selected, colors -> bar(items, selected).copy(colors = colors) }
        )
    }

    @Test
    fun alwaysShowLabelFalseLeavesOnlyTheLabelOfTheSelectedItem() = tileScreenTest {
        val colors = NavigationBarItemColorsSchema(unselectedTextColor = red, selectedTextColor = red)
        suspend fun shown(always: Boolean?): List<Boolean> {
            show(bar().copy(alwaysShowLabel = always, colors = colors))
            return listOf("a", "b").map { pixels(item(it)).reddish() > 0 }
        }

        assertEquals(listOf(true, true), shown(null))
        assertEquals(listOf(true, true), shown(true))
        assertEquals(listOf(true, false), shown(false))
    }

    @Test
    fun theContainerTakesItsColorAndTheTonalElevationTintsOnlyASurfaceOne() = tileScreenTest {
        assertSameColor(themeColor { surfaceContainer }, looks(bar()).at(2, 2), "the default container")
        assertEquals(redColor, looks(bar().copy(containerColor = red)).at(2, 2))

        val raised = bar().copy(tonalElevation = ElevationSchema.Dp(12))
        assertFalse(looks(bar().copy(containerColor = surface)).at(2, 2) == looks(raised.copy(containerColor = surface)).at(2, 2))
        assertEquals(redColor, looks(raised.copy(containerColor = red)).at(2, 2))
    }

    @Test
    fun theContentColorPaintsNothingOfTheItems() = tileScreenTest {
        assertTrue(looks(bar()).sameAs(looks(bar().copy(contentColor = red))))
    }
}
