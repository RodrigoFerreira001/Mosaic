package dev.catbit.mosaic.client.extensions

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.ColorFilter
import dev.catbit.mosaic.core.data.schemas.tile.style.BlendModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorFilterSchema
import androidx.compose.ui.graphics.ColorMatrix as ComposeColorMatrix

/** Maps each [BlendModeSchema] to the Compose [BlendMode] of the same name. */
fun BlendModeSchema.toBlendMode(): BlendMode = when (this) {
    BlendModeSchema.CLEAR -> BlendMode.Clear
    BlendModeSchema.SRC -> BlendMode.Src
    BlendModeSchema.DST -> BlendMode.Dst
    BlendModeSchema.SRC_OVER -> BlendMode.SrcOver
    BlendModeSchema.DST_OVER -> BlendMode.DstOver
    BlendModeSchema.SRC_IN -> BlendMode.SrcIn
    BlendModeSchema.DST_IN -> BlendMode.DstIn
    BlendModeSchema.SRC_OUT -> BlendMode.SrcOut
    BlendModeSchema.DST_OUT -> BlendMode.DstOut
    BlendModeSchema.SRC_ATOP -> BlendMode.SrcAtop
    BlendModeSchema.DST_ATOP -> BlendMode.DstAtop
    BlendModeSchema.XOR -> BlendMode.Xor
    BlendModeSchema.PLUS -> BlendMode.Plus
    BlendModeSchema.MODULATE -> BlendMode.Modulate
    BlendModeSchema.SCREEN -> BlendMode.Screen
    BlendModeSchema.OVERLAY -> BlendMode.Overlay
    BlendModeSchema.DARKEN -> BlendMode.Darken
    BlendModeSchema.LIGHTEN -> BlendMode.Lighten
    BlendModeSchema.COLOR_DODGE -> BlendMode.ColorDodge
    BlendModeSchema.COLOR_BURN -> BlendMode.ColorBurn
    BlendModeSchema.HARDLIGHT -> BlendMode.Hardlight
    BlendModeSchema.SOFTLIGHT -> BlendMode.Softlight
    BlendModeSchema.DIFFERENCE -> BlendMode.Difference
    BlendModeSchema.EXCLUSION -> BlendMode.Exclusion
    BlendModeSchema.MULTIPLY -> BlendMode.Multiply
    BlendModeSchema.HUE -> BlendMode.Hue
    BlendModeSchema.SATURATION -> BlendMode.Saturation
    BlendModeSchema.COLOR -> BlendMode.Color
    BlendModeSchema.LUMINOSITY -> BlendMode.Luminosity
}

/**
 * Converts this [ColorFilterSchema] into the Compose [ColorFilter]: [ColorFilterSchema.Tint] to
 * `ColorFilter.tint` (a `null` blend mode is `BlendMode.SrcIn`, the Compose default),
 * [ColorFilterSchema.ColorMatrix] to `ColorFilter.colorMatrix` and [ColorFilterSchema.Lighting] to
 * `ColorFilter.lighting`. `@Composable` because the colors resolve against the theme.
 */
@Composable
fun ColorFilterSchema.toColorFilter(): ColorFilter = when (this) {
    is ColorFilterSchema.Tint -> ColorFilter.tint(color.toComposeColor(), blendMode?.toBlendMode() ?: BlendMode.SrcIn)
    is ColorFilterSchema.ColorMatrix -> ColorFilter.colorMatrix(ComposeColorMatrix(values.toFloatArray()))
    is ColorFilterSchema.Lighting -> ColorFilter.lighting(multiply.toComposeColor(), add.toComposeColor())
}
