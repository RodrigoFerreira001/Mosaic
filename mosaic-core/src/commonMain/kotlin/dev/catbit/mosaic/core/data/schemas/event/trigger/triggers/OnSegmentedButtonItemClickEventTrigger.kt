package dev.catbit.mosaic.core.data.schemas.event.trigger.triggers

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
@SerialName("OnSegmentedButtonItemClick")
/** Fires on `SingleChoiceSegmentedButtonRow` and `MultiChoiceSegmentedButtonRow` when the segment whose id equals [itemId] is tapped.
 * @property itemId id of the tapped segment. */
data class OnSegmentedButtonItemClickEventTrigger(
    @SerialName("itemId")
    val itemId: String
) : EventTrigger
