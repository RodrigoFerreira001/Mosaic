package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.tabs

import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LeadingIconTab
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationBoundItem
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.resolveNavigationBoundSelection
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.badgedWith
import dev.catbit.mosaic.client.extensions.iconOrNull
import dev.catbit.mosaic.client.extensions.textOrNull
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.TabsTileSchema

object TabsTileRenderer : TileRenderer<TabsTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: TabsTileSchema,
    ) {
        with(tileSchema) {
            val highlightedTabId = resolveNavigationBoundSelection(
                items = tabItems.map { NavigationBoundItem(it.id, it.screenId, it.navigatorId) },
                selectedId = selectedTabId
            )

            if (tabItems.isEmpty()) return@with

            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)

            val tabs: @Composable () -> Unit = {
                val selectedColor = selectedContentColor?.toComposeColor() ?: LocalContentColor.current
                val unselectedColor = unselectedContentColor?.toComposeColor() ?: selectedColor

                tabItems.forEach { tab ->
                    val icon = tab.icon.iconOrNull()
                    val text = tab.label.textOrNull().badgedWith(
                        badgeText = tab.badgeText.takeIf { icon == null }
                    )
                    val iconContent = icon.badgedWith(badgeText = tab.badgeText)
                    val onClick = {
                        triggerEvent(EventTriggers.onTabItemClick(tab.id))
                        dispatchEvent(TabsTileEvents.OnTabClicked(tab.id))
                    }

                    if (iconPosition == TabsTileSchema.IconPosition.START && text != null && iconContent != null) {
                        LeadingIconTab(
                            modifier = Modifier.testTag(itemTestTag(tileId, tab.id)),
                            selected = tab.id == highlightedTabId,
                            onClick = onClick,
                            text = text,
                            icon = iconContent,
                            enabled = tab.enabled ?: true,
                            selectedContentColor = selectedColor,
                            unselectedContentColor = unselectedColor
                        )
                    } else {
                        Tab(
                            modifier = Modifier.testTag(itemTestTag(tileId, tab.id)),
                            selected = tab.id == highlightedTabId,
                            onClick = onClick,
                            enabled = tab.enabled ?: true,
                            text = text,
                            icon = iconContent,
                            selectedContentColor = selectedColor,
                            unselectedContentColor = unselectedColor
                        )
                    }
                }
            }

            val selectedTabIndex = tabItems
                .indexOfFirst { it.id == highlightedTabId }
                .coerceAtLeast(0)

            val dividerContent: @Composable () -> Unit = {
                val look = divider
                if (look?.visible != false) {
                    HorizontalDivider(
                        thickness = look?.thickness?.dp ?: DividerDefaults.Thickness,
                        color = look?.color?.toComposeColor() ?: DividerDefaults.color
                    )
                }
            }

            val edge: Dp = edgePadding?.dp ?: TabRowDefaults.ScrollableTabRowEdgeStartPadding
            val minWidth: Dp = minTabWidth?.dp ?: TabRowDefaults.ScrollableTabRowMinTabWidth

            when (tabType) {
                TabsTileSchema.Type.PRIMARY -> {
                    val container = containerColor?.toComposeColor() ?: TabRowDefaults.primaryContainerColor
                    val content = contentColor?.toComposeColor() ?: TabRowDefaults.primaryContentColor
                    val indicatorContent: @Composable androidx.compose.material3.TabIndicatorScope.() -> Unit = {
                        TabRowDefaults.PrimaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(selectedTabIndex, matchContentSize = true),
                            width = indicator?.width?.dp ?: Dp.Unspecified,
                            height = indicator?.height?.dp ?: PrimaryIndicatorDefaultHeight,
                            color = indicator?.color?.toComposeColor() ?: MaterialTheme.colorScheme.primary,
                            shape = indicator?.shape?.toComposeShape() ?: RoundedCornerShape(PrimaryIndicatorDefaultHeight)
                        )
                    }

                    if (scrollable)
                        PrimaryScrollableTabRow(
                            modifier = modifier,
                            selectedTabIndex = selectedTabIndex,
                            containerColor = container,
                            contentColor = content,
                            edgePadding = edge,
                            indicator = indicatorContent,
                            divider = dividerContent,
                            minTabWidth = minWidth,
                            tabs = tabs
                        )
                    else
                        PrimaryTabRow(
                            modifier = modifier,
                            selectedTabIndex = selectedTabIndex,
                            containerColor = container,
                            contentColor = content,
                            indicator = indicatorContent,
                            divider = dividerContent,
                            tabs = tabs
                        )
                }

                TabsTileSchema.Type.SECONDARY -> {
                    val container = containerColor?.toComposeColor() ?: TabRowDefaults.secondaryContainerColor
                    val content = contentColor?.toComposeColor() ?: TabRowDefaults.secondaryContentColor
                    val indicatorContent: @Composable androidx.compose.material3.TabIndicatorScope.() -> Unit = {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(selectedTabIndex, matchContentSize = false),
                            height = indicator?.height?.dp ?: PrimaryIndicatorDefaultHeight,
                            color = indicator?.color?.toComposeColor() ?: MaterialTheme.colorScheme.primary
                        )
                    }

                    if (scrollable)
                        SecondaryScrollableTabRow(
                            modifier = modifier,
                            selectedTabIndex = selectedTabIndex,
                            containerColor = container,
                            contentColor = content,
                            edgePadding = edge,
                            indicator = indicatorContent,
                            divider = dividerContent,
                            minTabWidth = minWidth,
                            tabs = tabs
                        )
                    else
                        SecondaryTabRow(
                            modifier = modifier,
                            selectedTabIndex = selectedTabIndex,
                            containerColor = container,
                            contentColor = content,
                            indicator = indicatorContent,
                            divider = dividerContent,
                            tabs = tabs
                        )
                }
            }
        }
    }

    private val PrimaryIndicatorDefaultHeight = 3.dp
}
