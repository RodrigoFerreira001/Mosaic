package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

/**
 * The resampling quality used when an image is drawn at a size other than its own, the Compose
 * `FilterQuality`: [NONE] (nearest neighbor), [LOW] (bilinear), [MEDIUM] (bilinear with mipmaps) and [HIGH]
 * (bicubic). `null` on a tile keeps the default of the image loader, [LOW].
 */
@Immutable
@Serializable
enum class FilterQualitySchema {
    NONE,
    LOW,
    MEDIUM,
    HIGH
}
