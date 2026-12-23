package dev.catbit.mosaic.core.data.schemas.tile.tiles.chips

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ChipElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Material 3 suggestion chip displaying [text] as its label, with an optional
 * leading [icon]. [variant] selects the composable: [Variant.DEFAULT] → `SuggestionChip`
 * (outlined), [Variant.ELEVATED] → `ElevatedSuggestionChip`. [enabled] is forwarded to the
 * underlying composable.
 *
 * **Triggers dispatched:**
 * - `OnClickEventTrigger` — fired when the chip is tapped.
 *
 * **Notes:** the chip is stateless — it has no selected state, and [icon] is decorative only.
 *
 * **Shape:** [shape] is any [ShapeSchema] for the chip's container; when `null` the chip keeps the default shape
 * of its kind (`SuggestionChipDefaults.shape`).
 *
 * **Colors:** [colors] overrides the chip's colors (`SuggestionChipDefaults.suggestionChipColors()` or `elevatedSuggestionChipColors()`). Each color that is set replaces the matching
 * color of the selected variant's default colors; every one left `null` keeps that default.
 *
 * **Elevation:** [elevation] overrides the elevation per state; a state left `null` keeps the default of the
 * selected variant. For the default variant the pressed, focused, hovered and disabled states default to the resting `elevation`; the elevated variant has a fixed default per state. Nothing puts a chip in the dragged state on the client, so `draggedElevation` has no visible effect.
 *
 * **Border:** [border] is the chip's own border, drawn along its [shape]. An absent [border] keeps the default outline of the default variant (`suggestionChipBorder(enabled)`) and no border for the elevated variant. It is not
 * `style.border`, which wraps the whole tile box and takes its corners from its own radius.
 *
 * **Arrangement and padding:** [horizontalArrangement] lays out the icons and the label (defaults to
 * `SuggestionChipDefaults.horizontalArrangement()`). [contentPadding] defaults to `SuggestionChipDefaults.ContentPadding`. It replaces the space inside the container
 * and is not `style.padding`, which sits outside it. The label keeps a padding of its own of 8dp on each side, besides [contentPadding].
 */
@Immutable
@Triggers([OnClickEventTrigger::class])
@Serializable
@SerialName("SuggestionChip")
data class SuggestionChipTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("text") val text: String,
    @SerialName("icon") val icon: IconSchema? = null,
    @SerialName("enabled") val enabled: Boolean,
    @SerialName("variant") val variant: Variant = Variant.DEFAULT,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("colors") val colors: ChipColorsSchema? = null,
    @SerialName("elevation") val elevation: ChipElevationSchema? = null,
    @SerialName("border") val border: BorderStrokeSchema? = null,
    @SerialName("horizontalArrangement") val horizontalArrangement: ArrangementSchema.Horizontal? = null,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null,
) : TileSchema {

    enum class Variant { DEFAULT, ELEVATED }
}
