package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Appearance of the indicator drawn under the selected tab of a `Tabs` row, the parameters of Compose's
 * `TabRowDefaults.PrimaryIndicator` and `SecondaryIndicator`.
 *
 * A property left `null` keeps the default of the row: [width] the width of the tab's content (primary rows),
 * [height] 3dp, [color] the theme's primary color and [shape] a 3dp rounded rectangle (primary rows). The defaults are
 * the tokens of Material 3 `1.12.0-alpha03` and must be rechecked when that version changes. A secondary row takes
 * [color] and [height] only and ignores [width] and [shape]. [width] and [height] are dp.
 */
@Immutable
@Serializable
data class TabIndicatorSchema(
    @SerialName("color") val color: ColorSchema? = null,
    @SerialName("width") val width: Int? = null,
    @SerialName("height") val height: Int? = null,
    @SerialName("shape") val shape: ShapeSchema? = null
)
