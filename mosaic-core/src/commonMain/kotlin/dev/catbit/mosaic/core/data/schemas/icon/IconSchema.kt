package dev.catbit.mosaic.core.data.schemas.icon

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents a Material Symbol icon rendered via the `MaterialSymbol` composable (from the
 * `dev.catbit:material-symbols` library).
 *
 * **Fields:**
 * - [name] — Material Symbol identifier string (e.g. `"home"`, `"visibility"`, `"add"`).
 *   Must match a symbol available in the bundled font.
 * - [color] — Optional tint applied to the icon. When `null`, inherits the local content color.
 * - [size] — Icon size in dp. Defaults to `24` when created via the `icon()` DSL helper.
 *   When `null` in JSON, the glyph is
 *   still drawn at 24, but its box is as tall as a line of text instead of square.
 * - [style] — Glyph style variant: [Style.OUTLINED] (default), [Style.ROUNDED], or [Style.SHARP].
 *
 * **DSL helpers (mosaic-server):**
 * ```kotlin
 * icon("home")                                                      // 24dp, outlined, no tint
 * icon("visibility", color = color(themeColorPrimary()), size = 20) // with overrides
 * icon("star", style = outlinedIcon())                              // explicit style
 * icon("star", style = roundedIcon())
 * icon("star", style = sharpIcon())
 * ```
 *
 * **Notes:** The `filled` parameter (bold/filled variant) is not part of this schema —
 * it is controlled per-call site in the client composable.
 */
@Immutable
@Serializable
data class IconSchema(
    @SerialName("name") val name: String,
    @SerialName("color") val color: ColorSchema ? = null,
    @SerialName("size") val size: Int ? = null,
    @SerialName("style") val style: Style = Style.OUTLINED
) {
    enum class Style {
        OUTLINED, ROUNDED, SHARP
    }
}