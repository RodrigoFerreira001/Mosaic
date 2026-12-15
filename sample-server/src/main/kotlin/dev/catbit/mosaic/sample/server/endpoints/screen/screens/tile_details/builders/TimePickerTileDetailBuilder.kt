package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.style.textFieldColors
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeExtraLarge
import dev.catbit.mosaic.server.builder.style.timePickerColors
import dev.catbit.mosaic.server.builder.tile.builders.inputs.horizontalTimePickerLayout
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TimePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.errorTimePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.filledTimePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.outlinedTimePicker
import dev.catbit.mosaic.server.builder.tile.builders.inputs.outlinedTimePickerIcon
import dev.catbit.mosaic.server.builder.tile.builders.inputs.roundedTimePickerIcon
import dev.catbit.mosaic.server.builder.tile.builders.inputs.sharpTimePickerIcon
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object TimePickerTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "TimePicker"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A TextField-styled field that opens a native TimePickerDialog when tapped. " +
                    "selectedTime is a \"HH:mm\" (24h) String or null. Same contract as DatePicker: the client " +
                    "controls the dialog, the server just receives OnTimeSelected with the chosen time in " +
                    "incomingData.",
            code = """
                TimePicker(
                    id = "tp_reminder",
                    selectedTime = "09:00",
                    kind = outlinedTimePicker(),
                    confirmLabel = "OK",
                    cancelLabel = "Cancel",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onTimeSelected(),
                            updates = { update(tileId = "tp_reminder", updateData = mappedIncomingTileUpdateData("selectedTime" to "<||>")) }
                        )
                    }
                )
                """,
            related = listOf(
            tileRelation("DatePicker"),
            tileRelation("TextField"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Pick a time — the text below shows what the server received") {
                    TimePicker(
                        id = "time_picker_demo",
                        selectedTime = null,
                        kind = outlinedTimePicker(),
                        confirmLabel = "OK",
                        cancelLabel = "Cancel",
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onTimeSelected(),
                                updates = {
                                    update(
                                        tileId = "time_picker_demo",
                                        updateData = mappedIncomingTileUpdateData("selectedTime" to "<||>")
                                    )
                                    update(
                                        tileId = "time_picker_demo_label",
                                        updateData = mappedIncomingTileUpdateData("text" to "Chosen time: <||>")
                                    )
                                }
                            )
                        }
                    )
                    SimpleText(id = "time_picker_demo_label", text = "Chosen time: none yet")
                }

                ShowroomSubheading("kind, state, supportingText")
                ShowroomDemoCard(title = "filledTimePicker(), errorTimePicker() with supportingText, pre-filled value") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        TimePicker(selectedTime = null, kind = filledTimePicker(), confirmLabel = "OK", cancelLabel = "Cancel")
                        TimePicker(
                            selectedTime = null,
                            kind = outlinedTimePicker(),
                            state = errorTimePicker(),
                            supportingText = "Time is required",
                            confirmLabel = "OK",
                            cancelLabel = "Cancel"
                        )
                        TimePicker(selectedTime = "09:00", kind = outlinedTimePicker(), confirmLabel = "OK", cancelLabel = "Cancel")
                    }
                }

                ShowroomSubheading("iconStyle")
                ShowroomDemoCard(title = "outlinedTimePickerIcon(), roundedTimePickerIcon(), sharpTimePickerIcon()") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        TimePicker(selectedTime = null, iconStyle = outlinedTimePickerIcon(), confirmLabel = "OK", cancelLabel = "Cancel")
                        TimePicker(selectedTime = null, iconStyle = roundedTimePickerIcon(), confirmLabel = "OK", cancelLabel = "Cancel")
                        TimePicker(selectedTime = null, iconStyle = sharpTimePickerIcon(), confirmLabel = "OK", cancelLabel = "Cancel")
                    }
                }

                ShowroomSubheading("Anchor field — label, placeholder, shape, colors")
                ShowroomNote("The anchor field keeps the TextField names. Left out, each one keeps the default of the kind.")
                ShowroomDemoCard(title = "label and placeholder, a rectangle shape, and anchor colors") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        TimePicker(
                            confirmLabel = "OK",
                            cancelLabel = "Cancel",
                            label = "Alarm",
                            placeholder = "Pick a time"
                        )
                        TimePicker(
                            kind = filledTimePicker(),
                            confirmLabel = "OK",
                            cancelLabel = "Cancel",
                            label = "Rectangle",
                            shape = rectangleShape()
                        )
                        TimePicker(
                            kind = filledTimePicker(),
                            confirmLabel = "OK",
                            cancelLabel = "Cancel",
                            label = "Colors",
                            colors = textFieldColors(unfocusedContainerColor = color(themeColorSecondaryContainer()))
                        )
                    }
                }

                ShowroomSubheading("Dialog — dialogShape, dialogContainerColor, dialogTitle, dialogDismissOnBackPress, dialogDismissOnClickOutside")
                ShowroomNote("Open each picker to see its dialog. The second one cannot be closed by tapping outside or by the back press; use Cancel. Only these two DialogProperties flags are exposed, and the mode toggle button of the dialog is not carried.")
                ShowroomDemoCard(title = "A tinted extra large dialog with a title, and a dialog that only closes with its buttons") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        TimePicker(
                            confirmLabel = "OK",
                            cancelLabel = "Cancel",
                            label = "Styled dialog",
                            dialogShape = themeShape(themeShapeExtraLarge()),
                            dialogContainerColor = color(themeColorTertiaryContainer()),
                            dialogTitle = "Set the alarm"
                        )
                        TimePicker(
                            confirmLabel = "OK",
                            cancelLabel = "Cancel",
                            label = "Buttons only",
                            dialogDismissOnBackPress = false,
                            dialogDismissOnClickOutside = false
                        )
                    }
                }

                ShowroomSubheading("Picker — pickerColors and pickerLayoutType")
                ShowroomNote("pickerColors paints the clock and the selectors. Left out, pickerLayoutType keeps the vertical layout the tile always used; Compose's own default adapts to the screen.")
                ShowroomDemoCard(title = "A colored clock dial, and a horizontal layout") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        TimePicker(
                            selectedTime = "09:30",
                            confirmLabel = "OK",
                            cancelLabel = "Cancel",
                            label = "Picker colors",
                            pickerColors = timePickerColors(
                                clockDialColor = color(themeColorSecondaryContainer()),
                                selectorColor = color(themeColorTertiary())
                            )
                        )
                        TimePicker(
                            selectedTime = "09:30",
                            confirmLabel = "OK",
                            cancelLabel = "Cancel",
                            label = "Horizontal",
                            pickerLayoutType = horizontalTimePickerLayout()
                        )
                    }
                }

                ShowroomSubheading("State — is24Hour")
                ShowroomNote("is24Hour = false shows a 12-hour clock with an AM and PM choice. Left out, the picker stays 24-hour, as before. The confirmed time is always the ISO HH:mm string.")
                ShowroomDemoCard(title = "A 12-hour picker that still produces 24-hour ISO times") {
                    TimePicker(
                        selectedTime = "15:45",
                        confirmLabel = "OK",
                        cancelLabel = "Cancel",
                        label = "12-hour",
                        is24Hour = false
                    )
                }

            
            }
        )
    }
}
