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

/** The platforms that have no browser history leave it alone even when they are given one. */
@OptIn(ExperimentalTestApi::class)
abstract class NoBrowserHistoryContract : PlatformUiTest() {

    @Test
    fun aHistoryItIsGivenIsLeftAsItWas() = composeTestCase {
        val history = given { FakeBrowserApi(initialFragment = "typed") }
        val codec = given { NavigationFragmentCodec(DeepLinkResolver(setOf("home"), emptyList()), emptyList()) }

        whenever { composing { BrowserHistoryBinding(history, BrowserNavigationMode.entries.first(), codec, NavigatorsHolder()) } }

        then { assertEquals(listOf(FakeBrowserApi.Entry("typed", null)), history.entries.toList()) }
    }
}
