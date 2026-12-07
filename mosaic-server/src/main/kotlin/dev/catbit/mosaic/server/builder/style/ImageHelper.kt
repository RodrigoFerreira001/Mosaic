package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlendModeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ColorFilterSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.FilterQualitySchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PainterSchema

/**
 * Builds a [ColorFilterSchema.Tint] (`ColorFilter.tint`): [color] composited over the image with [blendMode].
 *
 * @param color Tint color.
 * @param blendMode How the color is composited. Defaults to none, which is `SRC_IN` (the opaque pixels of the image take the color).
 */
fun tintColorFilter(
    color: ColorSchema,
    blendMode: BlendModeSchema? = null
) = ColorFilterSchema.Tint(color = color, blendMode = blendMode)

/**
 * Builds a [ColorFilterSchema.ColorMatrix] (`ColorFilter.colorMatrix`) from the twenty values of a 4×5 matrix in row-major order.
 *
 * @param values Exactly twenty values; any other count fails.
 */
fun colorMatrixFilter(values: List<Float>) = ColorFilterSchema.ColorMatrix(values = values)

/**
 * Builds a [ColorFilterSchema.Lighting] (`ColorFilter.lighting`): every pixel is multiplied by [multiply] and then [add] is added.
 *
 * @param multiply Color each pixel is multiplied by.
 * @param add Color added after the multiplication.
 */
fun lightingColorFilter(
    multiply: ColorSchema,
    add: ColorSchema
) = ColorFilterSchema.Lighting(multiply = multiply, add = add)

/** Resampling without smoothing (nearest neighbor). */
fun filterQualityNone() = FilterQualitySchema.NONE

/** Bilinear resampling, the default of the image loader. */
fun filterQualityLow() = FilterQualitySchema.LOW

/** Bilinear resampling with mipmaps. */
fun filterQualityMedium() = FilterQualitySchema.MEDIUM

/** Bicubic resampling, the highest quality. */
fun filterQualityHigh() = FilterQualitySchema.HIGH

/**
 * Builds a [PainterSchema.Resource]: a drawable of the client application looked up by [resourceName], the same lookup the `Image` tile does.
 */
fun resourcePainter(resourceName: String) = PainterSchema.Resource(resourceName = resourceName)

/**
 * Builds a [PainterSchema.Color]: a solid [color] filling the image area.
 */
fun colorPainter(color: ColorSchema) = PainterSchema.Color(color = color)

/** Blend mode `Clear`. */
fun blendModeClear() = BlendModeSchema.CLEAR

/** Blend mode `Src`. */
fun blendModeSrc() = BlendModeSchema.SRC

/** Blend mode `Dst`. */
fun blendModeDst() = BlendModeSchema.DST

/** Blend mode `SrcOver`. */
fun blendModeSrcOver() = BlendModeSchema.SRC_OVER

/** Blend mode `DstOver`. */
fun blendModeDstOver() = BlendModeSchema.DST_OVER

/** Blend mode `SrcIn`. */
fun blendModeSrcIn() = BlendModeSchema.SRC_IN

/** Blend mode `DstIn`. */
fun blendModeDstIn() = BlendModeSchema.DST_IN

/** Blend mode `SrcOut`. */
fun blendModeSrcOut() = BlendModeSchema.SRC_OUT

/** Blend mode `DstOut`. */
fun blendModeDstOut() = BlendModeSchema.DST_OUT

/** Blend mode `SrcAtop`. */
fun blendModeSrcAtop() = BlendModeSchema.SRC_ATOP

/** Blend mode `DstAtop`. */
fun blendModeDstAtop() = BlendModeSchema.DST_ATOP

/** Blend mode `Xor`. */
fun blendModeXor() = BlendModeSchema.XOR

/** Blend mode `Plus`. */
fun blendModePlus() = BlendModeSchema.PLUS

/** Blend mode `Modulate`. */
fun blendModeModulate() = BlendModeSchema.MODULATE

/** Blend mode `Screen`. */
fun blendModeScreen() = BlendModeSchema.SCREEN

/** Blend mode `Overlay`. */
fun blendModeOverlay() = BlendModeSchema.OVERLAY

/** Blend mode `Darken`. */
fun blendModeDarken() = BlendModeSchema.DARKEN

/** Blend mode `Lighten`. */
fun blendModeLighten() = BlendModeSchema.LIGHTEN

/** Blend mode `ColorDodge`. */
fun blendModeColorDodge() = BlendModeSchema.COLOR_DODGE

/** Blend mode `ColorBurn`. */
fun blendModeColorBurn() = BlendModeSchema.COLOR_BURN

/** Blend mode `Hardlight`. */
fun blendModeHardlight() = BlendModeSchema.HARDLIGHT

/** Blend mode `Softlight`. */
fun blendModeSoftlight() = BlendModeSchema.SOFTLIGHT

/** Blend mode `Difference`. */
fun blendModeDifference() = BlendModeSchema.DIFFERENCE

/** Blend mode `Exclusion`. */
fun blendModeExclusion() = BlendModeSchema.EXCLUSION

/** Blend mode `Multiply`. */
fun blendModeMultiply() = BlendModeSchema.MULTIPLY

/** Blend mode `Hue`. */
fun blendModeHue() = BlendModeSchema.HUE

/** Blend mode `Saturation`. */
fun blendModeSaturation() = BlendModeSchema.SATURATION

/** Blend mode `Color`. */
fun blendModeColor() = BlendModeSchema.COLOR

/** Blend mode `Luminosity`. */
fun blendModeLuminosity() = BlendModeSchema.LUMINOSITY
