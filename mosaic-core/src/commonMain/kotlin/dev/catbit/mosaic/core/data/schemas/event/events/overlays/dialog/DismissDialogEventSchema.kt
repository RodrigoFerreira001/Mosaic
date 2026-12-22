package dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog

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
 * Closes the dialog registered under [dialogId].
 *
 * Only an overlay of this event's own kind is found: the id of a dialog, or of the other kind of sheet,
 * fires `OnFailure` and leaves that overlay open. An overlay that already left the screen, closed by gesture, scrim
 * or back or by an earlier dismiss, is gone, and dismissing it fires `OnFailure`. While the dialog is still closing,
 * a second dismiss fires `OnSuccess` again. Once it has left the screen, the `DisplayDialog` that showed it fires
 * `OnDismiss`.
 *
 * **incomingData consumed:** not used.
 *
 * **Triggers fired:**
 * - `OnSuccessEventTrigger` — when the dialog started closing. No data is passed downstream.
 * - `OnFailureEventTrigger` — when no dialog is showing under [dialogId]; the `Throwable` is
 *   passed as incomingData.
 */
@Immutable
@Triggers(
    [
        OnSuccessEventTrigger::class,
        OnFailureEventTrigger::class,
    ]
)
@Serializable
@SerialName("DismissDialog")
data class DismissDialogEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("dialogId") val dialogId: String,
) : EventSchema