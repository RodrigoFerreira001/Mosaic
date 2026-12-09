package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationRailItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.ItemTrigger
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnNavigationRailItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Material 3 `NavigationRail` — the side-rail counterpart of
 * [NavigationBarTileSchema] — with one `NavigationRailItem` per entry in [items], plus 4dp
 * horizontal and 8dp vertical padding applied by the renderer. An item is selected when its
 * [NavigationRailItem.id] equals [selectedItemId]; the selected item's icon is drawn in its
 * **filled** variant, the others outlined. [NavigationRailItem.label] is rendered centered under
 * the icon, or omitted when `null`.
 *
 * **Header and footer:** [header] is rendered in the rail's header slot above the items;
 * [footer] is rendered at the very bottom, pushed down by a weighted spacer so it hugs the
 * bottom edge. Both are arbitrary tiles and both are optional.
 *
 * **Appearance:** every field below is optional and, when `null`, keeps the Compose default. [containerColor] and
 * [contentColor] color the rail (the content color follows the container color when `null`), [containerInsets] are
 * its own window insets (the background extends under the system area, unlike `style.windowInsets`, which pads
 * outside the tile). [colors] is applied over the defaults of every item, so a color left out keeps its
 * default; [alwaysShowLabel] `true` shows every item's label, `false` only the selected item's (`true` when `null`).
 *
 * **Items:** an item's `enabled` `false` turns it off: it fires no click trigger, does not change the selection and
 * takes the disabled colors (`true` when `null`). Its `badgeText` draws a badge on the icon, with the same rule as
 * `TabsTileSchema.TabItem.badgeText`: `null` no badge, an empty string the small dot, any other value as the
 * badge's text. Its `selectedIcon`, when set, is drawn instead of `icon` while the item is selected; when `null` the
 * item draws `icon` filled when selected.
 *
 * **Selection:** tapping an item dispatches a local `NavigationRailTileEvents.OnItemClicked` and
 * the holder stores the new [selectedItemId], so the highlight moves immediately without a
 * server round trip. Tapping the already selected item still fires everything again.
 *
 * **Navigation-bound selection:** a item may name the screen it stands for with `screenId` (and `navigatorId`, `root` when `null`). When at least one item does, the highlighted item
 * is the one whose screen is on top of its navigator's back stack, so the highlight follows deep links, the address bar, restoration after a reload or process death, and back navigation, with no
 * server round trip. While the top screen belongs to no item (a detail pushed over it) the item of the nearest screen below it in the stack stays highlighted, and [selectedItemId] applies when no screen of the stack belongs to an item. When no item names a screen
 * the selection works exactly as described above, driven by [selectedItemId] and taps.
 *
 * **Triggers dispatched:**
 * - `OnNavigationRailItemClickEventTrigger` — fired when an item is tapped, carrying that item's
 *   [NavigationRailItem.id], so events can be wired per item.
 *
 * **Notes:** the rail itself is not clickable and fires no display trigger. It only tracks the
 * selected item — performing the actual navigation is up to the events wired to the item clicks.
 */
@Immutable
@Triggers(
    [OnNavigationRailItemClickEventTrigger::class],
    itemTriggers = [ItemTrigger(OnNavigationRailItemClickEventTrigger::class, "items")],
)
@Serializable
@SerialName("NavigationRail")
data class NavigationRailTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("items") val items: SerializableImmutableList<NavigationRailItem>,
    @SerialName("selectedItemId") val selectedItemId: String,
    @SerialName("header") val header: TileSchema? = null,
    @SerialName("footer") val footer: TileSchema? = null,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("containerInsets") val containerInsets: WindowInsetsSchema? = null,
    @SerialName("colors") val colors: NavigationRailItemColorsSchema? = null,
    @SerialName("alwaysShowLabel") val alwaysShowLabel: Boolean? = null
) : TileSchema {

    @Serializable
    data class NavigationRailItem(
        @SerialName("id") val id: String,
        @SerialName("icon") val icon: IconSchema,
        @SerialName("label") val label: String?,
        @SerialName("enabled") val enabled: Boolean? = null,
        @SerialName("badgeText") val badgeText: String? = null,
        @SerialName("selectedIcon") val selectedIcon: IconSchema? = null,
        @SerialName("screenId") val screenId: String? = null,
        @SerialName("navigatorId") val navigatorId: String? = null
    )
}
