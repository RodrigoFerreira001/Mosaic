package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `TimePickerColors`, passed to `TimePickerDefaults.colors`.
 *
 * Each property is the parameter of the same name of those factories. A property left `null` keeps
 * the default Compose picks for that component and variant, so setting one color changes only that
 * color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme
 * roles
 * with alpha.
 */
@Immutable
@Serializable
data class TimePickerColorsSchema(
    @SerialName("clockDialColor") val clockDialColor: ColorSchema? = null,
    @SerialName("clockDialSelectedContentColor") val clockDialSelectedContentColor: ColorSchema? = null,
    @SerialName("clockDialUnselectedContentColor") val clockDialUnselectedContentColor: ColorSchema? = null,
    @SerialName("selectorColor") val selectorColor: ColorSchema? = null,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("periodSelectorBorderColor") val periodSelectorBorderColor: ColorSchema? = null,
    @SerialName("periodSelectorSelectedContainerColor") val periodSelectorSelectedContainerColor: ColorSchema? = null,
    @SerialName("periodSelectorUnselectedContainerColor") val periodSelectorUnselectedContainerColor: ColorSchema? = null,
    @SerialName("periodSelectorSelectedContentColor") val periodSelectorSelectedContentColor: ColorSchema? = null,
    @SerialName("periodSelectorUnselectedContentColor") val periodSelectorUnselectedContentColor: ColorSchema? = null,
    @SerialName("timeSelectorSelectedContainerColor") val timeSelectorSelectedContainerColor: ColorSchema? = null,
    @SerialName("timeSelectorUnselectedContainerColor") val timeSelectorUnselectedContainerColor: ColorSchema? = null,
    @SerialName("timeSelectorSelectedContentColor") val timeSelectorSelectedContentColor: ColorSchema? = null,
    @SerialName("timeSelectorUnselectedContentColor") val timeSelectorUnselectedContentColor: ColorSchema? = null
)
