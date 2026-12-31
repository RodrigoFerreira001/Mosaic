@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.catbit.mosaic.client.data.data_sources.network

import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.test.coroutineTestCase
import io.ktor.http.HttpMethod
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

@JsFun("""() => {
    const proto = XMLHttpRequest.prototype;
    window.__mosaicXhr = { sent: [], setRequestHeader: proto.setRequestHeader, send: proto.send };
    proto.setRequestHeader = function (name, value) {
        (this.__mosaicHeaders = this.__mosaicHeaders || {})[name] = value;
        return window.__mosaicXhr.setRequestHeader.call(this, name, value);
    };
    proto.send = function (body) {
        window.__mosaicXhr.sent.push({ headers: this.__mosaicHeaders || {}, timeout: this.timeout });
        return window.__mosaicXhr.send.call(this, body);
    };
}""")
private external fun recordXhr()

@JsFun("""() => {
    const proto = XMLHttpRequest.prototype;
    proto.setRequestHeader = window.__mosaicXhr.setRequestHeader;
    proto.send = window.__mosaicXhr.send;
}""")
private external fun stopRecordingXhr()

@JsFun("() => window.__mosaicXhr.sent.length")
private external fun sentCount(): Int

@JsFun("(index, name) => window.__mosaicXhr.sent[index].headers[name] ?? null")
private external fun sentHeader(index: Int, name: String): String?

@JsFun("(index) => window.__mosaicXhr.sent[index].timeout")
private external fun sentTimeout(index: Int): Int

class XhrTransfersWasmJsTest {

    @BeforeTest
    fun record() = recordXhr()

    @AfterTest
    fun stop() = stopRecordingXhr()

    private val missing = "/mosaic-test-missing-file"

    @Test
    fun downloadsAndUploadsCarryTheMosaicHeadersAndTheDefaultTimeout() = coroutineTestCase {
        whenever {
            withTestStorage(appVersion = "3.1") {
                val network = get<MosaicNetwork>()
                get<MosaicFileSystem>().saveFile("upload.txt", "hello".encodeToByteArray())
                val file = assertNotNull(get<MosaicFileSystem>().getFilePlatformFile("upload.txt"))
                network.downloadFileToMemory(missing, mapOf("x-call" to "1"), body = null, httpMethod = HttpMethod.Get)
                network.downloadFileToDisk(missing, body = null, httpMethod = HttpMethod.Get, targetFileName = "d")
                network.downloadFile(missing, body = null, httpMethod = HttpMethod.Get, targetFileName = "d")
                network.uploadFile(missing, httpMethod = HttpMethod.Post, contentType = "text/plain", platformFile = file)
            }
        }

        then {
            assertEquals(4, sentCount())
            repeat(4) { index ->
                assertEquals("3.1", sentHeader(index, "x-mosaic-app-version"), "request $index")
                assertEquals("WasmJs", sentHeader(index, "x-mosaic-platform-name"), "request $index")
                assertEquals(20_000, sentTimeout(index), "request $index")
            }
            assertEquals("1", sentHeader(0, "x-call"))
        }
    }

    @Test
    fun aRequestTimeoutOfItsOwnReplacesTheDefault() = coroutineTestCase {
        whenever {
            withTestStorage {
                get<MosaicNetwork>().downloadFileToMemory(
                    url = missing,
                    timeouts = TimeoutsSchema(requestTimeoutMillis = 1_500),
                    body = null,
                    httpMethod = HttpMethod.Get
                )
            }
        }

        then { assertEquals(1_500, sentTimeout(0)) }
    }
}
