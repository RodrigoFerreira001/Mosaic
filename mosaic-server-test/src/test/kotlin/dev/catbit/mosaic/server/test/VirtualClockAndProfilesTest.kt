package dev.catbit.mosaic.server.test

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VirtualClockAndProfilesTest {

    private fun <T> clockTest(block: suspend kotlinx.coroutines.CoroutineScope.(VirtualClock) -> T) =
        runBlocking { block(VirtualClock()) }

    private fun kotlinx.coroutines.CoroutineScope.waitOn(action: suspend () -> Unit, done: MutableList<String>, name: String) =
        launch(Dispatchers.Unconfined, start = CoroutineStart.UNDISPATCHED) { action(); done += name }

    @Test
    fun `a wait of zero or less returns at once without registering a timer`() = clockTest { clock ->
        clock.delay(0)
        clock.delay(-5)
        clock.delayTimeEvent(0)
        clock.delayUntil(0)

        assertEquals(0, clock.pendingWaits)
        assertNull(clock.nextDue)
        assertNull(clock.nextDueOfAny)
    }

    @Test
    fun `waits are released in due order and only once the clock reaches them`() = clockTest { clock ->
        val done = mutableListOf<String>()
        waitOn({ clock.delay(300) }, done, "late")
        waitOn({ clock.delay(100) }, done, "early")
        waitOn({ clock.delay(100) }, done, "early-second")

        assertEquals(3, clock.pendingWaits)
        assertEquals(100, clock.nextDue)
        assertEquals(100, clock.nextDueOfAny)
        clock.advanceBy(99)
        assertEquals(emptyList(), done)
        clock.advanceBy(1)
        assertEquals(listOf("early", "early-second"), done)
        clock.advanceBy(500)
        assertEquals(listOf("early", "early-second", "late"), done)
        assertEquals(600, clock.now)
        assertEquals(0, clock.pendingWaits)
    }

    @Test
    fun `a time event wait is not a jump target but is still released by time`() = clockTest { clock ->
        val done = mutableListOf<String>()
        waitOn({ clock.delayTimeEvent(50) }, done, "time event")

        assertNull(clock.nextDue)
        assertEquals(50, clock.nextDueOfAny)
        assertFalse(clock.advanceToNext())
        assertEquals(0, clock.now)

        waitOn({ clock.delay(200) }, done, "delay")
        assertEquals(200, clock.nextDue)
        assertEquals(50, clock.nextDueOfAny)
        assertTrue(clock.advanceToNext())
        assertEquals(200, clock.now)
        assertEquals(listOf("time event", "delay"), done)
    }

    @Test
    fun `jumping to the next wait does nothing when none is pending`() = clockTest { clock ->
        assertFalse(clock.advanceToNext())
        assertEquals(0, clock.now)
    }

    @Test
    fun `a cancelled wait leaves the pending list`() = clockTest { clock ->
        val job = launch(Dispatchers.Unconfined, start = CoroutineStart.UNDISPATCHED) { clock.delay(100) }
        assertEquals(1, clock.pendingWaits)

        job.cancel()

        assertEquals(0, clock.pendingWaits)
    }

    @Test
    fun `the clock refuses to go back`() = clockTest { clock ->
        val error = assertFailsWith<IllegalArgumentException> { clock.advanceBy(-1) }

        assertEquals("Time cannot go back (-1 ms)", error.message)
    }

    @Test
    fun `a network profile refuses negative latency, a bandwidth that is not positive and a failure rate out of range`() {
        assertEquals("latencyMillis must not be negative", assertFailsWith<IllegalArgumentException> { NetworkProfile(latencyMillis = -1) }.message)
        listOf(0L, -1L).forEach {
            assertEquals(
                "bandwidthBytesPerSecond must be positive",
                assertFailsWith<IllegalArgumentException> { NetworkProfile(bandwidthBytesPerSecond = it) }.message
            )
        }
        listOf(-0.1, 1.1).forEach {
            assertEquals(
                "failureRate must be between 0.0 and 1.0",
                assertFailsWith<IllegalArgumentException> { NetworkProfile(failureRate = it) }.message
            )
        }
        assertEquals(1.0, NetworkProfile(failureRate = 1.0).failureRate)
    }

    @Test
    fun `transfers take no time without a bandwidth and round up to the next millisecond with one`() {
        assertEquals(0, NetworkProfile().transferMillis(1_000_000))
        assertEquals(1, NetworkProfile(bandwidthBytesPerSecond = 1_000_000).transferMillis(1))
        assertEquals(0, NetworkProfile(bandwidthBytesPerSecond = 1_000_000).transferMillis(0))
    }

    @Test
    fun `every preset has the values its documentation gives`() {
        assertEquals(NetworkProfile(), NetworkProfile.instant)
        assertEquals(NetworkProfile(latencyMillis = 20, bandwidthBytesPerSecond = 6_250_000), NetworkProfile.wifi)
        assertEquals(NetworkProfile(latencyMillis = 60, bandwidthBytesPerSecond = 1_250_000), NetworkProfile.fourG)
        assertEquals(NetworkProfile(latencyMillis = 400, bandwidthBytesPerSecond = 93_750), NetworkProfile.threeG)
        assertEquals(NetworkProfile(latencyMillis = 150, bandwidthBytesPerSecond = 500_000, failureRate = 1.0 / 3), NetworkProfile.flaky)
        assertEquals(NetworkProfile(offline = true), NetworkProfile.offline)
    }
}
