package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.REQUIRED
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.container
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.isNotInteractive
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.place
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.plainText
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.PermanentNavigationDrawerTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class PermanentNavigationDrawerTileTest : PlatformUiTest() {

    private fun drawer(
        inside: List<TileSchema> = listOf(checkbox("inside")),
        content: List<TileSchema> = listOf(checkbox("main")),
        events: List<EventSchema> = emptyList(),
        sheet: Sheet = Sheet()
    ) = PermanentNavigationDrawerTileSchema(
        id = TILE, events = events.toPersistentList(), style = fixedStyle(600, 300), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, drawerContent = inside.toPersistentList(), content = content.toPersistentList(),
        drawerShape = sheet.shape, drawerContainerColor = sheet.container, drawerContentColor = sheet.content, drawerTonalElevation = sheet.elevation
    )

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { drawer().copy(visibility = it) }
    }

    @Test
    fun bothSidesAreColumnsOfLiveTiles() = tileScreenTest {
        bothSidesAreColumnsOfLiveTiles { inside, content -> drawer(inside, content) }
    }

    @Test
    fun theSheetLooksAsAsked() = tileScreenTest {
        theSheetLooksAsAsked(themeColor { surface }, squareByDefault = true) { drawer(inside = listOf(plainText("text")), sheet = it) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        whenever { show(decodeTile("""{"type":"PermanentNavigationDrawer",$REQUIRED,"drawerContent":[],"content":[]}""")) }

        then { node().assertExists() }
    }

    @Test
    fun theDrawerIsAlwaysBesideTheContentAndTellsNothing() = tileScreenTest {
        given {
            show(drawer(events = drawerListeners + gestures))
            assertTrue(isInView("inside"))
            assertEquals(252f, place("main").left)
        }

        whenever {
            node().assert(isNotInteractive).performTouchInput { swipe(Offset(500f, 250f), Offset(10f, 250f), durationMillis = 200) }
            waitForIdle()
        }

        then {
            assertEquals(252f, place("main").left)
            assertEquals(emptyList(), harness.ran)
        }
    }
}
