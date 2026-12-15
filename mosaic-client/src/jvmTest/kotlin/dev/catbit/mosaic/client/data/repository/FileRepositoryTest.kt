package dev.catbit.mosaic.client.data.repository

import dev.catbit.mosaic.client.data.data_sources.database.MosaicDatabase
import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.data.data_sources.network.MosaicNetwork
import dev.catbit.mosaic.client.data.data_sources.network.NetworkParametersHolder
import dev.catbit.mosaic.client.exceptions.DirNotFoundException
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.runBlocking
import java.lang.reflect.Proxy
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class FileRepositoryTest {

    private class MemoryFileSystem(
        val files: MutableMap<String, ByteArray> = mutableMapOf(),
        var listing: List<String>? = null
    ) : MosaicFileSystem {
        override suspend fun saveFile(fileName: String, data: ByteArray) { files[fileName] = data }
        override suspend fun getFile(fileName: String) = files[fileName]
        override suspend fun getFilePlatformFile(fileName: String): PlatformFile? = null
        override suspend fun listFiles(directory: String) = listing
        override suspend fun deleteFile(fileName: String) { files.remove(fileName) }
        override suspend fun fileExists(fileName: String) = fileName in files
        override suspend fun saveFileStreaming(fileName: String, data: Flow<ByteArray>) = Unit
        override suspend fun getFileStreaming(fileName: String): Flow<ByteArray>? = null
    }

    private inline fun <reified T : Any> unused(): T =
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { _, _, _ -> error("unused") } as T

    private fun repository(fileSystem: MosaicFileSystem) = MosaicRepositoryImpl(
        network = unused<MosaicNetwork>(),
        database = unused<MosaicDatabase>(),
        fileSystem = fileSystem,
        networkParametersHolder = NetworkParametersHolder()
    )

    @Test
    fun deletingAnExistingFileSucceedsAndRemovesIt() = runBlocking {
        val fs = MemoryFileSystem(mutableMapOf("a.json" to byteArrayOf(1)))
        assertTrue(repository(fs).deleteFile("a.json").isSuccess)
        assertTrue(fs.files.isEmpty())
    }

    @Test
    fun deletingAMissingFileFailsWithNoSuchElement() = runBlocking {
        val result = repository(MemoryFileSystem()).deleteFile("missing.json")
        assertIs<NoSuchElementException>(result.exceptionOrNull())
        Unit
    }

    @Test
    fun savingABlankNameFailsAndWritesNothing() = runBlocking {
        val fs = MemoryFileSystem()
        val result = repository(fs).saveFile("  ", byteArrayOf(1))
        assertIs<IllegalArgumentException>(result.exceptionOrNull())
        assertTrue(fs.files.isEmpty())
    }

    @Test
    fun listedPathsAreSorted() = runBlocking {
        val fs = MemoryFileSystem(listing = listOf("d/c.json", "d/a.json", "d/b.json"))
        assertEquals(listOf("d/a.json", "d/b.json", "d/c.json"), repository(fs).listFiles("d").getOrNull())
    }

    @Test
    fun listingAMissingDirectoryFails() = runBlocking {
        val result = repository(MemoryFileSystem()).listFiles("nope")
        assertIs<DirNotFoundException>(result.exceptionOrNull())
        Unit
    }
}
