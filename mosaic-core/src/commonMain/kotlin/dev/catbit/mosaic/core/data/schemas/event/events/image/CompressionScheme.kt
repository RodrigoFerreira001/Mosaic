package dev.catbit.mosaic.core.data.schemas.event.events.image

import androidx.compose.runtime.Immutable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * How an image is re-encoded to WebP. The result comes upright, with the EXIF orientation of the
 * original already applied, and without its metadata.
 */
@Immutable
@Serializable
sealed interface CompressionScheme {

    /** @property qualityPercent Encoder quality, from 0 (smallest) to 100 (best); values outside are clamped. */
    @Immutable
    @Serializable
    @SerialName("ByQuality")
    data class ByQuality(
        @SerialName("qualityPercent") val qualityPercent: Float
    ) : CompressionScheme

    /** @property targetSizeKb Size limit in KB (1024 bytes): the image comes in the best quality
     * found that fits in it, or in quality 0, above the limit, when none fits. */
    @Immutable
    @Serializable
    @SerialName("ByTargetSize")
    data class ByTargetSize(
        @SerialName("targetSizeKb") val targetSizeKb: Int
    ) : CompressionScheme
}
