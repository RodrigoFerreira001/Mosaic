package dev.catbit.sample.client

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import dev.catbit.mosaic.client.application.MosaicNavigationConfig
import dev.catbit.mosaic.sample.client.App

fun main(args: Array<String>) = application {
    Window(
        onCloseRequest = ::exitApplication,
    ) {
        App(MosaicNavigationConfig(initialDeepLink = args.firstOrNull()))
    }
}