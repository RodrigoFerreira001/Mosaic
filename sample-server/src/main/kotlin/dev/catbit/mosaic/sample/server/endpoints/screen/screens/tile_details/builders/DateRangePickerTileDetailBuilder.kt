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
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.style.datePickerColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.inputs.DateRangePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.dateRangePickerYearRange
import dev.catbit.mosaic.server.builder.tile.builders.inputs.inputDateRangePickerMode

object DateRangePickerTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "DateRangePicker"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 date range picker. The range is kept on the client, a server update of startDate or endDate replaces it, and OnDateRangeSelected fires with the start and end as ISO dates.",
            code = """
                DateRangePicker(startDate = "2026-03-02", endDate = "2026-03-08", style = { size(width = fillHorizontally(max = 412), height = fixedVertically(520)) })
                """,
            related = listOf(
            tileRelation("DatePicker"),
            tileRelation("TimePicker"),
            tileRelation("TimeInput"),
            ),
            variations = {
                ShowroomSubheading("startDate, endDate")
                ShowroomNote("Dates are ISO yyyy-MM-dd. A selection the calendar cannot show, such as an end before the start, shows as no selection.")
                ShowroomDemoCard(title = "A preselected week") {
                    DateRangePicker(startDate = "2026-03-02", endDate = "2026-03-08", style = { size(width = fillHorizontally(max = 412), height = fixedVertically(520)) })
                }

                ShowroomSubheading("displayMode, showModeToggle")
                ShowroomDemoCard(title = "Input mode without the toggle") {
                    DateRangePicker(
                        displayMode = inputDateRangePickerMode(),
                        showModeToggle = false,
                        style = { size(width = fillHorizontally(max = 412), height = fixedVertically(420)) }
                    )
                }

                ShowroomSubheading("yearRange, title, headline")
                ShowroomDemoCard(title = "Years limited to 2026 and 2027, custom texts") {
                    DateRangePicker(
                        yearRange = dateRangePickerYearRange(2026, 2027),
                        title = "Trip dates",
                        headline = "Choose a range",
                        style = { size(width = fillHorizontally(max = 412), height = fixedVertically(520)) }
                    )
                }

                ShowroomSubheading("colors")
                ShowroomDemoCard(title = "Tertiary selected day") {
                    DateRangePicker(
                        colors = datePickerColors(selectedDayContainerColor = color(themeColorTertiary())),
                        style = { size(width = fillHorizontally(max = 412), height = fixedVertically(520)) }
                    )
                }

                ShowroomSubheading("Triggers")
                ShowroomNote("OnDateRangeSelected fires every time the user changes the selection, with the list of start and end as incoming data. The end is null until it is chosen, so the first tap already fires it.")
                ShowroomDemoCard(title = "Selecting a range shows a snackbar") {
                    DateRangePicker(
                        events = { DisplaySnackbar(trigger = EventTriggers.onDateRangeSelected(), message = "Range selected") },
                        style = { size(width = fillHorizontally(max = 412), height = fixedVertically(520)) }
                    )
                }

            
            }
        )
    }
}
