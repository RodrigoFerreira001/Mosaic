package dev.catbit.mosaic.client.data.data_sources.network.plugins

import dev.catbit.mosaic.client.platform.Platform
import io.ktor.client.HttpClient
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.util.AttributeKey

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
 * every one of them carries these headers, unconditionally. On the web, downloads and uploads are
 * sent with `XMLHttpRequest` to keep the browser's only thread free; they read the same headers
 * from the client through [mosaicHeaders]. There is no per-request opt-out and no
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
    val headers = { mosaicHeadersFor(appVersion) }
    client.attributes.put(MosaicHeadersKey, headers)
    onRequest { request, _ ->
        headers().forEach { (name, value) -> request.headers.append(name, value) }
    }
}

private val MosaicHeadersKey = AttributeKey<() -> Map<String, String>>("MosaicHeaders")

private fun mosaicHeadersFor(appVersion: String?): Map<String, String> = buildMap {
    put("x-mosaic-platform-name", Platform.name)
    put("x-mosaic-device", Platform.device)
    put("x-mosaic-os-version", Platform.osVersion)
    put("x-mosaic-extra-info", Platform.extraInfo.map { it.key to it.value }.joinToString())
    put("x-mosaic-screen-size", Platform.screenSize)
    put("x-mosaic-screen-density", Platform.screenDensity)
    put("x-mosaic-locale", Platform.locale)
    put("x-mosaic-timezone", Platform.timezone)
    put("x-mosaic-dark-mode", Platform.darkMode)
    appVersion?.let { put("x-mosaic-app-version", it) }
}

/**
 * The headers [MosaicHeadersPlugin] adds to a request of this client, read now, or none when the
 * plugin is not installed on it.
 */
internal fun HttpClient.mosaicHeaders(): Map<String, String> =
    attributes.getOrNull(MosaicHeadersKey)?.invoke().orEmpty()
