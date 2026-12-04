package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Per-corner size as a percentage of the shape's shorter side, used by
 * [ShapeSchema.RoundedCornerPercentRectangle] and [ShapeSchema.CutCornerPercentRectangle].
 *
 * Maps to the `topStartPercent`/`topEndPercent`/`bottomEndPercent`/`bottomStartPercent` parameters of
 * `RoundedCornerShape` and `CutCornerShape` in Compose. Each value is an integer percent in
 * `0..100`; a value outside the range is clamped when the shape is resolved (`50` on every corner
 * gives a pill whose ends are semicircles at any size).
 *
 * **DSL helper (mosaic-server):**
 * ```kotlin
 * cornerPercent(all = 50)                                                     // pill
 * cornerPercent(topStart = 25, topEnd = 25, bottomStart = 0, bottomEnd = 0)   // top-only
 * ```
 *
 * **Notes:** Corners are layout-direction-aware (`topStart`/`topEnd` flip in RTL layouts).
 */
@Immutable
@Serializable
data class CornerPercentSchema(
    @SerialName("topStart") val topStart: Int,
    @SerialName("topEnd") val topEnd: Int,
    @SerialName("bottomStart") val bottomStart: Int,
    @SerialName("bottomEnd") val bottomEnd: Int
)
