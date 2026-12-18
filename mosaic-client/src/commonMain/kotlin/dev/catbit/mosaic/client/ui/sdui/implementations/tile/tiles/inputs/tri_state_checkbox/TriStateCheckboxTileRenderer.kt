package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.tri_state_checkbox

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.toComposeState
import dev.catbit.mosaic.client.extensions.wireName
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TriStateCheckboxTileSchema

object TriStateCheckboxTileRenderer : TileRenderer<TriStateCheckboxTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: TriStateCheckboxTileSchema,
    ) {
        with(tileSchema) {
            TriStateCheckbox(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                enabled = enabled ?: true,
                state = state.toComposeState(),
                colors = colors.resolve(CheckboxDefaults.colors()),
                onClick = {
                    val newState = if (state == ToggleableStateSchema.ON) ToggleableStateSchema.OFF else ToggleableStateSchema.ON
                    dispatchEvent(TriStateCheckboxTileEvents.OnStateChanged(newState))
                    triggerEvent(if (newState == ToggleableStateSchema.ON) EventTriggers.onCheck() else EventTriggers.onUncheck())
                    triggerEvent(trigger = EventTriggers.onCheckChanged(), data = newState.wireName())
                }
            )
        }
    }
}
