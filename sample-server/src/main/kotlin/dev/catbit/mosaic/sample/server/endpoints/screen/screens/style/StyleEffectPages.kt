package dev.catbit.mosaic.sample.server.endpoints.screen.screens.style

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimary
import dev.catbit.mosaic.server.builder.color.themeColorOnSurface
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondary
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.alignToTopStart
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.blurStop
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.horizontalBlurGradient
import dev.catbit.mosaic.server.builder.style.horizontalGradient
import dev.catbit.mosaic.server.builder.style.linearBlurGradient
import dev.catbit.mosaic.server.builder.style.radialBlurGradient
import dev.catbit.mosaic.server.builder.style.rectangleBlurEdge
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.style.shapeBlurEdge
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeMedium
import dev.catbit.mosaic.server.builder.style.uniformBlur
import dev.catbit.mosaic.server.builder.style.unboundedBlurEdge
import dev.catbit.mosaic.server.builder.style.verticalBlurGradient
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Card
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

const val STYLE_EFFECTS_GROUP = "Effects"
const val STYLE_EFFECTS_ICON = "blur_on"

private fun TileSchemaBuilderScope.BlurScene(
    label: String = "Mosaic",
    height: Int = 96,
    style: StyleSchemaBuilderScope.() -> Unit = {},
) {
    Box(
        alignment = alignToCenter(),
        style = {
            size(width = weightHorizontally(1f), height = fixedVertically(height))
            clip(themeShape(themeShapeMedium()))
            background(horizontalGradient(listOf(color(themeColorPrimary()), color(themeColorTertiary()))))
            style()
        }
    ) {
        Box(style = { size(width = fixedHorizontally(36), height = fixedVertically(36)); align(alignToTopStart()); clip(circleShape()); background(color(themeColorSecondary())) })
        SimpleText(text = label, typography = typographyTitleMedium(), color = color(themeColorOnPrimary()))
    }
}

val blurPage = stylePage(
    id = "style_blur",
    group = STYLE_EFFECTS_GROUP,
    icon = STYLE_EFFECTS_ICON,
    title = "Blur",
    summary = "Softens the tile's own content, evenly or progressively along a direction, a line or a radius.",
    sections = listOf(
        section(
            "What it is",
            "blur is the Compose Modifier.blur: it softens everything the tile draws, its background, border, text, images and children. It is a surface blur. It does not blur what is behind the tile, so it is not the frosted-glass effect by itself; for that, see the glass recipe, which stacks a blurred copy of the content under a translucent panel.",
            "It is step 8 of the order. It follows alpha, rotate, scale and translate, and it comes before the shadow, clip and background, so those are blurred as well. The style's alpha is the opacity of the result.",
            "The radius says how strong the blur is, in dp. A uniform blur has one radius on the whole tile. A progressive blur varies it along a direction: vertical, horizontal, along a line, or outward from a point, through 2 to 16 stops of fraction and radius. The edge treatment says what happens at the borders of the tile.",
            "On Android a uniform blur needs API 31 and a progressive one needs API 33. Below that the tile is drawn sharp, so design the screen to be readable without it."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "DSL" to 240, "Parameters" to 230, "What it does" to 250,
                rows = listOf(
                    listOf("blur(radius)", "radius: Int, in dp\nedgeTreatment: = null", "The shorthand for a uniform blur, the same strength in all directions."),
                    listOf("blur(radius: BlurRadiusSchema, edgeTreatment)", "radius: one of the helpers below", "The full form, with any kind of radius."),
                    listOf("uniformBlur(radius, radiusY)", "radiusY: Int? = null, the vertical radius", "One radius everywhere. With radiusY the two axes differ: uniformBlur(12, radiusY = 2) is a horizontal smear, like motion."),
                    listOf("verticalBlurGradient(stops)\nverticalBlurGradient(startRadius, endRadius)", "stops: 2 to 16 blurStop(fraction, radius)", "Top to bottom. 0 is the top and 1 the bottom. The shorthand takes two radii."),
                    listOf("horizontalBlurGradient(stops)\nhorizontalBlurGradient(startRadius, endRadius)", "same", "Start to end, the way it reads: 0 is the start edge."),
                    listOf("linearBlurGradient(stops, start, end)", "start: offset = top-start corner\nend: offset? = bottom-end corner", "Along any line, a diagonal included."),
                    listOf("radialBlurGradient(stops, center, fallOffRadius)", "center: offset? = the tile's center\nfallOffRadius: Int? = half of the larger side", "Outward from a point: sharp at the center and soft around it, or the opposite."),
                    listOf("blurStop(fraction, radius)", "fraction: Float, 0 to 1\nradius: Int, in dp", "One point of a progressive blur."),
                    listOf("rectangleBlurEdge()", "none", "The default. Cuts the result to the tile's rectangle and repeats the edge pixels."),
                    listOf("unboundedBlurEdge()", "none", "Does not cut: the edges are fuzzy and bleed past the tile. For a glow or a soft shadow made of a blurred shape."),
                    listOf("shapeBlurEdge(shape)", "shape: any shape", "Cuts the result to that shape."),
                )
            )
        ),
        DocPageSection(
            title = "Blur on real tiles",
            variants = listOf(
                variant(
                    "Uniform: three radii",
                    "The same tile at 0, 4 and 12 dp. The blur softens the label and the circle with it, because the tile's content is what is blurred.",
                    """
                    blur(4)
                    blur(12)
                    blur(uniformBlur(radius = 12, radiusY = 2))
                    """
                ) {
                    DemoLine {
                        BlurScene("sharp")
                        BlurScene("blur(4)") { blur(4) }
                        BlurScene("blur(12)") { blur(12) }
                    }
                },
                variant(
                    "Directional: radius and radiusY",
                    "A horizontal smear: strong across, none along. It reads as speed, and is the cheap way to fake a motion blur on a moving card.",
                    """
                    blur(uniformBlur(radius = 14, radiusY = 0))
                    """
                ) {
                    DemoLine {
                        BlurScene("horizontal motion") { blur(uniformBlur(radius = 14, radiusY = 0)) }
                        BlurScene("vertical motion") { blur(uniformBlur(radius = 0, radiusY = 14)) }
                    }
                },
                variant(
                    "Progressive: vertical and horizontal",
                    "Sharp at one end and soft at the other. The vertical one is the header of a feed that fades into the page under the status bar; the horizontal one is the same idea sideways.",
                    """
                    blur(verticalBlurGradient(startRadius = 0, endRadius = 14))
                    blur(horizontalBlurGradient(startRadius = 14, endRadius = 0))
                    """
                ) {
                    DemoLine {
                        BlurScene("vertical 0 to 14", height = 110) { blur(verticalBlurGradient(startRadius = 0, endRadius = 14)) }
                        BlurScene("horizontal 14 to 0", height = 110) { blur(horizontalBlurGradient(startRadius = 14, endRadius = 0)) }
                    }
                },
                variant(
                    "Stops: sharp for a while, then soft",
                    "Three stops keep the first 40 percent sharp and ramp up to 16 dp at the bottom. Stops are fractions of the gradient, from 0 to 1, in increasing order.",
                    """
                    blur(
                        verticalBlurGradient(
                            listOf(blurStop(0f, 0), blurStop(0.4f, 0), blurStop(1f, 16))
                        )
                    )
                    """
                ) {
                    DemoLine {
                        BlurScene("0, 0.4, 1 to 16", height = 120) { blur(verticalBlurGradient(listOf(blurStop(0f, 0), blurStop(0.4f, 0), blurStop(1f, 16)))) }
                    }
                },
                variant(
                    "Linear and radial",
                    "The linear gradient runs along a diagonal line. The radial one is sharp at the center and soft toward the corners: a focus effect.",
                    """
                    blur(linearBlurGradient(startRadius = 0, endRadius = 14))
                    blur(radialBlurGradient(startRadius = 0, endRadius = 16))
                    """
                ) {
                    DemoLine {
                        BlurScene("linear", height = 110) { blur(linearBlurGradient(startRadius = 0, endRadius = 14)) }
                        BlurScene("radial", height = 110) { blur(radialBlurGradient(startRadius = 0, endRadius = 16)) }
                    }
                },
                variant(
                    "Edge treatment",
                    "The rectangle edge (default) cuts the blur at the tile. The unbounded edge lets the blur bleed outside the tile's bounds, so the fuzzy rim shows. The shape edge cuts to the shape you give.",
                    """
                    blur(10, edgeTreatment = rectangleBlurEdge())
                    blur(10, edgeTreatment = unboundedBlurEdge())
                    blur(10, edgeTreatment = shapeBlurEdge(circleShape()))
                    """
                ) {
                    DemoLine {
                        BlurScene("rectangle") { margin(8); blur(10, edgeTreatment = rectangleBlurEdge()) }
                        BlurScene("unbounded") { margin(8); blur(10, edgeTreatment = unboundedBlurEdge()) }
                        BlurScene("shape") { margin(8); blur(10, edgeTreatment = shapeBlurEdge(circleShape())) }
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Blurring a tile blurs its text too. To blur only a background, put the background in its own Box under the text, not on the tile that holds the text.",
                ShowroomCalloutKind.WARNING to "The progressive blurs (vertical, horizontal, linear, radial) did not render in the web client when this page was checked: those demos show the tile sharp. The uniform blur and the edge treatments do render. Check the progressive ones on the Android client, from API 33.",
                ShowroomCalloutKind.INFO to "blur does not read what is behind the tile. A frosted panel needs a blurred copy of the backdrop under a translucent surface; see the glass recipe.",
                ShowroomCalloutKind.TIP to "Blur is expensive over large areas. Prefer a small radius on a small tile, and avoid animating the radius of a large one."
            )
        ),
    )
)

val transformPage = stylePage(
    id = "style_transform",
    group = STYLE_EFFECTS_GROUP,
    icon = STYLE_EFFECTS_ICON,
    title = "Opacity and transforms",
    summary = "Fade, rotate, scale and nudge a tile without changing the space it takes in its parent.",
    sections = listOf(
        section(
            "What it is",
            "alpha, rotate, scale and translate change how the tile is drawn, not how it is laid out. They are step 7 of the order, applied as one graphics layer, so the parent measures and places the tile as if none of them were set: the neighbors do not move.",
            "That is the difference from margin and size. Pulling a tile 20 dp to the side with translate leaves a hole where it was, and a tile that is scaled up covers its neighbors instead of pushing them. Hit testing follows the drawing: a click lands on the tile where it is drawn.",
            "Rotate and scale pivot on the center of the tile. The transforms combine, and the alpha multiplies with the alpha of a background."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "DSL" to 200, "Parameters" to 220, "What it does" to 290,
                rows = listOf(
                    listOf("alpha(value)", "value: Float, 0 to 1. Outside the range it is limited to it", "Fades the whole tile and its children. 0 is invisible and still takes its space. 0.38 is the conventional look of a disabled control."),
                    listOf("rotate(degrees)", "degrees: Float, clockwise", "Rotates around the center. -8f leans to the left; 180f turns the tile upside down."),
                    listOf("scale(x, y)", "x: Float\ny: Float? = null, uses x", "Grows or shrinks around the center. scale(1.15f) is 15 percent bigger. scale(x = -1f, y = 1f) mirrors horizontally."),
                    listOf("translate(x, y)", "x, y: Int = 0, in dp. x to the end, y downward", "Moves the drawn tile away from its place. The space it takes stays where it was, and a click lands where it is drawn."),
                )
            )
        ),
        DocPageSection(
            title = "Transforms on real tiles",
            variants = listOf(
                variant(
                    "Alpha: from full to almost gone",
                    "Four steps of alpha on the same button. The space is always the same: an invisible tile still takes its room, which is why visibility is the tool for removing a tile.",
                    """
                    alpha(1f)
                    alpha(0.6f)
                    alpha(0.38f)
                    alpha(0.12f)
                    """
                ) {
                    DemoLine {
                        listOf(1f, 0.6f, 0.38f, 0.12f).forEach { a ->
                            Button(text = "$a", style = { size(width = weightHorizontally(1f), height = wrapVertically()); alpha(a) })
                        }
                    }
                },
                variant(
                    "Rotate and scale",
                    "A tilted tag and a tile that grows by 20 percent. The scaled one overlaps its neighbors by 8 dp of margin: scale does not push anything away, so leave room if it must not overlap.",
                    """
                    rotate(-6f)
                    scale(1.2f)
                    scale(x = 1.4f, y = 0.8f)
                    """
                ) {
                    DemoLine {
                        Button(text = "rotate -6", buttonType = filledTonalButton(), style = { size(width = wrapHorizontally(), height = wrapVertically()); margin(horizontal = 8, vertical = 8); rotate(-6f) })
                        Button(text = "scale 1.2", buttonType = outlinedButton(), style = { size(width = wrapHorizontally(), height = wrapVertically()); margin(horizontal = 12, vertical = 8); scale(1.2f) })
                        Button(text = "scale x1.4 y0.8", style = { size(width = wrapHorizontally(), height = wrapVertically()); margin(horizontal = 16, vertical = 8); scale(x = 1.4f, y = 0.8f) })
                    }
                },
                variant(
                    "Translate: the click lands where it is drawn",
                    "The button is drawn 16 dp lower than its place. The line below is where the layout thinks it is. Tap the button on its drawn position: the click follows the drawing and the snackbar opens.",
                    """
                    Button(
                        text = "Tap me",
                        style = { translate(y = 16) },
                        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Tapped where it is drawn") }
                    )
                    """
                ) {
                    DemoStack {
                        Button(
                            text = "Tap me",
                            style = { size(width = wrapHorizontally(), height = wrapVertically()); translate(y = 16) },
                            events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Tapped where it is drawn") }
                        )
                        DemoNote("A line of text under the button: it has not moved, because translate does not change the layout.")
                    }
                },
                variant(
                    "The alpha of a tile and of its background multiply",
                    "Both tiles have a background at 50 percent. The second also has alpha 0.5, so the fill is at 25 percent and the label fades with it. The first only fades the fill and the label stays at full strength.",
                    """
                    background(color(themeColorPrimary()), alpha = 0.5f)
                    background(color(themeColorPrimary()), alpha = 0.5f)
                    alpha(0.5f)
                    """
                ) {
                    DemoLine {
                        DemoBlock("fill 0.5", style = { size(width = weightHorizontally(1f), height = fixedVertically(64)); background(color(themeColorPrimary()), alpha = 0.5f) })
                        DemoBlock("fill 0.5 x alpha 0.5", style = { size(width = weightHorizontally(1f), height = fixedVertically(64)); background(color(themeColorPrimary()), alpha = 0.5f); alpha(0.5f) })
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "alpha(0f) makes the tile invisible but it still takes its room. Use visibility to hide or remove a tile.",
                ShowroomCalloutKind.INFO to "A rotated or scaled tile can be cut by a parent that clips. Give it a margin that covers the growth.",
                ShowroomCalloutKind.TIP to "A disabled look is alpha(0.38f) on the content. Tiles with an enabled parameter already do it for you."
            )
        ),
    )
)

val clickPage = stylePage(
    id = "style_click",
    group = STYLE_EFFECTS_GROUP,
    icon = STYLE_EFFECTS_ICON,
    title = "Click and pointer",
    summary = "How a tile becomes tappable: the events you attach, not a style setting, and the hand cursor that comes with them.",
    sections = listOf(
        section(
            "What it is",
            "There is no onClick in a style block. The click is added by the tile, from its events: a Box that has an event with the onClick trigger becomes tappable, and one with the onLongPress trigger answers to a long press. The client wires both handlers into the style step 12, after the background and before the border, and adds the hand cursor on desktop and web.",
            "That position matters: the tap area is the tile with its margin, size, clip and background applied, so a rounded tile is tapped only where it is drawn, and the border and padding are inside the target.",
            "A tile with no events has no click handling and no hand cursor, which is also a signal to the user that it is not interactive."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "What you write" to 250, "Where" to 180, "What happens" to 290,
                rows = listOf(
                    listOf("events = { DisplaySnackbar(trigger = EventTriggers.onClick(), ...) }", "any tile that takes events, here a Box or a Card", "A tap or a mouse click runs the event, and the tile shows the hand cursor on desktop and web."),
                    listOf("events = { ... trigger = EventTriggers.onLongPress() }", "the same", "A long press, a second action on the same tile such as selection or a menu."),
                    listOf("both triggers on one tile", "the same", "The tile answers to the tap and the long press independently."),
                    listOf("no events", "the same", "Nothing is wired: no click and no hand cursor."),
                )
            )
        ),
        DocPageSection(
            title = "Clicks on real tiles",
            variants = listOf(
                variant(
                    "A tappable and a plain card",
                    "Two cards that look the same. Tap the first: it shows a snackbar. Tap the second: nothing happens. On desktop and web, hover them to see the hand cursor appear only on the first.",
                    """
                    Card(
                        events = {
                            DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Tapped")
                        }
                    ) {
                        SimpleText(text = "Has an onClick event")
                    }
                    Card {
                        SimpleText(text = "No event")
                    }
                    """
                ) {
                    DemoLine {
                        Card(
                            style = { size(width = weightHorizontally(1f), height = fixedVertically(80)) },
                            events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "The whole card is the target") }
                        ) {
                            DemoBlock("tap me", container = themeColorSurfaceContainerHighest(), content = themeColorOnSurface(), style = { size(width = fillHorizontally(), height = fillVertically()) })
                        }
                        Card(style = { size(width = weightHorizontally(1f), height = fixedVertically(80)) }) {
                            DemoBlock("no event", container = themeColorSurfaceContainerHighest(), content = themeColorOnSurface(), style = { size(width = fillHorizontally(), height = fillVertically()) })
                        }
                    }
                },
                variant(
                    "The target follows the shape",
                    "A circular tile with a click. The target is the circle, not the square around it: a tap in the corner of the square does nothing, because the clip is applied before the click.",
                    """
                    Box(
                        style = { size(width = fixedHorizontally(88), height = fixedVertically(88)); clip(circleShape()) },
                        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Inside the circle") }
                    ) { }
                    """
                ) {
                    DemoLine {
                        Box(
                            alignment = alignToCenter(),
                            style = { size(width = fixedHorizontally(88), height = fixedVertically(88)); clip(circleShape()); background(color(themeColorPrimaryContainer())) },
                            events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Inside the circle") }
                        ) {
                            SimpleText(text = "tap", typography = typographyTitleMedium())
                        }
                        DemoNote("Tap the corner of the invisible square: nothing happens.")
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "A tappable tile needs a target of about 48 dp on each side. If the visual is smaller, make the tile bigger and the drawing smaller inside it.",
                ShowroomCalloutKind.INFO to "Tiles built to be tapped, such as Button, IconButton and the list items, wire their own click, the state layer and the focus. Use the style route for your own containers."
            )
        ),
    ),
    related = listOf(
        ShowroomRelation("Box", ShowroomKind.TILE, "Takes onClick and onLongPress from its events."),
        ShowroomRelation("DisplaySnackbar", ShowroomKind.EVENT, "The event used in these demos.")
    )
)
