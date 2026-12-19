package dev.catbit.mosaic.sample.server.testing_guide

import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.responses.version.VersionResponse
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.sample.server.module
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.graph.Graph
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.test.DeviceProfile
import dev.catbit.mosaic.server.test.MosaicTestServer
import dev.catbit.mosaic.server.test.MosaicTestSession
import dev.catbit.mosaic.server.test.TestRequest
import dev.catbit.mosaic.server.test.TestResponse
import dev.catbit.mosaic.server.test.ktorServer
import dev.catbit.mosaic.server.test.lambdaServer
import dev.catbit.mosaic.server.test.mosaicTest
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.host
import io.ktor.server.routing.routing
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class ServersSnippetsTest {

    // region servers/ktor
    private val welcomeGraph = Graph(startEntryId = "home") { entry("home") }
    private val welcomeScreen = Screen(id = "home") { SimpleText(id = "title", text = "Welcome") }

    private fun Application.myBackend() {
        install(ContentNegotiation) { json(MosaicSerializer().json) }
        routing {
            get("/initialGraph") { call.respond(welcomeGraph) }
            get("/screens/home") { call.respond(welcomeScreen) }
        }
    }

    @Test
    fun `the real backend module serves the home screen`() = mosaicTest(ktorServer { myBackend() }) {
        start()
        tile("title").assertText("Welcome")
        assertEquals(listOf("/version"), requests.unmatched.map { it.path })
    }
    // endregion

    // region servers/ktor-showroom
    @Test
    fun `the showroom's own module answers its home screen`() {
        ktorServer(Application::module).use { server ->
            val home = runBlocking { server.handle(TestRequest("GET", "/screens/home", emptyMap(), emptyMap(), null)) }
            assertEquals(200, home.status)
        }
    }
    // endregion

    // region servers/lambda
    private fun catalogServer() = lambdaServer {
        graph { Graph(startEntryId = "catalog") { entry("catalog") } }
        version { VersionResponse(version = 3) }
        screen("catalog") { request ->
            val dark = request.header("x-mosaic-dark-mode") == "true"
            Screen(id = "catalog") {
                Column(id = "catalog_root") {
                    SimpleText(id = "theme", text = if (dark) "Dark catalog" else "Light catalog")
                    Button(
                        id = "prices",
                        text = "Prices",
                        events = {
                            SendNetworkRequest(
                                id = "load_prices",
                                trigger = EventTriggers.onClick(),
                                url = "https://api.example.com/prices?currency=EUR",
                                method = httpGet()
                            )
                        }
                    )
                    Button(
                        id = "stock",
                        text = "Stock",
                        events = {
                            SendNetworkRequest(
                                id = "load_stock",
                                trigger = EventTriggers.onClick(),
                                url = "https://api.example.com/stock",
                                method = httpGet()
                            )
                        }
                    )
                }
            }
        }
        route("GET", "/prices") { request ->
            TestResponse.json("""{"currency":"${request.queryParameter("currency")}"}""")
        }
    }

    @Test
    fun `a lambda server answers by path and reads the request`() =
        mosaicTest(catalogServer(), device = DeviceProfile.phone().copy(darkMode = true)) {
            start()
            tile("theme").assertText("Dark catalog")

            tile("prices").click()
            waitForIdle()
            assertEquals("EUR", requests.assertRequested("/prices").queryParameter("currency"))
            assertEquals(listOf("trigger:load_prices:OnStart", "trigger:load_prices:OnSuccess"), timeline.steps().filter { it.startsWith("trigger:load_prices") })

            tile("stock").click()
            waitForIdle()
            assertEquals(listOf("/stock"), requests.unmatched.map { it.path })
            assertEquals(404, requests.to("/stock").single().status)
            assertEquals(listOf("trigger:load_stock:OnStart", "trigger:load_stock:OnFailure"), timeline.steps().filter { it.startsWith("trigger:load_stock") })
        }
    // endregion

    // region servers/host
    private fun ordersScreen() = Screen(id = "orders") {
        Column(id = "orders_root") {
            Button(
                id = "from_api",
                text = "From the API",
                events = {
                    SendNetworkRequest(id = "api_orders", trigger = EventTriggers.onClick(), url = "https://api.example.com/orders", method = httpGet())
                }
            )
            Button(
                id = "from_cdn",
                text = "From the CDN",
                events = {
                    SendNetworkRequest(id = "cdn_orders", trigger = EventTriggers.onClick(), url = "https://cdn.example.com/orders", method = httpGet())
                }
            )
        }
    }

    private fun twoServicesServer() = lambdaServer {
        graph { Graph(startEntryId = "orders") { entry("orders") } }
        screen("orders") { ordersScreen() }
        route("GET", "/orders", host = "cdn.example.com") { TestResponse.json("""{"from":"cdn"}""") }
        route("GET", "/orders") { TestResponse.json("""{"from":"api"}""") }
    }

    private fun Application.twoServicesBackend() {
        install(ContentNegotiation) { json(MosaicSerializer().json) }
        routing {
            get("/initialGraph") { call.respond(Graph(startEntryId = "orders") { entry("orders") }) }
            get("/screens/orders") { call.respond(ordersScreen()) }
            host("api.example.com") { get("/orders") { call.respondText("""{"from":"api"}""", ContentType.Application.Json) } }
            host("cdn.example.com") { get("/orders") { call.respondText("""{"from":"cdn"}""", ContentType.Application.Json) } }
        }
    }

    private fun MosaicTestSession.callBothServices() {
        start()
        tile("from_api").click()
        waitForIdle()
        tile("from_cdn").click()
        waitForIdle()
        val orders = requests.to("/orders")
        assertEquals(listOf("api.example.com", "cdn.example.com"), orders.map { it.host })
        assertEquals(listOf(200, 200), orders.map { it.status })
        assertEquals("mosaic.test", requests.to("/initialGraph").single().host)
    }

    @Test
    fun `a lambda route can answer one host only`() = mosaicTest(twoServicesServer()) { callBothServices() }

    @Test
    fun `a Ktor module can route by host`() = mosaicTest(ktorServer { twoServicesBackend() }) { callBothServices() }
    // endregion

    // region servers/custom
    class RecordedServer(serializer: MosaicSerializer = MosaicSerializer()) : MosaicTestServer {

        private val answers = mapOf(
            "/initialGraph" to serializer.json.encodeToString(
                GraphResponse.serializer(),
                Graph(startEntryId = "home") { entry("home") }
            ),
            "/screens/home" to serializer.json.encodeToString(
                ScreenResponse.serializer(),
                Screen(id = "home") { SimpleText(id = "title", text = "From a recording") }
            ),
            "/version" to """{"version":1}"""
        )

        override suspend fun handle(request: TestRequest): TestResponse =
            answers[request.path]?.let { TestResponse.json(it) } ?: TestResponse.unmatched(request)
    }

    @Test
    fun `any MosaicTestServer can back a session`() = mosaicTest(RecordedServer()) {
        start()
        tile("title").assertText("From a recording")
        assertEquals(emptyList(), requests.unmatched)
    }
    // endregion

}
