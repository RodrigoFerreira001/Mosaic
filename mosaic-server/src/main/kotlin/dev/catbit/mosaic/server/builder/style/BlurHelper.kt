package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.tile.style.BlurEdgeTreatmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurRadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.OffsetSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema

/**
 * One stop of a progressive blur: the blur radius at a position along the gradient.
 *
 * @param fraction Position along the gradient, from `0f` to `1f`.
 * @param radius Blur radius at that position, in dp.
 */
fun blurStop(
    fraction: Float,
    radius: Int
) = BlurStopSchema(fraction = fraction, radius = radius)

/**
 * The same blur radius across the whole tile.
 *
 * @param radius Blur radius in dp; also the horizontal one when [radiusY] is set.
 * @param radiusY Vertical blur radius in dp, for a directional (motion) blur. Defaults to `null`, which blurs both axes by [radius].
 */
fun uniformBlur(
    radius: Int,
    radiusY: Int? = null
) = BlurRadiusSchema.Uniform(radius = radius, radiusY = radiusY)

/**
 * A progressive blur that varies from the top to the bottom, through 2 to 16 [stops].
 *
 * @param stops Radius at each position, `0f` at the top and `1f` at the bottom.
 */
fun verticalBlurGradient(
    stops: List<BlurStopSchema>
) = BlurRadiusSchema.VerticalGradient(stops = stops)

/**
 * A progressive blur that goes from [startRadius] at the top to [endRadius] at the bottom.
 *
 * @param startRadius Radius at the top, in dp.
 * @param endRadius Radius at the bottom, in dp.
 */
fun verticalBlurGradient(
    startRadius: Int,
    endRadius: Int
) = verticalBlurGradient(listOf(blurStop(0f, startRadius), blurStop(1f, endRadius)))

/**
 * A progressive blur that varies from the start to the end, through 2 to 16 [stops].
 *
 * @param stops Radius at each position, `0f` at the start and `1f` at the end.
 */
fun horizontalBlurGradient(
    stops: List<BlurStopSchema>
) = BlurRadiusSchema.HorizontalGradient(stops = stops)

/**
 * A progressive blur that goes from [startRadius] at the start to [endRadius] at the end.
 *
 * @param startRadius Radius at the start, in dp.
 * @param endRadius Radius at the end, in dp.
 */
fun horizontalBlurGradient(
    startRadius: Int,
    endRadius: Int
) = horizontalBlurGradient(listOf(blurStop(0f, startRadius), blurStop(1f, endRadius)))

/**
 * A progressive blur along a line, through 2 to 16 [stops].
 *
 * @param stops Radius at each position, `0f` at [start] and `1f` at [end].
 * @param start Where the line starts, in dp inside the tile. Defaults to the top-start corner.
 * @param end Where the line ends, in dp inside the tile. Defaults to `null`, the bottom-end corner.
 */
fun linearBlurGradient(
    stops: List<BlurStopSchema>,
    start: OffsetSchema = OffsetSchema.Zero,
    end: OffsetSchema? = null
) = BlurRadiusSchema.LinearGradient(stops = stops, start = start, end = end)

/**
 * A progressive blur along a line that goes from [startRadius] at [start] to [endRadius] at [end].
 *
 * @param startRadius Radius at [start], in dp.
 * @param endRadius Radius at [end], in dp.
 * @param start Where the line starts, in dp inside the tile. Defaults to the top-start corner.
 * @param end Where the line ends, in dp inside the tile. Defaults to `null`, the bottom-end corner.
 */
fun linearBlurGradient(
    startRadius: Int,
    endRadius: Int,
    start: OffsetSchema = OffsetSchema.Zero,
    end: OffsetSchema? = null
) = linearBlurGradient(listOf(blurStop(0f, startRadius), blurStop(1f, endRadius)), start, end)

/**
 * A progressive blur that spreads outward from a point, through 2 to 16 [stops].
 *
 * @param stops Radius at each position, `0f` at [center] and `1f` at [fallOffRadius].
 * @param center Focal point, in dp inside the tile. Defaults to `null`, the center of the tile.
 * @param fallOffRadius Distance in dp where the gradient ends. Defaults to `null`, half of the tile's larger side.
 */
fun radialBlurGradient(
    stops: List<BlurStopSchema>,
    center: OffsetSchema? = null,
    fallOffRadius: Int? = null
) = BlurRadiusSchema.RadialGradient(stops = stops, center = center, fallOffRadius = fallOffRadius)

/**
 * A progressive blur that spreads outward from a point, from [startRadius] at [center] to [endRadius] at [fallOffRadius].
 *
 * @param startRadius Radius at [center], in dp.
 * @param endRadius Radius at [fallOffRadius], in dp.
 * @param center Focal point, in dp inside the tile. Defaults to `null`, the center of the tile.
 * @param fallOffRadius Distance in dp where the gradient ends. Defaults to `null`, half of the tile's larger side.
 */
fun radialBlurGradient(
    startRadius: Int,
    endRadius: Int,
    center: OffsetSchema? = null,
    fallOffRadius: Int? = null
) = radialBlurGradient(listOf(blurStop(0f, startRadius), blurStop(1f, endRadius)), center, fallOffRadius)

/** Cuts the blurred result to the tile's rectangle and repeats the closest edge pixels. This is the default. */
fun rectangleBlurEdge() = BlurEdgeTreatmentSchema.Rectangle

/** Does not cut the blurred result, so the edges look fuzzy and bleed past the tile's bounds. */
fun unboundedBlurEdge() = BlurEdgeTreatmentSchema.Unbounded

/**
 * Cuts the blurred result to [shape] and repeats the closest edge pixels.
 *
 * @param shape Outline the result is cut to, any shape schema.
 */
fun shapeBlurEdge(
    shape: ShapeSchema
) = BlurEdgeTreatmentSchema.Shape(shape = shape)
