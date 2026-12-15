package dev.catbit.mosaic.sample.server.dsl.tiles.showroom

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.eventsEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.tilesEditorial
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

class ShowroomSchemaDoc(
    val name: String,
    val description: String,
    val rows: List<ShowroomProperty>,
)

class ShowroomEditorial(
    val summary: String,
    val overview: String? = null,
    val schemas: List<ShowroomSchemaDoc> = emptyList(),
    val use: List<String>,
    val avoid: List<String>,
    val useCases: List<ShowroomUseCase>,
    val propertyGuide: List<ShowroomPropertyGuide> = emptyList(),
    val related: List<ShowroomRelation> = emptyList(),
    val callouts: List<ShowroomCalloutContent> = emptyList(),
    val mainDemo: (TileSchemaBuilderScope.() -> Unit)? = null,
    val replacesVariations: Boolean = false,
    val variations: (TileSchemaBuilderScope.() -> Unit)? = null,
)

class ShowroomCatalogData(
    val category: String,
    val properties: List<ShowroomProperty>,
    val triggers: String?,
    val notes: String?,
)

object ShowroomEditorialRegistry {
    private val tiles: Map<String, ShowroomEditorial> by lazy { tilesEditorial() }
    private val events: Map<String, ShowroomEditorial> by lazy { eventsEditorial() }

    fun find(kind: ShowroomKind, name: String): ShowroomEditorial? = when (kind) {
        ShowroomKind.TILE -> tiles[name]
        ShowroomKind.EVENT -> events[name]
    }

    fun names(kind: ShowroomKind): Set<String> = when (kind) {
        ShowroomKind.TILE -> tiles.keys
        ShowroomKind.EVENT -> events.keys
    }
}

fun showroomCatalogData(kind: ShowroomKind, name: String): ShowroomCatalogData? = when (kind) {
    ShowroomKind.TILE -> tileCatalogData(name)
    ShowroomKind.EVENT -> eventCatalogData(name)
}
