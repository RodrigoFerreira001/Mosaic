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
import dev.catbit.mosaic.client.test.support.aTapFiresOnClickOnce
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.cornerOf
import dev.catbit.mosaic.client.test.support.drawnOver
import dev.catbit.mosaic.client.test.support.fixedStyle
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
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { drawerItem().copy(visibility = it) } }

    @Test
    fun aTapOnlyTellsIt() = tileScreenTest {
        aTapFiresOnClickOnce { drawerItem(events = it) }
        node().assertIsNotSelected()
        update("selected" to true)
        node().assertIsSelected()
        update("label" to "Sent")
        onNodeWithText("Sent", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun theIconStartsItAndTheBadgeEndsIt() = tileScreenTest {
        show(drawerItem())
        val withIcon = labelStart("Inbox")
        assertTrue(place("9").left > 240)
        show(drawerItem(badge = null).copy(icon = null))
        assertTrue(labelStart("Inbox") <= withIcon - 24)
        onNodeWithText("9", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun updateTilesReachesTheBadge() = tileScreenTest {
        show(drawerItem(badge = checkbox("badge")))
        node("badge").assertIsOff()
        update("checked" to true, id = "badge")
        node("badge").assertIsOn()
    }

    @Test
    fun eachColorPaintsItsOwnPart() = tileScreenTest(density = 2f) {
        fun red(name: String, part: DrawerItemPart, selected: Boolean, colors: NavigationDrawerItemColorsSchema) =
            RedColor(name, colors, setOf(part), setOf(selected))
        show(drawerItem().copy(icon = menuItemIcon.copy(color = green)))
        val (left, top, right, bottom) = checkNotNull(pixels().boundsOf(Color.Green))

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
        suspend fun corner(shape: ShapeSchema?) =
            looks(drawerItem().copy(shape = shape, colors = NavigationDrawerItemColorsSchema(unselectedContainerColor = red))).cornerOf(redColor)

        assertEquals(0, corner(ShapeSchema.Rectangle))
        assertTrue(corner(null) > corner(ShapeSchema.Theme(ShapeSchema.Theme.Shape.SMALL)))
    }

    @Test
    fun boundToAScreenItIsSelectedOnlyWhileThatScreenIsOnTop() = tileScreenTest {
        val stack = NavBackStack(ScreenNavKey("other"))
        show(drawerItem(selected = true).copy(screenId = "inbox", navigatorId = "inner"))
        node().assertIsNotSelected()
        runOnIdle { harness.screen.koin.get<NavigatorsHolder>().registerNavigator("inner", NavigationController(stack)) }
        node().assertIsNotSelected()

        runOnIdle { stack.add(ScreenNavKey("inbox")) }
        node().assertIsSelected()
        runOnIdle { stack.add(ScreenNavKey("detail")) }
        node().assertIsNotSelected()
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        show(decodeTile("""{"type":"NavigationDrawerItem",$REQUIRED,"label":"Inbox","selected":true}"""))
        node().assertIsSelected()
        onNodeWithText("Inbox", useUnmergedTree = true).assertIsDisplayed()
    }
}
