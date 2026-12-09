package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

import kotlinx.browser.window
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

private fun readHash(): String = js("window.location.hash")

private fun readState(): JsString? = js("(typeof window.history.state === 'string') ? window.history.state : null")

private fun pushEntry(state: String, url: String) {
    js("window.history.pushState(state, '', url)")
}

private fun replaceEntry(state: String, url: String) {
    js("window.history.replaceState(state, '', url)")
}

private fun goBy(delta: Int) {
    js("window.history.go(delta)")
}

internal class WindowBrowserApi : BrowserApi {

    override val fragment: String get() = readHash().removePrefix("#")

    override val state: String? get() = readState()?.toString()

    override fun push(fragment: String, state: String) = pushEntry(state, "#$fragment")

    override fun replace(fragment: String, state: String) = replaceEntry(state, "#$fragment")

    override fun go(delta: Int) = goBy(delta)

    override val changes: Flow<Unit> = callbackFlow {
        val listener: (org.w3c.dom.events.Event) -> Unit = { trySend(Unit) }
        window.addEventListener("popstate", listener)
        window.addEventListener("hashchange", listener)
        awaitClose {
            window.removeEventListener("popstate", listener)
            window.removeEventListener("hashchange", listener)
        }
    }
}

internal actual fun platformBrowserApi(): BrowserApi? = WindowBrowserApi()
