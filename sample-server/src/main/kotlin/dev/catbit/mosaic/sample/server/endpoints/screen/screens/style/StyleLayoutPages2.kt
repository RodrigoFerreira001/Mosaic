package dev.catbit.mosaic.sample.server.endpoints.screen.screens.style

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimary
import dev.catbit.mosaic.server.builder.color.themeColorOnSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOutline
import dev.catbit.mosaic.server.builder.color.themeColorOutlineVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorScrim
import dev.catbit.mosaic.server.builder.color.themeColorSecondary
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSurface
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToCenter
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToEnd
import dev.catbit.mosaic.server.builder.placement.alignToBottomCenter
import dev.catbit.mosaic.server.builder.placement.alignToBottomEnd
import dev.catbit.mosaic.server.builder.placement.alignToBottomStart
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.alignToCenterEnd
import dev.catbit.mosaic.server.builder.placement.alignToCenterStart
import dev.catbit.mosaic.server.builder.placement.alignToTopCenter
import dev.catbit.mosaic.server.builder.placement.alignToTopEnd
import dev.catbit.mosaic.server.builder.placement.alignToTopStart
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToBottom
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToTop
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.radius
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeMedium
import dev.catbit.mosaic.server.builder.style.verticalGradient
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyLabelLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

val spacingPage = stylePage(
    id = "style_spacing",
    group = STYLE_LAYOUT_GROUP,
    icon = STYLE_LAYOUT_ICON,
    title = "Margin and padding",
    summary = "The two spaces around a tile: margin outside it, padding between its edge and its content.",
    sections = listOf(
        section(
            "What it is",
            "margin is the gap between the tile and its neighbors, outside everything the tile paints. padding is the gap between the tile's edge and its content, inside the background and the border. The application order makes the difference visible: margin is step 2, before size, so it shrinks the room the tile is laid out in; padding is the very last step, so it sits inside the border and the fill.",
            "Both take dp and both are optional per edge: an edge you leave out is zero. start and end are mirrored under right-to-left languages, so prefer them to left and right, which do not exist here.",
            "Each call overwrites the previous one, whichever of the three forms you used: margin(horizontal = 16) followed by margin(top = 8) leaves only the top margin."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "DSL" to 260, "Parameters" to 170, "What it does" to 260,
                rows = listOf(
                    listOf("margin(top, end, bottom, start)\npadding(top, end, bottom, start)", "all Int = 0, in dp", "Each edge on its own. Use it when the four sides differ."),
                    listOf("margin(horizontal, vertical)\npadding(horizontal, vertical)", "both Int = 0, in dp", "The same value on both sides of each axis. The most common form: padding(horizontal = 16, vertical = 12)."),
                    listOf("margin(horizontal, top, bottom)\npadding(horizontal, top, bottom)", "all Int = 0, in dp", "Symmetric sides with independent top and bottom, for a list item with its own vertical rhythm."),
                )
            )
        ),
        DocPageSection(
            title = "Margin and padding on real tiles",
            variants = listOf(
                variant(
                    "Margin is not painted, padding is",
                    "Both tiles have the same background. The first has padding(16): the fill grows around the text. The second has margin(16): the fill stays as big as the text and the space around it is empty.",
                    """
                    Box(style = { background(color(themeColorPrimaryContainer())); padding(16) }) {
                        SimpleText(text = "padding(16)")
                    }
                    Box(style = { background(color(themeColorPrimaryContainer())); margin(16) }) {
                        SimpleText(text = "margin(16)")
                    }
                    """
                ) {
                    DemoStack {
                        DemoFrame {
                            DemoBlock("padding(16)", style = { padding(16) })
                        }
                        DemoFrame {
                            DemoBlock("margin(16)", style = { margin(16) })
                        }
                        DemoNote("The outlined box is the parent. The inner space of a margin belongs to the parent, so nothing is painted there.")
                    }
                },
                variant(
                    "Each edge on its own",
                    "Only the edges you write get space. Here the button is pushed 24 dp from the top and 8 dp from the start, and the other two edges stay at zero.",
                    """
                    Button(text = "Save", style = { margin(top = 24, start = 8) })
                    """
                ) {
                    DemoFrame {
                        Button(text = "Save", buttonType = filledTonalButton(), style = { size(width = wrapHorizontally(), height = wrapVertically()); margin(top = 24, start = 8) })
                    }
                },
                variant(
                    "Horizontal and vertical",
                    "The form of a typical card: 20 dp on the sides, 12 above and below.",
                    """
                    Column(style = { padding(horizontal = 20, vertical = 12) }) { }
                    """
                ) {
                    DemoFrame {
                        DemoBlock("padding(horizontal = 20, vertical = 12)", style = { size(width = fillHorizontally(), height = wrapVertically()); margin(horizontal = 8, vertical = 8); padding(horizontal = 20, vertical = 12) })
                    }
                },
                variant(
                    "Padding on a clipped, bordered tile",
                    "Padding is inside the border, so the text keeps its distance from the line. Without padding the text would touch the border.",
                    """
                    Box(
                        style = {
                            border(color = color(themeColorPrimary()), thickness = 2, radius = radius(16, 16, 16, 16))
                            padding(horizontal = 16, vertical = 12)
                        }
                    ) {
                        SimpleText(text = "Inside the border")
                    }
                    """
                ) {
                    DemoLine {
                        Box(
                            style = {
                                size(width = wrapHorizontally(), height = wrapVertically())
                                border(color = color(themeColorPrimary()), thickness = 2, radius = radius(16, 16, 16, 16))
                                padding(horizontal = 16, vertical = 12)
                            }
                        ) { SimpleText(text = "With padding", typography = typographyLabelLarge()) }
                        Box(
                            style = {
                                size(width = wrapHorizontally(), height = wrapVertically())
                                border(color = color(themeColorPrimary()), thickness = 2, radius = radius(16, 16, 16, 16))
                            }
                        ) { SimpleText(text = "No padding", typography = typographyLabelLarge()) }
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.TIP to "A tile that has a background and needs breathing room around its text wants padding. A tile that needs distance from its siblings wants margin. When in doubt, ask whether the space should be painted.",
                ShowroomCalloutKind.WARNING to "Spacing between siblings is better done by the parent: Column and Row take arrangement = arrangeVerticallySpacedBy(12), which does not double up at the ends the way per-child margins do.",
                ShowroomCalloutKind.INFO to "A tile with margin and a fixed size keeps its size: the margin is outside it. With fillHorizontally(), margin reduces the width, so the tile is the parent's width minus both sides."
            )
        ),
    )
)

val positionPage = stylePage(
    id = "style_position",
    group = STYLE_LAYOUT_GROUP,
    icon = STYLE_LAYOUT_ICON,
    title = "Position and stacking",
    summary = "Where a tile lands inside its parent, how to cover a sibling exactly, and which overlapping tile is on top.",
    sections = listOf(
        section(
            "What it is",
            "align places a tile inside its direct parent, like Compose Modifier.align. Its kind says which parent it is for: the alignTo helpers (alignToTopEnd, alignToCenter) are for a Box, the alignHorizontallyTo helpers for a Column and the alignVerticallyTo helpers for a Row. A kind that does not fit the parent is ignored, and so is an alignment in any other parent.",
            "matchParentSize makes a tile cover the Box it is in without making the Box bigger: the Box is sized by its other children and this one takes that size. It is the way to put a scrim or an overlay over an image. It replaces size and only works inside a Box.",
            "zIndex decides who is on top when tiles overlap. A higher value is drawn over a lower one; a tile with no zIndex counts as zero, and equal values follow declaration order, so the last declared is on top. It changes drawing order only, never layout."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "DSL" to 240, "Parameters" to 190, "What it does" to 260,
                rows = listOf(
                    listOf("align(alignToTopStart() ... alignToBottomEnd())", "nine values: TopStart, TopCenter, TopEnd, CenterStart, Center, CenterEnd, BottomStart, BottomCenter, BottomEnd", "Places the tile in a Box. Every one of the nine positions has its own helper."),
                    listOf("align(alignHorizontallyToStart() / ToCenter() / ToEnd())", "three values", "Places the tile across a Column: start, centered or end."),
                    listOf("align(alignVerticallyToTop() / ToCenter() / ToBottom())", "three values", "Places the tile across a Row: top, middle or bottom."),
                    listOf("matchParentSize(enabled)", "enabled: Boolean = true", "Takes the size of the Box, measured after the other children. Replaces size and ignores aspectRatio. Only inside a Box."),
                    listOf("zIndex(value)", "value: Float", "The drawing order among siblings. Bigger is on top; the default is 0; negative values go behind the unset siblings."),
                )
            )
        ),
        DocPageSection(
            title = "Position on real tiles",
            variants = listOf(
                variant(
                    "The nine positions of a Box",
                    "Nine tiles in the same Box, each with its own align. The Box has a fixed height so the vertical positions can be seen.",
                    """
                    Box(style = { size(width = fillHorizontally(), height = fixedVertically(200)) }) {
                        SimpleText(text = "TopStart", style = { align(alignToTopStart()) })
                        SimpleText(text = "Center", style = { align(alignToCenter()) })
                        SimpleText(text = "BottomEnd", style = { align(alignToBottomEnd()) })
                    }
                    """
                ) {
                    Box(
                        style = {
                            size(width = fillHorizontally(), height = fixedVertically(200))
                            clip(themeShape(themeShapeMedium()))
                            background(color(themeColorSurfaceContainerHighest()))
                        }
                    ) {
                        listOf(
                            "TopStart" to alignToTopStart(), "TopCenter" to alignToTopCenter(), "TopEnd" to alignToTopEnd(),
                            "CenterStart" to alignToCenterStart(), "Center" to alignToCenter(), "CenterEnd" to alignToCenterEnd(),
                            "BottomStart" to alignToBottomStart(), "BottomCenter" to alignToBottomCenter(), "BottomEnd" to alignToBottomEnd(),
                        ).forEach { (label, alignment) ->
                            DemoBlock(label, style = { align(alignment); margin(horizontal = 6, vertical = 6) })
                        }
                    }
                },
                variant(
                    "In a Column and in a Row",
                    "The same align means something different by parent: across a Column it moves the tile left, center or right; across a Row it moves it up, middle or down.",
                    """
                    Column {
                        SimpleText(text = "start", style = { align(alignHorizontallyToStart()) })
                        SimpleText(text = "end", style = { align(alignHorizontallyToEnd()) })
                    }
                    Row {
                        SimpleText(text = "top", style = { align(alignVerticallyToTop()) })
                        SimpleText(text = "bottom", style = { align(alignVerticallyToBottom()) })
                    }
                    """
                ) {
                    DemoLine {
                        Column(
                            style = { size(width = weightHorizontally(1f), height = wrapVertically()); clip(themeShape(themeShapeMedium())); background(color(themeColorSurfaceContainerHighest())); padding(8) },
                            arrangement = arrangeVerticallySpacedBy(6)
                        ) {
                            DemoBlock("center", style = { align(alignHorizontallyToCenter()) })
                            DemoBlock("end", style = { align(alignHorizontallyToEnd()) })
                        }
                        Row(
                            style = { size(width = weightHorizontally(1f), height = fixedVertically(120)); clip(themeShape(themeShapeMedium())); background(color(themeColorSurfaceContainerHighest())); padding(8) }
                        ) {
                            DemoBlock("top", style = { align(alignVerticallyToTop()) })
                            DemoBlock("mid", style = { align(alignVerticallyToCenter()) })
                            DemoBlock("bottom", style = { align(alignVerticallyToBottom()) })
                        }
                    }
                },
                variant(
                    "matchParentSize: a scrim over an image",
                    "The Box is as tall as the picture block only; the gradient tile matches that size without enlarging it, and the label is aligned to the bottom start over the gradient. With size(fillVertically()) the scrim would try to take the height of the whole parent instead.",
                    """
                    Box(style = { size(width = fillHorizontally(), height = fixedVertically(140)) }) {
                        Box(style = { matchParentSize(); background(color(themeColorPrimary())) }) { }
                        Box(
                            style = {
                                matchParentSize()
                                background(verticalGradient(0f to color(themeColorScrim(), alpha = 0f), 1f to color(themeColorScrim())))
                            }
                        ) { }
                        SimpleText(text = "Trail backpack", style = { align(alignToBottomStart()); margin(16) })
                    }
                    """
                ) {
                    Box(style = { size(width = fillHorizontally(), height = fixedVertically(140)); clip(themeShape(themeShapeMedium())) }) {
                        Box(style = { matchParentSize(); background(color(themeColorPrimary())) }) { }
                        Box(
                            style = {
                                matchParentSize()
                                background(verticalGradient(0f to color(themeColorScrim(), alpha = 0f), 1f to color(themeColorScrim())))
                            }
                        ) { }
                        SimpleText(text = "Trail backpack", typography = typographyTitleMedium(), color = color(themeColorOnPrimary()), style = { align(alignToBottomStart()); margin(16) })
                    }
                },
                variant(
                    "zIndex: who is on top",
                    "Three circles pulled over each other with translate. Without zIndex the last one covers the others. With 3, 2 and 1 the first is on top, and the order flips without moving anything in the tree.",
                    """
                    Box(style = { size(width = fixedHorizontally(64), height = fixedVertically(64)); zIndex(3f) }) { }
                    Box(style = { size(width = fixedHorizontally(64), height = fixedVertically(64)); translate(x = -30); zIndex(2f) }) { }
                    Box(style = { size(width = fixedHorizontally(64), height = fixedVertically(64)); translate(x = -60); zIndex(1f) }) { }
                    """
                ) {
                    DemoStack {
                        listOf("Declaration order: the last one wins" to listOf(0f, 0f, 0f), "zIndex 3, 2, 1: the first one wins" to listOf(3f, 2f, 1f)).forEach { (label, zs) ->
                            DemoNote(label)
                            Row(style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                                listOf(themeColorPrimary(), themeColorSecondary(), themeColorTertiary()).forEachIndexed { index, tone ->
                                    Box(
                                        alignment = alignToCenter(),
                                        style = {
                                            size(width = fixedHorizontally(64), height = fixedVertically(64))
                                            translate(x = -30 * index)
                                            zIndex(zs[index])
                                            clip(circleShape())
                                            background(color(tone))
                                            border(color = color(themeColorSurface()), thickness = 3, radius = radius(32, 32, 32, 32))
                                        }
                                    ) {
                                        SimpleText(text = "${index + 1}", typography = typographyTitleMedium(), color = color(themeColorOnPrimary()))
                                    }
                                }
                            }
                        }
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "zIndex only compares siblings of the same parent. A tile cannot be drawn over a tile that lives in another branch of the tree.",
                ShowroomCalloutKind.INFO to "A tile with align that is not inside a Box, Column or Row keeps its normal position. A Row child with alignToCenter() does nothing: use alignVerticallyToCenter() there.",
                ShowroomCalloutKind.TIP to "To put a badge on a corner, a Box with the content as the first child and the badge as the second, aligned to the corner and pulled out with a negative translate."
            )
        ),
    ),
    related = listOf(ShowroomRelation("Box", ShowroomKind.TILE, "The parent that align and matchParentSize are meant for."))
)

val ratioPage = stylePage(
    id = "style_aspect_ratio",
    group = STYLE_LAYOUT_GROUP,
    icon = STYLE_LAYOUT_ICON,
    title = "Aspect ratio",
    summary = "Keeps a tile in a proportion, so its height follows its width or the other way around.",
    sections = listOf(
        section(
            "What it is",
            "aspectRatio(ratio) fixes width divided by height: 1f is a square, 16f / 9f a widescreen frame. It is resolved right after size, so the size decides which dimension is known and the ratio fills in the other one: a tile that fills the width and wraps the height gets its height from the ratio.",
            "If both width and height are fixed, size decides and the ratio does nothing. A ratio of zero or less is ignored, and there is no effect together with matchParentSize."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "DSL" to 230, "Parameters" to 220, "What it does" to 260,
                rows = listOf(
                    listOf("aspectRatio(ratio)", "ratio: Float, width / height", "The height follows the width: a fill-width tile with ratio 16f / 9f is always a widescreen frame."),
                    listOf("aspectRatio(ratio, matchHeightConstraintsFirst = true)", "matchHeightConstraintsFirst: Boolean? = null (false)", "Resolves the height constraints first, so a tile whose height is the open one gets its width from the height."),
                )
            )
        ),
        DocPageSection(
            title = "Aspect ratio on real tiles",
            variants = listOf(
                variant(
                    "Three ratios on the same width",
                    "Three boxes that share the row. They have the same width and different aspect ratios, so their heights differ: the square is the tallest, the widescreen one the shortest.",
                    """
                    Row {
                        Box(style = { size(width = weightHorizontally(1f)); aspectRatio(1f) }) { }
                        Box(style = { size(width = weightHorizontally(1f)); aspectRatio(4f / 3f) }) { }
                        Box(style = { size(width = weightHorizontally(1f)); aspectRatio(16f / 9f) }) { }
                    }
                    """
                ) {
                    DemoLine {
                        listOf("1f" to 1f, "4f / 3f" to 4f / 3f, "16f / 9f" to 16f / 9f).forEach { (label, ratio) ->
                            DemoBlock(label, style = { size(width = weightHorizontally(1f), height = wrapVertically()); aspectRatio(ratio) })
                        }
                    }
                },
                variant(
                    "A responsive cover",
                    "A cover that is always 16:9 whatever the window width. Resize the window: the height follows. This is the usual way to reserve the room of an image before it loads, so nothing jumps when it arrives.",
                    """
                    AsyncImage(
                        model = urlImageModel(url),
                        style = {
                            size(width = fillHorizontally(), height = wrapVertically())
                            aspectRatio(16f / 9f)
                        }
                    )
                    """
                ) {
                    DemoBlock("16 : 9 cover", style = { size(width = fillHorizontally(max = 560), height = wrapVertically()); aspectRatio(16f / 9f) })
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Fixed width plus fixed height ignores the ratio. Leave one of the two open (fill or wrap) for the ratio to have something to compute.",
                ShowroomCalloutKind.TIP to "An avatar that must be a circle: a fixed width, aspectRatio(1f) and clip(circleShape()). It stays round if the width changes."
            )
        ),
    )
)

val insetsPage = stylePage(
    id = "style_window_insets",
    group = STYLE_LAYOUT_GROUP,
    icon = STYLE_LAYOUT_ICON,
    title = "Window insets",
    summary = "Keeps content out from under the status bar, the navigation bar, the keyboard and display cutouts.",
    sections = listOf(
        section(
            "What it is",
            "Apps draw edge to edge, so the system bars and the keyboard float over your content. windowInsets tells a tile to pad itself by the size of one of those system areas, like Compose Modifier.windowInsetsPadding. It is the first step of the application order, so every later step, margin and size included, works inside the safe area it leaves.",
            "Only one inset type fits in a style block, and a second call replaces the first. To cover the status bar and the navigation bar together use windowInsetsSystemBars(). Where the platform reports no such inset, a desktop window without a title bar for example, the padding is zero and nothing changes."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "DSL" to 260, "Compose equivalent" to 190, "Use it for" to 260,
                rows = listOf(
                    listOf("windowInsets(windowInsetsSystemBars())", "WindowInsets.systemBars", "The root container of a screen: clear of the status bar and the navigation or gesture bar."),
                    listOf("windowInsets(windowInsetsStatusBar())", "WindowInsets.statusBars", "A header that must sit under the clock and battery, with a bottom edge of its own."),
                    listOf("windowInsets(windowInsetsNavigationBar())", "WindowInsets.navigationBars", "A bottom bar that should clear the gesture area."),
                    listOf("windowInsets(windowInsetsIme())", "WindowInsets.ime", "A text field at the bottom: the tile rises with the keyboard, so what the user types stays visible."),
                    listOf("windowInsets(windowInsetsDisplayCutout())", "WindowInsets.displayCutout", "Landscape content that must avoid a camera notch."),
                    listOf("windowInsets(windowInsetsCaptionBar())", "WindowInsets.captionBar", "Desktop windows with a custom title bar."),
                    listOf("windowInsets(windowInsetsWaterfall())", "WindowInsets.waterfall", "Curved-edge displays, where content near the sides is cut off."),
                )
            )
        ),
        DocPageSection(
            title = "Window insets on real tiles",
            variants = listOf(
                variant(
                    "With and without the inset",
                    "Two hand-drawn phones with the same content. In the first one the title row sits under the status bar. In the second the column carries windowInsets(windowInsetsSystemBars()), which here is the same as padding it by the height of both bars.",
                    """
                    Column(
                        style = {
                            size(width = fillHorizontally(), height = fillVertically())
                            windowInsets(windowInsetsSystemBars())
                        }
                    ) {
                        SimpleText(text = "Title row")
                    }
                    """
                ) {
                    DemoLine {
                        PhoneMock("No insets: the title is under the bar", false)
                        PhoneMock("With the system bars inset", true)
                    }
                },
                variant(
                    "A screen with a list and a field: the keyboard case",
                    "The root takes the system bars; the field row takes the keyboard. The list in the middle weighs 1, so it gives up space when the keyboard rises, and the field is never covered. Both calls live on different tiles because each style block holds one inset.",
                    """
                    Column(style = { size(width = fillHorizontally(), height = fillVertically()); windowInsets(windowInsetsSystemBars()) }) {
                        LazyColumn(style = { size(width = fillHorizontally(), height = weightVertically(1f)) }) { }
                        Row(style = { size(width = fillHorizontally(), height = wrapVertically()); windowInsets(windowInsetsIme()) }) { }
                    }
                    """
                ),
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Do not put windowInsets on every nested tile: each one pads again and the space doubles. Apply it on the root container, or on the one bar that needs it.",
                ShowroomCalloutKind.INFO to "Screens built with the usual scaffold tiles (TopAppBar, NavigationBar) handle their own insets. windowInsets is for the tiles you assemble by hand.",
                ShowroomCalloutKind.TIP to "The keyboard inset only moves things if the tile is below the keyboard. A text field at the top of a screen is not affected."
            )
        ),
    )
)

private fun dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope.PhoneMock(label: String, withInsets: Boolean) {
    Column(
        style = { size(width = weightHorizontally(1f), height = wrapVertically()); margin(horizontal = 0, vertical = 0) },
        arrangement = arrangeVerticallySpacedBy(6)
    ) {
        Box(
            style = {
                size(width = fixedHorizontally(150), height = fixedVertically(230))
                clip(roundedCornerShape(all = 20))
                background(color(themeColorSurfaceContainerHighest()))
                border(color = color(themeColorOutline()), thickness = 2, radius = radius(20, 20, 20, 20))
            }
        ) {
            Box(
                alignment = alignToCenter(),
                style = { size(width = fillHorizontally(), height = fixedVertically(26)); align(alignToTopCenter()); background(color(themeColorOutlineVariant())); zIndex(1f) }
            ) { SimpleText(text = "status bar", typography = typographyLabelLarge()) }
            Box(
                alignment = alignToCenter(),
                style = { size(width = fillHorizontally(), height = fixedVertically(22)); align(alignToBottomCenter()); background(color(themeColorOutlineVariant())); zIndex(1f) }
            ) { SimpleText(text = "navigation bar", typography = typographyLabelLarge()) }
            Column(
                style = {
                    size(width = fillHorizontally(), height = fillVertically())
                    if (withInsets) padding(top = 26, bottom = 22)
                },
                arrangement = arrangeVerticallySpacedBy(6)
            ) {
                DemoBlock("Title row")
                DemoBlock("Content", container = themeColorSecondaryContainer(), content = themeColorOnSecondaryContainer())
            }
        }
        SimpleText(text = label, typography = typographyLabelLarge(), color = color(themeColorOnSurfaceVariant()), style = { size(width = fixedHorizontally(150), height = wrapVertically()) })
    }
}
