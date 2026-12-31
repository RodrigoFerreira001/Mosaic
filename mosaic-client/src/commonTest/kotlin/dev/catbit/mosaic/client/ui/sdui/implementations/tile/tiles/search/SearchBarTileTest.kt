package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.onFirst
import dev.catbit.mosaic.client.test.support.assertReddish
import kotlin.math.abs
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
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
import kotlin.test.assertNotEquals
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
    fun whatIsTypedIsKeptAndTold() = tileScreenTest {
        typingIsKeptAndTold(::query, ::bar)
    }

    @Test
    fun fastTypingLosesNothing() = tileScreenTest {
        fastTypingLosesNothing(::query, ::bar)
    }

    @Test
    fun anEventCanCorrectWhatWasTyped() = tileScreenTest {
        anEventCanCorrectWhatWasTyped(::query, ::bar)
    }

    @Test
    fun theClearButtonEmptiesItAndTells() = tileScreenTest {
        clearingEmptiesAndTells(::query, ::bar)
    }

    @Test
    fun anEventCanAnswerTheClear() = tileScreenTest {
        anEventCanAnswerTheClear(::query, ::bar)
    }

    @Test
    fun theSlotsFollowTheQuery() = tileScreenTest {
        theSlotsFollowTheQuery(::make)
    }

    @Test
    fun eachClearIconStyleHasItsGlyph() = tileScreenTest {
        eachClearIconStyleHasItsGlyph(::make)
    }

    @Test
    fun theServerOpensAndClosesIt() = tileScreenTest {
        theServerOpensAndClosesIt(::make)
    }

    @Test
    fun theSuggestionsAreLiveTiles() = tileScreenTest {
        theSuggestionsAreLiveTiles(::make)
    }

    @Test
    fun theSearchKeyTellsTheQuery() = tileScreenTest {
        searchingTellsTheQuery(::make)
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsAnEmptyClosedBar() = tileScreenTest {
        theShortestPayloadIsAnEmptyClosedBar("SearchBar")
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { make(SearchParts(visibility = it)) }
    }

    private fun TileScreen.isExpanded() = (harness.screen.find(TILE) as SearchBarTileSchema).expanded == true

    @Test
    fun focusingItOpensItAndSearchingClosesIt() = tileScreenTest {
        given {
            show(make(SearchParts(searchListeners, query = "abc", suggestions = twoSuggestions)))
            queryField().performClick()
            awaitUntil { isThere("first") }
            assertTrue(isExpanded())
        }

        whenever {
            queryField().performImeAction()
            awaitUntil { !isThere("first") }
        }

        then {
            assertFalse(isExpanded())
            assertEquals(listOf("collapse", "expand", "search"), harness.received.map { it.first }.sorted())
            assertEquals<Any?>("abc", harness.received.single { it.first == "search" }.second)
        }
    }

    @Test
    fun goingBackClosesIt() = tileScreenTest {
        given {
            show(make(SearchParts(searchListeners, suggestions = twoSuggestions, expanded = true)))
            awaitUntil { isThere("first") }
        }

        whenever {
            goBack()
            awaitUntil { !isThere("first") }
        }

        then {
            assertFalse(isExpanded())
            assertEquals<List<Pair<String, Any?>>>(listOf("collapse" to null), harness.received)
        }
    }

    @Test
    fun withoutSuggestionsItNeverOpens() = tileScreenTest {
        forEachCase(listOf(null, emptyList<TileSchema>())) { none ->
            given {
                show(make(SearchParts(searchListeners, suggestions = none)))
                queryField().performClick()
                waitForIdle()
                assertFalse(isExpanded(), "$none")
            }

            whenever { update("expanded" to true) }

            then {
                onAllNodes(isPopup()).assertCountEquals(0)
                assertEquals(emptyList(), harness.ran, "$none")
            }
        }
    }

    @Test
    fun aTapOutsideClosesItSoonAfter() = tileScreenTest {
        given { show(make(SearchParts(searchListeners, suggestions = twoSuggestions, expanded = true))) }

        whenever {
            tapOutsidePopup(Offset(700f, 600f))
            awaitUntil { !isExpanded() }
            waitForIdle()
        }

        then {
            assertFalse(isThere("first"))
            assertEquals<List<Pair<String, Any?>>>(listOf("collapse" to null), harness.received)
        }
    }

    @Test
    fun theDropdownIsAsWideAsTheFieldAndRightUnderIt() = tileScreenTest {
        given { show(bar().copy(suggestions = persistentListOf(fullWidth()), expanded = true)) }

        val field = whenever { node().fetchSemanticsNode() }

        then {
            val first = node("wide").fetchSemanticsNode()
            assertEquals(360, first.size.width)
            assertEquals(Offset(0f, 56f), first.positionOnScreen - field.positionOnScreen)
            assertEquals(56, field.size.height)
        }
    }

    private fun fullWidth() = checkbox("wide").copy(
        style = StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fixed(48)))
    )

    @Test
    fun theSurfaceTakesItsLooksAndTheDefaultsAreTheThemes() = tileScreenTest {
        val default = given { looks(bar()) }

        given {
            assertSameColor(themeColor { surfaceContainerHigh }, default.at(180, 6), "the default container")
            assertTrue(default.corner() > 8, "the default shape is round")
        }

        val dressed = whenever {
            looks(
                bar().copy(containerColor = red, shape = square, border = BorderStrokeSchema(blue, 3))
            )
        }

        then {
            assertEquals(redColor, dressed.at(180, 6))
            assertEquals(blueColor, dressed.at(0, 0))
            assertEquals(blueColor, dressed.at(180, 1))
        }
    }

    @Test
    fun theTonalElevationTintsASurfaceColoredBar() = tileScreenTest {
        val surface = given { bar().copy(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.SURFACE)) }

        val (flat, raised) = whenever { listOf(null, ElevationSchema.Dp(12)).map { looks(surface.copy(tonalElevation = it)).at(180, 6) } }

        then { assertNotEquals(flat, raised) }
    }

    @Test
    fun theShadowElevationIsAShadow() = tileScreenTest {
        val small = whenever { bar().copy(style = fixedStyle(width = 160)) }

        then {
            assertEquals(0, shadowOf(small))
            assertTrue(shadowOf(small.copy(shadowElevation = ElevationSchema.Dp(8))) > 0)
        }
    }

    /** The colors of the typed text or the placeholder, of the leading tile, of the clear button or the trailing tile, and of a suggestion. */
    private suspend fun TileScreen.contentColors(query: String, tile: SearchBarTileSchema): List<Color> {
        show(tile.copy(query = query, placeholder = "hint", leadingIcon = plainText("lead"), trailingIcon = plainText("trail"), suggestions = persistentListOf(plainText("sug")), expanded = true))
        if (query.isNotEmpty()) awaitClearButton()
        fun strongest(node: SemanticsNodeInteraction): Color {
            val map = node.captureToImage().toPixelMap()
            val colors = (map.height / 3 until map.height).flatMap { y -> (0 until map.width).map { x -> map.at(x, y) } }
            val behind = colors.groupingBy { it }.eachCount().maxBy { it.value }.key
            return colors.maxBy { abs(it.red - behind.red) + abs(it.green - behind.green) + abs(it.blue - behind.blue) }
        }
        fun text(text: String) = onNodeWithText(text, useUnmergedTree = true)
        val typed = if (query.isEmpty()) strongest(text("hint")) else mutableListOf<TextLayoutResult>().also {
            queryField().fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(it)
        }.first().layoutInput.style.color
        return listOf(typed, strongest(text("lead")), if (query.isEmpty()) strongest(text("trail")) else strongest(clearButtons().onFirst()), strongest(text("sug")))
    }

    private val parts = listOf("text", "leading", "trailing", "suggestion")

    @Test
    fun theContentColorPaintsTheTextThePlaceholderTheIconsAndTheSuggestions() = tileScreenTest {
        forEachCase(listOf("", "abc")) { query ->
            val colors = whenever { contentColors(query, bar().copy(contentColor = red)) }

            then { colors.forEachIndexed { index, color -> assertReddish(color, parts[index]) } }
        }
    }

    @Test
    fun withoutAContentColorItIsTheOneThatGoesWithTheContainer() = tileScreenTest {
        val primary = given { bar().copy(containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY)) }

        forEachCase(listOf("", "abc")) { query ->
            val colors = whenever { contentColors(query, primary) }

            then { colors.forEachIndexed { index, color -> assertTrue(color.luminance() > 0.6f, "${parts[index]} is light on the primary color: $color") } }
        }
    }

    @Test
    fun aContainerWithoutAPairKeepsTheColorsOfTheTheme() = tileScreenTest {
        val typed = whenever { listOf(bar(), bar().copy(containerColor = red)).map { contentColors("abc", it).first() } }

        then { assertEquals(listOf(themeColor { onSurface }, themeColor { onSurface }), typed) }
    }
}
