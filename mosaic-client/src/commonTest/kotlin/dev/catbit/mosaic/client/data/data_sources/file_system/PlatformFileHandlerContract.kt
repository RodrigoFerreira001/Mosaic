package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.test.assertSameBytes
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.test.Test

/** What the storage of every platform does with the paths `MosaicFileSystem` hands it. */
abstract class PlatformFileHandlerContract : PlatformUiTest() {

    private val dir = "h${Random.nextLong().toULong()}"

    private val content = ByteArray(200_000) { (it % 251).toByte() }

    private fun test(block: suspend TestCase<PlatformFileHandler>.() -> Unit) = runTest {
        withTestStorage { testCase(PlatformFileHandler) { block() } }
    }

    @Test
    fun theFoldersOfAPathAreCreatedByBothWaysToSave() = test {
        whenever {
            saveFile("$dir/a/b/saved", byteArrayOf(1))
            saveFileStreaming("$dir/c/d/streamed", flowOf(byteArrayOf(2), byteArrayOf(3)))
        }

        then {
            assertContentEquals(byteArrayOf(1), getFile("$dir/a/b/saved"))
            assertContentEquals(byteArrayOf(2, 3), getFile("$dir/c/d/streamed"))
        }
    }

    @Test
    fun aLargeFileIsReadInChunksThatMakeItWhole() = test {
        given { saveFile("$dir/large", content) }

        val chunks = whenever { getFileStreaming("$dir/large")?.toList().orEmpty() }

        then {
            assertSameBytes(content, chunks.fold(ByteArray(0)) { all, chunk -> all + chunk })
            assertTrue(chunks.size > 1 && chunks.all { it.size <= 64 * 1024 }, "${chunks.map { it.size }}")
        }
    }

    @Test
    fun aStreamedFileReplacesALongerOneWhole() = test {
        given { saveFile("$dir/a", content) }

        whenever { saveFileStreaming("$dir/a", flowOf(byteArrayOf(1, 2))) }

        then { assertContentEquals(byteArrayOf(1, 2), getFile("$dir/a")) }
    }

    @Test
    fun anEmptyFileExistsAndStreamsNothing() = test {
        given { saveFile("$dir/empty", ByteArray(0)) }

        val chunks = whenever { getFileStreaming("$dir/empty")?.toList() }

        then {
            assertEquals(emptyList(), chunks)
            assertTrue(fileExists("$dir/empty"))
        }
    }

    @Test
    fun aStreamThatFailsPassesItsErrorOnAndTheFileCanBeSavedAgain() = test {
        case("the stream fails") {
            val failure = whenever {
                failureOf {
                    saveFileStreaming("$dir/a", flow {
                        emit(byteArrayOf(1))
                        error("lost")
                    })
                }
            }

            then { assertEquals("lost", failure?.message) }
        }

        case("saving it again") {
            whenever { saveFile("$dir/a", byteArrayOf(9)) }

            then { assertContentEquals(byteArrayOf(9), getFile("$dir/a")) }
        }
    }

    @Test
    fun aListingNamesTheFilesFromTheRootAndAFileIsNotAFolder() = test {
        given { listOf("$dir/b", "$dir/a", "$dir/sub/c").forEach { saveFile(it, byteArrayOf(1)) } }

        val (folder, file) = whenever { listFiles(dir) to listFiles("$dir/a") }

        then {
            assertEquals(listOf("$dir/a", "$dir/b"), folder?.sorted())
            assertNull(file)
        }
    }

    @Test
    fun deletingAFileThatIsNotThereDoesNothing() = test {
        val failure = whenever { failureOf { deleteFile("$dir/missing") } }

        then {
            assertNull(failure)
            assertFalse(fileExists("$dir/missing"))
        }
    }
}
