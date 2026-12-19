package dev.catbit.mosaic.sample.server.testing_guide

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.graph.Graph
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.test.NetworkProfile
import dev.catbit.mosaic.server.test.TestResponse
import dev.catbit.mosaic.server.test.lambdaServer
import dev.catbit.mosaic.server.test.mosaicTest
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NetworkSnippetsTest {

    // region network/presets
    @Test
    fun `presets and transfer time`() {
        assertEquals(1_000, NetworkProfile.threeG.transferMillis(93_750))
        assertEquals(400, NetworkProfile.threeG.latencyMillis)
        assertEquals(0, NetworkProfile.instant.transferMillis(10_000_000))
        assertEquals(1.0 / 3, NetworkProfile.flaky.failureRate)
        assertTrue(NetworkProfile.offline.offline)
        val custom = NetworkProfile.fourG.copy(failureRate = 0.1, seed = 7)
        assertEquals(60, custom.latencyMillis)
    }
    // endregion

    // region network/offline-start
    @Test
    fun `offline, the app starts on its failure screen and recovers once the network is back`() =
        mosaicTest(checkoutServer(), network = NetworkProfile.offline) {
            start()
            assertNull(currentScreen)
            assertTrue(requests.all.all { it.failure != null })

            network = NetworkProfile.wifi
            clickText("Try again")
            waitForIdle()
            assertEquals("cart", currentScreen)
        }
    // endregion

    // region network/timeouts
    private val reportCalls = AtomicInteger()

    private fun reportServer() = lambdaServer {
        graph { Graph(startEntryId = "reports") { entry("reports") } }
        screen("reports") {
            Screen(id = "reports") {
                Column(id = "reports_root") {
                    Button(
                        id = "download_report",
                        text = "Report",
                        events = {
                            SendNetworkRequest(
                                id = "load_report",
                                trigger = EventTriggers.onClick(),
                                url = "https://api.example.com/report",
                                method = httpGet(),
                                timeouts = TimeoutsSchema(requestTimeoutMillis = 2_000)
                            )
                        }
                    )
                }
            }
        }
        route("GET", "/report") {
            reportCalls.incrementAndGet()
            TestResponse.json("""{"rows":"${"x".repeat(300_000)}"}""")
        }
    }

    @Test
    fun `a body too slow for the request's timeout fails in virtual time`() =
        mosaicTest(reportServer(), network = NetworkProfile.threeG) {
            start()
            tile("download_report").click()
            waitForIdle()

            val report = requests.to("/report").single()
            assertEquals(2_000, report.finishedAt!! - report.sentAt)
            assertEquals(null, report.status)
            assertTrue(report.failure!!.startsWith("Request timeout has expired"), report.failure)
            assertEquals(1, reportCalls.get())
            assertTrue("trigger:load_report:OnFailure" in timeline.steps())
        }
    // endregion

    // region network/flaky
    private fun pingServer() = lambdaServer {
        graph { Graph(startEntryId = "ping") { entry("ping") } }
        screen("ping") {
            Screen(id = "ping") {
                Column(id = "ping_root") {
                    Button(
                        id = "ping",
                        text = "Ping",
                        events = {
                            SendNetworkRequest(id = "ping", trigger = EventTriggers.onClick(), url = "https://api.example.com/ping", method = httpGet())
                        }
                    )
                }
            }
        }
        route("GET", "/ping") { TestResponse.json("{}") }
    }

    private fun pingOutcomes(seed: Long): List<Boolean> {
        var outcomes = emptyList<Boolean>()
        mosaicTest(pingServer()) {
            start()
            network = NetworkProfile.flaky.copy(seed = seed)
            repeat(8) {
                tile("ping").click()
                waitForIdle()
            }
            outcomes = requests.to("/ping").map { it.failure == null }
        }
        return outcomes
    }

    @Test
    fun `the same seed fails the same requests`() {
        val first = pingOutcomes(seed = 42)
        assertEquals(first, pingOutcomes(seed = 42))
        assertTrue(false in first && true in first, first.toString())
    }
    // endregion
}
