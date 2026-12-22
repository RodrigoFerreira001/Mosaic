package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

import androidx.compose.runtime.Composable
import dev.catbit.mosaic.client.application.BrowserNavigationMode
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder

/**
 * Keeps the browser history and the address bar in step with [navigatorsHolder] while composed, in
 * [mode], encoding locations with [fragmentCodec]. Only the web target has a browser history; on
 * every other target this does nothing.
 */
@Composable
internal expect fun BrowserHistoryBinding(
    browserApi: BrowserApi?,
    mode: BrowserNavigationMode,
    fragmentCodec: NavigationFragmentCodec?,
    navigatorsHolder: NavigatorsHolder
)
