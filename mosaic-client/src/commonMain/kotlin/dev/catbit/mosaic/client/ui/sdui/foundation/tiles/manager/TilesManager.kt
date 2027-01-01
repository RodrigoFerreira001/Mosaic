package dev.catbit.mosaic.client.ui.sdui.foundation.tiles.manager

import dev.catbit.mosaic.core.data.schemas.tile.style.DialogAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SheetAppearanceSchema
import androidx.compose.runtime.Stable
import dev.catbit.mosaic.client.exceptions.EventNotFoundException
import dev.catbit.mosaic.client.exceptions.TileNotFoundException
import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileGroupEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.models.InsertionPosition
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.UpdateScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.manager.behaviors.TilesEditor
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.manager.behaviors.TilesEventDispatcher
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.manager.behaviors.TilesOverlaysEditor
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.manager.behaviors.TilesStateUpdater
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.manager.behaviors.TilesValueProducer
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKind
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileHolder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.extensions.runSafely
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.ImmutableList
import org.koin.core.scope.Scope

@Stable
class TilesManager(
    private val parent: TilesManager?,
    private val tileHolderBuilderManager: TileHolderBuilderManager,
    private val eventHolderBuilderManager: EventHolderBuilderManager,
    serializer: MosaicSerializer,
    koinScope: Scope
) : TilesEditor,
    TilesStateUpdater,
    TilesEventDispatcher,
    TilesOverlaysEditor,
    TilesValueProducer {

    private var onUpdateRequest: (TileSchema) -> Unit = {}
    private lateinit var screenTileHolder: ScreenTileHolder

    private val builderScope by lazy {
        BuilderScope(
            tileHolderBuilderManager = tileHolderBuilderManager,
            eventHolderBuilderManager = eventHolderBuilderManager,
            serializer = serializer,
            koinScope = koinScope
        )
    }

    private val updateScope by lazy {
        UpdateScope(
            serializer = serializer,
            builderScope = builderScope
        )
    }

    private val tileEventScope by lazy {
        TileEventScope(
            builderScope = builderScope
        )
    }

    fun setup(
        tiles: ImmutableList<TileSchema>,
        navigationDrawerTiles: ImmutableList<TileSchema>? = null,
        events: ImmutableList<EventSchema>?,
        onUpdateStateRequest: (TileSchema) -> Unit,
        state: ScreenTileSchema.State
    ) {
        runSafely(
            onError = { builderScope.logError(tag = "TilesManager.setup", throwable = it) }
        ) {
            onUpdateRequest = onUpdateStateRequest
            val previous = if (::screenTileHolder.isInitialized) screenTileHolder else null
            screenTileHolder = with(tileHolderBuilderManager) {
                builderScope.build(
                    ScreenTileSchema(
                        id = "mosaic::root",
                        tiles = tiles,
                        navigationDrawerTiles = navigationDrawerTiles,
                        events = events,
                        state = state
                    )
                )
            } as ScreenTileHolder
            updateState()
            previous?.discardOverlays()
        }
    }

    /** Logs what went wrong in an event of a tile of the screen, unless the tile is gone: it left before its last event arrived. */
    internal fun logTileEventFailure(throwable: Throwable) {
        if (throwable !is TileNotFoundException) builderScope.logError(tag = "TilesManager.onTileEvent", throwable = throwable)
    }

    override fun updateState() {
        onUpdateRequest(screenTileHolder.get())
    }

    override fun addTile(
        tileSchema: TileSchema,
        where: InsertionPosition,
    ) = runCatching {
        screenTileHolder.apply {
            addChild(
                child = with(tileHolderBuilderManager) {
                    builderScope.build(tileSchema)
                },
                where = where
            )
            markAsDirty()
        }
        updateState()
    }

    override fun addTile(
        tileSchema: TileSchema,
        groupingTileId: String,
        where: InsertionPosition
    ) = runCatching {
        getTileHolderAndOwner(groupingTileId)?.let { (tileHolder, owner) ->
            tileHolder.apply {
                addChild(
                    child = with(tileHolderBuilderManager) {
                        builderScope.build(tileSchema)
                    },
                    where = where
                )
                markAsDirty()
            }
            owner.updateState()
        } ?: throw TileNotFoundException("No tile with id '$groupingTileId' found")
    }

    override fun addTiles(
        tileSchemas: List<TileSchema>,
        where: InsertionPosition,
    ) = runCatching {
        screenTileHolder.apply {
            addChildren(
                children = with(tileHolderBuilderManager) {
                    tileSchemas.map { tileSchema ->
                        builderScope.build(tileSchema)
                    }
                },
                where = where
            )
            markAsDirty()
        }
        updateState()
    }

    override fun addTiles(
        tileSchemas: List<TileSchema>,
        groupingTileId: String,
        where: InsertionPosition,
    ) = runCatching {
        getTileHolderAndOwner(groupingTileId)?.let { (tileHolder, owner) ->
            tileHolder.apply {
                addChildren(
                    children = with(tileHolderBuilderManager) {
                        tileSchemas.map { tileSchema ->
                            builderScope.build(tileSchema)
                        }
                    },
                    where = where
                )
                markAsDirty()
            }
            owner.updateState()
        } ?: throw TileNotFoundException("No tile with id '$groupingTileId' found")
    }

    override fun removeTile(
        tileId: String,
    ) = runCatching {
        screenTileHolder.apply {
            removeChild(tileId)
            markAsDirty()
        }
        updateState()
    }

    override fun removeTile(
        tileId: String,
        groupingTileId: String,
    ) = runCatching {
        getTileHolderAndOwner(groupingTileId)?.let { (tileHolder, owner) ->
            tileHolder.apply {
                removeChild(tileId)
                markAsDirty()
            }
            owner.updateState()
        } ?: throw TileNotFoundException("No tile with id '$groupingTileId' found")
    }

    override fun removeTiles(
        tileIds: List<String>,
    ) = runCatching {
        screenTileHolder.apply {
            removeChildren(tileIds)
            markAsDirty()
        }
        updateState()
    }


    override fun removeTiles(
        tileIds: List<String>,
        groupingTileId: String,
    ) = runCatching {
        getTileHolderAndOwner(groupingTileId)?.let { (tileHolder, owner) ->
            tileHolder.apply {
                removeChildren(tileIds)
                markAsDirty()
            }
            owner.updateState()
        } ?: throw TileNotFoundException("No tile with id '$groupingTileId' found")
    }

    override fun replaceTiles(
        tileSchemas: List<TileSchema>,
    ) = runCatching {
        screenTileHolder.apply {
            wipeChildren()
            addChildren(
                children = with(tileHolderBuilderManager) {
                    tileSchemas.map { tileSchema ->
                        builderScope.build(tileSchema)
                    }
                }
            )
            markAsDirty()
        }
        updateState()
    }

    override fun replaceTiles(
        tileSchemas: List<TileSchema>,
        groupingTileId: String,
    ) = runCatching {
        getTileHolderAndOwner(groupingTileId)?.let { (tileHolder, owner) ->
            tileHolder.apply {
                wipeChildren()
                addChildren(
                    children = with(tileHolderBuilderManager) {
                        tileSchemas.map { tileSchema ->
                            builderScope.build(tileSchema)
                        }
                    }
                )
                markAsDirty()
            }
            owner.updateState()
        } ?: throw TileNotFoundException("No tile with id '$groupingTileId' found")
    }

    override fun wipeTiles(
        groupingTileId: String,
    ) = runCatching {
        getTileHolderAndOwner(groupingTileId)?.let { (tileHolder, owner) ->
            tileHolder.apply {
                wipeChildren()
                markAsDirty()
            }
            owner.updateState()
        } ?: throw TileNotFoundException("No tile with id '$groupingTileId' found")
    }

    override fun updateTile(
        tileId: String,
        updateData: Map<String, Any?>,
    ) = runCatching {
        getTileHolderAndOwner(
            tileId = tileId,
            includeEventsOnSearch = true
        )?.let { (tileHolder, owner) ->
            with(tileHolder) {
                updateScope.update(updateData)
                markAsDirty()
            }
            owner.updateState()
        } ?: throw TileNotFoundException("No tile with id '$tileId' found")
    }

    override fun checkIfTileHasChildren(
        groupingTileId: String,
        childrenIds: List<String>
    ) = getTileHolderAndOwner(
        tileId = groupingTileId,
        includeEventsOnSearch = true
    )?.let { (tileHolder, _) ->
        tileHolder.hasChildren(childrenIds)
    } == true

    override fun getTileChildrenCount(
        groupingTileId: String
    ) = getTileHolderAndOwner(
        tileId = groupingTileId,
        includeEventsOnSearch = true
    )?.let { (tileHolder, _) ->
        tileHolder.getChildrenCount()
    }

    override fun onEvent(
        tileId: String,
        event: TileEvent
    ) = runCatching {
        getTileHolderAndOwner(tileId)?.let { (tileHolder, owner) ->
            with(tileHolder) {
                tileEventScope.onTileEvent(event)
                markAsDirty()
            }
            owner.updateState()
            if (tileHolder is ScreenTileHolder) tileHolder.runDueOverlayCallbacks()
        } ?: throw TileNotFoundException("No tile with id '$tileId' found")
    }

    override fun onGroupEvent(
        event: TileGroupEvent,
    ) = runCatching {
        getTileHoldersByGroupEventAndOwner(event)?.let { (tileHolders, owner) ->
            tileHolders.forEach { tileHolder ->
                with(tileHolder) {
                    tileEventScope.onTileGroupEvent(event)
                    markAsDirty()
                }
            }
            owner.updateState()
        } ?: throw TileNotFoundException("No tiles found for group event '$event'")
    }

    override fun getEventSchema(
        eventId: String
    ): EventSchema? =
        screenTileHolder.getEventHolder(eventId)?.get()
            ?: parent?.getEventSchema(eventId)

    override fun updateEventHolder(
        eventId: String,
        data: Map<String, Any?>
    ) = runCatching {
        getEventHolderAndOwner(eventId)?.let { (eventHolder, owner) ->
            with(eventHolder) {
                updateScope.update(data)
                markAsDirty()
            }
            owner.updateState()
        } ?: throw EventNotFoundException("No event with id '$eventId' found")
    }

    override fun getValueWithKey(
        tileId: String,
        key: String
    ): Map<String, Any>? = screenTileHolder.getTileHolder(tileId)?.produceValueWithKey(key)

    fun getTileHolderAndOwner(
        tileId: String,
        includeEventsOnSearch: Boolean = false
    ): Pair<TileHolder<*>, TilesManager>? {
        return screenTileHolder.getTileHolder(tileId, includeEventsOnSearch)?.let { tileHolder ->
            tileHolder to this
        } ?: parent?.getTileHolderAndOwner(tileId, includeEventsOnSearch)
    }

    fun getTileHoldersByGroupEventAndOwner(
        event: TileGroupEvent
    ): Pair<List<TileHolder<*>>, TilesManager>? {
        return screenTileHolder.getTileHoldersByGroupEvent(event).takeIf { it.isNotEmpty() }
            ?.let { tileHolders ->
                tileHolders to this
            } ?: parent?.getTileHoldersByGroupEventAndOwner(event)
    }

    fun getEventHolderAndOwner(
        eventId: String
    ): Pair<EventHolder<*>, TilesManager>? {
        return screenTileHolder.getEventHolder(eventId)?.let { eventHolder ->
            eventHolder to this
        } ?: parent?.getEventHolderAndOwner(eventId)
    }

    override fun addBottomSheet(
        id: String,
        isCancellable: Boolean,
        fill: Boolean,
        allowsPartialExpansion: Boolean,
        tileSchemas: List<TileSchema>,
        appearance: SheetAppearanceSchema?,
        onDisplay: (suspend () -> Unit)?,
        onDismiss: (suspend () -> Unit)?
    ) = runCatching {
        screenTileHolder.apply {
            addBottomSheet(
                id = id,
                isCancellable = isCancellable,
                fill = fill,
                allowsPartialExpansion = allowsPartialExpansion,
                appearance = appearance,
                tiles = with(tileHolderBuilderManager) {
                    tileSchemas.map { tileSchema ->
                        builderScope.build(tileSchema)
                    }
                },
                onDisplay = onDisplay,
                onDismiss = onDismiss
            )
            markAsDirty()
        }
        updateState()
    }

    override fun dismissBottomSheet(
        id: String
    ) = runCatching {
        screenTileHolder.apply {
            dismissOverlay(id, OverlayKind.BOTTOM_SHEET)
            markAsDirty()
        }
        updateState()
    }

    override fun addModalBottomSheet(
        id: String,
        isCancellable: Boolean,
        fill: Boolean,
        allowsPartialExpansion: Boolean,
        tileSchemas: List<TileSchema>,
        appearance: SheetAppearanceSchema?,
        onDisplay: (suspend () -> Unit)?,
        onDismiss: (suspend () -> Unit)?
    ) = runCatching {
        screenTileHolder.apply {
            addModalBottomSheet(
                id = id,
                isCancellable = isCancellable,
                fill = fill,
                allowsPartialExpansion = allowsPartialExpansion,
                appearance = appearance,
                tiles = with(tileHolderBuilderManager) {
                    tileSchemas.map { tileSchema ->
                        builderScope.build(tileSchema)
                    }
                },
                onDisplay = onDisplay,
                onDismiss = onDismiss
            )
            markAsDirty()
        }
        updateState()
    }

    override fun dismissModalBottomSheet(
        id: String
    ) = runCatching {
        screenTileHolder.apply {
            dismissOverlay(id, OverlayKind.MODAL_BOTTOM_SHEET)
            markAsDirty()
        }
        updateState()
    }

    override fun addDialog(
        id: String,
        isCancellable: Boolean,
        usePlatformDefaultWidth: Boolean,
        tileSchemas: List<TileSchema>,
        appearance: DialogAppearanceSchema?,
        onDisplay: (suspend () -> Unit)?,
        onDismiss: (suspend () -> Unit)?
    ) = runCatching {
        screenTileHolder.apply {
            addDialog(
                id = id,
                isCancellable = isCancellable,
                usePlatformDefaultWidth = usePlatformDefaultWidth,
                appearance = appearance,
                tiles = with(tileHolderBuilderManager) {
                    tileSchemas.map { tileSchema ->
                        builderScope.build(tileSchema)
                    }
                },
                onDisplay = onDisplay,
                onDismiss = onDismiss
            )
            markAsDirty()
        }
        updateState()
    }

    override fun dismissDialog(
        id: String
    ) = runCatching {
        screenTileHolder.apply {
            dismissOverlay(id, OverlayKind.DIALOG)
            markAsDirty()
        }
        updateState()
    }
}