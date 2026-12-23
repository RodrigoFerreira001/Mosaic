package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.ItemTrigger
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnNavigationBarItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemIconPositionSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 (expressive, experimental) `ShortNavigationBar` with one `ShortNavigationBarItem` per entry in
 * [items]. An item is selected when its [ShortNavigationBarItem.id] equals [selectedItemId]; the selected item's icon
 * is drawn in its filled variant, the others outlined.
 *
 * **Appearance:** every field below is optional and, when `null`, keeps the Compose default. [containerColor] and
 * [contentColor] color the bar (the content color paints nothing of the items, which take theirs from [itemColors]), [containerInsets] are its own window insets, [arrangement] places the items
 * ([Arrangement.EQUAL_WEIGHT] or [Arrangement.CENTERED]), [iconPosition] puts every icon above or before its label
 * and [itemColors] is applied over the defaults of every item.
 *
 * **Items:** an item's `enabled` `false` turns it off (it fires nothing and takes the disabled colors). Its
 * `badgeText` draws a badge on the icon: `null` no badge, an empty string the small dot, any other value as the
 * badge's text. Its `selectedIcon`, when set, is drawn instead of `icon` while the item is selected.
 *
 * **Selection:** tapping an item stores the new [selectedItemId] in the client, so the highlight moves without a
 * server round trip.
 *
 * **Navigation-bound selection:** a item may name the screen it stands for with `screenId` (and `navigatorId`, `root` when `null`). When at least one item does, the highlighted item
 * is the one whose screen is on top of its navigator's back stack, so the highlight follows deep links, the address bar, restoration after a reload or process death, and back navigation, with no
 * server round trip. While the top screen belongs to no item (a detail pushed over it) the item of the nearest screen below it in the stack stays highlighted, and [selectedItemId] applies when no screen of the stack belongs to an item. When no item names a screen
 * the selection works exactly as described above, driven by [selectedItemId] and taps.
 *
 * **Triggers dispatched:**
 * - `OnNavigationBarItemClickEventTrigger` — when an item is tapped, carrying that item's [ShortNavigationBarItem.id].
 */
@Immutable
@Triggers(
    [OnNavigationBarItemClickEventTrigger::class],
    itemTriggers = [ItemTrigger(OnNavigationBarItemClickEventTrigger::class, "items")],
)
@Serializable
@SerialName("ShortNavigationBar")
data class ShortNavigationBarTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("items") val items: SerializableImmutableList<ShortNavigationBarItem>,
    @SerialName("selectedItemId") val selectedItemId: String,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("containerInsets") val containerInsets: WindowInsetsSchema? = null,
    @SerialName("arrangement") val arrangement: Arrangement? = null,
    @SerialName("iconPosition") val iconPosition: NavigationItemIconPositionSchema? = null,
    @SerialName("itemColors") val itemColors: NavigationItemColorsSchema? = null
) : TileSchema {

    @Serializable
    data class ShortNavigationBarItem(
        @SerialName("id") val id: String,
        @SerialName("icon") val icon: IconSchema,
        @SerialName("label") val label: String?,
        @SerialName("enabled") val enabled: Boolean? = null,
        @SerialName("badgeText") val badgeText: String? = null,
        @SerialName("selectedIcon") val selectedIcon: IconSchema? = null,
        @SerialName("screenId") val screenId: String? = null,
        @SerialName("navigatorId") val navigatorId: String? = null
    )

    enum class Arrangement {
        @SerialName("equalWeight") EQUAL_WEIGHT,
        @SerialName("centered") CENTERED
    }
}
