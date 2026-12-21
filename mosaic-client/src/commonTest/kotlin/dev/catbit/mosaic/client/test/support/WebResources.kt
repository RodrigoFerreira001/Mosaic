package dev.catbit.mosaic.client.test.support

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi

/**
 * Waits until the fonts and images the rendered UI loads asynchronously have arrived. Only the
 * browser loads them that way; on the other platforms this returns at once.
 */
@OptIn(ExperimentalTestApi::class)
expect suspend fun ComposeUiTest.awaitWebResources()
