@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration

import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.Test

@JsFun("() => { Object.defineProperty(window, 'sessionStorage', { configurable: true, get: () => { throw new DOMException('denied', 'SecurityError'); } }); }")
private external fun denyStorage()

@JsFun("() => { const original = window.__mosaicStorage; Object.defineProperty(window, 'sessionStorage', { configurable: true, get: () => original }); }")
private external fun allowStorage()

@JsFun("() => { window.__mosaicStorage = window.__mosaicStorage ?? window.sessionStorage; }")
private external fun rememberStorage()

class SessionStorageNavigationStateStoreTest {

    private val store = SessionStorageNavigationStateStore("app")

    @AfterTest
    fun clear() = store.clear()

    @Test
    fun theTextOutlivesTheStoreAndIsOfTheAppAlone() = testCase {
        whenever { store.write("kept") }

        then {
            assertEquals("kept", SessionStorageNavigationStateStore("app").read())
            assertNull(SessionStorageNavigationStateStore("other").read())
        }
    }

    @Test
    fun aClearedStoreHasNothing() = testCase {
        given { store.write("kept") }

        whenever { store.clear() }

        then { assertNull(store.read()) }
    }

    @Test
    fun aBrowserThatDeniesStorageIsAnEmptyStore() = testCase {
        given { rememberStorage() }

        val (failure, text) = whenever {
            denyStorage()
            try {
                failureOf {
                    store.write("kept")
                    store.clear()
                } to store.read()
            } finally {
                allowStorage()
            }
        }

        then { assertEquals(null to null, failure to text) }
    }
}
