package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.file

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.events.file.DeleteFilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.file.DeleteFilesEventSchema.DeleteTarget
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.Test

class DeleteFilesEventTest : PlatformUiTest() {

    private val dir = freshDirectory()

    private fun delete(target: DeleteTarget) = DeleteFilesEventSchema("delete", EventTriggers.onClick(), outcomes().toPersistentList(), target)

    @Test
    fun singleDeletesOnlyItsFileAndOnSuccessFiresWithoutData() = eventTest(storage = true) { harness ->
        given { harness.save("$dir/a.txt" to "a", "$dir/b.txt" to "b") }

        whenever { harness.runToEnd(delete(DeleteTarget.Single("/$dir/./a.txt")), data = "ignored") }

        then {
            assertEquals(listOf("$dir/b.txt"), harness.files.listFiles(dir))
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun multipleDeletesEveryListedFileAndFiresOnce() = eventTest(storage = true) { harness ->
        given { harness.save("$dir/a.txt" to "a", "$dir/b.txt" to "b", "$dir/c.txt" to "c") }

        whenever { harness.runToEnd(delete(DeleteTarget.Multiple(persistentListOf("$dir/a.txt", "$dir/c.txt")))) }

        then {
            assertEquals(listOf("$dir/b.txt"), harness.files.listFiles(dir))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun anEmptyListDeletesNothingAndSucceeds() = eventTest(storage = true) { harness ->
        given { harness.save("$dir/a.txt" to "a") }

        whenever { harness.runToEnd(delete(DeleteTarget.Multiple(persistentListOf()))) }

        then {
            assertEquals(listOf("$dir/a.txt"), harness.files.listFiles(dir))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun afterAFailureTheOtherFilesAreStillDeletedAndOnFailureFiresOnceWithTheFirstError() = eventTest(storage = true) { harness ->
        given { harness.save("$dir/a.txt" to "a", "$dir/b.txt" to "b") }

        whenever { harness.runToEnd(delete(DeleteTarget.Multiple(persistentListOf("$dir/a.txt", "$dir/none1", "$dir/none2", "$dir/b.txt")))) }

        then {
            assertEquals("File not found: '$dir/none1'", assertIs<NoSuchElementException>(harness.dataOf("onFailure")).message)
            assertEquals(listOf("onFailure"), harness.ran)
            assertEquals(emptyList(), harness.files.listFiles(dir))
            val logged = harness.screen.logger.errors.single()
            assertTrue(logged.startsWith("DeleteFilesEventRunner"), logged)
            listOf("none1", "none2").forEach { assertTrue("File not found: '$dir/$it'" in logged, logged) }
        }
    }

    @Test
    fun deletingTheRootDeletesTheFilesInItAndKeepsTheStorageUsable() = eventTest(storage = true) { harness ->
        forEachCase(listOf("", "/")) { root ->
            given { harness.save("$dir-a.txt" to "a", "$dir-b.txt" to "b") }

            whenever { harness.runToEnd(delete(DeleteTarget.Single(root))) }

            then { assertEquals(emptyList(), harness.files.listFiles(""), "root '$root'") }
        }

        then {
            assertEquals(List(2) { "onSuccess" }, harness.ran)
            assertTrue(harness.files.fileExists("/"))
        }
    }

    @Test
    fun deletingTheRootKeepsTheFilesInsideFolders() = eventTest(storage = true) { harness ->
        given { harness.save("$dir/sub/a.txt" to "a") }

        whenever { harness.runToEnd(delete(DeleteTarget.Single("/"))) }

        then {
            assertEquals("a", harness.textOf("$dir/sub/a.txt"))
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }
}
