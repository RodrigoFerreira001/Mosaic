package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import kotlinx.coroutines.runBlocking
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

    private fun MosaicTestServer.roundTrip() = runBlocking {
        val graphResponse = handle(request("GET", "/initialGraph"))
        val screenResponse = handle(request("GET", "/screens/home"))
        assertEquals(200, graphResponse.status)
        assertTrue(graphResponse.matched)
        assertEquals(testGraph, json.decodeFromString(GraphResponse.serializer(), graphResponse.body.decodeToString()))
        assertEquals(home, json.decodeFromString(ScreenResponse.serializer(), screenResponse.body.decodeToString()))
    }

    private fun MosaicTestServer.unmatched(path: String) = runBlocking {
        val response = handle(request("GET", path))
        assertEquals(404, response.status)
        assertFalse(response.matched)
    }

    @Test
    fun `the lambda server answers the graph and a screen as JSON that decodes back to them`() = lambda.roundTrip()

    @Test
    fun `the ktor server answers the graph and a screen as JSON that decodes back to them`() = ktor.roundTrip()

    @Test
    fun `the lambda server answers an unknown screen with an unmatched 404`() = lambda.unmatched("/screens/missing")

    @Test
    fun `the lambda server answers an unknown path with an unmatched 404`() = lambda.unmatched("/nothing")

    @Test
    fun `the ktor server answers a screen its route rejects with an unmatched 404`() = ktor.unmatched("/screens/missing")

    @Test
    fun `the ktor server answers a path no route has with an unmatched 404`() = ktor.unmatched("/nothing")

    @Test
    fun `a lambda route answers its own path and method only`() = runBlocking {
        val server = lambdaServer { route("POST", "/api/save") { TestResponse.json("""{"ok":true}""") } }
        assertEquals("""{"ok":true}""", server.handle(request("POST", "/api/save", "{}")).body.decodeToString())
        assertFalse(server.handle(request("GET", "/api/save")).matched)
    }

    @Test
    fun `the ktor server can start again after it was closed`() = runBlocking {
        ktor.roundTrip()
        ktor.close()
        ktor.roundTrip()
    }
}
