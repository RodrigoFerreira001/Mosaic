package dev.catbit.mosaic.client.test.support

import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.inspector.WindowInspector
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi

/** The window on top is a popup's or, when it is not a `PopupLayout`, a dialog's. */
@OptIn(ExperimentalTestApi::class)
actual fun ComposeUiTest.tapOutsidePopup(at: Offset) {
    runOnIdle {
        val now = SystemClock.uptimeMillis()
        val window = WindowInspector.getGlobalWindowViews().last()
        val tap = if (window.javaClass.simpleName == "PopupLayout") listOf(MotionEvent.ACTION_OUTSIDE)
        else listOf(MotionEvent.ACTION_DOWN, MotionEvent.ACTION_UP)
        tap.forEach { action ->
            val event = MotionEvent.obtain(now, now, action, at.x, at.y, 0)
            window.dispatchTouchEvent(event)
            event.recycle()
        }
    }
    waitForIdle()
}

@OptIn(ExperimentalTestApi::class)
actual fun ComposeUiTest.pressBackOnPopup() {
    runOnIdle {
        val window = WindowInspector.getGlobalWindowViews().last()
        listOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP).forEach { window.dispatchKeyEvent(KeyEvent(it, KeyEvent.KEYCODE_BACK)) }
    }
}
