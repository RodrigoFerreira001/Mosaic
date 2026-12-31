package dev.catbit.mosaic.client.ui.sdui.foundation.navigation

import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.EntrySnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshotCodec
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlinx.serialization.SerializationException

class NavigationSnapshotCodecTest {

    private fun roundTrip(snapshot: NavigationSnapshot) =
        NavigationSnapshotCodec.decode(NavigationSnapshotCodec.encode(snapshot)).getOrThrow()

    @Test
    fun `arguments of every supported type come back with the same values`() = testCase {
        val arguments = given {
            mapOf(
                "name" to "Button",
                "premium" to true,
                "id" to 7,
                "big" to 5_000_000_000L,
                "price" to 1.5,
                "tags" to listOf("a", "b"),
                "options" to mapOf("k" to 1, "flag" to false)
            )
        }

        val snapshot = given {
            NavigationSnapshot(
                root = listOf(EntrySnapshot("detail", arguments, "i1"))
            )
        }

        val restored = whenever { roundTrip(snapshot) }

        then { assertEquals(snapshot, restored) }
    }

    @Test
    fun `an integer that fits 32 bits is restored as Int`() = testCase {
        val snapshot = given { NavigationSnapshot(root = listOf(EntrySnapshot("a", mapOf("n" to 3), "i"))) }

        val restored = whenever { roundTrip(snapshot).root.single().arguments.getValue("n") }

        then { assertIs<Int>(restored) }
    }

    @Test
    fun `a string that looks like a number stays a string`() = testCase {
        val snapshot = given { NavigationSnapshot(root = listOf(EntrySnapshot("a", mapOf("n" to "42"), "i"))) }

        val restored = whenever { roundTrip(snapshot).root.single().arguments.getValue("n") }

        then { assertEquals("42", restored) }
    }

    @Test
    fun `nested stacks are kept by navigator id`() = testCase {
        val snapshot = given {
            NavigationSnapshot(
                root = listOf(EntrySnapshot("home", emptyMap(), "r1")),
                nested = mapOf(
                    "home" to listOf(EntrySnapshot("about", emptyMap(), "n1"), EntrySnapshot("events", emptyMap(), "n2")),
                    "side" to listOf(EntrySnapshot("x", mapOf("k" to "v"), "n3"))
                )
            )
        }

        val result = whenever { roundTrip(snapshot) }

        then { assertEquals(snapshot, result) }
    }

    @Test
    fun `identical entries keep their identities and order`() = testCase {
        val args = given { mapOf("id" to 1) }

        val snapshot = given {
            NavigationSnapshot(
                root = listOf(
                    EntrySnapshot("detail", args, "a"),
                    EntrySnapshot("list", emptyMap(), "b"),
                    EntrySnapshot("detail", args, "c")
                )
            )
        }

        val result = whenever { roundTrip(snapshot).root.map { it.instanceId } }

        then { assertEquals(listOf("a", "b", "c"), result) }
    }

    @Test
    fun `text that is not a snapshot fails instead of throwing`() = testCase {
        val texts = given { listOf("", "not json", "{}", """{"root":[{"screenId":"a"}]}""", """{"root":"x"}""") }

        forEachCase(texts) { text ->
            val snapshot = whenever { NavigationSnapshotCodec.decode(text) }

            then { assertIs<SerializationException>(snapshot.exceptionOrNull()) }
        }
    }

    @Test
    fun `unknown fields written by a newer version are ignored`() = testCase {
        val text = given { """{"root":[{"screenId":"a","instanceId":"i","future":1}],"extra":true}""" }

        val restored = whenever { NavigationSnapshotCodec.decode(text).getOrThrow() }

        then { assertEquals("a", restored.root.single().screenId) }
    }
}
