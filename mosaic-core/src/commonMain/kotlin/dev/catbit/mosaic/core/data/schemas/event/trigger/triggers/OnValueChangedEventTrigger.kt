package dev.catbit.mosaic.core.data.schemas.event.trigger.triggers

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
@SerialName("OnValueChanged")
/** Fires on `Slider` and `RangeSlider` every time the value changes while the user drags a thumb, carrying the new
 * value as incoming data: a number for `Slider`, a list of two numbers (start, end) for `RangeSlider`. */
object OnValueChangedEventTrigger : EventTrigger
