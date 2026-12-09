package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationDrawerItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 `NavigationDrawerItem`: a destination of a navigation drawer, with a [label], an optional
 * [icon] and an optional [badge] tile.
 *
 * **Selection:** [selected] draws the item with the selected container, icon, text and badge colors. The selection is
 * driven by the server (for example by `UpdateTiles` on a tap); the tile keeps no selection state of its own.
 *
 * **Navigation-bound selection:** [screenId] (with [navigatorId], `root` when `null`) names the screen the item stands for. When set, the item is drawn selected while that screen is on top of
 * the navigator's back stack, whatever [selected] says, so it follows deep links, the address bar, restoration and back navigation, in the screen's drawer and in the drawer tiles alike. The item keeps
 * no memory of its own: while a screen of no item is on top it is not selected. When [screenId] is `null`, [selected] applies as described above.
 *
 * **Appearance:** [shape] is any [ShapeSchema] (the Compose indicator shape when `null`) and [colors] overrides any
 * of the eight colors; each left `null` keeps the Compose default.
 *
 * **Triggers dispatched:**
 * - `OnClickEventTrigger` — fired when the item is tapped.
 */
@Immutable
@Triggers([OnClickEventTrigger::class])
@Serializable
@SerialName("NavigationDrawerItem")
data class NavigationDrawerItemTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("label") val label: String,
    @SerialName("selected") val selected: Boolean,
    @SerialName("icon") val icon: IconSchema? = null,
    @SerialName("badge") val badge: TileSchema? = null,
    @SerialName("shape") val shape: ShapeSchema? = null,
    @SerialName("colors") val colors: NavigationDrawerItemColorsSchema? = null,
    @SerialName("screenId") val screenId: String? = null,
    @SerialName("navigatorId") val navigatorId: String? = null
) : TileSchema
