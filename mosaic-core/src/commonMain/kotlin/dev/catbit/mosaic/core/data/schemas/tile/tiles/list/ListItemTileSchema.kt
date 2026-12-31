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
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 `ListItem`: a list row with a [headline] and optional [overline], [supporting], [leading] and
 * [trailing] parts. Every part is a tile, so a row can hold text, an icon, an image, a switch or any other tile.
 *
 * **Slots:** the row lays the parts out like the Compose `ListItem`: [leading] at the start, [trailing] at the end, and
 * [overline], [headline] and [supporting] stacked in that order between them. Text with no style of its own in a slot
 * takes the Material 3 text style and color of that slot. A slot left `null` takes no space. The slot tiles are child
 * tiles of the row: they are found by id, updated with the tile-editing events and returned when the row is read back.
 *
 * **Forms:** the row is the stable `ListItem` when it declares no `OnClick` or `OnLongPress` event and sets neither
 * [selected] nor [checked]; clickable when it declares one of those events; selectable when [selected] is set; and
 * toggleable when [checked] is set, which wins over [selected]. **The interactive forms are experimental in Material 3
 * (`ExperimentalMaterial3ExpressiveApi`) and may change in a later release.**
 * - The stable form uses [tonalElevation] and [shadowElevation] and ignores [enabled], [shapes], [elevation],
 *   [verticalAlignment], [contentPadding] and [onLongClickLabel].
 * - The interactive forms use [enabled], [shapes], [elevation], [verticalAlignment], [contentPadding] and
 *   [onLongClickLabel] and ignore [tonalElevation] and [shadowElevation].
 *
 * **Appearance:** every field is optional and, when `null`, keeps the default Compose picks for the form in use.
 * [colors] is applied over the default colors, so setting one color changes only that one; [shapes] and [elevation]
 * work the same way. [verticalAlignment] defaults to centered for a short row and top for a tall one, as Compose
 * picks it, and [contentPadding] to the Material 3 list item padding.
 *
 * **Triggers dispatched:**
 * - `OnClickEventTrigger` — fired when a clickable or selectable row is tapped, but **only if** an `OnClick` event is
 *   declared.
 * - `OnLongPressEventTrigger` — fired when an interactive row is long-pressed, but **only if** an `OnLongPress` event
 *   is declared.
 * - `OnCheckEventTrigger` and `OnUncheckEventTrigger` — fired when a toggleable row becomes checked or unchecked.
 * - `OnCheckChangedEventTrigger` — fired on every change of a toggleable row.
 *
 * A toggleable row flips [checked] by itself on a tap, before its triggers fire, so their events see the new state and
 * can change it back. [enabled] set to `false` stops an interactive row from
 * reacting and from firing its triggers.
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
@SerialName("ListItem")
data class ListItemTileSchema(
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
    @SerialName("colors") val colors: ListItemColorsSchema? = null,
    @SerialName("tonalElevation") val tonalElevation: ElevationSchema? = null,
    @SerialName("shadowElevation") val shadowElevation: ElevationSchema? = null,
    @SerialName("elevation") val elevation: ListItemElevationSchema? = null,
    @SerialName("shapes") val shapes: ListItemShapesSchema? = null,
    @SerialName("enabled") val enabled: Boolean? = null,
    @SerialName("selected") val selected: Boolean? = null,
    @SerialName("checked") val checked: Boolean? = null,
    @SerialName("verticalAlignment") val verticalAlignment: AlignmentSchema.Vertical? = null,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null,
    @SerialName("onLongClickLabel") val onLongClickLabel: String? = null
) : TileSchema
