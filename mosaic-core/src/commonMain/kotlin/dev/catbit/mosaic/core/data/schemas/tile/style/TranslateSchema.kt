package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * How far the drawn tile is moved from its place, like `graphicsLayer.translationX` and `translationY`.
 *
 * Both values are in **dp**: [x] positive moves to the end and [y] positive moves down; both default to `0`. Only what
 * is drawn moves, so the space the tile takes in its parent and the position of its neighbors do not change, and a
 * click lands where the tile is drawn. This is not the gradient position [OffsetSchema].
 *
 * **DSL helper (mosaic-server):**
 * ```kotlin
 * style = { translate(x = 20, y = 10) }
 * ```
 */
@Immutable
@Serializable
data class TranslateSchema(
    @SerialName("x") val x: Int = 0,
    @SerialName("y") val y: Int = 0
)
