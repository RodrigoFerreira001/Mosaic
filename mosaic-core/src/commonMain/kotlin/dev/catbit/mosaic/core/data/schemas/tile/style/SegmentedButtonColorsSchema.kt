package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `SegmentedButtonColors`, used by the segments of `SingleChoiceSegmentedButtonRow` and
 * `MultiChoiceSegmentedButtonRow`.
 *
 * "Active" is the selected or checked segment and "inactive" the others. Each property is the parameter of the same
 * name of `SegmentedButtonDefaults.colors`; one left `null` keeps the Compose default, so setting one color changes
 * only that color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme roles
 * with alpha.
 */
@Immutable
@Serializable
data class SegmentedButtonColorsSchema(
    @SerialName("activeContainerColor") val activeContainerColor: ColorSchema? = null,
    @SerialName("activeContentColor") val activeContentColor: ColorSchema? = null,
    @SerialName("activeBorderColor") val activeBorderColor: ColorSchema? = null,
    @SerialName("inactiveContainerColor") val inactiveContainerColor: ColorSchema? = null,
    @SerialName("inactiveContentColor") val inactiveContentColor: ColorSchema? = null,
    @SerialName("inactiveBorderColor") val inactiveBorderColor: ColorSchema? = null,
    @SerialName("disabledActiveContainerColor") val disabledActiveContainerColor: ColorSchema? = null,
    @SerialName("disabledActiveContentColor") val disabledActiveContentColor: ColorSchema? = null,
    @SerialName("disabledActiveBorderColor") val disabledActiveBorderColor: ColorSchema? = null,
    @SerialName("disabledInactiveContainerColor") val disabledInactiveContainerColor: ColorSchema? = null,
    @SerialName("disabledInactiveContentColor") val disabledInactiveContentColor: ColorSchema? = null,
    @SerialName("disabledInactiveBorderColor") val disabledInactiveBorderColor: ColorSchema? = null
)
