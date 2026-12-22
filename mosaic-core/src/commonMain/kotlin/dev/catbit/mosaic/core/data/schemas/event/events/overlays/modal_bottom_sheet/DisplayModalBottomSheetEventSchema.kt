package dev.catbit.mosaic.core.data.schemas.event.events.overlays.modal_bottom_sheet

import dev.catbit.mosaic.core.data.schemas.tile.style.SheetAppearanceSchema
import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDismissEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDisplayEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnFailureEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSuccessEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Shows a modal bottom sheet built from [tiles], registered under [modalBottomSheetId] so a later
 * `DismissModalBottomSheet` can close it. Unlike the plain bottom sheet, this one dims and blocks
 * the content behind it.
 *
 * [isCancellable] decides whether the user can dismiss it by gesture or scrim tap, [fill] whether
 * it takes the full height, and [allowsPartialExpansion] whether it stops at a half-expanded state
 * before reaching full height.
 *
 * [appearance] gives the sheet a shape, colors, elevation, maximum width and drag handle choice, and the modal one a scrim color (see [SheetAppearanceSchema]); absent, the sheet looks as before.
 *
 * The id is unique per kind: while an overlay of this kind is open or still closing under it, a new display
 * fires `OnFailure`. A dialog, a bottom sheet and a modal bottom sheet can use the same id at once, each closed
 * by its own Dismiss. An overlay the user closes by gesture, scrim or back is removed without running any `DismissModalBottomSheet`; `OnDismissEventTrigger`
 * fires either way.
 *
 * **incomingData consumed:** not used.
 *
 * **Triggers fired:**
 * - `OnSuccessEventTrigger` — when the sheet was added. No data is passed downstream.
 * - `OnFailureEventTrigger` — when it could not be added, typically because [modalBottomSheetId]
 *   is already in use; the `Throwable` is passed as incomingData.
 * - `OnDisplayEventTrigger` — once, when the sheet actually enters composition on screen.
 * - `OnDismissEventTrigger` — once, after the sheet has left the screen, however it was closed: by `DismissModalBottomSheet`,
 *   by a gesture, a scrim tap or back, or by the screen changing state while it was open. By then it was removed
 *   and [modalBottomSheetId] is free again. It fires only for a sheet that was shown, and not when the screen itself goes away.
 *   No data is passed downstream.
 */
@Immutable
@Triggers(
    [
        OnSuccessEventTrigger::class,
        OnFailureEventTrigger::class,
        OnDisplayEventTrigger::class,
        OnDismissEventTrigger::class,
    ]
)
@Serializable
@SerialName("DisplayModalBottomSheet")
data class DisplayModalBottomSheetEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("modalBottomSheetId") val modalBottomSheetId: String,
    @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
    @SerialName("isCancellable") val isCancellable: Boolean,
    @SerialName("fill") val fill: Boolean,
    @SerialName("allowsPartialExpansion") val allowsPartialExpansion: Boolean,
    @SerialName("appearance") val appearance: SheetAppearanceSchema? = null
) : EventSchema