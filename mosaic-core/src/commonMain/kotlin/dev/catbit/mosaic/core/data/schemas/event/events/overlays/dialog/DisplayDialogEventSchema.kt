package dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog

import dev.catbit.mosaic.core.data.schemas.tile.style.DialogAppearanceSchema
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
 * Shows a dialog built from [tiles], registered under [dialogId] so a later `DismissDialog` can
 * close it.
 *
 * [isCancellable] decides whether the user can dismiss it with the back gesture or a scrim tap,
 * and [usePlatformDefaultWidth] how wide it is. With `false` the dialog sizes itself from its content:
 * at least 280 dp, at most 560 dp or the whole window when it is narrower, so a tile that fills the width
 * makes it that wide. With `true` it takes the width the platform gives a dialog whatever its content: up
 * to 560 dp, with a margin at the sides of a narrow window where the platform leaves one.
 *
 * [appearance] gives the dialog's surface a shape, colors and elevation (see [DialogAppearanceSchema]); absent, the
 * dialog looks as before.
 *
 * The id is unique per kind: while an overlay of this kind is open or still closing under it, a new display
 * fires `OnFailure`. A dialog, a bottom sheet and a modal bottom sheet can use the same id at once, each closed
 * by its own Dismiss. An overlay the user closes by gesture, scrim or back is removed without running any `DismissDialog`; `OnDismissEventTrigger`
 * fires either way.
 *
 * **incomingData consumed:** not used.
 *
 * **Triggers fired:**
 * - `OnSuccessEventTrigger` — when the dialog was added. No data is passed downstream.
 * - `OnFailureEventTrigger` — when it could not be added, typically because [dialogId] is already
 *   in use; the `Throwable` is passed as incomingData.
 * - `OnDisplayEventTrigger` — once, when the dialog actually enters composition on screen.
 * - `OnDismissEventTrigger` — once, after the dialog has left the screen, however it was closed: by `DismissDialog`,
 *   by a gesture, a scrim tap or back, or by the screen changing state while it was open. By then it was removed
 *   and [dialogId] is free again. It fires only for a dialog that was shown, and not when the screen itself goes away.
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
@SerialName("DisplayDialog")
data class DisplayDialogEventSchema(
    @SerialName("id") override val id: String,
    @SerialName("trigger") override val trigger: EventTrigger,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("dialogId") val dialogId: String,
    @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
    @SerialName("isCancellable") val isCancellable: Boolean,
    @SerialName("usePlatformDefaultWidth") val usePlatformDefaultWidth: Boolean,
    @SerialName("appearance") val appearance: DialogAppearanceSchema? = null
) : EventSchema