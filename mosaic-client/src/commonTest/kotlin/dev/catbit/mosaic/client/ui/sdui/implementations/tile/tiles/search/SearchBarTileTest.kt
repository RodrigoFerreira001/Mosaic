package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.plainText
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.corner
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.shadowOf
import dev.catbit.mosaic.client.test.support.tapOutsidePopup
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.SearchBarTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SearchBarTileTest : PlatformUiTest() {

    private fun bar(events: List<EventSchema> = emptyList()) = SearchBarTileSchema(
        id = TILE, events = events.toPersistentList(), style = fixedStyle(width = 360), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE
    )

    private fun make(parts: SearchParts) = bar(parts.events).copy(
        query = parts.query, placeholder = parts.placeholder, leadingIcon = parts.leadingIcon, trailingIcon = parts.trailingIcon,
        clearIconStyle = parts.clearIconStyle, suggestions = parts.suggestions?.toPersistentList(), expanded = parts.expanded, visibility = parts.visibility
    )

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val square = ShapeSchema.Rectangle

    private fun query(tile: TileSchema?) = (tile as SearchBarTileSchema).query

    @Test
    fun whatIsTypedIsKeptAndTold() = tileScreenTest { typingIsKeptAndTold(::query, ::bar) }

    @Test
    fun fastTypingLosesNothing() = tileScreenTest { fastTypingLosesNothing(::query, ::bar) }

    @Test
    fun anEventCanCorrectWhatWasTyped() = tileScreenTest { anEventCanCorrectWhatWasTyped(::query, ::bar) }

    @Test
    fun theClearButtonEmptiesItAndTells() = tileScreenTest { clearingEmptiesAndTells(::query, ::bar) }

    @Test
    fun anEventCanAnswerTheClear() = tileScreenTest { anEventCanAnswerTheClear(::query, ::bar) }

    @Test
    fun theSlotsFollowTheQuery() = tileScreenTest { theSlotsFollowTheQuery(::make) }

    @Test
    fun eachClearIconStyleHasItsGlyph() = tileScreenTest { eachClearIconStyleHasItsGlyph(::make) }

    @Test
    fun theServerOpensAndClosesIt() = tileScreenTest { theServerOpensAndClosesIt(::make) }

    @Test
    fun theSuggestionsAreLiveTiles() = tileScreenTest { theSuggestionsAreLiveTiles(::make) }

    @Test
    fun theSearchKeyTellsTheQuery() = tileScreenTest { searchingTellsTheQuery(::make) }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAnEmptyClosedBar() = tileScreenTest { theShortestPayloadIsAnEmptyClosedBar("SearchBar") }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { make(SearchParts(visibility = it)) } }

    private fun TileScreen.isExpanded() = (harness.screen.find(TILE) as SearchBarTileSchema).expanded == true

    @Test
    fun focusingItOpensItAndSearchingClosesIt() = tileScreenTest {
        show(make(SearchParts(searchListeners, query = "abc", suggestions = twoSuggestions)))

        queryField().performClick()
        awaitUntil { isThere("first") }
        assertTrue(isExpanded())
        queryField().performImeAction()
        awaitUntil { !isThere("first") }

        assertFalse(isExpanded())
        assertEquals(listOf("collapse", "expand", "search"), harness.received.map { it.first }.sorted())
        assertEquals<Any?>("abc", harness.received.single { it.first == "search" }.second)
    }

    @Test
    fun goingBackClosesIt() = tileScreenTest {
        show(make(SearchParts(searchListeners, suggestions = twoSuggestions, expanded = true)))
        awaitUntil { isThere("first") }

        goBack()

        awaitUntil { !isThere("first") }
        assertFalse(isExpanded())
        assertEquals<List<Pair<String, Any?>>>(listOf("collapse" to null), harness.received)
    }

    @Test
    fun withoutSuggestionsItNeverOpens() = tileScreenTest {
        listOf(null, emptyList<TileSchema>()).forEach { none ->
            show(make(SearchParts(searchListeners, suggestions = none)))
            queryField().performClick()
            waitForIdle()
            assertFalse(isExpanded())

            update("expanded" to true)
            onAllNodes(isPopup()).assertCountEquals(0)
            assertEquals(emptyList(), harness.ran)
        }
    }

    @Test
    fun aTapOutsideClosesItSoonAfter() = tileScreenTest {
        show(make(SearchParts(searchListeners, suggestions = twoSuggestions, expanded = true)))

        tapOutsidePopup(Offset(700f, 600f))
        awaitUntil { !isExpanded() }
        waitForIdle()

        assertFalse(isThere("first"))
        assertEquals<List<Pair<String, Any?>>>(listOf("collapse" to null), harness.received)
    }

    @Test
    fun theDropdownIsAsWideAsTheFieldAndRightUnderIt() = tileScreenTest {
        show(bar().copy(suggestions = persistentListOf(fullWidth()), expanded = true))

        val field = node().fetchSemanticsNode()
        val first = node("wide").fetchSemanticsNode()
        assertEquals(360, first.size.width)
        assertEquals(Offset(0f, 56f), first.positionOnScreen - field.positionOnScreen)
        assertEquals(56, field.size.height)
    }

    private fun fullWidth() = checkbox("wide").copy(
        style = StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fixed(48)))
    )

    @Test
    fun theSurfaceTakesItsLooksAndTheDefaultsAreTheThemes() = tileScreenTest {
        val default = looks(bar())
        assertSameColor(themeColor { surfaceContainerHigh }, default.at(180, 6), "the default container")
        assertTrue(default.corner() > 8, "the default shape is round")

        val dressed = looks(
            bar().copy(containerColor = red, shape = square, border = BorderStrokeSchema(blue, 3))
        )
        assertEquals(redColor, dressed.at(180, 6))
        assertEquals(blueColor, dressed.at(0, 0))
        assertEquals(blueColor, dressed.at(180, 1))
    }

    @Test
    fun theTonalElevationTintsASurfaceColoredBar() = tileScreenTest {
        val surface = bar().copy(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE))

        assertFalse(looks(surface).at(180, 6) == looks(surface.copy(tonalElevation = ElevationSchema.Dp(12))).at(180, 6))
    }

    @Test
    fun theShadowElevationIsAShadow() = tileScreenTest {
        val small = bar().copy(style = fixedStyle(width = 160))
        assertEquals(0, shadowOf(small))
        assertTrue(shadowOf(small.copy(shadowElevation = ElevationSchema.Dp(8))) > 0)
    }

    @Test
    fun theContentColorIsTheOneOfTheSuggestions() = tileScreenTest {
        fun reds() = onNodeWithText("sug", useUnmergedTree = true).captureToImage().toPixelMap().let { map ->
            (0 until map.height).sumOf { y -> (0 until map.width).count { x -> map.at(x, y).let { it.red > 0.7f && it.green < 0.4f } } }
        }
        val open = bar().copy(suggestions = persistentListOf(plainText("sug")), expanded = true)

        show(open)
        assertEquals(0, reds())
        show(open.copy(contentColor = red))
        assertTrue(reds() > 0)
    }
}
