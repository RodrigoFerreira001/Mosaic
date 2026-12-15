package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSchemaDoc
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHigh
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.seconds
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.text.boldFontWeight
import dev.catbit.mosaic.server.builder.text.centerTextAlign
import dev.catbit.mosaic.server.builder.text.ellipsisTextOverflow
import dev.catbit.mosaic.server.builder.text.endTextAlign
import dev.catbit.mosaic.server.builder.text.monospaceFontFamily
import dev.catbit.mosaic.server.builder.text.semiBoldFontWeight
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.divider.HorizontalDivider
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Checkbox
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.RichText
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.builders.text.customBaselineShift
import dev.catbit.mosaic.server.builder.tile.builders.text.spanStyle
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyBodySmall
import dev.catbit.mosaic.server.builder.typography.typographyHeadlineMedium
import dev.catbit.mosaic.server.builder.typography.typographyLabelMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

internal fun textEditorial() = mapOf(
    "SimpleText" to simpleTextEditorial(),
    "RichText" to richTextEditorial(),
)

private const val SIMPLE_TEXT_TRY_DEFAULT =
    "Your text appears here, clamped to two lines with an ellipsis once it no longer fits."

private val fullWidth: dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope.() -> Unit =
    { size(width = fillHorizontally(), height = wrapVertically()) }

private fun simpleTextEditorial() = ShowroomEditorial(
    summary = "The tile behind almost every word on a screen. One string with one style, built on the theme's typography, " +
        "truncated the way you decide, and changeable at runtime without fetching the screen again.",
    overview = "SimpleText draws a single string with a single style. It is the tile for titles, labels, captions, prices, helper " +
        "text, error messages and any copy that needs no inline formatting. It takes its look from the theme's typography scale and " +
        "color roles, so text stays consistent with the rest of the app and follows light and dark mode and any theme the server pushes.\n\n" +
        "It is deliberately simple: it is not clickable, fires no triggers and renders plain text only. What it adds over a bare string " +
        "is control. You choose how long text is clamped, how it overflows, how it is aligned and spaced, and you can change its text " +
        "from any event by id, which is how Mosaic screens show status, results and counters.",
    use = listOf(
        "Titles, headings, captions and labels that take their look from the typography scale.",
        "Status, result and counter text that other tiles update by id as the user interacts.",
        "Long text that must stop after a few lines with an ellipsis, such as a card teaser or a list subtitle.",
        "Numbers and amounts in a layout where alignment and a monospaced face matter, such as a receipt.",
    ),
    avoid = listOf(
        "Part of the sentence needs bold, a color or a link: RichText styles ranges and an unstyled SimpleText cannot.",
        "The user types or edits the value: TextField owns input, focus and the keyboard.",
        "The text is the label of a button, chip or tab: those tiles render their own label and take the style from their own parameters.",
        "The whole text should react to a tap: SimpleText fires no triggers, so wrap it in a Box or Card that does.",
    ),
    mainDemo = {
        SimpleText(
            text = "Type below. This SimpleText has maxLines = 2 and an ellipsis and mirrors every keystroke. Clear the field, or type only spaces, and it returns to its default text.",
            typography = typographyBodyMedium(),
            color = color(themeColorOnSurfaceVariant())
        )
        TextField(
            label = "Write a long sentence",
            style = fullWidth,
            events = { mirrorText(EventTriggers.onTextChanged(), "simple_text_try", "<||>", SIMPLE_TEXT_TRY_DEFAULT) }
        )
        SimpleText(
            id = "simple_text_try",
            text = SIMPLE_TEXT_TRY_DEFAULT,
            typography = typographyTitleMedium(),
            maxLines = 2,
            overflow = ellipsisTextOverflow(),
            style = fullWidth
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Article header with a full typographic hierarchy",
            scenario = "A news article opens with a category label, a headline, a byline and a teaser clamped to two lines. Every " +
                "line uses a different typography token and color role, so the hierarchy comes from the theme and changes with it. " +
                "The teaser uses maxLines with an ellipsis, so a long summary never pushes the page down.",
            code = """
                Column(arrangement = arrangeVerticallySpacedBy(6)) {
                    SimpleText(
                        text = "ENGINEERING",
                        typography = typographyLabelMedium(),
                        color = color(themeColorPrimary()),
                        letterSpacing = 1.2f,
                        fontWeight = semiBoldFontWeight()
                    )
                    SimpleText(
                        text = "How we ship UI changes without a release",
                        typography = typographyHeadlineMedium(),
                        fontWeight = boldFontWeight()
                    )
                    SimpleText(
                        text = "By Marina Costa · 6 min read",
                        typography = typographyBodySmall(),
                        color = color(themeColorOnSurfaceVariant())
                    )
                    SimpleText(
                        text = "Server-driven UI moves layout decisions to the backend. ...",
                        typography = typographyBodyMedium(),
                        maxLines = 2,
                        overflow = ellipsisTextOverflow(),
                        style = { size(width = fillHorizontally(), height = wrapVertically()) }
                    )
                }
            """,
            demo = {
                Column(arrangement = arrangeVerticallySpacedBy(6)) {
                    SimpleText(
                        text = "ENGINEERING",
                        typography = typographyLabelMedium(),
                        color = color(themeColorPrimary()),
                        letterSpacing = 1.2f,
                        fontWeight = semiBoldFontWeight()
                    )
                    SimpleText(
                        text = "How we ship UI changes without a release",
                        typography = typographyHeadlineMedium(),
                        fontWeight = boldFontWeight()
                    )
                    SimpleText(
                        text = "By Marina Costa · 6 min read",
                        typography = typographyBodySmall(),
                        color = color(themeColorOnSurfaceVariant())
                    )
                    SimpleText(
                        text = "Server-driven UI moves layout decisions to the backend, so a copy fix, a new section or an " +
                            "experiment reaches every user the moment the server responds, with no store review in between and " +
                            "no app update to wait for.",
                        typography = typographyBodyMedium(),
                        maxLines = 2,
                        overflow = ellipsisTextOverflow(),
                        style = fullWidth
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "Checkout receipt that recalculates when a promo code is applied",
            scenario = "A receipt needs labels on the left and amounts flush right in a monospaced face, so digits line up row after row. " +
                "Each row is a Row of two SimpleTexts: the label takes the remaining width through a weight and the amount is right-aligned. " +
                "Applying a promo code runs one UpdateTiles that rewrites the discount and the total in a single event, and removing it " +
                "restores them, so the receipt is a live summary driven entirely by events.",
            code = """
                Column(arrangement = arrangeVerticallySpacedBy(8)) {
                    receiptRow("Wireless headphones", "${'$'}129.00")
                    receiptRow("Carrying case", "${'$'}19.90")
                    receiptRow("Promo code", "-", amountId = "receipt_discount")
                    HorizontalDivider()
                    receiptRow("Total", "${'$'}148.90", amountId = "receipt_total", bold = true)
                }
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        text = "Apply SAVE10",
                        buttonType = outlinedButton(),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("receipt_discount", inlineTileUpdateData("text" to "-${'$'}14.89"))
                                    update("receipt_total", inlineTileUpdateData("text" to "${'$'}134.01"))
                                }
                            )
                        }
                    )
                    Button(
                        text = "Remove code",
                        buttonType = textButton(),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("receipt_discount", inlineTileUpdateData("text" to "-"))
                                    update("receipt_total", inlineTileUpdateData("text" to "${'$'}148.90"))
                                }
                            )
                        }
                    )
                }

                fun TileSchemaBuilderScope.receiptRow(label: String, amount: String, amountId: String? = null, bold: Boolean = false) {
                    Row(style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                        SimpleText(
                            text = label,
                            typography = typographyBodyLarge(),
                            fontWeight = if (bold) boldFontWeight() else null,
                            style = { size(width = weightHorizontally(1f), height = wrapVertically()) }
                        )
                        SimpleText(
                            id = amountId ?: randomId(),
                            text = amount,
                            typography = typographyBodyLarge(),
                            fontFamily = monospaceFontFamily(),
                            fontWeight = if (bold) boldFontWeight() else null,
                            textAlign = endTextAlign()
                        )
                    }
                }
            """,
            demo = {
                Column(arrangement = arrangeVerticallySpacedBy(8), style = fullWidth) {
                    receiptRow("Wireless headphones", "\$129.00")
                    receiptRow("Carrying case", "\$19.90")
                    receiptRow("Promo code", "-", amountId = "receipt_discount_demo")
                    HorizontalDivider()
                    receiptRow("Total", "\$148.90", amountId = "receipt_total_demo", bold = true)
                }
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        text = "Apply SAVE10",
                        buttonType = outlinedButton(),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("receipt_discount_demo", inlineTileUpdateData("text" to "-\$14.89"))
                                    update("receipt_total_demo", inlineTileUpdateData("text" to "\$134.01"))
                                }
                            )
                        }
                    )
                    Button(
                        text = "Remove code",
                        buttonType = textButton(),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("receipt_discount_demo", inlineTileUpdateData("text" to "-"))
                                    update("receipt_total_demo", inlineTileUpdateData("text" to "\$148.90"))
                                }
                            )
                        }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "Sync panel whose status follows the work",
            scenario = "A settings screen shows when data was last synced. Pressing Sync now writes \"Syncing...\" into the status text and disables " +
                "the button in the same UpdateTiles, so a second tap cannot start a second sync. A countdown stands in for the network request, " +
                "and the closing UpdateTiles writes the result and enables the button again. The screen is never fetched, only two tiles change. " +
                "Swap the countdown for a SendNetworkRequest and use its onSuccess and onFailure triggers to write either message.",
            code = """
                SimpleText(id = "sync_status", text = "Last sync: 3 days ago", typography = typographyBodyLarge())
                Button(
                    id = "sync_button",
                    text = "Sync now",
                    buttonType = outlinedButton(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("sync_status", inlineTileUpdateData("text" to "Syncing..."))
                                update("sync_button", inlineTileUpdateData("enabled" to false))
                            },
                            events = {
                                StartCountdownTimer(
                                    trigger = EventTriggers.onSuccess(),
                                    timerData = seconds(initial = 2, step = 1),
                                    events = {
                                        UpdateTiles(
                                            trigger = EventTriggers.onTimeFinish(),
                                            updates = {
                                                update("sync_status", inlineTileUpdateData("text" to "Last sync: just now"))
                                                update("sync_button", inlineTileUpdateData("enabled" to true))
                                            }
                                        )
                                    }
                                )
                            }
                        )
                    }
                )
            """,
            demo = {
                SimpleText(id = "sync_status_demo", text = "Last sync: 3 days ago", typography = typographyBodyLarge())
                Button(
                    id = "sync_button_demo",
                    text = "Sync now",
                    buttonType = outlinedButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("sync_status_demo", "text", "Syncing..."),
                            FieldUpdate("sync_button_demo", "enabled", false),
                            events = {
                                afterSeconds(EventTriggers.onSuccess(), 2) {
                                    patch(
                                        EventTriggers.onTimeFinish(),
                                        FieldUpdate("sync_status_demo", "text", "Last sync: just now"),
                                        FieldUpdate("sync_button_demo", "enabled", true)
                                    )
                                }
                            }
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("RichText", "Mixed styles, links and inline icons in one sentence"),
        tileRelation("TextField", "Editable text with a label and keyboard actions"),
        tileRelation("Badge", "A short counter or label on top of another tile"),
        tileRelation("ListItem", "Headline, supporting text and icons already arranged"),
        eventRelation("UpdateTiles", "Change the text of a tile by id"),
        eventRelation("StartCountdownTimer", "Sequence changes over time"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "typography is the base style and every other field overrides exactly one property of it: fontWeight changes only the weight, " +
                "letterSpacing only the tracking. With no typography the ambient default is the base. Prefer typography tokens over fontSize, " +
                "because tokens scale with the theme and a raw size does not."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "The tile wraps its content on both axes by default, so a bare SimpleText never stretches across its parent. That is also why " +
                "textAlign can seem to do nothing: alignment needs spare room, so give the tile fillHorizontally() or a weight inside a Row."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "maxLines caps the line count and overflow decides the rest: ellipsisTextOverflow() adds an ellipsis, clipTextOverflow() (the " +
                "default) cuts and visibleTextOverflow() spills. minLines reserves space for at least that many lines, which stops a layout " +
                "from jumping when a placeholder is replaced by the real text."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "To change the text at runtime give the tile an id and use UpdateTiles with inlineTileUpdateData(\"text\" to \"...\"). " +
                "mappedIncomingTileUpdateData(\"text\" to \"Hello, <||>!\") builds the value from the data the event received, such as " +
                "what was typed or picked."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Events declared on a SimpleText are never fired: the tile is not clickable and dispatches no trigger. Wrap it in a Box or " +
                "Card when the whole text must react to a tap, and in a SelectionContainer when the user should be able to copy it."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Use themeColorOnSurfaceVariant() for secondary text and themeColorOnSurface() for primary text instead of fixed colors, so " +
                "contrast holds in dark mode and under every theme."
        ),
    ),
)

private fun TileSchemaBuilderScope.receiptRow(
    label: String,
    amount: String,
    amountId: String? = null,
    bold: Boolean = false,
) {
    Row(style = fullWidth) {
        SimpleText(
            text = label,
            typography = typographyBodyLarge(),
            fontWeight = if (bold) boldFontWeight() else null,
            style = { size(width = weightHorizontally(1f), height = wrapVertically()) }
        )
        SimpleText(
            id = amountId ?: dev.catbit.mosaic.core.extensions.randomId(),
            text = amount,
            typography = typographyBodyLarge(),
            fontFamily = monospaceFontFamily(),
            fontWeight = if (bold) boldFontWeight() else null,
            textAlign = endTextAlign()
        )
    }
}

private fun richTextEditorial() = ShowroomEditorial(
    summary = "Text with mixed styling in a single tile: bold and colored words, raised numbers, links that run events and icons that " +
        "sit inside the sentence, all measured and wrapped as one block of text.",
    overview = "RichText is a string plus a list of spans, each applying to a range of its characters. A span can restyle the range " +
        "(weight, color, background, size, underline, raised or lowered baseline), format a whole paragraph (alignment, line height, " +
        "indent), turn the range into a link, or replace it with an icon drawn inline. Because everything lives in one text layout, " +
        "wrapping, line height and accessibility behave like a single sentence, which is impossible to get by placing separate tiles " +
        "side by side.\n\n" +
        "On the server you almost never count characters: the builder form (append, bold, clickableLink, icon...) computes every start " +
        "and end for you, so editing the sentence can never leave a span pointing at the wrong characters. Reach for the raw form with " +
        "explicit TextSpans only when the ranges arrive as data.",
    use = listOf(
        "A sentence has emphasis on part of it, such as a bold name, a colored price or a highlighted tag.",
        "Legal, consent or help copy contains links that open a page or run an event, with the link states styled.",
        "Prices, formulas and units need a raised or lowered baseline, such as x² or H₂O.",
        "An icon belongs inside the line, such as a rating star, a status dot or a tappable info marker.",
    ),
    avoid = listOf(
        "All the text shares one style: SimpleText is lighter and has nothing to get wrong.",
        "You are rendering long formatted articles from a CMS: convert them to spans on the server first, or compose several tiles per block.",
        "The user types or edits the text: TextField owns input and the keyboard.",
        "Each piece must be an independent control with its own layout: use a Row of tiles, since spans share one text layout.",
    ),
    mainDemo = {
        RichText(
            typography = typographyBodyLarge(),
            events = {
                setText(EventTriggers.onTextLinkClick("terms"), "rich_text_try_status", "You tapped the terms link")
                setText(EventTriggers.onTextLinkClick("info"), "rich_text_try_status", "You tapped the inline info icon")
            }
        ) {
            append("Mix ")
            bold("bold")
            append(", ")
            colored("color", color(themeColorError()))
            append(" and ")
            highlighted("highlight", color(themeColorSecondaryContainer()))
            append(" in one line. Water is H")
            subscript("2")
            append("O and the area is x")
            superscript("2")
            append(". Read the ")
            clickableLink("terms", tag = "terms")
            append(" or tap the icon ")
            icon(icon("info", size = 20, color = color(themeColorPrimary())), alternateText = "more information", tag = "info")
            append(".")
        }
        SimpleText(
            id = "rich_text_try_status",
            text = "Tap the link or the icon",
            typography = typographyBodySmall(),
            color = color(themeColorOnSurfaceVariant())
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Sign-up form where the consent text gates the button",
            scenario = "A sign-up screen has an email field, a consent checkbox and a Create account button that starts disabled. The consent " +
                "sentence is a RichText sitting beside the checkbox: its two clickable links carry tags and run their own events, and a URL link " +
                "opens the platform browser by itself. Ticking the checkbox enables the button and clearing it disables it again; once submitted, " +
                "the button shows its loading state and ignores further taps until the request ends, so the form cannot be sent twice.",
            code = """
                TextField(label = "Email", style = { size(width = fillHorizontally(), height = wrapVertically()) })
                Row(alignment = alignVerticallyToCenter()) {
                    Checkbox(
                        checked = false,
                        events = {
                            UpdateTiles(trigger = EventTriggers.onCheck(), updates = { update("create_account", inlineTileUpdateData("enabled" to true)) })
                            UpdateTiles(trigger = EventTriggers.onUncheck(), updates = { update("create_account", inlineTileUpdateData("enabled" to false)) })
                        }
                    )
                    RichText(
                        typography = typographyBodySmall(),
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        events = {
                            DisplaySnackbar(trigger = EventTriggers.onTextLinkClick("terms"), message = "Opening the terms of use")
                            DisplaySnackbar(trigger = EventTriggers.onTextLinkClick("privacy"), message = "Opening the privacy policy")
                        }
                    ) {
                        append("I accept the ")
                        clickableLink("terms of use", tag = "terms")
                        append(" and the ")
                        clickableLink("privacy policy", tag = "privacy")
                        append(". More in the ")
                        urlLink("help center", url = "https://example.com/help")
                        append(".")
                    }
                }
                Button(
                    id = "create_account",
                    text = "Create account",
                    enabled = false,
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = { update("create_account", inlineTileUpdateData("loading" to true)) },
                            events = {
                                StartCountdownTimer(
                                    trigger = EventTriggers.onSuccess(),
                                    timerData = seconds(initial = 2, step = 1),
                                    events = {
                                        UpdateTiles(
                                            trigger = EventTriggers.onTimeFinish(),
                                            updates = { update("create_account", inlineTileUpdateData("loading" to false)) },
                                            events = { DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Account created") }
                                        )
                                    }
                                )
                            }
                        )
                    }
                )
            """,
            demo = {
                TextField(label = "Email", style = fullWidth)
                Row(alignment = alignVerticallyToCenter(), arrangement = arrangeHorizontallySpacedBy(4), style = fullWidth) {
                    Checkbox(
                        checked = false,
                        events = {
                            setTileField(EventTriggers.onCheck(), "create_account_demo", "enabled", true)
                            setTileField(EventTriggers.onUncheck(), "create_account_demo", "enabled", false)
                        }
                    )
                    RichText(
                        typography = typographyBodySmall(),
                        style = fullWidth,
                        events = {
                            toast(EventTriggers.onTextLinkClick("terms"), "Opening the terms of use")
                            toast(EventTriggers.onTextLinkClick("privacy"), "Opening the privacy policy")
                        }
                    ) {
                        append("I accept the ")
                        clickableLink("terms of use", tag = "terms")
                        append(" and the ")
                        clickableLink("privacy policy", tag = "privacy")
                        append(". More in the ")
                        urlLink("help center", url = "https://example.com/help")
                        append(".")
                    }
                }
                Button(
                    id = "create_account_demo",
                    text = "Create account",
                    enabled = false,
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("create_account_demo", "loading", true),
                            events = {
                                afterSeconds(EventTriggers.onSuccess(), 2) {
                                    patch(
                                        EventTriggers.onTimeFinish(),
                                        FieldUpdate("create_account_demo", "loading", false),
                                        events = { toast(EventTriggers.onSuccess(), "Account created") }
                                    )
                                }
                            }
                        )
                    }
                )
            }
        ),
        ShowroomUseCase(
            title = "Product card: price, discount, rating and a tappable info icon",
            scenario = "A product card packs five styles into two lines. The old price is struck through, the new price is bold with its cents " +
                "raised, the discount is colored and a rating star sits inside the sentence. The info icon at the end carries a tag, so tapping " +
                "it fires OnTextLinkClick(\"delivery\") and explains the shipping rule, with no separate IconButton to lay out. Add to cart " +
                "and Remove disable each other, so the card can never be added twice and can always be put back to its initial state.",
            code = """
                RichText(
                    typography = typographyBodyLarge(),
                    events = {
                        DisplaySnackbar(
                            trigger = EventTriggers.onTextLinkClick("delivery"),
                            message = "Free delivery on orders above ${'$'}50"
                        )
                    }
                ) {
                    strikethrough("${'$'}79.90")
                    append("  ")
                    bold("${'$'}59")
                    styled(spanStyle(baselineShift = customBaselineShift(0.4f))) { bold("90") }
                    append("  ")
                    colored("-25%", color(themeColorError()))
                    newLine()
                    icon(icon("star", size = 18, color = color(themeColorTertiary())), alternateText = "rating")
                    append(" 4.8 · free delivery ")
                    icon(icon("info", size = 18, color = color(themeColorPrimary())), alternateText = "delivery details", tag = "delivery")
                }
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        id = "cart_add",
                        text = "Add to cart",
                        icon = icon("add_shopping_cart"),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("cart_status", inlineTileUpdateData("text" to "In your cart"))
                                    update("cart_add", inlineTileUpdateData("enabled" to false))
                                    update("cart_remove", inlineTileUpdateData("enabled" to true))
                                }
                            )
                        }
                    )
                    Button(
                        id = "cart_remove",
                        text = "Remove",
                        buttonType = textButton(),
                        enabled = false,
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("cart_status", inlineTileUpdateData("text" to "Cart: empty"))
                                    update("cart_add", inlineTileUpdateData("enabled" to true))
                                    update("cart_remove", inlineTileUpdateData("enabled" to false))
                                }
                            )
                        }
                    )
                }
                SimpleText(id = "cart_status", text = "Cart: empty")
            """,
            demo = {
                RichText(
                    typography = typographyBodyLarge(),
                    events = { toast(EventTriggers.onTextLinkClick("delivery"), "Free delivery on orders above \$50") }
                ) {
                    strikethrough("\$79.90")
                    append("  ")
                    bold("\$59")
                    styled(spanStyle(baselineShift = customBaselineShift(0.4f))) { bold("90") }
                    append("  ")
                    colored("-25%", color(themeColorError()))
                    newLine()
                    icon(icon("star", size = 18, color = color(themeColorTertiary())), alternateText = "rating")
                    append(" 4.8 · free delivery ")
                    icon(icon("info", size = 18, color = color(themeColorPrimary())), alternateText = "delivery details", tag = "delivery")
                }
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                    Button(
                        id = "cart_add_demo",
                        text = "Add to cart",
                        icon = icon("add_shopping_cart"),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("cart_status_demo", "text", "In your cart"),
                                FieldUpdate("cart_add_demo", "enabled", false),
                                FieldUpdate("cart_remove_demo", "enabled", true)
                            )
                        }
                    )
                    Button(
                        id = "cart_remove_demo",
                        text = "Remove",
                        buttonType = textButton(),
                        enabled = false,
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("cart_status_demo", "text", "Cart: empty"),
                                FieldUpdate("cart_add_demo", "enabled", true),
                                FieldUpdate("cart_remove_demo", "enabled", false)
                            )
                        }
                    )
                }
                SimpleText(id = "cart_status_demo", text = "Cart: empty", typography = typographyBodyMedium())
            }
        ),
        ShowroomUseCase(
            title = "Release notes with tags, inline code and a link to the full changelog",
            scenario = "A changelog entry needs a highlighted NEW or FIX tag, a monospaced identifier and a bold phrase, all inside ordinary " +
                "sentences. The highlight is a theme background color and the monospaced span keeps the surrounding size, so every line keeps " +
                "one height and wraps cleanly. The last line carries a clickable link that reveals the older entries, as a news screen would.",
            code = """
                RichText(
                    typography = typographyBodyMedium(),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onTextLinkClick("older"), updates = { update("changelog_hint", inlineTileUpdateData("text" to "Older: 4.2, 4.1, 4.0")) })
                        UpdateTiles(trigger = EventTriggers.onTextLinkClick("hide"), updates = { update("changelog_hint", inlineTileUpdateData("text" to "")) })
                    }
                ) {
                    highlighted("NEW", color(themeColorSecondaryContainer()))
                    append(" The ")
                    styled("UpdateTiles", spanStyle(fontFamily = monospaceFontFamily()))
                    append(" event can now change several tiles in one call.")
                    newLine()
                    highlighted("FIX", color(themeColorSecondaryContainer()))
                    append(" Links no longer lose their ")
                    bold("pressed")
                    append(" style after a rotation.")
                    newLine()
                    clickableLink("See older releases", tag = "older")
                    append("  ·  ")
                    clickableLink("Hide", tag = "hide")
                }
            """,
            demo = {
                RichText(
                    typography = typographyBodyMedium(),
                    events = {
                        setText(EventTriggers.onTextLinkClick("older"), "changelog_hint", "Older: 4.2 Better links, 4.1 Typography tokens, 4.0 RichText")
                        setText(EventTriggers.onTextLinkClick("hide"), "changelog_hint", "")
                    }
                ) {
                    highlighted("NEW", color(themeColorSecondaryContainer()))
                    append(" The ")
                    styled("UpdateTiles", spanStyle(fontFamily = monospaceFontFamily()))
                    append(" event can now change several tiles in one call.")
                    newLine()
                    highlighted("FIX", color(themeColorSecondaryContainer()))
                    append(" Links no longer lose their ")
                    bold("pressed")
                    append(" style after a rotation.")
                    newLine()
                    clickableLink("See older releases", tag = "older")
                    append("  ·  ")
                    clickableLink("Hide", tag = "hide")
                }
                SimpleText(
                    id = "changelog_hint",
                    text = "",
                    typography = typographyBodySmall(),
                    color = color(themeColorOnSurfaceVariant())
                )
            }
        ),
    ),
    schemas = listOf(
        ShowroomSchemaDoc(
            name = "TextSpan",
            description = "One span over the characters start (inclusive) to end (exclusive) of the text. In the builder form you never write " +
                "these by hand; each builder function below produces one.",
            rows = listOf(
                ShowroomProperty("TextSpan.Style", "style: SpanStyleSchema", "-", "Restyles the range: typography, color, background, fontSize, fontStyle, fontWeight, fontFamily, letterSpacing, textDecoration and baselineShift. A property left null keeps the whole-text value."),
                ShowroomProperty("TextSpan.Paragraph", "style: ParagraphStyleSchema", "-", "Formats the paragraphs the range touches: textAlign, lineHeight and textIndent. It is a paragraph of its own, so it needs no line break after it."),
                ShowroomProperty("TextSpan.Url", "url, styles: TextLinkStylesSchema?", "styles = null", "A link that opens the URL in the platform. Fires no trigger."),
                ShowroomProperty("TextSpan.Clickable", "tag, styles: TextLinkStylesSchema?", "styles = null", "A link that fires OnTextLinkClick(tag). The tile wires one event per tag."),
                ShowroomProperty("TextSpan.InlineIcon", "icon, verticalAlign?, tag?", "verticalAlign = above baseline", "An icon drawn in place of the range at the size of its IconSchema. The replaced characters are its alternate text. With a tag it is tappable and fires OnTextLinkClick(tag)."),
            )
        ),
        ShowroomSchemaDoc(
            name = "SpanStyleSchema",
            description = "Built with spanStyle(...) and used by styled(...), by the style shortcuts and inside link styles.",
            rows = listOf(
                ShowroomProperty("typography", "TypographySchema?", "null", "The base of the span; the other properties replace one property of it."),
                ShowroomProperty("color, background", "ColorSchema?", "null", "Text color and a background painted behind the range."),
                ShowroomProperty("fontSize, letterSpacing", "Float?", "null", "Size and tracking, in sp."),
                ShowroomProperty("fontStyle, fontWeight, fontFamily", "schemas", "null", "Italic, weight and family overrides."),
                ShowroomProperty("textDecoration", "TextDecorationSchema?", "null", "Underline or line-through."),
                ShowroomProperty("baselineShift", "BaselineShiftSchema?", "null", "superscriptBaselineShift(), subscriptBaselineShift() or customBaselineShift(multiplier). It raises or lowers the span and shrinks it."),
            )
        ),
        ShowroomSchemaDoc(
            name = "TextLinkStylesSchema",
            description = "Built with textLinkStyles(...) and passed to clickableLink or urlLink to style a link in each interaction state.",
            rows = listOf(
                ShowroomProperty("style", "SpanStyleSchema?", "null", "The normal look of the link."),
                ShowroomProperty("focusedStyle", "SpanStyleSchema?", "null", "While the link has keyboard focus. Left null, it keeps the normal style."),
                ShowroomProperty("hoveredStyle", "SpanStyleSchema?", "null", "While a pointer is over the link. Left null, it keeps the normal style."),
                ShowroomProperty("pressedStyle", "SpanStyleSchema?", "null", "While the link is pressed. Left null, it keeps the normal style."),
            )
        ),
        ShowroomSchemaDoc(
            name = "RichTextBuilderScope",
            description = "The functions available inside RichText { ... }. They append text and compute the spans for you.",
            rows = listOf(
                ShowroomProperty("append, newLine", "text", "-", "Plain text and a line break."),
                ShowroomProperty("styled", "text or block, spanStyle", "-", "Applies a SpanStyleSchema to the text or to everything appended inside the block; blocks nest."),
                ShowroomProperty("bold, italic, underline, strikethrough", "text", "-", "Shortcuts for the common styles."),
                ShowroomProperty("superscript, subscript", "text", "-", "Raised or lowered text."),
                ShowroomProperty("colored, highlighted, sized, typographic", "text, value", "-", "Color, background, size in sp and a typography token."),
                ShowroomProperty("paragraph", "text or block, paragraphStyle", "-", "A paragraph span."),
                ShowroomProperty("urlLink, clickableLink", "text or block, url or tag, styles", "-", "A URL link and a tagged link."),
                ShowroomProperty("icon", "icon, alternateText, tag, verticalAlign", "-", "An inline icon; with a tag it is tappable."),
            )
        ),
    ),
    related = listOf(
        tileRelation("SimpleText", "One string, one style"),
        tileRelation("Icon", "A standalone icon outside the text"),
        tileRelation("ListItem", "Headline and supporting text arranged for you"),
        tileRelation("SelectionContainer", "Let the user select and copy"),
        eventRelation("UpdateTiles", "React to a link by changing other tiles"),
        eventRelation("OpenExternalLink", "Open a URL from an event instead of a link span"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Prefer the builder form. It computes every start and end for you, so editing the sentence can never leave a span pointing at " +
                "the wrong characters."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The whole-text fields (typography, color, fontWeight, textAlign, maxLines...) style the entire string. A style span overrides " +
                "individual properties over its range only, and where two spans overlap the one listed later wins."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "urlLink opens its URL by itself. clickableLink fires OnTextLinkClick(tag), and two links with the same tag run the same events. " +
                "A tile with neither OnClick nor OnLongPress has no click target of its own, but its links are always active."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "A span that breaks 0 <= start < end <= text.length, or a second icon that overlaps an earlier one, fails when the server DSL builds " +
                "the tile and is ignored by a client."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The characters of an inline icon stay in the string as its alternate text, so every other index stays where the server put it. " +
                "SpanStyle properties not listed above, such as brush, shadow and locale, are not carried."
        ),
    ),
)
