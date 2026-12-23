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
import dev.catbit.mosaic.server.builder.style.timePickerColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TimeInput

object TimeInputTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "TimeInput"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 inline time input: hour and minute text fields with no dialog and no clock face. The time is kept on the client and OnTimeSelected fires with an ISO HH:mm string.",
            code = """
                TimeInput(time = "14:30")
                """,
            related = listOf(
            tileRelation("TimePicker"),
            tileRelation("DateRangePicker"),
            tileRelation("TextField"),
            ),
            variations = {
                ShowroomSubheading("time")
                ShowroomNote("ISO HH:mm. Anything that is not a time of the day, such as 25:70, shows as midnight.")
                ShowroomDemoCard(title = "Started at 14:30") {
                    TimeInput(time = "14:30")
                }

                ShowroomSubheading("is24Hour")
                ShowroomDemoCard(title = "12-hour form with AM/PM") {
                    TimeInput(time = "09:15", is24Hour = false)
                }

                ShowroomSubheading("colors")
                ShowroomDemoCard(title = "Tertiary selected period") {
                    TimeInput(time = "08:00", is24Hour = false, colors = timePickerColors(periodSelectorSelectedContainerColor = color(themeColorTertiaryContainer())))
                }

                ShowroomSubheading("Triggers")
                ShowroomNote("OnTimeSelected fires every time the user changes the time, with the new ISO time as incoming data. A server update of time fires nothing.")
                ShowroomDemoCard(title = "Typing a time shows a snackbar") {
                    TimeInput(time = "10:00", events = { DisplaySnackbar(trigger = EventTriggers.onTimeSelected(), message = "Time changed") })
                }

            
            }
        )
    }
}
