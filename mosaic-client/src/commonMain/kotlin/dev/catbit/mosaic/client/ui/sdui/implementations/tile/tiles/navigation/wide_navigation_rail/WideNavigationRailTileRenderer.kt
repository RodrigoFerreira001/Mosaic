package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.wide_navigation_rail

import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.NavigationItemIconPosition
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailItem
import androidx.compose.material3.WideNavigationRailItemDefaults
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationBoundItem
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.resolveNavigationBoundSelection
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import dev.catbit.mosaic.client.extensions.badgedWith
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.textOrNull
import dev.catbit.mosaic.client.extensions.toArrangement
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toComposeWindowInsets
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.style.NavigationItemIconPositionSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.WideNavigationRailTileSchema

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object WideNavigationRailTileRenderer : TileRenderer<WideNavigationRailTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: WideNavigationRailTileSchema,
    ) {
        with(tileSchema) {
            val highlightedItemId = resolveNavigationBoundSelection(
                items = items.map { NavigationBoundItem(it.id, it.screenId, it.navigatorId) },
                selectedId = selectedItemId
            )
            val isExpanded = expanded == true
            val state = rememberWideNavigationRailState(
                if (isExpanded) WideNavigationRailValue.Expanded else WideNavigationRailValue.Collapsed
            )
            LaunchedEffect(isExpanded) {
                if (isExpanded) state.expand() else state.collapse()
            }

            val resolvedItemColors = itemColors.resolve(WideNavigationRailItemDefaults.colors())

            WideNavigationRail(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                state = state,
                shape = shape?.toComposeShape() ?: WideNavigationRailDefaults.shape,
                colors = colors.resolve(WideNavigationRailDefaults.colors()),
                header = header?.let { slot -> { ProvideParentScope { RenderChild(slot) } } },
                windowInsets = containerInsets?.toComposeWindowInsets() ?: WideNavigationRailDefaults.windowInsets,
                arrangement = arrangement?.toArrangement() ?: WideNavigationRailDefaults.arrangement,
                contentPadding = contentPadding?.toPaddingValues() ?: WideNavigationRailDefaults.ContentPadding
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

                        WideNavigationRailItem(
                            modifier = Modifier.testTag(itemTestTag(tileId, id)),
                            selected = selected,
                            onClick = {
                                dispatchEvent(WideNavigationRailTileEvents.OnItemClicked(id))
                                triggerEvent(EventTriggers.onNavigationRailItemClick(id))
                            },
                            icon = iconContent.badgedWith(badgeText) ?: iconContent,
                            label = label.textOrNull(),
                            railExpanded = isExpanded,
                            enabled = enabled ?: true,
                            iconPosition = when (iconPosition) {
                                NavigationItemIconPositionSchema.TOP -> NavigationItemIconPosition.Top
                                NavigationItemIconPositionSchema.START -> NavigationItemIconPosition.Start
                                null -> WideNavigationRailItemDefaults.iconPositionFor(isExpanded)
                            },
                            colors = resolvedItemColors
                        )
                    }
                }
            }
        }
    }
}
