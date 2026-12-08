package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Color overrides for Compose's `ListItemColors`, applied by `ListItem` and `SegmentedListItem` over
 * `ListItemDefaults.colors()` and `ListItemDefaults.segmentedColors()` respectively.
 *
 * Each property is the parameter of the same name of those factories, grouped by the state the colors are used in:
 * the default state (`containerColor` to `supportingContentColor`), `disabled`, `selected` and `dragged`. A property
 * left `null` keeps the default Compose picks for that component and state, so setting one color changes only that
 * color. Every color is a [ColorSchema], which accepts hex, RGBA, Material 3 theme roles and theme roles with alpha.
 *
 * The `dragged` colors apply only while the row is being dragged, which nothing in Mosaic does, so they matter only
 * to a custom client that sets that state.
 */
@Immutable
@Serializable
data class ListItemColorsSchema(
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("leadingContentColor") val leadingContentColor: ColorSchema? = null,
    @SerialName("trailingContentColor") val trailingContentColor: ColorSchema? = null,
    @SerialName("overlineContentColor") val overlineContentColor: ColorSchema? = null,
    @SerialName("supportingContentColor") val supportingContentColor: ColorSchema? = null,
    @SerialName("disabledContainerColor") val disabledContainerColor: ColorSchema? = null,
    @SerialName("disabledContentColor") val disabledContentColor: ColorSchema? = null,
    @SerialName("disabledLeadingContentColor") val disabledLeadingContentColor: ColorSchema? = null,
    @SerialName("disabledTrailingContentColor") val disabledTrailingContentColor: ColorSchema? = null,
    @SerialName("disabledOverlineContentColor") val disabledOverlineContentColor: ColorSchema? = null,
    @SerialName("disabledSupportingContentColor") val disabledSupportingContentColor: ColorSchema? = null,
    @SerialName("selectedContainerColor") val selectedContainerColor: ColorSchema? = null,
    @SerialName("selectedContentColor") val selectedContentColor: ColorSchema? = null,
    @SerialName("selectedLeadingContentColor") val selectedLeadingContentColor: ColorSchema? = null,
    @SerialName("selectedTrailingContentColor") val selectedTrailingContentColor: ColorSchema? = null,
    @SerialName("selectedOverlineContentColor") val selectedOverlineContentColor: ColorSchema? = null,
    @SerialName("selectedSupportingContentColor") val selectedSupportingContentColor: ColorSchema? = null,
    @SerialName("draggedContainerColor") val draggedContainerColor: ColorSchema? = null,
    @SerialName("draggedContentColor") val draggedContentColor: ColorSchema? = null,
    @SerialName("draggedLeadingContentColor") val draggedLeadingContentColor: ColorSchema? = null,
    @SerialName("draggedTrailingContentColor") val draggedTrailingContentColor: ColorSchema? = null,
    @SerialName("draggedOverlineContentColor") val draggedOverlineContentColor: ColorSchema? = null,
    @SerialName("draggedSupportingContentColor") val draggedSupportingContentColor: ColorSchema? = null
)
