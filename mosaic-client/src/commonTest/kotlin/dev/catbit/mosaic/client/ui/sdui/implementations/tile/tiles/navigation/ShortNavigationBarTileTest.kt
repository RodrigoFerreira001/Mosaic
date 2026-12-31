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
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemIconPositionSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ShortNavigationBarTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ShortNavigationBarTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val surface = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)
    private val primary = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY)

    private fun bar(
        items: List<Destination> = listOf(Destination("a"), Destination("b")),
        selected: String = "a",
        events: List<EventSchema> = emptyList()
    ) = ShortNavigationBarTileSchema(
        id = TILE, events = events.toPersistentList(), style = fixedStyle(width = 400), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, selectedItemId = selected,
        items = items.map {
            ShortNavigationBarTileSchema.ShortNavigationBarItem(it.id, it.icon, it.label, it.enabled, it.badgeText, it.selectedIcon, it.screenId, it.navigatorId)
        }.toPersistentList()
    )

    private val tile = DestinationsTile(::bar, EventTriggers::onNavigationBarItemClick, { (it as ShortNavigationBarTileSchema).selectedItemId })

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
        followsTheBaseContract { bar().copy(visibility = it) }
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
        whenever { show(bar(tile.two, events = gestures)) }

        then { node().assert(isNotInteractive) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        whenever {
            show(decodeTile("""{"type":"ShortNavigationBar",$REQUIRED,"items":[{"id":"a","icon":{"name":"home"}}],"selectedItemId":"a"}"""))
        }

        then { node(item("a")).assertIsSelected().assertIsEnabled() }
    }

    @Test
    fun theItemsShareTheWidth() = tileScreenTest {
        theItemsShareTheWidth({ bar().copy(style = it) }) { it / 2 }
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
            make = { items, selected, colors -> bar(items, selected).copy(itemColors = colors) }
        )
    }

    @Test
    fun theArrangementSharesTheBarOrGathersTheItems() = tileScreenTest {
        suspend fun TileScreen.edges(arrangement: ShortNavigationBarTileSchema.Arrangement?) =
            show(bar().copy(arrangement = arrangement)).let { itemPlace("a").left to itemPlace("b").right }

        val results = whenever {
            listOf(
                edges(null),
                edges(ShortNavigationBarTileSchema.Arrangement.EQUAL_WEIGHT),
                edges(ShortNavigationBarTileSchema.Arrangement.CENTERED)
            )
        }

        then { assertEquals(listOf(0f to 400f, 0f to 400f, 100f to 300f), results) }
    }

    @Test
    fun theIconGoesAboveItsLabelOrBeforeIt() = tileScreenTest {
        suspend fun TileScreen.labelStart(position: NavigationItemIconPositionSchema?): Float {
            show(bar().copy(iconPosition = position))
            return onNodeWithText("a", useUnmergedTree = true).fetchSemanticsNode().positionInRoot.x
        }

        val above = whenever { labelStart(NavigationItemIconPositionSchema.TOP) }

        then {
            assertEquals(above, labelStart(null))
            assertTrue(labelStart(NavigationItemIconPositionSchema.START) > above + 8)
        }
    }

    @Test
    fun theContainerTakesItsColor() = tileScreenTest {
        val (default, colored) = whenever { listOf(null, red).map { looks(bar().copy(containerColor = it)).at(2, 2) } }

        then {
            assertSameColor(themeColor { surfaceContainer }, default, "the default container")
            assertEquals(redColor, colored)
        }
    }

    @Test
    fun theContentColorPaintsNothingOfTheItems() = tileScreenTest {
        val result = whenever { looks(bar()).sameAs(looks(bar().copy(contentColor = red))) }

        then { assertTrue(result) }
    }
}
