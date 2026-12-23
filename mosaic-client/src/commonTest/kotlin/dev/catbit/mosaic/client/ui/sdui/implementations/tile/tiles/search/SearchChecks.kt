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
suspend fun TileScreen.typingIsKeptAndTold(queryOf: (TileSchema?) -> String, make: (List<EventSchema>) -> TileSchema) {
    show(make(listOf(listener("changed", EventTriggers.onQueryChanged()))))
    queryField().performClick()
    waitForIdle()

    listOf("a", "b", "c").forEach { letter ->
        queryField().performTextInput(letter)
        waitForIdle()
    }

    assertEquals("abc", shownQuery())
    assertEquals("abc", queryOf(harness.screen.find(TILE)))
    assertEquals<List<Pair<String, Any?>>>(listOf("changed" to "a", "changed" to "ab", "changed" to "abc"), harness.received)
}

/** Nothing typed is lost when two keystrokes come before the next frame. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.fastTypingLosesNothing(queryOf: (TileSchema?) -> String, make: (List<EventSchema>) -> TileSchema) {
    show(make(emptyList()))
    queryField().performClick()
    waitForIdle()

    mainClock.autoAdvance = false
    "mosaic".forEach { letter -> queryField().performTextInput(letter.toString()) }
    mainClock.autoAdvance = true
    waitForIdle()

    assertEquals("mosaic", shownQuery())
    assertEquals("mosaic", queryOf(harness.screen.find(TILE)))
}

/** An event of `OnQueryChanged` has the last word about what is in the field. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.anEventCanCorrectWhatWasTyped(queryOf: (TileSchema?) -> String, make: (List<EventSchema>) -> TileSchema) {
    show(make(listOf(writesQuery(EventTriggers.onQueryChanged(), "fixed"))))
    queryField().performClick()
    waitForIdle()

    queryField().performTextInput("a")
    waitForIdle()

    assertEquals("fixed", queryOf(harness.screen.find(TILE)))
    assertEquals("fixed", shownQuery())
}

/** The clear button empties the field and tells `OnQueryCleared`, then `OnQueryChanged` with an empty text. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.clearingEmptiesAndTells(queryOf: (TileSchema?) -> String, make: (List<EventSchema>) -> TileSchema) {
    show(make(listOf(listener("cleared", EventTriggers.onQueryCleared()), listener("changed", EventTriggers.onQueryChanged()))))
    update("query" to "abc")
    assertEquals("abc", shownQuery())
    assertEquals(emptyList(), harness.ran, "a query written by the server is not told")

    awaitClearButton()
    clearButtons().onFirst().performClick()
    waitForIdle()

    assertEquals("", shownQuery())
    assertEquals("", queryOf(harness.screen.find(TILE)))
    assertEquals<List<Pair<String, Any?>>>(listOf("cleared" to null, "changed" to ""), harness.received)
}

/** An event of `OnQueryCleared` has the last word about what is left in the field. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.anEventCanAnswerTheClear(queryOf: (TileSchema?) -> String, make: (List<EventSchema>) -> TileSchema) {
    show(make(listOf(writesQuery(EventTriggers.onQueryCleared(), "restored"))))
    update("query" to "abc")

    awaitClearButton()
    clearButtons().onFirst().performClick()
    waitForIdle()

    assertEquals("restored", queryOf(harness.screen.find(TILE)))
    assertEquals("restored", shownQuery())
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
suspend fun TileScreen.theSlotsFollowTheQuery(make: (SearchParts) -> TileSchema) {
    show(make(SearchParts(placeholder = "Hint", leadingIcon = checkbox("leading"), trailingIcon = checkbox("trailing"))))
    fun places() = listOf(isThere("leading"), onAllNodesWithText("Hint", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(), isThere("trailing"))
    fun x(tag: String) = node(tag).fetchSemanticsNode().boundsInRoot.center.x

    assertEquals(listOf(true, true, true), places())
    clearButtons().assertCountEquals(0)
    assertTrue(x("leading") < 60 && x("trailing") > 300, "${x("leading")} ${x("trailing")}")

    update("query" to "a")
    assertEquals(listOf(true, false, false), places())
    awaitClearButton()
    clearButtons().assertCountEquals(1)

    update("query" to "")
    assertEquals(listOf(true, true, true), places())
    clearButtons().assertCountEquals(0)

    show(make(SearchParts()))
    assertEquals(listOf(false, false, false), places())
}

/** The clear glyph is drawn in the style that is asked for; the outlined and the sharp one are the same drawing in the font. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.eachClearIconStyleHasItsGlyph(make: (SearchParts) -> TileSchema) {
    suspend fun glyph(style: SearchBarTileSchema.Style): PixelMap {
        show(make(SearchParts(query = "a", clearIconStyle = style)))
        awaitClearButton()
        return clearButtons().onFirst().captureToImage().toPixelMap()
    }
    val rounded = glyph(SearchBarTileSchema.Style.ROUNDED)

    assertFalse(rounded.sameAs(glyph(SearchBarTileSchema.Style.OUTLINED)))
    assertFalse(rounded.sameAs(glyph(SearchBarTileSchema.Style.SHARP)))
}

/** Opening and closing with `UpdateTiles` shows and hides the suggestions and tells each change once. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.theServerOpensAndClosesIt(make: (SearchParts) -> TileSchema) {
    show(make(SearchParts(searchListeners, suggestions = twoSuggestions)))
    assertFalse(isThere("first"))
    assertEquals(emptyList(), harness.ran, "the first display tells nothing")

    update("expanded" to true)
    awaitUntil { isThere("first") && isThere("second") }
    update("query" to "a")
    assertEquals<List<Pair<String, Any?>>>(listOf("expand" to null), harness.received)

    update("expanded" to false)
    awaitUntil { !isThere("first") }
    assertEquals<List<Pair<String, Any?>>>(listOf("expand" to null, "collapse" to null), harness.received)
}

/** A bar that comes open from the server shows its suggestions, and they are live tiles. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.theSuggestionsAreLiveTiles(make: (SearchParts) -> TileSchema) {
    show(make(SearchParts(suggestions = twoSuggestions, expanded = true)))
    awaitUntil { isThere("first") }

    update("checked" to true, id = "second")
    node("second").assertIsOn()

    node("first").performClick()
    waitForIdle()
    node("first").assertIsOn()
    assertEquals<List<Pair<String, Any?>>>(listOf("picked" to null), harness.received)
}

/** The search key of the keyboard tells the query as it is. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.searchingTellsTheQuery(make: (SearchParts) -> TileSchema) {
    show(make(SearchParts(listOf(listener("search", EventTriggers.onSearch())), query = "abc")))
    queryField().performImeAction()
    waitForIdle()

    assertEquals<List<Pair<String, Any?>>>(listOf("search" to "abc"), harness.received)
    assertEquals("abc", shownQuery())
}

/** `enabled` false takes neither text nor the clear button; `null` is the same as true. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.disabledTakesNothing(make: (Boolean?) -> TileSchema) {
    show(make(false))
    awaitClearButton()
    queryField().assertDoesNotExist()
    onAllNodes(hasClickAction() and hasAnyDescendant(hasContentDescription("Clear icon")), useUnmergedTree = true).onFirst().assertIsNotEnabled()

    listOf(null, true).forEach { enabled ->
        show(make(enabled))
        queryField().assertExists()
    }
}

/** A payload with only the required fields is an empty, closed bar. */
@OptIn(ExperimentalTestApi::class)
suspend fun TileScreen.theShortestPayloadIsAnEmptyClosedBar(type: String) {
    show(
        MosaicSerializer().decodeFromString(
            PolymorphicSerializer(TileSchema::class),
            """{"type":"$type","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE"}"""
        )
    )

    assertEquals("", shownQuery())
    clearButtons().assertCountEquals(0)
}
