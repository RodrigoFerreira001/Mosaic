package dev.catbit.mosaic.client.application

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.client.test.support.composeTestCase
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class MosaicApplicationWasmJsTest {

    @Test
    fun theContentIsShownAsItIs() = composeTestCase {
        whenever { setContent { PlatformWrapper("app") { Text("content") } } }

        then { onNodeWithText("content").assertIsDisplayed() }
    }
}
