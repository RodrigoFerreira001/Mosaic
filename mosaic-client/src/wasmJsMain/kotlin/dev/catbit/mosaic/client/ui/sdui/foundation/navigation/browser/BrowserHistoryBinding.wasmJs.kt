package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import dev.catbit.mosaic.client.application.BrowserNavigationMode
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot

@Composable
internal actual fun BrowserHistoryBinding(
    browserApi: BrowserApi?,
    mode: BrowserNavigationMode,
    fragmentCodec: NavigationFragmentCodec?,
    navigatorsHolder: NavigatorsHolder
) {
    if (browserApi == null || fragmentCodec == null) return
    LaunchedEffect(browserApi, fragmentCodec) {
        val tree = object : NavigationTreePort {
            override fun apply(snapshot: NavigationSnapshot) = navigatorsHolder.applyLocation(snapshot)
            override fun goBackInnermost() = navigatorsHolder.goBackInnermost()
        }
        BrowserNavigationBinder(browserApi, mode, fragmentCodec, tree)
            .run(snapshotFlow { navigatorsHolder.snapshot() })
    }
}
