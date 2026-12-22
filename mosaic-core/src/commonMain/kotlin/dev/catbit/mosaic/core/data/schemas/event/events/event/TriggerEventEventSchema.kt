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
 * Looks up the event registered on the screen under [eventId] and runs it inline, letting one
 * event chain re-use another that lives on a different tile.
 *
 * **incomingData consumed:** forwarded unchanged to the event being run.
 *
 * **Triggers fired:**
 * - `OnSuccessEventTrigger` — after the target event ran. No data is passed downstream. A target
 *   that throws does not change this: the event manager catches and logs what an event throws, so
 *   a failing target reports through its own `OnFailureEventTrigger`.
 * - `OnFailureEventTrigger` — when no event is registered under [eventId]. No data is passed and
 *   the error is logged.
 */
@Immutable
@Triggers(
    [
        OnSuccessEventTrigger::class,
        OnFailureEventTrigger::class,
    ]
)
@Serializable
@SerialName("TriggerEvent")
data class TriggerEventEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("eventId") val eventId: String
) : EventSchema