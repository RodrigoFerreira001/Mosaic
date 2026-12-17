package dev.catbit.mosaic.gradle.pwa

import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property

/**
 * Configuration of the `dev.catbit.mosaic.pwa` plugin, exposed as `mosaicPwa { }` in the build
 * script of a Mosaic web app.
 *
 * ```kotlin
 * mosaicPwa {
 *     enabled = providers.gradleProperty("mosaic.pwa").map(String::toBoolean).orElse(false)
 *     name = "My App"
 *     icon = file("pwa/icon.png")
 * }
 * ```
 *
 * Nothing is generated while [enabled] is `false`, the default: the Wasm distribution stays a plain
 * web app.
 *
 * @property enabled turns the distribution into a Progressive Web App when `true`.
 * @property name full name of the app, shown on the install prompt and the splash screen.
 * @property shortName name shown under the home screen icon. Defaults to [name].
 * @property description what the app is, shown by some install prompts. Optional.
 * @property themeColor color of the browser/OS chrome around the app, as `#RRGGBB` or `#RGB`.
 * @property backgroundColor color of the splash screen and of the margin around the maskable icon,
 * as `#RRGGBB` or `#RGB`.
 * @property display how the installed app is shown: `standalone`, `fullscreen`, `minimal-ui` or
 * `browser`.
 * @property icon square PNG, at least 512x512, the three installed icons are generated from. Required
 * when [enabled].
 * @property crossOriginIsolation when `true`, the generated service worker adds the
 * `Cross-Origin-Opener-Policy` and `Cross-Origin-Embedder-Policy` response headers, which
 * `SharedArrayBuffer` — and with it the OPFS SQLite driver of the Wasm target — needs on hosts that
 * cannot set them. It replaces the registration of `coi-serviceworker.js` in the `index.html`.
 * @property edgeToEdge when `true`, the `viewport` meta of the `index.html` gets `viewport-fit=cover`, which
 * lets the page extend under the system bars and the display cutout. Experimental: the page then has to
 * keep its own content clear of the bars with `env(safe-area-inset-*)`, and it is not confirmed that the
 * Compose Web target does that. Defaults to `false`.
 * @property distributionDirectory folder the Wasm distribution is written to, and the one that
 * gets turned into a PWA. Defaults to `build/dist/wasmJs/productionExecutable`.
 */
abstract class MosaicPwaExtension {
    abstract val enabled: Property<Boolean>
    abstract val name: Property<String>
    abstract val shortName: Property<String>
    abstract val description: Property<String>
    abstract val themeColor: Property<String>
    abstract val backgroundColor: Property<String>
    abstract val display: Property<String>
    abstract val icon: RegularFileProperty
    abstract val crossOriginIsolation: Property<Boolean>
    abstract val edgeToEdge: Property<Boolean>
    abstract val distributionDirectory: DirectoryProperty
}
