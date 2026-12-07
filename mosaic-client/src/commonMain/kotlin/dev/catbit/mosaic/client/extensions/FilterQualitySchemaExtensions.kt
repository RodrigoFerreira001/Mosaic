package dev.catbit.mosaic.client.extensions

import androidx.compose.ui.graphics.FilterQuality
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterQualitySchema

/** Maps each [FilterQualitySchema] to the Compose [FilterQuality] of the same name. */
fun FilterQualitySchema.toFilterQuality(): FilterQuality = when (this) {
    FilterQualitySchema.NONE -> FilterQuality.None
    FilterQualitySchema.LOW -> FilterQuality.Low
    FilterQualitySchema.MEDIUM -> FilterQuality.Medium
    FilterQualitySchema.HIGH -> FilterQuality.High
}
