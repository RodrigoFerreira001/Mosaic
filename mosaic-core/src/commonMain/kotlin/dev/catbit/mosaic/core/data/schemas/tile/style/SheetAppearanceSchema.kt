package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Appearance of the sheet a `DisplayBottomSheet` or `DisplayModalBottomSheet` event shows. A property left `null`
 * keeps the current look: [shape] and the colors the Material 3 sheet defaults, [tonalElevation] none and [maxWidth]
 * 400dp.
 *
 * [scrimColor] is the color of the area behind the sheet and only the modal sheet has one; the non-modal sheet ignores
 * it. [maxWidth] is in dp. [dragHandle] `true` always draws the drag handle, `false` draws neither the handle nor
 * the spacer that stands in for it, and `null` keeps the current rule: the handle when the sheet is cancellable and an
 * empty 44dp spacer otherwise.
 */
@Immutable
@Serializable
data class SheetAppearanceSchema(
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("tonalElevation") val tonalElevation: ElevationSchema? = null,
    @SerialName("scrimColor") val scrimColor: ColorSchema? = null,
    @SerialName("maxWidth") val maxWidth: Int? = null,
    @SerialName("dragHandle") val dragHandle: Boolean? = null
)
