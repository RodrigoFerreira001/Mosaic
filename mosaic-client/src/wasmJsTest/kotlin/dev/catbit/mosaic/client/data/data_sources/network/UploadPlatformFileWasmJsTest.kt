package dev.catbit.mosaic.client.data.data_sources.network

import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.test.support.FakeServer
import dev.catbit.mosaic.client.test.support.transferServer
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.test.testCase
import io.ktor.client.HttpClient
import io.ktor.http.HttpMethod
import kotlinx.coroutines.test.runTest
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.Test

class UploadPlatformFileWasmJsTest {

    @Test
    fun theFileGoesWithItsTypeAndTheAnswerComesBackWhateverItsStatus() = runTest {
        val server = transferServer()
        try {
            withTestStorage {
                testCase(this) {
                    val progress = given { mutableListOf<Float>() }
                    val file = given {
                        get<MosaicFileSystem>().saveFile("up", "hello".encodeToByteArray())
                        assertNotNull(get<MosaicFileSystem>().getFilePlatformFile("up"))
                    }

                    given { server.respond(status = 422, contentType = "text/plain", body = "refused".encodeToByteArray()) }

                    val result = whenever {
                        uploadPlatformFile(
                            HttpClient(FakeServer().engine), "http://f/up", mapOf("x-key" to "1"), HttpMethod.Put, file, "image/png",
                            mapOf("folder" to "a b", "none" to null), null
                        ) { progress += it }
                    }

                    then {
                        val sent = server.transfers.single()
                        assertEquals(listOf("PUT", "http://f/up?folder=a+b", "hello"), listOf(sent.method, sent.url, sent.body))
                        assertEquals("image/png" to "1", sent.headers["Content-Type"] to sent.headers["x-key"])
                        assertEquals(Triple(422, "text/plain", "refused"), Triple(result.statusCode, result.contentType, result.body.decodeToString()))
                        assertEquals(listOf(1f), progress)
                    }
                }
            }
        } finally {
            server.close()
        }
    }
}
