package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.style.datePickerColors
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.style.textFieldColors
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeExtraLarge
import dev.catbit.mosaic.server.builder.tile.builders.inputs.datePickerYearRange
import dev.catbit.mosaic.server.builder.tile.builders.inputs.inputDatePickerMode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelated
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSectionTitle
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.inputs.DatePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.errorDatePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.filledDatePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.outlinedDatePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.outlinedDatePickerIcon
import dev.catbit.mosaic.server.builder.tile.builders.inputs.roundedDatePickerIcon
import dev.catbit.mosaic.server.builder.tile.builders.inputs.sharpDatePickerIcon
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object DatePickerTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "DatePicker"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A TextField-styled field that opens a native DatePickerDialog when tapped. " +
                    "selectedDate is an ISO-8601 String (\"2026-07-07\") or null. The client controls opening " +
                    "and closing the dialog — the server only receives OnDateSelected with the chosen date in " +
                    "incomingData."
            )

            ShowroomSectionTitle("Interactive demo")
            ShowroomDemoCard(title = "Pick a date — the text below shows what reached the server") {
                DatePicker(
                    id = "date_picker_demo",
                    selectedDate = null,
                    kind = outlinedDatePicker(),
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onDateSelected(),
                            updates = {
                                update(
                                    tileId = "date_picker_demo",
                                    updateData = mappedIncomingTileUpdateData("selectedDate" to "<||>")
                                )
                                update(
                                    tileId = "date_picker_demo_label",
                                    updateData = mappedIncomingTileUpdateData("text" to "Chosen date: <||>")
                                )
                            }
                        )
                    }
                )
                SimpleText(id = "date_picker_demo_label", text = "Chosen date: none yet")
            }

            ShowroomSectionTitle("kind, state, supportingText")
            ShowroomDemoCard(title = "filledDatePicker(), errorDatePicker() with supportingText, pre-filled value") {
                Row(arrangement = arrangeHorizontallySpacedBy(12)) {
                    DatePicker(
                        selectedDate = null,
                        kind = filledDatePicker(),
                        confirmLabel = "OK",
                        cancelLabel = "Cancel"
                    )
                    DatePicker(
                        selectedDate = null,
                        kind = outlinedDatePicker(),
                        state = errorDatePicker(),
                        supportingText = "Date is required",
                        confirmLabel = "OK",
                        cancelLabel = "Cancel"
                    )
                    DatePicker(
                        selectedDate = "1990-01-01",
                        kind = outlinedDatePicker(),
                        confirmLabel = "OK",
                        cancelLabel = "Cancel"
                    )
                }
            }

            ShowroomSectionTitle("iconStyle")
            ShowroomDemoCard(title = "outlinedDatePickerIcon(), roundedDatePickerIcon(), sharpDatePickerIcon()") {
                Row(arrangement = arrangeHorizontallySpacedBy(12)) {
                    DatePicker(
                        selectedDate = null,
                        iconStyle = outlinedDatePickerIcon(),
                        confirmLabel = "OK",
                        cancelLabel = "Cancel"
                    )
                    DatePicker(
                        selectedDate = null,
                        iconStyle = roundedDatePickerIcon(),
                        confirmLabel = "OK",
                        cancelLabel = "Cancel"
                    )
                    DatePicker(
                        selectedDate = null,
                        iconStyle = sharpDatePickerIcon(),
                        confirmLabel = "OK",
                        cancelLabel = "Cancel"
                    )
                }
            }

            ShowroomSectionTitle("Anchor field — label, placeholder, shape, colors")
            ShowroomNote("The anchor field keeps the TextField names. Left out, each one keeps the default of the kind.")
            ShowroomDemoCard(title = "label and placeholder, a rectangle shape, and anchor colors") {
                Row(arrangement = arrangeHorizontallySpacedBy(12)) {
                    DatePicker(
                        confirmLabel = "OK",
                        cancelLabel = "Cancel",
                        label = "Birthday",
                        placeholder = "Pick a date"
                    )
                    DatePicker(
                        kind = filledDatePicker(),
                        confirmLabel = "OK",
                        cancelLabel = "Cancel",
                        label = "Rectangle",
                        shape = rectangleShape()
                    )
                    DatePicker(
                        kind = filledDatePicker(),
                        confirmLabel = "OK",
                        cancelLabel = "Cancel",
                        label = "Colors",
                        colors = textFieldColors(unfocusedContainerColor = color(themeColorSecondaryContainer()))
                    )
                }
            }

            ShowroomSectionTitle("Dialog — dialogShape, dialogTonalElevation, dialogDismissOnBackPress, dialogDismissOnClickOutside")
            ShowroomNote("Open each picker to see its dialog. The second one cannot be closed by tapping outside or by the back press; use Cancel. Only these two DialogProperties flags are exposed.")
            ShowroomDemoCard(title = "An extra large dialog, and a dialog that only closes with its buttons") {
                Row(arrangement = arrangeHorizontallySpacedBy(12)) {
                    DatePicker(
                        confirmLabel = "OK",
                        cancelLabel = "Cancel",
                        label = "Extra large dialog",
                        dialogShape = themeShape(themeShapeExtraLarge()),
                        dialogTonalElevation = elevation(6)
                    )
                    DatePicker(
                        confirmLabel = "OK",
                        cancelLabel = "Cancel",
                        label = "Buttons only",
                        dialogDismissOnBackPress = false,
                        dialogDismissOnClickOutside = false
                    )
                }
            }

            ShowroomSectionTitle("Picker — pickerColors, pickerTitle, pickerHeadline, pickerShowModeToggle")
            ShowroomNote("pickerColors paints the picker and its dialog. A custom pickerTitle or pickerHeadline replaces the default text; pickerShowModeToggle = false hides the switch to the text input.")
            ShowroomDemoCard(title = "Colored selection, custom texts, and no mode toggle") {
                Row(arrangement = arrangeHorizontallySpacedBy(12)) {
                    DatePicker(
                        selectedDate = "2024-05-17",
                        confirmLabel = "OK",
                        cancelLabel = "Cancel",
                        label = "Picker colors",
                        pickerColors = datePickerColors(
                            containerColor = color(themeColorTertiaryContainer()),
                            selectedDayContainerColor = color(themeColorTertiary())
                        )
                    )
                    DatePicker(
                        confirmLabel = "OK",
                        cancelLabel = "Cancel",
                        label = "Custom texts",
                        pickerTitle = "Choose the delivery day",
                        pickerHeadline = "Delivery date"
                    )
                    DatePicker(
                        confirmLabel = "OK",
                        cancelLabel = "Cancel",
                        label = "No mode toggle",
                        pickerShowModeToggle = false
                    )
                }
            }

            ShowroomSectionTitle("State — yearRange and displayMode")
            ShowroomNote("yearRange limits the years that can be chosen, and displayMode starts the opened picker as a text input. The Compose selectableDates predicate is not carried, so every date in the range can be picked.")
            ShowroomDemoCard(title = "Years 2020 to 2030, and a picker that starts as a text input") {
                Row(arrangement = arrangeHorizontallySpacedBy(12)) {
                    DatePicker(
                        selectedDate = "2024-05-17",
                        confirmLabel = "OK",
                        cancelLabel = "Cancel",
                        label = "2020 to 2030",
                        yearRange = datePickerYearRange(2020, 2030)
                    )
                    DatePicker(
                        confirmLabel = "OK",
                        cancelLabel = "Cancel",
                        label = "Starts as input",
                        displayMode = inputDatePickerMode()
                    )
                }
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                DatePicker(
                    id = "dp_birthdate",
                    selectedDate = "1990-01-01",
                    kind = outlinedDatePicker(),
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onDateSelected(),
                            updates = { update(tileId = "dp_birthdate", updateData = mappedIncomingTileUpdateData("selectedDate" to "<||>")) }
                        )
                    }
                )
                """
            )

            ShowroomRelated(
                names = listOf("TimePicker", "TextField"),
                destination = "tileDetails"
            )
        }
    }
}
