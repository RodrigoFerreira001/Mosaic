@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.catbit.mosaic.client.platform

import dev.catbit.mosaic.test.testCase
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.Test

@JsFun("""() => {
    const define = (target, name, value) => Object.defineProperty(target, name, { configurable: true, get: () => value });
    define(window, 'screen', { width: 1200, height: 800 });
    define(window, 'devicePixelRatio', 1.5);
    define(navigator, 'language', 'pt-BR');
    window.__mosaicMatchMedia = window.matchMedia;
    window.matchMedia = (query) => ({ matches: query === '(prefers-color-scheme: dark)' });
}""")
private external fun replaceTheDevice()

@JsFun("""() => {
    delete navigator.language;
    window.matchMedia = window.__mosaicMatchMedia;
    Object.defineProperty(window, 'screen', { configurable: true, get: () => window.__mosaicScreen });
    Object.defineProperty(window, 'devicePixelRatio', { configurable: true, get: () => window.__mosaicRatio });
}""")
private external fun restoreTheDevice()

@JsFun("() => { window.__mosaicScreen = window.screen; window.__mosaicRatio = window.devicePixelRatio; }")
private external fun rememberTheDevice()

@JsFun("() => navigator.userAgent")
private external fun userAgent(): String

@JsFun("""() => {
    window.__mosaicZone = { format: Intl.DateTimeFormat, offset: Date.prototype.getTimezoneOffset };
    Intl.DateTimeFormat = () => ({ resolvedOptions: () => ({ timeZone: 'Asia/Kolkata' }) });
    Date.prototype.getTimezoneOffset = () => -330;
}""")
private external fun replaceTheZone()

@JsFun("() => { Intl.DateTimeFormat = window.__mosaicZone.format; Date.prototype.getTimezoneOffset = window.__mosaicZone.offset; }")
private external fun restoreTheZone()

class PlatformWasmJsTest {

    private var replaced = false

    private var zoneReplaced = false

    @AfterTest
    fun restore() {
        if (replaced) restoreTheDevice()
        if (zoneReplaced) restoreTheZone()
    }

    @Test
    fun theSystemIsTheBrowser() = testCase {
        val system = whenever { Platform.name to Platform.osVersion }

        then {
            assertEquals("WasmJs" to userAgent(), system)
            assertTrue(Platform.device.isNotEmpty())
            assertEquals(emptyMap(), Platform.extraInfo)
        }
    }

    @Test
    fun theScreenTheLanguageAndDarkModeAreReadEachTime() = testCase {
        given {
            rememberTheDevice()
            replaceTheDevice()
            replaced = true
        }

        val shown = whenever { listOf(Platform.screenSize, Platform.screenDensity, Platform.locale, Platform.darkMode) }

        then { assertEquals(listOf("1200x800", "1.5", "pt-BR", "true"), shown) }
    }

    @Test
    fun theTimezoneCarriesItsOffsetAndName() = testCase {
        given {
            replaceTheZone()
            zoneReplaced = true
        }

        val timezone = whenever { Platform.timezone }

        then { assertEquals("+05:30|Asia/Kolkata", timezone) }
    }
}
