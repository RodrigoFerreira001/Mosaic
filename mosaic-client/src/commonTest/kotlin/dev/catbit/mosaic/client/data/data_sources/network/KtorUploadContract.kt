package dev.catbit.mosaic.client.data.data_sources.network

import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.FakeServer
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.assertSameBytes
import dev.catbit.mosaic.test.testCase
import io.github.vinceglb.filekit.PlatformFile
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.HttpClient
import io.ktor.http.headersOf
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.Test

/** What the uploads of every platform that streams them through Ktor (all but the web) have in common. */
abstract class KtorUploadContract : PlatformUiTest() {

    private class Uploads(val files: MosaicFileSystem) {
        private val server = FakeServer()
        private val client = HttpClient(server.engine)
        val progress = mutableListOf<Float>()
        var received = ByteArray(0)
        val request get() = server.requests.last()

        init {
            server.answer = { request ->
                received = request.body.toByteArray()
                respond("stored", HttpStatusCode.Created, headersOf(HttpHeaders.ContentType, "text/plain"))
            }
        }

        suspend fun file(content: ByteArray): PlatformFile {
            files.saveFile("up", content)
            return assertNotNull(files.getFilePlatformFile("up"))
        }

        suspend fun upload(file: PlatformFile, contentType: String? = null, query: Map<String, Any?>? = null) =
            uploadPlatformFile(client, "http://f/up", emptyMap(), HttpMethod.Put, file, contentType, query, null) { progress += it }
    }

    private fun test(block: suspend TestCase<Uploads>.() -> Unit) = runTest {
        withTestStorage { testCase(Uploads(get())) { block() } }
    }

    @Test
    fun aFileOfSeveralChunksArrivesWholeWithItsLength() = test {
        val content = given { ByteArray(200_000) { (it % 251).toByte() } }
        val file = given { file(content) }

        whenever { upload(file) }

        then {
            assertSameBytes(content, received)
            assertEquals(200_000L, request.body.contentLength)
        }
    }

    @Test
    fun theContentTypeIsTheGivenOneOrOctetStream() = test {
        val file = given { file(byteArrayOf(1)) }

        forEachCase(mapOf<String?, String>("image/png" to "image/png", null to "application/octet-stream")) { (given, sent) ->
            whenever { upload(file, contentType = given) }

            then { assertEquals(sent, request.body.contentType.toString()) }
        }
    }

    @Test
    fun theQueryParametersWithAValueGoInTheUrl() = test {
        val file = given { file(byteArrayOf(1)) }

        whenever { upload(file, query = mapOf("folder" to "a b", "none" to null)) }

        then { assertEquals(mapOf("folder" to listOf("a b")), request.url.parameters.entries().associate { it.key to it.value }) }
    }

    @Test
    fun theResultCarriesTheStatusTheTypeAndTheBody() = test {
        val file = given { file(byteArrayOf(1)) }

        val result = whenever { upload(file) }

        then { assertEquals(Triple(201, "text/plain", "stored"), Triple(result.statusCode, result.contentType, result.body.decodeToString())) }
    }

    @Test
    fun eachPercentIsToldOnceUpToTheEnd() = test {
        // Large enough to be sent in more than a hundred pieces.
        val file = given { file(ByteArray(3_000_000)) }

        whenever { upload(file) }

        then {
            assertEquals(1f, progress.last())
            assertEquals(progress.distinct().sorted(), progress)
        }
    }
}
