package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.file

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.implementations.event.events.data.failingStorage
import dev.catbit.mosaic.core.data.schemas.event.events.file.SaveFileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.Test

class SaveFileEventTest : PlatformUiTest() {

    private val dir = freshDirectory()

    private fun save(fileName: String, overrideIfExists: Boolean = true) =
        SaveFileEventSchema("save", EventTriggers.onClick(), outcomes().toPersistentList(), fileName, overrideIfExists)

    private fun EventHarness.assertLoggedOnce(message: String) =
        screen.logger.errors.single().let { assertTrue(it.startsWith("SaveFileEventRunner") && message in it, it) }

    @Test
    fun theIncomingBytesAreWrittenAndOnSuccessFiresWithoutData() = eventTest(storage = true) { harness ->
        val bytes = given { ByteArray(300) { it.toByte() } }

        whenever { harness.runToEnd(save("$dir/sub/a.bin"), data = bytes) }

        then {
            assertContentEquals(bytes, harness.files.getFile("$dir/sub/a.bin"))
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun thePathIsNormalisedInsideTheStorage() = eventTest(storage = true) { harness ->
        whenever { harness.runToEnd(save("$dir/../../$dir\\./a.txt"), data = "x".encodeToByteArray()) }

        then {
            assertEquals("x", harness.textOf("$dir/a.txt"))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun anExistingFileIsReplacedWhenOverridingIsAllowed() = eventTest(storage = true) { harness ->
        given { harness.save("$dir/a.txt" to "the old and longer content") }

        whenever { harness.runToEnd(save("$dir/a.txt"), data = "new".encodeToByteArray()) }

        then {
            assertEquals("new", harness.textOf("$dir/a.txt"))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun anExistingFileEvenAnEmptyOneIsKeptWhenOverridingIsNot() = eventTest(storage = true) { harness ->
        val message = given { "File '$dir/a.txt' already exists and overrideIfExists is false" }

        given { harness.save("$dir/a.txt" to "") }

        whenever { harness.runToEnd(save("$dir/a.txt", overrideIfExists = false), data = "new".encodeToByteArray()) }

        then {
            assertEquals(message, assertIs<IllegalStateException>(harness.dataOf("onFailure")).message)
            assertEquals("", harness.textOf("$dir/a.txt"))
            assertEquals(listOf("onFailure"), harness.ran)
            harness.assertLoggedOnce(message)
        }
    }

    @Test
    fun aNewFileIsWrittenWhenOverridingIsNotAllowed() = eventTest(storage = true) { harness ->
        whenever { harness.runToEnd(save("$dir/a.txt", overrideIfExists = false), data = "new".encodeToByteArray()) }

        then {
            assertEquals("new", harness.textOf("$dir/a.txt"))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun incomingDataThatIsNotAByteArrayIsRefusedAndNothingIsWritten() = eventTest(storage = true) { harness ->
        whenever {
            harness.runToEnd(save("$dir/a.txt"), data = "text")
            harness.runToEnd(save("$dir/a.txt"))
        }

        then {
            assertEquals(listOf("onFailure", "onFailure"), harness.ran)
            harness.received.forEach { (_, failure) ->
                assertEquals("incomingData is not a ByteArray, nothing to save to '$dir/a.txt'", assertIs<IllegalArgumentException>(failure).message, "$failure")
            }
            assertNull(harness.files.getFile("$dir/a.txt"))
            assertEquals(2, harness.screen.logger.errors.size)
        }
    }

    @Test
    fun aBlankNameIsRefused() = eventTest(storage = true) { harness ->
        whenever { harness.runToEnd(save("  "), data = byteArrayOf(1)) }

        then {
            assertIs<IllegalArgumentException>(harness.dataOf("onFailure"))
            harness.assertLoggedOnce("fileName is blank")
        }
    }

    @Test
    fun aNameOfTheRootItselfFails() = eventTest(storage = true) { harness ->
        given {
            listOf("/", ".", "..").forEach { harness.runToEnd(save(it), data = byteArrayOf(1)) }
            assertEquals(List(3) { "onFailure" }, harness.ran)
            harness.received.forEach { (_, failure) -> assertIs<Throwable>(failure) }
        }

        whenever { harness.save("$dir/after.txt" to "still works") }

        then { assertEquals("still works", harness.textOf("$dir/after.txt")) }
    }

    @Test
    fun aWriteThatFailsFiresOnFailureWithTheErrorAndIsLogged() = eventTest(additionalModule = failingStorage) { harness ->
        whenever { harness.runToEnd(save("a.txt"), data = byteArrayOf(1)) }

        then {
            assertEquals("saveFile", assertIs<UnsupportedOperationException>(harness.dataOf("onFailure")).message)
            assertEquals(listOf("onFailure"), harness.ran)
            harness.assertLoggedOnce("saveFile")
        }
    }
}
