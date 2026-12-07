package dev.catbit.mosaic.core.data.schemas.tile.style

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

/**
 * How a source color is composited over the destination, one constant per Compose `BlendMode` under the
 * same name in upper snake case. Used by [ColorFilterSchema.Tint]; `null` there is [SRC_IN], the default of
 * `ColorFilter.tint`, which draws the tint where the image is opaque.
 */
@Immutable
@Serializable
enum class BlendModeSchema {
    CLEAR,
    SRC,
    DST,
    SRC_OVER,
    DST_OVER,
    SRC_IN,
    DST_IN,
    SRC_OUT,
    DST_OUT,
    SRC_ATOP,
    DST_ATOP,
    XOR,
    PLUS,
    MODULATE,
    SCREEN,
    OVERLAY,
    DARKEN,
    LIGHTEN,
    COLOR_DODGE,
    COLOR_BURN,
    HARDLIGHT,
    SOFTLIGHT,
    DIFFERENCE,
    EXCLUSION,
    MULTIPLY,
    HUE,
    SATURATION,
    COLOR,
    LUMINOSITY
}
