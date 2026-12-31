package dev.catbit.mosaic.client.ui.sdui.foundation.screen

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TestScreen
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.core.data.models.screen.ScreenModel
import kotlinx.collections.immutable.persistentListOf
import org.koin.compose.KoinIsolatedContext
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class MosaicScreenTest : PlatformUiTest() {

    @Test
    fun theScreenShowsItsStateAndFollowsItsChanges() = composeTestCase {
        val screen = given { TestScreen() }
        val navigationData = given { ScreenNavKey.NavigationData(null) }

        var parentPasses by mutableStateOf(0)

        given {
            setContent {
                KoinIsolatedContext(screen.application) {
                    Text("parent=$parentPasses")
                    MosaicScreen(
                        navigatorId = NavigatorsHolder.ROOT_NAVIGATOR_ID,
                        screenId = "home",
                        navigationData = navigationData,
                        parent = null,
                        stateHolder = screen.holder
                    )
                }
            }
            onNodeWithTag("initial").assertIsOff().performClick()
            onNodeWithTag("initial").assertIsOn()
            parentPasses++
            onNodeWithText("parent=1").assertExists()
            onNodeWithTag("initial").assertIsOn()
        }

        whenever {
            runOnIdle {
                screen.holder.setState(ScreenBehaviorsHolder.State.Success(ScreenModel(persistentListOf(checkbox("loaded")), null, null)))
            }
        }

        then {
            onNodeWithTag("loaded").assertExists()
            onNodeWithTag("initial").assertDoesNotExist()
        }
    }
}
