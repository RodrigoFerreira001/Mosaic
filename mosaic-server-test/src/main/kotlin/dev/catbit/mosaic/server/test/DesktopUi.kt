package dev.catbit.mosaic.server.test

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.LocalSystemTheme
import androidx.compose.ui.SystemTheme
import androidx.compose.ui.platform.PlatformInsets
import androidx.compose.ui.platform.PlatformWindowInsets
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.InternalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.math.roundToInt
import kotlin.time.Duration
import androidx.compose.ui.test.ExperimentalTestApi

@OptIn(ExperimentalTestApi::class, InternalComposeUiApi::class, InternalTestApi::class)
internal fun runSessionUiTest(side: Int, insets: SessionWindowInsets, block: SkikoComposeUiTest.() -> Unit) =
    SkikoComposeUiTest(
        width = side,
        height = side,
        effectContext = EmptyCoroutineContext,
        runTestContext = EmptyCoroutineContext,
        testTimeout = Duration.INFINITE,
        density = Density(1f),
        semanticsOwnerListener = null,
        windowInsets = insets,
        useStandardTestDispatcherForComposition = false
    ).runTest { block() }

/**
 * The window insets the app sees, read from the current [device]: its top inset is the status bar,
 * its bottom, start and end insets the navigation bar, both together the system bars. In pixels,
 * as Compose takes them.
 */
@OptIn(InternalComposeUiApi::class)
internal class SessionWindowInsets(initial: DeviceProfile) : PlatformWindowInsets {

    var device by mutableStateOf(initial)

    private fun px(dp: Int) = (dp * device.density).roundToInt()

    private fun sides(left: Int = 0, top: Int = 0, right: Int = 0, bottom: Int = 0) = object : PlatformInsets {
        override val left = px(left)
        override val top = px(top)
        override val right = px(right)
        override val bottom = px(bottom)
    }

    override val statusBars: PlatformInsets get() = sides(top = device.insets.top)

    override val navigationBars: PlatformInsets
        get() = with(device.insets) { sides(left = start, right = end, bottom = bottom) }

    override val systemBars: PlatformInsets
        get() = with(device.insets) { sides(left = start, top = top, right = end, bottom = bottom) }

    override val tappableElement: PlatformInsets get() = systemBars
}

/** Grows the test window to a square of [side] pixels when it is smaller, so a larger device still fits. */
@OptIn(ExperimentalTestApi::class, InternalTestApi::class, InternalComposeUiApi::class)
internal fun ComposeUiTest.fitWindow(side: Int) {
    val scene = (this as SkikoComposeUiTest).scene
    val current = scene.size
    if (current == null || current.width < side || current.height < side) {
        scene.size = IntSize(maxOf(side, current?.width ?: 0), maxOf(side, current?.height ?: 0))
    }
}

@OptIn(InternalComposeUiApi::class, ExperimentalComposeUiApi::class)
@Composable
internal fun SystemTheme(dark: Boolean, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSystemTheme provides if (dark) SystemTheme.Dark else SystemTheme.Light) {
        content()
    }
}
