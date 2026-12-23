package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onAllNodesWithTag
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.eachColorPaintsOnlyItsPart
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.plainText
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TopAppBarColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TopAppBarTileTest : PlatformUiTest() {

    private fun bar(actions: List<TileSchema>? = null) = TopAppBarTileSchema(
        id = TILE, events = null, style = fixedStyle(width = 400), searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, title = checkbox("title"), actions = actions?.toPersistentList()
    )

    @Test
    fun theActionsShareTheWidthByWeight() = tileScreenTest { theRowSharesItsWidthByWeight(::bar) }

    @Test
    fun eachActionCanBeAlignedOnItsOwn() = tileScreenTest { theRowAlignsEachTile(::bar) }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { bar().copy(visibility = it) } }

    private val red = ColorSchema.Hex("#FF0000")

    private fun TileScreen.textColor(tag: String) = mutableListOf<TextLayoutResult>().also {
        onAllNodesWithTag(tag, useUnmergedTree = true).onLast().fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(it)
    }.first().layoutInput.style.color

    private val styles = TopAppBarTileSchema.TopAppBarStyle.entries
    private val small = listOf(TopAppBarTileSchema.TopAppBarStyle.DEFAULT, TopAppBarTileSchema.TopAppBarStyle.CENTER_ALIGNED)

    /** A bar whose slots are texts named after them, 40 dp wide. */
    private fun texts(style: TopAppBarTileSchema.TopAppBarStyle = TopAppBarTileSchema.TopAppBarStyle.DEFAULT, subtitle: Boolean = false) = bar(listOf(slot("action"))).copy(
        title = slot("title"), navigationIcon = slot("navigation"), subtitle = slot("subtitle").takeIf { subtitle }, barStyle = style
    )

    private fun slot(name: String) = plainText(name, fixedStyle(width = 40, height = 12))

    @Test
    fun eachStylePlacesTheTitleAndKeepsTheOtherSlotsAtTheSides() = tileScreenTest {
        styles.forEach { style ->
            show(texts(style))
            val title = place("title")
            assertTrue(place("navigation").right <= 60 && place("action").left >= 340, "$style")
            when (style) {
                TopAppBarTileSchema.TopAppBarStyle.DEFAULT -> assertTrue(title.left < 80, "$style $title")
                TopAppBarTileSchema.TopAppBarStyle.CENTER_ALIGNED -> assertEquals(200f, title.center.x, 1f, "$style")
                else -> assertTrue(title.left < 40 && title.top > place("navigation").bottom, "$style $title")
            }
        }
    }

    @Test
    fun theTitleIsFoundOnceByItsId() = tileScreenTest {
        styles.forEach { style ->
            show(texts(style))
            onAllNodesWithTag("title").assertCountEquals(1)
        }
    }

    @Test
    fun eachStyleHasItsHeightsAndTakesAnother() = tileScreenTest {
        val defaults = styles.map { looks(texts(it)).height }
        assertEquals(listOf(64, 64, 112, 152), defaults)
        styles.forEach { style -> assertEquals(200, looks(texts(style).copy(expandedHeight = 200)).height, "$style") }
        styles.forEachIndexed { index, style ->
            assertEquals(defaults[index], looks(texts(style).copy(collapsedHeight = 30)).height, "$style is not collapsed")
        }
    }

    @Test
    fun theContentPaddingIsOnlyForTheSmallBars() = tileScreenTest {
        styles.forEach { style ->
            show(texts(style))
            val before = place("navigation").left
            show(texts(style).copy(contentPadding = PaddingSchema(top = 0, end = 0, bottom = 0, start = 50)))
            assertEquals(style in small, place("navigation").left > before + 30, "$style")
        }
    }

    @Test
    fun theSubtitleIsUnderTheTitleOfTheDefaultBarOnly() = tileScreenTest {
        styles.forEach { style ->
            show(texts(style, subtitle = true))
            val isDefault = style == TopAppBarTileSchema.TopAppBarStyle.DEFAULT
            assertEquals(isDefault, onAllNodesWithTag("subtitle", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(), "$style")
            if (isDefault) assertTrue(place("subtitle").top >= place("title").bottom)
        }
    }

    @Test
    fun theTitleAlignmentMovesTheTitleOfTheDefaultBar() = tileScreenTest {
        suspend fun left(alignment: AlignmentSchema.Horizontal?, subtitle: Boolean = false): Float {
            show(texts(subtitle = subtitle).copy(titleHorizontalAlignment = alignment))
            return place("title").left
        }
        val start = left(AlignmentSchema.Horizontal.Start)
        assertEquals(left(null, subtitle = true), start)
        assertTrue(left(AlignmentSchema.Horizontal.Center) > start + 60)
        assertTrue(left(AlignmentSchema.Horizontal.End) > left(AlignmentSchema.Horizontal.Center))
    }

    @Test
    fun eachColorPaintsOnlyItsSlotInEveryStyle() = tileScreenTest {
        val withSubtitle = setOf(TopAppBarTileSchema.TopAppBarStyle.DEFAULT)
        val all = styles.toSet()
        eachColorPaintsOnlyItsPart(
            states = styles,
            reds = listOf(
                RedColor("containerColor", TopAppBarColorsSchema(containerColor = red), setOf("container"), all),
                RedColor("scrolledContainerColor", TopAppBarColorsSchema(scrolledContainerColor = red), emptySet(), all),
                RedColor("navigationIconContentColor", TopAppBarColorsSchema(navigationIconContentColor = red), setOf("navigation"), all),
                RedColor("titleContentColor", TopAppBarColorsSchema(titleContentColor = red), setOf("title"), all),
                RedColor("actionIconContentColor", TopAppBarColorsSchema(actionIconContentColor = red), setOf("action"), all),
                RedColor("subtitleContentColor", TopAppBarColorsSchema(subtitleContentColor = red), setOf("subtitle"), withSubtitle)
            ),
            partsShown = {
                val names = listOf("navigation", "title", "action", "subtitle").filter { onAllNodesWithTag(it, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
                names.associateWith { textColor(it) } + ("container" to pixels().at(200, 2))
            }
        ) { style, colors -> texts(style, subtitle = true).copy(colors = colors) }
    }

    @Test
    fun updateTilesReachesEverySlot() = tileScreenTest {
        show(bar(listOf(checkbox("action"))).copy(navigationIcon = checkbox("navigation"), subtitle = checkbox("subtitle"), expandedHeight = 200))

        listOf("title", "navigation", "action", "subtitle").forEach {
            node(it).assertIsOff()
            update("checked" to true, id = it)
            node(it).assertIsOn()
        }
    }

    @Test
    fun onlyItsSlotsAreClickable() = tileScreenTest { onlyItsTilesAreClickable(bar(listOf(checkbox("action"))).copy(events = barListeners), "action") }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsADefaultBar() = tileScreenTest {
        assertEquals(64, looks(decodeTile("""{"type":"TopAppBar",$REQUIRED,"title":{"type":"FlexibleBottomAppBar","content":[],${REQUIRED.replace("tile", "title")}}}""")).height)
    }
}
