package dev.catbit.mosaic.client.data.data_sources.file_system

import kotlinx.coroutines.awaitAll
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.assertSameBytes
import dev.catbit.mosaic.test.testCase
import io.github.vinceglb.filekit.readBytes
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
import org.koin.core.Koin

class MosaicFileSystemTest : PlatformUiTest() {

    private val dir = "t${Random.nextLong().toULong()}"

    private fun test(block: suspend TestCase<Koin>.(MosaicFileSystem) -> Unit) = runTest {
        withTestStorage { testCase(this) { block(this@withTestStorage.get()) } }
    }

    private fun bytes(text: String) = text.encodeToByteArray()

    @Test
    fun aSavedFileIsReadBackAndSavingAgainReplacesIt() = test { files ->
        whenever {
            files.saveFile("$dir/a.txt", bytes("one"))
            files.saveFile("$dir/a.txt", bytes("two"))
        }

        then {
            assertContentEquals(bytes("two"), files.getFile("$dir/a.txt"))
            assertTrue(files.fileExists("$dir/a.txt"))
        }
    }

    @Test
    fun aMissingFileReadsAsNullEverywhere() = test { files ->
        val results = whenever {
            listOf(
                files.getFile("$dir/none"),
                files.getFilePlatformFile("$dir/none"),
                files.getFileStreaming("$dir/none"),
                files.fileExists("$dir/none")
            )
        }

        then { assertEquals(listOf(null, null, null, false), results) }
    }

    @Test
    fun everySpellingOfAPathNamesTheSameFile() = test { files ->
        given { files.saveFile("$dir/sub/a.txt", bytes("a")) }

        forEachCase(listOf("/$dir/sub/a.txt", "$dir//sub/./a.txt", "$dir\\sub\\a.txt", "$dir/other/../sub/a.txt")) { path ->
            val read = whenever { files.getFile(path) }

            then { assertContentEquals(bytes("a"), read) }
        }
    }

    @Test
    fun climbingAboveTheRootStopsAtTheRoot() = test { files ->
        whenever { files.saveFile("../../$dir.txt", bytes("x")) }

        then {
            assertContentEquals(bytes("x"), files.getFile("$dir.txt"))
            assertTrue(files.listFiles("..").orEmpty().contains("$dir.txt"))
        }
    }

    @Test
    fun everyNameOfTheRootExists() = test { files ->
        forEachCase(listOf("", "/", ".", "..", "../..")) { root ->
            val exists = whenever { files.fileExists(root) }

            then { assertTrue(exists) }
        }
    }

    @Test
    fun aListingHoldsTheFilesDirectlyInsideAndSkipsFolders() = test { files ->
        whenever {
            files.saveFile("$dir/b.txt", bytes("b"))
            files.saveFile("$dir/a.txt", bytes("a"))
            files.saveFile("$dir/sub/c.txt", bytes("c"))
        }

        then {
            assertEquals(listOf("$dir/a.txt", "$dir/b.txt"), files.listFiles(dir)?.sorted())
            assertEquals(listOf("$dir/sub/c.txt"), files.listFiles("$dir/sub"))
            assertNull(files.listFiles("$dir/none"))
        }
    }

    @Test
    fun deletingAFileRemovesOnlyThatFile() = test { files ->
        given {
            files.saveFile("$dir/a.txt", bytes("a"))
            files.saveFile("$dir/b.txt", bytes("b"))
        }

        whenever { files.deleteFile("$dir/a.txt") }

        then {
            assertFalse(files.fileExists("$dir/a.txt"))
            assertEquals(listOf("$dir/b.txt"), files.listFiles(dir))
        }
    }

    @Test
    fun deletingTheRootDeletesTheFilesListedThereAndKeepsTheRest() = test { files ->
        given {
            files.saveFile("$dir-top.txt", bytes("top"))
            files.saveFile("$dir/inner.txt", bytes("inner"))
        }

        whenever { files.deleteFile("/") }

        then {
            assertFalse(files.fileExists("$dir-top.txt"))
            assertEquals(emptyList(), files.listFiles(""))
            assertTrue(files.fileExists(""))
            assertContentEquals(bytes("inner"), files.getFile("$dir/inner.txt"))
        }
    }

    @Test
    fun aStreamedFileIsWrittenAndReadInChunks() = test { files ->
        val parts = given { List(5) { index -> ByteArray(100_000) { (it + index).toByte() } } }

        val read = whenever {
            files.saveFileStreaming("$dir/big.bin", flowOf(*parts.toTypedArray()))
            assertNotNull(files.getFileStreaming("$dir/big.bin")).toList()
        }

        then {
            val expected = parts.fold(ByteArray(0)) { all, part -> all + part }
            assertSameBytes(expected, files.getFile("$dir/big.bin"))
            assertSameBytes(expected, read.fold(ByteArray(0)) { all, part -> all + part })
        }
    }

    @Test
    fun aPlatformFileReachesTheSavedFile() = test { files ->
        whenever { files.saveFile("$dir/a.txt", bytes("a")) }

        then { assertEquals("a", assertNotNull(files.getFilePlatformFile("/$dir/./a.txt")).readBytes().decodeToString()) }
    }

    @Test
    fun everyOperationWaitsForTheStorageToBeReady() = runTest {
        withTestStorage {
            testCase(this@runTest) {
                val ready = given { CompletableDeferred<Unit>() }

                val files = given {
                    get<MosaicFileSystem>().saveFile("$dir/old.txt", bytes("old"))
                    MosaicFileSystemImpl(awaitStorageReady = { ready.await() })
                }

                val waiting = given {
                    listOf(
                        async { files.saveFile("$dir/a.txt", bytes("a")) },
                        async { files.getFile("$dir/a.txt") },
                        async { files.fileExists("") },
                        async { files.listFiles(dir) },
                        async { files.getFileStreaming("$dir/a.txt") },
                        async { files.getFilePlatformFile("$dir/a.txt") },
                        async { files.deleteFile("$dir/old.txt") },
                        async { files.saveFileStreaming("$dir/s.bin", flowOf(bytes("s"))) }
                    )
                }

                given {
                    yield()
                    assertTrue(waiting.none { it.isCompleted })
                }

                whenever {
                    ready.complete(Unit)
                    waiting.awaitAll()
                }

                then {
                    assertContentEquals(bytes("a"), files.getFile("$dir/a.txt"))
                    assertFalse(files.fileExists("$dir/old.txt"))
                }
            }
        }
    }
}
