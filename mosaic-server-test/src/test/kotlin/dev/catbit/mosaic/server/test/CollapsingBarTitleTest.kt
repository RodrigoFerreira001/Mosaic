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
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertIs

/** Material draws the title of a medium or large top bar twice, one for each state, and hides one of them. */
class CollapsingBarTitleTest {

    private fun onEachStyle(rows: Int = 0, title: TileSchemaBuilderScope.() -> Unit, check: TestCase<MosaicTestSession>.() -> Unit) =
        listOf(TopAppBarStyle.MEDIUM, TopAppBarStyle.LARGE).forEach { style ->
            mosaicTestCase(
                server = lambdaServer {
                    graph { graphOf("home") }
                    screen("home") {
                        screenOf("home") {
                            TopAppBar(id = "bar", barStyle = style, scrollBehavior = exitUntilCollapsedScrollBehavior(), title = title)
                            if (rows > 0) LazyColumn(id = "list") { repeat(rows) { SimpleText(id = "row$it", text = "Row $it") } }
                        }
                    }
                }
            ) { check() }
        }

    @Test
    fun `the title is found by its id`() = onEachStyle(title = { SimpleText(id = "title", text = "Inbox") }) {
        whenever { start() }

        then {
            tile("title").assertExists().assertVisible().assertText("Inbox")
            assertEquals(listOf("Inbox"), tile("title").texts)
            tile("bar").assertVisible()
        }
    }

    @Test
    fun `the title is still found once the bar collapses`() = onEachStyle(rows = 200, title = { SimpleText(id = "title", text = "Inbox") }) {
        given { start() }

        whenever { tile("list").swipeUp() }

        then {
            tile("row0").assertDoesNotExist()
            tile("title").assertVisible().assertText("Inbox")
        }
    }

    @Test
    fun `a click reaches the title that is shown`() = onEachStyle(
        title = {
            Button(id = "title", text = "Before", events = {
                UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("title", inlineTileUpdateData("text" to "After")) })
            })
        }
    ) {
        given { start() }

        whenever { tile("title").click() }

        then { tile("title").assertText("After") }
    }

    @Test
    fun `a text reaches the title that is shown`() = onEachStyle(title = { TextField(id = "title", value = "") }) {
        given { start() }

        whenever { tile("title").type("abc") }

        then { tile("title").assertText("abc") }
    }

    @Test
    fun `an invisible title is hidden`() =
        onEachStyle(title = { SimpleText(id = "title", text = "Inbox", visibility = TileSchema.Visibility.INVISIBLE) }) {
            whenever { start() }

            then { tile("title").assertExists().assertHidden() }
        }

    @Test
    fun `an id used twice still fails`() = testCase {
        val error = whenever {
            failureOf {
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
        }

        then { assertContains(assertIs<AssertionError>(error).message.orEmpty(), "matches 2 nodes; tile ids must be unique on a screen") }
    }
}
