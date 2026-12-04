package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `SelectableChipColors`, passed to `InputChipDefaults.inputChipColors`.
 * `FilterChip` builds the same Compose type through `FilterChipColorsSchema`, whose factory takes a
 * single `iconColor`.
 *
 * Each property is the parameter of the same name of those factories. A property left `null` keeps
 * the default Compose picks for that component and variant, so setting one color changes only that
 * color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme
 * roles
 * with alpha.
 */
@Immutable
@Serializable
data class InputChipColorsSchema(
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("labelColor") val labelColor: ColorSchema? = null,
    @SerialName("leadingIconColor") val leadingIconColor: ColorSchema? = null,
    @SerialName("trailingIconColor") val trailingIconColor: ColorSchema? = null,
    @SerialName("disabledContainerColor") val disabledContainerColor: ColorSchema? = null,
    @SerialName("disabledLabelColor") val disabledLabelColor: ColorSchema? = null,
    @SerialName("disabledLeadingIconColor") val disabledLeadingIconColor: ColorSchema? = null,
    @SerialName("disabledTrailingIconColor") val disabledTrailingIconColor: ColorSchema? = null,
    @SerialName("selectedContainerColor") val selectedContainerColor: ColorSchema? = null,
    @SerialName("disabledSelectedContainerColor") val disabledSelectedContainerColor: ColorSchema? = null,
    @SerialName("selectedLabelColor") val selectedLabelColor: ColorSchema? = null,
    @SerialName("selectedLeadingIconColor") val selectedLeadingIconColor: ColorSchema? = null,
    @SerialName("selectedTrailingIconColor") val selectedTrailingIconColor: ColorSchema? = null
)
