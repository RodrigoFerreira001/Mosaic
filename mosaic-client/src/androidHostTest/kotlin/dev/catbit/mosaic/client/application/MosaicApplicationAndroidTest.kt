package dev.catbit.mosaic.client.application

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.test.failureOf
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class MosaicApplicationAndroidTest : PlatformUiTest() {

    @Test
    fun theActivityIsHeldWhileTheAppIsShownAndReleasedWithIt() = composeTestCase {
        var shown by mutableStateOf(true)
        var activity: Activity? = null

        case("while it is shown") {
            whenever {
                setContent {
                    activity = LocalActivity.current
                    if (shown) PlatformWrapper("app") { Text("content") }
                }
                waitForIdle()
            }

            then {
                onNodeWithText("content").assertIsDisplayed()
                assertSame(assertNotNull(activity), ActivityHolder.getActivity())
            }
        }

        case("once it is gone") {
            val failure = whenever {
                shown = false
                waitForIdle()
                failureOf { ActivityHolder.getActivity() }
            }

            then { assertEquals("ActivityHolder: Activity not provided", failure?.message) }
        }
    }
}
