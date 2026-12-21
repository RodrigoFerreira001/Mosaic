package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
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
    fun `the session reports the network and the resources it runs with`() = mosaicTest(server(), network = NetworkProfile.threeG) {
        assertEquals(NetworkProfile.threeG, network)
        assertEquals(DeviceResources(), resources.current)
    }

    @Test
    fun `turning the camera off keeps the image it was given`() = mosaicTest(server()) {
        val image = byteArrayOf(1, 2, 3)
        resources.camera(available = true, image = image)

        resources.camera(available = false)

        assertFalse(resources.current.cameraAvailable)
        assertTrue(resources.current.cameraImage.contentEquals(image))
    }

    @Test
    fun `a device time zone becomes the default and a device without one restores the JVM's`() {
        val jvm = TimeZone.getDefault()
        val other = if (jvm.id == "Asia/Tokyo") "America/Sao_Paulo" else "Asia/Tokyo"
        mosaicTest(server()) {
            start()
            device = device.copy(timezone = other)
            assertEquals(other, TimeZone.getDefault().id)

            device = device.copy(timezone = null)

            assertEquals(jvm, TimeZone.getDefault())
        }
    }

    @Test
    fun `the session refuses to seed after start, to start twice and to kill before starting`() = mosaicTest(server()) {
        assertEquals("Start the app before killing it", failure { killAndRestore() })
        start(waitForIdle = false)

        assertEquals("Seed data before start()", failure { seedSegmentedData("s", "k", 1) })
        assertEquals("The session has already started", failure { start() })
    }

    @Test
    fun `before the app starts there is no back stack and nothing to go back to`() = mosaicTest(server()) {
        assertEquals(emptyList(), backStack("root"))
        assertFalse(back())
    }

    @Test
    fun `an unknown navigator has an empty back stack`() = mosaicTest(server()) {
        start()

        assertEquals(emptyList(), backStack("nowhere"))
        assertEquals(listOf("home"), backStack("root"))
    }

    @Test
    fun `an app whose graph never arrives fails the start naming the timeout and the requests`() = mosaicTest(
        lambdaServer { route("GET", "/initialGraph") { awaitCancellation() } },
        options = quick
    ) {
        val message = failure { start() }

        assertTrue(message.startsWith("The app showed no screen within 5000 ms of starting.\nRequests:\n"), message)
        assertTrue("/initialGraph -> pending" in message, message)
    }

    @Test
    fun `an event that never ends fails the wait for idle naming it`() = mosaicTest(server(), options = quick) {
        start()
        tile("hang").click()

        val message = failure { waitForIdle() }

        assertTrue(message.startsWith("The app did not become idle within 5000 ms.\nEvents running: [hang_request]"), message)
    }

    @Test
    fun `waitUntil returns once the condition holds and fails naming what it waited for`() = mosaicTest(server()) {
        start()
        var checks = 0
        waitUntil("the third check") { ++checks == 3 }
        assertEquals(3, checks)

        val message = failure { waitUntil("a miracle", timeoutMillis = 50) { false } }

        assertTrue(message.startsWith("Timed out after 50 ms waiting for a miracle.\nTimeline:\n"), message)
    }

    @Test
    fun `time cannot be moved back`() = mosaicTest(server()) {
        start()

        assertEquals("Time cannot go back (-1 ms)", failure { advanceTimeBy(-1) })
    }

    @Test
    fun `clicking a text fails when no clickable node or more than one shows it`() = mosaicTest(server()) {
        start()

        val none = failure { clickText("Nowhere") }
        val two = failure { clickText("Same") }

        assertTrue(none.startsWith("Expected one clickable node showing 'Nowhere', found 0. Texts on screen: ["), none)
        assertTrue("Welcome" in none, none)
        assertTrue(two.startsWith("Expected one clickable node showing 'Same', found 2."), two)
    }

    @Test
    fun `a screen capture with the default golden settings is compared against the module goldens`() = mosaicTest(server()) {
        start()
        val name = "screen-absent-by-default-${System.nanoTime()}"
        val expected = GoldenConfig().golden(name)

        try {
            val message = failure { assertScreenMatchesGolden(name) }
            assertTrue("No golden '$name' at ${expected.path}" in message, message)
        } finally {
            expected.delete()
        }
    }
}
