package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.top_app_bar

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.toAlignment
import dev.catbit.mosaic.client.extensions.toComposeWindowInsets
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalColumnScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalFlowRowScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalLazyItemScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalRowScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalTopAppBarScrollBehaviorHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema

object TopAppBarTileRenderer : TileRenderer<TopAppBarTileSchema> {

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: TopAppBarTileSchema,
    ) {
        with(tileSchema) {

            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)

            val titleComposition: @Composable () -> Unit = { RenderChild(title) }

            val navigateIconComposition: @Composable () -> Unit =
                navigationIcon?.let { { RenderChild(it) } } ?: {}

            val actionsComposition: @Composable RowScope.() -> Unit =
                actions?.let {
                    {
                        CompositionLocalProvider(
                            LocalRowScope provides this,
                            LocalColumnScope provides null,
                            LocalFlowRowScope provides null,
                            LocalLazyItemScope provides null,
                            LocalBoxScope provides null
                        ) {
                            RenderChildren(it)
                        }
                    }
                } ?: {}

            val behavior = when (scrollBehavior) {
                TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.PINNED -> TopAppBarDefaults.pinnedScrollBehavior()
                TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.ENTER_ALWAYS -> TopAppBarDefaults.enterAlwaysScrollBehavior()
                TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED -> TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
                null -> null
            }
            val holder = LocalTopAppBarScrollBehaviorHolder.current

            DisposableEffect(holder, behavior) {
                if (behavior != null) holder?.behavior = behavior
                onDispose {
                    if (holder?.behavior === behavior) holder?.behavior = null
                }
            }

            val barColors = colors.resolve(TopAppBarDefaults.topAppBarColors())
            val barInsets = containerInsets?.toComposeWindowInsets() ?: TopAppBarDefaults.windowInsets
            val expanded = expandedHeight?.dp
            val collapsed = collapsedHeight?.dp
            val padding = contentPadding?.toPaddingValues() ?: TopAppBarDefaults.ContentPadding

            when (barStyle) {
                TopAppBarTileSchema.TopAppBarStyle.DEFAULT ->
                    if (subtitle != null || titleHorizontalAlignment != null) TopAppBar(
                        modifier = modifier,
                        title = titleComposition,
                        subtitle = subtitle?.let { { RenderChild(it) } } ?: {},
                        navigationIcon = navigateIconComposition,
                        actions = actionsComposition,
                        titleHorizontalAlignment = titleHorizontalAlignment?.toAlignment() ?: Alignment.Start,
                        expandedHeight = expanded ?: TopAppBarDefaults.TopAppBarExpandedHeight,
                        windowInsets = barInsets,
                        colors = barColors,
                        scrollBehavior = behavior,
                        contentPadding = padding
                    ) else TopAppBar(
                        modifier = modifier,
                        title = titleComposition,
                        navigationIcon = navigateIconComposition,
                        actions = actionsComposition,
                        expandedHeight = expanded ?: TopAppBarDefaults.TopAppBarExpandedHeight,
                        windowInsets = barInsets,
                        colors = barColors,
                        scrollBehavior = behavior,
                        contentPadding = padding
                    )

                TopAppBarTileSchema.TopAppBarStyle.CENTER_ALIGNED -> CenterAlignedTopAppBar(
                    modifier = modifier,
                    title = titleComposition,
                    navigationIcon = navigateIconComposition,
                    actions = actionsComposition,
                    expandedHeight = expanded ?: TopAppBarDefaults.TopAppBarExpandedHeight,
                    windowInsets = barInsets,
                    colors = barColors,
                    scrollBehavior = behavior,
                    contentPadding = padding
                )

                TopAppBarTileSchema.TopAppBarStyle.MEDIUM -> MediumTopAppBar(
                    modifier = modifier,
                    title = titleComposition,
                    navigationIcon = navigateIconComposition,
                    actions = actionsComposition,
                    collapsedHeight = collapsed ?: TopAppBarDefaults.MediumAppBarCollapsedHeight,
                    expandedHeight = expanded ?: TopAppBarDefaults.MediumAppBarExpandedHeight,
                    windowInsets = barInsets,
                    colors = barColors,
                    scrollBehavior = behavior
                )

                TopAppBarTileSchema.TopAppBarStyle.LARGE -> LargeTopAppBar(
                    modifier = modifier,
                    title = titleComposition,
                    navigationIcon = navigateIconComposition,
                    actions = actionsComposition,
                    collapsedHeight = collapsed ?: TopAppBarDefaults.LargeAppBarCollapsedHeight,
                    expandedHeight = expanded ?: TopAppBarDefaults.LargeAppBarExpandedHeight,
                    windowInsets = barInsets,
                    colors = barColors,
                    scrollBehavior = behavior
                )
            }
        }
    }
}
