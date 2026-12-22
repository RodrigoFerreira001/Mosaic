package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen

import dev.catbit.mosaic.client.ui.sdui.foundation.events.OverlayKey
import dev.catbit.mosaic.client.ui.sdui.foundation.events.TileEvent

sealed interface ScreenTileEvents : TileEvent {
    /** The overlay [instance] under [key] entered composition; its display callback runs the first time. */
    data class OnOverlayDisplayed(val key: OverlayKey, val instance: String) : ScreenTileEvents

    /** The overlay [instance] under [key] left the screen; it is removed and its dismiss callback runs if it was shown. */
    data class OnDismissOverlayFinished(val key: OverlayKey, val instance: String) : ScreenTileEvents
}