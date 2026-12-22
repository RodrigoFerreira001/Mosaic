package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.scroll

import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher

/** Everything published on the screen's broadcast channel from now on, as a mounted tile would hear it. */
@OptIn(ExperimentalCoroutinesApi::class)
fun TestScope.listen(harness: EventHarness) = mutableListOf<ScreenTilesBroadcastData>().also { heard ->
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
        harness.screen.holder.screenBroadcastChannel.channel.collect { heard += it }
    }
}
