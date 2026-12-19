package dev.catbit.mosaic.server.test

import kotlinx.coroutines.CompletableDeferred

/**
 * The session's simulated time for everything the network and the device simulate (latency,
 * transfer time, request timeouts) and for the time events (`StartCountdownTimer`,
 * `StartTimeLoop`). Nothing waits for it in real time. A network wait completes when the test
 * advances the clock ([MosaicTestSession.advanceTimeBy]) or when [MosaicTestSession.waitForIdle]
 * finds the app idle with network waits pending and jumps to the earliest one. A time event's wait
 * completes only through [MosaicTestSession.advanceTimeBy]: [MosaicTestSession.waitForIdle] never
 * jumps to it, so a loop that never ends does not keep the session busy.
 *
 * Compose's own frame clock (animations, effects) is separate and advances on its own while the
 * session waits; [MosaicTestSession.advanceTimeBy] moves both by the same amount.
 */
class VirtualClock internal constructor() {

    private class Timer(val due: Long, val order: Long, val jumpable: Boolean, val done: CompletableDeferred<Unit>)

    private val timers = mutableListOf<Timer>()
    private var counter = 0L

    /** Milliseconds of virtual time since the session started. */
    @get:Synchronized
    var now: Long = 0
        private set

    /** How many waits are pending. */
    val pendingWaits: Int @Synchronized get() = timers.size

    /** Due time of the earliest pending network wait, the ones [MosaicTestSession.waitForIdle] jumps to. */
    internal val nextDue: Long? @Synchronized get() = timers.filter { it.jumpable }.minOfOrNull { it.due }

    /** Due time of the earliest pending wait of any kind, time events included. */
    internal val nextDueOfAny: Long? @Synchronized get() = timers.minOfOrNull { it.due }

    /** Suspends until [millis] of virtual time have passed. Returns at once for zero or less. */
    suspend fun delay(millis: Long) {
        if (millis <= 0) return
        delayUntil(synchronized(this) { now } + millis)
    }

    /** Suspends until [millis] of virtual time have passed, as a time event's wait. */
    internal suspend fun delayTimeEvent(millis: Long) {
        if (millis <= 0) return
        delayUntil(synchronized(this) { now } + millis, jumpable = false)
    }

    internal suspend fun delayUntil(time: Long, jumpable: Boolean = true) {
        val timer = synchronized(this) {
            if (time <= now) return
            Timer(time, counter++, jumpable, CompletableDeferred()).also { timers += it }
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

    /** Jumps to the earliest pending network wait and releases it. Returns `false` when none is pending. */
    internal fun advanceToNext(): Boolean {
        val due = nextDue ?: return false
        advanceBy((due - now).coerceAtLeast(0))
        return true
    }
}
