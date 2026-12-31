package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isPopup
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DropdownListTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertFalse

/** Apart from `DropdownListTileTest` because Robolectric does not draw the shadow of what is in a popup's window. */
@OptIn(ExperimentalTestApi::class)
class DropdownListMenuShadowTest : PlatformUiTest() {

    @Test
    fun theShadowElevationIsTheShadowAroundTheMenu() = tileScreenTest {
        suspend fun TileScreen.menu(shadow: Int): PixelMap {
            show(
                DropdownListTileSchema(
                    id = TILE,
                    events = null,
                    style = wrapStyle,
                    searchableTerms = null,
                    visibility = TileSchema.Visibility.VISIBLE,
                    expanded = true,
                    options = persistentListOf(DropdownListTileSchema.SelectOption("a", "Apple")),
                    selectedOptionId = "a",
                    enabled = true,
                    kind = DropdownListTileSchema.Kind.OUTLINED,
                    supportingText = null,
                    state = DropdownListTileSchema.State.NORMAL,
                    menuShadowElevation = ElevationSchema.Dp(shadow)
                )
            )
            return onNode(isPopup()).captureToImage().toPixelMap()
        }

        val result = whenever { menu(0).sameAs(menu(12)) }

        then { assertFalse(result) }
    }
}
