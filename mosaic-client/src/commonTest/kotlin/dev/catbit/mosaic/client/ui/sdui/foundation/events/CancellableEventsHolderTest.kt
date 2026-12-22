package dev.catbit.mosaic.client.ui.sdui.foundation.events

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
import kotlinx.coroutines.test.runTest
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

    @Test
    fun `a job tied to a screen stops when that screen is cleared`() = runTest(dispatcher) {
        val screen = Any()
        holder.runEvents("poll", screen, ticker("poll"))
        runCurrent()
        advanceTimeBy(2_500)
        assertEquals(listOf("poll:0", "poll:1", "poll:2"), log)

        holder.cancelEventsOwnedBy(screen)
        advanceTimeBy(5_000)

        assertEquals(3, log.size)
    }

    @Test
    fun `a job with no screen survives the screen being cleared`() = runTest(dispatcher) {
        val screen = Any()
        holder.runEvents("background", executionBlock = ticker("bg"))
        runCurrent()

        holder.cancelEventsOwnedBy(screen)
        advanceTimeBy(2_500)

        assertEquals(3, log.size)
        assertTrue(holder.cancelEvents("background").isSuccess)
    }

    @Test
    fun `clearing one screen leaves the jobs of another screen and the independent ones`() = runTest(dispatcher) {
        val first = Any()
        val second = Any()
        holder.runEvents("a", first, ticker("a"))
        holder.runEvents("b", second, ticker("b"))
        holder.runEvents("c", null, ticker("c"))
        runCurrent()

        holder.cancelEventsOwnedBy(first)
        advanceTimeBy(1_500)

        assertTrue(log.none { it == "a:1" })
        assertTrue("b:1" in log)
        assertTrue("c:1" in log)
        assertTrue(holder.cancelEvents("a").isFailure)
        assertTrue(holder.cancelEvents("b").isSuccess)
        assertTrue(holder.cancelEvents("c").isSuccess)
    }

    @Test
    fun `a screen owning several jobs loses all of them`() = runTest(dispatcher) {
        val screen = Any()
        holder.runEvents("one", screen, ticker("one"))
        holder.runEvents("two", screen, ticker("two"))
        runCurrent()

        holder.cancelEventsOwnedBy(screen)
        advanceTimeBy(5_000)

        assertEquals(listOf("one:0", "two:0"), log)
        assertTrue(holder.cancelEvents("one").isFailure)
        assertTrue(holder.cancelEvents("two").isFailure)
    }

    @Test
    fun `clearing a screen that owns nothing is harmless`() = runTest(dispatcher) {
        holder.runEvents("c", null, ticker("c"))
        runCurrent()

        holder.cancelEventsOwnedBy(Any())

        assertTrue(holder.cancelEvents("c").isSuccess)
    }

    @Test
    fun `a job that finished is gone from the holder and a later clear does nothing`() = runTest(dispatcher) {
        val screen = Any()
        holder.runEvents("short", screen) { log += "ran" }
        runCurrent()

        assertEquals(listOf("ran"), log)
        assertTrue(holder.cancelEvents("short").isFailure)
        holder.cancelEventsOwnedBy(screen)
    }

    @Test
    fun `restarting an id replaces the previous job and its owner`() = runTest(dispatcher) {
        val screen = Any()
        holder.runEvents("job", screen, ticker("old"))
        runCurrent()
        holder.runEvents("job", null, ticker("new"))
        runCurrent()

        holder.cancelEventsOwnedBy(screen)
        advanceTimeBy(1_500)

        assertTrue("new:1" in log)
        assertTrue(log.none { it == "old:1" })
        assertTrue(holder.cancelEvents("job").isSuccess)
    }

    @Test
    fun `restarting an id as tied makes the new job follow the screen`() = runTest(dispatcher) {
        val screen = Any()
        holder.runEvents("job", null, ticker("old"))
        runCurrent()
        holder.runEvents("job", screen, ticker("new"))
        runCurrent()

        holder.cancelEventsOwnedBy(screen)
        advanceTimeBy(5_000)

        assertEquals(listOf("old:0", "new:0"), log)
        assertTrue(holder.cancelEvents("job").isFailure)
    }

    @Test
    fun `cancelling by id first leaves nothing for the screen to clear`() = runTest(dispatcher) {
        val screen = Any()
        holder.runEvents("job", screen, ticker("job"))
        runCurrent()

        assertTrue(holder.cancelEvents("job").isSuccess)
        holder.cancelEventsOwnedBy(screen)
        advanceTimeBy(3_000)

        assertEquals(listOf("job:0"), log)
    }

    @Test
    fun `clearing the screen cancels coroutines the job launched inside itself`() = runTest(dispatcher) {
        val screen = Any()
        val finished = CompletableDeferred<Unit>()
        holder.runEvents("countdown", screen) { launchDelayedFinish(finished) }
        runCurrent()

        holder.cancelEventsOwnedBy(screen)
        advanceTimeBy(10_000)

        assertTrue(log.isEmpty())
        assertFalse(finished.isCompleted)
    }

    @Test
    fun `an independent countdown still finishes after another screen is cleared`() = runTest(dispatcher) {
        val finished = CompletableDeferred<Unit>()
        holder.runEvents("countdown", null) { launchDelayedFinish(finished) }
        runCurrent()

        holder.cancelEventsOwnedBy(Any())
        advanceTimeBy(3_500)

        assertEquals(listOf("finish"), log)
        assertTrue(finished.isCompleted)
    }
}
