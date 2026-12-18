package dev.catbit.mosaic.client.data.data_sources.network.plugins

import dev.catbit.mosaic.client.platform.Platform
import io.ktor.client.plugins.api.createClientPlugin

/**
 * Configuration of [MosaicHeadersPlugin].
 *
 * @property appVersion version of the host app, as the app itself defines it (`"1.4.2"`, `"2026.12"`…).
 * `MosaicApplication` forwards its own `appVersion` parameter here. When `null` or blank, the
 * `x-mosaic-app-version` header is not sent at all.
 */
class MosaicHeadersConfig {
    var appVersion: String? = null
}

/**
 * Ktor client plugin that stamps every outgoing request with 9 `x-mosaic-*` headers describing the
 * current device/platform, read live from [Platform] on each request, plus a tenth,
 * `x-mosaic-app-version`, when the host app supplied one. Installed exactly once, on the
 * single `HttpClient` `MosaicModules.dataModule` builds for `MosaicNetworkImpl` — since every Mosaic
 * network operation (`SendNetworkRequest`, `UploadFile`, all 3 download events, `GetScreen`/
 * `RefreshScreen`, the initial-graph fetch, the cache-version check) goes through that one client,
 * every one of them carries these headers, unconditionally. There is no per-request opt-out and no
 * DSL flag to suppress it — a backend can always rely on these headers being present, on any request
 * a Mosaic client ever sends.
 *
 * Headers sent, each straight from the matching [Platform] property:
 * - `x-mosaic-platform-name` ← [Platform.name]
 * - `x-mosaic-device` ← [Platform.device]
 * - `x-mosaic-os-version` ← [Platform.osVersion]
 * - `x-mosaic-extra-info` ← [Platform.extraInfo], flattened to a single comma-separated
 *   `key=value` list via `Map.toString()`-style `joinToString()` — not JSON, not individually
 *   parseable back into typed key-value pairs without splitting the string yourself.
 * - `x-mosaic-screen-size` ← [Platform.screenSize]; `unknown` on a JVM without a display
 *   (`java.awt.headless=true`)
 * - `x-mosaic-screen-density` ← [Platform.screenDensity]; `unknown` on a JVM without a display
 * - `x-mosaic-locale` ← [Platform.locale]
 * - `x-mosaic-timezone` ← [Platform.timezone]
 * - `x-mosaic-dark-mode` ← [Platform.darkMode]
 * - `x-mosaic-app-version` ← [MosaicHeadersConfig.appVersion], the `appVersion` passed to
 *   `MosaicApplication`. Sent only when it is neither `null` nor blank; unlike the other 9, it is
 *   absent from the request when the app did not supply it.
 */
val MosaicHeadersPlugin = createClientPlugin("MosaicHeadersPlugin", ::MosaicHeadersConfig) {
    val appVersion = pluginConfig.appVersion?.takeIf { it.isNotBlank() }
    onRequest { request, _ ->
        with(request.headers) {
            append("x-mosaic-platform-name", Platform.name)
            append("x-mosaic-device", Platform.device)
            append("x-mosaic-os-version", Platform.osVersion)
            append(
                "x-mosaic-extra-info",
                Platform.extraInfo.map { it.key to it.value }.joinToString()
            )
            append("x-mosaic-screen-size", Platform.screenSize)
            append("x-mosaic-screen-density", Platform.screenDensity)
            append("x-mosaic-locale", Platform.locale)
            append("x-mosaic-timezone", Platform.timezone)
            append("x-mosaic-dark-mode", Platform.darkMode)
            appVersion?.let { append("x-mosaic-app-version", it) }
        }
    }
}