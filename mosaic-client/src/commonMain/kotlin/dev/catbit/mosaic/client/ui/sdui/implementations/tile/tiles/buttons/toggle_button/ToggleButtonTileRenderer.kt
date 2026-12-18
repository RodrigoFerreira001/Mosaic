package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.toggle_button

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedToggleButton
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.OutlinedToggleButton
import androidx.compose.material3.Text
import androidx.compose.material3.TonalToggleButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.resolveElevated
import dev.catbit.mosaic.client.extensions.resolveFilled
import dev.catbit.mosaic.client.extensions.resolveFilledTonal
import dev.catbit.mosaic.client.extensions.resolveFlat
import dev.catbit.mosaic.client.extensions.toBorderStroke
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ToggleButtonTileSchema

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object ToggleButtonTileRenderer : TileRenderer<ToggleButtonTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: ToggleButtonTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)

            val isEnabled = enabled ?: true
            val resolvedShapes = shapes.resolve(ToggleButtonDefaults.shapesFor(ButtonDefaults.MinHeight))
            val resolvedBorder = border?.toBorderStroke()
            val resolvedPadding = contentPadding?.toPaddingValues()
                ?: ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight)
            val onCheckedChange = { isChecked: Boolean ->
                dispatchEvent(ToggleButtonTileEvents.OnCheckChanged(isChecked))
                triggerEvent(if (isChecked) EventTriggers.onCheck() else EventTriggers.onUncheck())
                triggerEvent(EventTriggers.onCheckChanged())
            }
            val content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
                icon?.let {
                    Icon(it.copy(size = it.size ?: ToggleButtonDefaults.IconSize.value.toInt()))
                    if (text != null) Spacer(Modifier.width(ToggleButtonDefaults.IconSpacing))
                }
                text?.let { Text(it) }
            }

            when (buttonType) {
                ToggleButtonTileSchema.Type.DEFAULT ->
                    ToggleButton(
                        checked = checked,
                        onCheckedChange = onCheckedChange,
                        modifier = modifier,
                        enabled = isEnabled,
                        shapes = resolvedShapes,
                        colors = colors.resolve(ToggleButtonDefaults.toggleButtonColors()),
                        elevation = elevation?.resolveFilled() ?: ButtonDefaults.buttonElevation(),
                        border = resolvedBorder,
                        contentPadding = resolvedPadding,
                        content = content
                    )

                ToggleButtonTileSchema.Type.ELEVATED ->
                    ElevatedToggleButton(
                        checked = checked,
                        onCheckedChange = onCheckedChange,
                        modifier = modifier,
                        enabled = isEnabled,
                        shapes = resolvedShapes,
                        colors = colors.resolve(ToggleButtonDefaults.elevatedToggleButtonColors()),
                        elevation = elevation?.resolveElevated() ?: ButtonDefaults.elevatedButtonElevation(),
                        border = resolvedBorder,
                        contentPadding = resolvedPadding,
                        content = content
                    )

                ToggleButtonTileSchema.Type.TONAL ->
                    TonalToggleButton(
                        checked = checked,
                        onCheckedChange = onCheckedChange,
                        modifier = modifier,
                        enabled = isEnabled,
                        shapes = resolvedShapes,
                        colors = colors.resolve(ToggleButtonDefaults.tonalToggleButtonColors()),
                        elevation = elevation?.resolveFilledTonal() ?: ButtonDefaults.filledTonalButtonElevation(),
                        border = resolvedBorder,
                        contentPadding = resolvedPadding,
                        content = content
                    )

                ToggleButtonTileSchema.Type.OUTLINED ->
                    OutlinedToggleButton(
                        checked = checked,
                        onCheckedChange = onCheckedChange,
                        modifier = modifier,
                        enabled = isEnabled,
                        shapes = resolvedShapes,
                        colors = colors.resolve(ToggleButtonDefaults.outlinedToggleButtonColors()),
                        elevation = elevation?.resolveFlat(),
                        border = resolvedBorder
                            ?: if (!checked) ButtonDefaults.outlinedButtonBorder(isEnabled) else null,
                        contentPadding = resolvedPadding,
                        content = content
                    )
            }
        }
    }
}
