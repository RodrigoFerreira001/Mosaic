package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars

import androidx.compose.foundation.layout.width
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.label
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.plainText
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.BottomAppBarTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class BottomAppBarTileTest : PlatformUiTest() {

    private fun bar(actions: List<TileSchema> = listOf(checkbox("action"))) = BottomAppBarTileSchema(
        id = TILE, events = null, style = fixedStyle(width = 400), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, actions = actions.toPersistentList()
    )

    @Test
    fun theActionsShareTheWidthByWeight() = tileScreenTest {
        theRowSharesItsWidthByWeight(::bar)
    }

    @Test
    fun eachActionCanBeAlignedOnItsOwn() = tileScreenTest {
        theRowAlignsEachTile(::bar)
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { bar().copy(visibility = it) }
    }

    private val red = ColorSchema.Hex("#FF0000")
    private val surface = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)
    private val primary = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY)

    private fun TileScreen.textColor(text: String) = label(text).layoutInput.style.color

    @Test
    fun theActionsStartItAndTheFloatingButtonEndsIt() = tileScreenTest {
        whenever { show(bar(listOf(checkbox("one"), checkbox("two"))).copy(floatingActionButton = checkbox("fab"))) }

        then {
            assertTrue(place("one").left < 20 && place("two").left >= place("one").right)
            assertTrue(place("fab").right > 370, "${place("fab")}")
        }
    }

    @Test
    fun updateTilesReachesTheActionsAndTheFloatingButton() = tileScreenTest {
        given { show(bar().copy(floatingActionButton = checkbox("fab"))) }

        forEachCase(listOf("action", "fab")) { slot ->
            given { node(slot).assertIsOff() }

            whenever { update("checked" to true, id = slot) }

            then { node(slot).assertIsOn() }
        }
    }

    @Test
    fun onlyItsActionsAreClickable() = tileScreenTest {
        onlyItsTilesAreClickable(bar().copy(events = barListeners), "action")
    }

    @Test
    fun theContainerAndTheContentTakeTheirColorsAndTheDefaultsAreTheThemes() = tileScreenTest {
        val text = given { bar(listOf(plainText("text"))) }

        given {
            assertSameColor(themeColor { surfaceContainer }, looks(text).at(300, 4), "the default container")
            assertSameColor(themeColor { onSurface }, textColor("text"), "the default content")
            assertSameColor(themeColor { primary }, looks(text.copy(containerColor = primary)).at(300, 4), "the container")
            assertSameColor(themeColor { onPrimary }, textColor("text"), "the content that goes with it")
        }

        whenever { show(text.copy(containerColor = primary, contentColor = red)) }

        then { assertEquals(redColor, textColor("text")) }
    }

    @Test
    fun theTonalElevationTintsOnlyASurfaceColoredBar() = tileScreenTest {
        val raised = given { bar().copy(tonalElevation = ElevationSchema.Dp(12)) }

        val (flat, tinted, colored) = whenever {
            listOf(bar().copy(containerColor = surface), raised.copy(containerColor = surface), raised.copy(containerColor = red)).map { looks(it).at(300, 4) }
        }

        then {
            assertNotEquals(flat, tinted)
            assertEquals(redColor, colored)
        }
    }

    @Test
    fun theContentPaddingReplacesTheDefaultOne() = tileScreenTest {
        fun TileScreen.padded(start: Int, top: Int) = bar().copy(contentPadding = PaddingSchema(top = top, end = 0, bottom = 0, start = start))

        given { show(padded(0, 0)) }

        val none = given { place("action").topLeft }

        whenever { show(padded(60, 10)) }

        then {
            assertEquals(60f, place("action").left - none.x)
            assertTrue(place("action").top > none.y)
        }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        whenever { show(decodeTile("""{"type":"BottomAppBar",$REQUIRED,"actions":[]}""")) }

        then { node().assertExists() }
    }
}
