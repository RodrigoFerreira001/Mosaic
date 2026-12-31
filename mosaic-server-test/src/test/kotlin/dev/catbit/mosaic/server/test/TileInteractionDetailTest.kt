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
    fun `before the first screen a missing tile says there is no screen yet`() = mosaicTestCase(server()) {
        val message = whenever { failure { tile("title").assertExists() } }

        then { assertTrue(message.startsWith("Tile 'title' is not on screen (no screen yet)."), message) }
    }

    @Test
    fun `a missing item is named as an item of its tile`() = mosaicTestCase(server()) {
        given { start() }

        val message = whenever { failure { item("menu", "share").assertExists() } }

        then { assertTrue(message.startsWith("Item 'share' of 'menu' is not on screen 'home'."), message) }
    }

    @Test
    fun `an id shared by two tiles fails saying ids must be unique`() = mosaicTestCase(server()) {
        given { start() }

        val message = whenever { failure { tile("dup").click() } }

        then { assertEquals("Tile 'dup' matches 2 nodes; tile ids must be unique on a screen", message) }
    }

    @Test
    fun `typing on a container types into the text field inside it`() = mosaicTestCase(server()) {
        given {
            start()
            tile("form").type("ada@example.com")
            tile("email").assertText("ada@example.com")
        }

        whenever { tile("form").clearText() }

        then { tile("email").assertText("") }
    }

    @Test
    fun `typing on a tile without a text field fails naming it`() = mosaicTestCase(server()) {
        given { start() }

        val message = whenever { failure { tile("title").type("x") } }

        then { assertEquals("Tile 'title' has no text field to type into", message) }
    }

    @Test
    fun `enabled is read from the first interactive node inside the tile, or the tile itself`() = mosaicTestCase(server()) {
        given { start() }

        val message = whenever { failure { tile("locked").assertEnabled() } }

        then {
            assertEquals("Tile 'locked' was expected to be enabled, but it is disabled", message)
            tile("locked").assertDisabled()
            tile("title").assertEnabled()
            tile("frozen").assertDisabled()
        }
    }

    @Test
    fun `swiping left scrolls the content forward`() = mosaicTestCase(scrollServer()) {
        given {
            start()
            tile("col_0").assertVisible()
        }

        whenever { repeat(4) { tile("strip").swipeLeft() } }

        then { tile("col_0").assertHidden() }
    }

    @Test
    fun `swiping right scrolls the content back`() = mosaicTestCase(scrollServer()) {
        given {
            start()
            repeat(4) { tile("strip").swipeLeft() }
            tile("col_0").assertHidden()
        }

        whenever { repeat(6) { tile("strip").swipeRight() } }

        then { tile("col_0").assertVisible() }
    }

    @Test
    fun `swiping up scrolls the content forward`() = mosaicTestCase(scrollServer()) {
        given {
            start()
            tile("row_0").assertVisible()
        }

        whenever { repeat(4) { tile("list").swipeUp() } }

        then { tile("row_0").assertHidden() }
    }

    @Test
    fun `swiping down scrolls the content back`() = mosaicTestCase(scrollServer()) {
        given {
            start()
            repeat(4) { tile("list").swipeUp() }
            tile("row_0").assertHidden()
        }

        whenever { repeat(6) { tile("list").swipeDown() } }

        then { tile("row_0").assertVisible() }
    }

    @Test
    fun `a tile capture with the default golden settings is compared against the module goldens`() = mosaicTestCase(server()) {
        given { start() }

        val name = given { "tile-absent-by-default-${System.nanoTime()}" }
        val expected = given { GoldenConfig().golden(name) }

        val message = whenever {
            try {
                failure { tile("title").assertMatchesGolden(name) }
            } finally {
                expected.delete()
            }
        }

        then { assertTrue("No golden '$name' at ${expected.path}" in message, message) }
    }
}
