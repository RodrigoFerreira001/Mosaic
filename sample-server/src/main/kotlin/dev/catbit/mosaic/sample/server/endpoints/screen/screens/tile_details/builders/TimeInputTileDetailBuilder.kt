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
import dev.catbit.mosaic.server.builder.style.timePickerColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TimeInput

object TimeInputTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "TimeInput"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 inline time input: hour and minute text fields with no dialog and no clock face. The time is kept on the client and OnTimeSelected fires with an ISO HH:mm string."
            )

            ShowroomSectionTitle("time")
            ShowroomNote("ISO HH:mm")
            ShowroomDemoCard(title = "Started at 14:30") {
                TimeInput(time = "14:30")
            }

            ShowroomSectionTitle("is24Hour")
            ShowroomDemoCard(title = "12-hour form with AM/PM") {
                TimeInput(time = "09:15", is24Hour = false)
            }

            ShowroomSectionTitle("colors")
            ShowroomDemoCard(title = "Tertiary selected period") {
                TimeInput(time = "08:00", is24Hour = false, colors = timePickerColors(periodSelectorSelectedContainerColor = color(themeColorTertiaryContainer())))
            }

            ShowroomSectionTitle("Triggers")
            ShowroomNote("OnTimeSelected fires every time the entered time changes.")
            ShowroomDemoCard(title = "Typing a time shows a snackbar") {
                TimeInput(time = "10:00", events = { DisplaySnackbar(trigger = EventTriggers.onTimeSelected(), message = "Time changed") })
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                TimeInput(time = "14:30")
                """
            )

            ShowroomRelated(
                names = listOf("TimePicker", "DateRangePicker", "TextField"),
                destination = "tileDetails"
            )
        }
    }
}
