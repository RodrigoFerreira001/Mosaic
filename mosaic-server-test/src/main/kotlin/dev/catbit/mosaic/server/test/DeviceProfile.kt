package dev.catbit.mosaic.server.test

import androidx.window.core.layout.WindowSizeClass.Companion.HEIGHT_DP_EXPANDED_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.HEIGHT_DP_MEDIUM_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXTRA_LARGE_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_LARGE_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import java.time.ZoneId

/**
 * The simulated device a session runs the client on. Every field is applied to the running client:
 *
 * - [widthDp]/[heightDp] and [density] size the window the app draws in (screenshots have
 *   `widthDp * density` by `heightDp * density` pixels), and drive the window size class that
 *   `AdaptiveVisibility` reads.
 * - [fontScale] scales text (`LocalDensity.fontScale`).
 * - [darkMode] is what `isSystemInDarkTheme()` returns, so a `SYSTEM_DEFAULT` color mode resolves to
 *   the dark scheme.
 * - [locale] becomes the JVM default locale for the session (what Compose components format dates
 *   with) and the `x-mosaic-locale` header.
 * - [platformName], [deviceName] and [appVersion] are sent in the `x-mosaic-platform-name`,
 *   `x-mosaic-device` and `x-mosaic-app-version` headers; screen size, density and dark mode
 *   headers follow the fields above.
 * - [insets] become the app's window insets: [Insets.top] is the status bar, [Insets.bottom],
 *   [Insets.start] and [Insets.end] the navigation bar, all four the system bars (what a tile's
 *   `windowInsets` style reads). The IME, cutout and waterfall insets
 *   stay zero, and no `x-mosaic-*` header carries them. They turn with [rotated].
 * - [osVersion], [timezone] and [extraInfo] are sent in `x-mosaic-os-version`, `x-mosaic-timezone`
 *   (`"<offset>|<id>"`, the offset at the moment of the request, as the client writes it) and
 *   `x-mosaic-extra-info` (`"(key, value), (key, value)"`, as the client writes it). [timezone] also
 *   becomes the JVM default time zone for the session. Each one left `null` keeps what the JVM
 *   running the test reports.
 *
 * Start from [phone], [tablet] or [desktop] and override with `copy`.
 */
data class DeviceProfile(
    val widthDp: Int,
    val heightDp: Int,
    val density: Float,
    val fontScale: Float = 1f,
    val darkMode: Boolean = false,
    val locale: String = "en-US",
    val platformName: String,
    val deviceName: String,
    val appVersion: String? = null,
    val insets: Insets = Insets.None,
    val osVersion: String? = null,
    val timezone: String? = null,
    val extraInfo: Map<String, String>? = null
) {
    init {
        require(widthDp > 0 && heightDp > 0) { "The screen size must be positive" }
        timezone?.let { id -> require(runCatching { ZoneId.of(id) }.isSuccess) { "Unknown time zone id: $id" } }
        require(density > 0f) { "density must be positive" }
        require(fontScale > 0f) { "fontScale must be positive" }
    }

    /** Safe-area insets in dp. */
    data class Insets(val top: Int = 0, val bottom: Int = 0, val start: Int = 0, val end: Int = 0) {
        companion object {
            /** No insets on any side. */
            val None = Insets()
        }
    }

    /** Which side is longer; see [orientation]. A square screen is [PORTRAIT]. */
    enum class Orientation { PORTRAIT, LANDSCAPE }

    /** Window width class, from the `androidx.window` `WindowSizeClass` width bounds; see [widthClass]. */
    enum class WidthClass { COMPACT, MEDIUM, EXPANDED, LARGE, EXTRA_LARGE }

    /** Window height class, from the `androidx.window` `WindowSizeClass` height bounds; see [heightClass]. */
    enum class HeightClass { COMPACT, MEDIUM, EXPANDED }

    /** [Orientation.LANDSCAPE] when wider than tall. */
    val orientation: Orientation get() = if (widthDp > heightDp) Orientation.LANDSCAPE else Orientation.PORTRAIT

    /** Width class, with the same bounds `AdaptiveVisibility` uses (`androidx.window` `WindowSizeClass`). */
    val widthClass: WidthClass
        get() = when {
            widthDp >= WIDTH_DP_EXTRA_LARGE_LOWER_BOUND -> WidthClass.EXTRA_LARGE
            widthDp >= WIDTH_DP_LARGE_LOWER_BOUND -> WidthClass.LARGE
            widthDp >= WIDTH_DP_EXPANDED_LOWER_BOUND -> WidthClass.EXPANDED
            widthDp >= WIDTH_DP_MEDIUM_LOWER_BOUND -> WidthClass.MEDIUM
            else -> WidthClass.COMPACT
        }

    /** Height class, with the same bounds `AdaptiveVisibility` uses. */
    val heightClass: HeightClass
        get() = when {
            heightDp >= HEIGHT_DP_EXPANDED_LOWER_BOUND -> HeightClass.EXPANDED
            heightDp >= HEIGHT_DP_MEDIUM_LOWER_BOUND -> HeightClass.MEDIUM
            else -> HeightClass.COMPACT
        }

    /** Width in pixels: `widthDp * density`, rounded. */
    val widthPx: Int get() = Math.round(widthDp * density)

    /** Height in pixels: `heightDp * density`, rounded. */
    val heightPx: Int get() = Math.round(heightDp * density)

    /** The same device turned 90 degrees: width and height swap, insets turn with them. */
    fun rotated(): DeviceProfile = copy(
        widthDp = heightDp,
        heightDp = widthDp,
        insets = Insets(top = insets.start, bottom = insets.end, start = insets.bottom, end = insets.top)
    )

    companion object {
        /** 412 x 915 dp at density 2, Android, portrait (compact width). */
        fun phone() = DeviceProfile(
            widthDp = 412, heightDp = 915, density = 2f,
            platformName = "Android", deviceName = "Mosaic test phone",
            insets = Insets(top = 24, bottom = 48)
        )

        /** 1280 x 800 dp at density 2, Android, landscape (large width, medium height). */
        fun tablet() = DeviceProfile(
            widthDp = 1280, heightDp = 800, density = 2f,
            platformName = "Android", deviceName = "Mosaic test tablet",
            insets = Insets(top = 24, bottom = 48)
        )

        /** 1440 x 900 dp at density 1, JVM desktop (large width). */
        fun desktop() = DeviceProfile(
            widthDp = 1440, heightDp = 900, density = 1f,
            platformName = "Jvm", deviceName = "Mosaic test desktop"
        )
    }
}
