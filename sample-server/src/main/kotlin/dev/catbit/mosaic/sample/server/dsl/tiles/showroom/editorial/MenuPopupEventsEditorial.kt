package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHigh
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.menu.ToggleMenu
import dev.catbit.mosaic.server.builder.event.builders.popup.TogglePopup
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignToBottomCenter
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.menu.Menu
import dev.catbit.mosaic.server.builder.tile.builders.popup.Popup
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

internal fun menuPopupEventsEditorial() = mapOf(
    "ToggleMenu" to toggleEditorial(Overlay.MENU),
    "TogglePopup" to toggleEditorial(Overlay.POPUP),
)

private enum class Overlay(val event: String, val tile: String, val idParam: String, val schemaEvent: String) {
    MENU("ToggleMenu", "Menu", "menuId", "MenuTileEvents.OnToggleMenu"),
    POPUP("TogglePopup", "Popup", "popupId", "PopupTileEvents.OnTogglePopup"),
}

private fun EventSchemaBuilderScope.toggle(
    overlay: Overlay,
    trigger: dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger,
    target: String,
    events: EventSchemaBuilderScope.() -> Unit = {},
) {
    when (overlay) {
        Overlay.MENU -> ToggleMenu(trigger = trigger, menuId = target, events = events)
        Overlay.POPUP -> TogglePopup(trigger = trigger, popupId = target, events = events)
    }
}

private fun EventSchemaBuilderScope.report(overlay: Overlay, prefix: String, label: String, target: String) {
    toggle(overlay, EventTriggers.onClick(), target) {
        setText(EventTriggers.onSuccess(), "${prefix}_result", "$label · onSuccess")
        setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "$label · onFailure · <||>")
    }
}

private fun TileSchemaBuilderScope.overlayTile(
    overlay: Overlay,
    prefix: String,
    anchorText: String,
    expanded: Boolean = false,
    closeOnPick: Boolean = true,
    focusable: Boolean = false,
) {
    val id = "${prefix}_${overlay.tile.lowercase()}"
    when (overlay) {
        Overlay.MENU -> Menu(
            id = id,
            expanded = expanded,
            items = {
                addMenuItem(id = "${id}_share", label = "Share", leadingIcon = icon("share"))
                addMenuItem(id = "${id}_favorite", label = "Favorite", leadingIcon = icon("star"))
                addMenuItem(id = "${id}_delete", label = "Delete", leadingIcon = icon("delete"))
            },
            events = {
                listOf("share" to "Share", "favorite" to "Favorite", "delete" to "Delete").forEach { (key, label) ->
                    val trigger = EventTriggers.onMenuItemClick("${id}_$key")
                    setText(trigger, "${prefix}_result", "$label picked")
                    if (closeOnPick) ToggleMenu(trigger = trigger, menuId = id)
                }
            },
            tiles = {
                Button(text = anchorText, events = { toggle(overlay, EventTriggers.onClick(), id) })
            }
        )
        Overlay.POPUP -> Popup(
            id = id,
            expanded = expanded,
            focusable = focusable,
            alignment = alignToBottomCenter(),
            tiles = {
                Button(text = anchorText, events = { toggle(overlay, EventTriggers.onClick(), id) })
            },
            popupTiles = {
                Column(
                    style = {
                        size(width = fixedHorizontally(220), height = wrapVertically())
                        padding(horizontal = 16, vertical = 12)
                        clip(roundedCornerShape(all = 12))
                        background(color(themeColorSurfaceContainerHigh()))
                    },
                    arrangement = arrangeVerticallySpacedBy(8)
                ) {
                    SimpleText(text = "Popup content")
                    Button(text = "Close", events = { toggle(overlay, EventTriggers.onClick(), id) })
                }
            }
        )
    }
}

private fun TileSchemaBuilderScope.resetButton(overlay: Overlay, prefix: String, vararg extra: String) {
    editButton("Reset", tonal = false) {
        (listOf("${prefix}_${overlay.tile.lowercase()}") + extra).forEach { setTileField(EventTriggers.onClick(), it, "expanded", false) }
        setText(EventTriggers.onClick(), "${prefix}_result", "Nothing sent yet")
    }
}

private fun toggleEditorial(overlay: Overlay): ShowroomEditorial {
    val menu = overlay == Overlay.MENU
    val tile = overlay.tile
    val name = overlay.event
    val id = overlay.idParam
    return ShowroomEditorial(
        summary = "Flips the open or closed state of a $tile tile from the server side.",
        overview = "$name looks the $tile up by `$id` and sends it its own toggle event ($tile" + "TileEvents), which flips `expanded`. It does not open or close explicitly: an open $tile closes, a closed one opens. " +
            "The $tile also sends this toggle to itself when it is dismissed (outside tap or back), so the server only has to ask for the opening, and for the closing after an action.\n\n" +
            "onSuccess fires when the signal reached a tile with that id, and carries no data. onFailure carries the Throwable when no tile with that id is on the screen. $name does not use incomingData.",
        use = if (menu) listOf(
            "Closing the menu after an item is picked, wired onto the item's click.",
            "Opening the menu from a tile other than its anchor.",
            "Chaining an action after the toggle through onSuccess.",
        ) else listOf(
            "Opening a floating panel from its anchor button, and closing it from a button inside the panel.",
            "Opening a popup from a tile other than its anchor.",
            "Chaining an action after the toggle through onSuccess.",
        ),
        avoid = if (menu) listOf(
            "Forcing a menu to be closed: the toggle flips, so a menu that is already closed opens.",
            "Content that is not a list of items: Popup holds any tile tree.",
        ) else listOf(
            "Forcing a popup to be closed: the toggle flips, so a popup that is already closed opens.",
            "A plain list of choices: Menu is built for that.",
        ),
        mainDemo = {
            editResult("tg_m")
            editButtons {
                editButton("Toggle from here") { report(overlay, "tg_m", "$name", "tg_m_${tile.lowercase()}") }
                resetButton(overlay, "tg_m")
            }
            overlayTile(overlay, "tg_m", "Open the ${tile.lowercase()}", focusable = true)
        },
        replacesVariations = true,
        propertyGuide = toggleGuides(overlay),
        useCases = toggleUseCases(overlay),
        callouts = toggleCallouts(overlay),
        related = listOf(
            eventRelation(if (menu) "TogglePopup" else "ToggleMenu", if (menu) "Free-form floating content" else "A list of items"),
            eventRelation("UpdateTiles", "Set expanded directly"),
            eventRelation("DisplayDialog", "A modal overlay"),
            eventRelation("RunEvents", "Run an action after a pick"),
        ),
    )
}

private fun toggleCallouts(overlay: Overlay): List<ShowroomCalloutContent> {
    val common = ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The toggle is delivered to whichever tile has the id. If it is a tile of another type, nothing happens to it and onSuccess still fires.")
    return if (overlay == Overlay.POPUP) listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "When TogglePopup is wired to the anchor's click, set `focusable = true` on the Popup. With the default `focusable = false`, the tap that dismisses an open popup also reaches the anchor, and the event opens it again."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "With `focusable = true`, a tap outside an open popup only dismisses it. In the web client the tap did not reach the tile underneath, so a button that calls TogglePopup did not run on that tap. With `focusable = false` the popup stays open when the anchor is tapped, as the warning above says."),
        common,
    ) else listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "Picking an item does not close the menu by itself. Wire a ToggleMenu onto the item's click to close it."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "While a menu is open, a tap outside it only dismisses it. In the web client the tap did not reach the tile underneath, so a button that calls ToggleMenu did not run on that tap."),
        common,
    )
}

private fun toggleGuides(overlay: Overlay): List<ShowroomPropertyGuide> {
    val tile = overlay.tile
    val name = overlay.event
    val id = overlay.idParam
    val real = "tg_i_${tile.lowercase()}"
    val guides = mutableListOf(
        ShowroomPropertyGuide(
            name = id,
            signature = "String · required",
            description = "The id of the $tile tile to toggle. A tile with that id must be on the screen: with an unknown id the event fails and onFailure carries a TileNotFoundException. If the id belongs to a tile of another type, the toggle is ignored and onSuccess still fires. The demo shows the outcome for each case.",
            demo = {
                editResult("tg_i")
                editButtons {
                    editButton("Its own id") { report(overlay, "tg_i", "Own id", real) }
                    editButton("Unknown id", tonal = false) { report(overlay, "tg_i", "Unknown id", "tg_i_missing") }
                    editButton("A text tile's id", tonal = false) { report(overlay, "tg_i", "Text tile's id", "tg_i_label") }
                    resetButton(overlay, "tg_i")
                }
                overlayTile(overlay, "tg_i", "Open the ${tile.lowercase()}", focusable = true)
                SimpleText(id = "tg_i_label", text = "A plain text tile")
            },
            code = """
                $name(trigger = EventTriggers.onClick(), $id = "filters")

                $name(
                    trigger = EventTriggers.onClick(),
                    $id = "unknown",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onFailure(),
                            updates = { update("status", mappedIncomingTileUpdateData("text" to "<||>")) }
                        )
                    }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "Toggle, not open",
            signature = "behavior",
            description = "Each call flips the current state. Two toggles in the same event chain bring the $tile back where it started.",
            demo = {
                editResult("tg_t")
                editButtons {
                    editButton("Toggle once") { report(overlay, "tg_t", "Toggled once", "tg_t_${tile.lowercase()}") }
                    editButton("Toggle twice", tonal = false) {
                        toggle(overlay, EventTriggers.onClick(), "tg_t_${tile.lowercase()}")
                        toggle(overlay, EventTriggers.onClick(), "tg_t_${tile.lowercase()}") {
                            setText(EventTriggers.onSuccess(), "tg_t_result", "Toggled twice · back where it started")
                        }
                    }
                    resetButton(overlay, "tg_t")
                }
                overlayTile(overlay, "tg_t", "Open the ${tile.lowercase()}", focusable = true)
            },
            code = """
                $name(trigger = EventTriggers.onClick(), $id = "filters")
                $name(trigger = EventTriggers.onClick(), $id = "filters")
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "The toggle follows the current state",
            signature = "expanded",
            description = "A ${tile.lowercase()} declared with `expanded = true` starts open, and the first $name closes it. The demo reaches that state by setting `expanded` to true with UpdateTiles, so the page does not load with a ${tile.lowercase()} already floating: then the toggle closes it.",
            demo = {
                editResult("tg_o")
                editButtons {
                    editButton("Set expanded = true") {
                        setTileField(EventTriggers.onClick(), "tg_o_${tile.lowercase()}", "expanded", true)
                        setText(EventTriggers.onClick(), "tg_o_result", "expanded set to true")
                    }
                    editButton("Toggle from here", tonal = false) { report(overlay, "tg_o", "Toggled", "tg_o_${tile.lowercase()}") }
                    resetButton(overlay, "tg_o")
                }
                overlayTile(overlay, "tg_o", "Anchor", focusable = true)
            },
            code = """
                $tile(id = "filters", expanded = true, /* ... */)
                $name(trigger = EventTriggers.onClick(), $id = "filters")
            """.trimIndent()
        ),
    )
    if (overlay == Overlay.MENU) {
        guides += ShowroomPropertyGuide(
            name = "Closing after a pick",
            signature = "onMenuItemClick",
            description = "A menu item click only fires its trigger. The left menu below closes itself through a ToggleMenu on the item's click, and the right one does not: it stays open until it is dismissed or toggled.",
            demo = {
                editResult("tg_c")
                editButtons { resetButton(overlay, "tg_c", "tg_cn_menu") }
                overlayTile(overlay, "tg_c", "Closes on pick")
                overlayTile(overlay, "tg_cn", "Stays open", closeOnPick = false)
            },
            code = """
                Menu(
                    id = "actions",
                    items = { addMenuItem(id = "actions_edit", label = "Edit") },
                    events = {
                        ToggleMenu(trigger = EventTriggers.onMenuItemClick("actions_edit"), menuId = "actions")
                    }
                ) { Button(text = "Actions", events = { ToggleMenu(trigger = EventTriggers.onClick(), menuId = "actions") }) }
            """.trimIndent()
        )
    } else {
        guides += ShowroomPropertyGuide(
            name = "focusable on the anchor",
            signature = "Popup(focusable)",
            description = "Both popups open from their anchor button, which also closes them. With `focusable = false` (the default), a tap on the anchor while the popup is open is also a tap outside: the popup dismisses and then the event toggles it open again. With `focusable = true` the outside tap is consumed.",
            demo = {
                editResult("tg_f")
                editButtons { resetButton(overlay, "tg_f", "tg_ft_popup") }
                overlayTile(overlay, "tg_f", "focusable = false")
                overlayTile(overlay, "tg_ft", "focusable = true", focusable = true)
            },
            code = """
                Popup(
                    id = "info",
                    focusable = true,
                    tiles = { Button(text = "Info", events = { TogglePopup(trigger = EventTriggers.onClick(), popupId = "info") }) },
                    popupTiles = { SimpleText(text = "Details") }
                )
            """.trimIndent()
        )
    }
    return guides
}

private fun toggleUseCases(overlay: Overlay): List<ShowroomUseCase> {
    val menu = overlay == Overlay.MENU
    val name = overlay.event
    val tile = overlay.tile
    return listOf(
        ShowroomUseCase(
            title = if (menu) "Row actions" else "A details panel",
            scenario = if (menu) "A button opens a menu. Each item records the choice and closes the menu." else "A button opens a floating panel. A Close button inside the panel closes it.",
            code = if (menu) """
                Menu(
                    id = "row_actions",
                    items = {
                        addMenuItem(id = "row_share", label = "Share")
                        addMenuItem(id = "row_delete", label = "Delete")
                    },
                    events = {
                        ToggleMenu(trigger = EventTriggers.onMenuItemClick("row_share"), menuId = "row_actions")
                        ToggleMenu(trigger = EventTriggers.onMenuItemClick("row_delete"), menuId = "row_actions")
                    }
                ) { Button(text = "Actions", events = { ToggleMenu(trigger = EventTriggers.onClick(), menuId = "row_actions") }) }
            """.trimIndent() else """
                Popup(
                    id = "details",
                    focusable = true,
                    alignment = alignToBottomCenter(),
                    tiles = { Button(text = "Details", events = { TogglePopup(trigger = EventTriggers.onClick(), popupId = "details") }) },
                    popupTiles = {
                        Column {
                            SimpleText(text = "Popup content")
                            Button(text = "Close", events = { TogglePopup(trigger = EventTriggers.onClick(), popupId = "details") })
                        }
                    }
                )
            """.trimIndent(),
            demo = {
                editResult("tg_u1")
                editButtons { resetButton(overlay, "tg_u1") }
                overlayTile(overlay, "tg_u1", if (menu) "Actions" else "Details", focusable = true)
            }
        ),
        ShowroomUseCase(
            title = "Opened from another tile",
            scenario = "A button that is not the anchor opens the ${tile.lowercase()}, and a follow-up message confirms the signal arrived.",
            code = """
                $name(
                    trigger = EventTriggers.onClick(),
                    ${overlay.idParam} = "filters",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSuccess(),
                            updates = { update("status", inlineTileUpdateData("text" to "Opened")) }
                        )
                    }
                )
            """.trimIndent(),
            demo = {
                editResult("tg_u2")
                editButtons {
                    editButton("Open it from here") { report(overlay, "tg_u2", "Opened from here", "tg_u2_${tile.lowercase()}") }
                    resetButton(overlay, "tg_u2")
                }
                overlayTile(overlay, "tg_u2", "Anchor", focusable = true)
            }
        ),
    )
}
