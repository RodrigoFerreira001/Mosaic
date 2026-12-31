package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.test.testCase
import kotlinx.coroutines.awaitCancellation
import java.util.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SessionDetailTest {

    private fun server() = lambdaServer {
        graph { graphOf("home") }
        screen("home") {
            screenOf("home") {
                SimpleText(id = "title", text = "Welcome")
                Button(id = "first", text = "Same")
                Button(id = "second", text = "Same")
                Button(
                    id = "hang",
                    text = "Hang",
                    events = { SendNetworkRequest(id = "hang_request", trigger = EventTriggers.onClick(), url = "https://api.example.com/hang", method = httpGet()) }
                )
            }
        }
        route("GET", "/hang") { awaitCancellation() }
    }

    private val quick = MosaicTestOptions(idleTimeoutMillis = 5_000)

    private fun failure(block: () -> Unit): String = assertFailsWith<Throwable> { block() }.message!!

    @Test
    fun `the session reports the network and the resources it runs with`() = mosaicTestCase(server(), network = NetworkProfile.threeG) {
        val reported = whenever { network to resources.current }

        then { assertEquals(NetworkProfile.threeG to DeviceResources(), reported) }
    }

    @Test
    fun `turning the camera off keeps the image it was given`() = mosaicTestCase(server()) {
        val image = given { byteArrayOf(1, 2, 3) }

        given { resources.camera(available = true, image = image) }

        whenever { resources.camera(available = false) }

        then {
            assertFalse(resources.current.cameraAvailable)
            assertTrue(resources.current.cameraImage.contentEquals(image))
        }
    }

    @Test
    fun `a device time zone becomes the default and a device without one restores the JVM's`() = testCase {
        val jvm = given { TimeZone.getDefault() }

        val other = given { if (jvm.id == "Asia/Tokyo") "America/Sao_Paulo" else "Asia/Tokyo" }

        val seen = whenever {
            buildList {
                mosaicTest(server()) {
                    start()
                    listOf(other, null).forEach {
                        device = device.copy(timezone = it)
                        add(TimeZone.getDefault().id)
                    }
                }
            }
        }

        then { assertEquals(listOf(other, jvm.id), seen) }
    }

    @Test
    fun `the session refuses to be killed before starting`() = mosaicTestCase(server()) {
        val message = whenever { failure { killAndRestore() } }

        then { assertEquals("Start the app before killing it", message) }
    }

    @Test
    fun `the session refuses to seed after start and to start twice`() = mosaicTestCase(server()) {
        given { start(waitForIdle = false) }

        val messages = whenever { listOf(failure { seedSegmentedData("s", "k", 1) }, failure { start() }) }

        then { assertEquals(listOf("Seed data before start()", "The session has already started"), messages) }
    }

    @Test
    fun `before the app starts there is no back stack and nothing to go back to`() = mosaicTestCase(server()) {
        val results = whenever { listOf(backStack("root"), back()) }

        then { assertEquals(listOf<Any>(emptyList<String>(), false), results) }
    }

    @Test
    fun `an unknown navigator has an empty back stack`() = mosaicTestCase(server()) {
        whenever { start() }

        then {
            assertEquals(emptyList(), backStack("nowhere"))
            assertEquals(listOf("home"), backStack("root"))
        }
    }

    @Test
    fun `an app whose graph never arrives fails the start naming the timeout and the requests`() = mosaicTestCase(
        lambdaServer { route("GET", "/initialGraph") { awaitCancellation() } },
        options = quick
    ) {
        val message = whenever { failure { start() } }

        then {
            assertTrue(message.startsWith("The app showed no screen within 5000 ms of starting.\nRequests:\n"), message)
            assertTrue("/initialGraph -> pending" in message, message)
        }
    }

    @Test
    fun `an event that never ends fails the wait for idle naming it`() = mosaicTestCase(server(), options = quick) {
        given {
            start()
            tile("hang").click()
        }

        val message = whenever { failure { waitForIdle() } }

        then { assertTrue(message.startsWith("The app did not become idle within 5000 ms.\nEvents running: [hang_request]"), message) }
    }

    @Test
    fun `waitUntil returns once the condition holds`() = mosaicTestCase(server()) {
        given { start() }

        var checks = 0

        whenever { waitUntil("the third check") { ++checks == 3 } }

        then { assertEquals(3, checks) }
    }

    @Test
    fun `waitUntil fails naming what it waited for`() = mosaicTestCase(server()) {
        given { start() }

        val message = whenever { failure { waitUntil("a miracle", timeoutMillis = 50) { false } } }

        then { assertTrue(message.startsWith("Timed out after 50 ms waiting for a miracle.\nTimeline:\n"), message) }
    }

    @Test
    fun `time cannot be moved back`() = mosaicTestCase(server()) {
        given { start() }

        val message = whenever { failure { advanceTimeBy(-1) } }

        then { assertEquals("Time cannot go back (-1 ms)", message) }
    }

    @Test
    fun `clicking a text fails when no clickable node or more than one shows it`() = mosaicTestCase(server()) {
        given { start() }

        val none = given { failure { clickText("Nowhere") } }

        val two = whenever { failure { clickText("Same") } }

        then {
            assertTrue(none.startsWith("Expected one clickable node showing 'Nowhere', found 0. Texts on screen: ["), none)
            assertTrue("Welcome" in none, none)
            assertTrue(two.startsWith("Expected one clickable node showing 'Same', found 2."), two)
        }
    }

    @Test
    fun `a screen capture with the default golden settings is compared against the module goldens`() = mosaicTestCase(server()) {
        given { start() }

        val name = given { "screen-absent-by-default-${System.nanoTime()}" }
        val expected = given { GoldenConfig().golden(name) }

        val message = whenever {
            try {
                failure { assertScreenMatchesGolden(name) }
            } finally {
                expected.delete()
            }
        }

        then { assertTrue("No golden '$name' at ${expected.path}" in message, message) }
    }
}
