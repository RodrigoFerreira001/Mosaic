package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.menu

import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toBorderStroke
import dev.catbit.mosaic.client.extensions.resolve
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.unit.DpOffset
import androidx.compose.material3.MenuDefaults
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.menu.MenuTileSchema
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import androidx.compose.runtime.CompositionLocalProvider

object MenuTileRenderer : TileRenderer<MenuTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(tileSchema: MenuTileSchema) {
        with(tileSchema) {
            Box(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style)
            ) {
                CompositionLocalProvider(LocalBoxScope provides this) {
                    RenderChildren(tiles)
                }

                val itemColors = colors.resolve(MenuDefaults.itemColors())
                val itemPadding = contentPadding?.toPaddingValues() ?: MenuDefaults.DropdownMenuItemContentPadding

                DropdownMenu(
                    modifier = Modifier
                        .systemBarsPadding()
                        .heightIn(max = 400.dp),
                    expanded = expanded,
                    offset = DpOffset((offsetX ?: 0).dp, (offsetY ?: 0).dp),
                    properties = PopupProperties(
                        focusable = focusable ?: true,
                        dismissOnBackPress = dismissOnBackPress ?: true,
                        dismissOnClickOutside = dismissOnClickOutside ?: true
                    ),
                    shape = shape?.toComposeShape() ?: MaterialTheme.shapes.large,
                    containerColor = containerColor?.toComposeColor() ?: MenuDefaults.containerColor,
                    tonalElevation = tonalElevation?.toDp() ?: MenuDefaults.TonalElevation,
                    shadowElevation = shadowElevation?.toDp() ?: MenuDefaults.ShadowElevation,
                    border = border?.toBorderStroke(),
                    onDismissRequest = { dispatchEvent(MenuTileEvents.OnDismissMenu) }
                ) {
                    items.forEach { item ->
                        DropdownMenuItem(
                            modifier = Modifier.testTag(itemTestTag(tileId, item.id)),
                            text = {
                                Text(item.label)
                            },
                            onClick = {
                                triggerEvent(EventTriggers.onMenuItemClick(item.id))
                            },
                            enabled = item.enabled ?: true,
                            colors = itemColors,
                            contentPadding = itemPadding,
                            leadingIcon = item.leadingIcon?.let { icon ->
                                { Icon(schema = icon) }
                            },
                            trailingIcon = item.trailingIcon?.let { icon ->
                                { Icon(schema = icon) }
                            }
                        )
                    }
                }
            }
        }
    }
}