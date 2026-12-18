package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.icon_toggle_button

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.FilledTonalIconToggleButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.OutlinedIconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.toBorderStroke
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconToggleButtonTileSchema

object IconToggleButtonTileRenderer : TileRenderer<IconToggleButtonTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: IconToggleButtonTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)

            val isEnabled = enabled ?: true
            val customShape = shape?.toComposeShape()
            val onCheckedChange = { isChecked: Boolean ->
                dispatchEvent(IconToggleButtonTileEvents.OnCheckChanged(isChecked))
                triggerEvent(if (isChecked) EventTriggers.onCheck() else EventTriggers.onUncheck())
                triggerEvent(EventTriggers.onCheckChanged())
            }
            val content: @Composable () -> Unit = {
                val glyph = if (checked) checkedIcon ?: icon else icon
                Icon(glyph.copy(size = glyph.size ?: 24))
            }

            when (buttonType) {
                IconToggleButtonTileSchema.Type.DEFAULT ->
                    IconToggleButton(
                        checked = checked,
                        onCheckedChange = onCheckedChange,
                        modifier = modifier,
                        enabled = isEnabled,
                        colors = colors.resolve(IconButtonDefaults.iconToggleButtonColors()),
                        shape = customShape ?: IconButtonDefaults.standardShape,
                        content = content
                    )

                IconToggleButtonTileSchema.Type.FILLED ->
                    FilledIconToggleButton(
                        checked = checked,
                        onCheckedChange = onCheckedChange,
                        modifier = modifier,
                        enabled = isEnabled,
                        shape = customShape ?: IconButtonDefaults.filledShape,
                        colors = colors.resolve(IconButtonDefaults.filledIconToggleButtonColors()),
                        content = content
                    )

                IconToggleButtonTileSchema.Type.FILLED_TONAL ->
                    FilledTonalIconToggleButton(
                        checked = checked,
                        onCheckedChange = onCheckedChange,
                        modifier = modifier,
                        enabled = isEnabled,
                        shape = customShape ?: IconButtonDefaults.filledShape,
                        colors = colors.resolve(IconButtonDefaults.filledTonalIconToggleButtonColors()),
                        content = content
                    )

                IconToggleButtonTileSchema.Type.OUTLINED ->
                    OutlinedIconToggleButton(
                        checked = checked,
                        onCheckedChange = onCheckedChange,
                        modifier = modifier,
                        enabled = isEnabled,
                        shape = customShape ?: IconButtonDefaults.outlinedShape,
                        colors = colors.resolve(IconButtonDefaults.outlinedIconToggleButtonColors()),
                        border = border?.toBorderStroke()
                            ?: IconButtonDefaults.outlinedIconToggleButtonBorder(isEnabled, checked),
                        content = content
                    )
            }
        }
    }
}
