package dev.catbit.mosaic.client.test.support

import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.time.TimeSource

private const val STABLE_FRAMES = 3
private const val FRAME_GAP_MILLIS = 16L
private const val LIMIT_MILLIS = 10_000L

/**
 * In the browser a font or an image arrives through a fetch that only completes while the test
 * gives the event loop back, which the test's virtual clock never does. This yields in real time
 * until [STABLE_FRAMES] captures in a row come out identical, or [LIMIT_MILLIS] pass.
 */
@OptIn(ExperimentalTestApi::class)
actual suspend fun ComposeUiTest.awaitWebResources() {
    val start = TimeSource.Monotonic.markNow()
    var previous: List<Int>? = null
    var stable = 0
    while (stable < STABLE_FRAMES && start.elapsedNow().inWholeMilliseconds < LIMIT_MILLIS) {
        waitForIdle()
        val roots = onAllNodes(isRoot()).fetchSemanticsNodes().indices.map { index ->
            onAllNodes(isRoot())[index].captureToImage().toPixelMap().buffer.contentHashCode()
        }
        stable = if (roots == previous) stable + 1 else 0
        previous = roots
        withContext(Dispatchers.Default) { delay(FRAME_GAP_MILLIS) }
    }
    waitForIdle()
}
