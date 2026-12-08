package dev.catbit.mosaic.server.builder.tile.builders.navigation

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.PermanentNavigationDrawerTileSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.visible
import kotlinx.collections.immutable.toImmutableList

internal class PermanentNavigationDrawerTileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    private val drawerContent: TileSchemaBuilderScope.() -> Unit,
    private val content: TileSchemaBuilderScope.() -> Unit,
    private val drawerShape: ShapeSchema?,
    private val drawerContainerColor: ColorSchema?,
    private val drawerContentColor: ColorSchema?,
    private val drawerTonalElevation: ElevationSchema?
) : TileSchemaBuilder<PermanentNavigationDrawerTileSchema>() {

    override fun build() = PermanentNavigationDrawerTileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        drawerContent = TileSchemaBuilderScope().apply(drawerContent).build(),
        content = TileSchemaBuilderScope().apply(content).build(),
        drawerShape = drawerShape,
        drawerContainerColor = drawerContainerColor,
        drawerContentColor = drawerContentColor,
        drawerTonalElevation = drawerTonalElevation
    )
}

/**
 * Declares a `PermanentNavigationDrawer` tile: a Material 3 navigation drawer with the screen content beside it.
 *
 * @param drawerShape Shape of the drawer sheet. Defaults to the Compose default of this drawer.
 * @param drawerContainerColor Container color of the sheet. Defaults to the Compose default.
 * @param drawerContentColor Content color of the sheet. Defaults to the color that contrasts with the container.
 * @param drawerTonalElevation Tonal elevation of the sheet. Defaults to the Compose default.
 * @param drawerContent Declares the tiles inside the drawer sheet, typically `NavigationDrawerItem`s.
 * @param content Declares the tiles of the screen content.
 */
fun TileSchemaBuilderScope.PermanentNavigationDrawer(
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    visibility: TileSchema.Visibility = visible(),
    searchableTerms: List<String>? = null,
    drawerShape: ShapeSchema? = null,
    drawerContainerColor: ColorSchema? = null,
    drawerContentColor: ColorSchema? = null,
    drawerTonalElevation: ElevationSchema? = null,
    drawerContent: TileSchemaBuilderScope.() -> Unit,
    content: TileSchemaBuilderScope.() -> Unit
) {
    addBuilder(
        PermanentNavigationDrawerTileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            drawerContent = drawerContent,
            content = content,
            drawerShape = drawerShape,
            drawerContainerColor = drawerContainerColor,
            drawerContentColor = drawerContentColor,
            drawerTonalElevation = drawerTonalElevation
        )
    )
}
