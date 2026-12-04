package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.tile.style.CornerPercentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema

/**
 * Top-level counterparts of [StyleSchemaBuilderScope]'s shape helpers, for use outside a
 * `style = { }` block (e.g. tile parameters that take a [ShapeSchema] directly, such as
 * `Tooltip`'s `shape`).
 */

/**
 * Corner radius, in dp, individually per corner — the value fed into [roundedCornerShape] and
 * `border(...)`.
 *
 * @param topStart Radius of the top-start corner, in dp. Defaults to 0.
 * @param topEnd Radius of the top-end corner, in dp. Defaults to 0.
 * @param bottomStart Radius of the bottom-start corner, in dp. Defaults to 0.
 * @param bottomEnd Radius of the bottom-end corner, in dp. Defaults to 0.
 */
fun radius(
    topStart: Int = 0,
    topEnd: Int = 0,
    bottomStart: Int = 0,
    bottomEnd: Int = 0
) = RadiusSchema(
    topStart = topStart,
    topEnd = topEnd,
    bottomStart = bottomStart,
    bottomEnd = bottomEnd
)

/** Fully circular/oval shape — the tile is clipped to an ellipse inscribed in its bounds. */
fun circleShape() = ShapeSchema.Circle

/** Plain rectangular shape — no corner rounding, no clipping applied. */
fun rectangleShape() = ShapeSchema.Rectangle

/** Rounded-rectangle shape with a fully custom [radius] per corner. */
fun roundedCornerShape(
    radius: RadiusSchema
) = ShapeSchema.RoundedCornerRectangle(radius)

/**
 * Rounded-rectangle shape with an independent radius per corner, in dp.
 *
 * @param topStart Radius of the top-start corner, in dp.
 * @param topEnd Radius of the top-end corner, in dp.
 * @param bottomStart Radius of the bottom-start corner, in dp.
 * @param bottomEnd Radius of the bottom-end corner, in dp.
 */
fun roundedCornerShape(
    topStart: Int,
    topEnd: Int,
    bottomStart: Int,
    bottomEnd: Int
) = ShapeSchema.RoundedCornerRectangle(
    RadiusSchema(
        topStart = topStart,
        topEnd = topEnd,
        bottomStart = bottomStart,
        bottomEnd = bottomEnd
    )
)

/** Rounded-rectangle shape with the same radius, in dp, applied to all four corners. */
fun roundedCornerShape(
    all: Int
) = ShapeSchema.RoundedCornerRectangle(
    RadiusSchema(
        topStart = all,
        topEnd = all,
        bottomStart = all,
        bottomEnd = all
    )
)

/** Cut-corner shape with a fully custom [radius] per corner, where each value is the size of the cut, in dp. */
fun cutCornerShape(
    radius: RadiusSchema
) = ShapeSchema.CutCornerRectangle(radius)

/**
 * Cut-corner shape with an independent cut size per corner, in dp.
 *
 * @param topStart Cut size of the top-start corner, in dp.
 * @param topEnd Cut size of the top-end corner, in dp.
 * @param bottomStart Cut size of the bottom-start corner, in dp.
 * @param bottomEnd Cut size of the bottom-end corner, in dp.
 */
fun cutCornerShape(
    topStart: Int,
    topEnd: Int,
    bottomStart: Int,
    bottomEnd: Int
) = ShapeSchema.CutCornerRectangle(
    RadiusSchema(
        topStart = topStart,
        topEnd = topEnd,
        bottomStart = bottomStart,
        bottomEnd = bottomEnd
    )
)

/** Cut-corner shape with the same cut size, in dp, on all four corners. */
fun cutCornerShape(
    all: Int
) = ShapeSchema.CutCornerRectangle(
    RadiusSchema(
        topStart = all,
        topEnd = all,
        bottomStart = all,
        bottomEnd = all
    )
)

/**
 * Per-corner size as a percent of the shape's shorter side — the value fed into
 * [roundedCornerPercentShape] and [cutCornerPercentShape]. Each value is clamped to `0..100` on the client.
 *
 * @param topStart Percent of the top-start corner. Defaults to 0.
 * @param topEnd Percent of the top-end corner. Defaults to 0.
 * @param bottomStart Percent of the bottom-start corner. Defaults to 0.
 * @param bottomEnd Percent of the bottom-end corner. Defaults to 0.
 */
fun cornerPercent(
    topStart: Int = 0,
    topEnd: Int = 0,
    bottomStart: Int = 0,
    bottomEnd: Int = 0
) = CornerPercentSchema(
    topStart = topStart,
    topEnd = topEnd,
    bottomStart = bottomStart,
    bottomEnd = bottomEnd
)

/** The same [all] percent on every corner — the value fed into [roundedCornerPercentShape] and [cutCornerPercentShape]. */
fun cornerPercent(
    all: Int
) = CornerPercentSchema(
    topStart = all,
    topEnd = all,
    bottomStart = all,
    bottomEnd = all
)

/** Rounded-rectangle shape with a fully custom [percent] per corner. */
fun roundedCornerPercentShape(
    percent: CornerPercentSchema
) = ShapeSchema.RoundedCornerPercentRectangle(percent)

/**
 * Rounded-rectangle shape with an independent percent per corner.
 *
 * @param topStart Percent of the top-start corner.
 * @param topEnd Percent of the top-end corner.
 * @param bottomStart Percent of the bottom-start corner.
 * @param bottomEnd Percent of the bottom-end corner.
 */
fun roundedCornerPercentShape(
    topStart: Int,
    topEnd: Int,
    bottomStart: Int,
    bottomEnd: Int
) = ShapeSchema.RoundedCornerPercentRectangle(
    CornerPercentSchema(topStart = topStart, topEnd = topEnd, bottomStart = bottomStart, bottomEnd = bottomEnd)
)

/** Rounded-rectangle shape with the same [all] percent on every corner (`50` gives a pill). */
fun roundedCornerPercentShape(
    all: Int
) = ShapeSchema.RoundedCornerPercentRectangle(
    CornerPercentSchema(topStart = all, topEnd = all, bottomStart = all, bottomEnd = all)
)

/** Cut-corner shape with a fully custom [percent] per corner. */
fun cutCornerPercentShape(
    percent: CornerPercentSchema
) = ShapeSchema.CutCornerPercentRectangle(percent)

/**
 * Cut-corner shape with an independent percent per corner.
 *
 * @param topStart Percent of the top-start corner.
 * @param topEnd Percent of the top-end corner.
 * @param bottomStart Percent of the bottom-start corner.
 * @param bottomEnd Percent of the bottom-end corner.
 */
fun cutCornerPercentShape(
    topStart: Int,
    topEnd: Int,
    bottomStart: Int,
    bottomEnd: Int
) = ShapeSchema.CutCornerPercentRectangle(
    CornerPercentSchema(topStart = topStart, topEnd = topEnd, bottomStart = bottomStart, bottomEnd = bottomEnd)
)

/** Cut-corner shape with the same [all] percent on every corner. */
fun cutCornerPercentShape(
    all: Int
) = ShapeSchema.CutCornerPercentRectangle(
    CornerPercentSchema(topStart = all, topEnd = all, bottomStart = all, bottomEnd = all)
)

/**
 * A theme-driven shape that resolves to [value] from `MaterialTheme.shapes` at render time — use with
 * one of the `themeShape*` tokens so the tile follows the host's theme shapes.
 */
fun themeShape(
    value: ShapeSchema.Theme.Shape
) = ShapeSchema.Theme(value)

/** Theme's extra small shape token. */
fun themeShapeExtraSmall() = ShapeSchema.Theme.Shape.EXTRA_SMALL

/** Theme's small shape token. */
fun themeShapeSmall() = ShapeSchema.Theme.Shape.SMALL

/** Theme's medium shape token. */
fun themeShapeMedium() = ShapeSchema.Theme.Shape.MEDIUM

/** Theme's large shape token. */
fun themeShapeLarge() = ShapeSchema.Theme.Shape.LARGE

/** Theme's large increased shape token (Material 3 Expressive, experimental). */
fun themeShapeLargeIncreased() = ShapeSchema.Theme.Shape.LARGE_INCREASED

/** Theme's extra large shape token. */
fun themeShapeExtraLarge() = ShapeSchema.Theme.Shape.EXTRA_LARGE

/** Theme's extra large increased shape token (Material 3 Expressive, experimental). */
fun themeShapeExtraLargeIncreased() = ShapeSchema.Theme.Shape.EXTRA_LARGE_INCREASED

/** Theme's extra extra large shape token (Material 3 Expressive, experimental). */
fun themeShapeExtraExtraLarge() = ShapeSchema.Theme.Shape.EXTRA_EXTRA_LARGE
