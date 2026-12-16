package dev.catbit.mosaic.core.data.schemas.event.events.event

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnFailureEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSuccessEventTrigger
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Runs this event's own `events` list inside a cancellable job registered in the client's
 * `CancellableEventsHolder` under [cancellableEventId]. A later `CancelEvents` carrying the same
 * id stops the job mid-flight. Starting a new job under an id that is still running cancels the
 * previous one first, so an id always refers to the latest job.
 *
 * Unlike most events, `events` here is the payload to execute: the whole list is run inline, in
 * order, receiving this event's incomingData. The job is launched in its own coroutine scope, so
 * this event returns as soon as the job is registered rather than waiting for the events to
 * finish.
 *
 * By default the job is independent of the screen that started it: it keeps running after the
 * user left, until it ends or a `CancelEvents` stops it. With [tieToScreenLifecycle] `true` the job
 * belongs to that screen and is cancelled, and removed from the holder, when the screen is removed
 * from the back stack (its state holder is cleared); a screen that is only covered by another one
 * keeps its jobs running.
 *
 * **incomingData consumed:** forwarded to the events being run.
 *
 * **Triggers fired:**
 * - `OnSuccessEventTrigger` — as soon as the job was registered, not when the events finish. No
 *   data is passed downstream. An entry of `events` that itself declares `OnSuccessEventTrigger`
 *   runs twice: once at registration, without incomingData, and once inside the job. Declare
 *   entries with `EventTriggers.inline()`.
 * - `OnFailureEventTrigger` — when `events` is `null`, so there is nothing to run.
 */
@Immutable
@Triggers(
    [
        OnSuccessEventTrigger::class,
        OnFailureEventTrigger::class,
    ]
)
@Serializable
@SerialName("RunCancellableEvents")
data class RunCancellableEventsEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("cancellableEventId") val cancellableEventId: String,
    @SerialName("tieToScreenLifecycle") val tieToScreenLifecycle: Boolean = false
) : EventSchema
