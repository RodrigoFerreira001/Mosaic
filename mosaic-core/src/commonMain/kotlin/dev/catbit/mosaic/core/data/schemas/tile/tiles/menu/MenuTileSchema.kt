package dev.catbit.mosaic.core.data.schemas.tile.tiles.menu

import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.ItemTrigger
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnMenuItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders an anchor — [tiles], laid out with `Box` semantics and carrying [style] and
 * [visibility] — with a Material 3 `DropdownMenu` attached to it. The menu lists one
 * `DropdownMenuItem` per entry in [items], each showing its
 * [MenuItem.label] plus the optional [MenuItem.leadingIcon] and [MenuItem.trailingIcon]. The
 * menu uses the large theme shape, respects the system bars and is capped at 400dp tall
 * (scrolling beyond that).
 *
 * **Appearance:** every field below is optional and, when `null`, keeps the current look. [shape] defaults to the
 * large theme shape, [containerColor], [tonalElevation], [shadowElevation] and [border] to the Compose menu defaults.
 * [colors] and [contentPadding] apply to every item (a color left out keeps the default), and an item's
 * [MenuItem.enabled] `false` turns it off: it fires no `OnMenuItemClick` and takes the disabled colors.
 *
 * **Position and popup:** [offsetX] and [offsetY] move the dropdown from its anchor, in dp. [focusable],
 * [dismissOnBackPress] and [dismissOnClickOutside] are the popup properties, named as on `PopupTileSchema`;
 * absent they are `true`, `true` and `true`. With [dismissOnClickOutside] `false` a tap outside no longer dismisses the menu.
 * Going back reaches only a focusable menu, so [focusable] `false` also turns [dismissOnBackPress] off.
 *
 * **Open state:** [expanded] drives the menu. Dismissing it (tapping outside or pressing back)
 * dispatches a local `MenuTileEvents.OnDismissMenu` and the holder sets [expanded] to `false`, so closing
 * by gesture needs no server round trip. Opening and closing from the server side is done with
 * `ToggleMenuEventSchema` pointing at this tile's [id] — typically wired to the anchor's click
 * to open, and to an item's click chain to close after acting on the selection.
 *
 * **Triggers dispatched:**
 * - `OnMenuItemClickEventTrigger` — fired when an item is tapped, carrying that item's
 *   [MenuItem.id], so events can be wired per item.
 *
 * **Notes:** [style] and [visibility] apply to the anchor only — the dropdown itself is
 * positioned by Material and is not affected by them.
 */
@Immutable
@Triggers(
    [OnMenuItemClickEventTrigger::class],
    itemTriggers = [ItemTrigger(OnMenuItemClickEventTrigger::class, "items")],
)
@Serializable
@SerialName("Menu")
data class MenuTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("tiles") val tiles: SerializableImmutableList<TileSchema>,
    @SerialName("items") val items: SerializableImmutableList<MenuItem>,
    @SerialName("expanded") val expanded: Boolean,
    @SerialName("offsetX") val offsetX: Int? = null,
    @SerialName("offsetY") val offsetY: Int? = null,
    @SerialName("focusable") val focusable: Boolean? = null,
    @SerialName("dismissOnBackPress") val dismissOnBackPress: Boolean? = null,
    @SerialName("dismissOnClickOutside") val dismissOnClickOutside: Boolean? = null,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("tonalElevation") val tonalElevation: ElevationSchema? = null,
    @SerialName("shadowElevation") val shadowElevation: ElevationSchema? = null,
    @SerialName("border") val border: BorderStrokeSchema? = null,
    @SerialName("colors") val colors: MenuItemColorsSchema? = null,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null
) : TileSchema {

    @Serializable
    data class MenuItem(
        @SerialName("id") val id: String,
        @SerialName("label") val label: String,
        @SerialName("leadingIcon") val leadingIcon: IconSchema? = null,
        @SerialName("trailingIcon") val trailingIcon: IconSchema? = null,
        @SerialName("enabled") val enabled: Boolean? = null
    )
}