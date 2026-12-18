package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.time_picker

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerDialogDefaults
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.material_symbols.MaterialSymbolStyle
import dev.catbit.mosaic.client.extensions.dialogProperties
import dev.catbit.mosaic.client.extensions.hasErrorState
import dev.catbit.mosaic.client.extensions.hourMinuteToIsoTime
import dev.catbit.mosaic.client.extensions.isoTimeToHourMinute
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.textOrNull
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.generated.resources.Res
import dev.catbit.mosaic.client.generated.resources.mosaic_time_picker_alarm_icon_description
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TimePickerTileSchema
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
object TimePickerTileRenderer : TileRenderer<TimePickerTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: TimePickerTileSchema
    ) {
        with(tileSchema) {

            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)

            val interactionSource = remember { MutableInteractionSource() }

            LaunchedEffect(interactionSource, expanded) {
                interactionSource.interactions.collect { interaction ->
                    if (interaction is PressInteraction.Release) {
                        dispatchEvent(TimePickerTileEvents.OnTimePickerToggle)
                        triggerEvent(if (expanded) EventTriggers.onTimePickerClose() else EventTriggers.onTimePickerOpen())
                    }
                }
            }

            when (kind) {
                TimePickerTileSchema.Kind.FILLED -> {
                    TextField(
                        modifier = modifier,
                        shape = shape?.toComposeShape() ?: TextFieldDefaults.shape,
                        colors = colors.resolve(TextFieldDefaults.colors()),
                        label = label.textOrNull(),
                        placeholder = placeholder.textOrNull(),
                        value = selectedTime.orEmpty(),
                        onValueChange = {},
                        readOnly = true,
                        enabled = enabled,
                        isError = hasErrorState(),
                        supportingText = supportingText.textOrNull(),
                        interactionSource = interactionSource,
                        leadingIcon = {
                            Icon(
                                name = "alarm",
                                style = when (iconStyle) {
                                    TimePickerTileSchema.Style.OUTLINED -> MaterialSymbolStyle.OUTLINED
                                    TimePickerTileSchema.Style.ROUNDED -> MaterialSymbolStyle.ROUNDED
                                    TimePickerTileSchema.Style.SHARP -> MaterialSymbolStyle.SHARP
                                },
                                contentDescription = stringResource(Res.string.mosaic_time_picker_alarm_icon_description)
                            )
                        }
                    )
                }

                TimePickerTileSchema.Kind.OUTLINED -> {
                    OutlinedTextField(
                        modifier = modifier,
                        shape = shape?.toComposeShape() ?: OutlinedTextFieldDefaults.shape,
                        colors = colors.resolve(OutlinedTextFieldDefaults.colors()),
                        label = label.textOrNull(),
                        placeholder = placeholder.textOrNull(),
                        value = selectedTime.orEmpty(),
                        onValueChange = {},
                        readOnly = true,
                        enabled = enabled,
                        isError = hasErrorState(),
                        supportingText = supportingText.textOrNull(),
                        interactionSource = interactionSource,
                        leadingIcon = {
                            Icon(
                                name = "alarm",
                                style = when (iconStyle) {
                                    TimePickerTileSchema.Style.OUTLINED -> MaterialSymbolStyle.OUTLINED
                                    TimePickerTileSchema.Style.ROUNDED -> MaterialSymbolStyle.ROUNDED
                                    TimePickerTileSchema.Style.SHARP -> MaterialSymbolStyle.SHARP
                                },
                                contentDescription = stringResource(Res.string.mosaic_time_picker_alarm_icon_description)
                            )
                        }
                    )
                }
            }

            if (expanded) {
                val initialHourMinute = selectedTime?.let(::isoTimeToHourMinute)
                val timePickerState = rememberTimePickerState(
                    initialHour = initialHourMinute?.first ?: 0,
                    initialMinute = initialHourMinute?.second ?: 0,
                    is24Hour = is24Hour ?: true
                )

                TimePickerDialog(
                    title = { dialogTitle?.let { Text(it) } },
                    onDismissRequest = {
                        dispatchEvent(TimePickerTileEvents.OnTimePickerDismissRequest)
                        triggerEvent(EventTriggers.onTimePickerClose())
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                val iso = hourMinuteToIsoTime(
                                    timePickerState.hour,
                                    timePickerState.minute
                                )
                                dispatchEvent(TimePickerTileEvents.OnTimeConfirmed(iso))
                                triggerEvent(trigger = EventTriggers.onTimeSelected(), data = iso)
                                triggerEvent(EventTriggers.onTimePickerClose())
                            }
                        ) {
                            Text(confirmLabel)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                dispatchEvent(TimePickerTileEvents.OnTimePickerDismissRequest)
                                triggerEvent(EventTriggers.onTimePickerClose())
                            }
                        ) {
                            Text(cancelLabel)
                        }
                    },
                    shape = dialogShape?.toComposeShape() ?: TimePickerDialogDefaults.shape,
                    containerColor = dialogContainerColor?.toComposeColor() ?: TimePickerDialogDefaults.containerColor,
                    properties = dialogProperties(dialogDismissOnBackPress, dialogDismissOnClickOutside)
                ) {
                    TimePicker(
                        state = timePickerState,
                        colors = pickerColors.resolve(TimePickerDefaults.colors()),
                        layoutType = when (pickerLayoutType) {
                            TimePickerTileSchema.LayoutType.HORIZONTAL -> TimePickerLayoutType.Horizontal
                            TimePickerTileSchema.LayoutType.VERTICAL, null -> TimePickerLayoutType.Vertical
                        }
                    )
                }
            }
        }
    }
}
