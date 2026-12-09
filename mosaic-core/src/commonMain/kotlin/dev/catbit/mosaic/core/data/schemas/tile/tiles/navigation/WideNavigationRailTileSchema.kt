package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.ItemTrigger
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnNavigationRailItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemIconPositionSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WideNavigationRailColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 (expressive, experimental) `WideNavigationRail` that is either collapsed to a narrow rail or
 * expanded to a wide one, with one `WideNavigationRailItem` per entry in [items]. An item is selected when its
 * [WideNavigationRailItem.id] equals [selectedItemId]; the selected item's icon is drawn filled.
 *
 * **Expansion:** [expanded] `true` shows the wide rail with labels beside the icons, `false` or `null` the collapsed
 * one. The rail does not expand by itself: the server (or an event) changes [expanded]. [iconPosition], when `null`,
 * is the Compose default for the current expansion.
 *
 * **Appearance:** [header] is an optional tile drawn above the items, [shape], [colors] (the rail), [itemColors]
 * (every item), [containerInsets], [arrangement] (vertical placement of the items) and [contentPadding] each keep the
 * Compose default when `null`.
 *
 * **Items:** same fields and rules as the items of `ShortNavigationBar`.
 *
 * **Navigation-bound selection:** a item may name the screen it stands for with `screenId` (and `navigatorId`, `root` when `null`). When at least one item does, the highlighted item
 * is the one whose screen is on top of its navigator's back stack, so the highlight follows deep links, the address bar, restoration after a reload or process death, and back navigation, with no
 * server round trip. While the top screen belongs to no item (a detail pushed over it) the item of the nearest screen below it in the stack stays highlighted, and [selectedItemId] applies when no screen of the stack belongs to an item. When no item names a screen
 * the selection works exactly as described above, driven by [selectedItemId] and taps.
 *
 * **Triggers dispatched:**
 * - `OnNavigationRailItemClickEventTrigger` — when an item is tapped, carrying that item's [WideNavigationRailItem.id].
 */
@Immutable
@Triggers(
    [OnNavigationRailItemClickEventTrigger::class],
    itemTriggers = [ItemTrigger(OnNavigationRailItemClickEventTrigger::class, "items")],
)
@Serializable
@SerialName("WideNavigationRail")
data class WideNavigationRailTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("items") val items: SerializableImmutableList<WideNavigationRailItem>,
    @SerialName("selectedItemId") val selectedItemId: String,
    @SerialName("expanded") val expanded: Boolean? = null,
    @SerialName("header") val header: TileSchema? = null,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("colors") val colors: WideNavigationRailColorsSchema? = null,
    @SerialName("itemColors") val itemColors: NavigationItemColorsSchema? = null,
    @SerialName("containerInsets") val containerInsets: WindowInsetsSchema? = null,
    @SerialName("arrangement") val arrangement: ArrangementSchema.Vertical? = null,
    @SerialName("contentPadding") val contentPadding: PaddingSchema? = null,
    @SerialName("iconPosition") val iconPosition: NavigationItemIconPositionSchema? = null
) : TileSchema {

    @Serializable
    data class WideNavigationRailItem(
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
