package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.test.coroutineTestCase
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.host
import io.ktor.server.routing.routing
import kotlin.test.Test
import kotlin.test.assertEquals

class HostRoutingTest {

    private fun orders(host: String?) = TestRequest("GET", "/orders", emptyMap(), emptyMap(), null, host)

    @Test
    fun `a lambda route with a host answers only that host, and one without a host answers the rest`() = coroutineTestCase {
        val server = whenever {
            lambdaServer {
                route("GET", "/orders", host = "cdn.example.com") { TestResponse.json("\"cdn\"") }
                route("GET", "/orders") { TestResponse.json("\"api\"") }
            }
        }

        then {
            assertEquals("\"cdn\"", server.handle(orders("cdn.example.com")).body.decodeToString())
            assertEquals("\"api\"", server.handle(orders("api.example.com")).body.decodeToString())
        }
    }

    @Test
    fun `the ktor server receives the host, so host routes tell two services apart`() = coroutineTestCase {
        val server = whenever {
            ktorServer {
                routing {
                    host("cdn.example.com") { get("/orders") { call.respondText("cdn") } }
                    host("api.example.com") { get("/orders") { call.respondText("api") } }
                }
            }
        }

        then {
            try {
                assertEquals("cdn", server.handle(orders("cdn.example.com")).body.decodeToString())
                assertEquals("api", server.handle(orders("api.example.com")).body.decodeToString())
            } finally {
                server.close()
            }
        }
    }

    @Test
    fun `the session records the host the client called and hands it to the server`() = mosaicTestCase(
        lambdaServer {
            graph { graphOf("home") }
            screen("home") {
                screenOf("home") {
                    Button(id = "api", text = "API", events = {
                        SendNetworkRequest(id = "from_api", trigger = EventTriggers.onClick(), url = "https://api.example.com/orders", method = httpGet())
                    })
                    Button(id = "cdn", text = "CDN", events = {
                        SendNetworkRequest(id = "from_cdn", trigger = EventTriggers.onClick(), url = "https://cdn.example.com/orders", method = httpGet())
                    })
                }
            }
            route("GET", "/orders", host = "cdn.example.com") { TestResponse.json("[]") }
        }
    ) {
        given { start() }

        whenever {
            tile("api").click()
            waitForIdle()
            tile("cdn").click()
            waitForIdle()
        }

        then {
            val orders = requests.all.filter { it.path == "/orders" }
            assertEquals(listOf("api.example.com", "cdn.example.com"), orders.map { it.host })
            assertEquals(listOf(404, 200), orders.map { it.status })
            assertEquals("mosaic.test", requests.all.first().host)
        }
    }

}
