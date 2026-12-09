package dev.catbit.mosaic.client.ui.sdui.foundation.navigation

import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.EntrySnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshotCodec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class NavigationSnapshotCodecTest {

    private fun roundTrip(snapshot: NavigationSnapshot) =
        NavigationSnapshotCodec.decode(NavigationSnapshotCodec.encode(snapshot)).getOrThrow()

    @Test
    fun `arguments of every supported type come back with the same values`() {
        val arguments = mapOf(
            "name" to "Button",
            "premium" to true,
            "id" to 7,
            "big" to 5_000_000_000L,
            "price" to 1.5,
            "tags" to listOf("a", "b"),
            "options" to mapOf("k" to 1, "flag" to false)
        )
        val snapshot = NavigationSnapshot(
            root = listOf(EntrySnapshot("detail", arguments, "i1"))
        )

        val restored = roundTrip(snapshot)

        assertEquals(snapshot, restored)
    }

    @Test
    fun `an integer that fits 32 bits is restored as Int`() {
        val snapshot = NavigationSnapshot(root = listOf(EntrySnapshot("a", mapOf("n" to 3), "i")))

        val restored = roundTrip(snapshot).root.single().arguments.getValue("n")

        assertIs<Int>(restored)
    }

    @Test
    fun `a string that looks like a number stays a string`() {
        val snapshot = NavigationSnapshot(root = listOf(EntrySnapshot("a", mapOf("n" to "42"), "i")))

        val restored = roundTrip(snapshot).root.single().arguments.getValue("n")

        assertEquals("42", restored)
    }

    @Test
    fun `nested stacks are kept by navigator id`() {
        val snapshot = NavigationSnapshot(
            root = listOf(EntrySnapshot("home", emptyMap(), "r1")),
            nested = mapOf(
                "home" to listOf(EntrySnapshot("about", emptyMap(), "n1"), EntrySnapshot("events", emptyMap(), "n2")),
                "side" to listOf(EntrySnapshot("x", mapOf("k" to "v"), "n3"))
            )
        )

        assertEquals(snapshot, roundTrip(snapshot))
    }

    @Test
    fun `identical entries keep their identities and order`() {
        val args = mapOf("id" to 1)
        val snapshot = NavigationSnapshot(
            root = listOf(
                EntrySnapshot("detail", args, "a"),
                EntrySnapshot("list", emptyMap(), "b"),
                EntrySnapshot("detail", args, "c")
            )
        )

        assertEquals(listOf("a", "b", "c"), roundTrip(snapshot).root.map { it.instanceId })
    }

    @Test
    fun `text that is not a snapshot fails instead of throwing`() {
        listOf("", "not json", "{}", """{"root":[{"screenId":"a"}]}""", """{"root":"x"}""").forEach {
            assertTrue(NavigationSnapshotCodec.decode(it).isFailure, "expected failure for: $it")
        }
    }

    @Test
    fun `unknown fields written by a newer version are ignored`() {
        val text = """{"root":[{"screenId":"a","instanceId":"i","future":1}],"extra":true}"""

        val restored = NavigationSnapshotCodec.decode(text).getOrThrow()

        assertEquals("a", restored.root.single().screenId)
    }
}
