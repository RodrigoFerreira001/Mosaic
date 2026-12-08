package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Proportion of a tile, like `Modifier.aspectRatio(ratio, matchHeightConstraintsFirst)`.
 *
 * [ratio] is the width divided by the height, so `1` is a square and `2` is twice as wide as tall. A [ratio] of
 * zero or less is ignored and the tile renders without the modifier. [matchHeightConstraintsFirst], when `true`, tries
 * to match the height constraints before the width ones; `null` is `false`. It is resolved after the style's `size`:
 * a tile that fills the width and wraps the height gets its height from the ratio, and when `size` makes both
 * dimensions fixed `size` decides. A tile with `matchParentSize` ignores it, and a parent with no bounded dimension
 * leaves the tile at its own size, as in Compose.
 *
 * **DSL helper (mosaic-server):**
 * ```kotlin
 * style = { aspectRatio(ratio = 16f / 9f) }
 * ```
 */
@Immutable
@Serializable
data class AspectRatioSchema(
    @SerialName("ratio") val ratio: Float,
    @SerialName("matchHeightConstraintsFirst") val matchHeightConstraintsFirst: Boolean? = null
)
