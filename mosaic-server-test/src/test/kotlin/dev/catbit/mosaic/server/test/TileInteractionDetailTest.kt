package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class TileInteractionDetailTest {

    private fun server() = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                SimpleText(id = "title", text = "Welcome")
                SimpleText(id = "dup", text = "One")
                SimpleText(id = "dup", text = "Two")
                Column(id = "form") { TextField(id = "email", label = "Email") }
                Column(id = "locked") { Button(id = "pay", text = "Pay", enabled = false) }
                TextField(id = "frozen", label = "Frozen", enabled = false)
            }
        }
    }

    private fun scrollServer() = lambdaServer {
        graph { graphOf("scroll") }
        screen("scroll") {
            Screen(id = "scroll") {
                Column(id = "list", scrollable = true) {
                    Row(id = "strip", scrollable = true) { repeat(40) { SimpleText(id = "col_$it", text = "Column $it") } }
                    repeat(80) { SimpleText(id = "row_$it", text = "Row $it") }
                }
            }
        }
    }

    private fun failure(block: () -> Unit): String = assertFailsWith<AssertionError> { block() }.message!!

    @Test
    fun `before the first screen a missing tile says there is no screen yet`() = mosaicTest(server()) {
        val message = failure { tile("title").assertExists() }

        assertTrue(message.startsWith("Tile 'title' is not on screen (no screen yet)."), message)
    }

    @Test
    fun `a missing item is named as an item of its tile`() = mosaicTest(server()) {
        start()

        val message = failure { item("menu", "share").assertExists() }

        assertTrue(message.startsWith("Item 'share' of 'menu' is not on screen 'home'."), message)
    }

    @Test
    fun `an id shared by two tiles fails saying ids must be unique`() = mosaicTest(server()) {
        start()

        assertEquals("Tile 'dup' matches 2 nodes; tile ids must be unique on a screen", failure { tile("dup").click() })
    }

    @Test
    fun `typing on a container types into the text field inside it`() = mosaicTest(server()) {
        start()

        tile("form").type("ada@example.com")
        tile("email").assertText("ada@example.com")
        tile("form").clearText()

        tile("email").assertText("")
    }

    @Test
    fun `typing on a tile without a text field fails naming it`() = mosaicTest(server()) {
        start()

        assertEquals("Tile 'title' has no text field to type into", failure { tile("title").type("x") })
    }

    @Test
    fun `enabled is read from the first interactive node inside the tile, or the tile itself`() = mosaicTest(server()) {
        start()

        tile("locked").assertDisabled()
        tile("title").assertEnabled()
        tile("frozen").assertDisabled()
        assertEquals("Tile 'locked' was expected to be enabled, but it is disabled", failure { tile("locked").assertEnabled() })
    }

    @Test
    fun `swipes scroll the content under them in each direction`() = mosaicTest(scrollServer()) {
        start()
        tile("col_0").assertVisible()

        repeat(4) { tile("strip").swipeLeft() }
        tile("col_0").assertHidden()
        repeat(6) { tile("strip").swipeRight() }
        tile("col_0").assertVisible()

        repeat(4) { tile("list").swipeUp() }
        tile("row_0").assertHidden()
        repeat(6) { tile("list").swipeDown() }
        tile("row_0").assertVisible()
    }

    @Test
    fun `a tile capture with the default golden settings is compared against the module goldens`() = mosaicTest(server()) {
        start()
        val name = "tile-absent-by-default-${System.nanoTime()}"
        val expected = GoldenConfig().golden(name)

        try {
            val message = failure { tile("title").assertMatchesGolden(name) }
            assertTrue("No golden '$name' at ${expected.path}" in message, message)
        } finally {
            expected.delete()
        }
    }
}
