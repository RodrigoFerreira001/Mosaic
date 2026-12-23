package dev.catbit.mosaic.server.builder.event.builders.image

import dev.catbit.mosaic.core.data.schemas.event.events.image.CompressionScheme
import dev.catbit.mosaic.core.data.schemas.event.events.image.ImageResizeOptions

/** Re-encodes the image to WebP at [qualityPercent] (0-100). */
fun byQuality(qualityPercent: Float): CompressionScheme = CompressionScheme.ByQuality(qualityPercent)

/** Re-encodes the image to WebP, in the best quality found that fits in [targetSizeKb], or in quality 0 when none fits. */
fun byTargetSize(targetSizeKb: Int): CompressionScheme = CompressionScheme.ByTargetSize(targetSizeKb)

/**
 * Resize applied in the same pass as the compression. Only takes effect alongside a non-null
 * `compression`.
 *
 * @param maxLongEdgePx Limit, in pixels, for the image's longest edge. `null` keeps the original size. Defaults to 2560.
 * @param downscaleOnly Whether an image already within [maxLongEdgePx] keeps its size instead of being enlarged to reach it. Defaults to true.
 * @param maintainAspectRatio Whether the shortest edge follows the longest one. When false, [maxLongEdgePx] applies to each side on its own. Defaults to true.
 */
fun imageResizeOptions(
    maxLongEdgePx: Int? = 2560,
    downscaleOnly: Boolean = true,
    maintainAspectRatio: Boolean = true,
): ImageResizeOptions = ImageResizeOptions(
    maxLongEdgePx = maxLongEdgePx,
    downscaleOnly = downscaleOnly,
    maintainAspectRatio = maintainAspectRatio,
)
