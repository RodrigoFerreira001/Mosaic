package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Elevation overrides for Compose's `ChipElevation`, passed to
 * `AssistChipDefaults.assistChipElevation` and `elevatedAssistChipElevation`, and
 * `SuggestionChipDefaults.suggestionChipElevation` and `elevatedSuggestionChipElevation`, chosen by
 * the chip kind and variant.
 *
 * Each property is the parameter of the same name of those factories, as an [ElevationSchema]. A
 * property left `null` keeps the Compose default for that component, variant and state, including
 * the defaults Compose derives from another parameter, so setting one state changes only that state.
 *
 * Nothing puts a chip in the dragged state on the client, so [draggedElevation] has no visible effect.
 */
@Immutable
@Serializable
data class ChipElevationSchema(
    @SerialName("elevation") val elevation: ElevationSchema? = null,
    @SerialName("pressedElevation") val pressedElevation: ElevationSchema? = null,
    @SerialName("focusedElevation") val focusedElevation: ElevationSchema? = null,
    @SerialName("hoveredElevation") val hoveredElevation: ElevationSchema? = null,
    @SerialName("draggedElevation") val draggedElevation: ElevationSchema? = null,
    @SerialName("disabledElevation") val disabledElevation: ElevationSchema? = null
)
