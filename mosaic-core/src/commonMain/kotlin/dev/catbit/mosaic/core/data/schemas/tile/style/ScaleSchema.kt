package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Scale factors of a tile, applied around its center like `Modifier.scale(scaleX, scaleY)`.
 *
 * [x] scales horizontally and [y] vertically; [y] left `null` equals [x], so `ScaleSchema(x = 2f)` doubles both axes.
 * A factor of `1` keeps the size, below `1` shrinks and above `1` grows. The space the tile takes in its parent
 * does not change.
 *
 * **DSL helper (mosaic-server):**
 * ```kotlin
 * style = { scale(x = 1.2f) }
 * style = { scale(x = 2f, y = 0.5f) }
 * ```
 */
@Immutable
@Serializable
data class ScaleSchema(
    @SerialName("x") val x: Float,
    @SerialName("y") val y: Float? = null
)
