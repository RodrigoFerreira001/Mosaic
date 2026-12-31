package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpPost
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.test.failureOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RequestLogTest {

    private fun server() = lambdaServer {
        graph { graphOf("home", "detail", "missing") }
        screen("home") {
            screenOf("home") {
                Button(
                    id = "open",
                    text = "Open",
                    events = {
                        Navigate(
                            trigger = EventTriggers.onClick(),
                            destination = "detail",
                            navigatorId = "root",
                            data = mapOf("productId" to 42, "tab" to "reviews")
                        )
                    }
                )
                Button(
                    id = "save",
                    text = "Save",
                    events = {
                        SendNetworkRequest(
                            trigger = EventTriggers.onClick(),
                            url = "https://api.example.com/api/save?source=home",
                            method = httpPost(),
                            body = mapOf("name" to "Ada")
                        )
                    }
                )
                Button(
                    id = "broken",
                    text = "Broken",
                    events = { Navigate(trigger = EventTriggers.onClick(), destination = "missing", navigatorId = "root") }
                )
            }
        }
        screen("detail") { screenOf("detail") { SimpleText(id = "detail_title", text = "Detail") } }
        route("POST", "/api/save") { TestResponse.json("""{"saved":true}""") }
    }

    @Test
    fun `the app's requests are recorded in the order they were sent`() = mosaicTestCase(server()) {
        given { start() }

        whenever {
            tile("open").click()
            waitForIdle()
        }

        then {
            assertEquals(listOf("/version", "/initialGraph", "/screens/home", "/screens/detail"), requests.all.map { it.path })
            assertEquals((0..3).toList(), requests.all.map { it.index })
        }
    }

    @Test
    fun `a navigation request carries the navigation data as query and the standard headers`() = mosaicTestCase(server()) {
        given { start() }

        val request = whenever {
            tile("open").click()
            waitForIdle()
            requests.assertRequested("/screens/detail", times = 1)
        }

        then {
            assertEquals("GET", request.method)
            assertEquals("42", request.queryParameter("productId"))
            assertEquals("reviews", request.queryParameter("tab"))
            request.assertMosaicHeaders()
            request.assertHeader("x-mosaic-platform-name", "Android")
            assertEquals(200, request.status)
            assertTrue(request.matched)
            assertEquals("detail", currentScreen)
        }
    }

    @Test
    fun `a request the app sends to its own API is recorded with its body and query`() = mosaicTestCase(server()) {
        given { start() }

        val request = whenever {
            tile("save").click()
            waitForIdle()
            requests.assertRequested("/api/save")
        }

        then {
            assertEquals("POST", request.method)
            assertEquals("home", request.queryParameter("source"))
            assertEquals("""{"name":"Ada"}""", request.bodyText)
            assertTrue(request.matched)
        }
    }

    @Test
    fun `a screen the server does not define is answered with an error and marked unmatched`() = mosaicTestCase(server()) {
        given { start() }

        val request = whenever {
            tile("broken").click()
            waitForIdle()
            requests.assertRequested("/screens/missing")
        }

        then {
            assertEquals(404, request.status)
            assertFalse(request.matched)
            assertEquals(listOf(request), requests.unmatched)
        }
    }

    @Test
    fun `assertRequested fails listing the requests that were made`() = mosaicTestCase(server()) {
        given { start() }

        val failure = whenever { failureOf { requests.assertRequested("/screens/nowhere") } }

        then {
            val message = assertIs<AssertionError>(failure).message!!
            assertTrue("/screens/nowhere" in message, message)
            assertTrue("/screens/home" in message, message)
        }
    }

    @Test
    fun `assertHeader fails naming the header and both values`() = mosaicTestCase(server()) {
        given { start() }

        val failure = whenever { failureOf { requests.assertRequested("/screens/home").assertHeader("x-mosaic-locale", "pt-BR") } }

        then {
            val message = assertIs<AssertionError>(failure).message!!
            assertTrue("x-mosaic-locale" in message && "pt-BR" in message && "en-US" in message, message)
        }
    }

    @Test
    fun `assertNotRequested fails when the path was requested`() = mosaicTestCase(server()) {
        given { start() }

        val (requested, notRequested) = whenever {
            failureOf { requests.assertNotRequested("/screens/home") } to failureOf { requests.assertNotRequested("/screens/detail") }
        }

        then {
            assertIs<AssertionError>(requested)
            assertNull(notRequested)
        }
    }
}
