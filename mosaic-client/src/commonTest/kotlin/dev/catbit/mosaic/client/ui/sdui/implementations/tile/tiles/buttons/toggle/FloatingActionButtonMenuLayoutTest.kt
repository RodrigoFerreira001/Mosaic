package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.toggle

import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.floating_action_button_menu.FloatingActionButtonMenuTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.FloatingActionButtonMenuTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class FloatingActionButtonMenuLayoutTest : PlatformUiTest() {

    private fun menu() = FloatingActionButtonMenuTileSchema(
        id = "f", events = null,
        style = StyleSchema(size = SizeSchema(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fixed(280))),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        icon = IconSchema("add"), expanded = true,
        items = persistentListOf(
            FloatingActionButtonMenuTileSchema.FabMenuItem(id = "p", label = "Photo", icon = IconSchema("photo_camera")),
            FloatingActionButtonMenuTileSchema.FabMenuItem(id = "v", label = "Video", icon = IconSchema("videocam"))
        )
    )

    @Test
    fun theItemsWrapTheirContentInsteadOfFillingTheTile() = runComposeUiTest {
        renderTile(FloatingActionButtonMenuTileRenderer, menu())
        val photo = onNodeWithText("Photo").getUnclippedBoundsInRoot()
        val video = onNodeWithText("Video").getUnclippedBoundsInRoot()

        assertTrue(photo.right - photo.left < 200.dp, "label width ${photo.right - photo.left}")
        assertTrue(video.top - photo.top < 90.dp, "rows ${photo.top} ${video.top}")
        waitForIdle()
    }
}
