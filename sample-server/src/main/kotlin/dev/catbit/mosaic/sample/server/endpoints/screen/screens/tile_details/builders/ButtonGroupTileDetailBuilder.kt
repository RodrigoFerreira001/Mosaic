package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToBottom
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ButtonGroup

object ButtonGroupTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "ButtonGroup"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 (expressive, experimental) button group. Items are clickable or toggleable, share the row with optional weights and overflow into a menu when they do not fit.",
            code = """
                ButtonGroup {
                    clickableItem(id = "cut", label = "Cut")
                    clickableItem(id = "copy", label = "Copy", icon = icon("content_copy", size = null))
                    clickableItem(id = "paste", label = "Paste")
                }
                """,
            related = listOf(
            tileRelation("ToggleButton"),
            tileRelation("SingleChoiceSegmentedButtonRow"),
            tileRelation("SplitButton"),
            ),
            variations = {
                ShowroomSubheading("clickableItem")
                ShowroomDemoCard(title = "Three clickable items") {
                    ButtonGroup {
                        clickableItem(id = "cut", label = "Cut")
                        clickableItem(id = "copy", label = "Copy", icon = icon("content_copy", size = null))
                        clickableItem(id = "paste", label = "Paste")
                    }
                }

                ShowroomSubheading("toggleableItem")
                ShowroomNote("checked is kept on the client; a tap fires OnCheck, OnUncheck and OnCheckChanged with the item id")
                ShowroomDemoCard(title = "Toggleable items") {
                    ButtonGroup {
                        toggleableItem(id = "bold", label = "Bold", checked = true)
                        toggleableItem(id = "italic", label = "Italic", checked = false)
                        toggleableItem(id = "underline", label = "Underline", checked = false)
                    }
                }

                ShowroomSubheading("expandedRatio, arrangement, verticalAlignment")
                ShowroomDemoCard(title = "Spaced items aligned to the center") {
                    ButtonGroup(
                        expandedRatio = 0.15f,
                        arrangement = arrangeHorizontallySpacedBy(8),
                        verticalAlignment = alignVerticallyToCenter()
                    ) {
                        clickableItem(id = "one", label = "One", weight = 1f)
                        clickableItem(id = "two", label = "Two", weight = 2f)
                    }
                }

                ShowroomNote("verticalAlignment places an item shorter than the others. With a fixed or fill height every item is stretched to it, so it has no effect.")
                ShowroomDemoCard(title = "The short item sits at the bottom") {
                    ButtonGroup(verticalAlignment = alignVerticallyToBottom()) {
                        clickableItem(id = "short", label = "Short")
                        clickableItem(id = "tall", label = "Tall", icon = icon("star", size = 56))
                    }
                }

                ShowroomSubheading("Items that do not fit")
                ShowroomNote("The last items move into the menu behind the more button, with any width: fixed, fill or wrap.")
                ShowroomDemoCard(title = "Six items in a row 260 wide") {
                    ButtonGroup(style = { size(width = fixedHorizontally(260), height = wrapVertically()) }) {
                        clickableItem(id = "cut", label = "Cut")
                        clickableItem(id = "copy", label = "Copy")
                        clickableItem(id = "paste", label = "Paste")
                        clickableItem(id = "share", label = "Share")
                        clickableItem(id = "rename", label = "Rename")
                        clickableItem(id = "delete", label = "Delete")
                    }
                }

                ShowroomSubheading("Triggers")
                ShowroomNote("OnButtonGroupItemClick carries the id of the tapped item.")
                ShowroomDemoCard(title = "Tapping an item shows a snackbar") {
                    ButtonGroup(events = { DisplaySnackbar(trigger = EventTriggers.onButtonGroupItemClick("copy"), message = "Copied") }) {
                        clickableItem(id = "copy", label = "Copy")
                        clickableItem(id = "paste", label = "Paste")
                    }
                }

            
            }
        )
    }
}
