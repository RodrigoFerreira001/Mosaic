package dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SegmentedButtonColorsSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One segment of a `SingleChoiceSegmentedButtonRow` or `MultiChoiceSegmentedButtonRow`, drawn as a Material 3
 * `SegmentedButton`.
 *
 * [id] is matched against the row's selection and carried by `OnSegmentedButtonItemClick`. [label] is the text, optional, and
 * [icon] an icon drawn while the segment is not selected (a check mark replaces it when selected, as Compose does);
 * without an [icon] the default check mark animates in. The [icon] size falls back to the Material 18dp when `null`. [enabled] `false` makes the segment ignore taps and fire
 * nothing; `null` keeps `true`. [colors], [border] and [contentPadding] override the Compose defaults when set.
 * The segment's shape is not a property: the row gives each segment the shape of its position.
 */
@Immutable
@Serializable
data class SegmentedButtonItemSchema(
    @SerialName("id") val id: String,
    @SerialName("label") val label: String? = null,
    @SerialName("icon") val icon: IconSchema? = null,
    @SerialName("enabled") val enabled: Boolean? = null,
    @SerialName("colors") val colors: SegmentedButtonColorsSchema? = null,
    @SerialName("border") val border: BorderStrokeSchema? = null,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null
)
