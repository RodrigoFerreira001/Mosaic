package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.overlays.navigation_drawer.DismissNavigationDrawer
import dev.catbit.mosaic.server.builder.event.builders.overlays.navigation_drawer.DisplayNavigationDrawer
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

internal fun drawerEventsEditorial() = mapOf(
    "DisplayNavigationDrawer" to displayDrawerEditorial(),
    "DismissNavigationDrawer" to dismissDrawerEditorial(),
)

private fun TileSchemaBuilderScope.openDrawerScreenButton() {
    editButton("Open the drawer demo screen") {
        Navigate(
            trigger = EventTriggers.onClick(),
            navigatorId = "root",
            destination = "overlayDrawerDemo"
        )
    }
}

private fun displayDrawerEditorial() = ShowroomEditorial(
    summary = "Opens the side drawer that the screen itself declares.",
    overview = "DisplayNavigationDrawer broadcasts an open command to the screen it runs in. The content of the drawer is not part of the event: it is declared once on the screen, with navigationDrawerTiles, and every screen has at most one drawer.\n\n" +
        "The event has no parameters. It opens whatever drawer the screen has.",
    use = listOf(
        "A menu button in the top bar of a screen that has a drawer.",
        "A tile elsewhere on the screen that has to bring the menu up, such as a tutorial step.",
    ),
    avoid = listOf(
        "Navigation that is always visible: use a navigation bar or a rail.",
        "A panel that is not a menu: use a bottom sheet or a dialog.",
    ),
    mainDemo = {
        editResult("ndm")
        editButtons {
            openDrawerScreenButton()
            editButton("Open it on this screen", tonal = false) {
                DisplayNavigationDrawer(
                    trigger = EventTriggers.onClick(),
                    events = { setText(EventTriggers.onSuccess(), "ndm_result", "onSuccess, though this screen has no drawer") }
                )
            }
        }
    },
    replacesVariations = true,
    propertyGuide = displayDrawerGuides(),
    useCases = emptyList(),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires every time, right after the command was sent, even when the screen declares no drawer. It does not tell whether a drawer opened."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "The drawer demo is a separate screen because the screens of this showroom do not declare a drawer. Its code is the one in the guide below."
        ),
    ),
    related = listOf(
        eventRelation("DismissNavigationDrawer", "Close it"),
        eventRelation("DisplayModalBottomSheet", "A panel that is not a menu"),
    ),
)

private fun displayDrawerGuides() = listOf(
    ShowroomPropertyGuide(
        name = "The drawer lives on the screen",
        signature = "Screen(navigationDrawerTiles = { ... })",
        description = "The event opens the drawer the screen declares in navigationDrawerTiles. The tiles there are rendered inside the drawer sheet, and anything in them can run events, such as closing the drawer.",
        points = listOf(
            "Without navigationDrawerTiles the screen has nothing to open, and the event still fires onSuccess.",
            "A drawer can also be opened by the user, with a swipe from the left edge, when the screen declares one.",
        ),
        demo = {
            editResult("ndg")
            editButtons {
                openDrawerScreenButton()
            }
        },
        code = """
            Screen(
                id = "inbox",
                navigationDrawerTiles = {
                    NavigationDrawerItem(
                        label = "Inbox",
                        selected = true,
                        icon = icon("inbox"),
                        events = { DismissNavigationDrawer(trigger = EventTriggers.onClick()) }
                    )
                }
            ) {
                Button(
                    text = "Menu",
                    events = { DisplayNavigationDrawer(trigger = EventTriggers.onClick()) }
                )
            }
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess",
        signature = "Always fires, with no data",
        description = "Fires right after the command was sent. There is no onFailure: the event cannot tell whether the screen has a drawer.",
        demo = {
            editResult("ndo")
            editButtons {
                editButton("Open on a screen with no drawer") {
                    DisplayNavigationDrawer(
                        trigger = EventTriggers.onClick(),
                        events = {
                            setText(EventTriggers.onSuccess(), "ndo_result", "onSuccess")
                            setText(EventTriggers.onFailure(), "ndo_result", "onFailure")
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "ndo_result", "Nothing sent yet") }
            }
        },
        code = """
            DisplayNavigationDrawer(
                trigger = EventTriggers.onClick(),
                events = { DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Command sent") }
            )
        """.trimIndent()
    ),
)

private fun dismissDrawerEditorial() = ShowroomEditorial(
    summary = "Closes the side drawer of the screen.",
    overview = "DismissNavigationDrawer broadcasts a close command to the screen. If the drawer is open it slides shut. It has no parameters.\n\n" +
        "It is what the items inside the drawer use to close it after the user picks one.",
    use = listOf(
        "An item inside the drawer was chosen and the drawer should get out of the way.",
        "Something outside the drawer finished and the drawer should close by itself.",
    ),
    avoid = listOf(
        "You want to leave the screen: use NavigateUp or Navigate, which also leave the drawer behind.",
    ),
    mainDemo = {
        editResult("ndd")
        editButtons {
            openDrawerScreenButton()
            editButton("Close it on this screen", tonal = false) {
                DismissNavigationDrawer(
                    trigger = EventTriggers.onClick(),
                    events = { setText(EventTriggers.onSuccess(), "ndd_result", "onSuccess, though there was nothing to close") }
                )
            }
        }
    },
    replacesVariations = true,
    propertyGuide = dismissDrawerGuides(),
    useCases = emptyList(),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires every time, even when no drawer is open or the screen has none."
        ),
    ),
    related = listOf(
        eventRelation("DisplayNavigationDrawer", "Open it"),
        eventRelation("NavigateUp", "Leave the screen"),
    ),
)

private fun dismissDrawerGuides() = listOf(
    ShowroomPropertyGuide(
        name = "Used from inside the drawer",
        signature = "The usual place to call it",
        description = "The items of the drawer call DismissNavigationDrawer so that picking one closes the drawer. The demo screen does exactly that: open the drawer, pick an item and watch the result line.",
        demo = {
            editResult("ndi")
            editButtons { openDrawerScreenButton() }
        },
        code = """
            NavigationDrawerItem(
                label = "Starred",
                selected = false,
                icon = icon("star"),
                events = {
                    DismissNavigationDrawer(trigger = EventTriggers.onClick())
                    UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("status", inlineTileUpdateData("text" to "Picked Starred")) })
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess",
        signature = "Always fires, with no data",
        description = "Fires right after the command was sent. There is no onFailure.",
        demo = {
            editResult("ndo2")
            editButtons {
                editButton("Close with nothing open") {
                    DismissNavigationDrawer(
                        trigger = EventTriggers.onClick(),
                        events = {
                            setText(EventTriggers.onSuccess(), "ndo2_result", "onSuccess")
                            setText(EventTriggers.onFailure(), "ndo2_result", "onFailure")
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "ndo2_result", "Nothing sent yet") }
            }
        },
        code = """
            DismissNavigationDrawer(
                trigger = EventTriggers.onClick(),
                events = { DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Command sent") }
            )
        """.trimIndent()
    ),
)
