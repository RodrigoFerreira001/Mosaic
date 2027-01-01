package dev.catbit.mosaic.client.data.data_sources.network

import dev.catbit.mosaic.client.exceptions.NetworkResponseException
import dev.catbit.mosaic.client.test.support.FakeServer
import dev.catbit.mosaic.test.assertSameBytes
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.failureOf
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.HttpClient
import io.ktor.http.headersOf
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.BeforeTest
import kotlin.test.Test

/** The public download goes to the Downloads folder of a home of the test's own. */
class DownloadPlatformFileJvmTest : KtorDownloadContract() {

    private val realHome = System.getProperty("user.home")

    private val home = Files.createTempDirectory("mosaic-home").toFile()

    private val server = FakeServer()

    private val progress = mutableListOf<Float>()

    private val content = ByteArray(20_000) { (it % 251).toByte() }

    @BeforeTest
    fun moveIn() {
        System.setProperty("user.home", home.path)
    }

    @AfterTest
    fun moveOut() {
        System.setProperty("user.home", realHome)
        home.deleteRecursively()
    }

    private val saved get() = File(home, "Downloads/report.bin")

    private fun answer(announced: Boolean = true, status: HttpStatusCode = HttpStatusCode.OK) {
        server.answer = { respond(content, status, if (announced) headersOf(HttpHeaders.ContentLength, "${content.size}") else headersOf()) }
    }

    private suspend fun download(body: String? = null, query: Map<String, Any?>? = null, onFinished: () -> Unit = { }) =
        downloadPlatformFileToPublicStorage(
            HttpClient(server.engine), "http://f/a", mapOf("x-key" to "1"), body, HttpMethod.Post, query, null, "report.bin", null,
            { progress += it }, { onFinished() }
        )

    @Test
    fun theFileIsInTheDownloadsFolderWhenTheDownloadSaysItHasFinished() = coroutineTestCase {
        given { answer() }

        val atTheEnd = whenever {
            var found: ByteArray? = null
            download { found = saved.readBytes() }
            found
        }

        then {
            assertSameBytes(content, atTheEnd)
            assertEquals(1f, progress.last())
            assertEquals(progress.sorted(), progress)
        }
    }

    @Test
    fun aDownloadWithoutALengthArrivesWholeAndTellsNoProgress() = coroutineTestCase {
        given { answer(announced = false) }

        whenever { download() }

        then {
            assertSameBytes(content, saved.readBytes())
            assertEquals(emptyList(), progress)
        }
    }

    @Test
    fun theHeadersTheBodyAndTheQueryGoInTheRequest() = coroutineTestCase {
        given { answer() }

        whenever { download(body = """{"a":1}""", query = mapOf("page" to 2, "none" to null)) }

        then {
            val request = server.requests.single()
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("1", request.headers["x-key"])
            assertEquals("""{"a":1}""", request.body.toByteArray().decodeToString())
            assertEquals(mapOf("page" to listOf("2")), request.url.parameters.entries().associate { it.key to it.value })
        }
    }

    @Test
    fun aRefusedDownloadFailsAndLeavesNoFile() = coroutineTestCase {
        given { answer(status = HttpStatusCode.Forbidden) }

        val failure = whenever { failureOf { download() } }

        then {
            assertEquals(HttpStatusCode.Forbidden, assertIs<NetworkResponseException>(failure).status)
            assertFalse(saved.exists())
        }
    }
}
