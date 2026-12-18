package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.time_input

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.hourMinuteToIsoTime
import dev.catbit.mosaic.client.extensions.isoTimeToHourMinute
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TimeInputTileSchema

@OptIn(ExperimentalMaterial3Api::class)
object TimeInputTileRenderer : TileRenderer<TimeInputTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: TimeInputTileSchema,
    ) {
        with(tileSchema) {
            val hourMinute = time?.let(::isoTimeToHourMinute)
            val state = rememberTimePickerState(
                initialHour = hourMinute?.first ?: 0,
                initialMinute = hourMinute?.second ?: 0,
                is24Hour = is24Hour ?: true
            )

            LaunchedEffect(hourMinute) {
                if (hourMinute != null && (state.hour to state.minute) != hourMinute) {
                    state.hour = hourMinute.first
                    state.minute = hourMinute.second
                }
            }

            LaunchedEffect(state) {
                snapshotFlow { hourMinuteToIsoTime(state.hour, state.minute) }
                    .collect { iso ->
                        if (iso != time && (time != null || iso != "00:00")) {
                            dispatchEvent(TimeInputTileEvents.OnTimeChanged(iso))
                            triggerEvent(trigger = EventTriggers.onTimeSelected(), data = iso)
                        }
                    }
            }

            TimeInput(
                state = state,
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                colors = colors.resolve(TimePickerDefaults.colors())
            )
        }
    }
}
