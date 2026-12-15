package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.client.exceptions.ProtectedFileException
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertFailsWith

class ProtectedDatabaseFilesTest {

    private val fileSystem = MosaicFileSystemImpl(applicationId = "GuardTestApp")

    private val protectedNames = listOf(
        "GuardTestApp_database.db",
        "GuardTestApp_database.db-journal",
        "GuardTestApp_database.db-wal",
        "/GuardTestApp_database.db",
        "./GuardTestApp_database.db",
        "docs/../GuardTestApp_database.db",
        "\\GuardTestApp_database.db",
        "guardtestapp_DATABASE.db",
    )

    private fun every(block: suspend (String) -> Unit) {
        runBlocking {
            protectedNames.forEach { name ->
                assertFailsWith<ProtectedFileException>(name) { block(name) }
            }
        }
    }

    @Test
    fun readingIsRefused() = every { fileSystem.getFile(it) }

    @Test
    fun streamingReadIsRefused() = every { fileSystem.getFileStreaming(it) }

    @Test
    fun readingTheFileHandleIsRefused() = every { fileSystem.getFilePlatformFile(it) }

    @Test
    fun writingIsRefused() = every { fileSystem.saveFile(it, byteArrayOf(1)) }

    @Test
    fun streamingWriteIsRefused() = every { fileSystem.saveFileStreaming(it, emptyFlow()) }

    @Test
    fun deletingIsRefused() = every { fileSystem.deleteFile(it) }

    @Test
    fun checkingExistenceIsRefused() = every { fileSystem.fileExists(it) }

    @Test
    fun listingTheDatabaseNameAsADirectoryIsRefused() = every { fileSystem.listFiles(it) }
}
