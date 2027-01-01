package dev.catbit.mosaic.client.data.data_sources.network

import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.exceptions.NetworkResponseException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.FakeServer
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.test.assertSameBytes
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import io.ktor.client.engine.mock.respond
import io.ktor.client.HttpClient
import io.ktor.http.headersOf
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.Test

/** What the downloads of every platform that streams them through Ktor (all but the web) have in common. */
abstract class KtorDownloadContract : PlatformUiTest() {

    private class Downloads(val server: FakeServer, val files: MosaicFileSystem) {
        private val client = HttpClient(server.engine)
        val progress = mutableListOf<Float>()

        fun answer(content: ByteArray, announced: Boolean, status: HttpStatusCode = HttpStatusCode.OK) {
            server.answer = { respond(content, status, if (announced) headersOf(HttpHeaders.ContentLength, "${content.size}") else headersOf()) }
        }

        suspend fun toMemory(query: Map<String, Any?>? = null): ByteArray? {
            var content: ByteArray? = null
            downloadPlatformFileToMemory(client, "http://f/a", emptyMap(), null, HttpMethod.Get, query, null, { progress += it }, { content = it })
            return content
        }

        suspend fun toDisk(name: String, query: Map<String, Any?>? = null) =
            downloadPlatformFileToDisk(client, files, "http://f/a", emptyMap(), null, HttpMethod.Get, query, null, name, { progress += it }, { })
    }

    // Longer than the buffer a transfer reads into, so the content comes in several pieces.
    private val content = ByteArray(20_000) { (it % 251).toByte() }

    private fun test(block: suspend TestCase<Downloads>.() -> Unit) = runTest {
        withTestStorage { testCase(Downloads(FakeServer(), get())) { block() } }
    }

    @Test
    fun aContentLongerThanTheBufferArrivesWhole() = test {
        forEachCase(mapOf("with its length announced" to true, "without a length" to false)) { (_, announced) ->
            given { answer(content, announced) }

            val inMemory = whenever {
                toDisk("whole")
                toMemory()
            }

            then {
                assertSameBytes(content, inMemory)
                assertSameBytes(content, files.getFile("whole"))
            }
        }
    }

    @Test
    fun progressIsToldOnlyWhenTheLengthIsKnown() = test {
        case("with its length announced") {
            given { answer(content, announced = true) }

            whenever { toMemory() }

            then {
                assertEquals(1f, progress.last())
                assertEquals(progress.sorted(), progress)
            }
        }

        case("without a length") {
            given { progress.clear() }

            given { answer(content, announced = false) }

            whenever {
                toMemory()
                toDisk("a")
            }

            then { assertEquals(emptyList(), progress) }
        }
    }

    @Test
    fun anEmptyContentIsAnEmptyFile() = test {
        given { answer(ByteArray(0), announced = true) }

        val inMemory = whenever {
            toDisk("empty")
            toMemory()
        }

        then {
            assertContentEquals(ByteArray(0), inMemory)
            assertContentEquals(ByteArray(0), files.getFile("empty"))
        }
    }

    @Test
    fun theQueryParametersWithAValueGoInTheUrl() = test {
        val query = given { mapOf("page" to 2, "q" to "a b", "none" to null) }

        given { answer(content, announced = true) }

        whenever {
            toMemory(query)
            toDisk("a", query)
        }

        then {
            val sent = server.requests.map { request -> request.url.parameters.entries().associate { it.key to it.value } }
            assertEquals(List(2) { mapOf("page" to listOf("2"), "q" to listOf("a b")) }, sent)
        }
    }

    @Test
    fun aResponseOutsideTwoHundredFailsWithItsBodyAndWritesNothing() = test {
        given { answer("gone".encodeToByteArray(), announced = true, status = HttpStatusCode.Gone) }

        val failures = whenever { listOf(failureOf { toMemory() }, failureOf { toDisk("a") }) }

        then {
            assertEquals(
                List(2) { HttpStatusCode.Gone to "gone" },
                failures.map { assertIs<NetworkResponseException>(it).let { failure -> failure.status to failure.error } }
            )
            assertNull(files.getFile("a"))
        }
    }
}
