package dev.catbit.mosaic.sample.server.endpoints.screen.screens.style

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPage
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageLink
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.style.roundedCornerShape

val anatomyPage = DocPage(
    id = "style_anatomy",
    hubTitle = "Style",
    groupTitle = "Anatomy",
    groupIcon = "format_shapes",
    title = "How a style block works",
    summary = "What the style lambda of a tile holds, how the client applies it, and where each setting is documented.",
    sections = listOf(
        section(
            "What it is",
            "Every tile builder takes style = { }. The lambda is the receiver of a StyleSchemaBuilderScope: each call (size, margin, background, shadow and the rest) fills one field of a StyleSchema, and the schema travels to the client as part of the tile. Nothing is applied on the server.",
            "Two rules govern a block. First, every setter owns one field, so calling it twice keeps only the last call: margin(horizontal = 16) followed by margin(top = 8) leaves just the top margin. Second, the order you write the calls in does not matter. The client applies the fields in one fixed order, listed below, whatever order they were declared in.",
            "That fixed order is what makes style predictable, and it explains most surprises: margin is outside the background because it comes before it, padding is inside the border because it comes after, and a shadow is not cut by the clip because it is drawn first."
        ),
        DocPageSection(
            title = "The application order",
            paragraphs = listOf("This is the order the client applies a style in. Each row links to the page that documents the setting with its full DSL, every variation and live examples."),
            table = table(
                "Step and DSL" to 220, "What it does" to 330, "Documented in" to 150,
                rows = listOf(
                    listOf("1. windowInsets", "Pads the tile by a system area, so the later steps work inside the safe area.", "Window insets"),
                    listOf("2. margin", "The space outside the tile. It comes before size, so it reduces the room the tile is laid out in.", "Margin and padding"),
                    listOf("3. size", "Width and height behavior: fill, wrap, fixed, weight, span or flex.", "Size"),
                    listOf("4. aspectRatio", "Resolves the dimension that size left open. Skipped with matchParentSize or when both dimensions are fixed.", "Aspect ratio"),
                    listOf("5. align, matchParentSize", "Places the tile in its parent, or makes it cover the Box it is in.", "Position and stacking"),
                    listOf("6. zIndex", "The drawing order among siblings.", "Position and stacking"),
                    listOf("7. alpha, rotate, scale, translate", "One graphics layer: how the tile is drawn, not how it is laid out.", "Opacity and transforms"),
                    listOf("8. blur", "Softens the tile's own content. What comes after is blurred too.", "Blur"),
                    listOf("9. shadow", "Draws the shadow before the clip, so the clip does not cut it.", "Shadow and elevation"),
                    listOf("10. clip", "Cuts the content, and everything after, to a shape.", "Shapes and clip"),
                    listOf("11. background", "A solid color or a gradient, inside the clip.", "Background and gradients"),
                    listOf("12. click handler", "Not a style field: the tile installs onClick and onLongPress here, with the hand cursor.", "Click and pointer"),
                    listOf("13. border", "The stroke, over the background.", "Border"),
                    listOf("14. padding", "The space inside the border, around the content.", "Margin and padding"),
                )
            )
        ),
        DocPageSection(
            title = "What the order means in practice",
            variants = listOf(
                variant(
                    "The order you write does not matter",
                    "Two tiles with the same four settings, declared in opposite orders. They render identically: padding is inside, margin is outside, whatever you typed first.",
                    """
                    style = { padding(16); background(color(themeColorPrimaryContainer())); margin(8); clip(roundedCornerShape(all = 16)) }
                    style = { clip(roundedCornerShape(all = 16)); margin(8); background(color(themeColorPrimaryContainer())); padding(16) }
                    """
                ) {
                    DemoLine {
                        DemoBlock("padding, background, margin, clip", style = {
                            size(width = weightHorizontally(1f), height = wrapVertically())
                            padding(16)
                            background(color(themeColorPrimaryContainer()))
                            margin(8)
                            clip(roundedCornerShape(all = 16))
                        })
                        DemoBlock("clip, margin, background, padding", style = {
                            size(width = weightHorizontally(1f), height = wrapVertically())
                            clip(roundedCornerShape(all = 16))
                            margin(8)
                            background(color(themeColorPrimaryContainer()))
                            padding(16)
                        })
                    }
                },
                variant(
                    "Last call wins",
                    "The block calls background twice and margin twice. Only the last of each survives: the tile is tertiary-colored with a 24 dp margin, and the first values are lost without an error.",
                    """
                    style = {
                        background(color(themeColorPrimaryContainer()))
                        background(color(themeColorTertiaryContainer()))
                        margin(horizontal = 4, vertical = 4)
                        margin(horizontal = 24, vertical = 8)
                    }
                    """
                ) {
                    DemoFrame {
                        DemoBlock("tertiary, margin 24 x 8", container = dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer(), content = dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer(), style = {
                            size(width = fillHorizontally(), height = wrapVertically())
                            margin(horizontal = 24, vertical = 8)
                        })
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.TIP to "Read a style block as a recipe for one box: the space around it, its size, how it is drawn, its fill, its line and the space inside. If you cannot say which step a line belongs to, it probably belongs on another tile.",
                ShowroomCalloutKind.INFO to "Tiles with their own appearance parameters (colors, shape, elevation, border) take those first-class: a Card's shape is a Card parameter. The style block is for the box around the tile."
            )
        ),
    ),
    pageLinks = listOf(
        DocPageLink("style_size", "Size"),
        DocPageLink("style_spacing", "Margin and padding"),
        DocPageLink("style_background", "Background and gradients"),
        DocPageLink("style_shape", "Shapes and clip"),
        DocPageLink("style_shadow", "Shadow and elevation"),
        DocPageLink("style_blur", "Blur"),
    )
)
