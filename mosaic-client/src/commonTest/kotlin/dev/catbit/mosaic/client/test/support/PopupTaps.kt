package dev.catbit.mosaic.client.test.support

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi

/**
 * Taps the screen at [at], outside the popup that is showing, the way a user dismisses it.
 *
 * On Android a popup is a window of its own, and the system tells it about a tap outside with an
 * `ACTION_OUTSIDE` event that a host test never sends; there the event is delivered to the popup
 * window as the system would. On the other platforms the tap is injected at [at] in the main window.
 */
@OptIn(ExperimentalTestApi::class)
expect fun ComposeUiTest.tapOutsidePopup(at: Offset)
