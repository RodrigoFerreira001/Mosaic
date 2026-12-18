package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.surface

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.onClick
import dev.catbit.mosaic.client.extensions.toBorderStroke
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalColumnScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalLazyItemScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalRowScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.SurfaceTileSchema

object SurfaceTileRenderer : TileRenderer<SurfaceTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: SurfaceTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)
            val surfaceShape = shape?.toComposeShape() ?: RectangleShape
            val surfaceColor = color?.toComposeColor() ?: MaterialTheme.colorScheme.surface
            val surfaceContentColor = contentColor?.toComposeColor() ?: contentColorFor(surfaceColor)
            val surfaceTonalElevation = tonalElevation?.toDp() ?: 0.dp
            val surfaceShadowElevation = shadowElevation?.toDp() ?: 0.dp
            val surfaceBorder = border?.toBorderStroke()
            val isEnabled = enabled ?: true
            val onClick = onClick(events)
            val content: @Composable () -> Unit = {
                Box {
                    CompositionLocalProvider(
                        LocalBoxScope provides this,
                        LocalColumnScope provides null,
                        LocalRowScope provides null,
                        LocalLazyItemScope provides null
                    ) {
                        RenderChildren(tiles)
                    }
                }
            }
            when {
                checked != null -> Surface(
                    checked = checked!!,
                    onCheckedChange = { newChecked ->
                        triggerEvent(if (newChecked) EventTriggers.onCheck() else EventTriggers.onUncheck())
                        triggerEvent(EventTriggers.onCheckChanged())
                        dispatchEvent(SurfaceTileEvents.OnCheckChanged(newChecked))
                    },
                    modifier = modifier,
                    enabled = isEnabled,
                    shape = surfaceShape,
                    color = surfaceColor,
                    contentColor = surfaceContentColor,
                    tonalElevation = surfaceTonalElevation,
                    shadowElevation = surfaceShadowElevation,
                    border = surfaceBorder,
                    content = content
                )
                selected != null -> Surface(
                    selected = selected!!,
                    onClick = onClick ?: {},
                    modifier = modifier,
                    enabled = isEnabled,
                    shape = surfaceShape,
                    color = surfaceColor,
                    contentColor = surfaceContentColor,
                    tonalElevation = surfaceTonalElevation,
                    shadowElevation = surfaceShadowElevation,
                    border = surfaceBorder,
                    content = content
                )
                onClick != null -> Surface(
                    onClick = onClick,
                    modifier = modifier,
                    enabled = isEnabled,
                    shape = surfaceShape,
                    color = surfaceColor,
                    contentColor = surfaceContentColor,
                    tonalElevation = surfaceTonalElevation,
                    shadowElevation = surfaceShadowElevation,
                    border = surfaceBorder,
                    content = content
                )
                else -> Surface(
                    modifier = modifier,
                    shape = surfaceShape,
                    color = surfaceColor,
                    contentColor = surfaceContentColor,
                    tonalElevation = surfaceTonalElevation,
                    shadowElevation = surfaceShadowElevation,
                    border = surfaceBorder,
                    content = content
                )
            }
        }
    }
}
