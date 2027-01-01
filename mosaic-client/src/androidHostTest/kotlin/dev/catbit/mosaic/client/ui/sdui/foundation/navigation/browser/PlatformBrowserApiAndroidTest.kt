package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

import dev.catbit.mosaic.test.testCase
import kotlin.test.assertNull
import kotlin.test.Test

class PlatformBrowserApiAndroidTest {

    @Test
    fun thereIsNoBrowserHistory() = testCase {
        val api = whenever { platformBrowserApi() }

        then { assertNull(api) }
    }
}
