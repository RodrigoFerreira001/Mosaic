package dev.catbit.mosaic.core.data.schemas.event.trigger.triggers

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
@SerialName("OnAnimationCancel")
/** Fires when a running animation ends without completing: a stop event, the tile leaving the screen, or (for the state-driven tiles) a transition interrupted by another change. A pause does not fire it. */
object OnAnimationCancelEventTrigger : EventTrigger
