package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.short_navigation_bar

import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarArrangement
import androidx.compose.material3.ShortNavigationBarDefaults
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.ShortNavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationBoundItem
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.resolveNavigationBoundSelection
import androidx.compose.ui.Modifier
import dev.catbit.mosaic.client.extensions.badgedWith
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.textOrNull
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeWindowInsets
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemIconPositionSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ShortNavigationBarTileSchema

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object ShortNavigationBarTileRenderer : TileRenderer<ShortNavigationBarTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: ShortNavigationBarTileSchema,
    ) {
        with(tileSchema) {
            val highlightedItemId = resolveNavigationBoundSelection(
                items = items.map { NavigationBoundItem(it.id, it.screenId, it.navigatorId) },
                selectedId = selectedItemId
            )
            val resolvedItemColors = itemColors.resolve(ShortNavigationBarItemDefaults.colors())
            val resolvedIconPosition = when (iconPosition) {
                NavigationItemIconPositionSchema.TOP -> NavigationItemIconPosition.Top
                NavigationItemIconPositionSchema.START -> NavigationItemIconPosition.Start
                null -> NavigationItemIconPosition.Top
            }

            ShortNavigationBar(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style)
                    .wrapContentWidth(),
                containerColor = containerColor?.toComposeColor() ?: ShortNavigationBarDefaults.containerColor,
                contentColor = contentColor?.toComposeColor() ?: ShortNavigationBarDefaults.contentColor,
                windowInsets = containerInsets?.toComposeWindowInsets() ?: ShortNavigationBarDefaults.windowInsets,
                arrangement = when (arrangement) {
                    ShortNavigationBarTileSchema.Arrangement.EQUAL_WEIGHT -> ShortNavigationBarArrangement.EqualWeight
                    ShortNavigationBarTileSchema.Arrangement.CENTERED -> ShortNavigationBarArrangement.Centered
                    null -> ShortNavigationBarDefaults.arrangement
                }
            ) {
                items.forEach { item ->
                    with(item) {
                        val selected = highlightedItemId == id
                        val iconContent: @Composable () -> Unit = {
                            Icon(
                                schema = selectedIcon.takeIf { selected } ?: icon,
                                filled = selected && selectedIcon == null
                            )
                        }

                        ShortNavigationBarItem(
                            modifier = Modifier.testTag(itemTestTag(tileId, id)),
                            selected = selected,
                            onClick = {
                                dispatchEvent(ShortNavigationBarTileEvents.OnItemClicked(id))
                                triggerEvent(EventTriggers.onNavigationBarItemClick(id))
                            },
                            icon = iconContent.badgedWith(badgeText) ?: iconContent,
                            label = label.textOrNull(centered = true),
                            enabled = enabled ?: true,
                            iconPosition = resolvedIconPosition,
                            colors = resolvedItemColors
                        )
                    }
                }
            }
        }
    }
}
