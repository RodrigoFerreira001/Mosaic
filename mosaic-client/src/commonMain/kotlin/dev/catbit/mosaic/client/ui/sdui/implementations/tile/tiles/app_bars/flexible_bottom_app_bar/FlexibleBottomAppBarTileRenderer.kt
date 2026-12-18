package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.flexible_bottom_app_bar

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.BottomAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FlexibleBottomAppBar
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.toArrangement
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeWindowInsets
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalColumnScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalFlowRowScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalLazyItemScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalRowScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.FlexibleBottomAppBarTileSchema

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
object FlexibleBottomAppBarTileRenderer : TileRenderer<FlexibleBottomAppBarTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: FlexibleBottomAppBarTileSchema,
    ) {
        with(tileSchema) {
            val container = containerColor?.toComposeColor() ?: BottomAppBarDefaults.containerColor

            FlexibleBottomAppBar(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                containerColor = container,
                contentColor = contentColor?.toComposeColor() ?: contentColorFor(container),
                contentPadding = contentPadding?.toPaddingValues() ?: BottomAppBarDefaults.FlexibleContentPadding,
                horizontalArrangement = horizontalArrangement?.toArrangement()
                    ?: BottomAppBarDefaults.FlexibleHorizontalArrangement,
                expandedHeight = expandedHeight?.dp ?: BottomAppBarDefaults.FlexibleBottomAppBarHeight,
                windowInsets = containerInsets?.toComposeWindowInsets() ?: BottomAppBarDefaults.windowInsets
            ) {
                CompositionLocalProvider(
                    LocalRowScope provides this,
                    LocalColumnScope provides null,
                    LocalFlowRowScope provides null,
                    LocalLazyItemScope provides null,
                    LocalBoxScope provides null
                ) {
                    RenderChildren(content)
                }
            }
        }
    }
}
