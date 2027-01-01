package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.time_input

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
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
        val scope by rememberUpdatedState(this)

        with(tileSchema) {
            val hourMinute = time?.let(::isoTimeToHourMinute) ?: (0 to 0)
            val state = rememberTimePickerState(
                initialHour = hourMinute.first,
                initialMinute = hourMinute.second,
                is24Hour = is24Hour ?: true
            )

            var knownTime by remember { mutableStateOf(state.hour to state.minute) }

            LaunchedEffect(hourMinute) {
                if ((state.hour to state.minute) != hourMinute) {
                    state.hour = hourMinute.first
                    state.minute = hourMinute.second
                }
                knownTime = hourMinute
            }

            LaunchedEffect(state) {
                snapshotFlow { state.hour to state.minute }
                    .collect { entered ->
                        if (entered != knownTime) {
                            knownTime = entered
                            val iso = hourMinuteToIsoTime(entered.first, entered.second)
                            scope.dispatchEvent(TimeInputTileEvents.OnTimeChanged(iso))
                            scope.triggerEvent(trigger = EventTriggers.onTimeSelected(), data = iso)
                        }
                    }
            }

            var canFocus by remember { mutableStateOf(false) }

            // Material focuses the hour as soon as it is shown, which scrolls the screen to it and opens the keyboard
            LaunchedEffect(Unit) {
                withFrameNanos { }
                canFocus = true
            }

            TimeInput(
                state = state,
                modifier = Modifier
                    .focusProperties { this.canFocus = canFocus }
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                colors = colors.resolve(TimePickerDefaults.colors())
            )
        }
    }
}
