package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Elevation overrides for Compose's `ListItemElevation`, applied by the interactive forms of `ListItem` and by
 * `SegmentedListItem` over `ListItemDefaults.elevation()`.
 *
 * [elevation] is the elevation of the row at rest and [draggedElevation] the one it takes while dragged. A property
 * left `null` keeps the default Compose picks. The stable form of `ListItem` takes `tonalElevation` and
 * `shadowElevation` instead and ignores this value.
 */
@Immutable
@Serializable
data class ListItemElevationSchema(
    @SerialName("elevation") val elevation: ElevationSchema? = null,
    @SerialName("draggedElevation") val draggedElevation: ElevationSchema? = null
)
