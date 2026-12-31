package dev.catbit.mosaic.core.data.schemas.tile.tiles.list

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnCheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnLongPressEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnUncheckEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 `SegmentedListItem`: a list row that belongs to a visually segmented group, with a [headline]
 * and optional [overline], [supporting], [leading] and [trailing] parts, and a [shapes] value that gives each row its
 * own corners. **`SegmentedListItem` is experimental in Material 3 (`ExperimentalMaterial3ExpressiveApi`) and may
 * change in a later release.**
 *
 * **Slots:** same as `ListItem`: [leading] at the start, [trailing] at the end and [overline], [headline] and
 * [supporting] stacked between them; a slot left `null` takes no space, and the slot tiles are child tiles of the row.
 *
 * **Forms:** the row is selectable when [selected] is set, toggleable when [checked] is set (which wins over
 * [selected]) and clickable otherwise. A row that declares no event is still the clickable form, with a click that does
 * nothing, because the Compose overloads need one. [enabled] set to `false` stops it from reacting and from firing its
 * triggers.
 *
 * **Appearance:** [shapes] is required, since the segmented look comes from it. Its shapes left `null` keep the
 * default Compose picks. [colors] defaults to the segmented colors (`ListItemDefaults.segmentedColors()`) instead of
 * the standard ones, and [elevation], [verticalAlignment] and [contentPadding] to the Compose defaults. Groups are
 * built by stacking rows in a `Column` spaced by the Material 3 segment gap.
 *
 * **Triggers dispatched:** same as `ListItem`.
 * - `OnClickEventTrigger` — fired when a clickable or selectable row is tapped, only if declared.
 * - `OnLongPressEventTrigger` — fired when the row is long-pressed, only if declared.
 * - `OnCheckEventTrigger`, `OnUncheckEventTrigger` and `OnCheckChangedEventTrigger` — fired by a toggleable row, after it
 *   flips [checked].
 *
 * **Value production:** with [checked] set, the tile exposes it under the key a data read asks for; with it `null`,
 * it exposes nothing.
 */
@Immutable
@Triggers(
    [
        OnClickEventTrigger::class,
        OnLongPressEventTrigger::class,
        OnCheckEventTrigger::class,
        OnUncheckEventTrigger::class,
        OnCheckChangedEventTrigger::class,
    ]
)
@Serializable
@SerialName("SegmentedListItem")
data class SegmentedListItemTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("headline") val headline: TileSchema,
    @SerialName("overline") val overline: TileSchema? = null,
    @SerialName("supporting") val supporting: TileSchema? = null,
    @SerialName("leading") val leading: TileSchema? = null,
    @SerialName("trailing") val trailing: TileSchema? = null,
    @SerialName("shapes") val shapes: ListItemShapesSchema,
    @SerialName("colors") val colors: ListItemColorsSchema? = null,
    @SerialName("elevation") val elevation: ListItemElevationSchema? = null,
    @SerialName("enabled") val enabled: Boolean? = null,
    @SerialName("selected") val selected: Boolean? = null,
    @SerialName("checked") val checked: Boolean? = null,
    @SerialName("verticalAlignment") val verticalAlignment: AlignmentSchema.Vertical? = null,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null,
    @SerialName("onLongClickLabel") val onLongClickLabel: String? = null
) : TileSchema
