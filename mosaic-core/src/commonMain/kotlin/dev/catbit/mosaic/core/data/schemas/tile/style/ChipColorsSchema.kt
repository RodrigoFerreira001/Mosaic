package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `ChipColors`, passed to `AssistChipDefaults.assistChipColors`,
 * `elevatedAssistChipColors`, `SuggestionChipDefaults.suggestionChipColors` and
 * `elevatedSuggestionChipColors`, chosen by the chip kind and variant.
 *
 * Each property is the parameter of the same name of those factories. A property left `null` keeps
 * the default Compose picks for that component and variant, so setting one color changes only that
 * color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme
 * roles
 * with alpha.
 */
@Immutable
@Serializable
data class ChipColorsSchema(
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("labelColor") val labelColor: ColorSchema? = null,
    @SerialName("leadingIconContentColor") val leadingIconContentColor: ColorSchema? = null,
    @SerialName("trailingIconContentColor") val trailingIconContentColor: ColorSchema? = null,
    @SerialName("disabledContainerColor") val disabledContainerColor: ColorSchema? = null,
    @SerialName("disabledLabelColor") val disabledLabelColor: ColorSchema? = null,
    @SerialName("disabledLeadingIconContentColor") val disabledLeadingIconContentColor: ColorSchema? = null,
    @SerialName("disabledTrailingIconContentColor") val disabledTrailingIconContentColor: ColorSchema? = null
)
