package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Colors of the cursor handles and the text selection highlight, mirroring Compose's
 * `TextSelectionColors`. Used by [TextFieldColorsSchema.selectionColors].
 *
 * A property left `null` keeps the default of the surrounding text field colors. Every color is a
 * [ColorSchema].
 */
@Immutable
@Serializable
data class TextSelectionColorsSchema(
    @SerialName("handleColor") val handleColor: ColorSchema? = null,
    @SerialName("backgroundColor") val backgroundColor: ColorSchema? = null
)
