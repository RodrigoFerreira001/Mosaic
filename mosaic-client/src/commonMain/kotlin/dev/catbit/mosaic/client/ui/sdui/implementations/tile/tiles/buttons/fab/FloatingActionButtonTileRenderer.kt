package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.fab

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.LargeFloatingActionButton
import androidx.compose.material3.MediumFloatingActionButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonTileSchema

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object FloatingActionButtonTileRenderer : TileRenderer<FloatingActionButtonTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: FloatingActionButtonTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(tileSchema.style)

            val onClick = { triggerEvent(EventTriggers.onClick()) }

            val content: @Composable () -> Unit = {
                Icon(schema = icon)
            }

            val customShape = shape?.toComposeShape()
            val resolvedContainerColor = containerColor?.toComposeColor() ?: FloatingActionButtonDefaults.containerColor
            val resolvedContentColor = contentColor?.toComposeColor() ?: contentColorFor(resolvedContainerColor)
            val resolvedElevation = elevation?.resolve() ?: FloatingActionButtonDefaults.elevation()

            when (size) {
                FloatingActionButtonTileSchema.Size.DEFAULT, FloatingActionButtonTileSchema.Size.SMALL ->
                    SmallFloatingActionButton(
                        modifier = modifier,
                        onClick = onClick,
                        shape = customShape ?: FloatingActionButtonDefaults.smallShape,
                        containerColor = resolvedContainerColor,
                        contentColor = resolvedContentColor,
                        elevation = resolvedElevation,
                        content = content
                    )

                FloatingActionButtonTileSchema.Size.MEDIUM, FloatingActionButtonTileSchema.Size.STANDARD ->
                    FloatingActionButton(
                        modifier = modifier,
                        onClick = onClick,
                        shape = customShape ?: FloatingActionButtonDefaults.shape,
                        containerColor = resolvedContainerColor,
                        contentColor = resolvedContentColor,
                        elevation = resolvedElevation,
                        content = content
                    )

                FloatingActionButtonTileSchema.Size.EXPRESSIVE_MEDIUM ->
                    MediumFloatingActionButton(
                        modifier = modifier,
                        onClick = onClick,
                        shape = customShape ?: FloatingActionButtonDefaults.mediumShape,
                        containerColor = resolvedContainerColor,
                        contentColor = resolvedContentColor,
                        elevation = resolvedElevation,
                        content = content
                    )

                FloatingActionButtonTileSchema.Size.LARGE ->
                    LargeFloatingActionButton(
                        modifier = modifier,
                        onClick = onClick,
                        shape = customShape ?: FloatingActionButtonDefaults.largeShape,
                        containerColor = resolvedContainerColor,
                        contentColor = resolvedContentColor,
                        elevation = resolvedElevation,
                        content = content
                    )
            }
        }
    }
}
