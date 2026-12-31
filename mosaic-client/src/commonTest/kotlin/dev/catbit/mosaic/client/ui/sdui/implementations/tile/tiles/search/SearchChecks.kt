package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search

import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update.UpdateData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.SearchBarTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.TestCase
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** The field of the bar; when it is open over the screen, the one of the surface on top. */
@OptIn(ExperimentalTestApi::class)
fun TileScreen.queryField() = onAllNodes(hasSetTextAction(), useUnmergedTree = true).onLast()

/** What the user reads in the field of the bar. */
@OptIn(ExperimentalTestApi::class)
fun TileScreen.shownQuery(): String = queryField().fetchSemanticsNode().config[SemanticsProperties.EditableText].text

/** An `UpdateTiles` on [trigger] that writes [query] in the bar, as a server that corrects what was typed. */
fun writesQuery(trigger: EventTrigger, query: String) =
    UpdateTilesEventSchema("write", trigger, null, persistentListOf(Update(TILE, UpdateData.Inline(mapOf("query" to query)))))

/** Every keystroke is shown, kept by the holder ([queryOf]) and told once, with the new text. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.typingIsKeptAndTold(queryOf: (TileSchema?) -> String, make: (List<EventSchema>) -> TileSchema) {
    given {
        show(make(listOf(listener("changed", EventTriggers.onQueryChanged()))))
        queryField().performClick()
        waitForIdle()
    }

    whenever {
        listOf("a", "b", "c").forEach { letter ->
            queryField().performTextInput(letter)
            waitForIdle()
        }
    }

    then {
        assertEquals("abc", shownQuery())
        assertEquals("abc", queryOf(harness.screen.find(TILE)))
        assertEquals<List<Pair<String, Any?>>>(listOf("changed" to "a", "changed" to "ab", "changed" to "abc"), harness.received)
    }
}

/** Nothing typed is lost when two keystrokes come before the next frame. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.fastTypingLosesNothing(queryOf: (TileSchema?) -> String, make: (List<EventSchema>) -> TileSchema) {
    given {
        show(make(emptyList()))
        queryField().performClick()
        waitForIdle()
    }

    whenever {
        mainClock.autoAdvance = false
        "mosaic".forEach { letter -> queryField().performTextInput(letter.toString()) }
        mainClock.autoAdvance = true
        waitForIdle()
    }

    then {
        assertEquals("mosaic", shownQuery())
        assertEquals("mosaic", queryOf(harness.screen.find(TILE)))
    }
}

/** An event of `OnQueryChanged` has the last word about what is in the field. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.anEventCanCorrectWhatWasTyped(queryOf: (TileSchema?) -> String, make: (List<EventSchema>) -> TileSchema) {
    given {
        show(make(listOf(writesQuery(EventTriggers.onQueryChanged(), "fixed"))))
        queryField().performClick()
        waitForIdle()
    }

    whenever {
        queryField().performTextInput("a")
        waitForIdle()
    }

    then {
        assertEquals("fixed", queryOf(harness.screen.find(TILE)))
        assertEquals("fixed", shownQuery())
    }
}

/** The clear button empties the field and tells `OnQueryCleared`, then `OnQueryChanged` with an empty text. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.clearingEmptiesAndTells(queryOf: (TileSchema?) -> String, make: (List<EventSchema>) -> TileSchema) {
    case("the server writes a query") {
        given { show(make(listOf(listener("cleared", EventTriggers.onQueryCleared()), listener("changed", EventTriggers.onQueryChanged())))) }

        whenever { update("query" to "abc") }

        then {
            assertEquals("abc", shownQuery())
            assertEquals(emptyList(), harness.ran, "a query written by the server is not told")
        }
    }

    case("the user clears it") {
        whenever {
            awaitClearButton()
            clearButtons().onFirst().performClick()
            waitForIdle()
        }

        then {
            assertEquals("", shownQuery())
            assertEquals("", queryOf(harness.screen.find(TILE)))
            assertEquals<List<Pair<String, Any?>>>(listOf("cleared" to null, "changed" to ""), harness.received)
        }
    }
}

/** An event of `OnQueryCleared` has the last word about what is left in the field. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.anEventCanAnswerTheClear(queryOf: (TileSchema?) -> String, make: (List<EventSchema>) -> TileSchema) {
    given {
        show(make(listOf(writesQuery(EventTriggers.onQueryCleared(), "restored"))))
        update("query" to "abc")
    }

    whenever {
        awaitClearButton()
        clearButtons().onFirst().performClick()
        waitForIdle()
    }

    then {
        assertEquals("restored", queryOf(harness.screen.find(TILE)))
        assertEquals("restored", shownQuery())
    }
}

/** The parts every search bar has, for the checks that all of them go through. */
data class SearchParts(
    val events: List<EventSchema> = emptyList(),
    val query: String = "",
    val placeholder: String? = null,
    val leadingIcon: TileSchema? = null,
    val trailingIcon: TileSchema? = null,
    val clearIconStyle: SearchBarTileSchema.Style = SearchBarTileSchema.Style.OUTLINED,
    val suggestions: List<TileSchema>? = null,
    val expanded: Boolean? = null,
    val visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
)

/** Every trigger a search bar fires, each heard by a listener named after it. */
val searchListeners = listOf(
    listener("changed", EventTriggers.onQueryChanged()), listener("cleared", EventTriggers.onQueryCleared()),
    listener("search", EventTriggers.onSearch()), listener("expand", EventTriggers.onSearchBarExpand()),
    listener("collapse", EventTriggers.onSearchBarCollapse())
)

/** Two suggestions; a tap on the first is told as "picked". */
val twoSuggestions = listOf(checkbox("first", events = listOf(listener("picked", EventTriggers.onCheckChanged()))), checkbox("second"))

@OptIn(ExperimentalTestApi::class)
fun TileScreen.isThere(tag: String) = onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

@OptIn(ExperimentalTestApi::class)
fun TileScreen.clearButtons() = onAllNodesWithContentDescription("Clear icon", useUnmergedTree = true)

/** On the web the description of the button is loaded after it is on. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.awaitClearButton() = awaitUntil { clearButtons().fetchSemanticsNodes().isNotEmpty() }

/** The placeholder and the trailing tile give way to the clear button once there is text; the leading tile stays. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.theSlotsFollowTheQuery(make: (SearchParts) -> TileSchema) {
    fun TileScreen.places() = listOf(isThere("leading"), onAllNodesWithText("Hint", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(), isThere("trailing"))

    fun TileScreen.x(tag: String) = node(tag).fetchSemanticsNode().boundsInRoot.center.x

    case("without a query") {
        whenever { show(make(SearchParts(placeholder = "Hint", leadingIcon = checkbox("leading"), trailingIcon = checkbox("trailing")))) }

        then {
            assertEquals(listOf(true, true, true), places())
            clearButtons().assertCountEquals(0)
            assertTrue(x("leading") < 60 && x("trailing") > 300, "${x("leading")} ${x("trailing")}")
        }
    }

    case("with a query") {
        whenever { update("query" to "a") }

        then {
            assertEquals(listOf(true, false, false), places())
            awaitClearButton()
            clearButtons().assertCountEquals(1)
        }
    }

    case("without a query again") {
        whenever { update("query" to "") }

        then {
            assertEquals(listOf(true, true, true), places())
            clearButtons().assertCountEquals(0)
        }
    }

    case("without slots") {
        whenever { show(make(SearchParts())) }

        then { assertEquals(listOf(false, false, false), places()) }
    }
}

/** The clear glyph is drawn in the style that is asked for; the outlined and the sharp one are the same drawing in the font. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.eachClearIconStyleHasItsGlyph(make: (SearchParts) -> TileSchema) {
    suspend fun TileScreen.glyph(style: SearchBarTileSchema.Style): PixelMap {
        show(make(SearchParts(query = "a", clearIconStyle = style)))
        awaitClearButton()
        return clearButtons().onFirst().captureToImage().toPixelMap()
    }

    val rounded = whenever { glyph(SearchBarTileSchema.Style.ROUNDED) }

    then {
        assertFalse(rounded.sameAs(glyph(SearchBarTileSchema.Style.OUTLINED)))
        assertFalse(rounded.sameAs(glyph(SearchBarTileSchema.Style.SHARP)))
    }
}

/** Opening and closing with `UpdateTiles` shows and hides the suggestions and tells each change once. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.theServerOpensAndClosesIt(make: (SearchParts) -> TileSchema) {
    case("at first") {
        whenever { show(make(SearchParts(searchListeners, suggestions = twoSuggestions))) }

        then {
            assertFalse(isThere("first"))
            assertEquals(emptyList(), harness.ran, "the first display tells nothing")
        }
    }

    case("the server opens it") {
        whenever {
            update("expanded" to true)
            awaitUntil { isThere("first") && isThere("second") }
            update("query" to "a")
        }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("expand" to null), harness.received) }
    }

    case("the server closes it") {
        whenever {
            update("expanded" to false)
            awaitUntil { !isThere("first") }
        }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("expand" to null, "collapse" to null), harness.received) }
    }
}

/** A bar that comes open from the server shows its suggestions, and they are live tiles. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.theSuggestionsAreLiveTiles(make: (SearchParts) -> TileSchema) {
    case("an update of one") {
        given {
            show(make(SearchParts(suggestions = twoSuggestions, expanded = true)))
            awaitUntil { isThere("first") }
        }

        whenever { update("checked" to true, id = "second") }

        then { node("second").assertIsOn() }
    }

    case("a tap on one") {
        whenever {
            node("first").performClick()
            waitForIdle()
        }

        then {
            node("first").assertIsOn()
            assertEquals<List<Pair<String, Any?>>>(listOf("picked" to null), harness.received)
        }
    }
}

/** The search key of the keyboard tells the query as it is. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.searchingTellsTheQuery(make: (SearchParts) -> TileSchema) {
    given { show(make(SearchParts(listOf(listener("search", EventTriggers.onSearch())), query = "abc"))) }

    whenever {
        queryField().performImeAction()
        waitForIdle()
    }

    then {
        assertEquals<List<Pair<String, Any?>>>(listOf("search" to "abc"), harness.received)
        assertEquals("abc", shownQuery())
    }
}

/** `enabled` false takes neither text nor the clear button; `null` is the same as true. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.disabledTakesNothing(make: (Boolean?) -> TileSchema) {
    case("disabled") {
        whenever {
            show(make(false))
            awaitClearButton()
        }

        then {
            queryField().assertDoesNotExist()
            onAllNodes(hasClickAction() and hasAnyDescendant(hasContentDescription("Clear icon")), useUnmergedTree = true).onFirst().assertIsNotEnabled()
        }
    }

    forEachCase(listOf(null, true)) { enabled ->
        whenever { show(make(enabled)) }

        then { queryField().assertExists() }
    }
}

/** A payload with only the required fields is an empty, closed bar. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.theShortestPayloadIsAnEmptyClosedBar(type: String) {
    whenever {
        show(
            MosaicSerializer().decodeFromString(
                PolymorphicSerializer(TileSchema::class),
                """{"type":"$type","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE"}"""
            )
        )
    }

    then {
        assertEquals("", shownQuery())
        clearButtons().assertCountEquals(0)
    }
}
