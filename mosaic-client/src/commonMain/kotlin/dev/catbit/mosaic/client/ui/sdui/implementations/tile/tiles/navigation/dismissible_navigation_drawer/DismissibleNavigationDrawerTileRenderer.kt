package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.dismissible_navigation_drawer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.DismissibleNavigationDrawer
import androidx.compose.material3.DismissibleDrawerSheet
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.coroutines.flow.drop
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation.RenderChildrenInColumn
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.DismissibleNavigationDrawerTileSchema

object DismissibleNavigationDrawerTileRenderer : TileRenderer<DismissibleNavigationDrawerTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: DismissibleNavigationDrawerTileSchema,
    ) {
        with(tileSchema) {
            val containerColor = drawerContainerColor?.toComposeColor() ?: DrawerDefaults.standardContainerColor
            val isOpened = opened == true
            val currentlyOpened by rememberUpdatedState(isOpened)
            val drawerState = rememberDrawerState(if (isOpened) DrawerValue.Open else DrawerValue.Closed)

            var settledChanges by remember { mutableIntStateOf(0) }

            LaunchedEffect(isOpened, settledChanges) {
                if (isOpened) drawerState.open() else drawerState.close()
            }

            LaunchedEffect(drawerState) {
                snapshotFlow { drawerState.currentValue }
                    .drop(1)
                    .collect { value ->
                        val nowOpened = value == DrawerValue.Open
                        if (nowOpened != currentlyOpened) dispatchEvent(DismissibleNavigationDrawerTileEvents.OnOpenedChanged(nowOpened))
                        triggerEvent(if (nowOpened) EventTriggers.onDrawerOpen() else EventTriggers.onDrawerClose())
                        settledChanges++
                    }
            }

            DismissibleNavigationDrawer(
                drawerContent = {
                    DismissibleDrawerSheet(
                        drawerShape = drawerShape?.toComposeShape() ?: RectangleShape,
                        drawerContainerColor = containerColor,
                        drawerContentColor = drawerContentColor?.toComposeColor() ?: contentColorFor(containerColor),
                        drawerTonalElevation = drawerTonalElevation?.toDp() ?: DrawerDefaults.DismissibleDrawerElevation
                    ) {
                        RenderChildrenInColumn(this, drawerContent)
                    }
                },
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                drawerState = drawerState,
                gesturesEnabled = gesturesEnabled ?: true,
                content = {
                    Column(Modifier.fillMaxSize()) {
                        RenderChildrenInColumn(this, content)
                    }
                }
            )
        }
    }
}
