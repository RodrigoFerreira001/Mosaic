package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.RichTextTileSchema.TextSpan
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelated
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSectionTitle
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
        ShowroomScaffold {
            ShowroomHero(
                description = "Renders text with mixed styling: a string plus a list of spans over its characters. " +
                    "A span can style a range (typography, color, background, size, weight, underline, superscript, " +
                    "subscript), format a paragraph (alignment, line height, indent), link it (to a URL, or to a tag " +
                    "that fires OnTextLinkClick) or replace it with an inline icon. Use it for a sentence with a bold " +
                    "word, a legal notice with links, a formula with exponents; use SimpleText for text with one " +
                    "style. In the DSL, the builder form computes every range, so you never count characters."
            )

            ShowroomSectionTitle("Interactive demo — links that fire OnTextLinkClick")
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

            ShowroomSectionTitle("Style spans — color, background, size, weight, underline, typography")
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

            ShowroomSectionTitle("Superscript and subscript")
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

            ShowroomSectionTitle("Paragraph spans — alignment, line height and indent")
            ShowroomNote("A paragraph span formats the paragraphs its range touches; paragraphs end at a line break.")
            ShowroomDemoCard(title = "A centered title, an indented paragraph and a right-aligned note") {
                RichText(style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    paragraph(paragraphStyle(textAlign = centerTextAlign())) { bold("Centered title") }
                    newLine()
                    paragraph(paragraphStyle(textIndent = textIndent(firstLine = 24f), lineHeight = 24f)) {
                        append("An indented paragraph: its first line starts further in, and the lines have a taller height.")
                    }
                    newLine()
                    paragraph(paragraphStyle(textAlign = endTextAlign())) { italic("A right-aligned note") }
                }
            }

            ShowroomSectionTitle("Links — states and styles")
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

            ShowroomSectionTitle("Inline icons")
            ShowroomNote("An icon span replaces the characters of its range with an icon; those characters are what a screen reader says. The icon is drawn whole at the size of its own schema (16, 24, 32...; 24 when it has none), so size it with icon(name, size = ...).")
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

            ShowroomSectionTitle("Whole-text fields")
            ShowroomNote("The same fields as SimpleText apply to the whole text, and spans override them over their range.")
            ShowroomDemoCard(title = "A monospace base with one proportional span, limited to two lines") {
                RichText(fontFamily = monospaceFontFamily(), maxLines = 2) {
                    append("Code like val answer = 42 in a monospace base, with ")
                    styled("a span", spanStyle(color = color(themeColorPrimary())))
                    append(" over it, and a long tail that is cut after the second line when it does not fit the available width at all.")
                }
            }

            ShowroomSectionTitle("The raw form")
            ShowroomNote("The same tile written with text and spans: the indexes are counted by hand, 9 to 14 here, and checked when the tile is built.")
            ShowroomDemoCard(title = "RichText(text, spans)") {
                RichText(
                    text = "Read the terms first",
                    spans = listOf(
                        TextSpan.Style(start = 9, end = 14, style = spanStyle(fontWeight = semiBoldFontWeight(), color = color(themeColorPrimary())))
                    )
                )
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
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
                """
            )

            ShowroomRelated(
                names = listOf("SimpleText", "Icon", "SelectionContainer"),
                destination = "tileDetails"
            )
        }
    }
}
