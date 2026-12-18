package dev.catbit.mosaic.server.test

import kotlinx.coroutines.CompletableDeferred

/**
 * The session's simulated time for everything the network and the device simulate: latency,
 * transfer time and request timeouts. Nothing waits for it in real time; a wait completes only
 * when the test advances it ([MosaicTestSession.advanceTimeBy]) or when
 * [MosaicTestSession.waitForIdle] finds the app idle with waits pending and jumps to the earliest
 * one.
 *
 * Compose's own frame clock (animations, effects) is separate and advances on its own while the
 * session waits; [MosaicTestSession.advanceTimeBy] moves both by the same amount.
 */
class VirtualClock internal constructor() {

    private class Timer(val due: Long, val order: Long, val done: CompletableDeferred<Unit>)

    private val timers = mutableListOf<Timer>()
    private var counter = 0L

    /** Milliseconds of virtual time since the session started. */
    @get:Synchronized
    var now: Long = 0
        private set

    /** How many waits are pending. */
    val pendingWaits: Int @Synchronized get() = timers.size

    /** Due time of the earliest pending wait, `null` when none is pending. */
    internal val nextDue: Long? @Synchronized get() = timers.minOfOrNull { it.due }

    /** Suspends until [millis] of virtual time have passed. Returns at once for zero or less. */
    suspend fun delay(millis: Long) {
        if (millis <= 0) return
        delayUntil(synchronized(this) { now } + millis)
    }

    internal suspend fun delayUntil(time: Long) {
        val timer = synchronized(this) {
            if (time <= now) return
            Timer(time, counter++, CompletableDeferred()).also { timers += it }
        }
        try {
            timer.done.await()
        } finally {
            synchronized(this) { timers.remove(timer) }
        }
    }

    /** Moves time forward by [millis] and releases every wait due by then, earliest first. */
    internal fun advanceBy(millis: Long) {
        require(millis >= 0) { "Time cannot go back ($millis ms)" }
        val released = synchronized(this) {
            now += millis
            timers.filter { it.due <= now }.sortedWith(compareBy({ it.due }, { it.order })).also { timers.removeAll(it) }
        }
        released.forEach { it.done.complete(Unit) }
    }

    /** Jumps to the earliest pending wait and releases it. Returns `false` when nothing is pending. */
    internal fun advanceToNext(): Boolean {
        val due = nextDue ?: return false
        advanceBy((due - now).coerceAtLeast(0))
        return true
    }
}
