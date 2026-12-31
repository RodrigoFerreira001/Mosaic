package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class RequestRecordTest {

    private val standardHeaders = RecordedRequest.STANDARD_HEADERS.associateWith { listOf("v") } + mapOf(
        "x-mosaic-platform-name" to listOf("Android"),
        "x-mosaic-device" to listOf("Pixel"),
        "x-mosaic-app-version" to listOf("1.2"),
        "x-mosaic-locale" to listOf("pt-BR")
    )

    private fun recorded(
        index: Int = 0,
        path: String = "/screens/home",
        query: Map<String, List<String>> = emptyMap(),
        headers: Map<String, List<String>> = standardHeaders,
        body: ByteArray? = null
    ) = RecordedRequest(index, "GET", "api.example", path, query, headers, body, sentAt = 10)

    private fun message(block: () -> Unit) = assertFailsWith<AssertionError> { block() }.message

    @Test
    fun `a recorded request reads its body, a header by any case and the first value of a query parameter`() = testCase {
        val request = whenever { recorded(query = mapOf("page" to listOf("1", "2")), body = "hi".encodeToByteArray()) }

        then {
            assertEquals("hi", request.bodyText)
            assertNull(recorded().bodyText)
            assertEquals("Pixel", request.header("X-Mosaic-Device"))
            assertNull(request.header("x-missing"))
            assertEquals("1", request.queryParameter("page"))
            assertNull(request.queryParameter("missing"))
        }
    }

    @Test
    fun `a request is pending until it finishes`() = testCase {
        val request = given { recorded() }

        given { assertTrue(request.pending) }

        whenever { request.finishedAt = 30 }

        then { assertFalse(request.pending) }
    }

    @Test
    fun `assertHeader names the request, the expected value and what came instead`() = testCase {
        val request = whenever { recorded() }

        then {
            request.assertHeader("x-mosaic-device", "Pixel")
            assertEquals(
                "Request #0 GET /screens/home: header 'x-mosaic-device' expected 'Phone' but was 'Pixel'",
                message { request.assertHeader("x-mosaic-device", "Phone") }
            )
            assertEquals(
                "Request #0 GET /screens/home: header 'x-token' expected 'a' but was absent",
                message { request.assertHeader("x-token", "a") }
            )
        }
    }

    @Test
    fun `assertMosaicHeaders passes when the standard headers are there with the values given`() = testCase {
        val request = given { recorded() }

        val failures = whenever {
            listOf(
                failureOf { request.assertMosaicHeaders() },
                failureOf { request.assertMosaicHeaders(platformName = "Android", deviceName = "Pixel", appVersion = "1.2", locale = "pt-BR") }
            )
        }

        then { assertEquals(listOf(null, null), failures) }
    }

    @Test
    fun `assertMosaicHeaders fails naming the header with another value`() = testCase {
        val request = given { recorded() }

        forEachCase(
            listOf(
                "x-mosaic-platform-name" to { request.assertMosaicHeaders(platformName = "iOS") },
                "x-mosaic-device" to { request.assertMosaicHeaders(deviceName = "iPhone") },
                "x-mosaic-app-version" to { request.assertMosaicHeaders(appVersion = "9") },
                "x-mosaic-locale" to { request.assertMosaicHeaders(locale = "en-US") }
            )
        ) { (header, check) ->
            val message = whenever { message(check) }

            then { assertTrue("header '$header'" in message.orEmpty(), message) }
        }
    }

    @Test
    fun `assertMosaicHeaders fails listing the missing headers`() = testCase {
        val request = given { recorded(headers = standardHeaders - "x-mosaic-timezone" - "x-mosaic-dark-mode") }

        val message = whenever { message { request.assertMosaicHeaders() } }

        then { assertEquals("Request #0 GET /screens/home is missing the headers [x-mosaic-timezone, x-mosaic-dark-mode]", message) }
    }

    @Test
    fun `a request describes its query and how it ended`() = testCase {
        val pending = given { recorded(query = mapOf("tag" to listOf("a", "b"), "page" to listOf("1"))) }
        val answered = given { recorded(index = 1).apply { status = 200; matched = true } }
        val unmatched = given { recorded(index = 2).apply { status = 404 } }

        val failed = whenever { recorded(index = 3).apply { status = 200; failure = "timeout" } }

        then {
            assertEquals("#0 GET /screens/home?tag=a&tag=b&page=1 -> pending", pending.toString())
            assertEquals("#1 GET /screens/home -> 200", answered.toString())
            assertEquals("#2 GET /screens/home -> 404 (unmatched)", unmatched.toString())
            assertEquals("#3 GET /screens/home -> failed: timeout", failed.toString())
        }
    }

    @Test
    fun `the log numbers requests, filters them by path and lists the finished ones no route matched`() = testCase {
        val log = given { RequestLog() }
        val home = given { log.add { recorded(index = it) } }
        val graph = given { log.add { recorded(index = it, path = "/initialGraph").apply { finishedAt = 5; matched = true } } }

        val missing = whenever { log.add { recorded(index = it, path = "/screens/missing").apply { finishedAt = 6 } } }

        then {
            assertEquals(listOf(0, 1, 2), log.all.map { it.index })
            assertEquals(listOf(home), log.toScreen("home"))
            assertEquals(listOf(graph), log.to("/initialGraph"))
            assertEquals(listOf(missing), log.unmatched)
        }
    }

    @Test
    fun `assertRequested returns the last hit`() = testCase {
        val log = given { RequestLog().apply { add { recorded(index = it) } } }
        val last = given { log.add { recorded(index = it) } }

        val found = whenever { listOf(log.assertRequested("/screens/home"), log.assertRequested("/screens/home", times = 2)) }

        then { found.forEach { assertSame(last, it) } }
    }

    @Test
    fun `assertRequested fails without a hit`() = testCase {
        val log = given { RequestLog() }

        val message = whenever { message { log.assertRequested("/screens/home") } }

        then { assertEquals("No request to /screens/home. Requests sent:\n  (none)", message) }
    }

    @Test
    fun `assertRequested fails with another count of hits`() = testCase {
        val log = given {
            RequestLog().apply {
                add { recorded(index = it) }
                add { recorded(index = it) }
            }
        }

        val message = whenever { message { log.assertRequested("/screens/home", times = 3) } }

        then {
            assertEquals(
                "Expected 3 requests to /screens/home but found 2. Requests sent:\n  #0 GET /screens/home -> pending\n  #1 GET /screens/home -> pending",
                message
            )
        }
    }

    @Test
    fun `assertNotRequested fails once the path was requested`() = testCase {
        val log = given { RequestLog() }

        given { log.assertNotRequested("/screens/home") }

        whenever { log.add { recorded(index = it) } }

        then {
            assertEquals(
                "Expected no request to /screens/home. Requests sent:\n  #0 GET /screens/home -> pending",
                message { log.assertNotRequested("/screens/home") }
            )
        }
    }
}
