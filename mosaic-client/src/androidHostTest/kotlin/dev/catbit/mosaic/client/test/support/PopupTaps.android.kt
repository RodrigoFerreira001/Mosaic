package dev.catbit.mosaic.client.test.support

import android.os.SystemClock
import android.view.MotionEvent
import android.view.inspector.WindowInspector
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi

@OptIn(ExperimentalTestApi::class)
actual fun ComposeUiTest.tapOutsidePopup(at: Offset) {
    runOnIdle {
        val popup = WindowInspector.getGlobalWindowViews().last { it.javaClass.simpleName == "PopupLayout" }
        val now = SystemClock.uptimeMillis()
        val outside = MotionEvent.obtain(now, now, MotionEvent.ACTION_OUTSIDE, at.x, at.y, 0)
        popup.dispatchTouchEvent(outside)
        outside.recycle()
    }
    waitForIdle()
}
