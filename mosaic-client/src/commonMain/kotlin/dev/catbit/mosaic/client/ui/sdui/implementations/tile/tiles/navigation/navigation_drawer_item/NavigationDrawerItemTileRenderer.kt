package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.navigation_drawer_item

import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.resolveNavigationBoundSelected
import androidx.compose.ui.Modifier
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationDrawerItemTileSchema

object NavigationDrawerItemTileRenderer : TileRenderer<NavigationDrawerItemTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: NavigationDrawerItemTileSchema,
    ) {
        with(tileSchema) {
            val isSelected = resolveNavigationBoundSelected(screenId, navigatorId, selected)
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)
            val resolvedColors = colors.resolve(NavigationDrawerItemDefaults.colors())
            val labelContent: @Composable () -> Unit = { Text(label) }
            val iconContent: (@Composable () -> Unit)? = icon?.let { schema -> { Icon(schema) } }
            val badgeContent: (@Composable () -> Unit)? = badge?.let { slot -> { ProvideParentScope { RenderChild(slot) } } }
            val onClick = { triggerEvent(EventTriggers.onClick()) }
            val customShape = shape?.toComposeShape()

            if (customShape != null) {
                NavigationDrawerItem(
                    label = labelContent,
                    selected = isSelected,
                    onClick = onClick,
                    modifier = modifier,
                    icon = iconContent,
                    badge = badgeContent,
                    shape = customShape,
                    colors = resolvedColors
                )
            } else {
                NavigationDrawerItem(
                    label = labelContent,
                    selected = isSelected,
                    onClick = onClick,
                    modifier = modifier,
                    icon = iconContent,
                    badge = badgeContent,
                    colors = resolvedColors
                )
            }
        }
    }
}
