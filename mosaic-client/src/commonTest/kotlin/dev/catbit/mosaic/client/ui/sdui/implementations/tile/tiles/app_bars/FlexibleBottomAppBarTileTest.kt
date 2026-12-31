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
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
    fun theContentSharesTheWidthByWeight() = tileScreenTest {
        theRowSharesItsWidthByWeight(::bar)
    }

    @Test
    fun eachTileCanBeAlignedOnItsOwn() = tileScreenTest {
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
    fun eachArrangementPlacesTheContent() = tileScreenTest {
        val table = given {
            mapOf(
                ArrangementSchema.Horizontal.Start to listOf(0f, 40f),
                ArrangementSchema.Horizontal.End to listOf(320f, 360f),
                ArrangementSchema.Horizontal.SpacedBy(10, AlignmentSchema.Horizontal.Start) to listOf(0f, 50f),
                ArrangementSchema.HorizontalOrVertical.Center to listOf(160f, 200f),
                ArrangementSchema.HorizontalOrVertical.SpaceBetween to listOf(0f, 360f),
                ArrangementSchema.HorizontalOrVertical.SpaceAround to listOf(80f, 280f),
                ArrangementSchema.HorizontalOrVertical.SpaceEvenly to listOf(320 / 3f, 320 / 3f * 2 + 40),
                null to listOf(0f, 360f)
            )
        }

        forEachCase(table) { (arrangement, expected) ->
            whenever {
                show(bar(listOf(plainText("a", fixedStyle(40, 10)), plainText("b", fixedStyle(40, 10)))).copy(horizontalArrangement = arrangement, contentPadding = PaddingSchema(0, 0, 0, 0)))
            }

            then { listOf("a", "b").zip(expected).forEach { (id, left) -> assertEquals(left, place(id).left, 1f, id) } }
        }
    }

    @Test
    fun theExpandedHeightIsItsHeight() = tileScreenTest {
        val results = whenever { listOf(looks(bar()).height, looks(bar().copy(expandedHeight = 96)).height) }

        then { assertEquals(listOf(64, 96), results) }
    }

    @Test
    fun theContentPaddingIsAroundTheContent() = tileScreenTest {
        val start = given { bar(listOf(plainText("text", fixedStyle(20, 10)))).copy(horizontalArrangement = ArrangementSchema.Horizontal.Start) }

        given {
            show(start)
            assertEquals(16f, place("text").left)
        }

        whenever { show(start.copy(contentPadding = PaddingSchema(top = 0, end = 0, bottom = 0, start = 50))) }

        then { assertEquals(50f, place("text").left) }
    }

    @Test
    fun updateTilesReachesTheContent() = tileScreenTest {
        given { show(bar()) }

        whenever { update("checked" to true, id = "action") }

        then { node("action").assertIsOn() }
    }

    @Test
    fun onlyItsContentIsClickable() = tileScreenTest {
        onlyItsTilesAreClickable(bar().copy(events = barListeners), "action")
    }

    @Test
    fun theContainerAndTheContentTakeTheirColorsAndTheDefaultsAreTheThemes() = tileScreenTest {
        val text = given { bar(listOf(plainText("text"))) }

        given {
            assertSameColor(themeColor { surfaceContainer }, looks(text).at(4, 4), "the default container")
            assertSameColor(themeColor { onSurface }, textColor("text"), "the default content")
            assertSameColor(themeColor { primary }, looks(text.copy(containerColor = primary)).at(4, 4), "the container")
            assertSameColor(themeColor { onPrimary }, textColor("text"), "the content that goes with it")
        }

        whenever { show(text.copy(containerColor = surface, contentColor = red)) }

        then { assertEquals(redColor, textColor("text")) }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        whenever { show(decodeTile("""{"type":"FlexibleBottomAppBar",$REQUIRED,"content":[]}""")) }

        then { node().assertExists() }
    }
}
