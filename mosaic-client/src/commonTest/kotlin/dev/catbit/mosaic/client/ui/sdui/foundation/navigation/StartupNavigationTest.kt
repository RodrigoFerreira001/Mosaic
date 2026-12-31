package dev.catbit.mosaic.client.ui.sdui.foundation.navigation

import dev.catbit.mosaic.client.logger.Level
import dev.catbit.mosaic.client.logger.MosaicLogger
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.EntrySnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.InMemoryNavigationStateStore
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshotCodec
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.StartupNavigation
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StartupNavigationTest {

    private class RecordingLogger : MosaicLogger(Level.DEBUG) {
        val messages = mutableListOf<String>()
        override fun display(level: Level, msg: String) {
            messages += msg
        }
    }

    private val logger = RecordingLogger()
    private val store = InMemoryNavigationStateStore()
    private val screens = setOf("home", "detail", "about")

    private fun entry(screen: String, id: Int? = null, instance: String = screen) =
        EntrySnapshot(screen, id?.let { mapOf("id" to it) } ?: emptyMap(), instance)

    private fun tree(vararg entries: EntrySnapshot) = NavigationSnapshot(root = entries.toList())

    private fun encoded(snapshot: NavigationSnapshot) = NavigationSnapshotCodec.encode(snapshot)

    private fun choose(link: NavigationSnapshot?, stored: String?) =
        StartupNavigation.choose(link, stored, screens, store, logger)

    @Test
    fun `nothing stored and no link starts at the start entry`() = testCase {
        val result = whenever { choose(null, null) }

        then { assertNull(result) }
    }

    @Test
    fun `no link restores the stored tree`() = testCase {
        val stored = whenever { tree(entry("home"), entry("detail", 3)) }

        then { assertEquals(stored, choose(null, encoded(stored))) }
    }

    @Test
    fun `a link without stored state opens the link`() = testCase {
        val link = whenever { tree(entry("home"), entry("detail", 1)) }

        then { assertEquals(link, choose(link, null)) }
    }

    @Test
    fun `a link that resolves to the stored location restores the deeper stored tree`() = testCase {
        val link = given { tree(entry("home"), entry("detail", 1, "x")) }

        val stored = whenever { tree(entry("home"), entry("detail", 1), entry("about")) }

        then { assertEquals(stored, choose(link, encoded(stored))) }
    }

    @Test
    fun `a link to the screen on top of the stored tree restores the stored path to it`() = testCase {
        val link = given { tree(entry("home"), entry("detail", 1)) }

        val stored = whenever { tree(entry("about"), entry("detail", 1, "kept")) }

        then { assertEquals(stored, choose(link, encoded(stored))) }
    }

    @Test
    fun `a different link wins over the stored tree`() = testCase {
        val link = given { tree(entry("home"), entry("detail", 1)) }

        val stored = whenever { tree(entry("home"), entry("about")) }

        then { assertEquals(link, choose(link, encoded(stored))) }
    }

    @Test
    fun `the same screen with other arguments is a different location`() = testCase {
        val link = given { tree(entry("home"), entry("detail", 1)) }

        val stored = whenever { tree(entry("home"), entry("detail", 2)) }

        then { assertEquals(link, choose(link, encoded(stored))) }
    }

    @Test
    fun `unreadable stored state is discarded and logged`() = testCase {
        whenever { store.write("not json") }

        then {
            assertNull(choose(null, "not json"))
            assertNull(store.read())
            assertTrue(logger.messages.any { "cannot be read" in it })
        }
    }

    @Test
    fun `one unknown stored entry is dropped and the others are kept`() = testCase {
        val stored = given { tree(entry("home"), entry("removed"), entry("detail", 3)) }

        val result = whenever { choose(null, encoded(stored)) }

        then {
            assertEquals(listOf("home", "detail"), result!!.root.map { it.screenId })
            assertTrue(logger.messages.any { "dropped 1" in it })
        }
    }

    @Test
    fun `a stored tree with no known screen is discarded`() = testCase {
        val stored = given { tree(entry("removed")) }

        whenever { store.write(encoded(stored)) }

        then {
            assertNull(choose(null, encoded(stored)))
            assertNull(store.read())
        }
    }

    @Test
    fun `an unresolved link falls back to the stored tree`() = testCase {
        val stored = whenever { tree(entry("home"), entry("about")) }

        then { assertEquals(stored, choose(null, encoded(stored))) }
    }
}
