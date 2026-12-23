package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search

import androidx.compose.foundation.layout.width
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.cornerOf
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.shadowOf
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.DockedSearchBarTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DockedSearchBarTileTest : PlatformUiTest() {

    private fun bar(events: List<EventSchema> = emptyList()) = DockedSearchBarTileSchema(
        id = TILE, events = events.toPersistentList(), style = fixedStyle(width = 360), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE
    )

    private fun make(parts: SearchParts) = bar(parts.events).copy(
        query = parts.query, placeholder = parts.placeholder, leadingIcon = parts.leadingIcon, trailingIcon = parts.trailingIcon,
        clearIconStyle = parts.clearIconStyle, suggestions = parts.suggestions?.toPersistentList(), expanded = parts.expanded, visibility = parts.visibility
    )

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val square = ShapeSchema.Rectangle

    private fun query(tile: TileSchema?) = (tile as DockedSearchBarTileSchema).query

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
    fun aPayloadWithOnlyTheRequiredFieldsIsAnEmptyClosedBar() = tileScreenTest { theShortestPayloadIsAnEmptyClosedBar("DockedSearchBar") }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { make(SearchParts(visibility = it)) } }

    private fun TileScreen.isExpanded() = (harness.screen.find(TILE) as DockedSearchBarTileSchema).expanded == true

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
    fun itTakesNothingWhileDisabled() = tileScreenTest { disabledTakesNothing { bar().copy(query = "a", enabled = it) } }

    @Test
    fun theContainerColorPaintsTheFieldAndWhatOpensUnderIt() = tileScreenTest {
        assertSameColor(themeColor { surfaceContainerHigh }, looks(bar()).at(180, 6), "the default container")
        assertEquals(redColor, looks(bar().copy(containerColor = red)).at(180, 6))
        assertEquals(redColor, looks(bar().copy(containerColor = red, enabled = false)).at(180, 6))

        val open = looks(bar().copy(style = wrapStyle, containerColor = red, expanded = true))
        assertEquals(redColor, open.at(180, open.height - 20), "the panel")
    }

    @Test
    fun itOpensEvenWithoutSuggestions() = tileScreenTest {
        show(make(SearchParts(searchListeners)))

        queryField().performClick()
        waitForIdle()

        assertTrue(isExpanded())
        assertEquals<List<Pair<String, Any?>>>(listOf("expand" to null), harness.received)
    }

    @Test
    fun theDividerIsBetweenTheFieldAndThePanel() = tileScreenTest {
        val open = looks(bar().copy(style = wrapStyle, expanded = true, dividerColor = red, containerColor = blue))
        val fieldEnd = queryField().fetchSemanticsNode().size.height
        assertEquals(listOf(0, fieldEnd, open.width - 1, fieldEnd), open.boundsOf(redColor))
        assertTrue(open.height > fieldEnd + 1)

        assertNull(looks(bar().copy(style = wrapStyle, expanded = false, dividerColor = red)).boundsOf(redColor))
    }

    @Test
    fun theShapeCutsTheBar() = tileScreenTest {
        assertTrue(looks(bar().copy(containerColor = red)).cornerOf(redColor) > 8)
        assertEquals(0, looks(bar().copy(containerColor = red, shape = square)).cornerOf(redColor))
    }

    @Test
    fun theElevationsAreAShadowAndATint() = tileScreenTest {
        val small = bar().copy(style = fixedStyle(width = 160), containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE))
        assertEquals(0, shadowOf(small))
        assertTrue(shadowOf(small.copy(shadowElevation = ElevationSchema.Dp(8))) > 0)

        val tinted = bar().copy(tonalElevation = ElevationSchema.Dp(12))
        assertEquals(redColor, looks(tinted.copy(containerColor = red)).at(180, 6), "only a surface colored bar is tinted")
    }
}
