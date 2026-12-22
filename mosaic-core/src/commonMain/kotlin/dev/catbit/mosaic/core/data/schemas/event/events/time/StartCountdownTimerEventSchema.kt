package dev.catbit.mosaic.core.data.schemas.event.events.time

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnTimeTickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnTimeFinishEventTrigger
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Starts a countdown in a coroutine launched from the running event's context, ticking down from
 * [TimerData] `initial` to its `step` in `step`-sized decrements, waiting one step between ticks.
 * [TimerData] chooses the unit: `Milliseconds` or `Seconds`.
 *
 * The event returns as soon as the countdown is launched, so the chain continues while the timer
 * keeps running in the background. It stops on its own when the countdown ends; to stop it
 * early, launch it from inside a `RunCancellableEvents` and cancel that id with `CancelEvents`.
 *
 * The first tick fires at once with `initial`, the last tick is the smallest value not below
 * `step` (`step` itself when `initial` is a multiple of it; never 0) and `OnTimeFinish` fires one
 * step after it. An `initial` below `step` fires no tick and `OnTimeFinish` at once. `step` must be positive: the DSL builders reject `0`, and a `0`
 * sent by hand makes the client throw when the countdown starts. A plain countdown stops with the screen; inside a `RunCancellableEvents` it
 * keeps running after the screen is left and still fires `OnTimeFinish` (unless the wrapper sets
 * `tieToScreenLifecycle`), while a cancelled one fires
 * no `OnTimeFinish`.
 *
 * The waits use the client's `MosaicEventClock` when the host binds one (`mosaic-server-test` binds
 * its virtual clock); otherwise they are the coroutine `delay`, in real time.
 *
 * **incomingData consumed:** not used.
 *
 * **Triggers fired:**
 * - `OnTimeTickEventTrigger` — once per tick, with the remaining amount passed as
 *   incomingData.
 * - `OnTimeFinishEventTrigger` — once, after the last tick. No data is passed downstream.
 *
 * Neither success nor failure is reported.
 */
@Immutable
@Triggers(
    [
        OnTimeTickEventTrigger::class,
        OnTimeFinishEventTrigger::class,
    ]
)
@Serializable
@SerialName("StartCountdownTimer")
data class StartCountdownTimerEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("timerData") val timerData: TimerData
) : EventSchema {

    @Serializable
    sealed interface TimerData {
        val initial: Number
        val step: Number

        @Serializable
        @SerialName("Milliseconds")
        data class Milliseconds(
            @SerialName("initial") override val initial: Long,
            @SerialName("step") override val step: Long
        ) : TimerData

        @Serializable
        @SerialName("Seconds")
        data class Seconds(
            @SerialName("initial") override val initial: Int,
            @SerialName("step") override val step: Int
        ) : TimerData
    }
}
