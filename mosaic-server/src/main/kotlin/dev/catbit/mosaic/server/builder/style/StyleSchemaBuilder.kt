package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.AspectRatioSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurEdgeTreatmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurRadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ScaleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShadowSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TranslateSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ClipSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MarginSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CornerPercentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.RadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.server.builder.GenericBuilder
import dev.catbit.mosaic.server.builder.GenericBuilderScope

/**
 * Receiver of every tile builder's `style = { }` lambda. Accumulates size, spacing, background,
 * border, clip, window-insets, alignment, match-parent-size, effect (`alpha`, `rotate`, `scale`, `translate`,
 * `shadow`, `blur`) and layout (`aspectRatio`, `zIndex`) settings and compiles them into a
 * [StyleSchema] via [buildStyle]. Every setter (`size`, `margin`, `padding`, `background`, `border`,
 * `clip`, `windowInsets`, `align`, `matchParentSize`, `alpha`, `rotate`, `scale`, `translate`, `shadow`, `blur`, `aspectRatio`,
 * `zIndex`) simply overwrites its own field — calling one twice keeps only the last value.
 */
class StyleSchemaBuilderScope : GenericBuilderScope<StyleSchema, GenericBuilder<StyleSchema>>() {

    private var size: SizeSchema = SizeSchema(
        width = SizeSchema.Behavior.Horizontal.Wrap,
        height = SizeSchema.Behavior.Vertical.Wrap
    )
    private var margin: MarginSchema? = null
    private var padding: PaddingSchema? = null
    private var background: BackgroundSchema? = null
    private var border: BorderSchema? = null
    private var clip: ClipSchema? = null
    private var windowInsetsSchema: WindowInsetsSchema? = null
    private var align: AlignmentSchema? = null
    private var matchParentSize: Boolean? = null
    private var alpha: Float? = null
    private var rotate: Float? = null
    private var scale: ScaleSchema? = null
    private var translate: TranslateSchema? = null
    private var shadow: ShadowSchema? = null
    private var aspectRatio: AspectRatioSchema? = null
    private var zIndex: Float? = null
    private var blur: BlurSchema? = null

    /**
     * Sets the tile's width/height behavior.
     *
     * @param width Horizontal sizing behavior, built with [fillHorizontally], [wrapHorizontally], [fixedHorizontally], [weightHorizontally], [spanHorizontally] or [flexHorizontally]. Defaults to fill.
     * @param height Vertical sizing behavior, built with [fillVertically], [wrapVertically], [fixedVertically], [weightVertically], [spanVertically] or [fillRowHeight]. Defaults to wrap.
     */
    fun size(
        width: SizeSchema.Behavior.Horizontal = fillHorizontally(),
        height: SizeSchema.Behavior.Vertical = wrapVertically()
    ) {
        size = SizeSchema(
            width = width,
            height = height
        )
    }

    /**
     * Sets external spacing (outside the tile's border) independently per edge, in dp.
     *
     * @param top Space above the tile, in dp. Defaults to 0.
     * @param end Space after the tile (mirrored under RTL), in dp. Defaults to 0.
     * @param bottom Space below the tile, in dp. Defaults to 0.
     * @param start Space before the tile (mirrored under RTL), in dp. Defaults to 0.
     */
    fun margin(
        top: Int = 0,
        end: Int = 0,
        bottom: Int = 0,
        start: Int = 0
    ) {
        margin = MarginSchema(
            top = top,
            end = end,
            bottom = bottom,
            start = start,
        )
    }

    /**
     * Sets external spacing (outside the tile's border), symmetric on each axis, in dp.
     *
     * @param horizontal Space before and after the tile, in dp. Defaults to 0.
     * @param vertical Space above and below the tile, in dp. Defaults to 0.
     */
    fun margin(
        horizontal: Int = 0,
        vertical: Int = 0
    ) {
        margin = MarginSchema(
            top = vertical,
            end = horizontal,
            bottom = vertical,
            start = horizontal,
        )
    }

    /**
     * Sets external spacing (outside the tile's border), symmetric horizontally but independent
     * top/bottom, in dp.
     *
     * @param horizontal Space before and after the tile, in dp. Defaults to 0.
     * @param top Space above the tile, in dp. Defaults to 0.
     * @param bottom Space below the tile, in dp. Defaults to 0.
     */
    fun margin(
        horizontal: Int = 0,
        top: Int = 0,
        bottom: Int = 0,
    ) {
        margin = MarginSchema(
            top = top,
            end = horizontal,
            bottom = bottom,
            start = horizontal,
        )
    }

    /**
     * Sets internal spacing (inside the tile's border, around its content) independently per
     * edge, in dp.
     *
     * @param top Space above the content, in dp. Defaults to 0.
     * @param end Space after the content (mirrored under RTL), in dp. Defaults to 0.
     * @param bottom Space below the content, in dp. Defaults to 0.
     * @param start Space before the content (mirrored under RTL), in dp. Defaults to 0.
     */
    fun padding(
        top: Int = 0,
        end: Int = 0,
        bottom: Int = 0,
        start: Int = 0
    ) {
        padding = PaddingSchema(
            top = top,
            end = end,
            bottom = bottom,
            start = start,
        )
    }

    /**
     * Sets internal spacing (inside the tile's border, around its content), symmetric on each
     * axis, in dp.
     *
     * @param horizontal Space before and after the content, in dp. Defaults to 0.
     * @param vertical Space above and below the content, in dp. Defaults to 0.
     */
    fun padding(
        horizontal: Int = 0,
        vertical: Int = 0
    ) {
        padding = PaddingSchema(
            top = vertical,
            end = horizontal,
            bottom = vertical,
            start = horizontal,
        )
    }

    /**
     * Sets internal spacing (inside the tile's border, around its content), symmetric
     * horizontally but independent top/bottom, in dp.
     *
     * @param horizontal Space before and after the content, in dp. Defaults to 0.
     * @param top Space above the content, in dp. Defaults to 0.
     * @param bottom Space below the content, in dp. Defaults to 0.
     */
    fun padding(
        horizontal: Int = 0,
        top: Int = 0,
        bottom: Int = 0,
    ) {
        padding = PaddingSchema(
            top = top,
            end = horizontal,
            bottom = bottom,
            start = horizontal,
        )
    }

    /**
     * Sets a solid-color background — shorthand for `background(solidColor(color, alpha))`.
     *
     * @param color Fill color of the background.
     * @param alpha Opacity applied on top of [color]'s own alpha, from 0f to 1f. Defaults to 1f.
     */
    fun background(
        color: ColorSchema,
        alpha: Float = 1f
    ) {
        background = BackgroundSchema.SolidColor(
            color = color,
            alpha = alpha
        )
    }

    /**
     * Sets the tile's background, built with [solidColor] or one of the gradient helpers
     * ([linearGradient], [horizontalGradient], [verticalGradient], [radialGradient],
     * [sweepGradient]).
     */
    fun background(
        background: BackgroundSchema
    ) {
        this.background = background
    }

    /**
     * Draws a border around the tile.
     *
     * @param color Color of the border stroke.
     * @param thickness Thickness of the border stroke, in dp.
     * @param radius Corner rounding applied to the border, built with [radius]. Defaults to none (square corners).
     */
    fun border(
        color: ColorSchema,
        thickness: Int,
        radius: RadiusSchema? = null
    ) {
        border = BorderSchema(
            color = color,
            thickness = thickness,
            radius = radius,
        )
    }

    /**
     * Clips the tile's content and background to [shape], built with [circleShape],
     * [rectangleShape], [roundedCornerShape], [cutCornerShape], [roundedCornerPercentShape],
     * [cutCornerPercentShape] or [themeShape].
     */
    fun clip(
        shape: ShapeSchema
    ) {
        clip = ClipSchema(
            shape = shape
        )
    }

    /**
     * Applies system window insets as extra padding on the tile, built with
     * [windowInsetsSystemBars], [windowInsetsCaptionBar], [windowInsetsStatusBar],
     * [windowInsetsNavigationBar], [windowInsetsIme], [windowInsetsDisplayCutout] or
     * [windowInsetsWaterfall].
     */
    fun windowInsets(
        windowInsets: WindowInsetsSchema
    ) {
        windowInsetsSchema = windowInsets
    }

    /**
     * Aligns the tile inside its direct parent, the Compose `Modifier.align`. The kind of [alignment]
     * says which parent it is for: [alignToTopEnd] and the other `alignTo…` helpers position the tile
     * inside a `Box`, [alignHorizontallyToEnd] and the other `alignHorizontallyTo…` helpers across a
     * `Column`, [alignVerticallyToBottom] and the other `alignVerticallyTo…` helpers across a `Row`.
     * A kind that does not fit the parent is ignored, as is an alignment in any other parent.
     */
    fun align(
        alignment: AlignmentSchema
    ) {
        align = alignment
    }

    /**
     * Makes the tile fill the `Box` it is in without enlarging it, the Compose `BoxScope.matchParentSize`:
     * the tile is sized after the box's other children, so it takes the box's size, for a scrim over an
     * image for example. It applies to both axes at once and replaces [size], and only inside a `Box`;
     * in any other parent the tile keeps the size [size] gives it.
     *
     * @param enabled `true` to match the parent's size. Defaults to `true`.
     */
    fun matchParentSize(
        enabled: Boolean = true
    ) {
        matchParentSize = enabled
    }

    /**
     * Fades the whole tile and its children, the Compose `Modifier.alpha`. It is separate from the `alpha` of a
     * [background], which only fades the fill; when both are set they multiply.
     *
     * @param alpha Opacity from `0` (invisible) to `1` (opaque); a value outside that range is limited to it.
     */
    fun alpha(
        alpha: Float
    ) {
        this.alpha = alpha
    }

    /**
     * Rotates the tile and its content around its center, the Compose `Modifier.rotate`. The space the tile takes in
     * its parent does not change.
     *
     * @param degrees Clockwise rotation in degrees.
     */
    fun rotate(
        degrees: Float
    ) {
        rotate = degrees
    }

    /**
     * Scales the tile and its content around its center, the Compose `Modifier.scale(scaleX, scaleY)`. The space the
     * tile takes in its parent does not change.
     *
     * @param x Horizontal factor; `1` keeps the size.
     * @param y Vertical factor. Defaults to `null`, which uses [x].
     */
    fun scale(
        x: Float,
        y: Float? = null
    ) {
        scale = ScaleSchema(x = x, y = y)
    }

    /**
     * Moves the drawn tile from its place, like `graphicsLayer.translationX` and `translationY`, without changing the
     * space it takes in its parent; a click lands where the tile is drawn.
     *
     * @param x Distance in dp to the end. Defaults to `0`.
     * @param y Distance in dp downward. Defaults to `0`.
     */
    fun translate(
        x: Int = 0,
        y: Int = 0
    ) {
        translate = TranslateSchema(x = x, y = y)
    }

    /**
     * Draws a shadow under the tile, the Compose `Modifier.shadow`, before the clip and the background so they stay
     * inside its shape.
     *
     * @param elevation Height of the shadow built with `elevation(...)`.
     * @param shape Outline of the shadow, any shape schema. Defaults to `null`, which follows the [clip] shape and is a rectangle without one.
     * @param clip Whether the content is cut to the shadow's shape. Defaults to `null`, which cuts when the elevation is above zero, as Compose does.
     * @param ambientColor Color of the ambient light source. Defaults to the platform color.
     * @param spotColor Color of the spot light source. Defaults to the platform color.
     */
    fun shadow(
        elevation: ElevationSchema,
        shape: ShapeSchema? = null,
        clip: Boolean? = null,
        ambientColor: ColorSchema? = null,
        spotColor: ColorSchema? = null
    ) {
        shadow = ShadowSchema(elevation = elevation, shape = shape, clip = clip, ambientColor = ambientColor, spotColor = spotColor)
    }

    /**
     * Blurs the content of the tile, the Compose `Modifier.blur`: its background, border, text, images and children. It
     * is a surface blur and does not blur what is behind the tile. It follows `alpha`, `rotate`, `scale` and
     * `translate` and comes before the shadow, clip and background, so those are blurred too; the opacity is the style's
     * `alpha`. On Android a uniform blur needs API 31 and a gradient needs API 33; below that the tile is drawn sharp.
     *
     * @param radius How strong the blur is, built with `uniformBlur(...)` or one of the `*BlurGradient(...)` helpers.
     * @param edgeTreatment What happens at the edges, built with `rectangleBlurEdge()`, `unboundedBlurEdge()` or `shapeBlurEdge(...)`. Defaults to `null`, the Compose default, the tile's rectangle.
     */
    fun blur(
        radius: BlurRadiusSchema,
        edgeTreatment: BlurEdgeTreatmentSchema? = null
    ) {
        blur = BlurSchema(radius = radius, edgeTreatment = edgeTreatment)
    }

    /**
     * Blurs the content of the tile by the same [radius] on both axes; the shorthand of `blur(uniformBlur(radius))`.
     *
     * @param radius Blur radius in dp.
     * @param edgeTreatment What happens at the edges. Defaults to `null`, the tile's rectangle.
     */
    fun blur(
        radius: Int,
        edgeTreatment: BlurEdgeTreatmentSchema? = null
    ) {
        blur(radius = uniformBlur(radius), edgeTreatment = edgeTreatment)
    }

    /**
     * Keeps the tile in a proportion, the Compose `Modifier.aspectRatio`, resolved after [size]: a tile that fills the
     * width and wraps the height gets its height from the ratio, and fixed width and height make [size] decide. A
     * [ratio] of zero or less is ignored, and it has no effect with [matchParentSize].
     *
     * @param ratio Width divided by height; `1f` is a square.
     * @param matchHeightConstraintsFirst Whether to match the height constraints before the width ones. Defaults to `null`, which is `false`.
     */
    fun aspectRatio(
        ratio: Float,
        matchHeightConstraintsFirst: Boolean? = null
    ) {
        aspectRatio = AspectRatioSchema(ratio = ratio, matchHeightConstraintsFirst = matchHeightConstraintsFirst)
    }

    /**
     * Sets the drawing order among the children of the same parent, the Compose `Modifier.zIndex`: a higher value is
     * drawn over a lower one, and an unset tile counts as `0`. It does not change layout.
     *
     * @param zIndex The order value.
     */
    fun zIndex(
        zIndex: Float
    ) {
        this.zIndex = zIndex
    }

    /** Fills the available width, optionally capped at [max] dp. */
    fun fillHorizontally(max: Int? = null) = SizeSchema.Behavior.Horizontal.Fill(max)

    /** Shrinks the width to wrap its content. */
    fun wrapHorizontally() = SizeSchema.Behavior.Horizontal.Wrap

    /** Fixes the width to exactly [value] dp. */
    fun fixedHorizontally(value: Int) = SizeSchema.Behavior.Horizontal.Fixed(value)

    /** Shares the parent's remaining width proportionally to [value], inside a `Row`/`FlowRow`. */
    fun weightHorizontally(value: Float) = SizeSchema.Behavior.Horizontal.Weight(value)

    /** Makes the cell occupy [value] column tracks (`gridItem(columnSpan = value)`), inside a `Grid`. */
    fun spanHorizontally(value: Int) = SizeSchema.Behavior.Horizontal.Span(value)

    /** Fills the available height, optionally capped at [max] dp. */
    fun fillVertically(max: Int? = null) = SizeSchema.Behavior.Vertical.Fill(max)

    /** Shrinks the height to wrap its content. */
    fun wrapVertically() = SizeSchema.Behavior.Vertical.Wrap

    /** Fixes the height to exactly [value] dp. */
    fun fixedVertically(value: Int) = SizeSchema.Behavior.Vertical.Fixed(value)

    /** Shares the parent's remaining height proportionally to [value], inside a `Column`. */
    fun weightVertically(value: Float) = SizeSchema.Behavior.Vertical.Weight(value)

    /** Makes the cell occupy [value] row tracks (`gridItem(rowSpan = value)`), inside a `Grid`. */
    fun spanVertically(value: Int) = SizeSchema.Behavior.Vertical.Span(value)

    /** Fills [fraction] (0f–1f) of the tallest sibling's height, inside a `Row`/`FlowRow`. */
    fun fillRowHeight(fraction: Float = 1f) = SizeSchema.Behavior.Vertical.FillRow(fraction)

    /**
     * CSS-flexbox-style horizontal sizing, for children of a `FlexBox`.
     *
     * @param grow How much this child grows relative to siblings to fill extra space. Defaults to none.
     * @param shrink How much this child shrinks relative to siblings when space is tight. Defaults to none.
     * @param basis Initial main-axis size before growing/shrinking, built with [flexBasisAuto], [flexBasisFixed] or [flexBasisFraction]. Defaults to none.
     * @param alignSelf Cross-axis alignment override for this child, built with [flexAlignSelfAuto], [flexAlignSelfStart], [flexAlignSelfCenter], [flexAlignSelfEnd], [flexAlignSelfStretch] or [flexAlignSelfBaseline]. Defaults to none (inherits the container's `alignItems`).
     * @param order Paint/layout order override relative to siblings. Defaults to none (declaration order).
     */
    fun flexHorizontally(
        grow: Float? = null,
        shrink: Float? = null,
        basis: SizeSchema.Behavior.Horizontal.Flex.FlexBasis? = null,
        alignSelf: SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf? = null,
        order: Int? = null
    ) = SizeSchema.Behavior.Horizontal.Flex(
        grow = grow,
        shrink = shrink,
        basis = basis,
        alignSelf = alignSelf,
        order = order
    )

    /** Flex basis derived automatically from the child's own content size. */
    fun flexBasisAuto() = SizeSchema.Behavior.Horizontal.Flex.FlexBasis.Auto

    /** Flex basis fixed to [value] dp before growing/shrinking is applied. */
    fun flexBasisFixed(value: Int) = SizeSchema.Behavior.Horizontal.Flex.FlexBasis.Fixed(value)

    /** Flex basis as a fraction (0f–1f) of the container's main-axis size. */
    fun flexBasisFraction(value: Float) = SizeSchema.Behavior.Horizontal.Flex.FlexBasis.Fraction(value)

    /** Cross-axis self-alignment inherited from the container's `alignItems`. */
    fun flexAlignSelfAuto() = SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Auto

    /** Aligns this child to the start of the cross axis, overriding the container's `alignItems`. */
    fun flexAlignSelfStart() = SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Start

    /** Aligns this child to the center of the cross axis, overriding the container's `alignItems`. */
    fun flexAlignSelfCenter() = SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Center

    /** Aligns this child to the end of the cross axis, overriding the container's `alignItems`. */
    fun flexAlignSelfEnd() = SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.End

    /** Stretches this child across the cross axis, overriding the container's `alignItems`. */
    fun flexAlignSelfStretch() = SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Stretch

    /** Aligns this child by its text baseline, overriding the container's `alignItems`. */
    fun flexAlignSelfBaseline() = SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Baseline

    /**
     * Corner radius, in dp, individually per corner — the value fed into [roundedCornerShape]
     * and [border].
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

    /** Insets for the status bar, navigation bar and cutouts combined. */
    fun windowInsetsSystemBars() = WindowInsetsSchema.SystemBars

    /** Insets for the app's caption bar (desktop/large-screen window chrome). */
    fun windowInsetsCaptionBar() = WindowInsetsSchema.CaptionBar

    /** Insets for the status bar only. */
    fun windowInsetsStatusBar() = WindowInsetsSchema.StatusBar

    /** Insets for the navigation bar only. */
    fun windowInsetsNavigationBar() = WindowInsetsSchema.NavigationBar

    /** Insets for the on-screen keyboard (IME), growing as it appears. */
    fun windowInsetsIme() = WindowInsetsSchema.Ime

    /** Insets for a display cutout (e.g. camera notch). */
    fun windowInsetsDisplayCutout() = WindowInsetsSchema.DisplayCutout

    /** Insets for a waterfall (curved-edge) display. */
    fun windowInsetsWaterfall() = WindowInsetsSchema.Waterfall

    /** Compiles all the settings accumulated on this scope into a [StyleSchema]. */
    fun buildStyle() = StyleSchema(
        size = size,
        margin = margin,
        padding = padding,
        background = background,
        border = border,
        clip = clip,
        windowInsets = windowInsetsSchema,
        align = align,
        matchParentSize = matchParentSize,
        alpha = alpha,
        rotate = rotate,
        scale = scale,
        translate = translate,
        shadow = shadow,
        aspectRatio = aspectRatio,
        zIndex = zIndex,
        blur = blur
    )
}
