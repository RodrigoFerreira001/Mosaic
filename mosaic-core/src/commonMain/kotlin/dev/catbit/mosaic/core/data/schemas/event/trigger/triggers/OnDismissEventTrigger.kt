package dev.catbit.mosaic.core.data.schemas.event.trigger.triggers

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
@SerialName("OnDismiss")
/** Fires on `DisplayDialog`, `DisplayBottomSheet` and `DisplayModalBottomSheet` once the overlay they
 * showed has left the screen, however it was closed: by its `Dismiss` event, by a gesture, a scrim tap
 * or back, or by the screen changing state while it was open. It fires once per overlay, after the
 * overlay was removed, so its id is free again, and only for an overlay that was shown. No data is
 * passed downstream. */
object OnDismissEventTrigger : EventTrigger
