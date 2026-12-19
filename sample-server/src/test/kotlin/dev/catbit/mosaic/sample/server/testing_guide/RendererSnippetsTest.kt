package dev.catbit.mosaic.sample.server.testing_guide

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.button.ButtonTileRenderer
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonTileSchema
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.test.support.at
import dev.catbit.mosaic.server.test.support.clickablePixels
import dev.catbit.mosaic.server.test.support.renderTile
import dev.catbit.mosaic.server.test.support.themeColor
import dev.catbit.mosaic.server.test.support.wrapStyle
import dev.catbit.mosaic.server.test.tree
import kotlin.test.Test
import kotlin.test.assertEquals

class RendererSnippetsTest {

    // region renderer/pixels
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `a filled button is drawn in the theme's primary color`() {
        val primary = themeColor { primary }
        val button = Screen(id = "probe") { Button(id = "save", text = "Save") }
            .tree()
            .tile<ButtonTileSchema>("save")
            .copy(style = wrapStyle)

        runComposeUiTest {
            renderTile(renderer = ButtonTileRenderer, tile = button)

            val pixels = clickablePixels()
            assertEquals(primary, pixels.at(6, pixels.height / 2))
        }
    }
    // endregion
}
