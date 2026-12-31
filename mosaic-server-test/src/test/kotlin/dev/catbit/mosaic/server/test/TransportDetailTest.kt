package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.server.builder.event.builders.networking.DownloadFileToDisk
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TransportDetailTest {

    private val slowBodyHits = AtomicInteger()
    private val download = ByteArray(50_000) { (it % 251).toByte() }

    private fun server() = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                Button(
                    id = "slow",
                    text = "Slow",
                    events = {
                        SendNetworkRequest(
                            id = "slow_request",
                            trigger = EventTriggers.onClick(),
                            url = "https://api.example.com/slow",
                            method = httpGet(),
                            timeouts = TimeoutsSchema(requestTimeoutMillis = 2_000)
                        )
                    }
                )
                Button(
                    id = "patient",
                    text = "Patient",
                    events = {
                        SendNetworkRequest(
                            id = "patient_request",
                            trigger = EventTriggers.onClick(),
                            url = "https://api.example.com/big",
                            method = httpGet(),
                            timeouts = TimeoutsSchema(requestTimeoutMillis = Long.MAX_VALUE)
                        )
                    }
                )
                Button(
                    id = "impatient",
                    text = "Impatient",
                    events = {
                        SendNetworkRequest(id = "impatient_request", trigger = EventTriggers.onClick(), url = "https://api.example.com/big", method = httpGet())
                    }
                )
                Button(
                    id = "root",
                    text = "Root",
                    events = { SendNetworkRequest(id = "root_request", trigger = EventTriggers.onClick(), url = "https://api.example.com", method = httpGet()) }
                )
                Button(
                    id = "empty",
                    text = "Empty",
                    events = {
                        DownloadFileToDisk(
                            id = "empty_request",
                            trigger = EventTriggers.onClick(),
                            url = "https://cdn.example.com/empty.bin",
                            method = httpGet(),
                            targetFileName = "empty.bin"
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
                            url = "https://cdn.example.com/file.bin",
                            method = httpGet(),
                            targetFileName = "file.bin"
                        )
                    }
                )
            }
        }
        route("GET", "/slow") {
            slowBodyHits.incrementAndGet()
            TestResponse(status = 200, body = ByteArray(5_000))
        }
        route("GET", "/") { TestResponse.json("{}") }
        route("GET", "/big") { TestResponse(status = 200, body = ByteArray(50_000)) }
        route("GET", "/file.bin") { TestResponse(status = 200, body = download) }
        route("GET", "/empty.bin") { TestResponse(status = 200, body = ByteArray(0)) }
    }

    private fun MosaicTestSession.fired(eventId: String) =
        timeline.entries.filterIsInstance<TimelineEntry.TriggerFired>().filter { it.eventId == eventId }.map { it.triggerName to it.at }

    @Test
    fun `a body that cannot arrive before the timeout fails it after the server has answered`() = mosaicTestCase(server()) {
        given {
            start()
            network = NetworkProfile(bandwidthBytesPerSecond = 1_000)
        }

        val sentAt = given { clock.now }

        given {
            tile("slow").click()
            waitForIdle()
        }

        val request = whenever { requests.to("/slow").single() }

        then {
            assertEquals(1, slowBodyHits.get())
            assertTrue(request.failure!!.contains("timeout", ignoreCase = true), request.toString())
            assertNull(request.status)
            assertEquals(sentAt + 2_000, request.finishedAt)
            assertEquals(listOf("OnStart" to sentAt, "OnFailure" to sentAt + 2_000), fired("slow_request"))
        }
    }

    @Test
    fun `a request to a host without a path is recorded at the root path`() = mosaicTestCase(server()) {
        given { start() }

        whenever {
            tile("root").click()
            waitForIdle()
        }

        then {
            assertEquals(200, requests.to("/").single().status)
            assertEquals(listOf("OnStart", "OnSuccess"), fired("root_request").map { it.first })
        }
    }

    @Test
    fun `a download arrives whole over a bandwidth, its last chunk shorter than the others`() = mosaicTestCase(server()) {
        given {
            start()
            network = NetworkProfile(bandwidthBytesPerSecond = 10_000)
        }

        val sentAt = given { clock.now }

        whenever {
            tile("download").click()
            waitForIdle()
        }

        then {
            assertContentEquals(download, savedFile("file.bin"))
            assertEquals(sentAt + 5_000, requests.to("/file.bin").single().finishedAt)
        }
    }

    @Test
    fun `an empty download arrives at once over a bandwidth, as an empty file`() = mosaicTestCase(server()) {
        given {
            start()
            network = NetworkProfile(bandwidthBytesPerSecond = 10_000)
        }

        val sentAt = given { clock.now }

        whenever {
            tile("empty").click()
            waitForIdle()
        }

        then {
            assertContentEquals(ByteArray(0), savedFile("empty.bin"))
            assertEquals(sentAt, requests.to("/empty.bin").single().finishedAt)
            assertEquals(listOf("OnStart", "OnDownloadFinish", "OnSuccess"), fired("empty_request").map { it.first })
        }
    }

    @Test
    fun `an infinite timeout never expires, however long the body takes`() = mosaicTestCase(server()) {
        given {
            start()
            network = NetworkProfile(bandwidthBytesPerSecond = 1_000)
        }

        val sentAt = given { clock.now }

        given {
            tile("patient").click()
            waitForIdle()
        }

        val request = whenever { requests.to("/big").single() }

        then {
            assertEquals(200, request.status)
            assertEquals(sentAt + 50_000, request.finishedAt)
            assertEquals(listOf("OnStart" to sentAt, "OnSuccess" to sentAt + 50_000), fired("patient_request"))
        }
    }

    @Test
    fun `a request without a timeout of its own fails at the client's 20 s default`() = mosaicTestCase(server()) {
        given {
            start()
            network = NetworkProfile(bandwidthBytesPerSecond = 1_000)
        }

        val sentAt = given { clock.now }

        given {
            tile("impatient").click()
            waitForIdle()
        }

        val request = whenever { requests.to("/big").single() }

        then {
            assertNull(request.status)
            assertEquals(sentAt + 20_000, request.finishedAt)
            assertEquals(listOf("OnStart" to sentAt, "OnFailure" to sentAt + 20_000), fired("impatient_request"))
        }
    }
}
