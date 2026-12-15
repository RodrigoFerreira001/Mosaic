package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextSpan
import dev.catbit.mosaic.server.builder.color.themeColorErrorContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnErrorContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceVariant
import dev.catbit.mosaic.server.builder.event.builders.overlays.dialog.DismissDialog
import dev.catbit.mosaic.server.builder.event.builders.overlays.dialog.DisplayDialog
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.style.colorPainter
import dev.catbit.mosaic.server.builder.text.boldFontWeight
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Card
import dev.catbit.mosaic.server.builder.tile.builders.grouping.outlinedCard
import dev.catbit.mosaic.server.builder.tile.builders.image.AsyncImage
import dev.catbit.mosaic.server.builder.tile.builders.image.cropContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.urlImageModel
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.text.centerTextAlign
import dev.catbit.mosaic.server.builder.text.endTextAlign
import dev.catbit.mosaic.server.builder.text.monospaceFontFamily
import dev.catbit.mosaic.server.builder.text.lineThroughTextDecoration
import dev.catbit.mosaic.server.builder.text.underlineTextDecoration
import dev.catbit.mosaic.server.builder.text.semiBoldFontWeight
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.text.RichText
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.builders.text.aboveBaselineInlineIconAlign
import dev.catbit.mosaic.server.builder.tile.builders.text.centerInlineIconAlign
import dev.catbit.mosaic.server.builder.tile.builders.text.customBaselineShift
import dev.catbit.mosaic.server.builder.tile.builders.text.paragraphStyle
import dev.catbit.mosaic.server.builder.tile.builders.text.spanStyle
import dev.catbit.mosaic.server.builder.tile.builders.text.textCenterInlineIconAlign
import dev.catbit.mosaic.server.builder.tile.builders.text.textIndent
import dev.catbit.mosaic.server.builder.tile.builders.text.textLinkStyles
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleLarge

object RichTextTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "RichText"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "Renders text with mixed styling: a string plus a list of spans over its characters. " +
                    "A span can style a range (typography, color, background, size, weight, underline, superscript, " +
                    "subscript), format a paragraph (alignment, line height, indent), link it (to a URL, or to a tag " +
                    "that fires OnTextLinkClick) or replace it with an inline icon. Use it for a sentence with a bold " +
                    "word, a legal notice with links, a formula with exponents; use SimpleText for text with one " +
                    "style. In the DSL, the builder form computes every range, so you never count characters.",
            code = """
                RichText(
                    typography = typographyBodyLarge(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onTextLinkClick("terms"),
                            updates = { /* react to the link */ }
                        )
                    }
                ) {
                    append("Read the ")
                    clickableLink("terms of use", tag = "terms")
                    append(" and H")
                    subscript("2")
                    append("O, x")
                    superscript("2")
                    append(" ")
                    icon(icon("star", size = 18), alternateText = "star")
                    newLine()
                    paragraph(paragraphStyle(textAlign = centerTextAlign())) { append("Centered line") }
                }
                """,
            related = listOf(
            tileRelation("SimpleText"),
            tileRelation("Icon"),
            tileRelation("SelectionContainer"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo — links that fire OnTextLinkClick")
                ShowroomNote("Tap a link. Each clickable link carries a tag, and the tile wires one event per tag. The URL link opens the platform's browser instead.")
                ShowroomDemoCard(title = "Two clickable links and a URL link, with a status that follows") {
                    Column(arrangement = arrangeVerticallySpacedBy(12)) {
                        RichText(
                            id = "rich_text_demo",
                            typography = typographyBodyLarge(),
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onTextLinkClick("terms"),
                                    updates = {
                                        update(tileId = "rich_text_demo_status", updateData = inlineTileUpdateData("text" to "Opened the terms"))
                                    }
                                )
                                UpdateTiles(
                                    trigger = EventTriggers.onTextLinkClick("privacy"),
                                    updates = {
                                        update(tileId = "rich_text_demo_status", updateData = inlineTileUpdateData("text" to "Opened the privacy policy"))
                                    }
                                )
                            }
                        ) {
                            append("By continuing you accept the ")
                            clickableLink("terms of use", tag = "terms")
                            append(" and the ")
                            clickableLink("privacy policy", tag = "privacy")
                            append(". More on ")
                            urlLink("our site", url = "https://github.com")
                            append(".")
                        }
                        SimpleText(id = "rich_text_demo_status", text = "Nothing opened yet")
                    }
                }

                ShowroomSubheading("Style spans — color, background, size, weight, underline, typography")
                ShowroomNote("A span replaces properties of the whole-text style over its range. A typography token is the base of the span and the other properties replace one property of it.")
                ShowroomDemoCard(title = "Every property on its own word") {
                    RichText {
                        append("A ")
                        bold("bold")
                        append(", ")
                        italic("italic")
                        append(", ")
                        underline("underlined")
                        append(" and ")
                        strikethrough("struck")
                        append(" word; ")
                        colored("colored", color(themeColorError()))
                        append(", ")
                        highlighted("highlighted", color(themeColorSecondaryContainer()))
                        append(", ")
                        sized("larger", 24f)
                        append(" and ")
                        styled(spanStyle(typography = typographyTitleLarge(), fontWeight = semiBoldFontWeight(), color = color(themeColorPrimary()))) {
                            append("title style")
                        }
                        append(".")
                    }
                }

                ShowroomSubheading("Superscript and subscript")
                ShowroomNote("baselineShift raises or lowers a span and shrinks it; a custom multiplier shifts it by a fraction of the font size.")
                ShowroomDemoCard(title = "H₂O, x², and a custom shift") {
                    RichText(typography = typographyBodyLarge()) {
                        append("Water is H")
                        subscript("2")
                        append("O, the area is x")
                        superscript("2")
                        append(", and this is ")
                        styled("raised by 40%", spanStyle(baselineShift = customBaselineShift(0.4f)))
                        append(".")
                    }
                }

                ShowroomSubheading("Paragraph spans — alignment, line height and indent")
                ShowroomNote("A paragraph span is a paragraph of its own: it starts on a new line and ends the line where its range ends, so it needs no line break after it.")
                ShowroomDemoCard(title = "A centered title, an indented paragraph and a right-aligned note") {
                    RichText(style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                        paragraph(paragraphStyle(textAlign = centerTextAlign())) { bold("Centered title") }
                        paragraph(paragraphStyle(textIndent = textIndent(firstLine = 24f), lineHeight = 24f)) {
                            append("An indented paragraph: its first line starts further in, and the lines have a taller height.")
                        }
                        paragraph(paragraphStyle(textAlign = endTextAlign())) { italic("A right-aligned note") }
                    }
                }

                ShowroomSubheading("Links — states and styles")
                ShowroomNote("textLinkStyles styles a link in its normal, focused, hovered and pressed states. A state left out keeps the normal style.")
                ShowroomDemoCard(title = "A link that turns red while pressed") {
                    RichText {
                        append("Press and hold ")
                        clickableLink(
                            text = "this link",
                            tag = "styled",
                            styles = textLinkStyles(
                                style = spanStyle(color = color(themeColorTertiary()), fontWeight = semiBoldFontWeight()),
                                pressedStyle = spanStyle(color = color(themeColorError()))
                            )
                        )
                        append(" to see it change.")
                    }
                }

                ShowroomSubheading("Inline icons")
                ShowroomNote("An icon span replaces the characters of its range with an icon; those characters are its alternate text, what a screen reader says for the icon. The icon is drawn whole at the size of its own schema (16, 24, 32...; 24 when it has none), so size it with icon(name, size = ...). Give it a tag to make it tappable: a tap fires OnTextLinkClick(tag).")
                ShowroomDemoCard(title = "Icons of size 16, 24 and 32 in a sentence, at three vertical alignments") {
                    RichText(typography = typographyBodyLarge()) {
                        append("Rate it ")
                        icon(icon("star", size = 16, color = color(themeColorTertiary())), alternateText = "star")
                        append(" above the baseline, ")
                        icon(icon("favorite", size = 24, color = color(themeColorError())), alternateText = "heart", verticalAlign = centerInlineIconAlign())
                        append(" centered, ")
                        icon(icon("check_circle", size = 32, color = color(themeColorPrimary())), alternateText = "check", verticalAlign = textCenterInlineIconAlign())
                        append(" text centered.")
                    }
                }

                ShowroomSubheading("A complete example — a product card with a tappable info icon")
                ShowroomNote("One RichText carries the whole product text: a title, a rating with an inline star, a price with a raised cents and a struck-through old price, a discount badge, and a delivery line. The info icon at its end is an inline icon with a tag: tapping it fires OnTextLinkClick(\"delivery_info\"), which opens a dialog (another RichText) with the details. The return policy link fires a different tag and shows a snackbar instead.")
                ShowroomDemoCard(title = "Tap the info icon next to the delivery date, or the return policy link") {
                    Card(
                        kind = outlinedCard(),
                        style = { size(width = fillHorizontally(max = 360), height = wrapVertically()) }
                    ) {
                        AsyncImage(
                            model = urlImageModel("https://picsum.photos/id/1/640/360"),
                            contentDescription = "Aurora X200 headphones",
                            contentScale = cropContentScale(),
                            placeholder = colorPainter(color(themeColorSurfaceVariant())),
                            style = {
                                size(width = fillHorizontally(), height = fixedVertically(160))
                                clip(roundedCornerShape(topStart = 12, topEnd = 12, bottomEnd = 0, bottomStart = 0))
                            }
                        )
                        Column(
                            style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 16, vertical = 16) },
                            arrangement = arrangeVerticallySpacedBy(16)
                        ) {
                            RichText(
                                id = "product_card_text",
                                typography = typographyBodyMedium(),
                                style = { size(width = fillHorizontally(), height = wrapVertically()) },
                                events = {
                                    DisplayDialog(
                                        trigger = EventTriggers.onTextLinkClick("delivery_info"),
                                        dialogId = "product_delivery_dialog",
                                        isCancellable = true,
                                        usePlatformDefaultWidth = false,
                                        tiles = {
                                            Column(
                                                style = { padding(horizontal = 24, vertical = 24) },
                                                arrangement = arrangeVerticallySpacedBy(16)
                                            ) {
                                                SimpleText(text = "Delivery details", typography = typographyTitleLarge())
                                                RichText(typography = typographyBodyMedium()) {
                                                    icon(icon("local_shipping", size = 20, color = color(themeColorPrimary())), alternateText = "Truck")
                                                    append("  ")
                                                    bold("Arrives Friday, Dec 12")
                                                    newLine()
                                                    colored("Order in the next 3 hours to keep this date.", color(themeColorOnSurfaceVariant()))
                                                    paragraph(paragraphStyle(textIndent = textIndent(firstLine = 0f, restLine = 14f), lineHeight = 28f)) {
                                                        append("•  Free for orders above ")
                                                        bold("$50")
                                                    }
                                                    paragraph(paragraphStyle(textIndent = textIndent(firstLine = 0f, restLine = 14f))) {
                                                        append("•  A tracking code is sent by e-mail when it ships")
                                                    }
                                                    paragraph(paragraphStyle(textIndent = textIndent(firstLine = 0f, restLine = 14f))) {
                                                        append("•  Not home? The carrier tries ")
                                                        bold("twice")
                                                        append(" before holding it for pickup")
                                                    }
                                                }
                                                Button(
                                                    text = "Got it",
                                                    buttonType = filledButton(),
                                                    events = {
                                                        DismissDialog(trigger = EventTriggers.onClick(), dialogId = "product_delivery_dialog")
                                                    }
                                                )
                                            }
                                        }
                                    )
                                    DisplaySnackbar(trigger = EventTriggers.onTextLinkClick("returns"), message = "Opening the return policy")
                                }
                            ) {
                                typographic("Aurora X200 Wireless Headphones", typographyTitleMedium())
                                newLine()
                                icon(icon("star", size = 16, color = color(themeColorTertiary())), alternateText = "Rating")
                                append(" ")
                                bold("4.7")
                                append("  ")
                                colored("(1,284 reviews)", color(themeColorOnSurfaceVariant()))
                                newLine()
                                newLine()
                                superscript("$")
                                styled(spanStyle(fontSize = 32f, fontWeight = boldFontWeight(), color = color(themeColorPrimary()))) { append("129") }
                                styled(spanStyle(fontSize = 16f, fontWeight = boldFontWeight(), color = color(themeColorPrimary()), baselineShift = customBaselineShift(0.6f))) { append("90") }
                                append("  ")
                                styled(spanStyle(color = color(themeColorOnSurfaceVariant()), textDecoration = lineThroughTextDecoration())) { append("$179.90") }
                                append("  ")
                                styled(spanStyle(color = color(themeColorOnErrorContainer()), background = color(themeColorErrorContainer()), fontWeight = semiBoldFontWeight())) { append(" -28% ") }
                                newLine()
                                newLine()
                                icon(icon("local_shipping", size = 16, color = color(themeColorOnSurfaceVariant())), alternateText = "Delivery")
                                append(" Free delivery by ")
                                bold("Friday, Dec 12")
                                append(" ")
                                icon(
                                    icon("info", size = 18, color = color(themeColorPrimary())),
                                    alternateText = "Delivery details",
                                    tag = "delivery_info",
                                    verticalAlign = centerInlineIconAlign()
                                )
                                newLine()
                                newLine()
                                colored("Prices include VAT. Read our ", color(themeColorOnSurfaceVariant()))
                                clickableLink("return policy", tag = "returns", styles = textLinkStyles(style = spanStyle(color = color(themeColorPrimary()), textDecoration = underlineTextDecoration())))
                                colored(".", color(themeColorOnSurfaceVariant()))
                            }
                            Button(text = "Add to cart", buttonType = filledButton(), style = { size(width = fillHorizontally(), height = wrapVertically()) })
                        }
                    }
                }

                ShowroomSubheading("Whole-text fields")
                ShowroomNote("The same fields as SimpleText apply to the whole text, and spans override them over their range.")
                ShowroomDemoCard(title = "A monospace base with one proportional span, limited to two lines") {
                    RichText(fontFamily = monospaceFontFamily(), maxLines = 2) {
                        append("Code like val answer = 42 in a monospace base, with ")
                        styled("a span", spanStyle(color = color(themeColorPrimary())))
                        append(" over it, and a long tail that is cut after the second line when it does not fit the available width at all.")
                    }
                }

                ShowroomSubheading("The raw form")
                ShowroomNote("The same tile written with text and spans: the indexes are counted by hand, 9 to 14 here, and checked when the tile is built.")
                ShowroomDemoCard(title = "RichText(text, spans)") {
                    RichText(
                        text = "Read the terms first",
                        spans = listOf(
                            TextSpan.Style(start = 9, end = 14, style = spanStyle(fontWeight = semiBoldFontWeight(), color = color(themeColorPrimary())))
                        )
                    )
                }

            
            }
        )
    }
}
