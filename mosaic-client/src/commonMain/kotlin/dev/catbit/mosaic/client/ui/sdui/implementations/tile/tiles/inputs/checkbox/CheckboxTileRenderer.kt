package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.checkbox

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.resolve
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema

object CheckboxTileRenderer : TileRenderer<CheckboxTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: CheckboxTileSchema,
    ) {
        with(tileSchema) {
            Checkbox(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                enabled = enabled,
                checked = checked,
                colors = colors.resolve(CheckboxDefaults.colors()),
                onCheckedChange = { checked ->
                    dispatchEvent(CheckboxTileEvents.OnCheckChanged(checked))
                    triggerEvent(if (checked) EventTriggers.onCheck() else EventTriggers.onUncheck())
                    triggerEvent(EventTriggers.onCheckChanged())
                }
            )
        }
    }
}
