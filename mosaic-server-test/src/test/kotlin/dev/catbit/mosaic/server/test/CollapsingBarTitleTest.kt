package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema.TopAppBarStyle
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.TopAppBar
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.exitUntilCollapsedScrollBehavior
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyColumn
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Material draws the title of a medium or large top bar twice, one for each state, and hides one of them. */
class CollapsingBarTitleTest {

    private fun onEachStyle(rows: Int = 0, title: TileSchemaBuilderScope.() -> Unit, check: MosaicTestSession.() -> Unit) =
        listOf(TopAppBarStyle.MEDIUM, TopAppBarStyle.LARGE).forEach { style ->
            mosaicTest(
                server = lambdaServer {
                    graph { graphOf("home") }
                    screen("home") {
                        screenOf("home") {
                            TopAppBar(id = "bar", barStyle = style, scrollBehavior = exitUntilCollapsedScrollBehavior(), title = title)
                            if (rows > 0) LazyColumn(id = "list") { repeat(rows) { SimpleText(id = "row$it", text = "Row $it") } }
                        }
                    }
                }
            ) {
                start()
                check()
            }
        }

    @Test
    fun `the title is found by its id`() = onEachStyle(title = { SimpleText(id = "title", text = "Inbox") }) {
        tile("title").assertExists().assertVisible().assertText("Inbox")
        assertEquals(listOf("Inbox"), tile("title").texts)
        tile("bar").assertVisible()
    }

    @Test
    fun `the title is still found once the bar collapses`() = onEachStyle(rows = 200, title = { SimpleText(id = "title", text = "Inbox") }) {
        tile("list").swipeUp()

        tile("row0").assertDoesNotExist()
        tile("title").assertVisible().assertText("Inbox")
    }

    @Test
    fun `a click and a text reach the title that is shown`() {
        onEachStyle(
            title = {
                Button(id = "title", text = "Before", events = {
                    UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("title", inlineTileUpdateData("text" to "After")) })
                })
            }
        ) {
            tile("title").click().assertText("After")
        }
        onEachStyle(title = { TextField(id = "title", value = "") }) {
            tile("title").type("abc").assertText("abc")
        }
    }

    @Test
    fun `an invisible title is hidden`() =
        onEachStyle(title = { SimpleText(id = "title", text = "Inbox", visibility = TileSchema.Visibility.INVISIBLE) }) {
            tile("title").assertExists().assertHidden()
        }

    @Test
    fun `an id used twice still fails`() {
        val error = assertFailsWith<AssertionError> {
            mosaicTest(
                server = lambdaServer {
                    graph { graphOf("home") }
                    screen("home") {
                        screenOf("home") {
                            TopAppBar(barStyle = TopAppBarStyle.LARGE) { SimpleText(id = "title", text = "Inbox") }
                            SimpleText(id = "title", text = "Another")
                        }
                    }
                }
            ) {
                start()
                tile("title").assertVisible()
            }
        }
        assertContains(error.message.orEmpty(), "matches 2 nodes; tile ids must be unique on a screen")
    }
}
