package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

import androidx.compose.runtime.Composable
import dev.catbit.mosaic.client.application.BrowserNavigationMode
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder

@Composable
internal actual fun BrowserHistoryBinding(
    browserApi: BrowserApi?,
    mode: BrowserNavigationMode,
    fragmentCodec: NavigationFragmentCodec?,
    navigatorsHolder: NavigatorsHolder
) = Unit
