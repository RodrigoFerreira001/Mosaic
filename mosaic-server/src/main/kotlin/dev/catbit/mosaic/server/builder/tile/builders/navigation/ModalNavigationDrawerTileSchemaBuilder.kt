package dev.catbit.mosaic.server.builder.tile.builders.navigation

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ModalNavigationDrawerTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class ModalNavigationDrawerTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val drawerContent: TileSchemaBuilderScope.() -> Unit,
    private val content: TileSchemaBuilderScope.() -> Unit,
    private val opened: Boolean?,
    private val gesturesEnabled: Boolean?,
    private val scrimColor: ColorSchema?,
    private val drawerShape: ShapeSchema?,
    private val drawerContainerColor: ColorSchema?,
    private val drawerContentColor: ColorSchema?,
    private val drawerTonalElevation: ElevationSchema?
) : TileSchemaBuilder<ModalNavigationDrawerTileSchema>() {

    override fun build() = ModalNavigationDrawerTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        drawerContent = TileSchemaBuilderScope().apply(drawerContent).build(),
        content = TileSchemaBuilderScope().apply(content).build(),
        opened = opened,
        gesturesEnabled = gesturesEnabled,
        scrimColor = scrimColor,
        drawerShape = drawerShape,
        drawerContainerColor = drawerContainerColor,
        drawerContentColor = drawerContentColor,
        drawerTonalElevation = drawerTonalElevation
    )
}

/**
 * Declares a `ModalNavigationDrawer` tile: a Material 3 navigation drawer with the screen content beside it.
 *
 * @param opened Whether the drawer is open. Defaults to `null`, which is closed.
 * @param gesturesEnabled `false` turns the swipe gestures and the tap on the scrim off. Defaults to `null`, which is `true`.
 * @param scrimColor Color over the content while open. Defaults to the Compose scrim.
 * @param drawerShape Shape of the drawer sheet. Defaults to the Compose default of this drawer.
 * @param drawerContainerColor Container color of the sheet. Defaults to the Compose default.
 * @param drawerContentColor Content color of the sheet. Defaults to the color that contrasts with the container.
 * @param drawerTonalElevation Tonal elevation of the sheet. Defaults to the Compose default.
 * @param drawerContent Declares the tiles inside the drawer sheet, typically `NavigationDrawerItem`s.
 * @param content Declares the tiles of the screen content.
 */
fun TileSchemaBuilderScope.ModalNavigationDrawer(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    opened: Boolean? = null,
    gesturesEnabled: Boolean? = null,
    scrimColor: ColorSchema? = null,
    drawerShape: ShapeSchema? = null,
    drawerContainerColor: ColorSchema? = null,
    drawerContentColor: ColorSchema? = null,
    drawerTonalElevation: ElevationSchema? = null,
    drawerContent: TileSchemaBuilderScope.() -> Unit,
    content: TileSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        ModalNavigationDrawerTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            drawerContent = drawerContent,
            content = content,
            opened = opened,
            gesturesEnabled = gesturesEnabled,
            scrimColor = scrimColor,
            drawerShape = drawerShape,
            drawerContainerColor = drawerContainerColor,
            drawerContentColor = drawerContentColor,
            drawerTonalElevation = drawerTonalElevation
        )
    )
}
