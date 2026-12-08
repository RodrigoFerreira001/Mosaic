package dev.catbit.mosaic.core.data.schemas.event.trigger.triggers

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
@SerialName("OnValueChangeFinished")
/** Fires on `Slider` and `RangeSlider` once, when the user lets go of the thumb, carrying the final value as incoming
 * data in the same shape as `OnValueChanged`. */
object OnValueChangeFinishedEventTrigger : EventTrigger
