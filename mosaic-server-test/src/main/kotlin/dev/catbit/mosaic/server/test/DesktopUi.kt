package dev.catbit.mosaic.server.test

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.LocalSystemTheme
import androidx.compose.ui.SystemTheme
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runDesktopComposeUiTest

@OptIn(ExperimentalTestApi::class)
internal fun runSessionUiTest(side: Int, block: DesktopComposeUiTest.() -> Unit) =
    runDesktopComposeUiTest(width = side, height = side) { block() }

@OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
@Composable
internal fun SystemTheme(dark: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSystemTheme provides if (dark) SystemTheme.Dark else SystemTheme.Light) {
        content()
    }
}
