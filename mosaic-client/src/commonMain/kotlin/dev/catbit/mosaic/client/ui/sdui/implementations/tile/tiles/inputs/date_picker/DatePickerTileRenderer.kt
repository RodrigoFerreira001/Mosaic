package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.date_picker

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DisplayMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.catbit.material_symbols.MaterialSymbolStyle
import dev.catbit.mosaic.client.extensions.epochMillisToIsoDate
import dev.catbit.mosaic.client.extensions.dialogProperties
import dev.catbit.mosaic.client.extensions.hasErrorState
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.client.extensions.isoDateToEpochMillis
import dev.catbit.mosaic.client.extensions.textOrNull
import dev.catbit.mosaic.client.generated.resources.Res
import dev.catbit.mosaic.client.generated.resources.mosaic_date_picker_calendar_icon_description
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DatePickerTileSchema
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
object DatePickerTileRenderer : TileRenderer<DatePickerTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: DatePickerTileSchema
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
                        dispatchEvent(DatePickerTileEvents.OnDatePickerToggle)
                        triggerEvent(if (expanded) EventTriggers.onDatePickerClose() else EventTriggers.onDatePickerOpen())
                    }
                }
            }

            when (kind) {
                DatePickerTileSchema.Kind.FILLED -> {
                    TextField(
                        modifier = modifier,
                        shape = shape?.toComposeShape() ?: TextFieldDefaults.shape,
                        colors = colors.resolve(TextFieldDefaults.colors()),
                        label = label.textOrNull(),
                        placeholder = placeholder.textOrNull(),
                        value = selectedDate.orEmpty(),
                        onValueChange = {},
                        readOnly = true,
                        enabled = enabled,
                        isError = hasErrorState(),
                        supportingText = supportingText.textOrNull(),
                        interactionSource = interactionSource,
                        leadingIcon = {
                            Icon(
                                name = "calendar_month",
                                style = when (iconStyle) {
                                    DatePickerTileSchema.Style.OUTLINED -> MaterialSymbolStyle.OUTLINED
                                    DatePickerTileSchema.Style.ROUNDED -> MaterialSymbolStyle.ROUNDED
                                    DatePickerTileSchema.Style.SHARP -> MaterialSymbolStyle.SHARP
                                },
                                contentDescription = stringResource(Res.string.mosaic_date_picker_calendar_icon_description)
                            )
                        }
                    )
                }

                DatePickerTileSchema.Kind.OUTLINED -> {
                    OutlinedTextField(
                        modifier = modifier,
                        shape = shape?.toComposeShape() ?: OutlinedTextFieldDefaults.shape,
                        colors = colors.resolve(OutlinedTextFieldDefaults.colors()),
                        label = label.textOrNull(),
                        placeholder = placeholder.textOrNull(),
                        value = selectedDate.orEmpty(),
                        onValueChange = {},
                        readOnly = true,
                        enabled = enabled,
                        isError = hasErrorState(),
                        supportingText = supportingText.textOrNull(),
                        interactionSource = interactionSource,
                        leadingIcon = {
                            Icon(
                                name = "calendar_month",
                                style = when (iconStyle) {
                                    DatePickerTileSchema.Style.OUTLINED -> MaterialSymbolStyle.OUTLINED
                                    DatePickerTileSchema.Style.ROUNDED -> MaterialSymbolStyle.ROUNDED
                                    DatePickerTileSchema.Style.SHARP -> MaterialSymbolStyle.SHARP
                                },
                                contentDescription = stringResource(Res.string.mosaic_date_picker_calendar_icon_description)
                            )
                        }
                    )
                }
            }

            if (expanded) {
                val datePickerState = rememberDatePickerState(
                    initialSelectedDateMillis = selectedDate?.let(::isoDateToEpochMillis),
                    yearRange = yearRange?.takeIf { it.start <= it.end }?.let { it.start..it.end } ?: DatePickerDefaults.YearRange,
                    initialDisplayMode = when (displayMode) {
                        DatePickerTileSchema.DisplayMode.INPUT -> DisplayMode.Input
                        DatePickerTileSchema.DisplayMode.PICKER, null -> DisplayMode.Picker
                    }
                )
                val resolvedPickerColors = pickerColors.resolve(DatePickerDefaults.colors())
                val dateFormatter = remember { DatePickerDefaults.dateFormatter() }

                DatePickerDialog(
                    onDismissRequest = {
                        dispatchEvent(DatePickerTileEvents.OnDatePickerDismissRequest)
                        triggerEvent(EventTriggers.onDatePickerClose())
                    },
                    confirmButton = {
                        val selectedIsoDate = datePickerState.selectedDateMillis?.let(::epochMillisToIsoDate)

                        TextButton(
                            enabled = selectedIsoDate != null,
                            onClick = {
                                selectedIsoDate ?: return@TextButton
                                dispatchEvent(DatePickerTileEvents.OnDateConfirmed(selectedIsoDate))
                                triggerEvent(trigger = EventTriggers.onDateSelected(), data = selectedIsoDate)
                                triggerEvent(EventTriggers.onDatePickerClose())
                            }
                        ) {
                            Text(confirmLabel)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                dispatchEvent(DatePickerTileEvents.OnDatePickerDismissRequest)
                                triggerEvent(EventTriggers.onDatePickerClose())
                            }
                        ) {
                            Text(cancelLabel)
                        }
                    },
                    shape = dialogShape?.toComposeShape() ?: DatePickerDefaults.shape,
                    tonalElevation = dialogTonalElevation?.toDp() ?: DatePickerDefaults.TonalElevation,
                    colors = resolvedPickerColors,
                    properties = dialogProperties(dialogDismissOnBackPress, dialogDismissOnClickOutside)
                ) {
                    DatePicker(
                        state = datePickerState,
                        dateFormatter = dateFormatter,
                        colors = resolvedPickerColors,
                        title = {
                            val titleText = pickerTitle
                            if (titleText != null) {
                                Text(
                                    text = titleText,
                                    modifier = Modifier.padding(DatePickerTitlePadding),
                                    color = resolvedPickerColors.titleContentColor
                                )
                            } else {
                                DatePickerDefaults.DatePickerTitle(
                                    displayMode = datePickerState.displayMode,
                                    modifier = Modifier.padding(DatePickerTitlePadding),
                                    contentColor = resolvedPickerColors.titleContentColor
                                )
                            }
                        },
                        headline = {
                            val headlineText = pickerHeadline
                            if (headlineText != null) {
                                Text(
                                    text = headlineText,
                                    modifier = Modifier.padding(DatePickerHeadlinePadding),
                                    color = resolvedPickerColors.headlineContentColor
                                )
                            } else {
                                DatePickerDefaults.DatePickerHeadline(
                                    selectedDateMillis = datePickerState.selectedDateMillis,
                                    displayMode = datePickerState.displayMode,
                                    dateFormatter = dateFormatter,
                                    modifier = Modifier.padding(DatePickerHeadlinePadding),
                                    contentColor = resolvedPickerColors.headlineContentColor
                                )
                            }
                        },
                        showModeToggle = pickerShowModeToggle ?: true
                    )
                }
            }
        }
    }
}

// Material keeps these paddings private; they are copied so a custom title or headline sits exactly where the default one does.
private val DatePickerTitlePadding = PaddingValues(start = 24.dp, end = 12.dp, top = 16.dp)
private val DatePickerHeadlinePadding = PaddingValues(start = 24.dp, end = 12.dp, bottom = 12.dp)
