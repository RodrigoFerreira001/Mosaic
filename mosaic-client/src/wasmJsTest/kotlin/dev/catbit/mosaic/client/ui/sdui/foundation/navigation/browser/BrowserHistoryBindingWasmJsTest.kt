package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.application.BrowserNavigationMode
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.test.support.composing
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.deeplink.DeepLinkResolver
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import kotlin.test.assertEquals
import kotlin.test.Test

/** `BrowserNavigationBinderTest` covers how the history follows the navigation; here, that it is bound at all. */
@OptIn(ExperimentalTestApi::class)
class BrowserHistoryBindingWasmJsTest : PlatformUiTest() {

    private val codec = NavigationFragmentCodec(DeepLinkResolver(setOf("home"), emptyList()), emptyList())

    @Test
    fun aHistoryIsListenedToOnlyOnceTheFragmentsCanBeRead() = composeTestCase {
        forEachCase(listOf("before the graph" to null to 0, "with the graph" to codec to 1)) { (graph, listeners) ->
            val history = given { FakeBrowserApi() }

            whenever {
                composing { BrowserHistoryBinding(history, BrowserNavigationMode.entries.first(), graph.second, NavigatorsHolder()) }
                waitForIdle()
            }

            then { assertEquals(listeners, history.listeners) }
        }
    }
}
