package dev.catbit.mosaic.sample.server.testing_guide

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.ITEM_NOT_ON_SCREEN_OUTPUT
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.TILE_NOT_ON_SCREEN_OUTPUT
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitIncomingUpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitUpdateData
import dev.catbit.mosaic.server.builder.graph.Graph
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ButtonGroup
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationBar
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.tile.invisible
import dev.catbit.mosaic.server.test.lambdaServer
import dev.catbit.mosaic.server.test.mosaicTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TilesSnippetsTest {

    // region tiles/server
    private fun profileServer() = lambdaServer {
        graph { Graph(startEntryId = "profile") { entry("profile") } }
        screen("profile") {
            Screen(id = "profile") {
                Column(id = "form", scrollable = true) {
                    SimpleText(id = "title", text = "Your profile")
                    TextField(
                        id = "name",
                        label = "Name",
                        events = {
                            UpdateData(
                                trigger = EventTriggers.onTextChanged(),
                                updates = { update(plainDataBase(), explicitIncomingUpdateData("name")) }
                            )
                        }
                    )
                    Button(id = "save", text = "Save", enabled = false)
                    SimpleText(id = "draft_hint", text = "Draft saved", visibility = invisible())
                    SimpleText(id = "debug", text = "Debug panel", visibility = gone())
                    Box(
                        id = "avatar",
                        events = {
                            UpdateData(
                                trigger = EventTriggers.onLongPress(),
                                updates = { update(plainDataBase(), explicitUpdateData("avatar_menu", true)) }
                            )
                        }
                    ) { SimpleText(id = "avatar_label", text = "Hold to change") }
                    repeat(40) { SimpleText(id = "row_$it", text = "Setting $it") }
                    SimpleText(id = "footer", text = "End of the form")
                }
            }
        }
    }
    // endregion

    // region tiles/assertions
    @Test
    fun `assertions read what the screen shows`() = mosaicTest(profileServer()) {
        start()
        tile("title").assertVisible().assertText("Your profile")
        tile("title").assertText("profile", substring = true)
        tile("save").assertDisabled()
        tile("draft_hint").assertExists().assertHidden()
        tile("debug").assertDoesNotExist().assertHidden()
        assertFalse(tile("debug").exists)
        assertEquals(listOf("Hold to change"), tile("avatar").texts)
    }
    // endregion

    // region tiles/gestures
    @Test
    fun `typing, long-pressing and scrolling run the real handlers`() = mosaicTest(profileServer()) {
        start()
        tile("name").type("Ada")
        tile("name").type(" Lovelace")
        waitForIdle()
        assertEquals("Ada Lovelace", savedPlainData("name"))
        tile("name").clearText()
        waitForIdle()
        assertEquals("", savedPlainData("name"))

        tile("avatar").longPress()
        waitForIdle()
        assertEquals(true, savedPlainData("avatar_menu"))

        tile("footer").assertExists().assertHidden()
        tile("footer").scrollTo().assertVisible()
        tile("title").assertHidden()
        repeat(6) { tile("form").swipeDown() }
        tile("title").assertVisible()
    }
    // endregion

    // region tiles/items
    private fun tabsServer() = lambdaServer {
        graph { Graph(startEntryId = "home") { entry("home") } }
        screen("home") {
            Screen(id = "home") {
                Column(id = "home_root") {
                    NavigationBar(
                        id = "bottom_bar",
                        selectedItemId = "feed",
                        events = {
                            UpdateData(
                                trigger = EventTriggers.onNavigationBarItemClick("search"),
                                updates = { update(plainDataBase(), explicitUpdateData("tab", "search")) }
                            )
                        },
                        items = {
                            item(id = "feed", icon = icon("home"), label = "Feed")
                            item(id = "search", icon = icon("search"), label = "Search")
                        }
                    )
                    ButtonGroup(id = "sort", items = {
                        clickableItem(id = "newest", label = "Newest")
                        clickableItem(id = "oldest", label = "Oldest")
                    }, events = {
                        UpdateData(
                            trigger = EventTriggers.onButtonGroupItemClick("oldest"),
                            updates = { update(plainDataBase(), explicitUpdateData("sort", "oldest")) }
                        )
                    })
                }
            }
        }
    }

    @Test
    fun `items are found by tile id and item id`() = mosaicTest(tabsServer()) {
        start()
        item("bottom_bar", "search").assertText("Search").click()
        waitForIdle()
        assertEquals("search", savedPlainData("tab"))
    }
    // endregion

    // region tags/untagged-items
    @Test
    fun `button group items have no tag, so the test clicks their text`() = mosaicTest(tabsServer()) {
        start()
        assertFalse(item("sort", "oldest").exists)
        clickText("Oldest")
        waitForIdle()
        assertEquals("oldest", savedPlainData("sort"))
    }
    // endregion

    @Test
    fun `a missing tile fails naming the screen and the ids on it`() = mosaicTest(tabsServer()) {
        start()
        val tileError = assertFailsWith<AssertionError> { tile("cart_badge").click() }
        assertEquals(TILE_NOT_ON_SCREEN_OUTPUT, tileError.message)
        val itemError = assertFailsWith<AssertionError> { item("bottom_bar", "profile").click() }
        assertEquals(ITEM_NOT_ON_SCREEN_OUTPUT, itemError.message)
        assertTrue(item("bottom_bar", "feed").exists)
    }
}
