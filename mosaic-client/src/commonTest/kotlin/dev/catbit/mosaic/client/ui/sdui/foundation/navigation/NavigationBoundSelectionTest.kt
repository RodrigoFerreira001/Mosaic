package dev.catbit.mosaic.client.ui.sdui.foundation.navigation

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.material3.Text
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation3.runtime.NavBackStack
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import org.koin.compose.KoinIsolatedContext
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class NavigationBoundSelectionTest : PlatformUiTest() {

    private val items = listOf(
        NavigationBoundItem("home_item", "home", null),
        NavigationBoundItem("search_item", "search", null)
    )

    private val rootStack = NavBackStack<ScreenNavKey>().apply { add(ScreenNavKey("home")) }
    private val innerStack = NavBackStack<ScreenNavKey>().apply { add(ScreenNavKey("inner_a")) }
    private val holder = NavigatorsHolder().apply {
        registerNavigator("root", NavigationController(rootStack))
        registerNavigator("inner", NavigationController(innerStack))
    }

    private fun ComposeUiTest.show(items: List<NavigationBoundItem>) {
        val koin = koinApplication { modules(module { single { holder } }) }
        setContent {
            KoinIsolatedContext(koin) {
                Text("selected=" + resolveNavigationBoundSelection(items, "fallback"))
            }
        }
    }

    @Test
    fun `without bound items the schema selection is kept`() = composeTestCase {
        whenever { show(listOf(NavigationBoundItem("a", null, null))) }

        then { onNodeWithText("selected=fallback").assertExists() }
    }

    @Test
    fun `the item of the top screen is selected and follows navigation`() = composeTestCase {
        given {
            show(items)
            onNodeWithText("selected=home_item").assertExists()
        }

        whenever { runOnIdle { rootStack.add(ScreenNavKey("search")) } }

        then { onNodeWithText("selected=search_item").assertExists() }
    }

    @Test
    fun `a screen of no item keeps the last selected one`() = composeTestCase {
        given {
            show(items)
            runOnIdle { rootStack.add(ScreenNavKey("search")) }
            onNodeWithText("selected=search_item").assertExists()
        }

        whenever {
            runOnIdle { rootStack.add(ScreenNavKey("detail")) }
            waitForIdle()
        }

        then { onNodeWithText("selected=search_item").assertExists() }
    }

    @Test
    fun `a stack that already has a detail on top highlights the item below it`() = composeTestCase {
        whenever {
            rootStack.add(ScreenNavKey("search"))
            rootStack.add(ScreenNavKey("detail"))
            show(items)
        }

        then { onNodeWithText("selected=search_item").assertExists() }
    }

    @Test
    fun `a stack with no screen of any item keeps the schema selection`() = composeTestCase {
        whenever {
            rootStack.clear()
            rootStack.add(ScreenNavKey("elsewhere"))
            show(items)
        }

        then { onNodeWithText("selected=fallback").assertExists() }
    }

    @Test
    fun `an item bound to a nested navigator reads that navigator`() = composeTestCase {
        given {
            show(listOf(NavigationBoundItem("inner_a_item", "inner_a", "inner"), NavigationBoundItem("inner_item", "inner_b", "inner")))
            onNodeWithText("selected=inner_a_item").assertExists()
        }

        whenever { runOnIdle { innerStack.add(ScreenNavKey("inner_b")) } }

        then { onNodeWithText("selected=inner_item").assertExists() }
    }

    private fun ComposeUiTest.showLone(screenId: String?, navigatorId: String?, selected: Boolean) {
        val koin = koinApplication { modules(module { single { holder } }) }
        setContent {
            KoinIsolatedContext(koin) {
                Text("lone=" + resolveNavigationBoundSelected(screenId, navigatorId, selected))
            }
        }
    }

    @Test
    fun `a lone item without a screen keeps the schema flag`() = composeTestCase {
        whenever { showLone(screenId = null, navigatorId = null, selected = true) }

        then { onNodeWithText("lone=true").assertExists() }
    }

    @Test
    fun `a lone item is selected only while its screen is on top of the root`() = composeTestCase {
        given {
            showLone(screenId = "home", navigatorId = null, selected = false)
            onNodeWithText("lone=true").assertExists()
        }

        whenever { runOnIdle { rootStack.add(ScreenNavKey("detail")) } }

        then { onNodeWithText("lone=false").assertExists() }
    }

    @Test
    fun `a lone item of a named navigator follows that navigator`() = composeTestCase {
        given {
            showLone(screenId = "inner_b", navigatorId = "inner", selected = true)
            onNodeWithText("lone=false").assertExists()
        }

        whenever { runOnIdle { innerStack.add(ScreenNavKey("inner_b")) } }

        then { onNodeWithText("lone=true").assertExists() }
    }
}
