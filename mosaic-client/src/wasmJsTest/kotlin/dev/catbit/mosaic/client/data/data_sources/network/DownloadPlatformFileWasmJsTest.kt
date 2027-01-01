@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.catbit.mosaic.client.data.data_sources.network

import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.exceptions.NetworkResponseException
import dev.catbit.mosaic.client.test.support.FakeServer
import dev.catbit.mosaic.client.test.support.transferServer
import dev.catbit.mosaic.client.test.support.TransferServer
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.test.assertSameBytes
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import io.ktor.client.HttpClient
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.test.runTest
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.Test

@JsFun("""() => {
    const proto = HTMLAnchorElement.prototype;
    window.__mosaicAnchors = { click: proto.click, names: [] };
    proto.click = function () { window.__mosaicAnchors.names.push(this.download); };
}""")
private external fun recordAnchors()

@JsFun("() => { HTMLAnchorElement.prototype.click = window.__mosaicAnchors.click; }")
private external fun restoreAnchors()

@JsFun("() => window.__mosaicAnchors.names.join()")
private external fun downloadedNames(): String

class DownloadPlatformFileWasmJsTest {

    private class Downloads(val server: TransferServer, val files: MosaicFileSystem) {
        private val client = HttpClient(FakeServer().engine)
        val progress = mutableListOf<Float>()

        suspend fun toMemory(url: String = "http://f/a", query: Map<String, Any?>? = null, headers: Map<String, String> = emptyMap(), body: String? = null): ByteArray? {
            var content: ByteArray? = null
            downloadPlatformFileToMemory(client, url, headers, body, HttpMethod.Post, query, null, { progress += it }, { content = it })
            return content
        }

        suspend fun toDisk(name: String) =
            downloadPlatformFileToDisk(client, files, "http://f/a", emptyMap(), null, HttpMethod.Get, null, null, name, { progress += it }, { })

        suspend fun toDevice(name: String) =
            downloadPlatformFileToPublicStorage(client, "http://f/a", emptyMap(), null, HttpMethod.Get, null, null, name, null, { progress += it }, { })
    }

    private val content = ByteArray(20_000) { (it % 251).toByte() }

    private fun test(block: suspend TestCase<Downloads>.() -> Unit) = runTest {
        val server = transferServer()
        try {
            withTestStorage { testCase(Downloads(server, get())) { block() } }
        } finally {
            server.close()
        }
    }

    @Test
    fun theContentArrivesWholeInMemoryAndOnDisk() = test {
        given { server.respond(body = content) }

        val inMemory = whenever {
            toDisk("whole")
            toMemory()
        }

        then {
            assertSameBytes(content, inMemory)
            assertSameBytes(content, files.getFile("whole"))
            assertEquals(1f, progress.last())
        }
    }

    @Test
    fun theHeadersTheBodyAndTheQueryReachTheServerAsTheyWereGiven() = test {
        whenever { toMemory("http://f/a?v=1", mapOf("q" to "a b", "none" to null), mapOf("x-quoted" to "a \"b\" \\c"), """{"a":1}""") }

        then {
            val sent = server.transfers.single()
            assertEquals("POST" to "http://f/a?v=1&q=a+b", sent.method to sent.url)
            assertEquals("a \"b\" \\c", sent.headers["x-quoted"])
            assertEquals("""{"a":1}""", sent.body)
        }
    }

    @Test
    fun aResponseOutsideTwoHundredFailsWithItsBodyAndWritesNothing() = test {
        given { server.respond(status = 410, body = "gone".encodeToByteArray()) }

        val failures = whenever { listOf(failureOf { toMemory() }, failureOf { toDisk("a") }) }

        then {
            assertEquals(
                List(2) { HttpStatusCode.Gone to "gone" },
                failures.map { assertIs<NetworkResponseException>(it).let { failure -> failure.status to failure.error } }
            )
            assertNull(files.getFile("a"))
        }
    }

    @Test
    fun aServerThatIsNotThereFails() = runTest {
        withTestStorage {
            testCase(this) {
                val failure = whenever {
                    failureOf {
                        downloadPlatformFileToMemory(
                            HttpClient(FakeServer().engine), "http://localhost:1/a", emptyMap(), null, HttpMethod.Get, null, null, { }, { }
                        )
                    }
                }

                then { assertEquals(true, failure?.message?.contains("Download failed: network error"), "$failure") }
            }
        }
    }

    @Test
    fun aDownloadToTheDeviceIsHandedToTheBrowserUnderItsName() = test {
        given {
            server.respond(body = content)
            recordAnchors()
        }

        whenever {
            try {
                toDevice("report.pdf")
            } finally {
                restoreAnchors()
            }
        }

        then { assertEquals("report.pdf", downloadedNames()) }
    }
}
