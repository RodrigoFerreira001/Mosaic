package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.navigation_bar

import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.client.extensions.toComposeWindowInsets
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.badgedWith
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationBoundItem
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.resolveNavigationBoundSelection
import androidx.compose.ui.Modifier
import dev.catbit.mosaic.client.extensions.textOrNull
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationBarTileSchema

object NavigationBarTileRenderer : TileRenderer<NavigationBarTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: NavigationBarTileSchema,
    ) {
        with(tileSchema) {
            val highlightedItemId = resolveNavigationBoundSelection(
                items = items.map { NavigationBoundItem(it.id, it.screenId, it.navigatorId) },
                selectedId = selectedItemId
            )
            val barContainer = containerColor?.toComposeColor() ?: NavigationBarDefaults.containerColor
            val itemColors = colors.resolve(NavigationBarItemDefaults.colors())

            NavigationBar(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                containerColor = barContainer,
                contentColor = contentColor?.toComposeColor() ?: MaterialTheme.colorScheme.contentColorFor(barContainer),
                tonalElevation = tonalElevation?.toDp() ?: NavigationBarDefaults.Elevation,
                windowInsets = containerInsets?.toComposeWindowInsets() ?: NavigationBarDefaults.windowInsets
            ) {
                items.forEach { navigationBarItem ->
                    with(navigationBarItem) {
                        val selected = highlightedItemId == id
                        val iconContent: @Composable () -> Unit = {
                            Icon(
                                schema = selectedIcon.takeIf { selected } ?: icon,
                                filled = selected && selectedIcon == null
                            )
                        }

                        NavigationBarItem(
                            modifier = Modifier.testTag(itemTestTag(tileId, id)),
                            selected = selected,
                            onClick = {
                                triggerEvent(EventTriggers.onNavigationBarItemClick(id))
                                dispatchEvent(NavigationBarTileEvents.OnItemClicked(id))
                            },
                            icon = iconContent.badgedWith(badgeText) ?: iconContent,
                            enabled = enabled ?: true,
                            label = label.textOrNull(centered = true),
                            alwaysShowLabel = alwaysShowLabel ?: true,
                            colors = itemColors
                        )
                    }
                }
            }
        }
    }
}
