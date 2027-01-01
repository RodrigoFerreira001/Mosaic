package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.RecordingLogger
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.failureOf
import org.robolectric.RuntimeEnvironment
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.Test

class StorageBackendAndroidTest : PlatformUiTest() {

    @Test
    fun theStartupMigrationLeavesTheFilesWhereTheyAreAndNeverUsesTheBackend() = coroutineTestCase {
        val logger = given { RecordingLogger() }
        val file = given { File(RuntimeEnvironment.getApplication().filesDir, "kept").apply { writeText("content") } }

        whenever { StorageMigration("app", createStorageBackend(), logger).run() }

        then {
            assertEquals("content", file.readText())
            assertEquals(listOf("kept"), file.parentFile?.list()?.toList())
            assertEquals(emptyList(), logger.messages)
        }
    }

    @Test
    fun everyOperationIsRefused() = coroutineTestCase {
        val backend = given { createStorageBackend() }

        val operations = given {
            mapOf<String, suspend () -> Any?>(
                "list" to { backend.list("a") },
                "exists" to { backend.exists("a") },
                "size" to { backend.size("a") },
                "rename" to { backend.rename("a", "b") },
                "copyFile" to { backend.copyFile("a", "b") },
                "delete" to { backend.delete("a") },
                "createDirectories" to { backend.createDirectories("a") },
                "writeEmptyFile" to { backend.writeEmptyFile("a") },
                "join" to { backend.join("a", "b") }
            )
        }

        forEachCase(operations) { (_, operation) ->
            val failure = whenever { failureOf { operation() } }

            then { assertEquals("Android keeps files and database in separate directories and never migrates", failure?.message) }
        }
    }
}
