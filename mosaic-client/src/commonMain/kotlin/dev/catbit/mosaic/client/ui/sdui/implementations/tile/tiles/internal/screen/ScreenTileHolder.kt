package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen

import dev.catbit.mosaic.core.data.schemas.tile.style.DialogAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SheetAppearanceSchema
import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.client.exceptions.OverlayAlreadyAddedException
import dev.catbit.mosaic.client.exceptions.OverlayNotExistsException
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKey
import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKind
import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileGroupEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.TileEventScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.extensions.immutableMapTo
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ScreenTileHolder(
    override val id: String,
    override var tile: ScreenTileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>,
    private val navigationDrawerTiles: List<TileHolder<*>>?
) : TileHolder<ScreenTileSchema>() {

    private val stackableOverlays: LinkedHashMap<OverlayKey, StackableOverlay> = linkedMapOf()

    private val overlayCallbacks = mutableMapOf<String, OverlayCallbacks>()

    private val dueCallbacks = mutableListOf<suspend () -> Unit>()

    private val searchableOverlayTiles: List<TileHolder<*>>
        get() = stackableOverlays.values
            .reversed()
            .filterNot { it.isDismissing }
            .flatMap { it.tiles }

    override fun getTileHolder(
        tileId: String,
        includeEventsOnSearch: Boolean
    ): TileHolder<*>? =
        if (tileId == id) this
        else searchableOverlayTiles
            .firstNotNullOfOrNull { it.getTileHolder(tileId, includeEventsOnSearch) }
            ?: navigationDrawerTiles?.firstNotNullOfOrNull {
                it.getTileHolder(
                    tileId,
                    includeEventsOnSearch
                )
            }
            ?: tiles.firstNotNullOfOrNull { it.getTileHolder(tileId, includeEventsOnSearch) }
            ?: if (includeEventsOnSearch) events.firstNotNullOfOrNull { it.getTileHolder(tileId) } else null

    override fun getEventHolder(eventId: String): EventHolder<*>? =
        searchableOverlayTiles
            .firstNotNullOfOrNull { it.getEventHolder(eventId) }
            ?: navigationDrawerTiles?.firstNotNullOfOrNull { it.getEventHolder(eventId) }
            ?: events.firstNotNullOfOrNull { it.getEventHolder(eventId) }
            ?: tiles.firstNotNullOfOrNull { it.getEventHolder(eventId) }

    override fun getTileHoldersByGroupEvent(
        event: TileGroupEvent
    ): List<TileHolder<*>> = mutableListOf<TileHolder<*>>().apply {
        searchableOverlayTiles.flatMap { it.getTileHoldersByGroupEvent(event) }.let(::addAll)
        navigationDrawerTiles.orEmpty().flatMap { it.getTileHoldersByGroupEvent(event) }
            .let(::addAll)
        tiles.flatMap { it.getTileHoldersByGroupEvent(event) }.let(::addAll)
    }

    override fun isDirty(): Boolean = super.isDirty()
            || navigationDrawerTiles?.any { it.isDirty() } == true
            || stackableOverlays.values.any { overlay -> overlay.tiles.any { it.isDirty() } }

    override fun getTileSchema() = tile.copy(
        tiles = tiles.immutableMapTo { it.get() },
        events = events.immutableMapTo { it.get() },
        navigationDrawerTiles = navigationDrawerTiles?.immutableMapTo { it.get() },
        stackableOverlays = stackableOverlays.entries.immutableMapTo { (key, overlay) ->
            ScreenTileSchema.OverlayEntry(id = key.id, instance = overlay.instance, overlay = overlay.toSchema())
        }
    )

    fun addBottomSheet(
        id: String,
        tiles: List<TileHolder<*>>,
        isCancellable: Boolean,
        fill: Boolean,
        allowsPartialExpansion: Boolean,
        appearance: SheetAppearanceSchema? = null,
        onDisplay: (suspend () -> Unit)? = null,
        onDismiss: (suspend () -> Unit)? = null
    ) {
        addOverlay(
            overlayId = id,
            overlay = StackableOverlay.BottomSheet(
                tiles = tiles,
                isCancellable = isCancellable,
                fill = fill,
                allowsPartialExpansion = allowsPartialExpansion,
                appearance = appearance,
            ),
            callbacks = OverlayCallbacks(onDisplay, onDismiss)
        )
    }

    fun addModalBottomSheet(
        id: String,
        tiles: List<TileHolder<*>>,
        isCancellable: Boolean,
        fill: Boolean,
        allowsPartialExpansion: Boolean,
        appearance: SheetAppearanceSchema? = null,
        onDisplay: (suspend () -> Unit)? = null,
        onDismiss: (suspend () -> Unit)? = null
    ) {
        addOverlay(
            overlayId = id,
            overlay = StackableOverlay.ModalBottomSheet(
                tiles = tiles,
                isCancellable = isCancellable,
                fill = fill,
                allowsPartialExpansion = allowsPartialExpansion,
                appearance = appearance,
            ),
            callbacks = OverlayCallbacks(onDisplay, onDismiss)
        )
    }

    fun addDialog(
        id: String,
        tiles: List<TileHolder<*>>,
        isCancellable: Boolean,
        usePlatformDefaultWidth: Boolean,
        appearance: DialogAppearanceSchema? = null,
        onDisplay: (suspend () -> Unit)? = null,
        onDismiss: (suspend () -> Unit)? = null
    ) {
        addOverlay(
            overlayId = id,
            overlay = StackableOverlay.Dialog(
                tiles = tiles,
                isCancellable = isCancellable,
                usePlatformDefaultWidth = usePlatformDefaultWidth,
                appearance = appearance,
            ),
            callbacks = OverlayCallbacks(onDisplay, onDismiss)
        )
    }

    private fun addOverlay(
        overlayId: String,
        overlay: StackableOverlay,
        callbacks: OverlayCallbacks
    ) {
        val key = OverlayKey(overlay.kind, overlayId)
        if (stackableOverlays.contains(key)) throw OverlayAlreadyAddedException(overlayId)

        stackableOverlays[key] = overlay
        overlayCallbacks[overlay.instance] = callbacks
    }

    /**
     * Removes every overlay, as a new state of the screen does, and runs the dismiss callback of each one
     * that was shown and had not finished closing yet.
     */
    fun discardOverlays() {
        val dismissed = stackableOverlays.values.mapNotNull { overlayCallbacks[it.instance] }.filter { it.shown }
        stackableOverlays.clear()
        overlayCallbacks.clear()
        dismissed.forEach { it.onDismiss?.let(::launchCallback) }
    }

    fun dismissOverlay(
        overlayId: String,
        kind: OverlayKind
    ) {
        val key = OverlayKey(kind, overlayId)
        val overlay = stackableOverlays[key] ?: throw OverlayNotExistsException(overlayId)

        stackableOverlays[key] = overlay.markDismissing()
    }

    override fun TileEventScope.onTileEvent(event: TileEvent) {
        if (event is ScreenTileEvents) {
            when (event) {
                is ScreenTileEvents.OnOverlayDisplayed -> {
                    if (stackableOverlays[event.key]?.instance == event.instance) {
                        overlayCallbacks[event.instance]?.takeUnless { it.shown }?.let { callbacks ->
                            callbacks.shown = true
                            callbacks.onDisplay?.let(dueCallbacks::add)
                        }
                    }
                }

                is ScreenTileEvents.OnDismissOverlayFinished -> {
                    if (stackableOverlays[event.key]?.instance == event.instance) {
                        stackableOverlays.remove(event.key)
                        overlayCallbacks.remove(event.instance)?.onDismiss?.let(dueCallbacks::add)
                    }
                }
            }
        }
    }

    /**
     * Runs the overlay callbacks the last tile event made due. The screen calls it once the new state is
     * published, so a callback sees the overlay already shown or already gone.
     */
    fun runDueOverlayCallbacks() {
        val due = dueCallbacks.toList()
        dueCallbacks.clear()
        due.forEach(::launchCallback)
    }

    private fun launchCallback(callback: suspend () -> Unit) {
        CoroutineScope(Dispatchers.Main.immediate + SupervisorJob()).launch { callback() }
    }

    private class OverlayCallbacks(
        val onDisplay: (suspend () -> Unit)?,
        val onDismiss: (suspend () -> Unit)?
    ) {
        var shown = false
    }

    @Immutable
    sealed class StackableOverlay {

        abstract val instance: String
        abstract val tiles: List<TileHolder<*>>
        abstract val isCancellable: Boolean
        abstract val isDismissing: Boolean
        abstract val kind: OverlayKind

        fun markDismissing(): StackableOverlay = when (this) {
            is BottomSheet -> copy(isDismissing = true)
            is ModalBottomSheet -> copy(isDismissing = true)
            is Dialog -> copy(isDismissing = true)
        }

        data class BottomSheet(
            override val instance: String = randomId(),
            override val tiles: List<TileHolder<*>>,
            override val isCancellable: Boolean,
            override val isDismissing: Boolean = false,
            val fill: Boolean,
            val allowsPartialExpansion: Boolean,
            val appearance: SheetAppearanceSchema? = null
        ) : StackableOverlay() {
            override val kind get() = OverlayKind.BOTTOM_SHEET
        }

        data class ModalBottomSheet(
            override val instance: String = randomId(),
            override val tiles: List<TileHolder<*>>,
            override val isCancellable: Boolean,
            override val isDismissing: Boolean = false,
            val fill: Boolean,
            val allowsPartialExpansion: Boolean,
            val appearance: SheetAppearanceSchema? = null
        ) : StackableOverlay() {
            override val kind get() = OverlayKind.MODAL_BOTTOM_SHEET
        }

        data class Dialog(
            override val instance: String = randomId(),
            override val tiles: List<TileHolder<*>>,
            override val isCancellable: Boolean,
            override val isDismissing: Boolean = false,
            val usePlatformDefaultWidth: Boolean,
            val appearance: DialogAppearanceSchema? = null
        ) : StackableOverlay() {
            override val kind get() = OverlayKind.DIALOG
        }

        fun toSchema() = when (this) {
            is BottomSheet -> ScreenTileSchema.StackableOverlay.BottomSheet(
                tiles = tiles.immutableMapTo { it.get() },
                isCancellable = isCancellable,
                isDismissing = isDismissing,
                fill = fill,
                allowsPartialExpansion = allowsPartialExpansion,
                appearance = appearance,
            )

            is ModalBottomSheet -> ScreenTileSchema.StackableOverlay.ModalBottomSheet(
                tiles = tiles.immutableMapTo { it.get() },
                isCancellable = isCancellable,
                isDismissing = isDismissing,
                fill = fill,
                allowsPartialExpansion = allowsPartialExpansion,
                appearance = appearance,
            )

            is Dialog -> ScreenTileSchema.StackableOverlay.Dialog(
                tiles = tiles.immutableMapTo { it.get() },
                isCancellable = isCancellable,
                isDismissing = isDismissing,
                usePlatformDefaultWidth = usePlatformDefaultWidth,
                appearance = appearance,
            )
        }
    }
}