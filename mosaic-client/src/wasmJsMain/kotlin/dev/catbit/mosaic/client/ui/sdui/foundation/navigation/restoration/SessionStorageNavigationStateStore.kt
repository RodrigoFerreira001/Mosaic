package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration

import kotlinx.browser.sessionStorage

/**
 * Keeps the navigator tree in the browser's `sessionStorage`, under a key that carries the
 * application id: it survives a reload, belongs to one tab and ends with it, and is never shared
 * with another tab of the same site. A browser that denies storage makes every call a no-op.
 */
class SessionStorageNavigationStateStore(applicationId: String) : NavigationStateStore {

    private val key = "mosaic.navigation.$applicationId"

    override fun read(): String? = runCatching { sessionStorage.getItem(key) }.getOrNull()

    override fun write(encoded: String) {
        runCatching { sessionStorage.setItem(key, encoded) }
    }

    override fun clear() {
        runCatching { sessionStorage.removeItem(key) }
    }
}
