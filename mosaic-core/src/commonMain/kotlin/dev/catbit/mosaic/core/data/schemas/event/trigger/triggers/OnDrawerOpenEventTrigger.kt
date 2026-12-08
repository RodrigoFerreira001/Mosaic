package dev.catbit.mosaic.core.data.schemas.event.trigger.triggers

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
@SerialName("OnDrawerOpen")
/** Fires on `ModalNavigationDrawer` and `DismissibleNavigationDrawer` when the drawer opens, by a gesture or by the server setting `opened`. */
object OnDrawerOpenEventTrigger : EventTrigger
