package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.file

import dev.catbit.mosaic.client.exceptions.DirNotFoundException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.events.file.ListFilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.Test

class ListFilesEventTest : PlatformUiTest() {

    private val dir = freshDirectory()

    private fun list(directory: String) = ListFilesEventSchema(
        "list", EventTriggers.onClick(), (outcomes() + listener("onEmptyDir", EventTriggers.onEmptyDir())).toPersistentList(), directory
    )

    @Test
    fun theFilesDirectlyInsideComeSortedAsPathsFromTheRoot() = eventTest(storage = true) { harness ->
        harness.save("$dir/c.txt" to "c", "$dir/a.txt" to "a", "$dir/b.txt" to "b", "$dir/sub/inner.txt" to "i")

        harness.runToEnd(list("/$dir/other/.."), data = "ignored")

        assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to listOf("$dir/a.txt", "$dir/b.txt", "$dir/c.txt")), harness.received)
    }

    @Test
    fun anEmptyDirectoryOrASlashListsTheRoot() = eventTest(storage = true) { harness ->
        harness.save("$dir-b.txt" to "b", "$dir-a.txt" to "a", "$dir/inner.txt" to "i")

        listOf("", "/", "..").forEach { harness.runToEnd(list(it)) }

        assertEquals<List<Pair<String, Any?>>>(List(3) { "onSuccess" to listOf("$dir-a.txt", "$dir-b.txt") }, harness.received)
    }

    @Test
    fun aDirectoryWithoutFilesOfItsOwnFiresOnlyOnEmptyDirWithoutData() = eventTest(storage = true) { harness ->
        harness.save("$dir/sub/inner.txt" to "i")

        harness.runToEnd(list(dir))
        harness.runToEnd(list("/"))

        assertEquals<List<Pair<String, Any?>>>(List(2) { "onEmptyDir" to null }, harness.received)
    }

    @Test
    fun aMissingDirectoryFiresOnFailureWithADirNotFoundExceptionAndIsLogged() = eventTest(storage = true) { harness ->
        harness.runToEnd(list("$dir/none"))

        assertIs<DirNotFoundException>(harness.dataOf("onFailure"))
        assertEquals(listOf("onFailure"), harness.ran)
        harness.screen.logger.errors.single().let { assertTrue(it.startsWith("ListFilesEventRunner"), it) }
    }
}
