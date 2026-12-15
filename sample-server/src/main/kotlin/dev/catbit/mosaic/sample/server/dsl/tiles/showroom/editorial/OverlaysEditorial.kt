package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.popup.TogglePopup
import dev.catbit.mosaic.server.builder.event.builders.system.BroadcastToSystem
import dev.catbit.mosaic.server.builder.event.builders.system.inlineBroadcastData
import dev.catbit.mosaic.server.builder.event.builders.data.EvaluateData
import dev.catbit.mosaic.server.builder.event.builders.data.incomingData
import dev.catbit.mosaic.server.builder.event.builders.data.isNotBlank
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHigh
import dev.catbit.mosaic.server.builder.placement.alignToTopCenter
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignToBottomCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.badges.Badge
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyColumn
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.list.ListItem
import dev.catbit.mosaic.server.builder.tile.builders.menu.Menu
import dev.catbit.mosaic.server.builder.tile.builders.popup.Popup
import dev.catbit.mosaic.server.builder.tile.builders.search.DockedSearchBar
import dev.catbit.mosaic.server.builder.tile.builders.search.ExpandedFullScreenSearchBar
import dev.catbit.mosaic.server.builder.tile.builders.search.SearchBar
import dev.catbit.mosaic.server.builder.tile.builders.system.SystemBroadcastListener
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.Tooltip
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.tooltipPositionBelow
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge

internal fun overlaysEditorial() = mapOf(
    "Menu" to menuEditorial(),
    "Popup" to popupEditorial(),
    "Tooltip" to tooltipEditorial(),
    "SearchBar" to searchBarEditorial(),
    "DockedSearchBar" to panelSearchEditorial(docked = true),
    "ExpandedFullScreenSearchBar" to panelSearchEditorial(docked = false),
    "SystemBroadcastListener" to broadcastListenerEditorial(),
)

private val wideBox: StyleSchemaBuilderScope.() -> Unit = { size(width = fillHorizontally(), height = wrapVertically()) }

private fun menuEditorial() = ShowroomEditorial(
    summary = "An anchor tile with a dropdown menu of items attached, opened and closed by the server and answered per item.",
    overview = "Menu wraps an anchor, the `tiles` block, and attaches a Material 3 dropdown listing one entry per item. Each item has an id, a label and " +
        "optional leading and trailing icons, and an `enabled` flag; a disabled item fires nothing and takes the disabled colors. `expanded` says whether the " +
        "menu is open, and it is the server that opens it: the anchor's OnClick patches `expanded` to true. A tap on an item fires OnMenuItemClick with the " +
        "item id, so each item can have its own reaction, and dismissing by tapping outside or pressing back closes the menu locally with no round trip.\n\n" +
        "Wiring a menu well means closing the loop on both sides. An item must close the menu itself, since choosing never does it for you, and the " +
        "anchor must always be able to open it again, which is why the pickers below write `expanded` explicitly on every path.",
    use = listOf("Overflow actions of a row, a card or a toolbar.", "A short list of commands where each item has its own result.", "A sort or filter chooser that writes its choice on the anchor.", "Items that may be disabled until a condition is met."),
    avoid = listOf("A choice that is a form field with a label and an error: DropdownList.", "Two or three actions that fit as buttons.", "A navigation destination: navigation tiles.", "A long list the user must search: SearchBar."),
    mainDemo = {
        Menu(
            id = "menu_try",
            items = {
                addMenuItem(id = "edit", label = "Edit", leadingIcon = icon("edit"))
                addMenuItem(id = "share", label = "Share", leadingIcon = icon("share"))
                addMenuItem(id = "delete", label = "Delete", leadingIcon = icon("delete"))
            },
            tiles = {
                IconButton(icon = icon("more_vert"), events = { patch(EventTriggers.onClick(), FieldUpdate("menu_try", "expanded", true)) })
            },
            events = {
                listOf("edit" to "Edit", "share" to "Share", "delete" to "Delete").forEach { (id, label) ->
                    patch(EventTriggers.onMenuItemClick(itemId = id), FieldUpdate("menu_try", "expanded", false), FieldUpdate("menu_try_line", "text", "You chose $label"))
                }
            }
        )
        SimpleText(id = "menu_try_line", text = "Nothing chosen yet", typography = typographyBodyLarge())
        Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("menu_try", "expanded", false), FieldUpdate("menu_try_line", "text", "Nothing chosen yet")) })
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "A row with a delete action that can be undone",
            scenario = "The row has an overflow menu with Rename and Delete. Delete closes the menu, hides the row and shows a line with an Undo button. Undo shows the row again " +
                "and hides the line. Because the row is hidden, the menu cannot be opened twice on a deleted item, and Rename only writes a message, so both items always " +
                "leave the menu closed and the screen consistent.",
            code = """
                Menu(
                    id = "row_menu",
                    items = {
                        addMenuItem(id = "rename", label = "Rename", leadingIcon = icon("edit"))
                        addMenuItem(id = "delete", label = "Delete", leadingIcon = icon("delete"))
                    },
                    tiles = {
                        IconButton(icon = icon("more_vert"), events = {
                            UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("row_menu", inlineTileUpdateData("expanded" to true)) })
                        })
                    },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onMenuItemClick("delete"),
                            updates = {
                                update("row_menu", inlineTileUpdateData("expanded" to false))
                                update("row", inlineTileUpdateData("visibility" to "GONE"))
                                update("row_undo", inlineTileUpdateData("visibility" to "VISIBLE"))
                            }
                        )
                    }
                )
            """,
            demo = {
                Row(arrangement = arrangeHorizontallySpacedBy(8), id = "menu_row") {
                    SimpleText(text = "Quarterly report.pdf", typography = typographyBodyLarge())
                    Menu(
                        id = "menu_row_menu",
                        items = {
                            addMenuItem(id = "rename", label = "Rename", leadingIcon = icon("edit"))
                            addMenuItem(id = "delete", label = "Delete", leadingIcon = icon("delete"))
                        },
                        tiles = { IconButton(icon = icon("more_vert"), events = { patch(EventTriggers.onClick(), FieldUpdate("menu_row_menu", "expanded", true)) }) },
                        events = {
                            patch(EventTriggers.onMenuItemClick(itemId = "rename"), FieldUpdate("menu_row_menu", "expanded", false), FieldUpdate("menu_row_line", "text", "Rename requested"))
                            patch(
                                EventTriggers.onMenuItemClick(itemId = "delete"),
                                FieldUpdate("menu_row_menu", "expanded", false),
                                hidden("menu_row"),
                                shown("menu_row_undo"),
                                FieldUpdate("menu_row_line", "text", "File deleted")
                            )
                        }
                    )
                }
                Row(arrangement = arrangeHorizontallySpacedBy(8), id = "menu_row_undo", visibility = gone()) {
                    SimpleText(text = "Quarterly report.pdf was deleted", typography = typographyBodyLarge())
                    Button(text = "Undo", buttonType = textButton(), events = { patch(EventTriggers.onClick(), shown("menu_row"), hidden("menu_row_undo"), FieldUpdate("menu_row_line", "text", "Restored")) })
                }
                SimpleText(id = "menu_row_line", text = "Open the menu", typography = typographyBodyLarge())
            }
        ),
        ShowroomUseCase(
            title = "A sort picker that writes its choice on the anchor",
            scenario = "The anchor is a button that says Sort: Newest. Each item writes the new label on the button and closes the menu, and one item, By popularity, is disabled and " +
                "fires nothing. Reset returns the button to Newest. Choosing the same item twice writes the same text, so there is no state it can get stuck in.",
            code = """
                Menu(
                    id = "sort_menu",
                    items = {
                        addMenuItem(id = "newest", label = "Newest")
                        addMenuItem(id = "price", label = "Price, low to high")
                        addMenuItem(id = "popular", label = "By popularity", enabled = false)
                    },
                    tiles = { Button(id = "sort_button", text = "Sort: Newest", events = { ... expanded true ... }) },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onMenuItemClick("price"),
                            updates = {
                                update("sort_menu", inlineTileUpdateData("expanded" to false))
                                update("sort_button", inlineTileUpdateData("text" to "Sort: Price"))
                            }
                        )
                    }
                )
            """,
            demo = {
                Menu(
                    id = "menu_sort",
                    items = {
                        addMenuItem(id = "newest", label = "Newest")
                        addMenuItem(id = "price", label = "Price, low to high")
                        addMenuItem(id = "popular", label = "By popularity", enabled = false)
                    },
                    tiles = { Button(id = "menu_sort_button", text = "Sort: Newest", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("menu_sort", "expanded", true)) }) },
                    events = {
                        patch(EventTriggers.onMenuItemClick(itemId = "newest"), FieldUpdate("menu_sort", "expanded", false), FieldUpdate("menu_sort_button", "text", "Sort: Newest"))
                        patch(EventTriggers.onMenuItemClick(itemId = "price"), FieldUpdate("menu_sort", "expanded", false), FieldUpdate("menu_sort_button", "text", "Sort: Price"))
                    }
                )
                Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("menu_sort", "expanded", false), FieldUpdate("menu_sort_button", "text", "Sort: Newest")) })
            }
        ),
    ),
    related = listOf(
        tileRelation("DropdownList", "A form field with a label and an error state"),
        tileRelation("Popup", "Free content instead of a list of items"),
        tileRelation("IconButton", "The usual anchor"),
        tileRelation("SplitButton", "A button with a menu attached"),
        eventRelation("UpdateTiles", "Open and close the menu by patching `expanded`"),
        eventRelation("DisplaySnackbar", "Answer an item"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "OnMenuItemClick fires when an item is tapped, with the item id. An item with `enabled = false` fires nothing."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "Choosing an item does not close the menu. Patch `expanded` to false on every item, or the menu stays open."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "Dismissing by tapping outside or pressing back closes the menu locally with no round trip. The menu caps at 400 dp and scrolls beyond that."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "The anchor carries `style` and `visibility`, laid out as a Box. Hide the anchor to hide the menu with it."),
    ),
)

private fun popupEditorial() = ShowroomEditorial(
    summary = "Any tiles floating over an anchor, shown while `expanded` is true and placed by an alignment.",
    overview = "Popup wraps an anchor and floats `popupTiles` over it, composed only while `expanded` is true. `alignment` places it relative to the anchor's bounds: " +
        "top and bottom alignments put it fully above or below with `offsetY` as the gap, center start and end put it beside with `offsetX` as the gap, and corner " +
        "alignments flush-align. It is unstyled by default, so the popup tiles carry their own background, clip and padding. The tile fires no trigger; the anchor and " +
        "the popup tiles carry the events, and TogglePopup is the event made to open and close it.\n\nA popup is a small, temporary surface. Everything that opens " +
        "it must have a way to close it from inside, a Got it button, and the content must be correct for every state it can be opened in.",
    use = listOf("Inline help or a short explanation next to a field.", "A small set of quick actions, such as reactions.", "A preview or a summary that needs no navigation.", "Any floating content a Menu cannot hold."),
    avoid = listOf("A list of commands: Menu.", "A decision that blocks the screen: a dialog event.", "A hint that appears on hover: Tooltip.", "Long content: a sheet or a new screen."),
    mainDemo = {
        Popup(
            id = "popup_try",
            alignment = alignToBottomCenter(),
            offsetY = 8,
            focusable = true,
            tiles = { IconButton(icon = icon("info"), events = { TogglePopup(trigger = EventTriggers.onClick(), popupId = "popup_try") }) },
            popupTiles = {
                Column(
                    arrangement = arrangeVerticallySpacedBy(8),
                    style = {
                        clip(roundedCornerShape(all = 12))
                        background(color(themeColorSurfaceContainerHigh()))
                        padding(horizontal = 16, vertical = 12)
                    }
                ) {
                    SimpleText(text = "Popups carry any tiles.", typography = typographyBodyLarge())
                    Button(text = "Got it", buttonType = textButton(), events = { TogglePopup(trigger = EventTriggers.onClick(), popupId = "popup_try") })
                }
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Reactions chosen from a floating bar",
            scenario = "The anchor is a button that says React. The popup holds three reactions; choosing one writes it in the line and closes the popup. Clear reaction writes the empty state " +
                "back. Because every reaction both writes the line and toggles the popup in the same trigger, the popup is never left open after a choice.",
            code = """
                Popup(
                    id = "reactions",
                    alignment = alignToTopCenter(),
                    offsetY = 8,
                    tiles = { Button(text = "React", events = { TogglePopup(trigger = EventTriggers.onClick(), popupId = "reactions") }) },
                    popupTiles = {
                        Row {
                            Button(text = "Like", events = {
                                UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("reaction_line", inlineTileUpdateData("text" to "You liked this")) })
                                TogglePopup(trigger = EventTriggers.onClick(), popupId = "reactions")
                            })
                        }
                    }
                )
            """,
            demo = {
                Popup(
                    id = "popup_react",
                    alignment = alignToTopCenter(),
                    offsetY = 8,
                    focusable = true,
                    tiles = { Button(text = "React", buttonType = outlinedButton(), events = { TogglePopup(trigger = EventTriggers.onClick(), popupId = "popup_react") }) },
                    popupTiles = {
                        Row(
                            arrangement = arrangeHorizontallySpacedBy(4),
                            style = {
                                clip(roundedCornerShape(all = 24))
                                background(color(themeColorSurfaceContainerHigh()))
                                padding(horizontal = 8, vertical = 4)
                            }
                        ) {
                            listOf("Like" to "thumb_up", "Love" to "favorite", "Laugh" to "mood").forEach { (label, glyph) ->
                                IconButton(
                                    icon = icon(glyph),
                                    events = {
                                        setText(EventTriggers.onClick(), "popup_react_line", "You reacted: $label")
                                        TogglePopup(trigger = EventTriggers.onClick(), popupId = "popup_react")
                                    }
                                )
                            }
                        }
                    }
                )
                SimpleText(id = "popup_react_line", text = "No reaction yet", typography = typographyBodyLarge())
                Button(text = "Clear reaction", buttonType = textButton(), events = { setText(EventTriggers.onClick(), "popup_react_line", "No reaction yet") })
            }
        ),
        ShowroomUseCase(
            title = "Field help that can be opened, read and closed",
            scenario = "A password field has an info icon. The popup lists the rule, at least eight characters, and has a Got it button that closes it. Opening the popup again after closing it works, " +
                "because the same toggle runs from the icon and from the button, and the field itself is never covered by something that cannot be dismissed.",
            code = """
                Popup(
                    id = "pw_help",
                    alignment = alignToBottomCenter(),
                    tiles = { IconButton(icon = icon("info"), events = { TogglePopup(trigger = EventTriggers.onClick(), popupId = "pw_help") }) },
                    popupTiles = {
                        Column {
                            SimpleText(text = "Use at least 8 characters.")
                            Button(text = "Got it", events = { TogglePopup(trigger = EventTriggers.onClick(), popupId = "pw_help") })
                        }
                    }
                )
            """,
            demo = {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    SimpleText(text = "Password rules", typography = typographyBodyLarge())
                    Popup(
                        id = "popup_help",
                        alignment = alignToBottomCenter(),
                        offsetY = 8,
                        focusable = true,
                        tiles = { IconButton(icon = icon("info"), events = { TogglePopup(trigger = EventTriggers.onClick(), popupId = "popup_help") }) },
                        popupTiles = {
                            Column(
                                arrangement = arrangeVerticallySpacedBy(8),
                                style = {
                                    clip(roundedCornerShape(all = 12))
                                    background(color(themeColorSurfaceContainerHigh()))
                                    padding(horizontal = 16, vertical = 12)
                                }
                            ) {
                                SimpleText(text = "Use at least 8 characters.", typography = typographyBodyLarge())
                                Button(text = "Got it", buttonType = textButton(), events = { TogglePopup(trigger = EventTriggers.onClick(), popupId = "popup_help") })
                            }
                        }
                    )
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("Menu", "A list of commands under an anchor"),
        tileRelation("Tooltip", "A hint shown by hover or long press"),
        tileRelation("Card", "A surface to style the popup content"),
        tileRelation("IconButton", "The usual anchor"),
        eventRelation("TogglePopup", "Open and close the popup by id"),
        eventRelation("UpdateTiles", "Patch `expanded` directly"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The tile fires no trigger. Events declared on it are never fired: wire them on the anchor and on the popup tiles."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "The popup is unstyled. Give the popup content a background, a clip and padding, or it floats with no surface."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "`offsetX` and `offsetY` mean different things per alignment: a gap for top, bottom and side alignments, and a flush offset for corners."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`focusable = true` makes the popup capture the tap that dismisses it, so that tap does not reach the tile behind."),
    ),
)

private fun tooltipEditorial() = ShowroomEditorial(
    summary = "A plain tooltip shown by the platform's long press or hover, on any anchor.",
    overview = "Tooltip wraps its anchor in a Material 3 tooltip box that shows a plain tooltip with `text`. The platform drives it, a long press on touch and hover with a " +
        "pointer, and the server never opens or observes it. `position` picks where it appears, with `showCaret`, `spacing` and `maxWidth` to tune it, and the tooltip surface has its " +
        "own `shape`, colors and elevation. OnTooltipDismiss fires when the user taps outside a shown tooltip, and only if an event for it is declared.\n\nSince the tooltip only shows " +
        "for gestures, it is for labelling, not for essential information. A tooltip is also the one place the server can silence input: `enableUserInput = false` stops the gestures from " +
        "showing it, so a preference such as Show tips can be turned off and on again with one patch.",
    use = listOf("A label for an icon-only button.", "A short explanation of a control that is not obvious.", "A hint that must not take space in the layout.", "Tips that the user can turn off."),
    avoid = listOf("Information the user must read: put it in text.", "Anything with actions: Popup.", "A hint on a screen used only by touch where long press is unknown.", "Long content: tooltips are plain and short."),
    mainDemo = {
        Tooltip(id = "tooltip_try", text = "Copies the invite link", position = tooltipPositionBelow(), showCaret = true) {
            IconButton(icon = icon("content_copy"), events = { setText(EventTriggers.onClick(), "tooltip_try_line", "Link copied") })
        }
        SimpleText(id = "tooltip_try_line", text = "Long press or hover the button", typography = typographyBodyLarge())
        Button(text = "Reset", buttonType = textButton(), events = { setText(EventTriggers.onClick(), "tooltip_try_line", "Long press or hover the button") })
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "A toolbar of icons that each say what they do",
            scenario = "Three icon buttons each have a tooltip with its own text, and a click writes what happened. The tooltips are the only labels, so every icon also has a result in the line " +
                "that does not depend on the tooltip being seen. Reset puts the line back to its start.",
            code = """
                Row {
                    Tooltip(text = "Copy link") { IconButton(icon = icon("content_copy"), events = { ... "Link copied" ... }) }
                    Tooltip(text = "Share") { IconButton(icon = icon("share"), events = { ... "Shared" ... }) }
                    Tooltip(text = "Delete", showCaret = true) { IconButton(icon = icon("delete"), events = { ... "Deleted" ... }) }
                }
            """,
            demo = {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    listOf(Triple("Copy link", "content_copy", "Link copied"), Triple("Share", "share", "Shared"), Triple("Delete", "delete", "Deleted")).forEach { (text, glyph, result) ->
                        Tooltip(text = text, position = tooltipPositionBelow(), showCaret = true) {
                            IconButton(icon = icon(glyph), events = { setText(EventTriggers.onClick(), "tooltip_bar_line", result) })
                        }
                    }
                }
                SimpleText(id = "tooltip_bar_line", text = "Nothing done yet", typography = typographyBodyLarge())
                Button(text = "Reset", buttonType = textButton(), events = { setText(EventTriggers.onClick(), "tooltip_bar_line", "Nothing done yet") })
            }
        ),
        ShowroomUseCase(
            title = "Tips that the user can switch off and on",
            scenario = "A toggle says Tips on. Turning it off patches `enableUserInput` to false on the tooltip, and turning it on patches it back, so the gesture stops showing the tooltip and starts again. " +
                "The toggle writes its own label on both triggers, and the tooltip anchor keeps working as a button either way.",
            code = """
                Tooltip(id = "tip", text = "Starts the timer") { IconButton(icon = icon("timer")) }
                ToggleButton(
                    checked = true,
                    text = "Tips on",
                    events = {
                        UpdateTiles(trigger = EventTriggers.onUncheck(), updates = { update("tip", inlineTileUpdateData("enableUserInput" to false)) })
                        UpdateTiles(trigger = EventTriggers.onCheck(), updates = { update("tip", inlineTileUpdateData("enableUserInput" to true)) })
                    }
                )
            """,
            demo = {
                Tooltip(id = "tooltip_toggle", text = "Starts the timer", position = tooltipPositionBelow(), showCaret = true) {
                    IconButton(icon = icon("timer_play"), events = { setText(EventTriggers.onClick(), "tooltip_toggle_line", "Timer started") })
                }
                ToggleButton(
                    checked = true,
                    text = "Tips on",
                    events = {
                        patch(EventTriggers.onUncheck(), FieldUpdate("tooltip_toggle", "enableUserInput", false), FieldUpdate("tooltip_toggle_line", "text", "Tips are off"))
                        patch(EventTriggers.onCheck(), FieldUpdate("tooltip_toggle", "enableUserInput", true), FieldUpdate("tooltip_toggle_line", "text", "Tips are on"))
                    }
                )
                SimpleText(id = "tooltip_toggle_line", text = "Tips are on", typography = typographyBodyLarge())
            }
        ),
    ),
    related = listOf(
        tileRelation("IconButton", "The usual anchor"),
        tileRelation("Popup", "Floating content with actions"),
        tileRelation("Menu", "Commands under an anchor"),
        tileRelation("Icon", "A label for a plain icon"),
        eventRelation("UpdateTiles", "Patch `enableUserInput`"),
        eventRelation("DisplaySnackbar", "Feedback the tooltip cannot give"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The tooltip is shown by a long press on touch or by hover. The server never opens it, and OnTooltipDismiss fires only if an event for it is declared."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "Do not put essential information in a tooltip. A user who never long presses will never see it."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`style` and `visibility` apply to the anchor box, not to the tooltip surface. The surface is controlled by `shape`, `contentColor` and `containerColor`."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Only plain tooltips are supported: no rich variant with a title or actions. Use a Popup for that."),
    ),
)

private fun searchBarEditorial() = ShowroomEditorial(
    summary = "Mosaic's own search field: a single-line input with leading and trailing tiles, a built-in clear button and an optional suggestions dropdown.",
    overview = "SearchBar is a surface with a single-line text field whose IME action is always Search. `query` is the text, `placeholder` shows when it is empty, and `leadingIcon` and " +
        "`trailingIcon` take any tile, not only an icon. The trailing slot cross-fades to a built-in clear button once the query has text. It fires OnQueryChanged on every keystroke with the " +
        "new text, OnQueryCleared right before the changed trigger when the clear button is pressed, and OnSearch when the keyboard's search key is pressed. With `suggestions` it drops a " +
        "docked panel under the field while `expanded`.\n\nA search field is the place where empty and in-progress states matter most. Clearing must restore the list, not leave it empty, " +
        "and typing must filter without needing a button. The filter below uses the list's own `filterChildrenByTerm`, which matches each child's `searchableTerms`, so the work happens " +
        "in the client and clearing it is just a patch to null.",
    use = listOf("A live filter over a list on the same screen.", "A search that runs when the keyboard's search key is pressed.", "A field with suggestions under it.", "A header search on a screen of records."),
    avoid = listOf("Free text that is not a search: TextField.", "A native Material look with an expanded panel: DockedSearchBar and ExpandedFullScreenSearchBar.", "A full screen search: ExpandedFullScreenSearchBar.", "A short list of options: DropdownList."),
    mainDemo = {
        SearchBar(
            id = "search_try",
            placeholder = "Search anything",
            leadingIcon = { Icon(icon = icon("search")) },
            style = wideBox,
            events = {
                mirrorText(EventTriggers.onQueryChanged(), "search_try_line", "Searching for: <||>", "Type to search")
                setText(EventTriggers.onQueryCleared(), "search_try_line", "Type to search")
                setTextFromIncoming(EventTriggers.onSearch(), "search_try_line", "Search pressed for: <||>")
            }
        )
        SimpleText(id = "search_try_line", text = "Type to search", typography = typographyBodyLarge())
        Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("search_try", "query", ""), FieldUpdate("search_try_line", "text", "Type to search")) })
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "A list filtered live that comes back when the field is cleared",
            scenario = "Typing patches the list's `filterChildrenByTerm` with the text, so it filters as the user types. The clear button, and the Clear filter button, patch the filter back to null " +
                "and the query to empty, which shows the whole list again, so no path ends in an empty list that cannot be recovered from. A blank query does not filter either, because it takes the " +
                "same null path.",
            code = """
                SearchBar(
                    id = "fruit_search",
                    placeholder = "Search fruit",
                    events = {
                        EvaluateData(
                            trigger = EventTriggers.onQueryChanged(),
                            expression = incomingData().isNotBlank(),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("fruit_list", mappedIncomingTileUpdateData("filterChildrenByTerm" to "<//>")) })
                                UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("fruit_list", inlineTileUpdateData("filterChildrenByTerm" to null)) })
                            }
                        )
                        UpdateTiles(trigger = EventTriggers.onQueryCleared(), updates = { update("fruit_list", inlineTileUpdateData("filterChildrenByTerm" to null)) })
                    }
                )
                LazyColumn(id = "fruit_list") { SimpleText(text = "Apple", searchableTerms = listOf("Apple")) }
            """,
            demo = {
                SearchBar(
                    id = "search_fruit",
                    placeholder = "Search fruit",
                    leadingIcon = { Icon(icon = icon("search")) },
                    style = wideBox,
                    events = {
                        EvaluateData(
                            trigger = EventTriggers.onQueryChanged(),
                            expression = incomingData().isNotBlank(),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("search_fruit_list", mappedIncomingTileUpdateData("filterChildrenByTerm" to "<//>")) })
                                UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("search_fruit_list", inlineTileUpdateData("filterChildrenByTerm" to null)) })
                            }
                        )
                        UpdateTiles(trigger = EventTriggers.onQueryCleared(), updates = { update("search_fruit_list", inlineTileUpdateData("filterChildrenByTerm" to null)) })
                    }
                )
                LazyColumn(id = "search_fruit_list", style = { size(width = fillHorizontally(), height = fixedVertically(180)) }) {
                    listOf("Apple", "Apricot", "Banana", "Blueberry", "Cherry", "Grape", "Mango", "Orange", "Peach").forEach { fruit ->
                        SimpleText(text = fruit, searchableTerms = listOf(fruit), style = { padding(vertical = 8) }, typography = typographyBodyLarge())
                    }
                }
                Button(
                    text = "Clear filter",
                    buttonType = textButton(),
                    events = { patch(EventTriggers.onClick(), FieldUpdate("search_fruit", "query", ""), FieldUpdate("search_fruit_list", "filterChildrenByTerm", "")) }
                )
            }
        ),
        ShowroomUseCase(
            title = "Suggestions that fill the field and close",
            scenario = "While the field is expanded, a dropdown lists three recent searches. Choosing one writes it in the field, closes the dropdown and writes the result line, and the keyboard search key " +
                "writes the line with the typed text. Clear and Reset both leave the field empty, the dropdown closed and the line at its start.",
            code = """
                SearchBar(
                    id = "recent",
                    placeholder = "Search orders",
                    suggestions = {
                        ListItem(events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("recent", inlineTileUpdateData("query" to "invoice", "expanded" to false))
                                    update("recent_line", inlineTileUpdateData("text" to "Showing results for invoice"))
                                }
                            )
                        }) { SimpleText(text = "invoice") }
                    }
                )
            """,
            demo = {
                SearchBar(
                    id = "search_recent",
                    placeholder = "Search orders",
                    leadingIcon = { Icon(icon = icon("search")) },
                    style = wideBox,
                    suggestions = {
                        listOf("invoice", "refund", "shipping").forEach { term ->
                            ListItem(
                                leading = { Icon(icon = icon("history")) },
                                events = {
                                    patch(EventTriggers.onClick(), FieldUpdate("search_recent", "query", term), FieldUpdate("search_recent", "expanded", false), FieldUpdate("search_recent_line", "text", "Showing results for $term"))
                                }
                            ) { SimpleText(text = term) }
                        }
                    },
                    events = {
                        setTextFromIncoming(EventTriggers.onSearch(), "search_recent_line", "Showing results for <||>")
                        setText(EventTriggers.onQueryCleared(), "search_recent_line", "Type or pick a recent search")
                    }
                )
                SimpleText(id = "search_recent_line", text = "Type or pick a recent search", typography = typographyBodyLarge())
                Button(
                    text = "Reset",
                    buttonType = textButton(),
                    events = { patch(EventTriggers.onClick(), FieldUpdate("search_recent", "query", ""), FieldUpdate("search_recent", "expanded", false), FieldUpdate("search_recent_line", "text", "Type or pick a recent search")) }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("DockedSearchBar", "The native Material docked search bar"),
        tileRelation("ExpandedFullScreenSearchBar", "The native full screen search"),
        tileRelation("TextField", "A plain input"),
        tileRelation("LazyColumn", "The list its filter works on"),
        eventRelation("UpdateTiles", "Patch `query`, `expanded` and the list filter"),
        eventRelation("EvaluateData", "Branch on a blank query"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "OnQueryChanged fires on every keystroke, and clearing fires it too with an empty string. OnQueryCleared fires right before it, and OnSearch fires on the IME search key with the current query."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "`filterChildrenByTerm` matches each child's own `searchableTerms`, and children without terms are filtered out. Give every child its terms, and patch the filter to null to show everything."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`leadingIcon` and `trailingIcon` accept any tile, the one exception among icon fields. The trailing slot cross-fades to the clear button once the query has text."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Without `suggestions` the tile is only the input field. A full screen expanded search bar is a separate tile."),
    ),
)

private fun panelSearchEditorial(docked: Boolean): ShowroomEditorial {
    val name = if (docked) "DockedSearchBar" else "ExpandedFullScreenSearchBar"
    val key = if (docked) "docked" else "fullscreen"
    val tileId = "${key}_search"
    val lineId = "${key}_search_line"
    val start = "Pick a fruit"
    val fruits = listOf("Apple", "Banana", "Cherry")
    val draw: TileSchemaBuilderScope.(EventSchemaBuilderScope.() -> Unit) -> Unit = { events ->
        val suggestions: TileSchemaBuilderScope.() -> Unit = {
            fruits.forEach { fruit ->
                ListItem(
                    events = {
                        patch(EventTriggers.onClick(), FieldUpdate(tileId, "query", fruit), FieldUpdate(tileId, "expanded", false), FieldUpdate(lineId, "text", "Selected: $fruit"))
                    }
                ) { SimpleText(text = fruit) }
            }
        }
        if (docked) {
            DockedSearchBar(id = tileId, query = "", placeholder = "Search fruit", leadingIcon = { Icon(icon = icon("search")) }, style = wideBox, suggestions = suggestions, events = events)
        } else {
            ExpandedFullScreenSearchBar(id = tileId, query = "", placeholder = "Search fruit", leadingIcon = { Icon(icon = icon("search")) }, style = wideBox, suggestions = suggestions, events = events)
        }
    }
    val reactions: EventSchemaBuilderScope.() -> Unit = {
        mirrorText(EventTriggers.onQueryChanged(), lineId, "Searching: <||>", start)
        setText(EventTriggers.onQueryCleared(), lineId, start)
    }
    return ShowroomEditorial(
        summary = if (docked) "The native Material 3 docked search bar: an input with a suggestions panel docked right under it." else "The native Material 3 search bar that takes over the whole screen when expanded.",
        overview = if (docked) {
            "DockedSearchBar is Compose's own docked search bar, separate from Mosaic's SearchBar: an input with a divider and an expand animation, and a panel docked right under it that shows `suggestions` while `expanded`. " +
                "`query`, `placeholder`, the leading and trailing tiles, the colors and elevations and `enabled` configure it. It fires OnQueryChanged on every keystroke, OnQueryCleared when the clear button is pressed, " +
                "OnSearch on the IME search key and the expand and collapse triggers, and typing is kept in the client with no round trip.\n\nA suggestion is any tile, and a click on it is what makes the search useful. " +
                "The pattern is to write the chosen text in the query, collapse the panel and write the result in one patch, so the field and the panel can never disagree."
        } else {
            "ExpandedFullScreenSearchBar is Compose's search bar that takes over the screen: a collapsed bar with its input and, while `expanded`, a surface showing `suggestions` over the whole screen. It is separate from SearchBar and " +
                "DockedSearchBar. `collapsedShape`, `dismissOnBackPress` and `dismissOnClickOutside` configure how it collapses, and it fires the same triggers as the docked bar, with typing kept in the client.\n\n" +
                "Because the expanded surface covers the screen, closing it must always be possible: a suggestion click writes the query and collapses the bar in one patch, and Back or an outside tap closes it unless you turned those off."
        },
        use = listOf("A native Material search with an expanded panel.", "Suggestions that fill the query and close the panel.", "A search that runs on the keyboard's search key.", if (docked) "A search where the results stay on the same screen." else "A search that deserves the whole screen."),
        avoid = listOf("A plain filter over a list: SearchBar and `filterChildrenByTerm`.", "A free text input: TextField.", if (docked) "A search that needs the whole screen: ExpandedFullScreenSearchBar." else "A small embedded search: DockedSearchBar.", "A panel that cannot be closed."),
        mainDemo = {
            draw(reactions)
            SimpleText(id = lineId, text = start, typography = typographyBodyLarge())
            Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate(tileId, "query", ""), FieldUpdate(tileId, "expanded", false), FieldUpdate(lineId, "text", start)) })
        },
        useCases = listOf(
            ShowroomUseCase(
                title = "Suggestions that fill the field, close the panel and say what was chosen",
                scenario = "The panel lists three fruits. Choosing one writes it in the query, collapses the panel and writes the result line, in one patch. Typing mirrors the query in the line, with " +
                    "the start text restored when the field is blank or cleared. Reset empties the query, collapses the panel and restores the line.",
                code = """
                    $name(
                        id = "fruit_search",
                        placeholder = "Search fruit",
                        suggestions = {
                            ListItem(events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onClick(),
                                    updates = {
                                        update("fruit_search", inlineTileUpdateData("query" to "Apple", "expanded" to false))
                                        update("fruit_line", inlineTileUpdateData("text" to "Selected: Apple"))
                                    }
                                )
                            }) { SimpleText(text = "Apple") }
                        },
                        events = { /* OnQueryChanged mirrors the query, OnQueryCleared restores the line */ }
                    )
                """,
                demo = {
                    draw(reactions)
                    SimpleText(id = lineId, text = start, typography = typographyBodyLarge())
                    Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate(tileId, "query", ""), FieldUpdate(tileId, "expanded", false), FieldUpdate(lineId, "text", start)) })
                }
            ),
        ),
        related = listOf(
            tileRelation("SearchBar", "Mosaic's own search field"),
            tileRelation(if (docked) "ExpandedFullScreenSearchBar" else "DockedSearchBar", if (docked) "The same search taking over the screen" else "The same search docked under the field"),
            tileRelation("TextField", "A plain input"),
            tileRelation("ListItem", "A natural suggestion"),
            eventRelation("UpdateTiles", "Patch `query` and `expanded`"),
            eventRelation("EvaluateData", "Branch on a blank query"),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "OnQueryChanged fires on every keystroke and on clear with an empty string, OnQueryCleared right before it, and OnSearch on the IME search key. Typing is kept in the client."),
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "A suggestion must collapse the panel itself. Patch `expanded` to false together with `query`, or the panel stays open after the choice."),
            ShowroomCalloutContent(ShowroomCalloutKind.TIP, "The clear button, drawn in the `clearIconStyle` glyph, appears once the query has text. Handle OnQueryCleared to restore anything that mirrors the query."),
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, if (docked) "`expanded` null is false, and `enabled` false disables the input and its clear button." else "`dismissOnBackPress` false keeps the expanded surface on Back and Escape, and `dismissOnClickOutside` false keeps it on outside taps."),
        ),
    )
}

private fun broadcastListenerEditorial() = ShowroomEditorial(
    summary = "Hosts tiles and, while they are on screen, turns every system broadcast into a trigger.",
    overview = "SystemBroadcastListener renders its `tiles` in a Box and, while they are on screen, subscribes to the app-wide system broadcast channel. Every broadcast received becomes an OnSystemBroadcast " +
        "trigger carrying the broadcast's own id, so events can be wired per broadcast, and the payload arrives as incoming data. It is how host-app signals, a push notification, a connectivity change or " +
        "anything the app publishes, drive flows declared on the server, and BroadcastToSystem is the event that publishes one from any screen.\n\nIt makes tiles that do not know each other " +
        "cooperate: the sender only knows an id and a payload, and the listener decides what to show. The subscription lives only while the tile is composed, so a broadcast sent while the screen " +
        "is off is not observed, and every listener must be correct for the state it finds when it comes back.",
    use = listOf("Reacting to a push notification or a connectivity change.", "A header or a badge that follows an event from another screen.", "Decoupling the sender from what changes.", "A cart count updated from anywhere."),
    avoid = listOf("Tiles on the same screen: patch them directly with UpdateTiles.", "A broadcast that must be remembered while the screen is off: it is not observed.", "A reply to a specific tile: use a TileEvent.", "Sending data to a network: SendNetworkRequest."),
    mainDemo = {
        SystemBroadcastListener(
            id = "broadcast_try",
            tiles = {
                SimpleText(id = "broadcast_try_line", text = "No broadcast received", typography = typographyBodyLarge())
            },
            events = { setTextFromIncoming(EventTriggers.onSystemBroadcast("showroom_try"), "broadcast_try_line", "Received: <||>") }
        )
        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            Button(text = "Send hello", buttonType = outlinedButton(), events = { BroadcastToSystem(trigger = EventTriggers.onClick(), broadcastId = "showroom_try", data = inlineBroadcastData("hello")) })
            Button(text = "Reset", buttonType = textButton(), events = { setText(EventTriggers.onClick(), "broadcast_try_line", "No broadcast received") })
        }
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "A cart badge updated by a broadcast from anywhere",
            scenario = "Add 1 and Add 3 broadcast cart_updated with a count, and the listener writes it in the badge and shows it. Empty cart broadcasts cart_cleared and the listener hides the badge. The senders know only " +
                "an id and a number, and the badge belongs to the listener. Both handlers write the whole state of the badge, so pressing them in any order leaves a correct screen.",
            code = """
                SystemBroadcastListener(
                    tiles = { Icon(icon = icon("shopping_cart"), badge = { Badge(id = "cart_badge", content = "0", visibility = gone()) }) },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSystemBroadcast("cart_updated"),
                            updates = {
                                update("cart_badge", mappedIncomingTileUpdateData("content" to "<||>"))
                                update("cart_badge", inlineTileUpdateData("visibility" to "VISIBLE"))
                            }
                        )
                        UpdateTiles(trigger = EventTriggers.onSystemBroadcast("cart_cleared"), updates = { update("cart_badge", inlineTileUpdateData("visibility" to "GONE")) })
                    }
                )
                Button(text = "Add 3", events = { BroadcastToSystem(trigger = EventTriggers.onClick(), broadcastId = "cart_updated", data = inlineBroadcastData("3")) })
            """,
            demo = {
                SystemBroadcastListener(
                    id = "broadcast_cart",
                    tiles = { Icon(icon = icon("shopping_cart", size = 32), badge = { Badge(id = "broadcast_cart_badge", content = "0", visibility = gone()) }) },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSystemBroadcast("showroom_cart_updated"),
                            updates = {
                                update("broadcast_cart_badge", mappedIncomingTileUpdateData("content" to "<||>"))
                                update("broadcast_cart_badge", inlineTileUpdateData("visibility" to "VISIBLE"))
                            }
                        )
                        patch(EventTriggers.onSystemBroadcast("showroom_cart_cleared"), hidden("broadcast_cart_badge"))
                    }
                )
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(text = "Add 1", buttonType = outlinedButton(), events = { BroadcastToSystem(trigger = EventTriggers.onClick(), broadcastId = "showroom_cart_updated", data = inlineBroadcastData("1")) })
                    Button(text = "Add 3", buttonType = outlinedButton(), events = { BroadcastToSystem(trigger = EventTriggers.onClick(), broadcastId = "showroom_cart_updated", data = inlineBroadcastData("3")) })
                    Button(text = "Empty cart", buttonType = textButton(), events = { BroadcastToSystem(trigger = EventTriggers.onClick(), broadcastId = "showroom_cart_cleared", data = inlineBroadcastData("")) })
                }
            }
        ),
        ShowroomUseCase(
            title = "A connectivity banner driven by two broadcasts",
            scenario = "Go offline broadcasts net_offline and Go online broadcasts net_online. The listener shows a banner with the message on the first and hides it on the second. Each handler writes the banner's " +
                "text and its visibility together, so the banner is never visible with the wrong text, and repeating a broadcast changes nothing. Go online always leaves the banner hidden.",
            code = """
                SystemBroadcastListener(
                    tiles = { SimpleText(id = "banner", text = "You are offline", visibility = gone()) },
                    events = {
                        UpdateTiles(trigger = EventTriggers.onSystemBroadcast("net_offline"), updates = { update("banner", inlineTileUpdateData("visibility" to "VISIBLE")) })
                        UpdateTiles(trigger = EventTriggers.onSystemBroadcast("net_online"), updates = { update("banner", inlineTileUpdateData("visibility" to "GONE")) })
                    }
                )
            """,
            demo = {
                SystemBroadcastListener(
                    id = "broadcast_net",
                    tiles = { SimpleText(id = "broadcast_net_banner", text = "You are offline", visibility = gone(), typography = typographyBodyLarge()) },
                    events = {
                        patch(EventTriggers.onSystemBroadcast("showroom_net_offline"), shown("broadcast_net_banner"))
                        patch(EventTriggers.onSystemBroadcast("showroom_net_online"), hidden("broadcast_net_banner"))
                    }
                )
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(text = "Go offline", buttonType = outlinedButton(), events = { BroadcastToSystem(trigger = EventTriggers.onClick(), broadcastId = "showroom_net_offline", data = inlineBroadcastData("")) })
                    Button(text = "Go online", buttonType = textButton(), events = { BroadcastToSystem(trigger = EventTriggers.onClick(), broadcastId = "showroom_net_online", data = inlineBroadcastData("")) })
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("Badge", "Often updated by a broadcast"),
        tileRelation("Box", "Hosts the children like a Box"),
        tileRelation("IconButton", "A common sender"),
        tileRelation("SimpleText", "A common thing to update"),
        eventRelation("BroadcastToSystem", "Publishes a broadcast from any screen"),
        eventRelation("UpdateTiles", "What a listener usually does"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "OnSystemBroadcast fires per broadcast received, carrying the broadcast's own id, so wire it per id. The payload arrives as incoming data."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "The subscription lives only while the tiles are composed. A broadcast sent while the screen is off is not observed, so a listener must be correct for the state it finds."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Write the whole state in each handler, text and visibility together, so any order of broadcasts leaves a consistent screen."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "It adds no visuals of its own and hosts the children in a Box. Host-app signals, such as pushes and connectivity, reach server flows through it."),
    ),
)
