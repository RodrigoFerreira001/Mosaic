package dev.catbit.mosaic.client.application

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.exceptions.FileKitNotInitializedException
import io.github.vinceglb.filekit.filesDir

@Composable
internal actual fun PlatformWrapper(
    applicationId: String,
    content: @Composable (() -> Unit)
) {
    remember(applicationId) { initializeFileKitIfNeeded(applicationId) }
    content()
}

private fun initializeFileKitIfNeeded(applicationId: String) {
    try {
        FileKit.filesDir
    } catch (_: FileKitNotInitializedException) {
        FileKit.init(applicationId)
    }
}
