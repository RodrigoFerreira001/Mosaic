package dev.catbit.sample.client

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import dev.catbit.mosaic.client.application.BrowserNavigationMode
import dev.catbit.mosaic.client.application.MosaicNavigationConfig
import dev.catbit.mosaic.sample.client.App
import kotlinx.browser.window

private fun browserModeFromQuery() =
    if (window.location.search.contains("browserMode=chronological")) {
        BrowserNavigationMode.Chronological
    } else {
        BrowserNavigationMode.Hierarchical
    }

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    ComposeViewport {
        App(navigationConfig = MosaicNavigationConfig(browserMode = browserModeFromQuery()))
    }
}
