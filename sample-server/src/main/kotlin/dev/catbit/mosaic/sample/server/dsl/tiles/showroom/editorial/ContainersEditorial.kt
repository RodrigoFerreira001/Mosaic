package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.EvaluateData
import dev.catbit.mosaic.server.builder.event.builders.data.incomingData
import dev.catbit.mosaic.server.builder.event.builders.data.isNotBlank
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToCenter
import dev.catbit.mosaic.server.builder.placement.alignToBottomStart
import dev.catbit.mosaic.server.builder.placement.alignToBottomCenter
import dev.catbit.mosaic.server.builder.placement.alignToBottomEnd
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.alignToCenterEnd
import dev.catbit.mosaic.server.builder.placement.alignToCenterStart
import dev.catbit.mosaic.server.builder.placement.alignToTopCenter
import dev.catbit.mosaic.server.builder.placement.alignToTopEnd
import dev.catbit.mosaic.server.builder.placement.alignToTopStart
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeSpaceBetween
import dev.catbit.mosaic.server.builder.placement.arrangeToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallyToTop
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.badges.Badge
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.chips.AssistChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.FilterChip
import dev.catbit.mosaic.server.builder.tile.builders.grouping.AdaptiveVisibility
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Card
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlexBox
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Grid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.grouping.SelectionContainer
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Shimmer
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Surface
import dev.catbit.mosaic.server.builder.tile.builders.grouping.elevatedCard
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexJustifyCenter
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexJustifyEnd
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexJustifySpaceAround
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexJustifySpaceBetween
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexJustifySpaceEvenly
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexJustifyStart
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexWrap
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridColumnFixed
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridColumnFlexible
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridColumnFraction
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridRowFixed
import dev.catbit.mosaic.server.builder.tile.builders.grouping.gridRowAuto
import dev.catbit.mosaic.server.builder.tile.builders.grouping.outlinedCard
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleFromMedium
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleUntilMedium
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.text.centerTextAlign
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyHeadlineSmall
import dev.catbit.mosaic.server.builder.typography.typographyLabelLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleSmall

internal fun containersEditorial() = mapOf(
    "Column" to columnEditorial(),
    "Row" to rowEditorial(),
    "Box" to boxEditorial(),
    "Card" to cardEditorial(),
    "Surface" to surfaceEditorial(),
    "SelectionContainer" to selectionEditorial(),
    "Shimmer" to shimmerEditorial(),
    "FlexBox" to flexBoxEditorial(),
    "FlowRow" to flowRowEditorial(),
    "Grid" to gridEditorial(),
    "AdaptiveVisibility" to adaptiveEditorial(),
)

private const val TERM = "<||>"

private fun EventSchemaBuilderScope.filterOnTyping(listId: String) {
    EvaluateData(
        trigger = EventTriggers.onTextChanged(),
        expression = incomingData().isNotBlank(),
        events = {
            UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update(listId, mappedIncomingTileUpdateData("filterChildrenByTerm" to TERM)) })
            UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update(listId, inlineTileUpdateData("filterChildrenByTerm" to null)) })
        }
    )
}

private fun columnEditorial() = ShowroomEditorial(
    summary = "A vertical stack of tiles with spacing, alignment, optional scrolling and a built-in term filter.",
    overview = "Column stacks its `tiles` vertically, spaced by `arrangement` and aligned horizontally by `alignment`. With `scrollable` true it scrolls, but every child is composed at once, so it is for short content; " +
        "long lists belong to LazyColumn. `filterChildrenByTerm` renders only the children whose `searchableTerms` contain the term, which turns a column into a live filter with no server round trip.\n\n" +
        "Column is the tile you reach for most. The directory below is the typical case: rows built from the same pieces, a field that filters them as the user types, and a way back to the full list.",
    use = listOf("Any vertical layout of a handful of tiles.", "A short scrollable form or settings page.", "A small directory filtered by a search field.", "A container that takes OnClick or OnScrolled."),
    avoid = listOf("Hundreds of children: LazyColumn.", "A grid of cells: Grid or LazyVerticalGrid.", "Overlapping tiles: Box.", "A wrapping row of chips: FlowRow."),
    mainDemo = {
        Column(arrangement = arrangeVerticallySpacedBy(4), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
            contacts.take(3).forEachIndexed { i, c -> contactRow(c, i) }
        }
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "A team directory filtered as you type",
            scenario = "Eight people, each row with an avatar, a name and a role. Typing a name or a role filters the rows live, with no request. Clearing the field, or pressing Show everyone, removes the filter, " +
                "and a field that holds only spaces counts as empty, so the list can always be brought back.",
            code = """
                TextField(
                    label = "Search the team",
                    events = {
                        EvaluateData(
                            trigger = EventTriggers.onTextChanged(),
                            expression = incomingData().isNotBlank(),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("team", mappedIncomingTileUpdateData("filterChildrenByTerm" to "<||>")) })
                                UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("team", inlineTileUpdateData("filterChildrenByTerm" to null)) })
                            }
                        )
                    }
                )
                Column(id = "team") {
                    Row(searchableTerms = listOf("Ana Martins", "Product designer")) { /* avatar and texts */ }
                }
            """,
            demo = {
                TextField(id = "col_q", label = "Search the team", style = { size(width = fillHorizontally(), height = wrapVertically()) }, events = { filterOnTyping("col_team") })
                Column(id = "col_team", arrangement = arrangeVerticallySpacedBy(2), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    contacts.forEachIndexed { i, c -> contactRow(c, i) }
                }
                Button(text = "Show everyone", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("col_q", "value", ""), FieldUpdate("col_team", "filterChildrenByTerm", "")) })
            }
        ),
    ),
    related = listOf(
        tileRelation("LazyColumn", "The virtualized list"),
        tileRelation("Row", "The horizontal stack"),
        tileRelation("Box", "Stacked tiles"),
        tileRelation("TextField", "The filter input"),
        eventRelation("UpdateTiles", "Patch `filterChildrenByTerm`"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`scrollable` composes every child at once. Use LazyColumn for long lists."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "`filterChildrenByTerm` matches each child's `searchableTerms`. Patch it to null or an empty string to show everything."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "A filter that matches nothing leaves the column empty. Say so with a line under the list when your data can produce that."),
    ),
    replacesVariations = true,
    variations = {
        ShowroomSubheadingLocal("arrangement")
        ShowroomDemoCardLocal("The same three pills in a 140 dp column") {
            Row(arrangement = arrangeHorizontallySpacedBy(16), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                listOf("Top" to arrangeVerticallyToTop(), "Center" to arrangeToCenter(), "Space between" to arrangeSpaceBetween()).forEach { (label, arrangement) ->
                    Column(alignment = alignHorizontallyToCenter(), arrangement = arrangeVerticallySpacedBy(8), style = { size(width = weightHorizontally(1f), height = wrapVertically()) }) {
                        SimpleText(text = label, typography = typographyLabelLarge())
                        Column(
                            arrangement = arrangement,
                            alignment = alignHorizontallyToCenter(),
                            style = { size(width = fillHorizontally(), height = fixedVertically(140)); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(16)); padding(8) }
                        ) {
                            repeat(3) { pill(it) }
                        }
                    }
                }
            }
        }
    },
)

private fun TileSchemaBuilderScope.pill(index: Int) {
    val tints = listOf(themeColorPrimaryContainer(), themeColorSecondaryContainer(), themeColorTertiaryContainer())
    Box(
        alignment = alignToCenter(),
        style = { size(width = fixedHorizontally(72), height = fixedVertically(28)); background(color(tints[index % 3])); clip(roundedCornerShape(14)) }
    ) { SimpleText(text = "Item ${index + 1}", typography = typographyLabelLarge()) }
}

private fun rowEditorial() = ShowroomEditorial(
    summary = "A horizontal stack of tiles with spacing, alignment and optional scrolling.",
    overview = "Row lays its `tiles` out horizontally, spaced by `arrangement` and aligned vertically by `alignment`. A child with a horizontal weight takes the remaining width, which is how a line item keeps its price " +
        "at the end whatever the name's length. With `scrollable` true the row scrolls sideways and composes every child at once, so it suits a short strip such as categories.\n\nA strip of choices is a group: selecting one must unselect the others.",
    use = listOf("A line item: icon, text that grows and a value at the end.", "Icon and label pairs, toolbars.", "A short strip of chips.", "Two or three columns of content."),
    avoid = listOf("Long sideways lists: LazyRow.", "Items that must wrap: FlowRow.", "Overlap: Box.", "A grid: Grid."),
    mainDemo = {
        Row(arrangement = arrangeHorizontallySpacedBy(12), alignment = alignVerticallyToCenter(), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
            avatar("AM", 0)
            Column(arrangement = arrangeVerticallySpacedBy(2), style = { size(width = weightHorizontally(1f), height = wrapVertically()) }) {
                SimpleText(text = "Ana Martins", typography = typographyTitleSmall())
                SimpleText(text = "Product designer", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
            }
            Icon(icon = icon("chevron_right"))
        }
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "An order summary with prices at the end",
            scenario = "Three line items. The name column has a weight, so each price lines up at the right edge whatever the name length, and the total sits under a divider with the same structure.",
            code = """
                Row(alignment = alignVerticallyToCenter()) {
                    Column(style = { size(width = weightHorizontally(1f), height = wrapVertically()) }) {
                        SimpleText(text = "Trail backpack 30 L")
                        SimpleText(text = "Quantity 1")
                    }
                    SimpleText(text = "R${'$'} 289,90")
                }
            """,
            demo = {
                val lines = listOf(Triple("Trail backpack 30 L", "Quantity 1", "R$ 289,90"), Triple("Insulated bottle", "Quantity 2", "R$ 118,00"), Triple("Headlamp", "Quantity 1", "R$ 94,50"))
                Column(arrangement = arrangeVerticallySpacedBy(12), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    lines.forEach { (name, qty, price) ->
                        Row(arrangement = arrangeHorizontallySpacedBy(12), alignment = alignVerticallyToCenter(), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                            Column(arrangement = arrangeVerticallySpacedBy(2), style = { size(width = weightHorizontally(1f), height = wrapVertically()) }) {
                                SimpleText(text = name, typography = typographyTitleSmall())
                                SimpleText(text = qty, typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                            }
                            SimpleText(text = price, typography = typographyTitleSmall())
                        }
                    }
                    Row(arrangement = arrangeHorizontallySpacedBy(12), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                        SimpleText(text = "Total", typography = typographyTitleMedium(), style = { size(width = weightHorizontally(1f), height = wrapVertically()) })
                        SimpleText(text = "R$ 502,40", typography = typographyTitleMedium())
                    }
                }
            }
        ),
        ShowroomUseCase(
            title = "A scrollable strip of single-choice categories",
            scenario = "Six category chips in a scrollable Row. Choosing one patches `selected` on every chip and writes the choice below, so exactly one is selected at any time, and choosing the selected one again keeps it. Reset selects All.",
            code = """
                Row(scrollable = true) {
                    FilterChip(id = "c_all", text = "All", selected = true, events = { /* select this, unselect the rest */ })
                    FilterChip(id = "c_work", text = "Work", selected = false)
                }
            """,
            demo = {
                val cats = listOf("All", "Work", "Home", "Travel", "Health", "Money")
                fun choose(index: Int): List<FieldUpdate> = cats.mapIndexed { i, c -> FieldUpdate("row_$c", "selected", i == index) } + FieldUpdate("row_line", "text", "Showing ${cats[index]}")
                Row(arrangement = arrangeHorizontallySpacedBy(8), scrollable = true, style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    cats.forEachIndexed { i, c ->
                        FilterChip(id = "row_$c", text = c, selected = i == 0, events = {
                            patch(EventTriggers.onCheck(), *choose(i).toTypedArray())
                            patch(EventTriggers.onUncheck(), *choose(i).toTypedArray())
                        })
                    }
                }
                SimpleText(id = "row_line", text = "Showing All", typography = typographyBodyLarge())
                Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), *choose(0).toTypedArray()) })
            }
        ),
    ),
    related = listOf(
        tileRelation("Column", "The vertical stack"),
        tileRelation("LazyRow", "A virtualized row"),
        tileRelation("FlowRow", "A row that wraps"),
        tileRelation("FilterChip", "The strip's items"),
        eventRelation("UpdateTiles", "Patch `selected`"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "A child with a horizontal weight shares the free width. Without one, the children keep their own width and the row has no stretch."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`scrollable` composes every child at once. Use LazyRow for long strips."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "A chip tapped while selected unchecks itself. Handle OnUncheck as well, or the group can end with none selected."),
    ),
    replacesVariations = true,
)

private fun boxEditorial() = ShowroomEditorial(
    summary = "Stacks its children on top of each other, all positioned by one alignment.",
    overview = "Box paints its `tiles` in declaration order, later children above earlier ones, and positions every child by `alignment`. That makes it the tile for overlays: a control on a picture, a caption over a " +
        "photo, a dot on an icon. It takes OnClick and OnLongPress when declared and is not interactive otherwise.\n\nOne alignment serves all children, so a layout with several anchors nests boxes: an outer box " +
        "holds the picture and one inner box per anchor, each filling the outer one. The photo card below uses exactly that.",
    use = listOf("A control on top of a picture.", "A caption anchored to a corner.", "A dot or badge over an icon.", "Any overlap."),
    avoid = listOf("A plain vertical or horizontal layout: Column or Row.", "Children that must not overlap.", "A scrolling container.", "A grid."),
    mainDemo = {
        Box(alignment = alignToTopEnd(), style = { size(width = fixedHorizontally(56), height = fixedVertically(56)) }) {
            Icon(icon = icon("mail"), style = { size(width = fixedHorizontally(40), height = fixedVertically(40)) })
            Badge(content = "3")
        }
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "A photo card with a caption and a save button",
            scenario = "The picture fills the card. One inner box anchors the caption at the bottom start and another anchors the heart at the top end. Tapping the heart swaps it for the filled one and writes Saved, " +
                "tapping the filled heart swaps it back and writes Removed, and the line starts as Not saved, so it is never blank.",
            code = """
                Box(alignment = alignToTopStart(), style = { size(width = fillHorizontally(max = 360), height = fixedVertically(220)) }) {
                    AsyncImage(model = urlImageModel(url), contentScale = cropContentScale(), style = { size(width = fillHorizontally(), height = fillVertically()) })
                    Box(alignment = alignToBottomStart(), style = { size(width = fillHorizontally(), height = fillVertically()) }) { /* caption */ }
                    Box(alignment = alignToTopEnd(), style = { size(width = fillHorizontally(), height = fillVertically()) }) { /* heart */ }
                }
            """,
            demo = {
                Column(arrangement = arrangeVerticallySpacedBy(8), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    Box(alignment = alignToTopStart(), style = { size(width = fillHorizontally(max = 360), height = fixedVertically(220)); clip(roundedCornerShape(24)) }) {
                        photo(10, 360, 220, "Serra da Mantiqueira", style = { size(width = fillHorizontally(), height = fillVertically()) })
                        Box(alignment = alignToBottomStart(), style = { size(width = fillHorizontally(), height = fillVertically()) }) {
                            Box(style = { padding(12) }) { captionOverlay("Serra da Mantiqueira", "3 days, moderate") }
                        }
                        Box(alignment = alignToTopEnd(), style = { size(width = fillHorizontally(), height = fillVertically()) }) {
                            IconButton(
                                id = "box_heart_off",
                                icon = icon("favorite_border"),
                                events = { patch(EventTriggers.onClick(), hidden("box_heart_off"), shown("box_heart_on"), FieldUpdate("box_line", "text", "Saved")) }
                            )
                            IconButton(
                                id = "box_heart_on",
                                icon = icon("favorite"),
                                visibility = gone(),
                                events = { patch(EventTriggers.onClick(), shown("box_heart_off"), hidden("box_heart_on"), FieldUpdate("box_line", "text", "Removed")) }
                            )
                        }
                    }
                    SimpleText(id = "box_line", text = "Not saved", typography = typographyBodyLarge())
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("Badge", "The usual overlay"),
        tileRelation("AsyncImage", "The picture under the layers"),
        tileRelation("Surface", "A box with shape and color"),
        tileRelation("Card", "A card container"),
        eventRelation("UpdateTiles", "Swap two layers"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "Later children paint above earlier ones, and `alignment` applies to every child."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "For several anchors, nest one box per anchor and make each fill the outer box."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "A box with no OnClick or OnLongPress is not interactive, so taps reach what is under it."),
    ),
    replacesVariations = true,
    variations = {
        ShowroomSubheadingLocal("alignment")
        ShowroomDemoCardLocal("The nine positions, same dot in the same box") {
            Grid(
                columns = listOf(gridColumnFlexible(1f), gridColumnFlexible(1f), gridColumnFlexible(1f)),
                rows = listOf(gridRowAuto(), gridRowAuto(), gridRowAuto()),
                columnGap = 12,
                rowGap = 12,
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            ) {
                listOf(
                    "Top start" to alignToTopStart(), "Top center" to alignToTopCenter(), "Top end" to alignToTopEnd(),
                    "Center start" to alignToCenterStart(), "Center" to alignToCenter(), "Center end" to alignToCenterEnd(),
                    "Bottom start" to alignToBottomStart(), "Bottom center" to alignToBottomCenter(), "Bottom end" to alignToBottomEnd(),
                ).forEach { (label, alignment) ->
                    Column(alignment = alignHorizontallyToCenter(), arrangement = arrangeVerticallySpacedBy(6)) {
                        Box(alignment = alignment, style = { size(width = fillHorizontally(), height = fixedVertically(72)); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(12)); padding(8) }) {
                            Box(style = { size(width = fixedHorizontally(16), height = fixedVertically(16)); background(color(themeColorPrimary())); clip(circleShape()) }) { }
                        }
                        SimpleText(text = label, typography = typographyLabelLarge(), textAlign = centerTextAlign())
                    }
                }
            }
        }
    },
)

private fun cardEditorial() = ShowroomEditorial(
    summary = "The Material 3 card in three kinds: filled, elevated and outlined.",
    overview = "Card hosts its `tiles` in a column and picks the composable with `kind`: DEFAULT, ELEVATED or OUTLINED. Colors, shape, elevation and border can be overridden, `enabled` turns off the click, and a card " +
        "that declares OnClick or OnLongPress becomes clickable.\n\nA card is a summary of one thing: a trip, a product, an order. The first demo shows the three kinds with the same content so the difference is only the surface. " +
        "The booking card below it adds state: details that expand and a reservation that can be made and cancelled.",
    use = listOf("A group of related content with a clear boundary.", "A summary that expands or opens something.", "Items in a feed or in a grid.", "A selectable option with an outline."),
    avoid = listOf("A plain background: Surface or Box.", "Cards inside cards.", "A single line of text.", "A whole screen."),
    mainDemo = {
        Row(arrangement = arrangeHorizontallySpacedBy(16), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
            listOf("Filled" to dev.catbit.mosaic.server.builder.tile.builders.grouping.defaultCard(), "Elevated" to elevatedCard(), "Outlined" to outlinedCard()).forEachIndexed { i, (label, kind) ->
                Card(kind = kind, style = { size(width = weightHorizontally(1f), height = wrapVertically()) }) {
                    photo(11 + i, 240, 140, "Trip photo", style = { size(width = fillHorizontally(), height = fixedVertically(120)) })
                    Column(arrangement = arrangeVerticallySpacedBy(4), style = { padding(16) }) {
                        SimpleText(text = label, typography = typographyTitleMedium())
                        SimpleText(text = "Weekend in the mountains", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                    }
                }
            }
        }
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "A booking card with an itinerary and a reservation",
            scenario = "Show itinerary expands the day by day plan and the button becomes Hide itinerary through a second button, so it can be opened and closed repeatedly. Reserve writes Reserved for 4 nights, turns the Reserve button off " +
                "so it cannot be pressed twice, and shows Cancel reservation, which undoes it and enables Reserve again.",
            code = """
                Card(kind = outlinedCard()) {
                    AsyncImage(model = urlImageModel(url), contentScale = cropContentScale())
                    SimpleText(text = "Lençóis Maranhenses, 4 nights")
                    Column(id = "itinerary", visibility = gone()) { /* days */ }
                    Button(id = "reserve", text = "Reserve", events = { /* disable it, show Cancel */ })
                }
            """,
            demo = {
                Card(kind = outlinedCard(), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    photo(12, 640, 200, "Lençóis Maranhenses", style = { size(width = fillHorizontally(), height = fixedVertically(180)) })
                    Column(arrangement = arrangeVerticallySpacedBy(12), style = { padding(16) }) {
                        SimpleText(text = "Lençóis Maranhenses, 4 nights", typography = typographyTitleMedium())
                        SimpleText(text = "From R$ 2.480 per person", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                        Column(id = "card_itin", arrangement = arrangeVerticallySpacedBy(4), visibility = gone()) {
                            SimpleText(text = "Day 1: arrival in Barreirinhas", typography = typographyBodyMedium())
                            SimpleText(text = "Day 2: Lagoa Azul and Lagoa Bonita", typography = typographyBodyMedium())
                            SimpleText(text = "Day 3: boat trip on the Preguiças river", typography = typographyBodyMedium())
                            SimpleText(text = "Day 4: sunrise over the dunes and departure", typography = typographyBodyMedium())
                        }
                        Row(arrangement = arrangeHorizontallySpacedBy(8)) {
                            Button(id = "card_show", text = "Show itinerary", buttonType = textButton(), events = { patch(EventTriggers.onClick(), shown("card_itin"), hidden("card_show"), shown("card_hide")) })
                            Button(id = "card_hide", text = "Hide itinerary", buttonType = textButton(), visibility = gone(), events = { patch(EventTriggers.onClick(), hidden("card_itin"), shown("card_show"), hidden("card_hide")) })
                            Button(
                                id = "card_reserve",
                                text = "Reserve",
                                events = { patch(EventTriggers.onClick(), FieldUpdate("card_reserve", "enabled", false), shown("card_cancel"), FieldUpdate("card_status", "text", "Reserved for 4 nights")) }
                            )
                            Button(
                                id = "card_cancel",
                                text = "Cancel reservation",
                                buttonType = outlinedButton(),
                                visibility = gone(),
                                events = { patch(EventTriggers.onClick(), FieldUpdate("card_reserve", "enabled", true), hidden("card_cancel"), FieldUpdate("card_status", "text", "No reservation")) }
                            )
                        }
                        SimpleText(id = "card_status", text = "No reservation", typography = typographyBodyMedium())
                    }
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("Surface", "A container with its own shape and color"),
        tileRelation("Box", "Stacked tiles"),
        tileRelation("AsyncImage", "The picture on top"),
        tileRelation("Carousel", "Cards that scroll"),
        eventRelation("UpdateTiles", "Expand and reserve"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "OnClick and OnLongPress fire only when declared, and `enabled` false turns the click off."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Every action that changes the card needs its opposite on the card: Hide next to Show, Cancel next to Reserve."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "A tile that fills the card width, like a picture, must have a fixed height."),
    ),
    replacesVariations = true,
)

private fun surfaceEditorial() = ShowroomEditorial(
    summary = "A container with a shape, a color, an elevation and a border, that can be clickable, selectable or toggleable.",
    overview = "Surface stacks its `tiles` like a Box and draws them on a shape with a `color`, a `contentColor`, an elevation and a border. Declare an OnClick and it is clickable, give it `selected` and it is selectable, " +
        "give it `checked` and it is toggleable and fires OnCheck, OnUncheck and OnCheckChanged. A plain surface fires nothing.\n\nA toggleable surface is the base of option tiles. The state lives in the tile and its " +
        "effect is yours to show, for example with a check icon that appears when it is on.",
    use = listOf("A tile with a custom shape or color.", "An option tile the user toggles.", "A pill or a chip-like container.", "A bordered area."),
    avoid = listOf("A standard card: Card.", "Only stacking: Box.", "A real switch: Switch.", "A button: Button."),
    mainDemo = {
        Row(arrangement = arrangeHorizontallySpacedBy(12), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
            listOf(roundedCornerShape(24) to themeColorPrimaryContainer(), roundedCornerShape(8) to themeColorSecondaryContainer(), circleShape() to themeColorTertiaryContainer()).forEachIndexed { i, (shape, tint) ->
                Surface(shape = shape, color = color(tint), style = { size(width = fixedHorizontally(if (i == 2) 72 else 120), height = fixedVertically(72)) }) {
                    Box(alignment = alignToCenter(), style = { size(width = fillHorizontally(), height = fillVertically()) }) {
                        SimpleText(text = listOf("Rounded", "Square", "Round")[i], typography = typographyLabelLarge())
                    }
                }
            }
        }
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Toggleable option tiles",
            scenario = "Three tiles for Dark mode, Notifications and Sync over Wi-Fi only. Tapping a tile turns it on and shows its check mark, tapping it again turns it off and hides it, and the line under them lists what each tap did. " +
                "Reset turns every tile off and hides every check mark.",
            code = """
                Surface(
                    checked = false,
                    shape = roundedCornerShape(16),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onCheck(), updates = { update("dark_check", inlineTileUpdateData("visibility" to "VISIBLE")) })
                        UpdateTiles(trigger = EventTriggers.onUncheck(), updates = { update("dark_check", inlineTileUpdateData("visibility" to "GONE")) })
                    }
                ) { Row { Icon(id = "dark_check", icon = icon("check"), visibility = gone()); SimpleText(text = "Dark mode") } }
            """,
            demo = {
                val options = listOf("Dark mode", "Notifications", "Sync over Wi-Fi only")
                Column(arrangement = arrangeVerticallySpacedBy(8), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    options.forEachIndexed { i, label ->
                        Surface(
                            id = "surf_$i",
                            checked = false,
                            shape = roundedCornerShape(16),
                            color = color(themeColorSurfaceContainerHighest()),
                            style = { size(width = fillHorizontally(), height = wrapVertically()) },
                            events = {
                                patch(EventTriggers.onCheck(), shown("surf_check_$i"), FieldUpdate("surf_line", "text", "$label is on"))
                                patch(EventTriggers.onUncheck(), hidden("surf_check_$i"), FieldUpdate("surf_line", "text", "$label is off"))
                            }
                        ) {
                            Row(arrangement = arrangeHorizontallySpacedBy(12), alignment = alignVerticallyToCenter(), style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 16, vertical = 14) }) {
                                SimpleText(text = label, typography = typographyBodyLarge(), style = { size(width = weightHorizontally(1f), height = wrapVertically()) })
                                Icon(id = "surf_check_$i", icon = icon("check"), visibility = gone())
                            }
                        }
                    }
                    SimpleText(id = "surf_line", text = "Nothing changed yet", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                    Button(
                        text = "Reset",
                        buttonType = textButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                *(options.indices.flatMap { listOf(FieldUpdate("surf_$it", "checked", false), hidden("surf_check_$it")) } + FieldUpdate("surf_line", "text", "Nothing changed yet")).toTypedArray()
                            )
                        }
                    )
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("Card", "A Material card"),
        tileRelation("Box", "Plain stacking"),
        tileRelation("Switch", "A real switch"),
        tileRelation("AssistChip", "A pill with a label"),
        eventRelation("UpdateTiles", "React to OnCheck"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "A plain surface fires no trigger. `selected` makes it selectable, and `checked` makes it toggleable and wins over `selected`."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "The surface does not change its look when checked. Show the state yourself, with an icon or a line."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Handle both OnCheck and OnUncheck so what you show can never disagree with the tile."),
    ),
    replacesVariations = true,
)

private fun selectionEditorial() = ShowroomEditorial(
    summary = "Makes the text of its descendants selectable and copyable.",
    overview = "SelectionContainer wraps its `tiles` so text drawn by its descendants can be selected with the platform's handles or the mouse and copied. A selection can span several texts inside the container, " +
        "which is the difference from making a single text selectable. It fires no trigger, not even OnDisplay, so events declared on it are never fired: wire them on the children.",
    use = listOf("Reference numbers, addresses and codes people copy.", "A block of text that must be copied as one.", "Error messages with details.", "Read-only data on a detail screen."),
    avoid = listOf("Text inside a clickable tile: the tap and the selection compete.", "Buttons and inputs.", "Long feeds.", "Content with no text."),
    mainDemo = {
        SelectionContainer {
            Column(arrangement = arrangeVerticallySpacedBy(4)) {
                SimpleText(text = "Order #1042", typography = typographyTitleMedium())
                SimpleText(text = "Tracking code MSC-48213-BR", typography = typographyBodyLarge())
            }
        }
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "A shipping receipt whose values can be copied",
            scenario = "The order, the tracking code and the address are in one SelectionContainer inside a card. Drag from the first line to the last and all of it is selected, so it can be copied together and pasted into a support ticket. " +
                "There is no state to reset.",
            code = """
                Card(kind = outlinedCard()) {
                    SelectionContainer {
                        Column {
                            SimpleText(text = "Order #1042")
                            SimpleText(text = "Tracking code MSC-48213-BR")
                            SimpleText(text = "Rua das Flores, 120, Florianópolis")
                        }
                    }
                }
            """,
            demo = {
                Card(kind = outlinedCard(), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    SelectionContainer {
                        Column(arrangement = arrangeVerticallySpacedBy(6), style = { padding(16) }) {
                            SimpleText(text = "Shipping receipt", typography = typographyTitleMedium())
                            SimpleText(text = "Order #1042", typography = typographyBodyLarge())
                            SimpleText(text = "Tracking code MSC-48213-BR", typography = typographyBodyLarge())
                            SimpleText(text = "Rua das Flores, 120, Florianópolis, SC", typography = typographyBodyLarge())
                            SimpleText(text = "Estimated delivery: Friday, 18 December", typography = typographyBodyLarge())
                        }
                    }
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("SimpleText", "The text it wraps"),
        tileRelation("RichText", "Formatted text"),
        tileRelation("Card", "A container for a summary"),
        eventRelation("DisplaySnackbar", "Confirm a copy"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "SelectionContainer fires no trigger, not even OnDisplay. Events declared on it are never fired."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "A selection can span every text inside the container, so group the lines that belong together."),
    ),
    replacesVariations = true,
)

private fun shimmerEditorial() = ShowroomEditorial(
    summary = "A continuous shimmer over placeholder tiles, the standard skeleton.",
    overview = "Shimmer hosts `tiles` in a Box and animates a shimmer over the whole subtree, so a skeleton is just plain tiles with the right shapes. It fires OnDisplay once.\n\nA skeleton is only useful " +
        "in a flow: it is shown while something loads and replaced by the content when it arrives. The example does exactly that for a profile header, and guards the in-progress case, because the button is turned off while the skeleton is up.",
    use = listOf("A placeholder while a list or a card loads.", "Any region whose content arrives later.", "A skeleton that matches the final layout.", "The placeholder of LazyTiles."),
    avoid = listOf("A progress that can be measured: LinearProgressIndicator.", "A short wait with a spinner: LoadingIndicator.", "Real content.", "Shimmer that never goes away."),
    mainDemo = {
        Shimmer(style = { size(width = fillHorizontally(), height = fixedVertically(72)) }) { skeletonProfile() }
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "A profile header that loads",
            scenario = "Load shows the skeleton and turns the button off. Two seconds later the skeleton is hidden, the profile is shown and the button is back, so it cannot be pressed twice while loading. Reset hides the profile and enables the button.",
            code = """
                Button(text = "Load", events = { /* show the skeleton, disable the button, then swap after a timer */ })
                Shimmer(id = "skeleton", visibility = gone()) {
                    Row {
                        Box(style = { size(width = fixedHorizontally(56), height = fixedVertically(56)); clip(circleShape()) }) { }
                        Column { /* two bars */ }
                    }
                }
            """,
            demo = {
                Column(arrangement = arrangeVerticallySpacedBy(12), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    Shimmer(id = "shim_skel", visibility = gone(), style = { size(width = fillHorizontally(), height = fixedVertically(72)) }) { skeletonProfile() }
                    Row(id = "shim_content", arrangement = arrangeHorizontallySpacedBy(16), alignment = alignVerticallyToCenter(), visibility = gone(), style = { size(width = fillHorizontally(), height = fixedVertically(72)) }) {
                        avatar("AM", 0, 56)
                        Column(arrangement = arrangeVerticallySpacedBy(2)) {
                            SimpleText(text = "Ana Martins", typography = typographyTitleMedium())
                            SimpleText(text = "Product designer, joined in 2021", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                        }
                    }
                    Row(arrangement = arrangeHorizontallySpacedBy(8)) {
                        Button(
                            id = "shim_load",
                            text = "Load profile",
                            buttonType = outlinedButton(),
                            events = {
                                patch(EventTriggers.onClick(), shown("shim_skel"), hidden("shim_content"), FieldUpdate("shim_load", "enabled", false))
                                afterSeconds(EventTriggers.onClick(), 2) {
                                    patch(EventTriggers.onTimeFinish(), hidden("shim_skel"), shown("shim_content"), FieldUpdate("shim_load", "enabled", true))
                                }
                            }
                        )
                        Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), hidden("shim_skel"), hidden("shim_content"), FieldUpdate("shim_load", "enabled", true)) })
                    }
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("LazyTiles", "Uses it as the placeholder"),
        tileRelation("LoadingIndicator", "A spinner instead"),
        tileRelation("LinearProgressIndicator", "A measurable progress"),
        tileRelation("AsyncImage", "Pictures that load"),
        eventRelation("StartCountdownTimer", "Simulate the wait"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The shimmer covers the whole subtree, so skeleton shapes are ordinary tiles with a color and a size."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "Turn the trigger off while the skeleton is up and give the skeleton an exit on every path, or it shimmers forever."),
    ),
    replacesVariations = true,
)

internal fun TileSchemaBuilderScope.skeletonProfile() {
    Row(arrangement = arrangeHorizontallySpacedBy(16), alignment = alignVerticallyToCenter(), style = { size(width = fillHorizontally(), height = fixedVertically(72)) }) {
        Box(style = { size(width = fixedHorizontally(56), height = fixedVertically(56)); background(color(themeColorSurfaceContainerHighest())); clip(circleShape()) }) { }
        Column(arrangement = arrangeVerticallySpacedBy(8)) {
            Box(style = { size(width = fixedHorizontally(180), height = fixedVertically(16)); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(8)) }) { }
            Box(style = { size(width = fixedHorizontally(260), height = fixedVertically(12)); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(6)) }) { }
        }
    }
}

private fun flexBoxEditorial() = ShowroomEditorial(
    summary = "CSS flexbox semantics: direction, wrap, justification and gaps.",
    overview = "FlexBox lays out `tiles` with the rules of CSS flexbox: `direction` picks the main axis, `wrap` decides whether items move to a new line, and `justifyContent`, `alignItems` and `alignContent` " +
        "place them, with `columnGap` and `rowGap` between. It is the tile to use when you already think in flexbox.\n\nTwo uses cover most needs: a footer whose items spread with space between, and a group of " +
        "chips that wraps when the window narrows.",
    use = listOf("A layout designed with CSS flexbox in mind.", "A footer with items spread apart.", "Wrapping items with gaps.", "A row that turns into a column."),
    avoid = listOf("A plain stack: Column or Row.", "A strict grid: Grid.", "Long lazy content.", "Overlap: Box."),
    mainDemo = {
        FlexBox(justifyContent = flexJustifySpaceBetween(), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
            SimpleText(text = "Subtotal", typography = typographyBodyLarge())
            SimpleText(text = "R$ 502,40", typography = typographyTitleMedium())
        }
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "A checkout footer",
            scenario = "The total is at the start and the two buttons at the end of the same line, spread by `justifyContent`. With `wrap` on, the line breaks instead of overflowing when the window is narrow. Pay now writes the result under it " +
                "and Cancel clears it.",
            code = """
                FlexBox(justifyContent = flexJustifySpaceBetween(), wrap = flexWrap(), columnGap = 12, rowGap = 12) {
                    SimpleText(text = "Total R${'$'} 502,40")
                    Row { Button(text = "Cancel", buttonType = textButton()); Button(text = "Pay now") }
                }
            """,
            demo = {
                Column(arrangement = arrangeVerticallySpacedBy(8), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    FlexBox(justifyContent = flexJustifySpaceBetween(), wrap = flexWrap(), columnGap = 12, rowGap = 12, style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                        Column(arrangement = arrangeVerticallySpacedBy(2)) {
                            SimpleText(text = "Total", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                            SimpleText(text = "R$ 502,40", typography = typographyHeadlineSmall())
                        }
                        Row(arrangement = arrangeHorizontallySpacedBy(8)) {
                            Button(text = "Cancel", buttonType = textButton(), events = { setText(EventTriggers.onClick(), "flex_line", "Order not placed") })
                            Button(text = "Pay now", events = { setText(EventTriggers.onClick(), "flex_line", "Payment of R$ 502,40 started") })
                        }
                    }
                    SimpleText(id = "flex_line", text = "Waiting for payment", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                }
            }
        ),
        ShowroomUseCase(
            title = "A tag cloud that wraps",
            scenario = "Eight tags in a FlexBox with wrap on, so they flow onto new lines. Each chip toggles itself, and Clear unselects every one at once, which also works when none is selected.",
            code = """
                FlexBox(wrap = flexWrap(), columnGap = 8, rowGap = 8) {
                    FilterChip(id = "tag_kotlin", text = "Kotlin", selected = false)
                    FilterChip(id = "tag_compose", text = "Compose", selected = false)
                }
            """,
            demo = {
                val tags = listOf("Kotlin", "Compose", "Ktor", "SDUI", "Wasm", "Android", "Desktop", "Material")
                FlexBox(wrap = flexWrap(), columnGap = 8, rowGap = 8, style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    tags.forEach { FilterChip(id = "flex_$it", text = it, selected = false) }
                }
                Button(text = "Clear", buttonType = textButton(), events = { patch(EventTriggers.onClick(), *tags.map { FieldUpdate("flex_$it", "selected", false) }.toTypedArray()) })
            }
        ),
    ),
    related = listOf(
        tileRelation("FlowRow", "Compose's own wrapping row"),
        tileRelation("Row", "A plain row"),
        tileRelation("Grid", "A strict grid"),
        tileRelation("FilterChip", "The tags"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`wrap` is off by default, so items do not move to a new line until you turn it on."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "`columnGap` and `rowGap` are in dp and replace manual padding on the children."),
    ),
    replacesVariations = true,
    variations = {
        ShowroomSubheadingLocal("justifyContent")
        ShowroomDemoCardLocal("Three pills, six distributions") {
            Column(arrangement = arrangeVerticallySpacedBy(12), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                listOf(
                    "Start" to flexJustifyStart(), "Center" to flexJustifyCenter(), "End" to flexJustifyEnd(),
                    "Space between" to flexJustifySpaceBetween(), "Space around" to flexJustifySpaceAround(), "Space evenly" to flexJustifySpaceEvenly(),
                ).forEach { (label, justify) ->
                    Column(arrangement = arrangeVerticallySpacedBy(4), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                        SimpleText(text = label, typography = typographyLabelLarge())
                        FlexBox(justifyContent = justify, style = { size(width = fillHorizontally(), height = wrapVertically()); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(12)); padding(8) }) {
                            repeat(3) { pill(it) }
                        }
                    }
                }
            }
        }
    },
)

private fun flowRowEditorial() = ShowroomEditorial(
    summary = "A row that wraps onto new lines when the tiles no longer fit, with a line limit and overflow handling.",
    overview = "FlowRow lays its `tiles` out horizontally and wraps them onto new lines. `horizontalArrangement` and `verticalArrangement` space them, `maxItemsInEachRow` caps a line, `maxLines` caps the number of " +
        "lines, and `overflow` decides what happens to what does not fit. The tiles beyond `maxLines` are not laid out.\n\nThe common need is a short list of skills or tags with a Show all control. The example keeps the extra tags as " +
        "hidden tiles and shows or hides them together.",
    use = listOf("Tags and chips that must wrap.", "A list of options of unknown count.", "A limited number of lines with a Show more.", "Buttons that wrap on narrow screens."),
    avoid = listOf("A strict grid: Grid.", "One line: Row.", "A long list: LazyColumn.", "Flexbox rules: FlexBox."),
    mainDemo = {
        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
            listOf("Kotlin", "Compose", "Ktor", "SDUI", "Wasm", "Android", "Desktop", "Material 3").forEach { AssistChipLocal(it) }
        }
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Skills with Show all",
            scenario = "Six skills are always visible and six more are hidden. Show all reveals them and Show less hides them again. Pressing either twice changes nothing, so the pair cannot get out of step.",
            code = """
                FlowRow {
                    FilterChip(text = "Kotlin", selected = false)
                    FilterChip(id = "more_1", text = "Swift", selected = false, visibility = gone())
                }
            """,
            demo = {
                val always = listOf("Kotlin", "Compose", "Ktor", "SDUI", "Coroutines", "Room")
                val extra = listOf("Swift", "Rust", "Go", "TypeScript", "Python", "SQL")
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    always.forEach { FilterChip(text = it, selected = false) }
                    extra.forEach { FilterChip(id = "flow_$it", text = it, selected = false, visibility = gone()) }
                }
                Row(arrangement = arrangeHorizontallySpacedBy(8)) {
                    Button(text = "Show all", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), *extra.map { shown("flow_$it") }.toTypedArray()) })
                    Button(text = "Show less", buttonType = textButton(), events = { patch(EventTriggers.onClick(), *extra.map { hidden("flow_$it") }.toTypedArray()) })
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("FlexBox", "Flexbox semantics"),
        tileRelation("Row", "One line"),
        tileRelation("FilterChip", "The usual content"),
        tileRelation("Grid", "A strict grid"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "Tiles beyond `maxLines` are not laid out, and `overflow` decides whether a clip or an expand control shows."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "To show more, keep the extra tags as hidden tiles and show them by `visibility`."),
    ),
    replacesVariations = true,
)

private fun TileSchemaBuilderScope.AssistChipLocal(text: String) {
    AssistChip(text = text)
}

private fun gridEditorial() = ShowroomEditorial(
    summary = "A CSS-grid-like layout with column and row tracks.",
    overview = "Grid places its `tiles` on tracks declared by `columns` and `rows`, built with helpers such as `gridColumnFixed`, `gridColumnFlexible`, `gridColumnFraction` and `gridRowAuto`, with `columnGap`, " +
        "`rowGap` and a `flow` that fills row by row or column by column. Every child is composed, so it is for small, known layouts such as a dashboard or a form.\n\nTwo layouts show the range: a key and value " +
        "sheet with a fixed first column, and a dashboard of cards on equal columns.",
    use = listOf("A dashboard of stats or shortcuts.", "A form or a sheet with labels and values in aligned columns.", "A layout with fixed and flexible tracks.", "Small, known grids."),
    avoid = listOf("Long or dynamic grids: LazyVerticalGrid.", "Wrapping content: FlowRow.", "One axis: Column or Row.", "Overlap: Box."),
    mainDemo = {
        val rows = listOf("Plan" to "Pro, billed yearly", "Seats" to "12 of 15 in use", "Renewal" to "3 March 2027")
        Grid(
            columns = listOf(gridColumnFixed(120), gridColumnFlexible(1f)),
            rows = rows.map { gridRowAuto() },
            columnGap = 16,
            rowGap = 12,
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        ) {
            rows.forEach { (k, v) ->
                SimpleText(text = k, typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                SimpleText(text = v, typography = typographyBodyLarge())
            }
        }
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "A KPI dashboard",
            scenario = "Four cards on four equal columns, each with an icon, a value and a label, centered. Tapping a card writes which report was opened, tapping it again writes the same, and Close report clears the line, so the dashboard is never left in a state with no way out.",
            code = """
                Grid(
                    columns = List(4) { gridColumnFraction(0.245f) },
                    rows = listOf(gridRowFixed(104)),
                    columnGap = 12
                ) {
                    Card(events = { /* open the report */ }) { Column(alignment = alignHorizontallyToCenter()) { Icon(icon = icon("payments")); SimpleText(text = "R${'$'} 48.2k") } }
                }
            """,
            demo = {
                val kpis = listOf(Triple("payments", "R$ 48,2 mil", "Revenue"), Triple("group", "1.284", "Customers"), Triple("shopping_cart", "312", "Orders"), Triple("star", "4,8", "Rating"))
                Column(arrangement = arrangeVerticallySpacedBy(12), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    Grid(
                        columns = List(4) { gridColumnFraction(0.245f) },
                        rows = listOf(gridRowFixed(104)),
                        columnGap = 12,
                        style = { size(width = fillHorizontally(), height = wrapVertically()) }
                    ) {
                        kpis.forEach { (iconName, value, label) ->
                            Card(
                                kind = elevatedCard(),
                                style = { size(width = fillHorizontally(), height = fillVertically()) },
                                events = { setText(EventTriggers.onClick(), "grid_line", "$label report is open") }
                            ) {
                                Column(alignment = alignHorizontallyToCenter(), arrangement = arrangeToCenter(), style = { size(width = fillHorizontally(), height = fillVertically()); padding(12) }) {
                                    Icon(icon = icon(iconName))
                                    SimpleText(text = value, typography = typographyTitleMedium(), textAlign = centerTextAlign())
                                    SimpleText(text = label, typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()), textAlign = centerTextAlign())
                                }
                            }
                        }
                    }
                    SimpleText(id = "grid_line", text = "No report open", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                    Button(text = "Close report", buttonType = textButton(), events = { setText(EventTriggers.onClick(), "grid_line", "No report open") })
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("LazyVerticalGrid", "A lazy grid"),
        tileRelation("FlexBox", "Flexbox"),
        tileRelation("Column", "A vertical stack"),
        tileRelation("Card", "The cells"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`rows` is required by the builder. Use `gridRowAuto()` for rows that size to their content."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "Grid composes every child. For long or dynamic content use a lazy grid."),
    ),
    replacesVariations = true,
)

private fun adaptiveEditorial() = ShowroomEditorial(
    summary = "Shows its children only when the window size class matches.",
    overview = "AdaptiveVisibility composes its `tiles` only when both `widthVisibility` and `heightVisibility` are satisfied, using the window size classes Compact, Medium, Expanded, Large and ExtraLarge for width and " +
        "Compact, Medium and Expanded for height. Each limit is a VisibleFrom or a VisibleUntil. Nothing is emitted when the condition fails, so the hidden children cost nothing.\n\nIt is how one screen holds a " +
        "phone layout and a tablet layout at once: two blocks with opposite limits, so exactly one of them is composed at any width. The demo below has a side menu from Medium up and a menu button below it, so resizing the " +
        "browser window across the breakpoint swaps them.",
    use = listOf("A phone layout and a tablet layout in one screen.", "A side panel only on wide windows.", "A control that is hidden on short windows.", "A permanent drawer on large widths."),
    avoid = listOf("Showing and hiding by user action: `visibility`.", "A condition that is not the window size.", "Both limits that can never be true together.", "Hiding content that every size needs."),
    mainDemo = {
        AdaptiveVisibility(widthVisibility = widthVisibleFromMedium()) {
            Surface(shape = roundedCornerShape(16), color = color(themeColorPrimaryContainer()), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                Row(arrangement = arrangeHorizontallySpacedBy(12), alignment = alignVerticallyToCenter(), style = { padding(16) }) {
                    Icon(icon = icon("desktop_windows"))
                    SimpleText(text = "Wide window: the side menu is shown", typography = typographyBodyLarge())
                }
            }
        }
        AdaptiveVisibility(widthVisibility = widthVisibleUntilMedium()) {
            Surface(shape = roundedCornerShape(16), color = color(themeColorTertiaryContainer()), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                Row(arrangement = arrangeHorizontallySpacedBy(12), alignment = alignVerticallyToCenter(), style = { padding(16) }) {
                    Icon(icon = icon("smartphone"))
                    SimpleText(text = "Narrow window: a menu button replaces the side menu", typography = typographyBodyLarge())
                }
            }
        }
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "A side menu that becomes a button",
            scenario = "From the Medium breakpoint up the screen shows a side menu next to the content. Below it, the same destinations collapse into a Menu button above the content. Resize the window across the breakpoint and the " +
                "two layouts swap, and neither is ever missing or doubled.",
            code = """
                Row {
                    AdaptiveVisibility(widthVisibility = widthVisibleFromMedium()) { Column { /* side menu */ } }
                    Column { /* content, and: */
                        AdaptiveVisibility(widthVisibility = widthVisibleUntilMedium()) { Button(text = "Menu") }
                    }
                }
            """,
            demo = {
                Row(arrangement = arrangeHorizontallySpacedBy(16), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    AdaptiveVisibility(widthVisibility = widthVisibleFromMedium()) {
                        Column(arrangement = arrangeVerticallySpacedBy(4), style = { size(width = fixedHorizontally(180), height = wrapVertically()); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(16)); padding(12) }) {
                            listOf("Inbox" to "inbox", "Sent" to "send", "Drafts" to "draft").forEach { (label, glyph) ->
                                Row(arrangement = arrangeHorizontallySpacedBy(12), alignment = alignVerticallyToCenter(), style = { padding(vertical = 8) }) {
                                    Icon(icon = icon(glyph))
                                    SimpleText(text = label, typography = typographyBodyLarge())
                                }
                            }
                        }
                    }
                    Column(arrangement = arrangeVerticallySpacedBy(8), style = { size(width = weightHorizontally(1f), height = wrapVertically()) }) {
                        AdaptiveVisibility(widthVisibility = widthVisibleUntilMedium()) {
                            Button(text = "Menu", buttonType = outlinedButton(), events = { toast(EventTriggers.onClick(), "Opening the menu") })
                        }
                        SimpleText(text = "Inbox", typography = typographyTitleMedium())
                        SimpleText(text = "12 messages, 3 unread", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                    }
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("PermanentNavigationDrawer", "A drawer for wide windows"),
        tileRelation("NavigationRail", "A rail for wide windows"),
        tileRelation("NavigationBar", "A bar for compact windows"),
        tileRelation("Box", "A plain container"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "Children are composed only when both limits are satisfied. OnDisplay fires always, and the width and height satisfied triggers fire when the condition changes."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Use opposite limits on two blocks to switch layouts, so one is always composed."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "Height has three levels, not five. Width and height each need their own limit."),
    ),
    replacesVariations = true,
)
