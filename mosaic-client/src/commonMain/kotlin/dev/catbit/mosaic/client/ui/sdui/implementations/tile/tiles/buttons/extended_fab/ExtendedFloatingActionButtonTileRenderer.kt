package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.extended_fab

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.LargeExtendedFloatingActionButton
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ExtendedFloatingActionButtonTileSchema

object ExtendedFloatingActionButtonTileRenderer : TileRenderer<ExtendedFloatingActionButtonTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: ExtendedFloatingActionButtonTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(tileSchema.style)

            val onClick = { triggerEvent(EventTriggers.onClick()) }
            val label: @Composable () -> Unit = { Text(text) }
            val isExpanded = expanded ?: true
            val hasIcon = icon != null
            val showLabel = isExpanded || !hasIcon
            val iconSize = when (size) {
                ExtendedFloatingActionButtonTileSchema.Size.MEDIUM -> FloatingActionButtonDefaults.MediumIconSize
                ExtendedFloatingActionButtonTileSchema.Size.LARGE -> FloatingActionButtonDefaults.LargeIconSize
                else -> 24.dp
            }
            val iconSpacing = when (size) {
                ExtendedFloatingActionButtonTileSchema.Size.SMALL -> 8.dp
                ExtendedFloatingActionButtonTileSchema.Size.LARGE -> 16.dp
                else -> 12.dp
            }
            val leading: @Composable () -> Unit = {
                icon?.let {
                    Icon(schema = it.copy(size = it.size ?: iconSize.value.toInt()))
                    if (showLabel) Spacer(Modifier.width(iconSpacing))
                }
            }

            val customShape = shape?.toComposeShape()
            val resolvedContainerColor = containerColor?.toComposeColor() ?: FloatingActionButtonDefaults.containerColor
            val resolvedContentColor = contentColor?.toComposeColor() ?: contentColorFor(resolvedContainerColor)
            val resolvedElevation = elevation?.resolve() ?: FloatingActionButtonDefaults.elevation()

            when (size) {
                ExtendedFloatingActionButtonTileSchema.Size.DEFAULT ->
                    ExtendedFloatingActionButton(
                        onClick = onClick,
                        modifier = modifier,
                        shape = customShape ?: FloatingActionButtonDefaults.extendedFabShape,
                        containerColor = resolvedContainerColor,
                        contentColor = resolvedContentColor,
                        elevation = resolvedElevation,
                    ) {
                        if (hasIcon) leading()
                        if (showLabel) label()
                    }

                ExtendedFloatingActionButtonTileSchema.Size.SMALL ->
                    SmallExtendedFloatingActionButton(
                        onClick = onClick,
                        modifier = modifier,
                        shape = customShape ?: FloatingActionButtonDefaults.smallExtendedFabShape,
                        containerColor = resolvedContainerColor,
                        contentColor = resolvedContentColor,
                        elevation = resolvedElevation,
                    ) {
                        if (hasIcon) leading()
                        if (showLabel) label()
                    }

                ExtendedFloatingActionButtonTileSchema.Size.MEDIUM ->
                    MediumExtendedFloatingActionButton(
                        onClick = onClick,
                        modifier = modifier,
                        shape = customShape ?: FloatingActionButtonDefaults.mediumExtendedFabShape,
                        containerColor = resolvedContainerColor,
                        contentColor = resolvedContentColor,
                        elevation = resolvedElevation,
                    ) {
                        if (hasIcon) leading()
                        if (showLabel) label()
                    }

                ExtendedFloatingActionButtonTileSchema.Size.LARGE ->
                    LargeExtendedFloatingActionButton(
                        onClick = onClick,
                        modifier = modifier,
                        shape = customShape ?: FloatingActionButtonDefaults.largeExtendedFabShape,
                        containerColor = resolvedContainerColor,
                        contentColor = resolvedContentColor,
                        elevation = resolvedElevation,
                    ) {
                        if (hasIcon) leading()
                        if (showLabel) label()
                    }
            }
        }
    }
}
