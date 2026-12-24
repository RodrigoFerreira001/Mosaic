package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.navigation_rail

import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toComposeWindowInsets
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.badgedWith
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ModalWideNavigationRail
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.runtime.Composable
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationBoundItem
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.resolveNavigationBoundSelection
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.textOrNull
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.NavigationRailTileSchema

object NavigationRailTileRenderer : TileRenderer<NavigationRailTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: NavigationRailTileSchema,
    ) {
        with(tileSchema) {
            val highlightedItemId = resolveNavigationBoundSelection(
                items = items.map { NavigationBoundItem(it.id, it.screenId, it.navigatorId) },
                selectedId = selectedItemId
            )
            val railContainer = containerColor?.toComposeColor() ?: NavigationRailDefaults.ContainerColor
            val itemColors = colors.resolve(NavigationRailItemDefaults.colors())

            NavigationRail(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style)
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                containerColor = railContainer,
                contentColor = contentColor?.toComposeColor() ?: contentColorFor(railContainer),
                header = header?.let { header ->
                    @Composable {
                        ProvideParentScope { RenderChild(header) }
                    }
                },
                windowInsets = containerInsets?.toComposeWindowInsets() ?: NavigationRailDefaults.windowInsets
            ) {
                items.forEach { navigationRailItem ->
                    key(navigationRailItem.id) {
                        with(navigationRailItem) {
                            val selected = highlightedItemId == id
                            val iconContent: @Composable () -> Unit = {
                                Icon(
                                    schema = selectedIcon.takeIf { selected } ?: icon,
                                    filled = selected && selectedIcon == null
                                )
                            }

                            NavigationRailItem(
                                modifier = Modifier.testTag(itemTestTag(tileId, id)),
                                selected = selected,
                                onClick = {
                                    dispatchEvent(NavigationRailTileEvents.OnItemClicked(id))
                                    triggerEvent(EventTriggers.onNavigationRailItemClick(id))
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

                footer?.let {
                    Spacer(Modifier.weight(1f))
                    ProvideParentScope { RenderChild(it) }
                }
            }
        }
    }
}
