package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Appearance of the divider drawn under a `Tabs` row, the parameters of Compose's `HorizontalDivider` used by the
 * tab rows.
 *
 * [visible] `false` draws no divider at all; `null` and `true` draw it. A property left `null` keeps the Compose
 * default of the divider: [color] the theme's outline variant color and [thickness] 1dp, in dp.
 */
@Immutable
@Serializable
data class TabDividerSchema(
    @SerialName("visible") val visible: Boolean? = null,
    @SerialName("color") val color: ColorSchema? = null,
    @SerialName("thickness") val thickness: Int? = null
)
