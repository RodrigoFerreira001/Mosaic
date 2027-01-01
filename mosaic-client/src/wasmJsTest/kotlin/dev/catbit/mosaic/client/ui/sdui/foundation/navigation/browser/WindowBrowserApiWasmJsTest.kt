@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

import dev.catbit.mosaic.test.coroutineTestCase
import kotlinx.coroutines.async
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.Test

@JsFun("() => { window.history.replaceState(null, '', window.location.pathname + window.location.search); }")
private external fun clearTheAddress()

@JsFun("() => { window.history.replaceState({ other: 1 }, '', '#typed'); }")
private external fun typeAnAddress()

class WindowBrowserApiWasmJsTest {

    private val api = WindowBrowserApi()

    @AfterTest
    fun leaveTheAddressAsItWas() = clearTheAddress()

    @Test
    fun theWebHasABrowserHistory() = coroutineTestCase {
        val api = whenever { platformBrowserApi() }

        then { assertIs<WindowBrowserApi>(api) }
    }

    @Test
    fun anEntryShowsItsFragmentAndKeepsItsState() = coroutineTestCase {
        case("replaced") {
            whenever { api.replace("home", "one") }

            then { assertEquals("home" to "one", api.fragment to api.state) }
        }

        case("pushed") {
            whenever { api.push("tiles/a", "two") }

            then { assertEquals("tiles/a" to "two", api.fragment to api.state) }
        }
    }

    @Test
    fun aStateThatIsNotOfTheAppIsNone() = coroutineTestCase {
        whenever { typeAnAddress() }

        then {
            assertEquals("typed", api.fragment)
            assertNull(api.state)
        }
    }

    @Test
    fun goingBackShowsThePreviousEntryAndTellsTheChange() = coroutineTestCase {
        given {
            api.replace("home", "one")
            api.push("details", "two")
        }

        whenever {
            // The browser moves on its own event loop, which virtual time does not turn.
            withContext(Dispatchers.Default) {
                withTimeout(5_000) {
                    val change = async(start = CoroutineStart.UNDISPATCHED) { api.changes.first() }
                    api.go(-1)
                    change.await()
                }
            }
        }

        then { assertEquals("home" to "one", api.fragment to api.state) }
    }
}
