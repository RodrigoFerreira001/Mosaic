package dev.catbit.mosaic.core.data.schemas.event.trigger.triggers

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
@SerialName("OnAnimationStart")
/** Fires when a run of the animation begins: on a play event, on `autoPlay`, and for the state-driven tiles when a transition starts. Resuming a paused `AnimatedTransform` does not fire it. */
object OnAnimationStartEventTrigger : EventTrigger
