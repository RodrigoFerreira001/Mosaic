package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `ButtonColors`, passed to `ButtonDefaults.buttonColors`,
 * `elevatedButtonColors`, `filledTonalButtonColors`, `outlinedButtonColors` and `textButtonColors`,
 * chosen by the button variant.
 *
 * Each property is the parameter of the same name of those factories. A property left `null` keeps
 * the default Compose picks for that component and variant, so setting one color changes only that
 * color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme
 * roles
 * with alpha.
 */
@Immutable
@Serializable
data class ButtonColorsSchema(
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("disabledContainerColor") val disabledContainerColor: ColorSchema? = null,
    @SerialName("disabledContentColor") val disabledContentColor: ColorSchema? = null
)
