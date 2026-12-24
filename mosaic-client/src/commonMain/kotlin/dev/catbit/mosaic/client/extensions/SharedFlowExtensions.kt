package dev.catbit.mosaic.client.extensions

import kotlinx.coroutines.flow.onEach
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import dev.catbit.mosaic.client.ui.effects.SingleEffect
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalScreenTilesBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.system_broadcast.SystemBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.system_broadcast.SystemBroadcastData
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import org.koin.compose.koinInject

/**
 * Collects this [SharedFlow] inside a [LaunchedEffect] keyed on [key], running [action] for each
 * emitted value via `collectLatest` — a still-running [action] from a previous emission is cancelled
 * when a new one arrives, rather than queued. The shared low-level primitive behind
 * [observeScreenTileBroadcastChannel] and [observeSystemBroadcastChannel] below.
 *
 * @param key restarts the underlying collection (and cancels any in-flight [action]) whenever it
 * changes, the same as any `LaunchedEffect` key.
 * @param action run for each collected value.
 */
@Composable
fun <T> SharedFlow<T>.consume(
    key: Any?,
    action: suspend (value: T) -> Unit
) {
    LaunchedEffect(key) {
        collectLatest {
            action(it)
        }
    }
}

/**
 * Subscribes this tile to its screen's own broadcast channel (reached via
 * [LocalScreenTilesBroadcastChannel]), running [action] for every emitted [ScreenTilesBroadcastData]
 * of type [T] — the composable-side counterpart of `EventRunningScope.broadcastData`, and the
 * mechanism a tile's own renderer uses to react to a screen-scoped command addressed to it (scroll
 * commands, overlay open/close, etc.).
 *
 * @param filterByTileId when `true` (the default), only values whose `tileId` equals this tile's own
 * `id` reach [action] — the usual case, since most broadcasts are addressed to one specific tile.
 * Pass `false` for a tile that should react to every [T] on the channel regardless of which tile it
 * was addressed to (e.g. `SystemBroadcastListener`, which listens for events by `broadcastId`, not by
 * `tileId`).
 * Values of another type or addressed to another tile are dropped before collection, so a broadcast
 * meant for a different tile never interrupts an [action] still running here (an animated scroll, for
 * instance). A newer matching value still cancels the running [action].
 *
 * @param action run for each matching broadcast value; the latest one composed is used, so it always
 * sees the current schema.
 */
@Composable
inline fun <reified T : ScreenTilesBroadcastData> TileSchema.observeScreenTileBroadcastChannel(
    filterByTileId: Boolean = true,
    crossinline action: suspend (value: T) -> Unit
) {
    val channel = LocalScreenTilesBroadcastChannel.current.channel
    val currentAction by rememberUpdatedState<suspend (T) -> Unit> { value -> action(value) }
    LaunchedEffect(id) {
        channel
            .filter { data -> data is T && (!filterByTileId || data.tileId == id) }
            .collectLatest { data -> currentAction(data as T) }
    }
}

/**
 * [observeScreenTileBroadcastChannel] for commands that depend on the children the tile has (scroll to
 * the end, to an index, to the next page). An event chain can add tiles and scroll right after, before
 * the new children are composed and measured, so each command waits for them first; otherwise the end it
 * scrolls to would be the old one.
 *
 * Commands arriving together are all run, in order: the wait happens before the collection, so a newer
 * command never discards one that is still waiting.
 *
 * @param action run for each command addressed to this tile.
 */
@Composable
internal inline fun <reified T : ScreenTilesBroadcastData> TileSchema.observeScrollCommands(
    crossinline action: suspend (value: T) -> Unit
) {
    val channel = LocalScreenTilesBroadcastChannel.current.channel
    val currentAction by rememberUpdatedState<suspend (T) -> Unit> { value -> action(value) }
    LaunchedEffect(id) {
        channel
            .filter { data -> data is T && data.tileId == id }
            .onEach { awaitPendingLayout() }
            .collectLatest { data -> currentAction(data as T) }
    }
}

/**
 * Suspends until the state changes made so far are composed and measured: the first frame composes
 * them, and the second one starts after the first was laid out.
 */
internal suspend fun awaitPendingLayout() {
    repeat(2) { withFrameNanos { } }
}

/**
 * Subscribes to the app-wide [SystemBroadcastChannel] (resolved via Koin), running [action] for
 * every published [SystemBroadcastData] — the composable-side counterpart of `BroadcastToSystem`, and
 * the mechanism behind `SystemBroadcastListener`'s `OnSystemBroadcast(broadcastId)` trigger, reaching
 * across screens rather than being scoped to one.
 *
 * @param key restarts the underlying subscription whenever it changes, the same as any
 * `LaunchedEffect` key.
 * @param action run for each published value.
 */
@Composable
fun observeSystemBroadcastChannel(
    key: Any?,
    action: suspend (value: SystemBroadcastData) -> Unit
) {
    koinInject<SystemBroadcastChannel>().channel.consume(key) { data ->
        action(data)
    }
}