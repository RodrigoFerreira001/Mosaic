package dev.catbit.mosaic.client.ui.sdui.foundation.events

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class OverlayDisplayCallbackHolder {

    private val callbacks = mutableMapOf<OverlayKey, suspend () -> Unit>()

    fun register(key: OverlayKey, callback: suspend () -> Unit) {
        callbacks[key] = callback
    }

    fun fire(key: OverlayKey) {
        callbacks.remove(key)?.let { callback ->
            CoroutineScope(Dispatchers.Main.immediate + SupervisorJob()).launch {
                callback()
            }
        }
    }

    fun cancel(key: OverlayKey) {
        callbacks.remove(key)
    }
}
