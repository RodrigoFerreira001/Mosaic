package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars

import androidx.compose.foundation.layout.width
import androidx.compose.ui.test.ExperimentalTestApi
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
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.FlexibleBottomAppBarTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.update
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FlexibleBottomAppBarTileTest : PlatformUiTest() {

    private fun bar(content: List<TileSchema> = listOf(checkbox("action"))) = FlexibleBottomAppBarTileSchema(
        id = TILE, events = null, style = fixedStyle(width = 400), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, content = content.toPersistentList()
    )

    @Test
    fun theContentSharesTheWidthByWeight() = tileScreenTest { theRowSharesItsWidthByWeight(::bar) }

    @Test
    fun eachTileCanBeAlignedOnItsOwn() = tileScreenTest { theRowAlignsEachTile(::bar) }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { bar().copy(visibility = it) } }

    private val red = ColorSchema.Hex("#FF0000")
    private val surface = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)
    private val primary = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY)

    private fun TileScreen.textColor(text: String) = label(text).layoutInput.style.color

    @Test
    fun eachArrangementPlacesTheContent() = tileScreenTest {
        suspend fun lefts(arrangement: ArrangementSchema.Horizontal?): List<Int> {
            show(bar(listOf(plainText("a", fixedStyle(40, 10)), plainText("b", fixedStyle(40, 10)))).copy(horizontalArrangement = arrangement, contentPadding = PaddingSchema(0, 0, 0, 0)))
            return listOf(place("a").left.toInt(), place("b").left.toInt())
        }

        assertEquals(listOf(0, 40), lefts(ArrangementSchema.Horizontal.Start))
        assertEquals(listOf(320, 360), lefts(ArrangementSchema.Horizontal.End))
        assertEquals(listOf(0, 50), lefts(ArrangementSchema.Horizontal.SpacedBy(10, AlignmentSchema.Horizontal.Start)))
        assertEquals(listOf(160, 200), lefts(ArrangementSchema.HorizontalOrVertical.Center))
        assertEquals(listOf(0, 360), lefts(ArrangementSchema.HorizontalOrVertical.SpaceBetween))
        assertEquals(listOf(80, 280), lefts(ArrangementSchema.HorizontalOrVertical.SpaceAround))
        lefts(ArrangementSchema.HorizontalOrVertical.SpaceEvenly).zip(listOf(320 / 3f, 320 / 3f * 2 + 40)).forEach { (left, expected) -> assertEquals(expected, left.toFloat(), 1f) }
        assertEquals(listOf(0, 360), lefts(null), "the default spreads them")
    }

    @Test
    fun theExpandedHeightIsItsHeight() = tileScreenTest {
        assertEquals(64, looks(bar()).height)
        assertEquals(96, looks(bar().copy(expandedHeight = 96)).height)
    }

    @Test
    fun theContentPaddingIsAroundTheContent() = tileScreenTest {
        val start = bar(listOf(plainText("text", fixedStyle(20, 10)))).copy(horizontalArrangement = ArrangementSchema.Horizontal.Start)
        show(start)
        assertEquals(16f, place("text").left)
        show(start.copy(contentPadding = PaddingSchema(top = 0, end = 0, bottom = 0, start = 50)))
        assertEquals(50f, place("text").left)
    }

    @Test
    fun updateTilesReachesTheContent() = tileScreenTest {
        show(bar())
        update("checked" to true, id = "action")
        node("action").assertIsOn()
    }

    @Test
    fun onlyItsContentIsClickable() = tileScreenTest { onlyItsTilesAreClickable(bar().copy(events = barListeners), "action") }

    @Test
    fun theContainerAndTheContentTakeTheirColorsAndTheDefaultsAreTheThemes() = tileScreenTest {
        val text = bar(listOf(plainText("text")))
        assertSameColor(themeColor { surfaceContainer }, looks(text).at(4, 4), "the default container")
        assertSameColor(themeColor { onSurface }, textColor("text"), "the default content")

        assertSameColor(themeColor { primary }, looks(text.copy(containerColor = primary)).at(4, 4), "the container")
        assertSameColor(themeColor { onPrimary }, textColor("text"), "the content that goes with it")
        show(text.copy(containerColor = surface, contentColor = red))
        assertEquals(redColor, textColor("text"))
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        show(decodeTile("""{"type":"FlexibleBottomAppBar",$REQUIRED,"content":[]}"""))
        node().assertExists()
    }
}
