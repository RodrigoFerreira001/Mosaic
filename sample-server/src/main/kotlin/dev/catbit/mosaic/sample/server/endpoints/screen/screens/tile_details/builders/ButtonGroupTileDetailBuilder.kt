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
