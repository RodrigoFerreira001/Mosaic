package dev.catbit.mosaic.client.data.data_sources.system

import kotlinx.browser.window

internal actual suspend fun openExternalLink(url: String) {
    checkNotNull(window.open(url, "_blank")) { "The browser blocked the tab of '$url'" }
}
