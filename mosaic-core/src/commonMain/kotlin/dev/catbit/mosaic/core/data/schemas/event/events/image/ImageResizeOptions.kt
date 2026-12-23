package dev.catbit.mosaic.core.data.schemas.event.events.image

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Resize applied to an image in the same pass as its compression. Only takes effect alongside a
 * non-null [CompressionScheme]. The size considered is the one the image is shown with, after its
 * EXIF orientation.
 *
 * @property maxLongEdgePx The limit, in pixels, for the image's longest edge. Null keeps the original size. A value
 * below 1 counts as 1.
 * @property downscaleOnly If true, an image already within [maxLongEdgePx] keeps its size. If false, it is enlarged
 * to reach it.
 * @property maintainAspectRatio If true, the shortest edge follows the longest one. If false, [maxLongEdgePx] applies
 * to each side on its own, which distorts the image; with [downscaleOnly] false the result is a square.
 */
@Immutable
@Serializable
data class ImageResizeOptions(
    @SerialName("maxLongEdgePx") val maxLongEdgePx: Int? = 2560,
    @SerialName("downscaleOnly") val downscaleOnly: Boolean = true,
    @SerialName("maintainAspectRatio") val maintainAspectRatio: Boolean = true
)
