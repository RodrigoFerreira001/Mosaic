package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.navigation

import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.REQUIRED
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.container
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.place
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.plainText
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.navigation.ModalNavigationDrawerTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

@OptIn(ExperimentalTestApi::class)
class ModalNavigationDrawerTileTest : PlatformUiTest() {

    private fun drawer(
        inside: List<TileSchema> = listOf(checkbox("inside")),
        content: List<TileSchema> = listOf(checkbox("main")),
        events: List<EventSchema> = emptyList(),
        sheet: Sheet = Sheet(),
        opened: Boolean? = true,
        gestures: Boolean? = null
    ) = ModalNavigationDrawerTileSchema(
        id = TILE, events = events.toPersistentList(), style = fixedStyle(600, 300), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, drawerContent = inside.toPersistentList(), content = content.toPersistentList(),
        drawerShape = sheet.shape, drawerContainerColor = sheet.container, drawerContentColor = sheet.content, drawerTonalElevation = sheet.elevation, opened = opened, gesturesEnabled = gestures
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
        theSheetLooksAsAsked(themeColor { surfaceContainerLow }, squareByDefault = false) { drawer(inside = listOf(plainText("text")), sheet = it) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        whenever { show(decodeTile("""{"type":"ModalNavigationDrawer",$REQUIRED,"drawerContent":[],"content":[]}""")) }

        then { node().assertExists() }
    }

    private fun openedIn(tile: TileSchema?) = (tile as ModalNavigationDrawerTileSchema).opened

    @Test
    fun theServerOpensAndClosesIt() = tileScreenTest {
        theServerOpensAndClosesTheDrawer { opened, events -> drawer(events = events, opened = opened) }
    }

    @Test
    fun aSwipeOpensAndClosesIt() = tileScreenTest {
        aSwipeOpensAndClosesTheDrawer(::openedIn) { opened, gestures -> drawer(events = drawerListeners, opened = opened, gestures = gestures) }
    }

    @Test
    fun anEventCanReopenIt() = tileScreenTest {
        anEventCanReopenTheDrawer(::openedIn) { drawer(events = it) }
    }

    @Test
    fun itSettlesWithoutAStepBack() = tileScreenTest {
        theDrawerSettlesWithoutAStepBack { drawer(events = drawerListeners, opened = it) }
    }

    @Test
    fun escapeAndDismissCloseItWithoutGestures() = tileScreenTest {
        escapeAndDismissCloseItWithoutGestures { drawer(events = drawerListeners, gestures = false) }
    }

    private suspend fun TileScreen.tapTheScrim(gestures: Boolean?) {
        show(drawer(events = drawerListeners, gestures = gestures))
        node().performTouchInput { click(Offset(550f, 150f)) }
        waitForIdle()
    }

    @Test
    fun aTapOnTheScrimClosesItUnlessTheGesturesAreOff() = tileScreenTest {
        forEachCase(mapOf(null to listOf("close"), true to listOf("close"), false to emptyList())) { (gestures, told) ->
            whenever { tapTheScrim(gestures) }

            then {
                assertEquals(told.isEmpty(), isInView("inside"))
                assertEquals(told, harness.ran)
            }
        }
    }

    @Test
    fun itSlidesOverTheContentUnderAScrim() = tileScreenTest {
        val scrim = given { ColorSchema.Hex("#FF0000") }

        given { show(drawer(opened = false)) }

        val still = given { place("main") }
        val plain = given { pixels().at(590, 290) }
        val closed = given { looks(drawer(opened = false).copy(scrimColor = scrim)).at(590, 290) }

        val (default, colored) = whenever { listOf(drawer(), drawer().copy(scrimColor = scrim)).map { looks(it).at(590, 290) } }

        then {
            assertEquals(still, place("main"))
            assertNotEquals(plain, default, "the default scrim")
            assertEquals(redColor, colored)
            assertEquals(plain, closed)
        }
    }
}
