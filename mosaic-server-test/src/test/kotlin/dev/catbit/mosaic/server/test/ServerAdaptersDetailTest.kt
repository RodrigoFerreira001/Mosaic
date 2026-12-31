package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.responses.version.VersionResponse
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.contentType
import io.ktor.server.request.host
import io.ktor.server.request.receiveText
import io.ktor.server.response.header
import io.ktor.server.response.respondText
import io.ktor.server.routing.post
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ServerAdaptersDetailTest {

    private fun TestResponse.text() = body.decodeToString()

    @Test
    fun `a test request reads its body, headers by any case and the first value of a query parameter`() = testCase {
        val request = whenever {
            TestRequest(
                method = "POST",
                path = "/p",
                query = mapOf("page" to listOf("1", "2")),
                headers = mapOf("x-token" to listOf("abc", "def")),
                body = "hi".encodeToByteArray()
            )
        }

        then {
            assertEquals("hi", request.bodyText)
            assertEquals("abc", request.header("X-Token"))
            assertNull(request.header("X-Missing"))
            assertEquals("1", request.queryParameter("page"))
            assertNull(request.queryParameter("missing"))
            assertNull(request.host)
        }
    }

    @Test
    fun `a test request without a body has no text`() = testCase {
        val request = whenever { request("GET", "/p") }

        then { assertNull(request.bodyText) }
    }

    @Test
    fun `a json response defaults to status 200 and the json content type, and an unmatched one names the request`() = testCase {
        val ok = given { TestResponse.json("{}") }

        val unmatched = whenever { TestResponse.unmatched(request("DELETE", "/x")) }

        then {
            assertEquals(200 to "application/json", ok.status to ok.contentType)
            assertTrue(ok.matched)
            assertEquals(emptyMap(), ok.headers)
            assertEquals(201, TestResponse.json("{}", status = 201).status)
            assertEquals(listOf(404, "text/plain", false), listOf(unmatched.status, unmatched.contentType, unmatched.matched))
            assertEquals("No handler for DELETE /x", unmatched.text())
        }
    }

    @Test
    fun `closing a server does nothing unless it holds resources`() = testCase {
        val server = given {
            object : MosaicTestServer {
                override suspend fun handle(request: TestRequest) = TestResponse.unmatched(request)
            }
        }

        val failure = whenever { failureOf { server.close() } }

        then { assertNull(failure) }
    }

    private val echo = ktorServer {
        routing {
            post("/echo") {
                call.response.header("X-Seen-Query", call.request.queryParameters.getAll("tag").orEmpty().joinToString())
                call.response.header("X-Seen-Header", call.request.headers.getAll("X-Custom").orEmpty().joinToString())
                call.response.header("X-Seen-Host", call.request.host())
                call.respondText("${call.request.contentType()}|${call.receiveText()}")
            }
            get("/teapot") { call.respondText("short and stout", status = HttpStatusCode(418, "I'm a teapot")) }
        }
    }

    @Test
    fun `the ktor server forwards the query, the headers, the host and the body with its content type`() = coroutineTestCase {
        val response = whenever {
            echo.handle(
                TestRequest(
                    method = "POST",
                    path = "/echo",
                    query = mapOf("tag" to listOf("a", "b")),
                    headers = mapOf(
                        "x-custom" to listOf("one", "two"),
                        "content-type" to listOf("text/plain"),
                        "content-length" to listOf("999"),
                        "host" to listOf("ignored.example")
                    ),
                    body = "payload".encodeToByteArray(),
                    host = "api.example"
                )
            )
        }

        then {
            assertEquals("text/plain|payload", response.text())
            assertEquals("a, b", response.headers["X-Seen-Query"])
            assertEquals("one,two", response.headers["X-Seen-Header"])
            assertEquals("api.example", response.headers["X-Seen-Host"])
            assertEquals("text/plain; charset=UTF-8", response.contentType)
            assertFalse(response.headers.keys.any { it.equals("content-type", ignoreCase = true) })
            assertFalse(response.headers.keys.any { it.equals("x-mosaic-test-route-matched", ignoreCase = true) })
            assertTrue(response.matched)
            echo.close()
        }
    }

    @Test
    fun `a body without a content type is sent as json, and a non-404 status of a route counts as matched`() = coroutineTestCase {
        val response = given { echo.handle(request("POST", "/echo", "{}")) }

        val teapot = whenever { echo.handle(request("GET", "/teapot")) }

        then {
            assertEquals("application/json|{}", response.text())
            assertEquals(418 to true, teapot.status to teapot.matched)
            echo.close()
        }
    }

    @Test
    fun `a lambda route for a host wins over the same route without one, which answers the other hosts`() = coroutineTestCase {
        val server = whenever {
            lambdaServer {
                route("get", "/who") { TestResponse.json("\"any\"") }
                route("GET", "/who", host = "cdn.example") { TestResponse.json("\"cdn\"") }
            }
        }

        then {
            assertEquals("\"cdn\"", server.handle(TestRequest("GET", "/who", emptyMap(), emptyMap(), null, host = "cdn.example")).text())
            assertEquals("\"any\"", server.handle(TestRequest("GET", "/who", emptyMap(), emptyMap(), null, host = "api.example")).text())
            assertEquals("\"any\"", server.handle(request("GET", "/who")).text())
        }
    }

    @Test
    fun `the lambda server answers version 1 until a version handler replaces it`() = coroutineTestCase {
        val default = given { lambdaServer {} }

        val custom = whenever { lambdaServer { version { VersionResponse(version = 7) } } }

        then {
            assertEquals(VersionResponse(1), json.decodeFromString(VersionResponse.serializer(), default.handle(request("GET", "/version")).text()))
            assertEquals(VersionResponse(7), json.decodeFromString(VersionResponse.serializer(), custom.handle(request("GET", "/version")).text()))
        }
    }

    @Test
    fun `the lambda server only answers the built-in routes on their methods, and the graph only when declared`() = coroutineTestCase {
        val server = given {
            lambdaServer {
                graph { graphOf("home") }
                screen("home") { screenOf("home") {} }
            }
        }

        val noGraph = whenever { lambdaServer { screen("home") { screenOf("home") {} } } }

        then {
            assertTrue(server.handle(request("POST", "/screens/home")).matched)
            assertFalse(server.handle(request("DELETE", "/screens/home")).matched)
            assertFalse(server.handle(request("POST", "/initialGraph")).matched)
            assertFalse(server.handle(request("POST", "/version")).matched)
            assertFalse(noGraph.handle(request("GET", "/initialGraph")).matched)
        }
    }
}
