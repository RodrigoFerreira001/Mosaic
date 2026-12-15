package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.builders.tiles.AddTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.WipeTiles
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.iconButtonColors
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ExtendedFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.FloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.elevatedToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.expressiveMediumFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledIconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledIconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalIconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalIconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.largeFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedIconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedIconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.smallFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.standardFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.tonalToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

internal fun buttonControlsEditorial() = mapOf(
    "FloatingActionButton" to floatingActionButtonEditorial(),
    "IconButton" to iconButtonEditorial(),
    "ExtendedFloatingActionButton" to extendedFabEditorial(),
    "IconToggleButton" to iconToggleButtonEditorial(),
    "ToggleButton" to toggleButtonEditorial(),
) + buttonGroupsEditorial()

private const val FAB_TRY_DEFAULT = "Tap a floating action button"

private fun floatingActionButtonEditorial() = ShowroomEditorial(
    summary = "The one action a screen is really about, floating above its content. Four Material 3 sizes, and full control of shape, " +
        "colors and elevation.",
    overview = "A floating action button is the loudest control a screen can have, and it earns that by being singular: one " +
        "action, always reachable, drawn above the content instead of inside it. The icon is the whole message, so the action has to be " +
        "one people already recognize, such as add, compose or new chat. The tile picks the exact Material 3 composable from `size`, " +
        "and the size also fixes the icon: 24dp on small and standard, 28dp on the expressive medium and 36dp on large.\n\n" +
        "What a FAB deliberately lacks is an `enabled` parameter. A gray, disabled FAB still shouts for attention while doing nothing, " +
        "so Material 3 leaves it out. When the action is not available, hide the tile with the `visibility` field instead, and bring " +
        "it back when it is. That is also how a server-driven screen should model it: the action is either on offer or absent.",
    use = listOf(
        "The screen has one dominant action that creates something, such as Add, Compose or New chat.",
        "The action must stay reachable while the content scrolls, so it floats instead of sitting in the content.",
        "The icon alone is universally understood and no label is needed.",
        "You want to change its availability from an event, by hiding and showing it instead of graying it out.",
    ),
    avoid = listOf(
        "Several actions are equally important: a FAB promises that exactly one is, so use Button or a toolbar.",
        "The label matters more than the icon: ExtendedFloatingActionButton keeps the text.",
        "The action is destructive, rare or secondary: a FAB gives it a prominence it should not have.",
        "One floating entry must offer a few related actions: FloatingActionButtonMenu groups them.",
    ),
    mainDemo = {
        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
            FloatingActionButton(
                icon = icon("add"),
                size = smallFloatingActionButton(),
                events = { setText(EventTriggers.onClick(), "fab_try_status", "Small: 40dp container, 24dp icon") }
            )
            FloatingActionButton(
                icon = icon("add"),
                size = standardFloatingActionButton(),
                events = { setText(EventTriggers.onClick(), "fab_try_status", "Standard: 56dp container, 24dp icon") }
            )
            FloatingActionButton(
                icon = icon("add"),
                size = expressiveMediumFloatingActionButton(),
                events = { setText(EventTriggers.onClick(), "fab_try_status", "Expressive medium: 80dp container, 28dp icon") }
            )
            FloatingActionButton(
                icon = icon("add"),
                size = largeFloatingActionButton(),
                events = { setText(EventTriggers.onClick(), "fab_try_status", "Large: 96dp container, 36dp icon") }
            )
        }
        SimpleText(id = "fab_try_status", text = FAB_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = { setText(EventTriggers.onClick(), "fab_try_status", FAB_TRY_DEFAULT) }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "To-do list where the add button gives way to a reset",
            scenario = "The FAB adds a task and then steps aside. AddTiles bakes its ids into the screen when the server builds it, so firing " +
                "it a second time would insert the same ids again and break keyed lists. The chain therefore does three things in one " +
                "success trigger: it hides the empty state, hides the FAB, and reveals a Clear list button. Clear list wipes the column and " +
                "swaps the three back, so the screen can be run any number of times and always ends where it began.",
            code = """
                SimpleText(id = "todo_empty", text = "No tasks yet. Tap + to add one.")
                Column(id = "todo_list", arrangement = arrangeVerticallySpacedBy(8)) {}
                FloatingActionButton(
                    id = "todo_add",
                    icon = icon("add"),
                    events = {
                        AddTiles(
                            trigger = EventTriggers.onClick(),
                            groupingTileId = "todo_list",
                            tiles = { SimpleText(text = "Buy milk") },
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onSuccess(),
                                    updates = {
                                        update("todo_empty", inlineTileUpdateData("visibility" to "GONE"))
                                        update("todo_add", inlineTileUpdateData("visibility" to "GONE"))
                                        update("todo_clear", inlineTileUpdateData("visibility" to "VISIBLE"))
                                    }
                                )
                            }
                        )
                    }
                )
                Button(
                    id = "todo_clear",
                    text = "Clear list",
                    buttonType = outlinedButton(),
                    visibility = gone(),
                    events = {
                        WipeTiles(
                            trigger = EventTriggers.onClick(),
                            groupingTileId = "todo_list",
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onSuccess(),
                                    updates = {
                                        update("todo_empty", inlineTileUpdateData("visibility" to "VISIBLE"))
                                        update("todo_add", inlineTileUpdateData("visibility" to "VISIBLE"))
                                        update("todo_clear", inlineTileUpdateData("visibility" to "GONE"))
                                    }
                                )
                            }
                        )
                    }
                )
            """,
            demo = {
                SimpleText(id = "fab_todo_empty", text = "No tasks yet. Tap + to add one.", typography = typographyBodyLarge())
                Column(id = "fab_todo_list", arrangement = arrangeVerticallySpacedBy(8)) {}
                FloatingActionButton(
                    id = "fab_todo_add",
                    icon = icon("add"),
                    events = {
                        AddTiles(
                            trigger = EventTriggers.onClick(),
                            groupingTileId = "fab_todo_list",
                            tiles = { SimpleText(text = "Buy milk", typography = typographyBodyLarge()) },
                            events = {
                                patch(
                                    EventTriggers.onSuccess(),
                                    hidden("fab_todo_empty"),
                                    hidden("fab_todo_add"),
                                    shown("fab_todo_clear")
                                )
                            }
                        )
                    }
                )
                Button(
                    id = "fab_todo_clear",
                    text = "Clear list",
                    buttonType = outlinedButton(),
                    visibility = gone(),
                    events = {
                        WipeTiles(
                            trigger = EventTriggers.onClick(),
                            groupingTileId = "fab_todo_list",
                            events = {
                                patch(
                                    EventTriggers.onSuccess(),
                                    shown("fab_todo_empty"),
                                    shown("fab_todo_add"),
                                    hidden("fab_todo_clear")
                                )
                            }
                        )
                    }
                )
            }
        ),
        ShowroomUseCase(
            title = "Post button that disappears while the user is offline",
            scenario = "A feed lets people post, but only with a connection. A FAB cannot be disabled, so the Offline mode toggle drives its " +
                "visibility: checking it hides the FAB and says why, unchecking brings it back. The two triggers are exact opposites, so the " +
                "screen can be toggled endlessly and the FAB and the message never disagree.",
            code = """
                ToggleButton(
                    checked = false,
                    text = "Offline mode",
                    icon = icon("wifi_off"),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onCheck(),
                            updates = {
                                update("post_fab", inlineTileUpdateData("visibility" to "GONE"))
                                update("post_status", inlineTileUpdateData("text" to "Offline: posting is unavailable"))
                            }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onUncheck(),
                            updates = {
                                update("post_fab", inlineTileUpdateData("visibility" to "VISIBLE"))
                                update("post_status", inlineTileUpdateData("text" to "Online: you can post"))
                            }
                        )
                    }
                )
                SimpleText(id = "post_status", text = "Online: you can post")
                FloatingActionButton(
                    id = "post_fab",
                    icon = icon("edit"),
                    events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "New post") }
                )
            """,
            demo = {
                ToggleButton(
                    checked = false,
                    text = "Offline mode",
                    icon = icon("wifi_off"),
                    events = {
                        patch(
                            EventTriggers.onCheck(),
                            hidden("fab_post_fab"),
                            FieldUpdate("fab_post_status", "text", "Offline: posting is unavailable")
                        )
                        patch(
                            EventTriggers.onUncheck(),
                            shown("fab_post_fab"),
                            FieldUpdate("fab_post_status", "text", "Online: you can post")
                        )
                    }
                )
                SimpleText(id = "fab_post_status", text = "Online: you can post", typography = typographyBodyLarge())
                FloatingActionButton(
                    id = "fab_post_fab",
                    icon = icon("edit"),
                    events = { toast(EventTriggers.onClick(), "New post") }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("ExtendedFloatingActionButton", "The same action with a text label"),
        tileRelation("FloatingActionButtonMenu", "One FAB that opens several related actions"),
        tileRelation("IconButton", "A quiet icon action for toolbars and rows"),
        tileRelation("Button", "An in-content action with a label"),
        eventRelation("AddTiles", "Grow a list from an event"),
        eventRelation("WipeTiles", "Empty a container and start over"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "There is no `enabled` and no `loading`. To make the action unavailable, patch `visibility` to GONE with UpdateTiles and back to " +
                "VISIBLE later. Hiding keeps the tile in the tree, so a later patch can still find it by id."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`size` picks both the composable and the icon size, and whatever `size` you set on the icon is overridden. `DEFAULT` is the " +
                "small FAB and `MEDIUM` is the standard one with a 28dp icon: both names are kept so JSON written for earlier versions renders " +
                "the same. Prefer the Material names `SMALL`, `STANDARD`, `EXPRESSIVE_MEDIUM` and `LARGE` in new screens."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Setting only `containerColor` also changes the content color, to the one that contrasts with it, so the icon stays readable. " +
                "Pass `contentColor` only when you want something else."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Do not fire the same AddTiles twice from a repeatable trigger. Its tiles are built once and keep their ids, so a second run " +
                "re-inserts them. Hide the source, as the to-do example does, or fetch fresh tiles from the server for every addition."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The tile wraps its content on both axes by default, so the FAB takes its own size and the layout around it decides where it sits."
        ),
    ),
)

private const val ICON_BUTTON_TRY_DEFAULT = "Tap an icon button"

private fun iconButtonEditorial() = ShowroomEditorial(
    summary = "A compact, label-less action in four styles, from a bare icon to a filled one, with its own loading state and an optional badge.",
    overview = "IconButton is the workhorse of toolbars, app bars and list rows: an icon, a 48dp touch target and nothing else. The " +
        "`buttonType` picks the Material 3 composable. The default draws only the icon, the filled and filled tonal variants add a container " +
        "that raises the emphasis, and the outlined variant draws a border. Colors and shape apply to all four, and `border` to the " +
        "outlined one.\n\n" +
        "Unlike a floating action button, it can be turned off, and it has a built-in loading state. With `loading` set the icon is replaced " +
        "by a spinner and the button is disabled for real, so a slow action cannot be fired twice. Both flags can be changed at runtime, " +
        "which makes an IconButton the natural control for refresh, save and send actions that take a moment.",
    use = listOf(
        "Toolbars, app bars and list rows: back, share, search, more, edit, delete.",
        "The icon alone is understood, and the action fits in a 48dp target.",
        "An action takes a moment and must not be tapped twice: use `loading` for it.",
        "The icon needs a notification marker, such as a count: attach a Badge.",
    ),
    avoid = listOf(
        "The action needs a label to be understood: Button spells it out.",
        "The control has an on and an off state: IconToggleButton keeps the state for you.",
        "It is the main action of the screen: FloatingActionButton gives it the right prominence.",
        "The icon is purely decorative: use Icon, which is not interactive.",
    ),
    mainDemo = {
        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
            IconButton(
                icon = icon("favorite"),
                events = { setText(EventTriggers.onClick(), "icon_button_try_status", "Default: only the icon") }
            )
            IconButton(
                icon = icon("favorite"),
                buttonType = filledIconButton(),
                events = { setText(EventTriggers.onClick(), "icon_button_try_status", "Filled: highest emphasis") }
            )
            IconButton(
                icon = icon("favorite"),
                buttonType = filledTonalIconButton(),
                events = { setText(EventTriggers.onClick(), "icon_button_try_status", "Filled tonal: medium emphasis") }
            )
            IconButton(
                icon = icon("favorite"),
                buttonType = outlinedIconButton(),
                events = { setText(EventTriggers.onClick(), "icon_button_try_status", "Outlined: a border instead of a fill") }
            )
        }
        SimpleText(id = "icon_button_try_status", text = ICON_BUTTON_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset",
            buttonType = textButton(),
            events = { setText(EventTriggers.onClick(), "icon_button_try_status", ICON_BUTTON_TRY_DEFAULT) }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Refresh button that cannot be tapped twice",
            scenario = "A dashboard shows when it was last updated. Tapping refresh turns the button into a spinner and writes Refreshing in " +
                "the same UpdateTiles. With `loading` set the button is really disabled, so a second tap cannot start a second request. " +
                "A countdown stands in for the network call, and the closing UpdateTiles clears `loading` and writes the result. Swap the " +
                "countdown for SendNetworkRequest and route onSuccess and onFailure to two different messages in production.",
            code = """
                SimpleText(id = "refresh_status", text = "Updated 3 hours ago")
                IconButton(
                    id = "refresh_button",
                    icon = icon("refresh"),
                    buttonType = filledTonalIconButton(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("refresh_button", inlineTileUpdateData("loading" to true))
                                update("refresh_status", inlineTileUpdateData("text" to "Refreshing..."))
                            },
                            events = {
                                StartCountdownTimer(
                                    trigger = EventTriggers.onSuccess(),
                                    timerData = seconds(initial = 2, step = 1),
                                    events = {
                                        UpdateTiles(
                                            trigger = EventTriggers.onTimeFinish(),
                                            updates = {
                                                update("refresh_button", inlineTileUpdateData("loading" to false))
                                                update("refresh_status", inlineTileUpdateData("text" to "Updated just now"))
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
                SimpleText(id = "icon_refresh_status", text = "Updated 3 hours ago", typography = typographyBodyLarge())
                IconButton(
                    id = "icon_refresh_button",
                    icon = icon("refresh"),
                    buttonType = filledTonalIconButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("icon_refresh_button", "loading", true),
                            FieldUpdate("icon_refresh_status", "text", "Refreshing..."),
                            events = {
                                afterSeconds(EventTriggers.onSuccess(), 2) {
                                    patch(
                                        EventTriggers.onTimeFinish(),
                                        FieldUpdate("icon_refresh_button", "loading", false),
                                        FieldUpdate("icon_refresh_status", "text", "Updated just now")
                                    )
                                }
                            }
                        )
                    }
                )
            }
        ),
        ShowroomUseCase(
            title = "Delete with undo",
            scenario = "A saved item sits in a row with a favorite and a delete action. Delete hides the item, shows an Item deleted line and " +
                "an Undo icon, and hides the delete button so it cannot be fired on something already gone. Undo restores all of it. Each " +
                "step is the exact inverse of the other, so the row can be deleted and restored forever, and the delete icon is " +
                "recolored with the error role to flag it as destructive.",
            code = """
                Row(alignment = alignVerticallyToCenter()) {
                    SimpleText(id = "saved_item", text = "Trip to Lisbon, 12 photos")
                    SimpleText(id = "saved_deleted", text = "Item deleted", visibility = gone())
                    IconButton(
                        id = "saved_delete",
                        icon = icon("delete"),
                        colors = iconButtonColors(contentColor = color(themeColorError())),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("saved_item", inlineTileUpdateData("visibility" to "GONE"))
                                    update("saved_deleted", inlineTileUpdateData("visibility" to "VISIBLE"))
                                    update("saved_delete", inlineTileUpdateData("visibility" to "GONE"))
                                    update("saved_undo", inlineTileUpdateData("visibility" to "VISIBLE"))
                                }
                            )
                        }
                    )
                    IconButton(
                        id = "saved_undo",
                        icon = icon("undo"),
                        visibility = gone(),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("saved_item", inlineTileUpdateData("visibility" to "VISIBLE"))
                                    update("saved_deleted", inlineTileUpdateData("visibility" to "GONE"))
                                    update("saved_delete", inlineTileUpdateData("visibility" to "VISIBLE"))
                                    update("saved_undo", inlineTileUpdateData("visibility" to "GONE"))
                                }
                            )
                        }
                    )
                }
            """,
            demo = {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                    SimpleText(id = "icon_saved_item", text = "Trip to Lisbon, 12 photos", typography = typographyBodyLarge())
                    SimpleText(id = "icon_saved_deleted", text = "Item deleted", typography = typographyBodyLarge(), visibility = gone())
                    IconButton(
                        id = "icon_saved_delete",
                        icon = icon("delete"),
                        colors = iconButtonColors(contentColor = color(themeColorError())),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                hidden("icon_saved_item"),
                                shown("icon_saved_deleted"),
                                hidden("icon_saved_delete"),
                                shown("icon_saved_undo")
                            )
                        }
                    )
                    IconButton(
                        id = "icon_saved_undo",
                        icon = icon("undo"),
                        visibility = gone(),
                        events = {
                            patch(
                                EventTriggers.onClick(),
                                shown("icon_saved_item"),
                                hidden("icon_saved_deleted"),
                                shown("icon_saved_delete"),
                                hidden("icon_saved_undo")
                            )
                        }
                    )
                }
            }
        ),
    ),
    related = listOf(
        tileRelation("IconToggleButton", "An icon with an on and an off state"),
        tileRelation("Button", "A labeled action"),
        tileRelation("FloatingActionButton", "The main action of a screen"),
        tileRelation("Badge", "A count or dot drawn over the icon"),
        tileRelation("TopAppBar", "Where action icons usually live"),
        eventRelation("UpdateTiles", "Toggle loading, enabled and visibility"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "`enabled` has no default: it must always be passed. `loading` forces the button disabled for real, so `enabled` is ignored " +
                "while a spinner is showing, and the badge is not drawn while it is."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`colors` replaces only the colors you pass; the rest keep the default of the chosen variant. That is why recoloring just the " +
                "content color of a delete icon needs no other change."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`border` only applies to the outlined variant and replaces its default outline. The other three ignore it, as Compose does."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Every state your event chain turns on needs an event that turns it off. Pair `loading = true` with a `loading = false` at the " +
                "end of every path, including onFailure, or a failed request leaves a spinner forever."
        ),
    ),
)

private const val EFAB_TRY_STATUS = "Expanded: icon and label"

private fun extendedFabEditorial() = ShowroomEditorial(
    summary = "A floating action button with a text label that can collapse back to an icon: the main action of the screen, named out loud.",
    overview = "ExtendedFloatingActionButton trades some of the compactness of a FAB for clarity. The label says what the action is, " +
        "which matters when an icon could mean several things, or when first-time users have not learned yet what the pencil does. " +
        "It comes in four sizes, from the default to large, and takes the same shape, color and elevation overrides as the FAB.\n\n" +
        "Its second trick is `expanded`. With an icon set, `expanded = false` collapses the button to the icon alone, and back to " +
        "the full width when it is `true` again. That is the usual answer to scrolling: show the label while the user is at the top " +
        "and shrink out of the way once they start reading. Without an icon there is nothing to collapse to, so the label simply stays.",
    use = listOf(
        "The main action is not obvious from an icon, such as Compose, Check out or Start trip.",
        "There is room, and the label helps first-time users.",
        "The button should shrink while the user reads, using `expanded`.",
        "The action creates or starts something in the current context.",
    ),
    avoid = listOf(
        "Space is tight or the icon is already clear: FloatingActionButton is smaller.",
        "Several actions have equal weight: Button, or a menu from FloatingActionButtonMenu.",
        "The action is secondary or destructive: a floating label gives it too much weight.",
        "You need `enabled` or `loading`: like the FAB, this tile has neither.",
    ),
    mainDemo = {
        ToggleButton(
            checked = false,
            text = "Collapse",
            icon = icon("unfold_less"),
            events = {
                patch(
                    EventTriggers.onCheck(),
                    FieldUpdate("efab_try", "expanded", false),
                    FieldUpdate("efab_try_status", "text", "Collapsed: icon only")
                )
                patch(
                    EventTriggers.onUncheck(),
                    FieldUpdate("efab_try", "expanded", true),
                    FieldUpdate("efab_try_status", "text", EFAB_TRY_STATUS)
                )
            }
        )
        ExtendedFloatingActionButton(
            id = "efab_try",
            text = "Compose",
            icon = icon("edit"),
            events = { toast(EventTriggers.onClick(), "New message") }
        )
        SimpleText(id = "efab_try_status", text = EFAB_TRY_STATUS, typography = typographyBodyLarge())
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Compose action that opens and discards a draft",
            scenario = "An inbox has one Compose button. Pressing it hides the button, because a second draft cannot be started, and reveals a " +
                "draft card with a Discard button. Discard puts everything back. The extended FAB has no `enabled`, so the screen never " +
                "grays it out: the action is either on offer or hidden, and the draft card and the FAB are never visible together.",
            code = """
                ExtendedFloatingActionButton(
                    id = "compose_fab",
                    text = "Compose",
                    icon = icon("edit"),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("compose_fab", inlineTileUpdateData("visibility" to "GONE"))
                                update("draft_card", inlineTileUpdateData("visibility" to "VISIBLE"))
                            }
                        )
                    }
                )
                Column(id = "draft_card", visibility = gone(), arrangement = arrangeVerticallySpacedBy(8)) {
                    SimpleText(text = "Draft: no recipient, no subject")
                    Button(
                        text = "Discard draft",
                        buttonType = outlinedButton(),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update("compose_fab", inlineTileUpdateData("visibility" to "VISIBLE"))
                                    update("draft_card", inlineTileUpdateData("visibility" to "GONE"))
                                }
                            )
                        }
                    )
                }
            """,
            demo = {
                ExtendedFloatingActionButton(
                    id = "efab_compose",
                    text = "Compose",
                    icon = icon("edit"),
                    events = { patch(EventTriggers.onClick(), hidden("efab_compose"), shown("efab_draft")) }
                )
                Column(id = "efab_draft", visibility = gone(), arrangement = arrangeVerticallySpacedBy(8)) {
                    SimpleText(text = "Draft: no recipient, no subject", typography = typographyBodyLarge())
                    Button(
                        text = "Discard draft",
                        buttonType = outlinedButton(),
                        events = { patch(EventTriggers.onClick(), shown("efab_compose"), hidden("efab_draft")) }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "Pay button with a cancel window and a way back",
            scenario = "A checkout ends with a prominent Pay action. Pressing it replaces the button with a Processing line and a Cancel button, " +
                "and a countdown stands in for the payment gateway. When it ends the screen shows Paid and a Start over button; Cancel, pressed " +
                "before that, goes straight back to the Pay button. Because the extended FAB is hidden for the whole transaction, a double tap " +
                "cannot charge twice, and Start over lets the flow be tried again.",
            code = """
                ExtendedFloatingActionButton(
                    id = "pay_fab",
                    text = "Pay 59.90",
                    icon = icon("lock"),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("pay_fab", inlineTileUpdateData("visibility" to "GONE"))
                                update("pay_status", inlineTileUpdateData("text" to "Processing payment..."))
                                update("pay_cancel", inlineTileUpdateData("visibility" to "VISIBLE"))
                            },
                            events = {
                                StartCountdownTimer(
                                    trigger = EventTriggers.onSuccess(),
                                    timerData = seconds(initial = 3, step = 1),
                                    events = {
                                        UpdateTiles(
                                            trigger = EventTriggers.onTimeFinish(),
                                            updates = {
                                                update("pay_status", inlineTileUpdateData("text" to "Paid. Thank you!"))
                                                update("pay_cancel", inlineTileUpdateData("visibility" to "GONE"))
                                                update("pay_restart", inlineTileUpdateData("visibility" to "VISIBLE"))
                                            }
                                        )
                                    }
                                )
                            }
                        )
                    }
                )
                SimpleText(id = "pay_status", text = "Order total: 59.90")
                Button(id = "pay_cancel", text = "Cancel", visibility = gone(), events = { /* show pay_fab, restore the total */ })
                Button(id = "pay_restart", text = "Start over", visibility = gone(), events = { /* show pay_fab, restore the total */ })
            """,
            demo = {
                ExtendedFloatingActionButton(
                    id = "efab_pay",
                    text = "Pay 59.90",
                    icon = icon("lock"),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            hidden("efab_pay"),
                            FieldUpdate("efab_pay_status", "text", "Processing payment..."),
                            shown("efab_pay_cancel"),
                            events = {
                                afterSeconds(EventTriggers.onSuccess(), 3) {
                                    patch(
                                        EventTriggers.onTimeFinish(),
                                        FieldUpdate("efab_pay_status", "text", "Paid. Thank you!"),
                                        hidden("efab_pay_cancel"),
                                        shown("efab_pay_restart")
                                    )
                                }
                            }
                        )
                    }
                )
                SimpleText(id = "efab_pay_status", text = "Order total: 59.90", typography = typographyBodyLarge())
                Button(
                    id = "efab_pay_cancel",
                    text = "Cancel",
                    buttonType = outlinedButton(),
                    visibility = gone(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            shown("efab_pay"),
                            FieldUpdate("efab_pay_status", "text", "Order total: 59.90"),
                            hidden("efab_pay_cancel")
                        )
                    }
                )
                Button(
                    id = "efab_pay_restart",
                    text = "Start over",
                    buttonType = textButton(),
                    visibility = gone(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            shown("efab_pay"),
                            FieldUpdate("efab_pay_status", "text", "Order total: 59.90"),
                            hidden("efab_pay_restart")
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("FloatingActionButton", "The icon-only version"),
        tileRelation("FloatingActionButtonMenu", "One floating entry that opens several actions"),
        tileRelation("Button", "An in-content action"),
        tileRelation("SplitButton", "A main action plus a menu of alternatives"),
        eventRelation("UpdateTiles", "Collapse, hide and show the button by id"),
        eventRelation("StartCountdownTimer", "Sequence the steps of a flow"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`expanded = false` collapses the button to its icon, but only when an `icon` is set. Without one there is nothing to collapse " +
                "to, so the label stays. `null` keeps the Compose default, which is expanded."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "There is no `enabled`: to take the action away, patch `visibility`. Anything you hide must have an event that shows it again."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Setting only `containerColor` also changes the content color to the one that contrasts with it. Pass `contentColor` only to " +
                "break that pairing on purpose."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`size` selects a different Material 3 composable instead of scaling one: DEFAULT, SMALL, MEDIUM and LARGE are four distinct " +
                "composables, so check a size change on the real screen."
        ),
    ),
)

private const val ICON_TOGGLE_TRY_DEFAULT = "Nothing toggled yet"

private fun iconToggleButtonEditorial() = ShowroomEditorial(
    summary = "An icon with two states, such as bookmark or favorite. The client flips it instantly, and the server hears about it.",
    overview = "IconToggleButton keeps a boolean in the tile. A tap flips `checked` in the client at once, without waiting for any " +
        "response, and then fires OnCheck or OnUncheck followed by OnCheckChanged, so a server-driven screen reacts without making the " +
        "interface feel slow. `icon` is drawn while unchecked and `checkedIcon` while checked, which is how a bookmark goes from an outline to " +
        "a solid shape. With no `checkedIcon`, one icon is drawn in both states and the container does the talking.\n\n" +
        "A server update of `checked` replaces whatever the user did, which gives you the reset: patch it to false and the control " +
        "returns to its initial state. The four variants (default, filled, filled tonal and outlined) change only the container.",
    use = listOf(
        "A binary state the user flips often: bookmark, like, mute, pin, lock.",
        "The icon changes shape between the states, such as an outlined and a solid bookmark.",
        "You want instant feedback, with the server reacting through triggers.",
        "A screen needs a master switch that other tiles follow, by listening to OnCheck and OnUncheck.",
    ),
    avoid = listOf(
        "The action runs once and is not a state: IconButton fires OnClick and keeps nothing.",
        "The state needs a text label to be understood: ToggleButton or a Switch.",
        "The choice is one of several options: use a segmented button row.",
        "The state is a form value to submit: Checkbox is the standard control for it.",
    ),
    mainDemo = {
        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
            IconToggleButton(
                id = "icon_toggle_try_default",
                icon = icon("star_border"),
                checkedIcon = icon("star"),
                checked = false,
                events = {
                    setText(EventTriggers.onCheck(), "icon_toggle_try_status", "Default: on")
                    setText(EventTriggers.onUncheck(), "icon_toggle_try_status", "Default: off")
                }
            )
            IconToggleButton(
                id = "icon_toggle_try_filled",
                icon = icon("star_border"),
                checkedIcon = icon("star"),
                checked = false,
                buttonType = filledIconToggleButton(),
                events = {
                    setText(EventTriggers.onCheck(), "icon_toggle_try_status", "Filled: on")
                    setText(EventTriggers.onUncheck(), "icon_toggle_try_status", "Filled: off")
                }
            )
            IconToggleButton(
                id = "icon_toggle_try_tonal",
                icon = icon("star_border"),
                checkedIcon = icon("star"),
                checked = false,
                buttonType = filledTonalIconToggleButton(),
                events = {
                    setText(EventTriggers.onCheck(), "icon_toggle_try_status", "Filled tonal: on")
                    setText(EventTriggers.onUncheck(), "icon_toggle_try_status", "Filled tonal: off")
                }
            )
            IconToggleButton(
                id = "icon_toggle_try_outlined",
                icon = icon("star_border"),
                checkedIcon = icon("star"),
                checked = false,
                buttonType = outlinedIconToggleButton(),
                events = {
                    setText(EventTriggers.onCheck(), "icon_toggle_try_status", "Outlined: on")
                    setText(EventTriggers.onUncheck(), "icon_toggle_try_status", "Outlined: off")
                }
            )
        }
        SimpleText(id = "icon_toggle_try_status", text = ICON_TOGGLE_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset all",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("icon_toggle_try_default", "checked", false),
                    FieldUpdate("icon_toggle_try_filled", "checked", false),
                    FieldUpdate("icon_toggle_try_tonal", "checked", false),
                    FieldUpdate("icon_toggle_try_outlined", "checked", false),
                    FieldUpdate("icon_toggle_try_status", "text", ICON_TOGGLE_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Reading list with a clear-all button",
            scenario = "Three articles each carry a bookmark toggle and a status line that follows it, Saved or Not saved. Each toggle updates " +
                "only its own line, so the rows are independent. Clear all patches every `checked` back to false and rewrites every line " +
                "in one event, so the list returns to a known state however many articles were bookmarked and in whatever order.",
            code = """
                Row(alignment = alignVerticallyToCenter()) {
                    IconToggleButton(
                        id = "bm_1",
                        icon = icon("bookmark_border"),
                        checkedIcon = icon("bookmark"),
                        checked = false,
                        events = {
                            UpdateTiles(trigger = EventTriggers.onCheck(), updates = { update("bm_1_status", inlineTileUpdateData("text" to "Saved")) })
                            UpdateTiles(trigger = EventTriggers.onUncheck(), updates = { update("bm_1_status", inlineTileUpdateData("text" to "Not saved")) })
                        }
                    )
                    SimpleText(text = "Why layouts are decided on the server")
                    SimpleText(id = "bm_1_status", text = "Not saved")
                }
                // the other two articles repeat the row with their own ids
                Button(
                    text = "Clear all",
                    buttonType = textButton(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("bm_1", inlineTileUpdateData("checked" to false))
                                update("bm_1_status", inlineTileUpdateData("text" to "Not saved"))
                            }
                        )
                    }
                )
            """,
            demo = {
                listOf(
                    "bm_a" to "Why layouts are decided on the server",
                    "bm_b" to "Ten rules for readable dashboards",
                    "bm_c" to "A tour of the Material 3 shape scale"
                ).forEach { (id, title) ->
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        IconToggleButton(
                            id = id,
                            icon = icon("bookmark_border"),
                            checkedIcon = icon("bookmark"),
                            checked = false,
                            events = {
                                setText(EventTriggers.onCheck(), "${id}_status", "Saved")
                                setText(EventTriggers.onUncheck(), "${id}_status", "Not saved")
                            }
                        )
                        SimpleText(text = title, typography = typographyBodyLarge())
                        SimpleText(id = "${id}_status", text = "Not saved", typography = typographyBodyLarge())
                    }
                }
                Button(
                    text = "Clear all",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("bm_a", "checked", false),
                            FieldUpdate("bm_b", "checked", false),
                            FieldUpdate("bm_c", "checked", false),
                            FieldUpdate("bm_a_status", "text", "Not saved"),
                            FieldUpdate("bm_b_status", "text", "Not saved"),
                            FieldUpdate("bm_c_status", "text", "Not saved")
                        )
                    }
                )
            }
        ),
        ShowroomUseCase(
            title = "Document lock that gates the edit action",
            scenario = "A shared document has a lock toggle. Checking it disables the Edit button and says who is blocked; unchecking it enables " +
                "the button and clears the message. The button is never toggled directly, only through the lock, so the two cannot disagree. " +
                "The same OnCheck and OnUncheck pair drives any dependent control, such as a form that becomes read-only.",
            code = """
                IconToggleButton(
                    icon = icon("lock_open"),
                    checkedIcon = icon("lock"),
                    checked = false,
                    buttonType = filledTonalIconToggleButton(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onCheck(),
                            updates = {
                                update("doc_edit", inlineTileUpdateData("enabled" to false))
                                update("doc_status", inlineTileUpdateData("text" to "Locked: editing is blocked"))
                            }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onUncheck(),
                            updates = {
                                update("doc_edit", inlineTileUpdateData("enabled" to true))
                                update("doc_status", inlineTileUpdateData("text" to "Unlocked: anyone can edit"))
                            }
                        )
                    }
                )
                Button(id = "doc_edit", text = "Edit document", events = { /* open the editor */ })
                SimpleText(id = "doc_status", text = "Unlocked: anyone can edit")
            """,
            demo = {
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                    IconToggleButton(
                        icon = icon("lock_open"),
                        checkedIcon = icon("lock"),
                        checked = false,
                        buttonType = filledTonalIconToggleButton(),
                        events = {
                            patch(
                                EventTriggers.onCheck(),
                                FieldUpdate("icon_doc_edit", "enabled", false),
                                FieldUpdate("icon_doc_status", "text", "Locked: editing is blocked")
                            )
                            patch(
                                EventTriggers.onUncheck(),
                                FieldUpdate("icon_doc_edit", "enabled", true),
                                FieldUpdate("icon_doc_status", "text", "Unlocked: anyone can edit")
                            )
                        }
                    )
                    Button(
                        id = "icon_doc_edit",
                        text = "Edit document",
                        events = { toast(EventTriggers.onClick(), "Editor opened") }
                    )
                }
                SimpleText(id = "icon_doc_status", text = "Unlocked: anyone can edit", typography = typographyBodyLarge())
            }
        ),
    ),
    related = listOf(
        tileRelation("ToggleButton", "A toggle with a label"),
        tileRelation("IconButton", "A one-shot icon action"),
        tileRelation("Switch", "A settings-style on and off"),
        tileRelation("Checkbox", "A form value to submit"),
        eventRelation("UpdateTiles", "Set `checked` back from the server"),
        eventRelation("GetData", "Read the current `checked` value"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "A tap flips `checked` in the client at once and fires OnCheck or OnUncheck, then OnCheckChanged. Listen to the first two when " +
                "the two states do different things, and to OnCheckChanged when they share a handler."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "To reset a toggle, patch `checked` with UpdateTiles. The server value replaces the client state, so a Reset button can restore " +
                "a whole group in one event."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`border` applies only to the outlined variant. `enabled = false` makes the button ignore taps and fire nothing; `null` is enabled."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The tile exposes `checked` under the key a GetData read asks for, so a later event can read the current value without " +
                "having been told by a trigger."
        ),
    ),
)

private const val TOGGLE_TRY_DEFAULT = "Nothing toggled yet"

private fun toggleButtonEditorial() = ShowroomEditorial(
    summary = "A button that stays pressed: a label, an optional icon, and a checked look with its own shape and colors.",
    overview = "ToggleButton is the labeled sibling of IconToggleButton, and the Material 3 Expressive way to show a mode that is on or off. " +
        "It keeps `checked` in the client, flips it on every tap, and fires OnCheck or OnUncheck and then OnCheckChanged. The four variants " +
        "(default, elevated, tonal and outlined) set the resting look, and `shapes` can give the resting, pressed and checked states " +
        "different corners, which is what makes an Expressive toggle visibly morph when it is pressed.\n\n" +
        "Because the label stays the same and the state lives in the look, it suits filters and modes with a clear name. A server " +
        "update of `checked` replaces whatever the user did, which is how a Reset button works, and `enabled` takes the control out " +
        "of play while a master switch is on.",
    use = listOf(
        "A feature or filter the user turns on and off, with a label that names it.",
        "A mode, such as Offline or Compact view, that other tiles should follow.",
        "You want a more prominent control than a Switch, for example in a toolbar.",
        "The checked state should look different in shape as well as color.",
    ),
    avoid = listOf(
        "Exactly one of several options must be chosen: SingleChoiceSegmentedButtonRow.",
        "The action runs once and is not a state: Button.",
        "An icon alone is clear enough: IconToggleButton is more compact.",
        "The state is a form value to submit: Checkbox or Switch is what people expect there.",
    ),
    mainDemo = {
        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
            ToggleButton(
                id = "toggle_try_default",
                checked = false,
                text = "Default",
                events = {
                    setText(EventTriggers.onCheck(), "toggle_try_status", "Default: on")
                    setText(EventTriggers.onUncheck(), "toggle_try_status", "Default: off")
                }
            )
            ToggleButton(
                id = "toggle_try_elevated",
                checked = false,
                text = "Elevated",
                buttonType = elevatedToggleButton(),
                events = {
                    setText(EventTriggers.onCheck(), "toggle_try_status", "Elevated: on")
                    setText(EventTriggers.onUncheck(), "toggle_try_status", "Elevated: off")
                }
            )
            ToggleButton(
                id = "toggle_try_tonal",
                checked = false,
                text = "Tonal",
                buttonType = tonalToggleButton(),
                events = {
                    setText(EventTriggers.onCheck(), "toggle_try_status", "Tonal: on")
                    setText(EventTriggers.onUncheck(), "toggle_try_status", "Tonal: off")
                }
            )
            ToggleButton(
                id = "toggle_try_outlined",
                checked = false,
                text = "Outlined",
                buttonType = outlinedToggleButton(),
                events = {
                    setText(EventTriggers.onCheck(), "toggle_try_status", "Outlined: on")
                    setText(EventTriggers.onUncheck(), "toggle_try_status", "Outlined: off")
                }
            )
        }
        SimpleText(id = "toggle_try_status", text = TOGGLE_TRY_DEFAULT, typography = typographyBodyLarge())
        Button(
            text = "Reset all",
            buttonType = textButton(),
            events = {
                patch(
                    EventTriggers.onClick(),
                    FieldUpdate("toggle_try_default", "checked", false),
                    FieldUpdate("toggle_try_elevated", "checked", false),
                    FieldUpdate("toggle_try_tonal", "checked", false),
                    FieldUpdate("toggle_try_outlined", "checked", false),
                    FieldUpdate("toggle_try_status", "text", TOGGLE_TRY_DEFAULT)
                )
            }
        )
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Do not disturb that locks the channel toggles",
            scenario = "Three channel toggles, Push, Email and SMS, hold the user's preferences. A Do not disturb toggle on top is a master " +
                "switch: checking it disables all three and says so, unchecking it enables them again with their own states intact. Nothing " +
                "is reset by the master, so turning it off returns the user to exactly the preferences they had before, which is the " +
                "behavior people expect from such a switch.",
            code = """
                ToggleButton(
                    checked = false,
                    text = "Do not disturb",
                    icon = icon("do_not_disturb_on"),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onCheck(),
                            updates = {
                                update("ch_push", inlineTileUpdateData("enabled" to false))
                                update("ch_email", inlineTileUpdateData("enabled" to false))
                                update("ch_sms", inlineTileUpdateData("enabled" to false))
                                update("ch_status", inlineTileUpdateData("text" to "Do not disturb is on"))
                            }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onUncheck(),
                            updates = {
                                update("ch_push", inlineTileUpdateData("enabled" to true))
                                update("ch_email", inlineTileUpdateData("enabled" to true))
                                update("ch_sms", inlineTileUpdateData("enabled" to true))
                                update("ch_status", inlineTileUpdateData("text" to "Choose how to be notified"))
                            }
                        )
                    }
                )
                Row {
                    ToggleButton(id = "ch_push", checked = true, text = "Push")
                    ToggleButton(id = "ch_email", checked = true, text = "Email")
                    ToggleButton(id = "ch_sms", checked = false, text = "SMS")
                }
                SimpleText(id = "ch_status", text = "Choose how to be notified")
            """,
            demo = {
                ToggleButton(
                    checked = false,
                    text = "Do not disturb",
                    icon = icon("do_not_disturb_on"),
                    buttonType = tonalToggleButton(),
                    events = {
                        patch(
                            EventTriggers.onCheck(),
                            FieldUpdate("toggle_ch_push", "enabled", false),
                            FieldUpdate("toggle_ch_email", "enabled", false),
                            FieldUpdate("toggle_ch_sms", "enabled", false),
                            FieldUpdate("toggle_ch_status", "text", "Do not disturb is on")
                        )
                        patch(
                            EventTriggers.onUncheck(),
                            FieldUpdate("toggle_ch_push", "enabled", true),
                            FieldUpdate("toggle_ch_email", "enabled", true),
                            FieldUpdate("toggle_ch_sms", "enabled", true),
                            FieldUpdate("toggle_ch_status", "text", "Choose how to be notified")
                        )
                    }
                )
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    ToggleButton(id = "toggle_ch_push", checked = true, text = "Push")
                    ToggleButton(id = "toggle_ch_email", checked = true, text = "Email")
                    ToggleButton(id = "toggle_ch_sms", checked = false, text = "SMS")
                }
                SimpleText(id = "toggle_ch_status", text = "Choose how to be notified", typography = typographyBodyLarge())
            }
        ),
        ShowroomUseCase(
            title = "Preview panel that shows and hides with its toggle",
            scenario = "A form builder offers a Show preview toggle. Checking it reveals a preview card under the form, unchecking it hides the " +
                "card again, and a Reset button returns the toggle and the card to their initial state in one event. The card starts hidden " +
                "and the toggle starts unchecked, so the initial state is consistent, and every path ends in one of those two states.",
            code = """
                ToggleButton(
                    id = "preview_toggle",
                    checked = false,
                    text = "Show preview",
                    icon = icon("visibility"),
                    buttonType = outlinedToggleButton(),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onCheck(), updates = { update("preview_card", inlineTileUpdateData("visibility" to "VISIBLE")) })
                        UpdateTiles(trigger = EventTriggers.onUncheck(), updates = { update("preview_card", inlineTileUpdateData("visibility" to "GONE")) })
                    }
                )
                Column(id = "preview_card", visibility = gone()) {
                    SimpleText(text = "Preview: how the form looks to customers")
                }
                Button(
                    text = "Reset",
                    buttonType = textButton(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("preview_toggle", inlineTileUpdateData("checked" to false))
                                update("preview_card", inlineTileUpdateData("visibility" to "GONE"))
                            }
                        )
                    }
                )
            """,
            demo = {
                ToggleButton(
                    id = "toggle_preview",
                    checked = false,
                    text = "Show preview",
                    icon = icon("visibility"),
                    buttonType = outlinedToggleButton(),
                    events = {
                        patch(EventTriggers.onCheck(), shown("toggle_preview_card"))
                        patch(EventTriggers.onUncheck(), hidden("toggle_preview_card"))
                    }
                )
                Column(id = "toggle_preview_card", visibility = gone()) {
                    SimpleText(text = "Preview: how the form looks to customers", typography = typographyTitleMedium())
                }
                Button(
                    text = "Reset",
                    buttonType = textButton(),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            FieldUpdate("toggle_preview", "checked", false),
                            hidden("toggle_preview_card")
                        )
                    }
                )
            }
        ),
    ),
    related = listOf(
        tileRelation("IconToggleButton", "The icon-only toggle"),
        tileRelation("Switch", "Settings-style on and off"),
        tileRelation("FilterChip", "A toggle used for filtering"),
        tileRelation("SingleChoiceSegmentedButtonRow", "Pick exactly one of several"),
        eventRelation("UpdateTiles", "Set `checked` and `enabled` from an event"),
        eventRelation("EvaluateData", "Branch on the value a toggle sends"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "`shapes` takes a resting, a pressed and a checked shape, which is what lets an expressive toggle change its corners as it is " +
                "pressed and when it is on. Leave it `null` for the Compose shapes of the variant."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Disabling a toggle does not reset it. It keeps its `checked` value and ignores taps, which is usually what a master switch " +
                "wants, but patch `checked` as well when it should also be cleared."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Set the initial state of every dependent tile to match the initial `checked` of its toggle. A hidden card with an unchecked " +
                "toggle is consistent; a hidden card with a checked toggle is not."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "At least one of `text` and `icon` should be set, otherwise there is nothing to draw. The icon, when set, is drawn before the text."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The tile exposes `checked` under the key a GetData read asks for, so a later event can read the current state."
        ),
    ),
)
