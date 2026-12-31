package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancelChildren

class VirtualClockAndProfilesTest {

    private fun clockTest(block: suspend TestCase<CoroutineScope>.(VirtualClock) -> Unit) =
        runBlocking {
            testCase<CoroutineScope>(this) { block(VirtualClock()) }
            coroutineContext.cancelChildren()
        }

    private fun kotlinx.coroutines.CoroutineScope.waitOn(action: suspend () -> Unit, done: MutableList<String>, name: String) =
        launch(Dispatchers.Unconfined, start = CoroutineStart.UNDISPATCHED) { action(); done += name }

    @Test
    fun `a wait of zero or less returns at once without registering a timer`() = clockTest { clock ->
        whenever {
            clock.delay(0)
            clock.delay(-5)
            clock.delayTimeEvent(0)
            clock.delayUntil(0)
        }

        then {
            assertEquals(0, clock.pendingWaits)
            assertNull(clock.nextDue)
            assertNull(clock.nextDueOfAny)
        }
    }

    private fun CoroutineScope.threeWaits(clock: VirtualClock, done: MutableList<String>) {
        waitOn({ clock.delay(300) }, done, "late")
        waitOn({ clock.delay(100) }, done, "early")
        waitOn({ clock.delay(100) }, done, "early-second")
    }

    @Test
    fun `a wait is pending until the clock reaches it`() = clockTest { clock ->
        val done = given { mutableListOf<String>() }

        given { threeWaits(clock, done) }

        whenever { clock.advanceBy(99) }

        then {
            assertEquals(emptyList(), done)
            assertEquals(3, clock.pendingWaits)
            assertEquals(100, clock.nextDue)
            assertEquals(100, clock.nextDueOfAny)
        }
    }

    @Test
    fun `waits are released when the clock reaches them`() = clockTest { clock ->
        val done = given { mutableListOf<String>() }

        given { threeWaits(clock, done) }

        whenever { clock.advanceBy(100) }

        then { assertEquals(listOf("early", "early-second"), done) }
    }

    @Test
    fun `waits are released in due order`() = clockTest { clock ->
        val done = given { mutableListOf<String>() }

        given { threeWaits(clock, done) }

        whenever { clock.advanceBy(600) }

        then {
            assertEquals(listOf("early", "early-second", "late"), done)
            assertEquals(600, clock.now)
            assertEquals(0, clock.pendingWaits)
        }
    }

    @Test
    fun `a time event wait is not a jump target`() = clockTest { clock ->
        given { waitOn({ clock.delayTimeEvent(50) }, mutableListOf(), "time event") }

        val jumped = whenever { clock.advanceToNext() }

        then {
            assertFalse(jumped)
            assertEquals(0, clock.now)
            assertNull(clock.nextDue)
            assertEquals(50, clock.nextDueOfAny)
        }
    }

    @Test
    fun `a jump to a later wait releases the time event wait before it`() = clockTest { clock ->
        val done = given { mutableListOf<String>() }

        given {
            waitOn({ clock.delayTimeEvent(50) }, done, "time event")
            waitOn({ clock.delay(200) }, done, "delay")
            assertEquals(200, clock.nextDue)
            assertEquals(50, clock.nextDueOfAny)
        }

        val jumped = whenever { clock.advanceToNext() }

        then {
            assertTrue(jumped)
            assertEquals(200, clock.now)
            assertEquals(listOf("time event", "delay"), done)
        }
    }

    @Test
    fun `jumping to the next wait does nothing when none is pending`() = clockTest { clock ->
        val jumped = whenever { clock.advanceToNext() }

        then {
            assertFalse(jumped)
            assertEquals(0, clock.now)
        }
    }

    @Test
    fun `a cancelled wait leaves the pending list`() = clockTest { clock ->
        val job = given { launch(Dispatchers.Unconfined, start = CoroutineStart.UNDISPATCHED) { clock.delay(100) } }

        given { assertEquals(1, clock.pendingWaits) }

        whenever { job.cancel() }

        then { assertEquals(0, clock.pendingWaits) }
    }

    @Test
    fun `the clock refuses to go back`() = clockTest { clock ->
        val failure = whenever { failureOf { clock.advanceBy(-1) } }

        then { assertEquals("Time cannot go back (-1 ms)", assertIs<IllegalArgumentException>(failure).message) }
    }

    @Test
    fun `a network profile refuses negative latency, a bandwidth that is not positive and a failure rate out of range`() = testCase {
        val refused = given {
            listOf(
                "latencyMillis must not be negative" to { NetworkProfile(latencyMillis = -1) },
                "bandwidthBytesPerSecond must be positive" to { NetworkProfile(bandwidthBytesPerSecond = 0L) },
                "bandwidthBytesPerSecond must be positive" to { NetworkProfile(bandwidthBytesPerSecond = -1L) },
                "failureRate must be between 0.0 and 1.0" to { NetworkProfile(failureRate = -0.1) },
                "failureRate must be between 0.0 and 1.0" to { NetworkProfile(failureRate = 1.1) }
            )
        }

        forEachCase(refused) { (message, profile) ->
            val failure = whenever { failureOf { profile() } }

            then { assertEquals(message, assertIs<IllegalArgumentException>(failure).message) }
        }
    }

    @Test
    fun `a network profile may fail every request`() = testCase {
        val profile = whenever { NetworkProfile(failureRate = 1.0) }

        then { assertEquals(1.0, profile.failureRate) }
    }

    @Test
    fun `transfers take no time without a bandwidth and round up to the next millisecond with one`() = testCase {
        val profile = given { NetworkProfile(bandwidthBytesPerSecond = 1_000_000) }

        val times = whenever {
            listOf(
                NetworkProfile().transferMillis(1_000_000), profile.transferMillis(0), profile.transferMillis(1),
                NetworkProfile(bandwidthBytesPerSecond = 125_000).transferMillis(1_250_000)
            )
        }

        then { assertEquals(listOf(0L, 0L, 1L, 10_000L), times) }
    }

    @Test
    fun `every preset has the values its documentation gives`() = testCase {
        val presets = whenever {
            listOf(NetworkProfile.instant, NetworkProfile.wifi, NetworkProfile.fourG, NetworkProfile.threeG, NetworkProfile.flaky, NetworkProfile.offline)
        }

        then {
            assertEquals(
                listOf(
                    NetworkProfile(),
                    NetworkProfile(latencyMillis = 20, bandwidthBytesPerSecond = 6_250_000),
                    NetworkProfile(latencyMillis = 60, bandwidthBytesPerSecond = 1_250_000),
                    NetworkProfile(latencyMillis = 400, bandwidthBytesPerSecond = 93_750),
                    NetworkProfile(latencyMillis = 150, bandwidthBytesPerSecond = 500_000, failureRate = 1.0 / 3),
                    NetworkProfile(offline = true)
                ),
                presets
            )
        }
    }
}
