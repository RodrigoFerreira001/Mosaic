package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.test.assertSameBytes
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.Test

/** What the startup migration needs from the storage of every platform that migrates. */
abstract class StorageBackendContract : PlatformUiTest() {

    private val dir = "b${Random.nextLong().toULong()}"

    private val root get() = StorageLocations.ofPlatform().filesRoot

    internal fun StorageBackend.path(name: String) = join(join(root, dir), name)

    /** Saves [content] the way the app does, which is what the migration finds. */
    internal suspend fun save(name: String, content: ByteArray = byteArrayOf(1)) = PlatformFileHandler.saveFile("$dir/$name", content)

    internal suspend fun read(name: String) = PlatformFileHandler.getFile("$dir/$name")

    internal fun test(block: suspend TestCase<StorageBackend>.() -> Unit) = runTest {
        withTestStorage { testCase(createStorageBackend()) { block() } }
    }

    @Test
    fun aCopyHasTheWholeContentAndKeepsTheOriginal() = test {
        val content = given { ByteArray(200_000) { (it % 251).toByte() } }

        given { save("from", content) }

        whenever { copyFile(path("from"), path("to")) }

        then {
            assertSameBytes(content, read("to"))
            assertSameBytes(content, read("from"))
            assertEquals(200_000L, size(path("to")))
        }
    }

    @Test
    fun aListingHasTheNamesOfTheFilesAndAFolderThatIsNotThereHasNone() = test {
        given { listOf("a", "b").forEach { save(it) } }

        val (folder, missing) = whenever { list(join(root, dir)) to list(path("missing")) }

        then {
            assertEquals(listOf("a", "b"), folder?.map { it.name }?.sorted())
            assertNull(missing)
        }
    }

    @Test
    fun anEmptyFileExistsWithNoSizeAndAMissingOneHasNone() = test {
        given { save("any") }

        whenever { writeEmptyFile(path("marker")) }

        then {
            assertTrue(exists(path("marker")))
            assertEquals(0L, size(path("marker")))
            assertFalse(exists(path("missing")))
            assertNull(size(path("missing")))
        }
    }

    @Test
    fun aDeletedFileIsGoneAndDeletingOneThatIsNotThereDoesNothing() = test {
        given { save("a") }

        val failure = whenever {
            delete(path("a"))
            failureOf { delete(path("missing")) }
        }

        then {
            assertFalse(exists(path("a")))
            assertNull(failure)
        }
    }

    @Test
    fun aPathIsJoinedWithASlashExceptAtTheRoot() = test {
        val joined = whenever { listOf(join("a", "b"), join("", "b")) }

        then { assertEquals(listOf("a/b", "b"), joined) }
    }
}
