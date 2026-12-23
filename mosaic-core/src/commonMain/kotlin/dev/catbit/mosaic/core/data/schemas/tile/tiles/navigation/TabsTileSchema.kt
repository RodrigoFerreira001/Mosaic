package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

import dev.catbit.mosaic.core.data.schemas.tile.style.TabIndicatorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TabDividerSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.ItemTrigger
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnTabItemClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList

/**
 * Renders a Material 3 tab row with one `Tab` per entry in [tabItems]. [tabType] picks the
 * emphasis — [Type.PRIMARY] uses the primary tab rows, [Type.SECONDARY] the secondary ones —
 * and [scrollable] chooses between the fixed row (`false`) and the scrollable one (`true`).
 * Each tab shows its [TabItem.label] and [TabItem.icon], both optional. The selected tab is the
 * one whose [TabItem.id] equals [selectedTabId].
 *
 * **Badges:** when [TabItem.badgeText] is non-null the tab gets a `BadgedBox` — attached to the
 * icon when the tab has one, otherwise to the label. An empty string renders the small dot
 * badge; any other value renders as the badge's text. A `null` value renders no badge.
 *
 * **Appearance:** every field below is optional and, when `null`, keeps the Compose default. [containerColor] and
 * [contentColor] color the row; [selectedContentColor] and [unselectedContentColor] the content of the selected and
 * of the other tabs (the unselected color follows the selected one when `null`). [indicator] styles the indicator
 * under the selected tab and [divider] the line under the row (see [TabIndicatorSchema] and [TabDividerSchema]).
 * [edgePadding] (the padding before the first tab) and [minTabWidth] are dp and apply to a [scrollable] row only.
 *
 * **Icon position:** [iconPosition] [IconPosition.TOP] draws a tab's icon above its label (the Compose `Tab`),
 * [IconPosition.START] before it on the same line (the `LeadingIconTab`); `null` is [IconPosition.TOP]. It applies to
 * the tabs that have both an icon and a label.
 *
 * **Enabled tabs:** a tab whose [TabItem.enabled] is `false` fires no click trigger, does not change the selection
 * and is announced as disabled, but looks like the other tabs (`true` when `null`).
 *
 * **Selection:** tapping a tab dispatches a local `TabsTileEvents.OnTabClicked` and the holder
 * stores the new [selectedTabId], so the indicator moves immediately without a server round
 * trip. The tile only tracks the selection — swapping the content shown below the tabs is up to
 * the events wired to the tab clicks.
 *
 * **Navigation-bound selection:** a tab may name the screen it stands for with `screenId` (and `navigatorId`, `root` when `null`). When at least one tab does, the highlighted tab
 * is the one whose screen is on top of its navigator's back stack, so the highlight follows deep links, the address bar, restoration after a reload or process death, and back navigation, with no
 * server round trip. While the top screen belongs to no tab (a detail pushed over it) the tab of the nearest screen below it in the stack stays highlighted, and [selectedTabId] applies when no screen of the stack belongs to an tab. When no tab names a screen
 * the selection works exactly as described above, driven by [selectedTabId] and taps.
 *
 * **Triggers dispatched:**
 * - `OnTabItemClickEventTrigger` — fired when a tab is tapped, carrying that tab's [TabItem.id],
 *   so events can be wired per tab.
 *
 * **Notes:** when [selectedTabId] matches none of the [tabItems] the indicator goes under the
 * first tab, and no tab is drawn or announced as selected. An empty [tabItems] renders nothing at all.
 */
@Immutable
@Triggers(
    [OnTabItemClickEventTrigger::class],
    itemTriggers = [ItemTrigger(OnTabItemClickEventTrigger::class, "tabItems")],
)
@Serializable
@SerialName("Tabs")
data class TabsTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("selectedTabId") val selectedTabId: String,
    @SerialName("tabItems") val tabItems: SerializableImmutableList<TabItem>,
    @SerialName("tabType") val tabType: Type,
    @SerialName("scrollable") val scrollable: Boolean,
    @SerialName("containerColor") val containerColor: ColorSchema? = null,
    @SerialName("contentColor") val contentColor: ColorSchema? = null,
    @SerialName("selectedContentColor") val selectedContentColor: ColorSchema? = null,
    @SerialName("unselectedContentColor") val unselectedContentColor: ColorSchema? = null,
    @SerialName("indicator") val indicator: TabIndicatorSchema? = null,
    @SerialName("divider") val divider: TabDividerSchema? = null,
    @SerialName("iconPosition") val iconPosition: IconPosition? = null,
    @SerialName("edgePadding") val edgePadding: Int? = null,
    @SerialName("minTabWidth") val minTabWidth: Int? = null
) : TileSchema {

    enum class Type {
        PRIMARY, SECONDARY
    }

    @Serializable
    enum class IconPosition {
        @SerialName("top") TOP,
        @SerialName("start") START
    }

    @Serializable
    data class TabItem(
        @SerialName("id") val id: String,
        @SerialName("label") val label: String?,
        @SerialName("icon") val icon: IconSchema?,
        @SerialName("badgeText") val badgeText: String?,
        @SerialName("enabled") val enabled: Boolean? = null,
        @SerialName("screenId") val screenId: String? = null,
        @SerialName("navigatorId") val navigatorId: String? = null
    )
}
