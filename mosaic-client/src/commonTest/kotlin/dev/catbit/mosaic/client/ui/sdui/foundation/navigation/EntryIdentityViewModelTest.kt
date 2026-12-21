package dev.catbit.mosaic.client.ui.sdui.foundation.navigation

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.material3.Text
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import kotlin.test.Test
import kotlin.test.assertNotSame
import kotlin.test.assertSame

@OptIn(ExperimentalTestApi::class)
class EntryIdentityViewModelTest : PlatformUiTest() {

    private class Holder : ViewModel()

    @Test
    fun `two equal entries of the same screen keep separate view models`() = runComposeUiTest {
        val backStack = NavBackStack<ScreenNavKey>()
        val data = ScreenNavKey.NavigationData(mapOf("id" to 1))
        backStack.add(ScreenNavKey("detail", data))
        val latest = mutableListOf<Holder>()

        setContent {
            NavDisplay(
                backStack = backStack,
                onBack = { backStack.removeLastOrNull() },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator()
                ),
                entryProvider = entryProvider {
                    entry<ScreenNavKey> {
                        val holder = viewModel { Holder() }
                        latest.add(holder)
                        Text(it.id)
                    }
                }
            )
        }
        waitForIdle()
        val first = latest.last()

        runOnIdle { backStack.add(ScreenNavKey("detail", data)) }
        waitForIdle()
        val second = latest.last()

        assertNotSame(first, second)

        runOnIdle { backStack.removeLast() }
        waitForIdle()

        assertSame(first, latest.last())
    }
}
