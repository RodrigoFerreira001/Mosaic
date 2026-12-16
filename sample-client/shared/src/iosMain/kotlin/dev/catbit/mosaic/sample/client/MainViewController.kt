package dev.catbit.mosaic.sample.client

import androidx.compose.ui.window.ComposeUIViewController
import dev.catbit.mosaic.client.application.MosaicNavigationConfig
import kotlinx.coroutines.flow.MutableSharedFlow

object IosDeepLinks {
    internal val links = MutableSharedFlow<String>(extraBufferCapacity = 1)

    fun open(url: String) {
        links.tryEmit(url)
    }
}

fun MainViewController() = ComposeUIViewController {
    App(MosaicNavigationConfig(deepLinks = IosDeepLinks.links))
}
