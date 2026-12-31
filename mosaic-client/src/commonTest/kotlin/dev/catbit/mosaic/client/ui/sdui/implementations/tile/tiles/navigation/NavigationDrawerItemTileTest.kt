package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.REQUIRED
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation3.runtime.NavBackStack
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.aTapFiresOnClickOnce
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.cornerOf
import dev.catbit.mosaic.client.test.support.drawnOver
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.labelStart
import dev.catbit.mosaic.client.test.support.menuItemIcon
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationController
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.place
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.plainText
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationDrawerItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationDrawerItemTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private enum class DrawerItemPart { CONTAINER, ICON, LABEL, BADGE }

@OptIn(ExperimentalTestApi::class)
class NavigationDrawerItemTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")
    private val green = ColorSchema.Hex("#00FF00")

    private fun drawerItem(selected: Boolean = false, events: List<EventSchema> = emptyList(), badge: TileSchema? = plainText("9")) = NavigationDrawerItemTileSchema(
        id = TILE, events = events.toPersistentList(), style = fixedStyle(width = 300), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, label = "Inbox", selected = selected, icon = menuItemIcon, badge = badge
    )

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { drawerItem().copy(visibility = it) }
    }

    @Test
    fun aTapOnlyTellsIt() = tileScreenTest {
        aTapFiresOnClickOnce { drawerItem(events = it) }

        then { node().assertIsNotSelected() }
    }

    @Test
    fun theServerSelectsAndRenamesIt() = tileScreenTest {
        given {
            show(drawerItem())
            node().assertIsNotSelected()
        }

        whenever { update("selected" to true, "label" to "Sent") }

        then {
            node().assertIsSelected()
            onNodeWithText("Sent", useUnmergedTree = true).assertIsDisplayed()
        }
    }

    @Test
    fun theIconTakesTheStartBeforeTheLabel() = tileScreenTest {
        given { show(drawerItem()) }

        val withIcon = given { labelStart("Inbox") }

        whenever { show(drawerItem().copy(icon = null)) }

        then { assertTrue(labelStart("Inbox") <= withIcon - 24, "${labelStart("Inbox")}, with an icon $withIcon") }
    }

    @Test
    fun theBadgeIsAtTheEnd() = tileScreenTest {
        given {
            show(drawerItem())
            assertTrue(place("9").left > 240, "${place("9")}")
        }

        whenever { show(drawerItem(badge = null)) }

        then { onNodeWithText("9", useUnmergedTree = true).assertDoesNotExist() }
    }

    @Test
    fun updateTilesReachesTheBadge() = tileScreenTest {
        given {
            show(drawerItem(badge = checkbox("badge")))
            node("badge").assertIsOff()
        }

        whenever { update("checked" to true, id = "badge") }

        then { node("badge").assertIsOn() }
    }

    @Test
    fun eachColorPaintsItsOwnPart() = tileScreenTest(density = 2f) {
        fun red(name: String, part: DrawerItemPart, selected: Boolean, colors: NavigationDrawerItemColorsSchema) =
            RedColor(name, colors, setOf(part), setOf(selected))

        given { show(drawerItem().copy(icon = menuItemIcon.copy(color = green))) }

        val (left, top, right, bottom) = given { checkNotNull(pixels().boundsOf(Color.Green)) }

        eachColorPaintsOnlyItsPart(
            states = listOf(true, false),
            reds = listOf(
                red("selectedContainerColor", DrawerItemPart.CONTAINER, true, NavigationDrawerItemColorsSchema(selectedContainerColor = red)),
                red("unselectedContainerColor", DrawerItemPart.CONTAINER, false, NavigationDrawerItemColorsSchema(unselectedContainerColor = red)),
                red("selectedIconColor", DrawerItemPart.ICON, true, NavigationDrawerItemColorsSchema(selectedIconColor = red)),
                red("unselectedIconColor", DrawerItemPart.ICON, false, NavigationDrawerItemColorsSchema(unselectedIconColor = red)),
                red("selectedTextColor", DrawerItemPart.LABEL, true, NavigationDrawerItemColorsSchema(selectedTextColor = red)),
                red("unselectedTextColor", DrawerItemPart.LABEL, false, NavigationDrawerItemColorsSchema(unselectedTextColor = red)),
                red("selectedBadgeColor", DrawerItemPart.BADGE, true, NavigationDrawerItemColorsSchema(selectedBadgeColor = red)),
                red("unselectedBadgeColor", DrawerItemPart.BADGE, false, NavigationDrawerItemColorsSchema(unselectedBadgeColor = red))
            ),
            partsShown = {
                val pixels = pixels()
                val container = pixels.at(left - 6, (top + bottom) / 2)
                mapOf(
                    DrawerItemPart.CONTAINER to container,
                    DrawerItemPart.ICON to pixels.drawnOver(container, left..right, top..bottom),
                    DrawerItemPart.LABEL to label("Inbox").layoutInput.style.color,
                    DrawerItemPart.BADGE to label("9").layoutInput.style.color
                )
            },
            make = { selected, colors -> drawerItem(selected).copy(colors = colors) }
        )
    }

    @Test
    fun theShapeIsAPillUnlessAnotherIsGiven() = tileScreenTest {
        suspend fun TileScreen.corner(shape: ShapeSchema?) =
            looks(drawerItem().copy(shape = shape, colors = NavigationDrawerItemColorsSchema(unselectedContainerColor = red))).cornerOf(redColor)

        val results = whenever { listOf(corner(ShapeSchema.Rectangle), corner(null) > corner(ShapeSchema.Theme(ShapeSchema.Theme.Shape.SMALL))) }

        then { assertEquals(listOf(0, true), results) }
    }

    @Test
    fun boundToAScreenItIsNotSelectedWithoutItsNavigator() = tileScreenTest {
        val stack = given { NavBackStack(ScreenNavKey("other")) }

        whenever { show(drawerItem(selected = true).copy(screenId = "inbox", navigatorId = "inner")) }

        then { node().assertIsNotSelected() }
    }

    @Test
    fun boundToAScreenItIsNotSelectedWhileAnotherIsOnTop() = tileScreenTest {
        val stack = given { NavBackStack(ScreenNavKey("other")) }

        given { show(drawerItem(selected = true).copy(screenId = "inbox", navigatorId = "inner")) }

        whenever { runOnIdle { harness.screen.koin.get<NavigatorsHolder>().registerNavigator("inner", NavigationController(stack)) } }

        then { node().assertIsNotSelected() }
    }

    @Test
    fun boundToAScreenItIsSelectedWhileThatScreenIsOnTop() = tileScreenTest {
        val stack = given { NavBackStack(ScreenNavKey("other")) }

        given {
            show(drawerItem(selected = true).copy(screenId = "inbox", navigatorId = "inner"))
            runOnIdle { harness.screen.koin.get<NavigatorsHolder>().registerNavigator("inner", NavigationController(stack)) }
        }

        whenever { runOnIdle { stack.add(ScreenNavKey("inbox")) } }

        then { node().assertIsSelected() }
    }

    @Test
    fun boundToAScreenItIsNoLongerSelectedUnderAnother() = tileScreenTest {
        val stack = given { NavBackStack(ScreenNavKey("other")) }

        given {
            show(drawerItem(selected = true).copy(screenId = "inbox", navigatorId = "inner"))
            runOnIdle { harness.screen.koin.get<NavigatorsHolder>().registerNavigator("inner", NavigationController(stack)) }
            runOnIdle { stack.add(ScreenNavKey("inbox")) }
        }

        whenever { runOnIdle { stack.add(ScreenNavKey("detail")) } }

        then { node().assertIsNotSelected() }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        whenever { show(decodeTile("""{"type":"NavigationDrawerItem",$REQUIRED,"label":"Inbox","selected":true}""")) }

        then {
            node().assertIsSelected()
            onNodeWithText("Inbox", useUnmergedTree = true).assertIsDisplayed()
        }
    }
}
