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
 * until no fetch is pending and [STABLE_FRAMES] captures in a row come out identical, or
 * [LIMIT_MILLIS] pass.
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
        stable = if (roots == previous && pendingFetches() == 0) stable + 1 else 0
        previous = roots
        withContext(Dispatchers.Default) { delay(FRAME_GAP_MILLIS) }
    }
    waitForIdle()
}

/**
 * Counts the page's fetches in flight from now on: the request, the body and the browser cache that Compose
 * resources look in before they fetch. Installing it again does nothing.
 */
fun countPendingFetches(): Unit = js(
    """{
        if (globalThis.mosaicPendingFetches !== undefined) return;
        globalThis.mosaicPendingFetches = 0;
        const track = (promise) => {
            globalThis.mosaicPendingFetches++;
            const done = () => { globalThis.mosaicPendingFetches--; };
            promise.then(done, done);
            return promise;
        };
        const fetch = globalThis.fetch;
        globalThis.fetch = (...args) => track(fetch(...args));
        const trackAll = (prototype, names) => names.forEach((name) => {
            const original = prototype[name];
            prototype[name] = function (...args) { return track(original.apply(this, args)); };
        });
        trackAll(Response.prototype, ["arrayBuffer", "blob"]);
        trackAll(CacheStorage.prototype, ["open"]);
        trackAll(Cache.prototype, ["match", "put"]);
    }"""
)

private fun pendingFetches(): Int = js("globalThis.mosaicPendingFetches ?? 0")
