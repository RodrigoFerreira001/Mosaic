package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.icon_button

import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.badgedWithTile
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.toBorderStroke
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.IconButtonTileSchema

object IconButtonTileRenderer : TileRenderer<IconButtonTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: IconButtonTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(tileSchema.style)

            val onClick = { triggerEvent(EventTriggers.onClick()) }
            val isEnabled = enabled && !loading
            val customShape = shape?.toComposeShape()

            val baseContent: @Composable () -> Unit = {
                if (loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp,
                        strokeCap = StrokeCap.Round,
                        color = LocalContentColor.current
                    )
                } else {
                    Icon(icon)
                }
            }
            val content: @Composable () -> Unit = baseContent.badgedWithTile(
                badge?.takeIf { !loading }?.let { slot -> { ProvideParentScope { RenderChild(slot) } } }
            )

            when (buttonType) {
                IconButtonTileSchema.Type.DEFAULT ->
                    IconButton(
                        modifier = modifier,
                        enabled = isEnabled,
                        onClick = onClick,
                        colors = colors.resolve(IconButtonDefaults.iconButtonColors()),
                        shape = customShape ?: IconButtonDefaults.standardShape,
                        content = content
                    )

                IconButtonTileSchema.Type.FILLED ->
                    FilledIconButton(
                        modifier = modifier,
                        enabled = isEnabled,
                        onClick = onClick,
                        shape = customShape ?: IconButtonDefaults.filledShape,
                        colors = colors.resolve(IconButtonDefaults.filledIconButtonColors()),
                        content = content
                    )

                IconButtonTileSchema.Type.FILLED_TONAL ->
                    FilledTonalIconButton(
                        modifier = modifier,
                        enabled = isEnabled,
                        onClick = onClick,
                        shape = customShape ?: IconButtonDefaults.filledShape,
                        colors = colors.resolve(IconButtonDefaults.filledTonalIconButtonColors()),
                        content = content
                    )

                IconButtonTileSchema.Type.OUTLINED ->
                    OutlinedIconButton(
                        modifier = modifier,
                        enabled = isEnabled,
                        onClick = onClick,
                        shape = customShape ?: IconButtonDefaults.outlinedShape,
                        colors = colors.resolve(IconButtonDefaults.outlinedIconButtonColors()),
                        border = border?.toBorderStroke() ?: IconButtonDefaults.outlinedIconButtonBorder(isEnabled),
                        content = content
                    )
            }
        }
    }
}
