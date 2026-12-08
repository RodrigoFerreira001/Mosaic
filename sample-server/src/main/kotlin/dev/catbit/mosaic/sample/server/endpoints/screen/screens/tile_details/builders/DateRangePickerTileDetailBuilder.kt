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
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 date range picker. The range is kept on the client, a server update of startDate or endDate replaces it, and OnDateRangeSelected fires with the start and end as ISO dates."
            )

            ShowroomSectionTitle("startDate, endDate")
            ShowroomNote("Dates are ISO yyyy-MM-dd")
            ShowroomDemoCard(title = "A preselected week") {
                DateRangePicker(startDate = "2026-03-02", endDate = "2026-03-08", style = { size(width = fixedHorizontally(412), height = fixedVertically(520)) })
            }

            ShowroomSectionTitle("displayMode, showModeToggle")
            ShowroomDemoCard(title = "Input mode without the toggle") {
                DateRangePicker(
                    displayMode = inputDateRangePickerMode(),
                    showModeToggle = false,
                    style = { size(width = fixedHorizontally(412), height = fixedVertically(420)) }
                )
            }

            ShowroomSectionTitle("yearRange, title, headline")
            ShowroomDemoCard(title = "Years limited to 2026 and 2027, custom texts") {
                DateRangePicker(
                    yearRange = dateRangePickerYearRange(2026, 2027),
                    title = "Trip dates",
                    headline = "Choose a range",
                    style = { size(width = fixedHorizontally(412), height = fixedVertically(520)) }
                )
            }

            ShowroomSectionTitle("colors")
            ShowroomDemoCard(title = "Tertiary selected day") {
                DateRangePicker(
                    colors = datePickerColors(selectedDayContainerColor = color(themeColorTertiary())),
                    style = { size(width = fixedHorizontally(412), height = fixedVertically(520)) }
                )
            }

            ShowroomSectionTitle("Triggers")
            ShowroomNote("OnDateRangeSelected carries the start and end as incoming data once both are set.")
            ShowroomDemoCard(title = "Selecting a range shows a snackbar") {
                DateRangePicker(
                    events = { DisplaySnackbar(trigger = EventTriggers.onDateRangeSelected(), message = "Range selected") },
                    style = { size(width = fixedHorizontally(412), height = fixedVertically(520)) }
                )
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                DateRangePicker(startDate = "2026-03-02", endDate = "2026-03-08", style = { size(width = fixedHorizontally(412), height = fixedVertically(520)) })
                """
            )

            ShowroomRelated(
                names = listOf("DatePicker", "TimePicker", "TimeInput"),
                destination = "tileDetails"
            )
        }
    }
}
