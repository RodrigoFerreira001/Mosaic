package dev.catbit.mosaic.client.test.support

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.performTouchInput

@OptIn(ExperimentalTestApi::class)
actual fun ComposeUiTest.tapOutsidePopup(at: Offset) {
    onAllNodes(isRoot())[0].performTouchInput { click(at) }
}

@OptIn(ExperimentalTestApi::class)
actual fun ComposeUiTest.pressBackOnPopup() = Unit
