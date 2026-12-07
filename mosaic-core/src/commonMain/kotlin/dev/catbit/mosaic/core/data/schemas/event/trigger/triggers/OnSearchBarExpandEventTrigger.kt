package dev.catbit.mosaic.core.data.schemas.event.trigger.triggers

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
@SerialName("OnSearchBarExpand")
/** Fires on `SearchBar` once each time its suggestions dropdown opens, whether the field was focused or the server set `expanded`. */
data object OnSearchBarExpandEventTrigger : EventTrigger
