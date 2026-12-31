package dev.catbit.mosaic.sample.server.endpoints.screen.screens.style

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPage
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocTable
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocTableColumn
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSurface
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOutline
import dev.catbit.mosaic.server.builder.color.themeColorOutlineVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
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
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.radius
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeMedium
import dev.catbit.mosaic.server.builder.style.verticalGradient
import dev.catbit.mosaic.server.builder.text.boldFontWeight
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlexBox
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Grid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexWrap
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridColumnFraction
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyLabelLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

const val STYLE_LAYOUT_GROUP = "Layout"
const val STYLE_LAYOUT_ICON = "space_dashboard"

fun table(vararg columns: Pair<String, Int>, rows: List<List<String>>) =
    DocTable(columns.map { DocTableColumn(it.first, it.second) }, rows)

fun stylePage(
    id: String,
    group: String,
    icon: String,
    title: String,
    summary: String,
    sections: List<DocPageSection>,
    related: List<ShowroomRelation> = emptyList(),
) = DocPage(
    id = id,
    hubTitle = "Style",
    groupTitle = group,
    groupIcon = icon,
    title = title,
    summary = summary,
    sections = sections,
    related = related,
)

fun section(title: String, vararg paragraphs: String) = DocPageSection(title = title, paragraphs = paragraphs.toList())

val sizePage = stylePage(
    id = "style_size",
    group = STYLE_LAYOUT_GROUP,
    icon = STYLE_LAYOUT_ICON,
    title = "Size",
    summary = "How wide and how tall a tile is: fill the parent, wrap the content, a fixed value, or a share of what is left.",
    sections = listOf(
        section(
            "What it is",
            "size(width, height) decides the space a tile asks of its parent. Width takes a horizontal behavior and height a vertical one; they are different types, so a height behavior can never end up in the width by mistake. It is step 3 of the application order, after windowInsets and margin and before aspectRatio, which is resolved on top of it.",
            "A style with no size() call is wrapHorizontally() by wrapVertically(): the tile is as big as its content. Calling size() with no arguments is a different thing: the parameters default to fillHorizontally() and wrapVertically(). The two defaults surprise people, so write the behavior you mean.",
            "Four behaviors work anywhere: fill, wrap and fixed, plus the max cap on fill. Weight, span, flex and fillRowHeight are tied to one kind of parent. In any other parent they do nothing and nothing fails: the tile just takes the space it would take without them."
        ),
        DocPageSection(
            title = "Reference",
            table = table(
                "DSL" to 230, "Parameters" to 170, "What it does" to 290,
                rows = listOf(
                    listOf("fillHorizontally(max)", "max: Int? = null, in dp", "Takes all the width the parent offers. With max, stops growing at that many dp (Compose fillMaxWidth plus widthIn(max))."),
                    listOf("fillVertically(max)", "max: Int? = null, in dp", "Takes all the height the parent offers, optionally capped. Inside a scrolling parent the height is unbounded, so fill has nothing to fill."),
                    listOf("wrapHorizontally()\nwrapVertically()", "none", "Takes only what the content needs. This is what a style without size() does."),
                    listOf("fixedHorizontally(value)\nfixedVertically(value)", "value: Int, in dp", "Exactly that many dp. The content is cut or overflows if it does not fit; avoid it for text."),
                    listOf("weightHorizontally(value)", "value: Float", "A share of the width a Row has left after its fixed and wrapped children. Only inside Row and FlowRow."),
                    listOf("weightVertically(value)", "value: Float", "A share of the height a Column has left. Only inside Column."),
                    listOf("spanHorizontally(n)\nspanVertically(n)", "n: Int, in tracks", "The cell covers n columns or n rows of a Grid, or both when used together. It sizes the cell, not what you draw inside it."),
                    listOf("fillRowHeight(fraction)", "fraction: Float = 1f", "A fraction of the height of the line a FlowRow child landed in. Only inside FlowRow."),
                    listOf("flexHorizontally(grow, shrink, basis, alignSelf, order)", "grow, shrink: Float?\nbasis: auto, fixed(dp) or fraction(0..1)\nalignSelf: auto, start, center, end, stretch, baseline\norder: Int?", "The Flexbox model for a child of FlexBox: the basis is the starting width, grow shares the extra space and shrink gives space back when the line is tight. Only inside FlexBox."),
                )
            )
        ),
        DocPageSection(
            title = "Each behavior on real tiles",
            variants = listOf(
                variant(
                    "Fill, with and without a cap",
                    "The first button takes the whole width. The second one stops at 240 dp: on a phone it looks the same, on a wide window it stays readable instead of stretching across the screen.",
                    """
                    Button(text = "fillHorizontally()", style = { size(width = fillHorizontally()) })
                    Button(text = "fillHorizontally(max = 240)", style = { size(width = fillHorizontally(max = 240)) })
                    """
                ) {
                    DemoStack {
                        Button(text = "fillHorizontally()", style = { size(width = fillHorizontally(), height = wrapVertically()) })
                        Button(text = "fillHorizontally(max = 240)", buttonType = filledTonalButton(), style = { size(width = fillHorizontally(max = 240), height = wrapVertically()) })
                    }
                },
                variant(
                    "Wrap and fixed",
                    "wrap hugs the label. fixed ignores the content: 160 by 64 dp whatever is inside, which is right for an icon slot or a thumbnail and wrong for a label that may be translated.",
                    """
                    Button(text = "wrapHorizontally()", style = { size(width = wrapHorizontally()) })
                    Button(
                        text = "160 x 64",
                        style = {
                            size(width = fixedHorizontally(160), height = fixedVertically(64))
                        }
                    )
                    """
                ) {
                    DemoStack {
                        Button(text = "wrapHorizontally()", buttonType = filledTonalButton(), style = { size(width = wrapHorizontally(), height = wrapVertically()) })
                        Button(text = "160 x 64", style = { size(width = fixedHorizontally(160), height = fixedVertically(64)) })
                    }
                },
                variant(
                    "Weight in a Row: the list-row pattern",
                    "A fixed leading block, a text block that takes whatever is left, and a wrapped trailing value. The weighted block absorbs the width, so a long title wraps inside it instead of pushing the amount out of the screen.",
                    """
                    Row(alignment = alignVerticallyToCenter()) {
                        Box(style = { size(width = fixedHorizontally(40), height = fixedVertically(40)) }) { }
                        Column(style = { size(width = weightHorizontally(1f)); margin(horizontal = 12) }) {
                            SimpleText(text = "A title that is long enough to wrap onto a second line")
                        }
                        SimpleText(text = "R${'$'} 480")
                    }
                    """
                ) {
                    DemoFrame {
                        Row(
                            style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 12, vertical = 12) },
                            alignment = alignVerticallyToCenter()
                        ) {
                            Box(
                                style = {
                                    size(width = fixedHorizontally(40), height = fixedVertically(40))
                                    clip(circleShape())
                                    background(color(themeColorTertiaryContainer()))
                                }
                            ) { }
                            Column(style = { size(width = weightHorizontally(1f), height = wrapVertically()); margin(horizontal = 12) }) {
                                SimpleText(text = "A title that is long enough to wrap onto a second line", typography = typographyTitleMedium())
                            }
                            SimpleText(text = "R$ 480", typography = typographyTitleMedium(), fontWeight = boldFontWeight())
                        }
                    }
                },
                variant(
                    "Weight 1 and weight 2",
                    "The remaining width is divided in proportion to the weights: the second child gets twice the first. The values are ratios, not percentages.",
                    """
                    Row {
                        Button(text = "weight 1", style = { size(width = weightHorizontally(1f)) })
                        Button(text = "weight 2", style = { size(width = weightHorizontally(2f)) })
                    }
                    """
                ) {
                    Row(
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        arrangement = arrangeHorizontallySpacedBy(8)
                    ) {
                        Button(text = "weight 1", buttonType = filledTonalButton(), style = { size(width = weightHorizontally(1f), height = wrapVertically()) })
                        Button(text = "weight 2", style = { size(width = weightHorizontally(2f), height = wrapVertically()) })
                    }
                },
                variant(
                    "Span in a Grid",
                    "The Grid has three equal columns. The first cell spans two of them. Note the colored tile inside the spanning cell: it fills the cell, because the span only sizes the cell.",
                    """
                    Grid(columns = List(3) { gridColumnFraction(1f / 3) }, rows = emptyList()) {
                        Box(style = { size(width = spanHorizontally(2), height = fixedVertically(48)) }) {
                            Box(style = { size(width = fillHorizontally(), height = fillVertically()); background(color(themeColorPrimaryContainer())) }) { }
                        }
                        Box(style = { size(width = fillHorizontally(), height = fixedVertically(48)) }) { }
                    }
                    """
                ) {
                    Grid(
                        columns = List(3) { gridColumnFraction(1f / 3) },
                        rows = emptyList(),
                        style = { size(width = fillHorizontally(), height = wrapVertically()) }
                    ) {
                        Box(style = { size(width = spanHorizontally(2), height = fixedVertically(48)) }) {
                            DemoBlock("span 2", style = { size(width = fillHorizontally(), height = fillVertically()) })
                        }
                        Box(style = { size(width = fillHorizontally(), height = fixedVertically(48)) }) {
                            DemoBlock("1", container = themeColorTertiaryContainer(), content = themeColorOnTertiaryContainer(), style = { size(width = fillHorizontally(), height = fillVertically()) })
                        }
                        Box(style = { size(width = fillHorizontally(), height = fixedVertically(48)) }) {
                            DemoBlock("1", container = themeColorSecondaryContainer(), content = themeColorOnSecondaryContainer(), style = { size(width = fillHorizontally(), height = fillVertically()) })
                        }
                        Box(style = { size(width = spanHorizontally(2), height = fixedVertically(48)) }) {
                            DemoBlock("span 2", container = themeColorSecondaryContainer(), content = themeColorOnSecondaryContainer(), style = { size(width = fillHorizontally(), height = fillVertically()) })
                        }
                    }
                },
                variant(
                    "Flex: basis, grow and wrapping",
                    "A wrapping FlexBox where every child starts at 150 dp and grows to share the line. When the window is narrower than three of them, the line breaks and each line is shared again. Resize the window to see it.",
                    """
                    FlexBox(wrap = flexWrap(), columnGap = 8, rowGap = 8) {
                        repeat(3) {
                            Box(
                                style = {
                                    size(
                                        width = flexHorizontally(grow = 1f, basis = flexBasisFixed(150)),
                                        height = fixedVertically(48)
                                    )
                                }
                            ) { }
                        }
                    }
                    """
                ) {
                    FlexBox(
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        wrap = flexWrap(),
                        columnGap = 8,
                        rowGap = 8
                    ) {
                        listOf("one", "two", "three").forEach { label ->
                            Box(style = { size(width = flexHorizontally(grow = 1f, basis = flexBasisFixed(150)), height = fixedVertically(48)) }) {
                                DemoBlock(label, style = { size(width = fillHorizontally(), height = fillVertically()) })
                            }
                        }
                    }
                },
            )
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "fillVertically() inside a scrolling parent (LazyColumn, a scrolled Column) has no bounded height to fill. Give the child a fixed height or let it wrap.",
                ShowroomCalloutKind.INFO to "weight, span, flex and fillRowHeight silently do nothing outside their parent. If a weight seems ignored, check that the direct parent is a Row (horizontal) or a Column (vertical).",
                ShowroomCalloutKind.TIP to "For a readable content column use fillHorizontally(max = 560..840): it is full width on a phone and centered by its parent on a tablet or desktop."
            )
        ),
    ),
    related = listOf(
        ShowroomRelation("Row", ShowroomKind.TILE, "Where weightHorizontally shares the width."),
        ShowroomRelation("Grid", ShowroomKind.TILE, "Where spanHorizontally and spanVertically apply."),
        ShowroomRelation("FlexBox", ShowroomKind.TILE, "Where flexHorizontally applies."),
        ShowroomRelation("FlowRow", ShowroomKind.TILE, "Where fillRowHeight applies.")
    )
)
