package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import kotlin.test.Test
import kotlin.test.assertEquals

class SessionSmokeTest {

    @Test
    fun `a lambda server renders its first screen`() = mosaicTest(
        server = lambdaServer {
            graph { graphOf("home") }
            screen("home") { screenOf("home") { SimpleText(id = "title", text = "Hello") } }
        }
    ) {
        start()
        tile("title").assertVisible().assertText("Hello")
        assertEquals("home", currentScreen)
    }

    @Test
    fun `a ktor module renders its first screen`() = mosaicTest(
        server = ktorServer(
            ktorModuleOf(graphOf("home"), mapOf("home" to screenOf("home") { SimpleText(id = "title", text = "From Ktor") }))
        )
    ) {
        start()
        tile("title").assertVisible().assertText("From Ktor")
        assertEquals(listOf(200, 200, 200), requests.all.map { it.status })
    }
}
