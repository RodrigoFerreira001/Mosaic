package dev.catbit.mosaic.core.data.schemas.event.trigger.triggers

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
@SerialName("OnTooltipDismiss")
/** Fires on `Tooltip` when the user taps outside it while it is shown, which dismisses it. */
data object OnTooltipDismissEventTrigger : EventTrigger
