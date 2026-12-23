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
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class BottomAppBarTileTest : PlatformUiTest() {

    private fun bar(actions: List<TileSchema> = listOf(checkbox("action"))) = BottomAppBarTileSchema(
        id = TILE, events = null, style = fixedStyle(width = 400), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, actions = actions.toPersistentList()
    )

    @Test
    fun theActionsShareTheWidthByWeight() = tileScreenTest { theRowSharesItsWidthByWeight(::bar) }

    @Test
    fun eachActionCanBeAlignedOnItsOwn() = tileScreenTest { theRowAlignsEachTile(::bar) }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { bar().copy(visibility = it) } }

    private val red = ColorSchema.Hex("#FF0000")
    private val surface = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)
    private val primary = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY)

    private fun TileScreen.textColor(text: String) = label(text).layoutInput.style.color

    @Test
    fun theActionsStartItAndTheFloatingButtonEndsIt() = tileScreenTest {
        show(bar(listOf(checkbox("one"), checkbox("two"))).copy(floatingActionButton = checkbox("fab")))

        assertTrue(place("one").left < 20 && place("two").left >= place("one").right)
        assertTrue(place("fab").right > 370, "${place("fab")}")
    }

    @Test
    fun updateTilesReachesTheActionsAndTheFloatingButton() = tileScreenTest {
        show(bar().copy(floatingActionButton = checkbox("fab")))

        listOf("action", "fab").forEach {
            node(it).assertIsOff()
            update("checked" to true, id = it)
            node(it).assertIsOn()
        }
    }

    @Test
    fun onlyItsActionsAreClickable() = tileScreenTest { onlyItsTilesAreClickable(bar().copy(events = barListeners), "action") }

    @Test
    fun theContainerAndTheContentTakeTheirColorsAndTheDefaultsAreTheThemes() = tileScreenTest {
        val text = bar(listOf(plainText("text")))
        assertSameColor(themeColor { surfaceContainer }, looks(text).at(300, 4), "the default container")
        assertSameColor(themeColor { onSurface }, textColor("text"), "the default content")

        assertSameColor(themeColor { primary }, looks(text.copy(containerColor = primary)).at(300, 4), "the container")
        assertSameColor(themeColor { onPrimary }, textColor("text"), "the content that goes with it")
        show(text.copy(containerColor = primary, contentColor = red))
        assertEquals(redColor, textColor("text"))
    }

    @Test
    fun theTonalElevationTintsOnlyASurfaceColoredBar() = tileScreenTest {
        val raised = bar().copy(tonalElevation = ElevationSchema.Dp(12))
        assertFalse(looks(bar().copy(containerColor = surface)).at(300, 4) == looks(raised.copy(containerColor = surface)).at(300, 4))
        assertEquals(redColor, looks(raised.copy(containerColor = red)).at(300, 4))
    }

    @Test
    fun theContentPaddingReplacesTheDefaultOne() = tileScreenTest {
        fun padded(start: Int, top: Int) = bar().copy(contentPadding = PaddingSchema(top = top, end = 0, bottom = 0, start = start))
        show(padded(0, 0))
        val none = place("action").topLeft
        show(padded(60, 10))

        assertEquals(60f, place("action").left - none.x)
        assertTrue(place("action").top > none.y)
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        show(decodeTile("""{"type":"BottomAppBar",$REQUIRED,"actions":[]}"""))
        node().assertExists()
    }
}
