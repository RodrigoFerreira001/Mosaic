package dev.catbit.mosaic.sample.server.endpoints.screen.screens.style

import dev.catbit.mosaic.core.data.schemas.tile.style.TileModeSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorOnErrorContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimary
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSurface
import dev.catbit.mosaic.server.builder.color.themeColorOutline
import dev.catbit.mosaic.server.builder.color.themeColorOutlineVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondary
import dev.catbit.mosaic.server.builder.color.themeColorSurface
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHigh
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.cornerPercent
import dev.catbit.mosaic.server.builder.style.cutCornerPercentShape
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.elevationLevel1
import dev.catbit.mosaic.server.builder.style.elevationLevel3
import dev.catbit.mosaic.server.builder.style.elevationLevel5
import dev.catbit.mosaic.server.builder.style.horizontalGradient
import dev.catbit.mosaic.server.builder.style.linearGradient
import dev.catbit.mosaic.server.builder.style.offset
import dev.catbit.mosaic.server.builder.style.radialGradient
import dev.catbit.mosaic.server.builder.style.radius
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.style.roundedCornerPercentShape
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.style.solidColor
import dev.catbit.mosaic.server.builder.style.sweepGradient
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeExtraExtraLarge
import dev.catbit.mosaic.server.builder.style.themeShapeExtraLarge
import dev.catbit.mosaic.server.builder.style.themeShapeExtraLargeIncreased
import dev.catbit.mosaic.server.builder.style.themeShapeExtraSmall
import dev.catbit.mosaic.server.builder.style.themeShapeLarge
import dev.catbit.mosaic.server.builder.style.themeShapeLargeIncreased
import dev.catbit.mosaic.server.builder.style.themeShapeMedium
import dev.catbit.mosaic.server.builder.style.themeShapeSmall
import dev.catbit.mosaic.server.builder.style.verticalGradient
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Card
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlexBox
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexWrap
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyLabelLarge

const val STYLE_APPEARANCE_GROUP = "Appearance"
const val STYLE_APPEARANCE_ICON = "palette"

private fun dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope.Swatch(
    label: String,
    height: Int = 80,
    labelColor: dev.catbit.mosaic.core.data.schemas.color.ColorSchema.Theme.Color = themeColorOnSurface(),
    fill: StyleSchemaBuilderScope.() -> Unit,
) {
    Box(
        alignment = alignToCenter(),
        style = {
            size(width = weightHorizontally(1f), height = fixedVertically(height))
            clip(themeShape(themeShapeMedium()))
            fill()
        }
    ) {
        SimpleText(text = label, typography = typographyLabelLarge(), color = color(labelColor))
    }
}

val backgroundPage = stylePage(
    id = "style_background",
    group = STYLE_APPEARANCE_GROUP,
    icon = STYLE_APPEARANCE_ICON,
    title = "Background and gradients",
    summary = "The fill behind a tile: a solid color or one of four gradients, each with its own geometry, stops and repeat mode.",
    sections = listOf(
        section(
            "What it is",
            "background fills the tile, after the clip, so the fill follows the clipped shape. It takes either a color, with an alpha, or a gradient built by one of five helpers. A second call replaces the first: a tile has one background.",
            "Colors are always schema colors, mostly theme roles such as themeColorPrimaryContainer(), so a gradient made of roles follows the light and dark theme and a dynamic theme without changes. Gradients take either a list of colors, spread evenly, or explicit stops in the form 0f to color(...), where each stop is a position from 0 to 1 along the gradient.",
            "All geometry is in dp, and every end that is left null means the far edge of the tile, so the same gradient adapts to any size. Two alphas exist: the one in the helper fades only the fill; the style's alpha fades the whole tile. When both are set they multiply."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "DSL" to 250, "Parameters" to 220, "What it does" to 250,
                rows = listOf(
                    listOf("background(color, alpha)\nbackground(solidColor(color, alpha))", "color: ColorSchema\nalpha: Float = 1f", "A solid fill. alpha multiplies the color's own alpha: a role at 0.12 is the usual hover or pressed tint."),
                    listOf("linearGradient(stops | colors, start, end, tileMode, alpha)", "start: offset(x, y) = (0, 0)\nend: offset? = null, the far corner\ntileMode = CLAMP\nalpha = 1f", "Along any line from start to end, diagonal included. The only gradient with a free direction."),
                    listOf("horizontalGradient(stops | colors, startX, endX, tileMode, alpha)", "startX: Int = 0, in dp\nendX: Int? = null, the right edge", "Left to right. Shorter than linearGradient when the line is horizontal."),
                    listOf("verticalGradient(stops | colors, startY, endY, tileMode, alpha)", "startY: Int = 0, in dp\nendY: Int? = null, the bottom edge", "Top to bottom: scrims over images, headers that fade into the page."),
                    listOf("radialGradient(stops | colors, center, radius, tileMode, alpha)", "center: offset? = null, the tile's center\nradius: Int? = null, the largest that fits", "Radiates from a point: spotlights, glows and soft vignettes."),
                    listOf("sweepGradient(stops | colors, center, alpha)", "center: offset? = null, the tile's center", "Rotates around a point, like a color wheel or a progress ring. Has no tileMode: it always closes the circle."),
                    listOf("offset(x, y)", "x, y: Int? = null, in dp", "A point inside the tile, for start, end and center."),
                )
            )
        ),
        DocPageSection(
            title = "Tile modes",
            paragraphs = listOf("tileMode decides what a linear, horizontal, vertical or radial gradient does past the point where it ends, when that point is before the tile's edge. It only matters when you set endX, endY, end or radius."),
            table = table(
                "Value" to 140, "Past the end of the gradient" to 300, "Typical use" to 260,
                rows = listOf(
                    listOf("CLAMP (default)", "The last color keeps going to the edge.", "A scrim that reaches full strength and holds."),
                    listOf("REPEATED", "The gradient starts over from the first color, with a hard edge.", "Stripes and sawtooth patterns."),
                    listOf("MIRROR", "The gradient runs backwards, then forwards again, without a hard edge.", "Smooth repeating bands and shimmer."),
                    listOf("DECAL", "Nothing is drawn: the area past the end is transparent.", "A glow that must stop at a radius over another fill."),
                )
            )
        ),
        DocPageSection(
            title = "Backgrounds on real tiles",
            variants = listOf(
                variant(
                    "Solid colors and alpha",
                    "A theme role, the same role at 12% and at 38%. The alpha only fades the fill: the label keeps full strength. Use it for hover and selected states that tint the surface without hiding it.",
                    """
                    background(color(themeColorPrimaryContainer()))
                    background(color(themeColorPrimary()), alpha = 0.12f)
                    background(solidColor(color(themeColorPrimary()), alpha = 0.38f))
                    """
                ) {
                    DemoLine {
                        Swatch("role") { background(color(themeColorPrimaryContainer())) }
                        Swatch("alpha 0.12") { background(color(themeColorPrimary()), alpha = 0.12f) }
                        Swatch("alpha 0.38") { background(solidColor(color(themeColorPrimary()), alpha = 0.38f)) }
                    }
                },
                variant(
                    "Linear: any direction",
                    "From the top-start corner to the bottom-end corner, the default line when only the colors are given. Move start and end to change the angle: the second tile runs along a short diagonal.",
                    """
                    linearGradient(listOf(color(themeColorPrimary()), color(themeColorTertiary())))
                    linearGradient(
                        listOf(color(themeColorPrimary()), color(themeColorTertiary())),
                        start = offset(0, 0),
                        end = offset(120, 40)
                    )
                    """
                ) {
                    DemoLine {
                        Swatch("default line", labelColor = themeColorOnPrimary()) { background(linearGradient(listOf(color(themeColorPrimary()), color(themeColorTertiary())))) }
                        Swatch("start, end", labelColor = themeColorOnPrimary()) { background(linearGradient(listOf(color(themeColorPrimary()), color(themeColorTertiary())), start = offset(0, 0), end = offset(120, 40))) }
                    }
                },
                variant(
                    "Horizontal and vertical, with stops",
                    "Explicit stops place each color: here primary holds until 30%, then blends to tertiary. A vertical gradient from transparent to the scrim color is the standard way to make white text readable over a photo.",
                    """
                    horizontalGradient(0f to color(themeColorPrimary()), 0.3f to color(themeColorPrimary()), 1f to color(themeColorTertiary()))
                    verticalGradient(0f to color(themeColorScrim(), alpha = 0f), 1f to color(themeColorScrim()))
                    """
                ) {
                    DemoLine {
                        Swatch("horizontal, stops", labelColor = themeColorOnPrimary()) { background(horizontalGradient(0f to color(themeColorPrimary()), 0.3f to color(themeColorPrimary()), 1f to color(themeColorTertiary()))) }
                        Swatch("vertical", labelColor = themeColorOnPrimary()) { background(verticalGradient(listOf(color(themeColorPrimaryContainer()), color(themeColorTertiary())))) }
                    }
                },
                variant(
                    "Radial: a glow",
                    "Radiates from the center by default and from any point with center. radius caps how far the gradient reaches; past it, tileMode decides. The second tile moves the center to a corner and shortens the radius.",
                    """
                    radialGradient(listOf(color(themeColorOnPrimary()), color(themeColorPrimary())))
                    radialGradient(
                        listOf(color(themeColorTertiary()), color(themeColorPrimary())),
                        center = offset(0, 0),
                        radius = 140
                    )
                    """
                ) {
                    DemoLine {
                        Swatch("center") { background(radialGradient(listOf(color(themeColorTertiaryContainer()), color(themeColorPrimary())))) }
                        Swatch("center, radius", labelColor = themeColorOnPrimary()) { background(radialGradient(listOf(color(themeColorTertiary()), color(themeColorPrimary())), center = offset(0, 0), radius = 140)) }
                    }
                },
                variant(
                    "Sweep: around a point",
                    "The colors run around the center like the hands of a clock, starting to the right. Close the loop by ending on the first color, or the seam shows.",
                    """
                    sweepGradient(
                        0f to color(themeColorPrimary()),
                        0.5f to color(themeColorTertiary()),
                        1f to color(themeColorPrimary())
                    )
                    """
                ) {
                    DemoLine {
                        Swatch("sweep", height = 110, labelColor = themeColorOnPrimary()) { background(sweepGradient(0f to color(themeColorPrimary()), 0.5f to color(themeColorTertiary()), 1f to color(themeColorPrimary()))) }
                        Swatch("open seam", height = 110, labelColor = themeColorOnPrimary()) { background(sweepGradient(listOf(color(themeColorPrimary()), color(themeColorTertiary())))) }
                    }
                },
                variant(
                    "Tile modes, with a short gradient",
                    "The gradient ends after 40 dp on tiles that are much wider. CLAMP holds the last color, REPEATED starts over with a hard edge, MIRROR bounces, DECAL leaves the rest empty.",
                    """
                    horizontalGradient(
                        listOf(color(themeColorPrimary()), color(themeColorTertiary())),
                        endX = 40,
                        tileMode = TileModeSchema.MIRROR
                    )
                    """
                ) {
                    DemoLine {
                        listOf(TileModeSchema.CLAMP, TileModeSchema.REPEATED, TileModeSchema.MIRROR, TileModeSchema.DECAL).forEach { mode ->
                            Swatch(mode.name.lowercase(), labelColor = themeColorOnPrimary()) { background(horizontalGradient(listOf(color(themeColorPrimary()), color(themeColorTertiary())), endX = 40, tileMode = mode)) }
                        }
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.TIP to "Build gradients from theme roles, never from fixed colors: the same gradient then works in light, dark and dynamic themes.",
                ShowroomCalloutKind.WARNING to "Text over a gradient needs a check at both ends. Contrast that is fine over the first color can fail over the last.",
                ShowroomCalloutKind.INFO to "The fill follows the clip, so a gradient with clip(circleShape()) is a gradient circle. The border is drawn over the fill, after it."
            )
        ),
    )
)

val shapePage = stylePage(
    id = "style_shape",
    group = STYLE_APPEARANCE_GROUP,
    icon = STYLE_APPEARANCE_ICON,
    title = "Shapes and clip",
    summary = "Cuts the tile, its background and its children to a shape: circles, rounded or cut corners, or the theme's own scale.",
    sections = listOf(
        section(
            "What it is",
            "clip(shape) cuts everything the tile draws to a shape: children, background and anything that overflows. The same shape schemas feed the border, the shadow and the blur edge, and they are what the tiles that take a shape parameter accept: Card, Button, Tooltip and others.",
            "Shapes come in three families. Absolute shapes use dp: roundedCornerShape and cutCornerShape. Relative shapes use a percent of the shorter side, so they keep their form at any size: roundedCornerPercentShape and cutCornerPercentShape, where 50 is a pill. Theme shapes name a token, such as themeShapeMedium(), that the client resolves from the app theme, so a theme change reshapes every tile that uses it.",
            "clip is step 10 of the order: after the shadow, so the shadow is not cut, and before the background and the border, so both follow the shape."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "DSL" to 250, "Parameters" to 220, "What it does" to 250,
                rows = listOf(
                    listOf("clip(shape)", "shape: ShapeSchema", "Cuts the tile to the shape. Calling it twice keeps the last."),
                    listOf("circleShape()", "none", "The ellipse inscribed in the tile: a circle when the tile is square, an oval when it is not."),
                    listOf("rectangleShape()", "none", "No rounding. Resets a shape that a tile or a theme had set."),
                    listOf("roundedCornerShape(all)\nroundedCornerShape(topStart, topEnd, bottomStart, bottomEnd)\nroundedCornerShape(radius(...))", "radii in dp", "Rounded corners in dp: one radius for all, or one per corner. Corners are start and end, so they mirror under right-to-left."),
                    listOf("cutCornerShape(all | per corner | radius(...))", "cut sizes in dp", "Diagonal cuts instead of curves. The number is the size of the cut."),
                    listOf("roundedCornerPercentShape(all | per corner | cornerPercent(...))", "percent of the shorter side, 0 to 100", "Rounded corners that scale with the tile. 50 is a pill on a wide tile and a circle on a square one."),
                    listOf("cutCornerPercentShape(all | per corner | cornerPercent(...))", "percent of the shorter side, 0 to 100", "Cut corners that scale with the tile."),
                    listOf("themeShape(token)", "themeShapeExtraSmall, Small, Medium, Large, LargeIncreased, ExtraLarge, ExtraLargeIncreased, ExtraExtraLarge", "The shape the app theme defines for that token. Increased and ExtraExtraLarge are the Material 3 Expressive additions."),
                    listOf("radius(topStart, topEnd, bottomStart, bottomEnd)\ncornerPercent(...)", "Int = 0 each", "The values the shapes above take, when you want to build them apart from the shape."),
                )
            )
        ),
        DocPageSection(
            title = "Shapes on real tiles",
            variants = listOf(
                variant(
                    "Circle, rounded, cut and pill on the same square",
                    "Four 1:1 tiles with the same fill. The circle is inscribed, the rounded one has 16 dp corners, the cut one chops 12 dp diagonally and the pill is 50 percent.",
                    """
                    clip(circleShape())
                    clip(roundedCornerShape(all = 16))
                    clip(cutCornerShape(all = 12))
                    clip(roundedCornerPercentShape(all = 50))
                    """
                ) {
                    DemoLine {
                        listOf("circle" to circleShape(), "rounded 16" to roundedCornerShape(all = 16), "cut 12" to cutCornerShape(all = 12), "pill" to roundedCornerPercentShape(all = 50)).forEach { (label, shape) ->
                            DemoBlock(label, style = { size(width = weightHorizontally(1f), height = wrapVertically()); aspectRatio(1f); clip(shape) })
                        }
                    }
                },
                variant(
                    "Each corner on its own",
                    "A card that comes out of the bottom of the screen: only the top corners are rounded. Corners are named start and end, so the same style mirrors itself for right-to-left languages.",
                    """
                    clip(roundedCornerShape(topStart = 28, topEnd = 28, bottomStart = 0, bottomEnd = 0))
                    """
                ) {
                    DemoBlock("top corners only", style = { size(width = fillHorizontally(), height = fixedVertically(72)); clip(roundedCornerShape(topStart = 28, topEnd = 28, bottomStart = 0, bottomEnd = 0)) })
                },
                variant(
                    "Percent: the same form at any size",
                    "The same roundedCornerPercentShape(all = 50) on a small and a wide tile. Both are pills, because the radius is half of the shorter side. A fixed 24 dp radius would only be a pill at one size.",
                    """
                    clip(roundedCornerPercentShape(all = 50))
                    clip(roundedCornerPercentShape(cornerPercent(topStart = 50, topEnd = 0, bottomStart = 50, bottomEnd = 0)))
                    """
                ) {
                    DemoLine {
                        DemoBlock("pill", style = { size(width = fixedHorizontally(90), height = fixedVertically(40)); clip(roundedCornerPercentShape(all = 50)) })
                        DemoBlock("a wide pill", style = { size(width = weightHorizontally(1f), height = fixedVertically(40)); clip(roundedCornerPercentShape(all = 50)) })
                        DemoBlock("half pill", style = { size(width = fixedHorizontally(90), height = fixedVertically(40)); clip(roundedCornerPercentShape(cornerPercent(topStart = 50, topEnd = 0, bottomStart = 50, bottomEnd = 0))) })
                    }
                },
                variant(
                    "The theme's scale",
                    "The eight tokens of the app theme, from the smallest to the largest. These tiles follow the theme: swap it, and all of them change at once.",
                    """
                    clip(themeShape(themeShapeExtraSmall()))
                    clip(themeShape(themeShapeMedium()))
                    clip(themeShape(themeShapeExtraExtraLarge()))
                    """
                ) {
                    FlexBox(
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        wrap = flexWrap(),
                        columnGap = 8,
                        rowGap = 8
                    ) {
                        listOf(
                            "ExtraSmall" to themeShapeExtraSmall(), "Small" to themeShapeSmall(), "Medium" to themeShapeMedium(), "Large" to themeShapeLarge(),
                            "LargeIncreased" to themeShapeLargeIncreased(), "ExtraLarge" to themeShapeExtraLarge(), "ExtraLargeIncreased" to themeShapeExtraLargeIncreased(), "ExtraExtraLarge" to themeShapeExtraExtraLarge(),
                        ).forEach { (label, token) ->
                            DemoBlock(label, style = { size(width = flexHorizontally(grow = 1f, basis = flexBasisFixed(130)), height = fixedVertically(64)); clip(themeShape(token)) })
                        }
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.TIP to "Prefer a theme shape for anything that is part of the app's identity (cards, dialogs, sheets) and dp or percent for one-off geometry such as an avatar or a badge.",
                ShowroomCalloutKind.WARNING to "A border does not clip. border(radius = ...) only shapes the line; if the content has corners too, give clip the same shape or the corners of the content poke through the line.",
                ShowroomCalloutKind.INFO to "Clip cuts what overflows too: a child bigger than the tile is cut at the shape. That is the point when you want a photo inside a rounded card, and a surprise when a badge you pulled out with translate disappears."
            )
        ),
    ),
    related = listOf(ShowroomRelation("Card", ShowroomKind.TILE, "Takes a shape parameter that accepts these shapes."))
)

val borderPage = stylePage(
    id = "style_border",
    group = STYLE_APPEARANCE_GROUP,
    icon = STYLE_APPEARANCE_ICON,
    title = "Border",
    summary = "A stroke around the tile, with its own color, thickness and corner rounding.",
    sections = listOf(
        section(
            "What it is",
            "border draws a line around the tile, over the background, inside the margin and outside the padding. It is step 13 of the order, right before the padding, so the content keeps its distance from the line without anything extra.",
            "The border has its own corner rounding, radius, built with radius(...). It shapes the line only; it does not clip. For a rounded outlined card give clip a shape with the same radius, or the background and the children keep square corners that poke out of the line.",
            "Without radius the corners are square. The border sits entirely inside the tile's bounds: a 2 dp border does not make the tile 2 dp bigger."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "DSL" to 250, "Parameters" to 230, "What it does" to 240,
                rows = listOf(
                    listOf("border(color, thickness)", "color: ColorSchema\nthickness: Int, in dp", "A square-cornered stroke. Calling it again replaces the previous border."),
                    listOf("border(color, thickness, radius)", "radius: radius(topStart, topEnd, bottomStart, bottomEnd)", "The same stroke with rounded corners, one radius per corner."),
                    listOf("radius(topStart, topEnd, bottomStart, bottomEnd)", "Int = 0 each, in dp", "The value border and roundedCornerShape both take. Zero is a square corner."),
                )
            )
        ),
        DocPageSection(
            title = "Borders on real tiles",
            variants = listOf(
                variant(
                    "A quiet outline, a selection and an error",
                    "The same tile in three states. The thickness and the color carry the state: 1 dp outlineVariant for the resting card, 2 dp primary for the selected one and 2 dp error for the one with a problem. Never signal the error by color alone: add a label or an icon too.",
                    """
                    border(color = color(themeColorOutlineVariant()), thickness = 1, radius = radius(20, 20, 20, 20))
                    border(color = color(themeColorPrimary()), thickness = 2, radius = radius(20, 20, 20, 20))
                    border(color = color(themeColorError()), thickness = 2, radius = radius(20, 20, 20, 20))
                    """
                ) {
                    DemoLine {
                        listOf(Triple("resting", themeColorOutlineVariant(), 1), Triple("selected", themeColorPrimary(), 2), Triple("error", themeColorError(), 2)).forEach { (label, tone, thickness) ->
                            DemoBlock(label, container = themeColorSurface(), content = themeColorOnSurface(), style = {
                                size(width = weightHorizontally(1f), height = fixedVertically(72))
                                clip(roundedCornerShape(all = 20))
                                border(color = color(tone), thickness = thickness, radius = radius(20, 20, 20, 20))
                            })
                        }
                    }
                },
                variant(
                    "Border with a clip: both must agree",
                    "The first tile has a rounded border and no clip: its fill is square and shows at the corners. The second adds clip with the same radius, and the fill follows the line.",
                    """
                    border(color = color(themeColorPrimary()), thickness = 2, radius = radius(24, 24, 24, 24))
                    clip(roundedCornerShape(all = 24))
                    background(color(themeColorPrimaryContainer()))
                    """
                ) {
                    DemoLine {
                        DemoBlock("border only", style = { size(width = weightHorizontally(1f), height = fixedVertically(72)); border(color = color(themeColorPrimary()), thickness = 2, radius = radius(24, 24, 24, 24)) })
                        DemoBlock("border and clip", style = { size(width = weightHorizontally(1f), height = fixedVertically(72)); clip(roundedCornerShape(all = 24)); border(color = color(themeColorPrimary()), thickness = 2, radius = radius(24, 24, 24, 24)) })
                    }
                },
                variant(
                    "Different corners",
                    "radius takes one value per corner. A tab that is attached to the content below has rounded top corners and square bottom ones.",
                    """
                    border(color = color(themeColorOutline()), thickness = 1, radius = radius(topStart = 16, topEnd = 16, bottomStart = 0, bottomEnd = 0))
                    """
                ) {
                    DemoBlock("attached tab", container = themeColorSurface(), content = themeColorOnSurface(), style = {
                        size(width = fillHorizontally(max = 240), height = fixedVertically(56))
                        clip(roundedCornerShape(topStart = 16, topEnd = 16, bottomStart = 0, bottomEnd = 0))
                        border(color = color(themeColorOutline()), thickness = 1, radius = radius(topStart = 16, topEnd = 16, bottomStart = 0, bottomEnd = 0))
                    })
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.INFO to "A tile can have one border. To draw a double outline, nest a second Box with its own border inside the first.",
                ShowroomCalloutKind.TIP to "Tiles such as Card, Button and the text fields have their own border parameter with the right shape and states. Use style border for your own containers."
            )
        ),
    ),
    related = listOf(ShowroomRelation("Card", ShowroomKind.TILE, "Has its own border parameter."))
)

val shadowPage = stylePage(
    id = "style_shadow",
    group = STYLE_APPEARANCE_GROUP,
    icon = STYLE_APPEARANCE_ICON,
    title = "Shadow and elevation",
    summary = "Draws a drop shadow under the tile to say how high it floats above the surface.",
    sections = listOf(
        section(
            "What it is",
            "shadow(elevation, shape, clip, ambientColor, spotColor) is the Compose Modifier.shadow. The elevation is the height of the tile above the surface: the bigger it is, the larger and softer the shadow. Material 3 prefers tone to depth for most surfaces, so use shadow where something genuinely floats: a dialog, a menu, a floating button, a card over busy content.",
            "It is step 9 of the order, before the clip and the background, so that both stay inside the shape the shadow draws. By default the shadow follows the clip shape, and is a rectangle if there is none; pass shape when the shadow should be different from the clip. The shadow is not part of the tile's size: it is drawn outside the bounds, so give the tile a margin or the shadow is cut by the parent.",
            "By default the content is cut to the shadow's shape when the elevation is above zero, as Compose does. clip = false turns that off, for a shape that is only a hint for the shadow."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "DSL" to 220, "Parameters" to 250, "What it does" to 250,
                rows = listOf(
                    listOf("shadow(elevation, shape, clip, ambientColor, spotColor)", "elevation: ElevationSchema\nshape: ShapeSchema? = null, follows the clip\nclip: Boolean? = null, cuts when the elevation is above 0\nambientColor, spotColor: ColorSchema? = null, the platform color", "Draws the shadow. The two colors tint the soft ambient light and the sharper spot light; leave them out for the platform look."),
                    listOf("elevation(value)", "value: Int, in dp. A negative value is zero", "An elevation in dp."),
                    listOf("elevation(level)", "elevationLevel0() ... elevationLevel5()", "A Material 3 level: 0 is 0 dp, 1 is 1 dp, 2 is 3 dp, 3 is 6 dp, 4 is 8 dp and 5 is 12 dp. The same height every Material component uses at that level."),
                )
            )
        ),
        DocPageSection(
            title = "Shadows on real tiles",
            variants = listOf(
                variant(
                    "Growing elevation",
                    "Three cards with 0, 4 and 12 dp. The shape is the same; only the height changes, and the shadow grows and softens. The 0 dp card has no shadow at all.",
                    """
                    shadow(elevation(0), shape = roundedCornerShape(all = 16))
                    shadow(elevation(4), shape = roundedCornerShape(all = 16))
                    shadow(elevation(12), shape = roundedCornerShape(all = 16))
                    """
                ) {
                    DemoLine {
                        listOf(0, 4, 12).forEach { value ->
                            DemoBlock("elevation($value)", container = themeColorSurfaceContainerHigh(), content = themeColorOnSurface(), style = {
                                size(width = weightHorizontally(1f), height = fixedVertically(84))
                                margin(horizontal = 6, vertical = 12)
                                shadow(elevation(value), shape = roundedCornerShape(all = 16))
                            })
                        }
                    }
                },
                variant(
                    "Material levels",
                    "The levels are named steps so that several tiles share the same height without repeating numbers: level 1 for a resting card, 3 for a menu, 5 for a dragged item.",
                    """
                    shadow(elevation(elevationLevel1()), shape = roundedCornerShape(all = 16))
                    shadow(elevation(elevationLevel3()), shape = roundedCornerShape(all = 16))
                    shadow(elevation(elevationLevel5()), shape = roundedCornerShape(all = 16))
                    """
                ) {
                    DemoLine {
                        listOf("level 1" to elevationLevel1(), "level 3" to elevationLevel3(), "level 5" to elevationLevel5()).forEach { (label, level) ->
                            DemoBlock(label, container = themeColorSurfaceContainerHigh(), content = themeColorOnSurface(), style = {
                                size(width = weightHorizontally(1f), height = fixedVertically(84))
                                margin(horizontal = 6, vertical = 12)
                                shadow(elevation(level), shape = roundedCornerShape(all = 16))
                            })
                        }
                    }
                },
                variant(
                    "A shape of its own",
                    "A circular floating button: the shadow takes the circle shape. Without shape it would follow the clip, and with no clip it would be a rectangle behind a round tile.",
                    """
                    shadow(elevation(8), shape = circleShape())
                    clip(circleShape())
                    background(color(themeColorPrimary()))
                    """
                ) {
                    DemoLine {
                        DemoBlock("+", container = themeColorPrimary(), content = themeColorOnPrimary(), style = {
                            size(width = fixedHorizontally(56), height = fixedVertically(56))
                            margin(horizontal = 10, vertical = 10)
                            shadow(elevation(8), shape = circleShape())
                            clip(circleShape())
                        })
                        DemoNote("The shadow comes from the shape, so it stays round.")
                    }
                },
                variant(
                    "clip = false",
                    "Both tiles ask for a shadow with rounded corners. The first one cuts its content to that shape, which is the default above zero elevation. The second one sets clip = false: the shadow is still round, but the fill is not cut, and its square corners show.",
                    """
                    clip(rectangleShape())
                    shadow(elevation(8), shape = roundedCornerShape(all = 24))
                    clip(rectangleShape())
                    shadow(elevation(8), shape = roundedCornerShape(all = 24), clip = false)
                    """
                ) {
                    DemoLine {
                        DemoBlock("default: cut", container = themeColorTertiaryContainer(), style = {
                            size(width = weightHorizontally(1f), height = fixedVertically(84))
                            margin(horizontal = 8, vertical = 12)
                            clip(rectangleShape())
                            shadow(elevation(8), shape = roundedCornerShape(all = 24))
                        })
                        DemoBlock("clip = false", container = themeColorTertiaryContainer(), style = {
                            size(width = weightHorizontally(1f), height = fixedVertically(84))
                            margin(horizontal = 8, vertical = 12)
                            clip(rectangleShape())
                            shadow(elevation(8), shape = roundedCornerShape(all = 24), clip = false)
                        })
                    }
                },
                variant(
                    "Colored light",
                    "ambientColor and spotColor tint the two light sources. A spot color of the primary role gives a soft glow in the brand color under a call-to-action. Left out, both use the platform color.",
                    """
                    shadow(
                        elevation(12),
                        shape = roundedCornerShape(all = 20),
                        ambientColor = color(themeColorPrimary()),
                        spotColor = color(themeColorPrimary())
                    )
                    """
                ) {
                    DemoLine {
                        DemoBlock("tinted", container = themeColorPrimaryContainer(), style = {
                            size(width = fillHorizontally(max = 240), height = fixedVertically(72))
                            margin(horizontal = 10, vertical = 14)
                            shadow(elevation(12), shape = roundedCornerShape(all = 20), ambientColor = color(themeColorPrimary()), spotColor = color(themeColorPrimary()))
                        })
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "The shadow is drawn outside the tile. If the parent clips its children, or the tile touches the edge of the screen, the shadow is cut. Give the tile a margin at least as big as the elevation.",
                ShowroomCalloutKind.TIP to "Card, Button and the other Material tiles have their own elevation parameter, with the states (pressed, hovered) included. Use style shadow for your own containers.",
            )
        ),
    ),
    related = listOf(ShowroomRelation("Card", ShowroomKind.TILE, "Takes elevation as a component parameter."))
)
