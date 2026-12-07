package dev.catbit.mosaic.core.data.schemas.event.trigger.triggers

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
@SerialName("OnTextLinkClick")
/** Fires on `RichText` when a clickable link whose tag equals [tag] is activated.
 * @property tag tag of the activated link. */
data class OnTextLinkClickEventTrigger(
    @SerialName("tag")
    val tag: String
) : EventTrigger
