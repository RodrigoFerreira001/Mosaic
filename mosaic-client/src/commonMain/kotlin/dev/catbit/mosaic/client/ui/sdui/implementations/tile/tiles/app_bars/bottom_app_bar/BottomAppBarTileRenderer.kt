package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.bottom_app_bar

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeWindowInsets
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalColumnScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalFlowRowScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalLazyItemScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalRowScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.BottomAppBarTileSchema

object BottomAppBarTileRenderer : TileRenderer<BottomAppBarTileSchema> {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: BottomAppBarTileSchema,
    ) {
        with(tileSchema) {
            BottomAppBar(
                containerColor = containerColor?.toComposeColor() ?: BottomAppBarDefaults.containerColor,
                contentColor = contentColor?.toComposeColor() ?: contentColorFor(containerColor?.toComposeColor() ?: BottomAppBarDefaults.containerColor),
                tonalElevation = tonalElevation?.toDp() ?: BottomAppBarDefaults.ContainerElevation,
                contentPadding = contentPadding?.toPaddingValues() ?: BottomAppBarDefaults.ContentPadding,
                windowInsets = containerInsets?.toComposeWindowInsets() ?: BottomAppBarDefaults.windowInsets,
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(tileSchema.style),
                floatingActionButton = floatingActionButton?.let { fab ->
                    @Composable {
                        RenderChild(fab)
                    }
                },
                actions = {
                    CompositionLocalProvider(
                        LocalRowScope provides this,
                        LocalColumnScope provides null,
                        LocalFlowRowScope provides null,
                        LocalLazyItemScope provides null,
                        LocalBoxScope provides null
                    ) {
                        RenderChildren(actions)
                    }
                }
            )
        }
    }
}
