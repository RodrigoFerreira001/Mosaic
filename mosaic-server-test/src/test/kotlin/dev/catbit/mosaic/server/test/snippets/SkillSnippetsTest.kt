package dev.catbit.mosaic.server.test.snippets

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitUpdateData
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.networking.DownloadFileToDisk
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.event.builders.networking.httpPost
import dev.catbit.mosaic.server.builder.graph.Graph
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.test.DeviceProfile
import dev.catbit.mosaic.server.test.DeviceResources
import dev.catbit.mosaic.server.test.GoldenConfig
import dev.catbit.mosaic.server.test.GoldenTolerance
import dev.catbit.mosaic.server.test.NetworkProfile
import dev.catbit.mosaic.server.test.TestResponse
import dev.catbit.mosaic.server.test.assertRoundTrip
import dev.catbit.mosaic.server.test.assertValid
import dev.catbit.mosaic.server.test.ktorServer
import dev.catbit.mosaic.server.test.lambdaServer
import dev.catbit.mosaic.server.test.mosaicTest
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Every snippet of `skill/mosaic-server-test/SKILL.md`, compiled and run as written there. */
class SkillSnippetsTest {

    // region quick-start
    private fun checkoutServer() = lambdaServer {
        graph { Graph(startEntryId = "cart") { entry("cart"); entry("done") } }
        screen("cart") {
            Screen(id = "cart") {
                Column(id = "cart_root") {
                    Button(
                        id = "checkout",
                        text = "Checkout",
                        events = {
                            SendNetworkRequest(
                                id = "place_order",
                                trigger = EventTriggers.onClick(),
                                url = "https://api.example.com/orders",
                                method = httpPost(),
                                body = mapOf("items" to 2),
                                events = {
                                    Navigate(trigger = EventTriggers.onSuccess(), destination = "done", navigatorId = "root")
                                }
                            )
                        }
                    )
                }
            }
        }
        screen("done") {
            Screen(id = "done") { SimpleText(id = "thanks", text = "Thank you!") }
        }
        route("POST", "/orders") { TestResponse.json("""{"orderId":42}""") }
    }

    @Test
    fun `checkout places the order and shows the confirmation`() = mosaicTest(checkoutServer()) {
        start()
        assertEquals("cart", currentScreen)

        tile("checkout").click()
        waitForIdle()

        requests.assertRequested("/orders", times = 1)
        assertEquals("""{"items":2}""", requests.to("/orders").single().bodyText)
        assertEquals(listOf("cart", "done"), backStack)
        tile("thanks").assertText("Thank you!")
        timeline.assertInOrder("tile:checkout:OnClick", "start:place_order", "trigger:place_order:OnSuccess")
    }
    // endregion

    // region ktor-server
    private val graph = Graph(startEntryId = "home") { entry("home") }
    private val home = Screen(id = "home") { SimpleText(id = "title", text = "Welcome") }

    private fun Application.myBackend() {
        install(ContentNegotiation) { json(MosaicSerializer().json) }
        routing {
            get("/initialGraph") { call.respond(graph) }
            get("/screens/home") { call.respond(home) }
        }
    }

    @Test
    fun `the real backend module serves the home screen`() = mosaicTest(ktorServer { myBackend() }) {
        start()
        tile("title").assertText("Welcome")
        requests.toScreen("home").single().assertMosaicHeaders(platformName = "Android")
    }
    // endregion

    // region network
    @Test
    fun `offline shows nothing, and the same app works once the network is back`() =
        mosaicTest(checkoutServer(), network = NetworkProfile.offline) {
            start()
            assertNull(currentScreen)
            assertTrue(requests.all.all { it.failure != null })

            network = NetworkProfile.wifi
            clickText("Try again")
            waitForIdle()
            assertEquals("cart", currentScreen)
        }

    @Test
    fun `on 3G the order takes simulated time, not real time`() =
        mosaicTest(checkoutServer(), network = NetworkProfile.threeG) {
            start()
            val before = clock.now
            tile("checkout").click()
            waitForIdle()
            val order = requests.to("/orders").single()
            assertTrue(order.finishedAt!! - order.sentAt >= 400)
            assertTrue(clock.now > before)
        }
    // endregion

    // region device
    @Test
    fun `a dark tablet in Portuguese, turned to portrait`() = mosaicTest(
        checkoutServer(),
        device = DeviceProfile.tablet().copy(darkMode = true, locale = "pt-BR")
    ) {
        start()
        val first = requests.all.first()
        first.assertHeader("x-mosaic-locale", "pt-BR")
        first.assertHeader("x-mosaic-dark-mode", "true")
        rotate()
        assertEquals(DeviceProfile.Orientation.PORTRAIT, device.orientation)
    }
    // endregion

    // region resources
    private fun downloadServer() = lambdaServer {
        graph { Graph(startEntryId = "home") { entry("home") } }
        screen("home") {
            Screen(id = "home") {
                Button(
                    id = "download",
                    text = "Download",
                    events = {
                        DownloadFileToDisk(
                            id = "fetch_video",
                            trigger = EventTriggers.onClick(),
                            url = "https://cdn.example.com/video.bin",
                            method = httpGet(),
                            targetFileName = "video.bin"
                        )
                    }
                )
            }
        }
        route("GET", "/video.bin") { TestResponse(status = 200, body = ByteArray(50_000)) }
    }

    @Test
    fun `a full disk fires OnInsufficientDiskSpace`() = mosaicTest(downloadServer()) {
        start()
        resources.diskQuota(resources.diskUsedBytes + 10_000)
        tile("download").click()
        waitForIdle()
        assertTrue("trigger:fetch_video:OnInsufficientDiskSpace" in timeline.steps())
        assertNull(savedFile("video.bin"))
    }
    // endregion

    // region saved-data
    private fun settingsServer() = lambdaServer {
        graph { Graph(startEntryId = "settings") { entry("settings") } }
        screen("settings") {
            Screen(id = "settings") {
                Button(
                    id = "dark",
                    text = "Dark theme",
                    events = {
                        UpdateData(
                            trigger = EventTriggers.onClick(),
                            updates = { update(plainDataBase(), explicitUpdateData("theme", "dark")) }
                        )
                    }
                )
            }
        }
    }

    @Test
    fun `the chosen theme survives the process being killed`() = mosaicTest(settingsServer()) {
        seedPlainData("theme", "light")
        start()
        tile("dark").click()
        waitForIdle()
        killAndRestore()
        assertEquals("dark", savedPlainData("theme"))
        assertEquals("settings", currentScreen)
    }
    // endregion

    // region goldens
    @Test
    fun `the confirmation screen looks the same`() {
        val goldens = GoldenConfig(directory = Files.createTempDirectory("goldens").toFile(), record = true)
        mosaicTest(checkoutServer()) {
            start()
            tile("checkout").click()
            waitForIdle()
            assertScreenMatchesGolden("confirmation", config = goldens)
            tile("thanks").assertMatchesGolden("thanks", tolerance = GoldenTolerance.Exact, config = goldens)
        }
    }
    // endregion

    // region server-only
    @Test
    fun `every screen and the graph are valid`() {
        Graph(startEntryId = "home") { entry("home") }.assertRoundTrip()
        Screen(id = "home") {
            Button(
                id = "save",
                text = "Save",
                events = { Navigate(trigger = EventTriggers.onClick(), destination = "done", navigatorId = "root") }
            )
        }.assertValid()
    }
    // endregion
}
