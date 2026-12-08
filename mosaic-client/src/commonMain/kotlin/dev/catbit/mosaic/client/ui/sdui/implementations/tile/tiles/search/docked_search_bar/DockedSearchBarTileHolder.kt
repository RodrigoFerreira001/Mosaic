package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.docked_search_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.DockedSearchBarTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class DockedSearchBarTileHolder(
    override val id: String,
    override var tile: DockedSearchBarTileSchema,
    override val events: MutableList<EventHolder<*>>,
    private val leadingIconHolder: TileHolder<*>?,
    private val trailingIconHolder: TileHolder<*>?,
    private val suggestionHolders: List<TileHolder<*>>? = null
) : TileHolder<DockedSearchBarTileSchema>() {

    override val tiles: MutableList<TileHolder<*>> =
        mutableListOf<TileHolder<*>>().apply {
            leadingIconHolder?.let(::add)
            trailingIconHolder?.let(::add)
            suggestionHolders?.let(::addAll)
        }

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() },
        leadingIcon = leadingIconHolder?.get(),
        trailingIcon = trailingIconHolder?.get(),
        suggestions = suggestionHolders?.immutableMapTo { it.get() }
    )

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        when (event) {
            is DockedSearchBarTileEvents.OnQueryChanged -> {
                tile = tile.copy(query = event.query)
            }

            is DockedSearchBarTileEvents.OnQueryCleared -> {
                tile = tile.copy(query = "")
            }

            is DockedSearchBarTileEvents.OnExpandedChanged -> {
                tile = tile.copy(expanded = event.expanded)
            }
        }
    }
}
