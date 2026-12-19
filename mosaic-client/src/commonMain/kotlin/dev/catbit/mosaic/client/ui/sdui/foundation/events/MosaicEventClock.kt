package dev.catbit.mosaic.client.ui.sdui.foundation.events

import kotlin.time.Duration
import kotlinx.coroutines.delay

/**
 * The clock the time events wait on: `StartCountdownTimer` between ticks and `StartTimeLoop` between
 * loops. Nothing in `mosaic-client` binds one: each runner looks it up with Koin's `getOrNull` when it
 * starts and, when no binding exists, waits with the coroutine `delay`, in real time, as before.
 * A host registers it through `MosaicDependencyInjectionConfig.additionalKoinModule`
 * (`single<MosaicEventClock> { MyClock() }`); `mosaic-server-test` binds the session's virtual clock,
 * so a test moves the time events with `advanceTimeBy`.
 */
fun interface MosaicEventClock {

    /** Suspends for [duration] of this clock's time. Cancelling the caller cancels the wait. */
    suspend fun delay(duration: Duration)
}

internal fun EventRunningScope.eventClock(): MosaicEventClock =
    getOrNull<MosaicEventClock>() ?: MosaicEventClock { delay(it) }
