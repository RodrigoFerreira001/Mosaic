package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search

import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.assertSameColor
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.cornerOf
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.shadowOf
import dev.catbit.mosaic.client.test.support.tapOutsidePopup
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.ExpandedFullScreenSearchBarTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.yield
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ExpandedFullScreenSearchBarTileTest : PlatformUiTest() {

    private fun bar(events: List<EventSchema> = emptyList()) = ExpandedFullScreenSearchBarTileSchema(
        id = TILE, events = events.toPersistentList(), style = fixedStyle(width = 360), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE
    )

    private fun make(parts: SearchParts) = bar(parts.events).copy(
        query = parts.query, placeholder = parts.placeholder, leadingIcon = parts.leadingIcon, trailingIcon = parts.trailingIcon,
        clearIconStyle = parts.clearIconStyle, suggestions = parts.suggestions?.toPersistentList(), expanded = parts.expanded, visibility = parts.visibility
    )

    private val red = ColorSchema.Hex("#FF0000")
    private val blue = ColorSchema.Hex("#0000FF")
    private val square = ShapeSchema.Rectangle

    private fun query(tile: TileSchema?) = (tile as ExpandedFullScreenSearchBarTileSchema).query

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
    fun aPayloadWithOnlyTheRequiredFieldsIsAnEmptyClosedBar() = tileScreenTest { theShortestPayloadIsAnEmptyClosedBar("ExpandedFullScreenSearchBar") }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest { followsTheBaseContract { make(SearchParts(visibility = it)) } }

    private fun TileScreen.isExpanded() = (harness.screen.find(TILE) as ExpandedFullScreenSearchBarTileSchema).expanded == true

    @Test
    fun itTakesNothingWhileDisabled() = tileScreenTest { disabledTakesNothing { bar().copy(query = "a", enabled = it) } }

    @Test
    fun theContainerColorPaintsTheFieldAndWhatOpensUnderIt() = tileScreenTest {
        assertSameColor(themeColor { surfaceContainerHigh }, looks(bar()).at(180, 6), "the default container")
        assertEquals(redColor, looks(bar().copy(containerColor = red)).at(180, 6))
        assertEquals(redColor, looks(bar().copy(containerColor = red, enabled = false)).at(180, 6))

        show(bar().copy(containerColor = red, suggestions = persistentListOf(checkbox("wide").copy(style = fixedStyle(300, 100))), expanded = true))
        awaitUntil { isThere("wide") }
        assertEquals(redColor, pixels("wide").at(290, 90), "the open surface")
    }

    @Test
    fun focusingItOpensItAndSearchingKeepsItOpen() = tileScreenTest {
        show(make(SearchParts(searchListeners, query = "abc", suggestions = twoSuggestions)))

        queryField().performClick()
        awaitUntil { isThere("first") && isExpanded() }
        waitForIdle()
        queryField().performImeAction()
        waitForIdle()

        assertTrue(isExpanded())
        assertEquals<List<Pair<String, Any?>>>(listOf("expand" to null, "search" to "abc"), harness.received)
    }

    @Test
    fun goingBackClosesItUnlessItIsTurnedOff() = tileScreenTest {
        listOf(null, true).forEach { dismiss ->
            show(make(SearchParts(searchListeners, suggestions = twoSuggestions, expanded = true)).let { (it as ExpandedFullScreenSearchBarTileSchema).copy(dismissOnBackPress = dismiss) })
            awaitUntil { isThere("first") }
            goBack()
            awaitUntil { !isThere("first") }
            waitForIdle()
            assertFalse(isExpanded())
            assertEquals<List<Pair<String, Any?>>>(listOf("collapse" to null), harness.received)
        }

        show(make(SearchParts(suggestions = twoSuggestions, expanded = true)).let { (it as ExpandedFullScreenSearchBarTileSchema).copy(dismissOnBackPress = false) })
        awaitUntil { isThere("first") }
        goBack()
        waitForIdle()
        assertTrue(isThere("first"))
        assertTrue(isExpanded())
    }

    @Test
    fun whatIsTypedInTheOpenBarIsInTheClosedOne() = tileScreenTest {
        show(make(SearchParts(suggestions = twoSuggestions, expanded = true)))
        awaitUntil { isThere("first") }
        queryField().performTextInput("abc")
        waitForIdle()

        update("expanded" to false)
        awaitUntil { !isThere("first") }

        assertEquals("abc", shownQuery())
        assertEquals("abc", query(harness.screen.find(TILE)))
    }

    @Test
    fun theOpenBarCoversTheScreen() = tileScreenTest {
        val wide = StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fixed(48)))
        show(bar().copy(suggestions = persistentListOf(checkbox("wide").copy(style = wide)), expanded = true))
        awaitUntil { isThere("wide") }
        waitForIdle()

        assertTrue(node("wide").fetchSemanticsNode().size.width > 900)
    }

    @Test
    fun theCollapsedShapeCutsTheClosedBar() = tileScreenTest {
        assertTrue(looks(bar().copy(containerColor = red)).cornerOf(redColor) > 8)
        assertEquals(0, looks(bar().copy(containerColor = red, collapsedShape = square)).cornerOf(redColor))
    }

    @Test
    fun theElevationsAreAShadowAndATint() = tileScreenTest {
        val small = bar().copy(style = fixedStyle(width = 160), containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE))
        assertEquals(0, shadowOf(small))
        assertTrue(shadowOf(small.copy(shadowElevation = ElevationSchema.Dp(8))) > 0)

        val tinted = bar().copy(tonalElevation = ElevationSchema.Dp(12))
        assertEquals(redColor, looks(tinted.copy(containerColor = red)).at(180, 6), "only a surface colored bar is tinted")
    }

    @Test
    fun aTapOnItsEmptyAreaIsNotOutsideIt() = tileScreenTest {
        listOf(null, true, false).forEach { dismiss ->
            show(bar().copy(suggestions = twoSuggestions.toPersistentList(), expanded = true, dismissOnClickOutside = dismiss))
            awaitUntil { isThere("first") }

            tapOutsidePopup(Offset(700f, 600f))
            waitForIdle()

            assertTrue(isThere("first"), "$dismiss")
            assertTrue(isExpanded(), "$dismiss")
        }
    }

    @Test
    fun escapeOnTheFieldClosesItUnlessBackIsTurnedOff() = tileScreenTest {
        listOf(null, true, false).forEach { dismiss ->
            show(bar().copy(suggestions = twoSuggestions.toPersistentList(), expanded = true, dismissOnBackPress = dismiss))
            awaitUntil { isThere("first") }

            queryField().performKeyInput { pressKey(Key.Escape) }
            waitForIdle()

            assertEquals(dismiss == false, isThere("first"), "$dismiss")
            assertEquals(dismiss == false, isExpanded(), "$dismiss")
        }
    }

    /** The letters are typed at every point of two frames, so that one falls between the bar getting a late query and using it. */
    @Test
    fun aLateQueryDoesNotUndoWhatWasTypedAfterIt() = tileScreenTest {
        for (wait in 0L..34L) {
            show(bar())
            queryField().performClick()
            waitForIdle()
            val insert = checkNotNull(queryField().fetchSemanticsNode().config[SemanticsActions.InsertTextAtCursor].action)

            mainClock.autoAdvance = false
            runOnUiThread { insert(AnnotatedString("a")) }
            val typing = CoroutineScope(StandardTestDispatcher(mainClock.scheduler)).launch {
                delay(wait)
                insert(AnnotatedString("b"))
                yield()
                insert(AnnotatedString("c"))
            }
            repeat(5) { mainClock.advanceTimeByFrame() }
            assertTrue(typing.isCompleted)
            mainClock.autoAdvance = true
            waitForIdle()

            assertEquals("abc", shownQuery(), "typed $wait ms after the first letter")
            assertEquals("abc", query(harness.screen.find(TILE)), "typed $wait ms after the first letter")
        }
    }

    @Test
    fun theServerCanWriteAgainWhatWasTypedBefore() = tileScreenTest {
        show(bar())
        queryField().performClick()
        waitForIdle()
        listOf("a", "b").forEach {
            queryField().performTextInput(it)
            waitForIdle()
        }

        listOf("a", "ab", "", "a").forEach {
            update("query" to it)
            assertEquals(it, shownQuery())
        }
    }
}
