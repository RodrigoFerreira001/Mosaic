package dev.catbit.mosaic.server.test.internal

import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

internal class ActivityTracker {

    private val version = AtomicLong()
    private val busy = AtomicInteger()

    val current: Long get() = version.get()

    val isBusy: Boolean get() = busy.get() > 0

    fun changed() {
        version.incrementAndGet()
    }

    suspend fun <T> busy(block: suspend () -> T): T {
        busy.incrementAndGet()
        changed()
        try {
            return block()
        } finally {
            busy.decrementAndGet()
            changed()
        }
    }
}
