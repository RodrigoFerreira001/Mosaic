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
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.listItemShapes
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.badges.Badge
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.list.ListItem
import dev.catbit.mosaic.server.builder.tile.builders.list.SegmentedListItem
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge

internal fun listsEditorial() = mapOf(
    "Icon" to iconEditorial(),
    "Badge" to badgeEditorial(),
    "ListItem" to listItemEditorial(),
    "SegmentedListItem" to segmentedListItemEditorial(),
)

private fun iconEditorial() = ShowroomEditorial(
    summary = "A single Material Symbol with a name, color, size and style, optionally with a badge and a click.",
    overview = "Icon draws one Material Symbol described by the `icon` schema: its name, color, size and style (outlined, rounded or sharp). A tile " +
        "can carry a `badge`, any tile but usually a Badge, drawn at the top end of the icon like a badged box without making the icon larger, and a " +
        "`contentDescription` that assistive technology reads. It fires OnClick and OnLongPress, each only when the tile declares an event for it, and " +
        "without either it has no click target.\n\nIt is the building block of every row, button and tab, and on its own it is a status. " +
        "A status must always say the opposite state too: the Online icon and the Offline icon are two tiles whose visibility is swapped in one patch, " +
        "and the badge on an icon is a tile you patch, so a counter can be updated, hidden and brought back.",
    use = listOf("A status or a category mark next to text.", "An icon with a badge for a count or a dot.", "A tap target that is only a glyph, with a content description.", "Leading and trailing content of a ListItem."),
    avoid = listOf("A tappable icon that should look like a button: IconButton.", "A toggle: IconToggleButton.", "An image or a photo: Image and AsyncImage.", "An icon that carries meaning without a description or text."),
    mainDemo = {
        Icon(id = "icon_try", icon = icon("notifications", size = 40), badge = { Badge(id = "icon_try_badge", content = "3") })
        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            Button(text = "New notification", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("icon_try_badge", "content", "4"), shown("icon_try_badge")) })
            Button(text = "Read all", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), hidden("icon_try_badge")) })
            Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("icon_try_badge", "content", "3"), shown("icon_try_badge")) })
        }
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Connection status that always shows exactly one state",
            scenario = "Two icons stand for Online and Offline. Go offline hides the first, shows the second and writes the text, and Go online does the opposite " +
                "in the same patch, so there is never a moment with both icons or none. The initial state is Online, and pressing either button twice " +
                "changes nothing, because each button writes the whole state it stands for.",
            code = """
                Icon(id = "wifi_on", icon = icon("wifi", size = 32))
                Icon(id = "wifi_off", icon = icon("wifi_off", size = 32), visibility = gone())
                SimpleText(id = "wifi_text", text = "Connected")
                Button(
                    text = "Go offline",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("wifi_on", inlineTileUpdateData("visibility" to "GONE"))
                                update("wifi_off", inlineTileUpdateData("visibility" to "VISIBLE"))
                                update("wifi_text", inlineTileUpdateData("text" to "No connection"))
                            }
                        )
                    }
                )
            """,
            demo = {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Icon(id = "icon_wifi_on", icon = icon("wifi", size = 32))
                    Icon(id = "icon_wifi_off", icon = icon("wifi_off", size = 32), visibility = gone())
                    SimpleText(id = "icon_wifi_text", text = "Connected", typography = typographyBodyLarge())
                }
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        text = "Go offline",
                        buttonType = outlinedButton(),
                        events = { patch(EventTriggers.onClick(), hidden("icon_wifi_on"), shown("icon_wifi_off"), FieldUpdate("icon_wifi_text", "text", "No connection")) }
                    )
                    Button(
                        text = "Go online",
                        buttonType = textButton(),
                        events = { patch(EventTriggers.onClick(), shown("icon_wifi_on"), hidden("icon_wifi_off"), FieldUpdate("icon_wifi_text", "text", "Connected")) }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "Inbox icon that clears its own badge when tapped",
            scenario = "The icon itself is the tap target, with a content description. Tapping it opens the inbox, which clears the badge and writes the result. " +
                "Simulate new mail shows the badge again with one new message. Tapping the icon when the badge is already hidden is safe: it writes " +
                "the same state, and the long press shows a hint, so both events of the tile are used.",
            code = """
                Icon(
                    id = "inbox",
                    icon = icon("mail", size = 40),
                    contentDescription = "Inbox",
                    badge = { Badge(id = "inbox_badge", content = "2") },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("inbox_badge", inlineTileUpdateData("visibility" to "GONE"))
                                update("inbox_line", inlineTileUpdateData("text" to "Inbox opened"))
                            }
                        )
                        DisplaySnackbar(trigger = EventTriggers.onLongPress(), message = "Inbox, long press for options")
                    }
                )
            """,
            demo = {
                Icon(
                    id = "icon_inbox",
                    icon = icon("mail", size = 40),
                    contentDescription = "Inbox",
                    badge = { Badge(id = "icon_inbox_badge", content = "2") },
                    events = {
                        patch(EventTriggers.onClick(), hidden("icon_inbox_badge"), FieldUpdate("icon_inbox_line", "text", "Inbox opened"))
                        toast(EventTriggers.onLongPress(), "Inbox, long press for options")
                    }
                )
                SimpleText(id = "icon_inbox_line", text = "2 unread messages", typography = typographyBodyLarge())
                Button(
                    text = "Simulate new mail",
                    buttonType = outlinedButton(),
                    events = { patch(EventTriggers.onClick(), FieldUpdate("icon_inbox_badge", "content", "1"), shown("icon_inbox_badge"), FieldUpdate("icon_inbox_line", "text", "1 unread message")) }
                )
                Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("icon_inbox_badge", "content", "2"), shown("icon_inbox_badge"), FieldUpdate("icon_inbox_line", "text", "2 unread messages")) })
            }
        ),
    ),
    related = listOf(
        tileRelation("IconButton", "A tappable icon with button semantics"),
        tileRelation("Badge", "The tile drawn in the `badge` slot"),
        tileRelation("IconToggleButton", "An icon that toggles"),
        tileRelation("ListItem", "Uses icons as leading and trailing content"),
        eventRelation("UpdateTiles", "Show, hide and change the badge"),
        eventRelation("DisplaySnackbar", "Answer a long press"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "OnClick and OnLongPress fire only when the tile declares an event for them. With neither the icon has no click target."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Set `contentDescription` on every icon that is tappable or alone, so assistive technology has something to read."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "To swap two icons, patch both in the same UpdateTiles. Patching them in separate events can leave both, or neither, on screen."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`style` defaults to wrap-content on both axes. Use IconButton when the icon should look and behave like a button."),
    ),
)

private fun badgeEditorial() = ShowroomEditorial(
    summary = "A small pill with a short text or a dot, drawn over another tile to show a count or a state.",
    overview = "Badge is the Material 3 badge: with `content` it is a pill with that text, and with `content` null it is a small empty dot. It is " +
        "standalone, not a badged box, so it does not attach itself to a sibling. You place it yourself, usually inside a Box aligned over the tile " +
        "it decorates, or you hand it to the `badge` slot of an Icon, which draws it at the top end. `containerColor` and `contentColor` restyle " +
        "it, and OnClick and OnLongPress fire only when declared.\n\nA badge is state, and state needs both directions. The count goes up, the " +
        "count is cleared, and the count comes back. Because the badge is a tile, patching its `content` changes the number and patching its " +
        "`visibility` hides it, and the screen must hide it at zero, never show a badge reading 0.",
    use = listOf("A count of unread or pending items.", "A dot that says something changed.", "A short state label such as NEW.", "The `badge` slot of an Icon or an IconButton."),
    avoid = listOf("Long text: use a Chip or plain text.", "A badge that must attach itself to a sibling: put it in a Box or in the Icon's slot.", "A zero count: hide the badge.", "A status that needs an explanation: add text."),
    mainDemo = {
        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8)) {
            Badge(id = "badge_try", content = "5")
            Button(text = "9", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("badge_try", "content", "9"), shown("badge_try")) })
            Button(text = "99+", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("badge_try", "content", "99+"), shown("badge_try")) })
            Button(text = "Clear", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), hidden("badge_try")) })
            Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("badge_try", "content", "5"), shown("badge_try")) })
        }
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Tab counters that can be read one by one or all at once",
            scenario = "Three icons carry a badge each: messages, alerts and tasks. Read messages hides only the first badge, Read all hides the three and " +
                "Restore brings them back with their numbers. Hiding is idempotent, so pressing a button twice leaves the same screen, and Restore " +
                "writes the numbers again, so the demo can be repeated forever.",
            code = """
                Row {
                    Icon(icon = icon("mail", size = 32), badge = { Badge(id = "b_mail", content = "3") })
                    Icon(icon = icon("notifications", size = 32), badge = { Badge(id = "b_alert", content = "12") })
                    Icon(icon = icon("task_alt", size = 32), badge = { Badge(id = "b_task", content = "1") })
                }
                Button(
                    text = "Read all",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("b_mail", inlineTileUpdateData("visibility" to "GONE"))
                                update("b_alert", inlineTileUpdateData("visibility" to "GONE"))
                                update("b_task", inlineTileUpdateData("visibility" to "GONE"))
                            }
                        )
                    }
                )
            """,
            demo = {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(24), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Icon(icon = icon("mail", size = 32), badge = { Badge(id = "badge_mail", content = "3") })
                    Icon(icon = icon("notifications", size = 32), badge = { Badge(id = "badge_alert", content = "12") })
                    Icon(icon = icon("task_alt", size = 32), badge = { Badge(id = "badge_task", content = "1") })
                }
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(text = "Read messages", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), hidden("badge_mail")) })
                    Button(text = "Read all", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), hidden("badge_mail"), hidden("badge_alert"), hidden("badge_task")) })
                    Button(
                        text = "Restore",
                        buttonType = textButton(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                FieldUpdate("badge_mail", "content", "3"), shown("badge_mail"),
                                FieldUpdate("badge_alert", "content", "12"), shown("badge_alert"),
                                FieldUpdate("badge_task", "content", "1"), shown("badge_task")
                            )
                        }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "A NEW label that disappears once the order is opened",
            scenario = "An order row carries a colored badge reading NEW beside its title. Opening the order hides the badge and writes Seen in the line below. " +
                "Mark as new shows it again with its text. The badge uses the tertiary color, so it reads as a state and not as an error.",
            code = """
                Row {
                    SimpleText(text = "Order #1234")
                    Badge(id = "order_badge", content = "NEW", containerColor = color(themeColorTertiary()))
                }
                SimpleText(id = "order_line", text = "Arrives Tuesday")
                Button(
                    text = "Open order",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("order_badge", inlineTileUpdateData("visibility" to "GONE"))
                                update("order_line", inlineTileUpdateData("text" to "Seen"))
                            }
                        )
                    }
                )
            """,
            demo = {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    SimpleText(text = "Order #1234", typography = typographyBodyLarge())
                    Badge(id = "badge_order", content = "NEW", containerColor = color(themeColorTertiary()))
                }
                SimpleText(id = "badge_order_line", text = "Arrives Tuesday", typography = typographyBodyLarge())
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(text = "Open order", buttonType = outlinedButton(), events = { patch(EventTriggers.onClick(), hidden("badge_order"), FieldUpdate("badge_order_line", "text", "Seen")) })
                    Button(text = "Mark as new", buttonType = textButton(), events = { patch(EventTriggers.onClick(), shown("badge_order"), FieldUpdate("badge_order_line", "text", "Arrives Tuesday")) })
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("Icon", "Draws a badge at its top end"),
        tileRelation("IconButton", "Also has a `badge` slot"),
        tileRelation("Box", "Stack a badge over any tile"),
        tileRelation("AssistChip", "For longer labels"),
        eventRelation("UpdateTiles", "Change `content` and `visibility`"),
        eventRelation("EvaluateData", "Hide the badge when a count is zero"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`content` null draws the small dot, and any text draws the pill. A badge does not attach itself to a sibling."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "Hide the badge at zero instead of showing 0, and restore its `content` with its `visibility` when it comes back."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Hand the badge to the `badge` slot of an Icon or an IconButton to have it drawn at their top end."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "OnClick and OnLongPress fire only when the tile declares an event for them. `contentColor` follows `containerColor` when it is null."),
    ),
)

private fun EventSchemaBuilderScope.pickOne(chosen: String, ids: List<String>, lineId: String, lineText: String) {
    patch(
        EventTriggers.onClick(),
        *(ids.map { FieldUpdate(it, "selected", it == chosen) } + FieldUpdate(lineId, "text", lineText)).toTypedArray()
    )
}

private fun listItemEditorial() = ShowroomEditorial(
    summary = "A Material 3 list row with a headline and optional overline, supporting text and leading and trailing content, each a tile.",
    overview = "ListItem is a row built from slots, and each slot is a tile: `headline` is the trailing block of the DSL call, and `overline`, `supporting`, " +
        "`leading` and `trailing` are optional. Text with no style of its own in a slot takes the Material 3 style of that slot. The form of the row " +
        "comes from what it declares: with no events and neither `selected` nor `checked` it is the stable row, with an OnClick or OnLongPress it is " +
        "clickable, `selected` makes it selectable, and `checked` makes it toggleable and wins over `selected`. A toggleable row flips its own `checked` " +
        "on a tap and then fires OnCheck or OnUncheck, and OnCheckChanged, so an event can still change it back.\n\nThe interactive forms are experimental in Material 3. The pattern that keeps them " +
        "honest is the same as everywhere: a selectable row only knows its own state, so choosing one row must write the state of all the others " +
        "in the same patch, and every list needs a way back to its first state.",
    use = listOf("Settings, inboxes, orders and any list of records.", "A row with an icon, text and a value or a switch.", "A selectable or toggleable row.", "Rows with supporting text under the headline."),
    avoid = listOf("A grid of cards: Card with LazyVerticalGrid.", "A group that should look segmented: SegmentedListItem.", "A very long list that must be lazy: LazyColumn.", "A single line of plain text: SimpleText."),
    mainDemo = {
        ListItem(
            id = "listitem_try",
            checked = false,
            leading = { Icon(icon = icon("notifications")) },
            supporting = { SimpleText(id = "listitem_try_line", text = "Off") },
            events = {
                setText(EventTriggers.onCheck(), "listitem_try_line", "On")
                setText(EventTriggers.onUncheck(), "listitem_try_line", "Off")
            }
        ) { SimpleText(text = "Push notifications") }
        Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("listitem_try", "checked", false), FieldUpdate("listitem_try_line", "text", "Off")) })
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Notification channels with a master switch",
            scenario = "Each row is toggleable and writes its own state under the headline on OnCheck and OnUncheck. Turn all on and Turn all off patch every row's " +
                "`checked` and its line in one event, so the lines never disagree with the rows. Because each row writes its line from its own trigger, a " +
                "manual tap after a bulk change keeps working in both directions.",
            code = """
                ListItem(
                    id = "ch_email",
                    checked = true,
                    supporting = { SimpleText(id = "ch_email_line", text = "On") },
                    events = {
                        UpdateTiles(trigger = EventTriggers.onCheck(), updates = { update("ch_email_line", inlineTileUpdateData("text" to "On")) })
                        UpdateTiles(trigger = EventTriggers.onUncheck(), updates = { update("ch_email_line", inlineTileUpdateData("text" to "Off")) })
                    }
                ) { SimpleText(text = "Email") }
                Button(
                    text = "Turn all off",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("ch_email", inlineTileUpdateData("checked" to false))
                                update("ch_email_line", inlineTileUpdateData("text" to "Off"))
                            }
                        )
                    }
                )
            """,
            demo = {
                val rows = listOf("email" to "Email", "push" to "Push", "sms" to "SMS")
                Column(arrangement = arrangeVerticallySpacedBy(4)) {
                    rows.forEach { (key, label) ->
                        ListItem(
                            id = "li_ch_$key",
                            checked = true,
                            supporting = { SimpleText(id = "li_ch_${key}_line", text = "On") },
                            events = {
                                setText(EventTriggers.onCheck(), "li_ch_${key}_line", "On")
                                setText(EventTriggers.onUncheck(), "li_ch_${key}_line", "Off")
                            }
                        ) { SimpleText(text = label) }
                    }
                }
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        text = "Turn all off",
                        buttonType = outlinedButton(),
                        events = { patch(EventTriggers.onClick(), *rows.flatMap { (k, _) -> listOf(FieldUpdate("li_ch_$k", "checked", false), FieldUpdate("li_ch_${k}_line", "text", "Off")) }.toTypedArray()) }
                    )
                    Button(
                        text = "Turn all on",
                        buttonType = textButton(),
                        events = { patch(EventTriggers.onClick(), *rows.flatMap { (k, _) -> listOf(FieldUpdate("li_ch_$k", "checked", true), FieldUpdate("li_ch_${k}_line", "text", "On")) }.toTypedArray()) }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "Delivery address picked from a list, one at a time",
            scenario = "Three selectable rows form a single choice. Tapping one patches its `selected` to true and every other row's to false, and writes the choice under " +
                "the list, so two rows can never be selected. Reset selects the first address again. A tap on the row that is already selected writes the same " +
                "state, so repeating it is safe.",
            code = """
                ListItem(
                    id = "addr_home",
                    selected = true,
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("addr_home", inlineTileUpdateData("selected" to true))
                                update("addr_work", inlineTileUpdateData("selected" to false))
                                update("addr_line", inlineTileUpdateData("text" to "Delivering to Home"))
                            }
                        )
                    }
                ) { SimpleText(text = "Home") }
            """,
            demo = {
                val ids = listOf("li_addr_home", "li_addr_work", "li_addr_mom")
                val names = listOf("Home", "Work", "Mom")
                Column(arrangement = arrangeVerticallySpacedBy(4)) {
                    ids.forEachIndexed { index, id ->
                        ListItem(
                            id = id,
                            selected = index == 0,
                            leading = { Icon(icon = icon(if (index == 0) "home" else if (index == 1) "work" else "favorite")) },
                            events = { pickOne(id, ids, "li_addr_line", "Delivering to ${names[index]}") }
                        ) { SimpleText(text = names[index]) }
                    }
                }
                SimpleText(id = "li_addr_line", text = "Delivering to Home", typography = typographyBodyLarge())
                Button(text = "Reset", buttonType = textButton(), events = { pickOne(ids[0], ids, "li_addr_line", "Delivering to Home") })
            }
        ),
    ),
    related = listOf(
        tileRelation("SegmentedListItem", "The same row in a segmented group"),
        tileRelation("LazyColumn", "A long list of rows"),
        tileRelation("Switch", "A common trailing control"),
        tileRelation("Icon", "A common leading tile"),
        eventRelation("UpdateTiles", "Patch `selected`, `checked` and slot text"),
        eventRelation("DisplaySnackbar", "Answer a click or a long press"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The form comes from what the tile declares: events make it clickable, `selected` makes it selectable and `checked` makes it toggleable and wins over `selected`."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "A selectable row knows only its own state. To keep a single choice, patch `selected` on every row of the group from each click."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "A toggleable row flips `checked` by itself on a tap and then fires OnCheck or OnUncheck, and OnCheckChanged. `enabled` false stops the interactive forms from reacting."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "A slot is any tile. Give a supporting SimpleText an id to patch the text under the headline."),
    ),
)

private fun segmentedListItemEditorial() = ShowroomEditorial(
    summary = "A list row for a visually segmented group, with its own corners so a stack of rows reads as one card.",
    overview = "SegmentedListItem has the slots, states and triggers of ListItem and a required `shapes`, built with `listItemShapes(...)`, that gives the row its own " +
        "corners. Stack the rows in a Column spaced by the Material 3 segment gap, 2 dp, and give the first row large top corners, the last row large bottom " +
        "corners and the rows between them small ones, and the group reads as one segmented block. It is selectable with `selected`, toggleable with " +
        "`checked`, which wins, and clickable otherwise; a row that declares no event is a clickable one whose click does nothing.\n\nThe interactive forms " +
        "are experimental. As with ListItem, a group must be written as a group: each click writes the state of every row, and a Reset returns it to its start.",
    use = listOf("A settings section with several related rows.", "A single choice in a group that should look like one card.", "A set of toggles under a heading.", "Rows that need their own corners, with a gap between them."),
    avoid = listOf("A plain list with dividers: ListItem and HorizontalDivider.", "A single row: ListItem.", "A very long list: LazyColumn.", "Rows that need different heights per segment."),
    mainDemo = {
        val ids = listOf("seg_try_a", "seg_try_b", "seg_try_c")
        val names = listOf("Wi-Fi", "Bluetooth", "Airplane mode")
        Column(arrangement = arrangeVerticallySpacedBy(2)) {
            ids.forEachIndexed { index, id ->
                SegmentedListItem(
                    id = id,
                    selected = index == 0,
                    shapes = listItemShapes(shape = segmentShape(index, ids.size)),
                    events = { pickOne(id, ids, "seg_try_line", "Selected: ${names[index]}") }
                ) { SimpleText(text = names[index]) }
            }
        }
        SimpleText(id = "seg_try_line", text = "Selected: Wi-Fi", typography = typographyBodyLarge())
        Button(text = "Reset", buttonType = textButton(), events = { pickOne(ids[0], ids, "seg_try_line", "Selected: Wi-Fi") })
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Theme choice in a segmented group",
            scenario = "Three rows choose Light, Dark or Follow system. A click selects the row and unselects the other two in one patch, and the line under the group " +
                "says what is active. Reset returns to Follow system. The corners come from a helper, large on the outer edges and small between rows, " +
                "so adding a row changes nothing but the list.",
            code = """
                Column(arrangement = arrangeVerticallySpacedBy(2)) {
                    SegmentedListItem(
                        id = "theme_light",
                        selected = false,
                        shapes = listItemShapes(shape = roundedCornerShape(topStart = 20, topEnd = 20, bottomEnd = 4, bottomStart = 4)),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("theme_light", inlineTileUpdateData("selected" to true))
                                    update("theme_dark", inlineTileUpdateData("selected" to false))
                                    update("theme_system", inlineTileUpdateData("selected" to false))
                                }
                            )
                        }
                    ) { SimpleText(text = "Light") }
                    // the other rows repeat the patch with their own id selected
                }
            """,
            demo = {
                val ids = listOf("seg_theme_light", "seg_theme_dark", "seg_theme_system")
                val names = listOf("Light", "Dark", "Follow system")
                Column(arrangement = arrangeVerticallySpacedBy(2)) {
                    ids.forEachIndexed { index, id ->
                        SegmentedListItem(
                            id = id,
                            selected = index == 2,
                            shapes = listItemShapes(shape = segmentShape(index, ids.size)),
                            events = { pickOne(id, ids, "seg_theme_line", "Theme: ${names[index]}") }
                        ) { SimpleText(text = names[index]) }
                    }
                }
                SimpleText(id = "seg_theme_line", text = "Theme: Follow system", typography = typographyBodyLarge())
                Button(text = "Reset", buttonType = textButton(), events = { pickOne(ids[2], ids, "seg_theme_line", "Theme: Follow system") })
            }
        ),
        ShowroomUseCase(
            title = "Toggles that can be cleared together",
            scenario = "Three toggleable rows in one segmented block write their state on OnCheck and OnUncheck. Clear all patches every row's `checked` to false and every line to Off, " +
                "and Select all does the opposite, so the lines and the rows always agree, whether the change came from a tap or from a button.",
            code = """
                SegmentedListItem(
                    id = "perm_camera",
                    checked = false,
                    shapes = listItemShapes(shape = roundedCornerShape(topStart = 20, topEnd = 20, bottomEnd = 4, bottomStart = 4)),
                    supporting = { SimpleText(id = "perm_camera_line", text = "Off") },
                    events = {
                        UpdateTiles(trigger = EventTriggers.onCheck(), updates = { update("perm_camera_line", inlineTileUpdateData("text" to "On")) })
                        UpdateTiles(trigger = EventTriggers.onUncheck(), updates = { update("perm_camera_line", inlineTileUpdateData("text" to "Off")) })
                    }
                ) { SimpleText(text = "Camera") }
            """,
            demo = {
                val keys = listOf("camera" to "Camera", "mic" to "Microphone", "location" to "Location")
                Column(arrangement = arrangeVerticallySpacedBy(2)) {
                    keys.forEachIndexed { index, (key, label) ->
                        SegmentedListItem(
                            id = "seg_perm_$key",
                            checked = false,
                            shapes = listItemShapes(shape = segmentShape(index, keys.size)),
                            supporting = { SimpleText(id = "seg_perm_${key}_line", text = "Off") },
                            events = {
                                setText(EventTriggers.onCheck(), "seg_perm_${key}_line", "On")
                                setText(EventTriggers.onUncheck(), "seg_perm_${key}_line", "Off")
                            }
                        ) { SimpleText(text = label) }
                    }
                }
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    Button(
                        text = "Select all",
                        buttonType = outlinedButton(),
                        events = { patch(EventTriggers.onClick(), *keys.flatMap { (k, _) -> listOf(FieldUpdate("seg_perm_$k", "checked", true), FieldUpdate("seg_perm_${k}_line", "text", "On")) }.toTypedArray()) }
                    )
                    Button(
                        text = "Clear all",
                        buttonType = textButton(),
                        events = { patch(EventTriggers.onClick(), *keys.flatMap { (k, _) -> listOf(FieldUpdate("seg_perm_$k", "checked", false), FieldUpdate("seg_perm_${k}_line", "text", "Off")) }.toTypedArray()) }
                    )
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("ListItem", "The same row without segment corners"),
        tileRelation("Column", "Stack the rows with a 2 dp gap"),
        tileRelation("Surface", "Another container for a group"),
        tileRelation("Switch", "A trailing control for toggles"),
        eventRelation("UpdateTiles", "Patch `selected`, `checked` and slot text"),
        eventRelation("DisplaySnackbar", "Answer a click"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`shapes` is required. Each shape left out of `listItemShapes(...)` keeps the Compose default."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "A row that declares no event is a clickable one whose click does nothing, because the Compose overloads need one."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "Experimental in Material 3 (ExperimentalMaterial3ExpressiveApi). Keep a single choice by patching `selected` on every row of the group."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Space the rows by 2 dp in a Column and give the first and last rows large outer corners, so the group reads as one block."),
    ),
)

private fun segmentShape(index: Int, count: Int) = when {
    index == 0 -> roundedCornerShape(topStart = 20, topEnd = 20, bottomEnd = 4, bottomStart = 4)
    index == count - 1 -> roundedCornerShape(topStart = 4, topEnd = 4, bottomEnd = 20, bottomStart = 20)
    else -> roundedCornerShape(4)
}
