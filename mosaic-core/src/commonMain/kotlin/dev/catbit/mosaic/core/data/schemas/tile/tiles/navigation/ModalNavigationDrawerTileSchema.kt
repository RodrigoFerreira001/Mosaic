package dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.annotations.Triggers
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDrawerCloseEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDrawerOpenEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.serializers.SerializableImmutableList
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Renders a Material 3 `ModalNavigationDrawer`: a drawer that slides over the content with a scrim, closed by a tap on the scrim or a swipe.
 *
 * **Content:** [drawerContent] are the tiles drawn inside the drawer sheet, in a column (typically
 * `NavigationDrawerItem` tiles), and [content] the tiles of the screen content next to the drawer, in a column.
 *
 * **Open state:** [opened] tells whether the drawer is open (closed when `null`). A swipe, a tap on the scrim, the Escape key,
 * the dismiss action of accessibility or a server update of [opened] moves the drawer, the client keeps the state without a round trip, and every change after the
 * first composition fires the triggers below. [gesturesEnabled] `false` turns the swipe gestures and the tap on the scrim off (`true` when `null`), so only the Escape key, the dismiss action of accessibility, a server
 * update of [opened] or a control inside the sheet closes the drawer.
 *
 * **Sheet appearance:** [drawerShape], [drawerContainerColor], [drawerContentColor] and [drawerTonalElevation] style
 * the `ModalDrawerSheet`; [scrimColor] is the color over the content while the drawer is open (the Compose scrim when `null`). Each left `null` keeps the Compose default of this drawer.
 *

 * **Triggers dispatched:**
 * - `OnDrawerOpenEventTrigger` — when the drawer opens.
 * - `OnDrawerCloseEventTrigger` — when the drawer closes.
 */
@Immutable
@Triggers([OnDrawerOpenEventTrigger::class, OnDrawerCloseEventTrigger::class])
@Serializable
@SerialName("ModalNavigationDrawer")
data class ModalNavigationDrawerTileSchema(
    @SerialName("id") override val id: String,
    @SerialName("events") override val events: SerializableImmutableList<EventSchema>?,
    @SerialName("style") override val style: StyleSchema,
    @SerialName("searchableTerms") override val searchableTerms: SerializableImmutableList<String>?,
    @SerialName("visibility") override val visibility: TileSchema.Visibility,
    @SerialName("drawerContent") val drawerContent: SerializableImmutableList<TileSchema>,
    @SerialName("content") val content: SerializableImmutableList<TileSchema>,
    @SerialName("opened") val opened: Boolean? = null,
    @SerialName("gesturesEnabled") val gesturesEnabled: Boolean? = null,
    @SerialName("scrimColor") val scrimColor: ColorSchema? = null,
    @SerialName("drawerShape") val drawerShape: ShapeSchema? = null,
    @SerialName("drawerContainerColor") val drawerContainerColor: ColorSchema? = null,
    @SerialName("drawerContentColor") val drawerContentColor: ColorSchema? = null,
    @SerialName("drawerTonalElevation") val drawerTonalElevation: ElevationSchema? = null
) : TileSchema
