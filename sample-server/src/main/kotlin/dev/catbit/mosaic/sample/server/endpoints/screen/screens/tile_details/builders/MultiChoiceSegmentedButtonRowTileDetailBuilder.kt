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
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.MultiChoiceSegmentedButtonRow

object MultiChoiceSegmentedButtonRowTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "MultiChoiceSegmentedButtonRow"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 multi-choice segmented button row. Each segment toggles on the client; OnCheck, OnUncheck and OnCheckChanged fire with the segment id.",
            code = """
                MultiChoiceSegmentedButtonRow(checkedItemIds = listOf("a", "c")) {
                    item(id = "a", label = "Wi-Fi")
                    item(id = "b", label = "Bluetooth")
                    item(id = "c", label = "GPS")
                }
                """,
            related = listOf(
            tileRelation("SingleChoiceSegmentedButtonRow"),
            tileRelation("ButtonGroup"),
            tileRelation("FilterChip"),
            ),
            variations = {
                ShowroomSubheading("items, checkedItemIds")
                ShowroomDemoCard(title = "Two of three checked") {
                    MultiChoiceSegmentedButtonRow(checkedItemIds = listOf("a", "c")) {
                        item(id = "a", label = "Wi-Fi")
                        item(id = "b", label = "Bluetooth")
                        item(id = "c", label = "GPS")
                    }
                }

                ShowroomSubheading("icon, space")
                ShowroomDemoCard(title = "Icons with overlapping borders") {
                    MultiChoiceSegmentedButtonRow(checkedItemIds = listOf("bold"), space = -1) {
                        item(id = "bold", label = "B", icon = icon("format_bold", size = null))
                        item(id = "italic", label = "I", icon = icon("format_italic", size = null))
                    }
                }

                ShowroomSubheading("Segments without a label")
                ShowroomNote("label is optional. An icon alone is replaced by the check mark while its segment is selected.")
                ShowroomDemoCard(title = "Icons only") {
                    MultiChoiceSegmentedButtonRow(checkedItemIds = listOf("list")) {
                        item(id = "list", icon = icon("view_list", size = null))
                        item(id = "grid", icon = icon("grid_view", size = null))
                        item(id = "map", icon = icon("map", size = null))
                    }
                }

                ShowroomSubheading("Triggers")
                ShowroomNote("OnSegmentedButtonItemClick fires on every tap, OnCheck and OnUncheck on the flip.")
                ShowroomDemoCard(title = "Toggling shows a snackbar") {
                    MultiChoiceSegmentedButtonRow(
                        checkedItemIds = emptyList(),
                        events = { DisplaySnackbar(trigger = EventTriggers.onCheckChanged(), message = "Selection changed") }
                    ) {
                        item(id = "a", label = "A")
                        item(id = "b", label = "B")
                    }
                }

            
            }
        )
    }
}
