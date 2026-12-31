package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.REQUIRED
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.container
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.place
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.plainText
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.DismissibleNavigationDrawerTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DismissibleNavigationDrawerTileTest : PlatformUiTest() {

    private fun drawer(
        inside: List<TileSchema> = listOf(checkbox("inside")),
        content: List<TileSchema> = listOf(checkbox("main")),
        events: List<EventSchema> = emptyList(),
        sheet: Sheet = Sheet(),
        opened: Boolean? = true,
        gestures: Boolean? = null
    ) = DismissibleNavigationDrawerTileSchema(
        id = TILE, events = events.toPersistentList(), style = fixedStyle(600, 300), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, drawerContent = inside.toPersistentList(), content = content.toPersistentList(),
        drawerShape = sheet.shape, drawerContainerColor = sheet.container, drawerContentColor = sheet.content, drawerTonalElevation = sheet.elevation, opened = opened, gesturesEnabled = gestures
    )

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { drawer().copy(visibility = it) }
    }

    @Test
    fun bothSidesAreColumnsOfLiveTiles() = tileScreenTest {
        bothSidesAreColumnsOfLiveTiles { inside, content -> drawer(inside, content) }
    }

    @Test
    fun theSheetLooksAsAsked() = tileScreenTest {
        theSheetLooksAsAsked(themeColor { surface }, squareByDefault = true) { drawer(inside = listOf(plainText("text")), sheet = it) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        whenever { show(decodeTile("""{"type":"DismissibleNavigationDrawer",$REQUIRED,"drawerContent":[],"content":[]}""")) }

        then { node().assertExists() }
    }

    private fun openedIn(tile: TileSchema?) = (tile as DismissibleNavigationDrawerTileSchema).opened

    @Test
    fun theServerOpensAndClosesIt() = tileScreenTest {
        theServerOpensAndClosesTheDrawer { opened, events -> drawer(events = events, opened = opened) }
    }

    @Test
    fun aSwipeOpensAndClosesIt() = tileScreenTest {
        aSwipeOpensAndClosesTheDrawer(::openedIn) { opened, gestures -> drawer(events = drawerListeners, opened = opened, gestures = gestures) }
    }

    @Test
    fun anEventCanReopenIt() = tileScreenTest {
        anEventCanReopenTheDrawer(::openedIn) { drawer(events = it) }
    }

    @Test
    fun itSettlesWithoutAStepBack() = tileScreenTest {
        theDrawerSettlesWithoutAStepBack { drawer(events = drawerListeners, opened = it) }
    }

    @Test
    fun escapeAndDismissCloseItWithoutGestures() = tileScreenTest {
        escapeAndDismissCloseItWithoutGestures { drawer(events = drawerListeners, gestures = false) }
    }

    @Test
    fun openingItPushesTheContent() = tileScreenTest {
        given {
            show(drawer(opened = false, events = drawerListeners))
            assertEquals(12f, place("main").left)
        }

        whenever { update("opened" to true) }

        then { assertEquals(252f, place("main").left) }
    }

    @Test
    fun theContentStaysUsableWhileItIsOpenAndATapThereDoesNotCloseIt() = tileScreenTest {
        given {
            show(drawer(opened = false, events = drawerListeners))
            update("opened" to true)
            node("main").performClick()
            waitForIdle()
            node("main").assertIsOn()
        }

        whenever {
            node().performTouchInput { click(Offset(550f, 200f)) }
            waitForIdle()
        }

        then {
            assertTrue(isInView("inside"))
            assertEquals(listOf("open"), harness.ran)
        }
    }
}
