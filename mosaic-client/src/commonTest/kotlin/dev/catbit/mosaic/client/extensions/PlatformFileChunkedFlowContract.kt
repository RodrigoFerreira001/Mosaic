package dev.catbit.mosaic.client.extensions

import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.test.testCase
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.Test

/** How a file of any platform is read in pieces. */
abstract class PlatformFileChunkedFlowContract : PlatformUiTest() {

    @Test
    fun aFileComesInChunksOfTheGivenSizeAndTheRestInTheLast() = runTest {
        withTestStorage {
            testCase(get<MosaicFileSystem>()) {
                forEachCase(mapOf(10 to listOf(4, 4, 2), 8 to listOf(4, 4), 3 to listOf(3), 0 to emptyList())) { (size, chunks) ->
                    val content = given { ByteArray(size) { it.toByte() } }
                    val file = given {
                        saveFile("chunked", content)
                        assertNotNull(getFilePlatformFile("chunked"))
                    }

                    val read = whenever { file.asChunkedFlow(chunkSize = 4).toList() }

                    then {
                        assertEquals(chunks, read.map { it.size })
                        assertContentEquals(content, read.fold(ByteArray(0)) { all, chunk -> all + chunk })
                    }
                }
            }
        }
    }
}
