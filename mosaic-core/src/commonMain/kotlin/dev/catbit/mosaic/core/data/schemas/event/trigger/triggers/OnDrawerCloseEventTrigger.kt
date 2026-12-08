package dev.catbit.mosaic.core.data.schemas.event.trigger.triggers

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
@SerialName("OnDrawerClose")
/** Fires on `ModalNavigationDrawer` and `DismissibleNavigationDrawer` when the drawer closes, by a gesture, a scrim tap or by the server setting `opened`. */
object OnDrawerCloseEventTrigger : EventTrigger
