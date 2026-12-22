package dev.catbit.mosaic.core.data.schemas.event.events.overlays.modal_bottom_sheet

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
 * Closes the modal bottom sheet registered under [modalBottomSheetId].
 *
 * Only an overlay of this event's own kind is found: the id of a dialog, or of the other kind of sheet,
 * fires `OnFailure` and leaves that overlay open. An overlay that already left the screen, closed by gesture, scrim
 * or back or by an earlier dismiss, is gone, and dismissing it fires `OnFailure`. While the sheet is still closing,
 * a second dismiss fires `OnSuccess` again. Once it has left the screen, the `DisplayModalBottomSheet` that showed it fires
 * `OnDismiss`.
 *
 * **incomingData consumed:** not used.
 *
 * **Triggers fired:**
 * - `OnSuccessEventTrigger` — when the sheet started closing. No data is passed downstream.
 * - `OnFailureEventTrigger` — when no modal bottom sheet is showing under [modalBottomSheetId];
 *   the `Throwable` is passed as incomingData.
 */
@Immutable
@Triggers(
    [
        OnSuccessEventTrigger::class,
        OnFailureEventTrigger::class,
    ]
)
@Serializable
@SerialName("DismissModalBottomSheet")
data class DismissModalBottomSheetEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("modalBottomSheetId") val modalBottomSheetId: String,
) : EventSchema