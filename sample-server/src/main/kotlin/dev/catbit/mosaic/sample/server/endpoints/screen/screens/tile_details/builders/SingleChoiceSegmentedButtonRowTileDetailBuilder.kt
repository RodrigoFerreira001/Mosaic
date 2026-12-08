package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelated
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSectionTitle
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
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 single-choice segmented button row. The selected segment is kept on the client, so the highlight moves with no round trip, and OnSegmentedButtonItemClick carries the segment id."
            )

            ShowroomSectionTitle("items, selectedItemId")
            ShowroomDemoCard(title = "Day, week and month") {
                SingleChoiceSegmentedButtonRow(selectedItemId = "week") {
                    item(id = "day", label = "Day")
                    item(id = "week", label = "Week")
                    item(id = "month", label = "Month")
                }
            }

            ShowroomSectionTitle("icon, enabled, space")
            ShowroomDemoCard(title = "Icons, a disabled segment and overlapping borders") {
                SingleChoiceSegmentedButtonRow(selectedItemId = "list", space = -1) {
                    item(id = "list", label = "List", icon = icon("list", size = null))
                    item(id = "grid", label = "Grid", icon = icon("grid_view", size = null))
                    item(id = "map", label = "Map", icon = icon("map", size = null), enabled = false)
                }
            }

            ShowroomSectionTitle("colors")
            ShowroomDemoCard(title = "Tertiary active colors") {
                SingleChoiceSegmentedButtonRow(selectedItemId = "a") {
                    item(id = "a", label = "A", colors = segmentedButtonColors(activeContainerColor = color(themeColorTertiaryContainer())))
                    item(id = "b", label = "B")
                }
            }

            ShowroomSectionTitle("Triggers")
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

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                SingleChoiceSegmentedButtonRow(selectedItemId = "week") {
                    item(id = "day", label = "Day")
                    item(id = "week", label = "Week")
                    item(id = "month", label = "Month")
                }
                """
            )

            ShowroomRelated(
                names = listOf("MultiChoiceSegmentedButtonRow", "ButtonGroup", "Tabs"),
                destination = "tileDetails"
            )
        }
    }
}
