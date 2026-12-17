package dev.catbit.mosaic.client.ui.sdui.foundation.animation

import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData

/**
 * The commands the animation control events publish on the screen's own broadcast channel, one
 * subtype per event. Each is addressed to the animated tile whose `id` equals [tileId]; a tile
 * that is not animated, or an id no tile carries, simply never reacts.
 */
sealed interface AnimationScreenTilesBroadcastData : ScreenTilesBroadcastData {

    override val tileId: String

    data class Play(
        override val tileId: String,
        val fromStart: Boolean,
        val reverse: Boolean,
        val speed: Float
    ) : AnimationScreenTilesBroadcastData

    data class Pause(override val tileId: String) : AnimationScreenTilesBroadcastData

    data class Resume(override val tileId: String) : AnimationScreenTilesBroadcastData

    data class Stop(override val tileId: String, val reset: Boolean) : AnimationScreenTilesBroadcastData

    data class Seek(override val tileId: String, val fraction: Float) : AnimationScreenTilesBroadcastData
}
