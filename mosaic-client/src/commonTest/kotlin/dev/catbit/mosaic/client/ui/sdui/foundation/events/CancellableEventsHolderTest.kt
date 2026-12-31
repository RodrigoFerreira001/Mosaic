package dev.catbit.mosaic.client.ui.sdui.foundation.events

import dev.catbit.mosaic.test.coroutineTestCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class CancellableEventsHolderTest {

    private val dispatcher = StandardTestDispatcher()
    private val holder = CancellableEventsHolder()
    private val log = mutableListOf<String>()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun ticker(name: String): suspend () -> Unit = {
        var tick = 0
        while (true) {
            log += "$name:${tick++}"
            delay(1_000)
        }
    }

    private suspend fun launchDelayedFinish(finished: CompletableDeferred<Unit>) {
        CoroutineScope(currentCoroutineContext()).launch {
            delay(3_000)
            log += "finish"
            finished.complete(Unit)
        }
    }

    private fun assertNotRunning(id: String) =
        assertEquals("No running events registered under '$id'", holder.cancelEvents(id).exceptionOrNull()?.message)

    @Test
    fun `a job tied to a screen stops when that screen is cleared`() = coroutineTestCase(dispatcher) {
        val screen = given { Any() }

        given {
            holder.runEvents("poll", screen, ticker("poll"))
            runCurrent()
            advanceTimeBy(2_500)
            assertEquals(listOf("poll:0", "poll:1", "poll:2"), log)
        }

        whenever {
            holder.cancelEventsOwnedBy(screen)
            advanceTimeBy(5_000)
        }

        then { assertEquals(3, log.size) }
    }

    @Test
    fun `a job with no screen survives the screen being cleared`() = coroutineTestCase(dispatcher) {
        val screen = given { Any() }

        given {
            holder.runEvents("background", executionBlock = ticker("bg"))
            runCurrent()
        }

        whenever {
            holder.cancelEventsOwnedBy(screen)
            advanceTimeBy(2_500)
        }

        then {
            assertEquals(3, log.size)
            assertTrue(holder.cancelEvents("background").isSuccess)
        }
    }

    @Test
    fun `clearing one screen leaves the jobs of another screen and the independent ones`() = coroutineTestCase(dispatcher) {
        val first = given { Any() }
        val second = given { Any() }

        given {
            holder.runEvents("a", first, ticker("a"))
            holder.runEvents("b", second, ticker("b"))
            holder.runEvents("c", null, ticker("c"))
            runCurrent()
        }

        whenever {
            holder.cancelEventsOwnedBy(first)
            advanceTimeBy(1_500)
        }

        then {
            assertTrue(log.none { it == "a:1" })
            assertTrue("b:1" in log)
            assertTrue("c:1" in log)
            assertNotRunning("a")
            assertTrue(holder.cancelEvents("b").isSuccess)
            assertTrue(holder.cancelEvents("c").isSuccess)
        }
    }

    @Test
    fun `a screen owning several jobs loses all of them`() = coroutineTestCase(dispatcher) {
        val screen = given { Any() }

        given {
            holder.runEvents("one", screen, ticker("one"))
            holder.runEvents("two", screen, ticker("two"))
            runCurrent()
        }

        whenever {
            holder.cancelEventsOwnedBy(screen)
            advanceTimeBy(5_000)
        }

        then {
            assertEquals(listOf("one:0", "two:0"), log)
            assertNotRunning("one")
            assertNotRunning("two")
        }
    }

    @Test
    fun `clearing a screen that owns nothing is harmless`() = coroutineTestCase(dispatcher) {
        given {
            holder.runEvents("c", null, ticker("c"))
            runCurrent()
        }

        whenever { holder.cancelEventsOwnedBy(Any()) }

        then { assertTrue(holder.cancelEvents("c").isSuccess) }
    }

    @Test
    fun `a job that finished is gone from the holder and a later clear does nothing`() = coroutineTestCase(dispatcher) {
        val screen = given { Any() }

        whenever {
            holder.runEvents("short", screen) { log += "ran" }
            runCurrent()
        }

        then {
            assertEquals(listOf("ran"), log)
            assertNotRunning("short")
            holder.cancelEventsOwnedBy(screen)
        }
    }

    @Test
    fun `restarting an id replaces the previous job and its owner`() = coroutineTestCase(dispatcher) {
        val screen = given { Any() }

        given {
            holder.runEvents("job", screen, ticker("old"))
            runCurrent()
            holder.runEvents("job", null, ticker("new"))
            runCurrent()
        }

        whenever {
            holder.cancelEventsOwnedBy(screen)
            advanceTimeBy(1_500)
        }

        then {
            assertTrue("new:1" in log)
            assertTrue(log.none { it == "old:1" })
            assertTrue(holder.cancelEvents("job").isSuccess)
        }
    }

    @Test
    fun `restarting an id as tied makes the new job follow the screen`() = coroutineTestCase(dispatcher) {
        val screen = given { Any() }

        given {
            holder.runEvents("job", null, ticker("old"))
            runCurrent()
            holder.runEvents("job", screen, ticker("new"))
            runCurrent()
        }

        whenever {
            holder.cancelEventsOwnedBy(screen)
            advanceTimeBy(5_000)
        }

        then {
            assertEquals(listOf("old:0", "new:0"), log)
            assertNotRunning("job")
        }
    }

    @Test
    fun `cancelling by id first leaves nothing for the screen to clear`() = coroutineTestCase(dispatcher) {
        val screen = given { Any() }

        given {
            holder.runEvents("job", screen, ticker("job"))
            runCurrent()
            assertTrue(holder.cancelEvents("job").isSuccess)
        }

        whenever {
            holder.cancelEventsOwnedBy(screen)
            advanceTimeBy(3_000)
        }

        then { assertEquals(listOf("job:0"), log) }
    }

    @Test
    fun `clearing the screen cancels coroutines the job launched inside itself`() = coroutineTestCase(dispatcher) {
        val screen = given { Any() }
        val finished = given { CompletableDeferred<Unit>() }

        given {
            holder.runEvents("countdown", screen) { launchDelayedFinish(finished) }
            runCurrent()
        }

        whenever {
            holder.cancelEventsOwnedBy(screen)
            advanceTimeBy(10_000)
        }

        then {
            assertTrue(log.isEmpty())
            assertFalse(finished.isCompleted)
        }
    }

    @Test
    fun `an independent countdown still finishes after another screen is cleared`() = coroutineTestCase(dispatcher) {
        val finished = given { CompletableDeferred<Unit>() }

        given {
            holder.runEvents("countdown", null) { launchDelayedFinish(finished) }
            runCurrent()
        }

        whenever {
            holder.cancelEventsOwnedBy(Any())
            advanceTimeBy(3_500)
        }

        then {
            assertEquals(listOf("finish"), log)
            assertTrue(finished.isCompleted)
        }
    }
}
