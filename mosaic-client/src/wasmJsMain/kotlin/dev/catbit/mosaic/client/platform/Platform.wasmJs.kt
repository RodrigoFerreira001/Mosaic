package dev.catbit.mosaic.client.platform

import kotlinx.browser.window
import kotlinx.datetime.UtcOffset

// kotlinx-datetime only knows the browser's zone as "SYSTEM".
@OptIn(ExperimentalWasmJsInterop::class)
private fun timeZoneName(): String = js("Intl.DateTimeFormat().resolvedOptions().timeZone")

@OptIn(ExperimentalWasmJsInterop::class)
private fun minutesBehindUtc(): Int = js("new Date().getTimezoneOffset()")

actual object Platform {
    actual val name: String = "WasmJs"
    actual val device: String = window.navigator.platform.takeIf { it.isNotEmpty() } ?: "Web"
    actual val osVersion: String = window.navigator.userAgent
    actual val extraInfo: Map<String, String> = emptyMap()
    actual val screenSize: String
        get() = "${window.screen.width}x${window.screen.height}"
    actual val screenDensity: String
        get() = window.devicePixelRatio.toString()
    actual val locale: String
        get() = window.navigator.language
    actual val timezone: String
        get() {
            val offset = UtcOffset(minutes = -minutesBehindUtc())
            return "$offset|${timeZoneName()}"
        }
    actual val darkMode: String
        get() = window.matchMedia("(prefers-color-scheme: dark)").matches.toString()
}