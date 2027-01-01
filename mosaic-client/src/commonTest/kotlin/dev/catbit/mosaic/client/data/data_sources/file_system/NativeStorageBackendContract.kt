package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.test.failureOf
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.Test

/** What the systems with real folders (iOS and the Desktop) add to [StorageBackendContract]. */
abstract class NativeStorageBackendContract : StorageBackendContract() {

    @Test
    fun aRenamedFolderMovesWithItsContent() = test {
        given { save("from/a", byteArrayOf(1, 2)) }

        val renamed = whenever { rename(path("from"), path("to")) }

        then {
            assertTrue(renamed)
            assertContentEquals(byteArrayOf(1, 2), read("to/a"))
            assertFalse(exists(path("from")))
        }
    }

    @Test
    fun aListingTellsTheFoldersFromTheFilesAndAFileIsNotListed() = test {
        given {
            save("parent/folder/a")
            save("parent/file")
        }

        val (parent, file) = whenever { list(path("parent")) to list(path("parent/file")) }

        then {
            assertEquals(setOf(StorageEntry("folder", isDirectory = true), StorageEntry("file", isDirectory = false)), parent?.toSet())
            assertNull(file)
        }
    }

    @Test
    fun aFolderIsDeletedWithEverythingInIt() = test {
        given {
            save("full/a")
            save("full/deep/er/b")
        }

        whenever { delete(path("full")) }

        then { assertFalse(exists(path("full"))) }
    }

    @Test
    fun theFoldersOfAPathAreCreatedAndMayAlreadyBeThere() = test {
        val failure = whenever {
            createDirectories(path("x/y/z"))
            failureOf { createDirectories(path("x/y/z")) }
        }

        then {
            assertNull(failure)
            assertEquals(emptyList(), list(path("x/y/z")))
        }
    }
}
