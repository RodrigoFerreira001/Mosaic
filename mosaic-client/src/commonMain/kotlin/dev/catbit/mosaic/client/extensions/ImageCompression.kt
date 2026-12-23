package dev.catbit.mosaic.client.extensions

import androidx.compose.ui.unit.IntSize
import dev.catbit.mosaic.core.data.schemas.event.events.image.CompressionScheme
import dev.catbit.mosaic.core.data.schemas.event.events.image.ImageResizeOptions
import kotlinx.coroutines.yield
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** An image already upright and at its final size, ready to be encoded at any quality. */
internal interface EncodableImage : AutoCloseable {
    fun toWebP(quality: Int): ByteArray
}

/** Decodes [bytes], applies the EXIF orientation and scales the result to what [targetSize] answers for
 * the upright size. Throws when [bytes] is not an image the platform can decode. */
internal expect fun decodeImage(bytes: ByteArray, targetSize: (IntSize) -> IntSize): EncodableImage

/** Re-encodes [bytes] to WebP following [compression], with [resize] applied in the same pass. */
internal suspend fun compressImage(
    bytes: ByteArray,
    compression: CompressionScheme,
    resize: ImageResizeOptions
): ByteArray = decodeImage(bytes, resize::targetSize).use { image ->
    when (compression) {
        is CompressionScheme.ByQuality -> image.toWebP(compression.qualityPercent.roundToInt().coerceIn(0, 100))
        is CompressionScheme.ByTargetSize -> image.toWebPWithin(compression.targetSizeKb * 1024L)
    }
}

internal fun ImageResizeOptions.targetSize(size: IntSize): IntSize {
    val cap = maxLongEdgePx?.coerceAtLeast(1) ?: return size

    if (!maintainAspectRatio) {
        return if (downscaleOnly) IntSize(min(size.width, cap), min(size.height, cap)) else IntSize(cap, cap)
    }

    val longEdge = max(size.width, size.height)
    if (downscaleOnly && longEdge <= cap) return size

    val scale = cap.toDouble() / longEdge
    return IntSize(
        width = (size.width * scale).roundToInt().coerceAtLeast(1),
        height = (size.height * scale).roundToInt().coerceAtLeast(1)
    )
}

/** The best quality that fits in [targetBytes], or the lowest quality when none does. */
private suspend fun EncodableImage.toWebPWithin(targetBytes: Long): ByteArray {
    var best = toWebP(0)
    var low = 1
    var high = 100
    while (best.size <= targetBytes && low <= high) {
        yield()
        val quality = (low + high) / 2
        val candidate = toWebP(quality)
        if (candidate.size <= targetBytes) {
            best = candidate
            low = quality + 1
        } else {
            high = quality - 1
        }
    }
    return best
}
