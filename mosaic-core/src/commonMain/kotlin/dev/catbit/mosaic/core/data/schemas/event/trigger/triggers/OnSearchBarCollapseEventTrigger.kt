package dev.catbit.mosaic.core.data.schemas.event.trigger.triggers

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Immutable
@Serializable
@SerialName("OnSearchBarCollapse")
/** Fires on `SearchBar` once each time its suggestions dropdown closes, whether by a search, a tap outside, Back or the server setting `expanded`. */
data object OnSearchBarCollapseEventTrigger : EventTrigger
