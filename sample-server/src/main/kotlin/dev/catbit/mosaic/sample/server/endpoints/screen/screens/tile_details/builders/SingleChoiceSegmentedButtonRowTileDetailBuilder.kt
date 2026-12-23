package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.segmentedButtonColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.SingleChoiceSegmentedButtonRow

object SingleChoiceSegmentedButtonRowTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "SingleChoiceSegmentedButtonRow"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 single-choice segmented button row. The selected segment is kept on the client, so the highlight moves with no round trip, and OnSegmentedButtonItemClick carries the segment id.",
            code = """
                SingleChoiceSegmentedButtonRow(selectedItemId = "week") {
                    item(id = "day", label = "Day")
                    item(id = "week", label = "Week")
                    item(id = "month", label = "Month")
                }
                """,
            related = listOf(
            tileRelation("MultiChoiceSegmentedButtonRow"),
            tileRelation("ButtonGroup"),
            tileRelation("Tabs"),
            ),
            variations = {
                ShowroomSubheading("items, selectedItemId")
                ShowroomDemoCard(title = "Day, week and month") {
                    SingleChoiceSegmentedButtonRow(selectedItemId = "week") {
                        item(id = "day", label = "Day")
                        item(id = "week", label = "Week")
                        item(id = "month", label = "Month")
                    }
                }

                ShowroomSubheading("icon, enabled, space")
                ShowroomDemoCard(title = "Icons, a disabled segment and overlapping borders") {
                    SingleChoiceSegmentedButtonRow(selectedItemId = "list", space = -1) {
                        item(id = "list", label = "List", icon = icon("list", size = null))
                        item(id = "grid", label = "Grid", icon = icon("grid_view", size = null))
                        item(id = "map", label = "Map", icon = icon("map", size = null), enabled = false)
                    }
                }

                ShowroomSubheading("colors")
                ShowroomDemoCard(title = "Tertiary active colors") {
                    SingleChoiceSegmentedButtonRow(selectedItemId = "a") {
                        item(id = "a", label = "A", colors = segmentedButtonColors(activeContainerColor = color(themeColorTertiaryContainer())))
                        item(id = "b", label = "B")
                    }
                }

                ShowroomSubheading("Segments without a label")
                ShowroomNote("label is optional. An icon alone is replaced by the check mark while its segment is selected.")
                ShowroomDemoCard(title = "Icons only") {
                    SingleChoiceSegmentedButtonRow(selectedItemId = "list") {
                        item(id = "list", icon = icon("view_list", size = null))
                        item(id = "grid", icon = icon("grid_view", size = null))
                        item(id = "map", icon = icon("map", size = null))
                    }
                }

                ShowroomSubheading("Triggers")
                ShowroomNote("OnSegmentedButtonItemClick carries the id of the tapped segment.")
                ShowroomDemoCard(title = "Tapping a segment shows a snackbar") {
                    SingleChoiceSegmentedButtonRow(
                        selectedItemId = "a",
                        events = { DisplaySnackbar(trigger = EventTriggers.onSegmentedButtonItemClick("b"), message = "B chosen") }
                    ) {
                        item(id = "a", label = "A")
                        item(id = "b", label = "B")
                    }
                }

            
            }
        )
    }
}
