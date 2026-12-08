package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 `PermanentNavigationDrawer`: a drawer that is always visible beside the content.
 *
 * **Content:** [drawerContent] are the tiles drawn inside the drawer sheet, in a column (typically
 * `NavigationDrawerItem` tiles), and [content] the tiles of the screen content next to the drawer, in a column.
 *
 * **Open state:** the drawer is always visible; it has no open state and fires no trigger.
 *
 * **Sheet appearance:** [drawerShape], [drawerContainerColor], [drawerContentColor] and [drawerTonalElevation] style
 * the `PermanentDrawerSheet`; each left `null` keeps the Compose default of this drawer.
 *

 * **Triggers dispatched:** none.
 */
@Immutable
@Triggers([])
@Serializable
@SerialName("PermanentNavigationDrawer")
data class PermanentNavigationDrawerTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("drawerContent") val drawerContent: SerializableImmutableList<TileSchema>,
    @SerialName("content") val content: SerializableImmutableList<TileSchema>,
    @SerialName("drawerShape") val drawerShape: ShapeSchema? = null,
    @SerialName("drawerContainerColor") val drawerContainerColor: ColorSchema? = null,
    @SerialName("drawerContentColor") val drawerContentColor: ColorSchema? = null,
    @SerialName("drawerTonalElevation") val drawerTonalElevation: ElevationSchema? = null
) : TileSchema
