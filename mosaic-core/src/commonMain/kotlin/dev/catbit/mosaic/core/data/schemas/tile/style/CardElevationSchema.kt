package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Elevation overrides for Compose's `CardElevation`, passed to `CardDefaults.cardElevation`,
 * `elevatedCardElevation` and `outlinedCardElevation`, chosen by the card kind.
 *
 * Each property is the parameter of the same name of those factories, as an [ElevationSchema]. A
 * property left `null` keeps the Compose default for that component, variant and state, including
 * the defaults Compose derives from another parameter, so setting one state changes only that state.
 */
@Immutable
@Serializable
data class CardElevationSchema(
    @SerialName("defaultElevation") val defaultElevation: ElevationSchema? = null,
    @SerialName("pressedElevation") val pressedElevation: ElevationSchema? = null,
    @SerialName("focusedElevation") val focusedElevation: ElevationSchema? = null,
    @SerialName("hoveredElevation") val hoveredElevation: ElevationSchema? = null,
    @SerialName("draggedElevation") val draggedElevation: ElevationSchema? = null,
    @SerialName("disabledElevation") val disabledElevation: ElevationSchema? = null
)
