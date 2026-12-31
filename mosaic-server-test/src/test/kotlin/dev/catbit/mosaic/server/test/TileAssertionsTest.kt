package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.invisible
import dev.catbit.mosaic.server.builder.tile.gone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TileAssertionsTest {

    private fun server() = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                SimpleText(id = "title", text = "Welcome back")
                Button(id = "save", text = "Save")
                Button(id = "pay", text = "Pay", enabled = false)
                SimpleText(id = "secret", text = "Hidden", visibility = invisible())
                SimpleText(id = "removed", text = "Gone", visibility = gone())
                TextField(id = "name", label = "Name")
            }
        }
    }

    private fun failure(block: () -> Unit): String = assertFailsWith<AssertionError> { block() }.message!!

    @Test
    fun `a rendered tile is found by id and passes the positive assertions`() = mosaicTestCase(server()) {
        whenever { start() }

        then {
            tile("save").assertExists().assertVisible().assertEnabled().assertText("Save")
            tile("title").assertText("Welcome", substring = true)
            tile("pay").assertDisabled()
            tile("secret").assertExists().assertHidden()
            tile("removed").assertDoesNotExist().assertHidden()
            assertTrue(tile("save").exists)
            assertFalse(tile("removed").exists)
        }
    }

    @Test
    fun `a missing tile fails naming the id, the screen and the ids present`() = mosaicTestCase(server()) {
        given { start() }

        val message = whenever { failure { tile("checkout").assertVisible() } }

        then {
            assertTrue(message.startsWith("Tile 'checkout' is not on screen 'home'"), message)
            assertTrue("save" in message && "title" in message && "pay" in message, message)
            assertFalse("mosaic-test-device" in message, message)
        }
    }

    @Test
    fun `a visible assertion on a hidden tile names the expected and actual state`() = mosaicTestCase(server()) {
        whenever { start() }

        then {
            assertEquals(
                "Tile 'secret' was expected to be visible on screen 'home', but it is hidden",
                failure { tile("secret").assertVisible() }
            )
        }
    }

    @Test
    fun `a hidden assertion on a visible tile names the expected and actual state`() = mosaicTestCase(server()) {
        whenever { start() }

        then {
            assertEquals(
                "Tile 'save' was expected to be hidden on screen 'home', but it is visible",
                failure { tile("save").assertHidden() }
            )
        }
    }

    @Test
    fun `a text assertion names the expected text and the texts shown`() = mosaicTestCase(server()) {
        whenever { start() }

        then {
            assertEquals("Tile 'title' was expected to show 'Goodbye', but shows [Welcome back]", failure { tile("title").assertText("Goodbye") })
            assertEquals(
                "Tile 'title' was expected to show a text containing 'Bye', but shows [Welcome back]",
                failure { tile("title").assertText("Bye", substring = true) }
            )
        }
    }

    @Test
    fun `the enabled assertions name the expected and actual state`() = mosaicTestCase(server()) {
        whenever { start() }

        then {
            assertEquals("Tile 'pay' was expected to be enabled, but it is disabled", failure { tile("pay").assertEnabled() })
            assertEquals("Tile 'save' was expected to be disabled, but it is enabled", failure { tile("save").assertDisabled() })
        }
    }

    @Test
    fun `a does-not-exist assertion on a present tile names the screen`() = mosaicTestCase(server()) {
        whenever { start() }

        then {
            assertEquals(
                "Tile 'save' was expected not to be on screen 'home', but it is",
                failure { tile("save").assertDoesNotExist() }
            )
        }
    }

    @Test
    fun `texts lists every text of the tile and its children`() = mosaicTestCase(server()) {
        whenever { start() }

        then { assertEquals(listOf("Save"), tile("save").texts) }
    }

    @Test
    fun `texts lists what was typed`() = mosaicTestCase(server()) {
        given { start() }

        whenever { tile("name").type("Ada") }

        then { assertTrue("Ada" in tile("name").texts, tile("name").texts.toString()) }
    }
}
