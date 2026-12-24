package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.tooltip

import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.client.extensions.callbackFor
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.tooltip.TooltipTileSchema

object TooltipTileRenderer : TileRenderer<TooltipTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(tileSchema: TooltipTileSchema) {
        with(tileSchema) {
            val tooltipState = rememberTooltipState()

            val positionProvider = if (spacing != null) {
                TooltipDefaults.rememberTooltipPositionProvider(
                    positioning = position.toTooltipAnchorPosition(),
                    spacingBetweenTooltipAndAnchor = spacing?.dp ?: 4.dp
                )
            } else {
                TooltipDefaults.rememberTooltipPositionProvider(
                    positioning = position.toTooltipAnchorPosition()
                )
            }

            val dismissCallback = callbackFor(EventTriggers.onTooltipDismiss(), events)

            TooltipBox(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                positionProvider = positionProvider,
                state = tooltipState,
                onDismissRequest = dismissCallback?.let { callback ->
                    {
                        tooltipState.dismiss()
                        callback()
                    }
                },
                focusable = focusable ?: false,
                enableUserInput = enableUserInput ?: true,
                hasAction = hasAction ?: false,
                tooltip = {
                    PlainTooltip(
                        caretShape = if (showCaret) TooltipDefaults.caretShape() else null,
                        maxWidth = maxWidth?.dp ?: TooltipDefaults.plainTooltipMaxWidth,
                        shape = shape?.toComposeShape() ?: TooltipDefaults.plainTooltipContainerShape,
                        contentColor = contentColor?.toComposeColor() ?: TooltipDefaults.plainTooltipContentColor,
                        containerColor = containerColor?.toComposeColor() ?: TooltipDefaults.plainTooltipContainerColor,
                        tonalElevation = tonalElevation?.toDp() ?: 0.dp,
                        shadowElevation = shadowElevation?.toDp() ?: 0.dp
                    ) {
                        Text(text)
                    }
                },
                content = {
                    ProvideParentScope { RenderChildren(tiles) }
                }
            )
        }
    }

    private fun TooltipTileSchema.Position.toTooltipAnchorPosition() = when (this) {
        TooltipTileSchema.Position.ABOVE -> TooltipAnchorPosition.Above
        TooltipTileSchema.Position.BELOW -> TooltipAnchorPosition.Below
        TooltipTileSchema.Position.LEFT -> TooltipAnchorPosition.Left
        TooltipTileSchema.Position.RIGHT -> TooltipAnchorPosition.Right
        TooltipTileSchema.Position.START -> TooltipAnchorPosition.Start
        TooltipTileSchema.Position.END -> TooltipAnchorPosition.End
    }
}
