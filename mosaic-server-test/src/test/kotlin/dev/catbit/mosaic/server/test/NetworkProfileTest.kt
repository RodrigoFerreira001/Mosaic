package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.networking.DownloadFileToDisk
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class NetworkProfileTest {

    private val bigBody = ByteArray(1_250_000) { 'a'.code.toByte() }

    private fun server() = lambdaServer {
        graph { graphOf("home", "detail") }
        screen("home") {
            screenOf("home") {
                SimpleText(id = "home_title", text = "Home")
                Button(
                    id = "open",
                    text = "Open",
                    events = { Navigate(trigger = EventTriggers.onClick(), destination = "detail", navigatorId = "root") }
                )
                Button(
                    id = "ping",
                    text = "Ping",
                    events = {
                        SendNetworkRequest(
                            id = "ping_request",
                            trigger = EventTriggers.onClick(),
                            url = "https://api.example.com/ping",
                            method = httpGet()
                        )
                    }
                )
                Button(
                    id = "ping_with_timeout",
                    text = "Ping with timeout",
                    events = {
                        SendNetworkRequest(
                            id = "timed_request",
                            trigger = EventTriggers.onClick(),
                            url = "https://api.example.com/ping",
                            method = httpGet(),
                            timeouts = TimeoutsSchema(requestTimeoutMillis = 2_000)
                        )
                    }
                )
                Button(
                    id = "download",
                    text = "Download",
                    events = {
                        DownloadFileToDisk(
                            id = "download_request",
                            trigger = EventTriggers.onClick(),
                            url = "https://cdn.example.com/big.bin",
                            method = httpGet(),
                            targetFileName = "big.bin"
                        )
                    }
                )
                Button(
                    id = "fetch_big",
                    text = "Fetch big",
                    events = {
                        SendNetworkRequest(
                            id = "big_request",
                            trigger = EventTriggers.onClick(),
                            url = "https://api.example.com/big",
                            method = httpGet()
                        )
                    }
                )
            }
        }
        screen("detail") { screenOf("detail") { SimpleText(id = "detail_title", text = "Detail") } }
        route("GET", "/ping") { TestResponse.json("""{"pong":true}""") }
        route("GET", "/big.bin") { TestResponse(status = 200, body = bigBody) }
        route("GET", "/big") { TestResponse(status = 200, body = bigBody) }
    }

    private fun MosaicTestSession.triggerTimes(eventId: String, trigger: String) =
        timeline.entries.filterIsInstance<TimelineEntry.TriggerFired>()
            .filter { it.eventId == eventId && it.triggerName == trigger }
            .map { it.at }

    @Test
    fun `latency holds a screen while less virtual time than that has passed`() = mosaicTestCase(server()) {
        given {
            start()
            network = NetworkProfile(latencyMillis = 800)
            tile("open").click()
        }

        whenever { advanceTimeBy(300) }

        then {
            assertTrue(requests.toScreen("detail").single().pending, "the request finished after 300 of 800 ms")
            assertEquals("detail", currentScreen)
            tile("detail_title").assertDoesNotExist()
        }
    }

    @Test
    fun `the screen arrives once the latency has passed`() = mosaicTestCase(server()) {
        given {
            start()
            network = NetworkProfile(latencyMillis = 800)
        }

        val sentAt = given { clock.now }

        given { tile("open").click() }

        whenever {
            advanceTimeBy(900)
            waitForIdle()
        }

        then {
            val request = requests.toScreen("detail").single()
            assertFalse(request.pending)
            assertEquals(sentAt + 800, request.finishedAt)
            tile("detail_title").assertVisible()
        }
    }

    @Test
    fun `bandwidth spreads a download over the time its size implies`() = mosaicTestCase(server()) {
        given {
            start()
            network = NetworkProfile(bandwidthBytesPerSecond = 125_000)
        }

        val startedAt = given { clock.now }

        whenever {
            tile("download").click()
            waitForIdle()
        }

        then {
            val progress = triggerTimes("download_request", "OnDownloadProgress")
            assertTrue(progress.size > 1, timeline.describe())
            assertTrue(progress.first() < startedAt + 10_000, "the first progress came at ${progress.first()}")
            val finished = triggerTimes("download_request", "OnDownloadFinish").single()
            assertTrue(finished >= startedAt + 10_000, "1.25 MB at 125 kB/s finished at ${finished - startedAt} ms")
        }
    }

    @Test
    fun `offline makes every request fail like a refused connection`() = mosaicTestCase(server(), network = NetworkProfile.offline) {
        given { start() }

        val all = whenever { requests.all }

        then {
            assertTrue(all.isNotEmpty())
            assertTrue(all.all { it.failure?.contains("Connection refused") == true }, requests.describe())
            assertEquals(null, currentScreen)
        }
    }

    private fun MosaicTestSession.openTheDetailOffline() {
        start()
        network = NetworkProfile.offline
        tile("open").click()
        waitForIdle()
    }

    @Test
    fun `going offline after the first screen fails the next request`() = mosaicTestCase(server()) {
        whenever { openTheDetailOffline() }

        then {
            assertNotNull(requests.toScreen("detail").single().failure)
            tile("detail_title").assertDoesNotExist()
        }
    }

    @Test
    fun `the screen shown before going offline is still there on back`() = mosaicTestCase(server()) {
        given { openTheDetailOffline() }

        val went = whenever { back().also { waitForIdle() } }

        then {
            assertTrue(went)
            tile("home_title").assertVisible()
        }
    }

    @Test
    fun `a screen that failed offline opens once the network is back`() = mosaicTestCase(server()) {
        given {
            openTheDetailOffline()
            back()
            waitForIdle()
            network = NetworkProfile.wifi
        }

        whenever {
            tile("open").click()
            waitForIdle()
        }

        then { tile("detail_title").assertVisible() }
    }

    @Test
    fun `a request fails as a timeout at the timeout its schema declared`() = mosaicTestCase(server()) {
        given {
            start()
            network = NetworkProfile(latencyMillis = 5_000)
        }

        val sentAt = given { clock.now }

        given {
            tile("ping_with_timeout").click()
            waitForIdle()
        }

        val request = whenever { requests.to("/ping").single() }

        then {
            assertTrue(request.failure!!.contains("timeout", ignoreCase = true), request.toString())
            assertEquals(sentAt + 2_000, request.finishedAt)
            assertEquals(listOf(sentAt + 2_000), triggerTimes("timed_request", "OnFailure"))
        }
    }

    @Test
    fun `without a declared timeout the client default of 20 s applies`() = mosaicTestCase(server()) {
        given {
            start()
            network = NetworkProfile(latencyMillis = 30_000)
        }

        val sentAt = given { clock.now }

        whenever {
            tile("ping").click()
            waitForIdle()
        }

        then { assertEquals(sentAt + 20_000, requests.to("/ping").single().finishedAt) }
    }

    @Test
    fun `the same seed fails the same requests`() = testCase {
        fun failures(): List<Boolean> {
            var result = emptyList<Boolean>()
            mosaicTest(server()) {
                start()
                network = NetworkProfile(failureRate = 0.5, seed = 7)
                repeat(12) {
                    tile("ping").click()
                    waitForIdle()
                }
                result = requests.to("/ping").map { it.failure != null }
            }
            return result
        }

        val first = whenever { failures() }

        then {
            assertEquals(12, first.size)
            assertTrue(first.any { it } && first.any { !it }, first.toString())
            assertEquals(first, failures())
        }
    }

    @Test
    fun `a slow network finishes in far less real time than it simulates`() = mosaicTestCase(server()) {
        given {
            start()
            network = NetworkProfile.threeG
        }

        val virtualBefore = given { clock.now }
        val realBefore = given { System.currentTimeMillis() }

        given {
            tile("fetch_big").click()
            waitForIdle()
        }

        val virtual = given { clock.now - virtualBefore }

        val real = whenever { System.currentTimeMillis() - realBefore }

        then {
            assertTrue(virtual >= 13_000, "3G simulated only $virtual ms")
            assertTrue(real < virtual / 4, "took $real ms of real time for $virtual ms simulated")
        }
    }
}
