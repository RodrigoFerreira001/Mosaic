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
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.MultiChoiceSegmentedButtonRow

object MultiChoiceSegmentedButtonRowTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "MultiChoiceSegmentedButtonRow"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 multi-choice segmented button row. Each segment toggles on the client; OnCheck, OnUncheck and OnCheckChanged fire with the segment id."
            )

            ShowroomSectionTitle("items, checkedItemIds")
            ShowroomDemoCard(title = "Two of three checked") {
                MultiChoiceSegmentedButtonRow(checkedItemIds = listOf("a", "c")) {
                    item(id = "a", label = "Wi-Fi")
                    item(id = "b", label = "Bluetooth")
                    item(id = "c", label = "GPS")
                }
            }

            ShowroomSectionTitle("icon, space")
            ShowroomDemoCard(title = "Icons with overlapping borders") {
                MultiChoiceSegmentedButtonRow(checkedItemIds = listOf("bold"), space = -1) {
                    item(id = "bold", label = "B", icon = icon("format_bold", size = null))
                    item(id = "italic", label = "I", icon = icon("format_italic", size = null))
                }
            }

            ShowroomSectionTitle("Triggers")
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

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                MultiChoiceSegmentedButtonRow(checkedItemIds = listOf("a", "c")) {
                    item(id = "a", label = "Wi-Fi")
                    item(id = "b", label = "Bluetooth")
                    item(id = "c", label = "GPS")
                }
                """
            )

            ShowroomRelated(
                names = listOf("SingleChoiceSegmentedButtonRow", "ButtonGroup", "FilterChip"),
                destination = "tileDetails"
            )
        }
    }
}
