package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * How a lazy grid divides its cross axis into cells, mirroring Compose's `GridCells` and `StaggeredGridCells`
 * (which share the same three forms).
 *
 * - [Fixed]: exactly [Fixed.count] cells of equal size.
 * - [Adaptive]: as many cells as fit, each at least [Adaptive.minSize] dp wide (tall for a horizontal grid).
 * - [FixedSize]: as many cells as fit, each exactly [FixedSize.size] dp.
 */
@Immutable
@Serializable
sealed interface GridCellsSchema {

    @Serializable
    @SerialName("fixed")
    data class Fixed(@SerialName("count") val count: Int) : GridCellsSchema

    @Serializable
    @SerialName("adaptive")
    data class Adaptive(@SerialName("minSize") val minSize: Int) : GridCellsSchema

    @Serializable
    @SerialName("fixedSize")
    data class FixedSize(@SerialName("size") val size: Int) : GridCellsSchema
}
