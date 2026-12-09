package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

/** The browser history of this platform, or `null` where there is none (every target but the web). */
internal expect fun platformBrowserApi(): BrowserApi?
