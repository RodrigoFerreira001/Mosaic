package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.withTestStorage
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MosaicFileSystemTest : PlatformUiTest() {

    private val dir = "t${Random.nextLong().toULong()}"

    private fun test(block: suspend (MosaicFileSystem) -> Unit) = runTest {
        withTestStorage { block(get()) }
    }

    private fun bytes(text: String) = text.encodeToByteArray()

    @Test
    fun aSavedFileIsReadBackAndSavingAgainReplacesIt() = test { files ->
        files.saveFile("$dir/a.txt", bytes("one"))
        files.saveFile("$dir/a.txt", bytes("two"))

        assertContentEquals(bytes("two"), files.getFile("$dir/a.txt"))
        assertTrue(files.fileExists("$dir/a.txt"))
    }

    @Test
    fun aMissingFileReadsAsNullEverywhere() = test { files ->
        assertNull(files.getFile("$dir/none"))
        assertNull(files.getFilePlatformFile("$dir/none"))
        assertNull(files.getFileStreaming("$dir/none"))
        assertFalse(files.fileExists("$dir/none"))
    }

    @Test
    fun everySpellingOfAPathNamesTheSameFile() = test { files ->
        files.saveFile("$dir/sub/a.txt", bytes("a"))

        listOf("/$dir/sub/a.txt", "$dir//sub/./a.txt", "$dir\\sub\\a.txt", "$dir/other/../sub/a.txt").forEach {
            assertContentEquals(bytes("a"), files.getFile(it), it)
        }
    }

    @Test
    fun climbingAboveTheRootStopsAtTheRoot() = test { files ->
        files.saveFile("../../$dir.txt", bytes("x"))

        assertContentEquals(bytes("x"), files.getFile("$dir.txt"))
        assertTrue(files.listFiles("..").orEmpty().contains("$dir.txt"))
    }

    @Test
    fun everyNameOfTheRootExists() = test { files ->
        listOf("", "/", ".", "..", "../..").forEach { assertTrue(files.fileExists(it), it) }
    }

    @Test
    fun aListingHoldsTheFilesDirectlyInsideAndSkipsFolders() = test { files ->
        files.saveFile("$dir/b.txt", bytes("b"))
        files.saveFile("$dir/a.txt", bytes("a"))
        files.saveFile("$dir/sub/c.txt", bytes("c"))

        assertEquals(listOf("$dir/a.txt", "$dir/b.txt"), files.listFiles(dir)?.sorted())
        assertEquals(listOf("$dir/sub/c.txt"), files.listFiles("$dir/sub"))
        assertNull(files.listFiles("$dir/none"))
    }

    @Test
    fun deletingAFileRemovesOnlyThatFile() = test { files ->
        files.saveFile("$dir/a.txt", bytes("a"))
        files.saveFile("$dir/b.txt", bytes("b"))

        files.deleteFile("$dir/a.txt")

        assertFalse(files.fileExists("$dir/a.txt"))
        assertEquals(listOf("$dir/b.txt"), files.listFiles(dir))
    }

    @Test
    fun deletingTheRootDeletesTheFilesListedThereAndKeepsTheRest() = test { files ->
        files.saveFile("$dir-top.txt", bytes("top"))
        files.saveFile("$dir/inner.txt", bytes("inner"))

        files.deleteFile("/")

        assertFalse(files.fileExists("$dir-top.txt"))
        assertEquals(emptyList(), files.listFiles(""))
        assertTrue(files.fileExists(""))
        assertContentEquals(bytes("inner"), files.getFile("$dir/inner.txt"))
    }

    @Test
    fun aStreamedFileIsWrittenAndReadInChunks() = test { files ->
        val parts = List(5) { index -> ByteArray(100_000) { (it + index).toByte() } }

        files.saveFileStreaming("$dir/big.bin", flowOf(*parts.toTypedArray()))

        val expected = parts.fold(ByteArray(0)) { all, part -> all + part }
        assertContentEquals(expected, files.getFile("$dir/big.bin"))
        val read = assertNotNull(files.getFileStreaming("$dir/big.bin")).toList()
        assertContentEquals(expected, read.fold(ByteArray(0)) { all, part -> all + part })
    }

    @Test
    fun aPlatformFileReachesTheSavedFile() = test { files ->
        files.saveFile("$dir/a.txt", bytes("a"))

        assertNotNull(files.getFilePlatformFile("/$dir/./a.txt"))
    }

    @Test
    fun everyOperationWaitsForTheStorageToBeReady() = runTest {
        val ready = CompletableDeferred<Unit>()
        withTestStorage {
            get<MosaicFileSystem>().saveFile("$dir/old.txt", bytes("old"))
            val files = MosaicFileSystemImpl(awaitStorageReady = { ready.await() })
            val saved = async { files.saveFile("$dir/a.txt", bytes("a")) }
            val read = async { files.getFile("$dir/a.txt") }
            val exists = async { files.fileExists("") }
            val listed = async { files.listFiles(dir) }
            val streamed = async { files.getFileStreaming("$dir/a.txt") }
            val platform = async { files.getFilePlatformFile("$dir/a.txt") }
            val deleted = async { files.deleteFile("$dir/old.txt") }
            val savedStreaming = async { files.saveFileStreaming("$dir/s.bin", flowOf(bytes("s"))) }
            yield()

            val waiting = listOf(saved, read, exists, listed, streamed, platform, deleted, savedStreaming)
            assertTrue(waiting.none { it.isCompleted })

            ready.complete(Unit)
            waiting.forEach { it.await() }
            assertContentEquals(bytes("a"), files.getFile("$dir/a.txt"))
            assertFalse(files.fileExists("$dir/old.txt"))
        }
    }
}
