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
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
        whenever {
            show(decodeTile("""{"type":"WideNavigationRail",$REQUIRED,"items":[{"id":"a","icon":{"name":"home"}}],"selectedItemId":"a"}"""))
        }

        then { node(item("a")).assertIsSelected().assertIsEnabled() }
    }

    @Test
    fun theItemsGoDownTheRail() = tileScreenTest {
        whenever { show(rail()) }

        then { assertTrue(itemPlace("a").bottom <= itemPlace("b").top) }
    }

    @Test
    fun updateTilesReachesItsSlots() = tileScreenTest {
        given { show(rail().copy(header = checkbox("header"))) }

        forEachCase(listOf("header")) { slot ->
            given { node(slot).assertIsOff() }

            whenever { update("checked" to true, id = slot) }

            then { node(slot).assertIsOn() }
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
        fun TileScreen.shape() = node().fetchSemanticsNode().size.width to labelIsBesideTheIcon()

        val (collapsed, omitted, expanded) = given {
            listOf(false, null, true).map {
                show(rail().copy(expanded = it))
                shape()
            }
        }

        case("as declared") {
            whenever { show(rail()) }

            then {
                assertEquals(false, collapsed.second)
                assertEquals(collapsed, omitted)
                assertEquals(collapsed, shape())
                assertTrue(expanded.first > collapsed.first && expanded.second, "$expanded, $collapsed")
            }
        }

        forEachCase(mapOf(true to expanded, false to collapsed)) { (value, expected) ->
            whenever { update("expanded" to value) }

            then {
                assertEquals(expected, shape())
                assertEquals(emptyList(), harness.ran)
            }
        }
    }

    private fun TileScreen.labelIsBesideTheIcon(): Boolean = labelPlace().let { it.center.y in itemPlace("a").center.y - 2..itemPlace("a").center.y + 2 }

    private fun TileScreen.labelPlace(): Rect = onNodeWithText("a", useUnmergedTree = true).fetchSemanticsNode().let {
        Rect(it.positionInRoot - node().fetchSemanticsNode().positionInRoot, it.size.toSize())
    }

    @Test
    fun theIconPositionCanBeChosenWhateverTheExpansion() = tileScreenTest {
        given {
            show(rail().copy(iconPosition = NavigationItemIconPositionSchema.START))
            assertTrue(labelIsBesideTheIcon())
        }

        whenever { show(rail().copy(expanded = true, iconPosition = NavigationItemIconPositionSchema.TOP)) }

        then { assertFalse(labelIsBesideTheIcon()) }
    }

    @Test
    fun theHeaderIsAboveTheItems() = tileScreenTest {
        whenever { show(rail().copy(header = checkbox("header"))) }

        then { assertTrue(place("header").bottom <= itemPlace("a").top) }
    }

    @Test
    fun theArrangementPlacesTheItemsAlongTheRail() = tileScreenTest {
        suspend fun TileScreen.top(arrangement: ArrangementSchema.Vertical?) = show(rail().copy(arrangement = arrangement)).let { itemPlace("a").top }

        val results = whenever {
            listOf(
                top(null),
                top(ArrangementSchema.HorizontalOrVertical.Center) > top(null) + 40,
                top(ArrangementSchema.Vertical.Bottom) > top(ArrangementSchema.HorizontalOrVertical.Center) + 40
            )
        }

        then { assertEquals(listOf(top(ArrangementSchema.Vertical.Top), true, true), results) }
    }

    @Test
    fun theContentPaddingReplacesTheDefaultOne() = tileScreenTest {
        suspend fun TileScreen.top(padding: Int?) =
            show(rail().copy(contentPadding = padding?.let { PaddingSchema(top = it, end = 0, bottom = 0, start = 0) })).let { itemPlace("a").top }

        val results = whenever { listOf(top(60) - top(0), top(null) > top(0)) }

        then { assertEquals(listOf(60f, true), results) }
    }

    @Test
    fun theContainerTheContentAndTheShapeAreTheGivenOnes() = tileScreenTest {
        val text = given { rail().copy(header = plainText("text")) }

        val colored = given { text.copy(colors = WideNavigationRailColorsSchema(containerColor = primary, contentColor = red)) }

        case("the default container") {
            val drawn = whenever { looks(text) }

            then { assertSameColor(themeColor { surface }, drawn.at(2, 200), "the container") }
        }

        case("the colors") {
            val drawn = whenever { looks(colored) }

            then {
                assertSameColor(themeColor { primary }, drawn.at(2, 200), "the container")
                assertEquals(redColor, label("text").layoutInput.style.color)
                assertEquals(0, drawn.corner())
            }
        }

        case("the shape") {
            val drawn = whenever { looks(colored.copy(shape = ShapeSchema.Theme(ShapeSchema.Theme.Shape.EXTRA_LARGE))) }

            then { assertTrue(drawn.corner() > 8) }
        }
    }

    @Test
    fun theModalColorsPaintNothing() = tileScreenTest {
        val modal = given { WideNavigationRailColorsSchema(modalContainerColor = red, modalScrimColor = red, modalContentColor = red) }

        val (plain, colored) = whenever { listOf(null, modal).map { looks(rail().copy(colors = it)) } }

        then { assertTrue(plain.sameAs(colored)) }
    }
}
