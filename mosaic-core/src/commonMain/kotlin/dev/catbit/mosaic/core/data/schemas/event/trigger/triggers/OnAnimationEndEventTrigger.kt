package dev.catbit.mosaic.core.data.schemas.event.trigger.triggers

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
@SerialName("OnAnimationEnd")
/** Fires when an animation completes: a finite `AnimatedTransform` after its last iteration, or an `AnimatedVisibility`/`AnimatedContent` transition after it finished. An infinite animation never fires it, and neither does a stop or a pause. */
object OnAnimationEndEventTrigger : EventTrigger
