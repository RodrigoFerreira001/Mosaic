package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.search_bar

import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.SearchBarTileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class SearchBarTileHolder(
    override val id: String,
    override var tile: SearchBarTileSchema,
    override val events: MutableList<EventHolder<*>>,
    private val leadingIconHolder: TileHolder<*>?,
    private val trailingIconHolder: TileHolder<*>?,
    private val suggestionHolders: List<TileHolder<*>>? = null
) : TileHolder<SearchBarTileSchema>() {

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
            is SearchBarTileEvents.OnQueryChanged -> {
                tile = tile.copy(query = event.query)
            }

            is SearchBarTileEvents.OnQueryCleared -> {
                tile = tile.copy(query = "")
            }

            is SearchBarTileEvents.OnExpandedChanged -> {
                tile = tile.copy(expanded = event.expanded)
            }
        }
    }
}
