package dev.catbit.mosaic.core.data.schemas.tile.style

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * How the ends of a progress indicator's stroke are drawn, Compose's `StrokeCap`: [BUTT] ends flat at the stroke's
 * end point, [ROUND] adds a semicircle past it and [SQUARE] adds a square past it.
 */
@Serializable
enum class StrokeCapSchema {
    @SerialName("butt") BUTT,
    @SerialName("round") ROUND,
    @SerialName("square") SQUARE
}
