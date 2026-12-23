package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import androidx.compose.ui.unit.toSize
import androidx.compose.ui.graphics.Color
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.REQUIRED
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.place
import androidx.compose.foundation.layout.height
import androidx.compose.ui.geometry.Rect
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
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.corner
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.isNotInteractive
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.plainText
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemIconPositionSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WideNavigationRailColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.WideNavigationRailTileSchema
import io.ktor.client.request.header
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class WideNavigationRailTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val surface = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)
    private val primary = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY)

    private fun rail(
        items: List<Destination> = listOf(Destination("a"), Destination("b")),
        selected: String = "a",
        events: List<EventSchema> = emptyList()
    ) = WideNavigationRailTileSchema(
        id = TILE, events = events.toPersistentList(), style = fixedStyle(height = 400), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, selectedItemId = selected,
        items = items.map {
            WideNavigationRailTileSchema.WideNavigationRailItem(it.id, it.icon, it.label, it.enabled, it.badgeText, it.selectedIcon, it.screenId, it.navigatorId)
        }.toPersistentList()
    )

    private val tile = DestinationsTile(::rail, EventTriggers::onNavigationRailItemClick, { (it as WideNavigationRailTileSchema).selectedItemId })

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
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { rail().copy(visibility = it) } }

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
        show(rail(tile.two, events = gestures))
        node().assert(isNotInteractive)
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        show(decodeTile("""{"type":"WideNavigationRail",$REQUIRED,"items":[{"id":"a","icon":{"name":"home"}}],"selectedItemId":"a"}"""))
        node(item("a")).assertIsSelected().assertIsEnabled()
    }

    @Test
    fun theItemsGoDownTheRail() = tileScreenTest {
        show(rail())
        assertTrue(itemPlace("a").bottom <= itemPlace("b").top)
    }

    @Test
    fun updateTilesReachesItsSlots() = tileScreenTest {
        show(rail().copy(header = checkbox("header")))
        listOf("header").forEach {
            node(it).assertIsOff()
            update("checked" to true, id = it)
            node(it).assertIsOn()
        }
    }

    @Test
    fun eachItemColorPaintsOnlyItsPart() = tileScreenTest(density = 2f) {
        eachItemColorPaintsOnlyItsPart(
            reds = listOf(
                RedColor("selectedIconColor", NavigationItemColorsSchema(selectedIconColor = red), setOf(DestinationPart.ICON), setOf(DestinationState.SELECTED)),
                RedColor("selectedTextColor", NavigationItemColorsSchema(selectedTextColor = red), setOf(DestinationPart.LABEL), setOf(DestinationState.SELECTED)),
                RedColor("selectedIndicatorColor", NavigationItemColorsSchema(selectedIndicatorColor = red), setOf(DestinationPart.INDICATOR), setOf(DestinationState.SELECTED)),
                RedColor("unselectedIconColor", NavigationItemColorsSchema(unselectedIconColor = red), setOf(DestinationPart.ICON), setOf(DestinationState.UNSELECTED)),
                RedColor("unselectedTextColor", NavigationItemColorsSchema(unselectedTextColor = red), setOf(DestinationPart.LABEL), setOf(DestinationState.UNSELECTED)),
                RedColor("disabledIconColor", NavigationItemColorsSchema(disabledIconColor = red), setOf(DestinationPart.ICON), setOf(DestinationState.DISABLED)),
                RedColor("disabledTextColor", NavigationItemColorsSchema(disabledTextColor = red), setOf(DestinationPart.LABEL), setOf(DestinationState.DISABLED))
            ),
            make = { items, selected, colors -> rail(items, selected).copy(itemColors = colors) }
        )
    }

    @Test
    fun expandedWidensItAndPutsTheLabelsBesideTheIcons() = tileScreenTest {
        suspend fun shape(expanded: Boolean?): Pair<Int, Boolean> {
            show(rail().copy(expanded = expanded))
            return node().fetchSemanticsNode().size.width to labelIsBesideTheIcon()
        }

        val collapsed = shape(false)
        assertEquals(false, collapsed.second)
        assertEquals(collapsed, shape(null))
        val expanded = shape(true)
        assertTrue(expanded.first > collapsed.first && expanded.second, "$expanded, $collapsed")

        show(rail())
        update("expanded" to true)
        assertEquals(expanded, node().fetchSemanticsNode().size.width to labelIsBesideTheIcon())
        update("expanded" to false)
        assertEquals(collapsed, node().fetchSemanticsNode().size.width to labelIsBesideTheIcon())
        assertEquals(emptyList(), harness.ran)
    }

    private fun TileScreen.labelIsBesideTheIcon(): Boolean = labelPlace().let { it.center.y in itemPlace("a").center.y - 2..itemPlace("a").center.y + 2 }

    private fun TileScreen.labelPlace(): Rect = onNodeWithText("a", useUnmergedTree = true).fetchSemanticsNode().let {
        Rect(it.positionInRoot - node().fetchSemanticsNode().positionInRoot, it.size.toSize())
    }

    @Test
    fun theIconPositionCanBeChosenWhateverTheExpansion() = tileScreenTest {
        show(rail().copy(iconPosition = NavigationItemIconPositionSchema.START))
        assertTrue(labelIsBesideTheIcon())
        show(rail().copy(expanded = true, iconPosition = NavigationItemIconPositionSchema.TOP))
        assertFalse(labelIsBesideTheIcon())
    }

    @Test
    fun theHeaderIsAboveTheItems() = tileScreenTest {
        show(rail().copy(header = checkbox("header")))
        assertTrue(place("header").bottom <= itemPlace("a").top)
    }

    @Test
    fun theArrangementPlacesTheItemsAlongTheRail() = tileScreenTest {
        suspend fun top(arrangement: ArrangementSchema.Vertical?) = show(rail().copy(arrangement = arrangement)).let { itemPlace("a").top }

        assertEquals(top(ArrangementSchema.Vertical.Top), top(null))
        assertTrue(top(ArrangementSchema.HorizontalOrVertical.Center) > top(null) + 40)
        assertTrue(top(ArrangementSchema.Vertical.Bottom) > top(ArrangementSchema.HorizontalOrVertical.Center) + 40)
    }

    @Test
    fun theContentPaddingReplacesTheDefaultOne() = tileScreenTest {
        suspend fun top(padding: Int?) =
            show(rail().copy(contentPadding = padding?.let { PaddingSchema(top = it, end = 0, bottom = 0, start = 0) })).let { itemPlace("a").top }

        assertEquals(60f, top(60) - top(0))
        assertTrue(top(null) > top(0))
    }

    @Test
    fun theContainerTheContentAndTheShapeAreTheGivenOnes() = tileScreenTest {
        val text = rail().copy(header = plainText("text"))
        assertSameColor(themeColor { surface }, looks(text).at(2, 200), "the default container")

        val colored = text.copy(colors = WideNavigationRailColorsSchema(containerColor = primary, contentColor = red))
        assertSameColor(themeColor { primary }, looks(colored).at(2, 200), "the container")
        assertEquals(redColor, label("text").layoutInput.style.color)

        assertEquals(0, looks(colored).corner())
        assertTrue(looks(colored.copy(shape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_LARGE))).corner() > 8)
    }

    @Test
    fun theModalColorsPaintNothing() = tileScreenTest {
        val modal = WideNavigationRailColorsSchema(modalContainerColor = red, modalScrimColor = red, modalContentColor = red)
        assertTrue(looks(rail()).sameAs(looks(rail().copy(colors = modal))))
    }
}
