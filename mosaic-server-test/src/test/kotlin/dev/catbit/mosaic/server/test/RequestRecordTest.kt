package dev.catbit.mosaic.server.test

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
    fun `a recorded request reads its body, a header by any case and the first value of a query parameter`() {
        val request = recorded(query = mapOf("page" to listOf("1", "2")), body = "hi".encodeToByteArray())

        assertEquals("hi", request.bodyText)
        assertNull(recorded().bodyText)
        assertEquals("Pixel", request.header("X-Mosaic-Device"))
        assertNull(request.header("x-missing"))
        assertEquals("1", request.queryParameter("page"))
        assertNull(request.queryParameter("missing"))
    }

    @Test
    fun `a request is pending until it finishes`() {
        val request = recorded()
        assertTrue(request.pending)

        request.finishedAt = 30

        assertFalse(request.pending)
    }

    @Test
    fun `assertHeader names the request, the expected value and what came instead`() {
        val request = recorded()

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

    @Test
    fun `assertMosaicHeaders checks the standard headers are there and each value given`() {
        val request = recorded()

        request.assertMosaicHeaders()
        request.assertMosaicHeaders(platformName = "Android", deviceName = "Pixel", appVersion = "1.2", locale = "pt-BR")
        listOf(
            "x-mosaic-platform-name" to { request.assertMosaicHeaders(platformName = "iOS") },
            "x-mosaic-device" to { request.assertMosaicHeaders(deviceName = "iPhone") },
            "x-mosaic-app-version" to { request.assertMosaicHeaders(appVersion = "9") },
            "x-mosaic-locale" to { request.assertMosaicHeaders(locale = "en-US") }
        ).forEach { (header, check) -> assertTrue("header '$header'" in message(check)!!, header) }
        assertEquals(
            "Request #0 GET /screens/home is missing the headers [x-mosaic-timezone, x-mosaic-dark-mode]",
            message { recorded(headers = standardHeaders - "x-mosaic-timezone" - "x-mosaic-dark-mode").assertMosaicHeaders() }
        )
    }

    @Test
    fun `a request describes its query and how it ended`() {
        val pending = recorded(query = mapOf("tag" to listOf("a", "b"), "page" to listOf("1")))
        val answered = recorded(index = 1).apply { status = 200; matched = true }
        val unmatched = recorded(index = 2).apply { status = 404 }
        val failed = recorded(index = 3).apply { status = 200; failure = "timeout" }

        assertEquals("#0 GET /screens/home?tag=a&tag=b&page=1 -> pending", pending.toString())
        assertEquals("#1 GET /screens/home -> 200", answered.toString())
        assertEquals("#2 GET /screens/home -> 404 (unmatched)", unmatched.toString())
        assertEquals("#3 GET /screens/home -> failed: timeout", failed.toString())
    }

    @Test
    fun `the log numbers requests, filters them by path and lists the finished ones no route matched`() {
        val log = RequestLog()
        val home = log.add { recorded(index = it) }
        val graph = log.add { recorded(index = it, path = "/initialGraph").apply { finishedAt = 5; matched = true } }
        val missing = log.add { recorded(index = it, path = "/screens/missing").apply { finishedAt = 6 } }

        assertEquals(listOf(0, 1, 2), log.all.map { it.index })
        assertEquals(listOf(home), log.toScreen("home"))
        assertEquals(listOf(graph), log.to("/initialGraph"))
        assertEquals(listOf(missing), log.unmatched)
    }

    @Test
    fun `assertRequested returns the last hit and fails without one or with another count`() {
        val log = RequestLog()
        assertEquals("No request to /screens/home. Requests sent:\n  (none)", message { log.assertRequested("/screens/home") })
        log.add { recorded(index = it) }
        val last = log.add { recorded(index = it) }

        assertSame(last, log.assertRequested("/screens/home"))
        assertSame(last, log.assertRequested("/screens/home", times = 2))
        assertEquals(
            "Expected 3 requests to /screens/home but found 2. Requests sent:\n  #0 GET /screens/home -> pending\n  #1 GET /screens/home -> pending",
            message { log.assertRequested("/screens/home", times = 3) }
        )
    }

    @Test
    fun `assertNotRequested fails once the path was requested`() {
        val log = RequestLog()
        log.assertNotRequested("/screens/home")
        log.add { recorded(index = it) }

        assertEquals(
            "Expected no request to /screens/home. Requests sent:\n  #0 GET /screens/home -> pending",
            message { log.assertNotRequested("/screens/home") }
        )
    }
}
