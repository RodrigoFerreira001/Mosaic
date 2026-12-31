package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.test.coroutineTestCase
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ServerAdaptersTest {

    private val testGraph = graphOf("home")
    private val home = screenOf("home") { SimpleText(id = "title", text = "Hello") }

    private val lambda = lambdaServer {
        graph { testGraph }
        screen("home") { home }
    }
    private val ktor = ktorServer(ktorModuleOf(testGraph, mapOf("home" to home)))

    @AfterTest
    fun close() {
        lambda.close()
        ktor.close()
    }

    private fun answersTheGraphAndTheScreen(server: MosaicTestServer) = coroutineTestCase {
        val (graphResponse, screenResponse) = whenever {
            server.handle(request("GET", "/initialGraph")) to server.handle(request("GET", "/screens/home"))
        }

        then {
            assertEquals(200, graphResponse.status)
            assertTrue(graphResponse.matched)
            assertEquals(testGraph, json.decodeFromString(GraphResponse.serializer(), graphResponse.body.decodeToString()))
            assertEquals(home, json.decodeFromString(ScreenResponse.serializer(), screenResponse.body.decodeToString()))
        }
    }

    private fun answersAnUnmatched404(server: MosaicTestServer, path: String) = coroutineTestCase {
        val response = whenever { server.handle(request("GET", path)) }

        then {
            assertEquals(404, response.status)
            assertFalse(response.matched)
        }
    }

    @Test
    fun `the lambda server answers the graph and a screen as JSON that decodes back to them`() = answersTheGraphAndTheScreen(lambda)

    @Test
    fun `the ktor server answers the graph and a screen as JSON that decodes back to them`() = answersTheGraphAndTheScreen(ktor)

    @Test
    fun `the lambda server answers an unknown screen with an unmatched 404`() = answersAnUnmatched404(lambda, "/screens/missing")

    @Test
    fun `the lambda server answers an unknown path with an unmatched 404`() = answersAnUnmatched404(lambda, "/nothing")

    @Test
    fun `the ktor server answers a screen its route rejects with an unmatched 404`() = answersAnUnmatched404(ktor, "/screens/missing")

    @Test
    fun `the ktor server answers a path no route has with an unmatched 404`() = answersAnUnmatched404(ktor, "/nothing")

    @Test
    fun `a lambda route answers its own path and method only`() = coroutineTestCase {
        val server = whenever { lambdaServer { route("POST", "/api/save") { TestResponse.json("""{"ok":true}""") } } }

        then {
            assertEquals("""{"ok":true}""", server.handle(request("POST", "/api/save", "{}")).body.decodeToString())
            assertFalse(server.handle(request("GET", "/api/save")).matched)
        }
    }

    @Test
    fun `the ktor server can start again after it was closed`() = coroutineTestCase {
        given {
            ktor.handle(request("GET", "/initialGraph"))
            ktor.close()
        }

        val response = whenever { ktor.handle(request("GET", "/initialGraph")) }

        then { assertEquals(testGraph, json.decodeFromString(GraphResponse.serializer(), response.body.decodeToString())) }
    }
}
