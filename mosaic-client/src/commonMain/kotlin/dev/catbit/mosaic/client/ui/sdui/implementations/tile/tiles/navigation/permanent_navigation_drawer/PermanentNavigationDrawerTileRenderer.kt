package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.permanent_navigation_drawer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material3.DrawerDefaults
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.RenderChildrenInColumn
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.PermanentNavigationDrawerTileSchema

object PermanentNavigationDrawerTileRenderer : TileRenderer<PermanentNavigationDrawerTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: PermanentNavigationDrawerTileSchema,
    ) {
        with(tileSchema) {
            val containerColor = drawerContainerColor?.toComposeColor() ?: DrawerDefaults.standardContainerColor

            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        drawerShape = drawerShape?.toComposeShape() ?: RectangleShape,
                        drawerContainerColor = containerColor,
                        drawerContentColor = drawerContentColor?.toComposeColor() ?: contentColorFor(containerColor),
                        drawerTonalElevation = drawerTonalElevation?.toDp() ?: DrawerDefaults.PermanentDrawerElevation
                    ) {
                        RenderChildrenInColumn(this, drawerContent)
                    }
                },
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                content = {
                    Column(Modifier.fillMaxSize()) {
                        RenderChildrenInColumn(this, content)
                    }
                }
            )
        }
    }
}
