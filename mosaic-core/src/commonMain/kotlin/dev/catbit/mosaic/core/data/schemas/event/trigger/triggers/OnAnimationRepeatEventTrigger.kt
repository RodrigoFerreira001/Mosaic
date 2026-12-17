package dev.catbit.mosaic.core.data.schemas.event.trigger.triggers

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
@SerialName("OnAnimationRepeat")
/** Fires at the start of every iteration after the first of an `AnimatedTransform`, with the number of the iteration that is starting (2 for the second) as incoming data. */
object OnAnimationRepeatEventTrigger : EventTrigger
