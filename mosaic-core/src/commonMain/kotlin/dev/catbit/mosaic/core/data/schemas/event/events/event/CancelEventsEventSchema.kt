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
 * Cancels the coroutine job registered in the client's `CancellableEventsHolder` under
 * [cancellableEventId], stopping whatever `RunCancellableEvents` started with that id.
 *
 * **incomingData consumed:** not used.
 *
 * **Triggers fired:**
 * - `OnSuccessEventTrigger` — when a running job was found under [cancellableEventId] and
 *   cancelled. No data is passed downstream.
 * - `OnFailureEventTrigger` — when nothing is registered under [cancellableEventId], either
 *   because it never ran or because its job already finished; a `NoSuchElementException` is
 *   passed as incomingData and the error is logged.
 */
@Immutable
@Triggers([OnSuccessEventTrigger::class, OnFailureEventTrigger::class])
@Serializable
@SerialName("CancelEvents")
data class CancelEventsEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("cancellableEventId") val cancellableEventId: String
) : EventSchema
