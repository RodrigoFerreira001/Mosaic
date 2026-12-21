package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search

import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.geometry.Rect
import dev.catbit.mosaic.client.test.support.tileTest
import dev.catbit.mosaic.client.test.support.TileSwitcher
import kotlinx.coroutines.test.TestResult
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.click
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.material_symbols.MaterialSymbolFontsConfig
import dev.catbit.material_symbols.MaterialSymbolsRenderingScope
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalScreenTilesBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalTileRendererManager
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRendererManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.search_bar.SearchBarTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.search.search_bar.SearchBarTileRenderer
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.search.SearchBarTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.collections.immutable.persistentListOf
import org.koin.dsl.koinApplication
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SearchBarTileRendererTest : PlatformUiTest() {

    private val container = Color(0xFF336699)
    private val green = Color(0xFF00FF00)

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(BoxTileSchema::class to BoxTileRenderer)

    private val fieldStyle = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(300), SizeSchema.Behavior.Vertical.Wrap)
    )

    private fun suggestion(id: String) = BoxTileSchema(
        id = id, tiles = persistentListOf(), events = null,
        style = StyleSchema(
            size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(40), SizeSchema.Behavior.Vertical.Fixed(30)),
            background = BackgroundSchema.SolidColor(ColorSchema.Hex("#00FF00"))
        ),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun bar(
        expanded: Boolean? = null,
        withSuggestions: Boolean = true,
        containerColor: ColorSchema? = ColorSchema.Hex("#336699"),
        shape: ShapeSchema? = null,
        declareTriggers: Boolean = false
    ) = SearchBarTileSchema(
        id = "bar",
        events = persistentListOf(
            TriggerEventEventSchema("search", EventTriggers.onSearch(), null, "target"),
            *(if (declareTriggers) arrayOf(
                TriggerEventEventSchema("expand", EventTriggers.onSearchBarExpand(), null, "target"),
                TriggerEventEventSchema("collapse", EventTriggers.onSearchBarCollapse(), null, "target")
            ) else emptyArray())
        ),
        style = fieldStyle, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        containerColor = containerColor, shape = shape,
        suggestions = if (withSuggestions) persistentListOf(suggestion("s1"), suggestion("s2")) else null,
        expanded = expanded
    )

    private fun fired(received: List<UIEvent>) =
        received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }.map { it.id }

    private suspend fun ComposeUiTest.show(tile: SearchBarTileSchema, received: MutableList<UIEvent> = mutableListOf()) =
        renderTile(SearchBarTileRenderer, tile, onEvent = { received += it }, childRenderers = childRenderers, density = 1f)

    private fun barTest(block: suspend TileSwitcher<SearchBarTileSchema>.(received: MutableList<UIEvent>) -> Unit): TestResult {
        val received = mutableListOf<UIEvent>()
        return tileTest(SearchBarTileRenderer, onEvent = { received += it }, childRenderers = childRenderers, density = 1f) {
            block(received)
        }
    }

    private fun PixelMap.has(color: Color): Boolean {
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) return true
        return false
    }

    @Test
    fun theFieldTakesItsContainerColor() = runComposeUiTest {
        show(bar(withSuggestions = false))

        assertEquals(container, onRoot().captureToImage().toPixelMap().at(150, 12))
    }

    @Test
    fun theDropdownIsDrawnOnlyWhileExpandedAndWithSuggestions() = barTest {
        show(bar(expanded = true))
        onAllNodes(isPopup()).assertCountEquals(1)

        show(bar(expanded = false))
        onAllNodes(isPopup()).assertCountEquals(0)

        show(bar(expanded = null))
        onAllNodes(isPopup()).assertCountEquals(0)

        show(bar(expanded = true, withSuggestions = false))
        onAllNodes(isPopup()).assertCountEquals(0)
    }

    @Test
    fun theDropdownSitsUnderTheFieldAndEndsWhereTheFieldEnds() = runComposeUiTest {
        show(bar(expanded = true))

        val fieldNode = onNode(hasSetTextAction()).fetchSemanticsNode()
        val field = Rect(fieldNode.positionOnScreen, fieldNode.size.toSize())
        val origin = onNode(isPopup()).fetchSemanticsNode().positionOnScreen
        val map = onNode(isPopup()).captureToImage().toPixelMap()
        var right = -1; var top = Int.MAX_VALUE
        for (y in 0 until map.height) for (x in 0 until map.width) {
            val screenY = (y + origin.y).toInt()
            if (screenY > field.bottom && map.at(x, y) == container) {
                right = maxOf(right, (x + origin.x).toInt()); top = minOf(top, screenY)
            }
        }

        assertTrue(right >= 0, "the dropdown surface is drawn")
        assertTrue(top <= field.bottom + 4f, "the dropdown starts right under the field: top $top, field ${field.bottom}")
        assertEquals(field.right, (right + 1).toFloat(), 3f)
    }

    @Test
    fun theSuggestionTilesAreRenderedInTheDropdown() = runComposeUiTest {
        show(bar(expanded = true))

        assertNotNull(onNode(isPopup()).captureToImage().toPixelMap().takeIf { it.has(green) })
    }

    @Test
    fun focusingTheFieldAsksToExpandWhenThereAreSuggestions() = barTest { received ->
        show(bar())
        onNode(hasSetTextAction()).performClick()
        waitForIdle()
        assertTrue(received.any { it.toString().contains("OnExpandedChanged(expanded=true)") }, received.toString())

        received.clear()
        show(bar(withSuggestions = false))
        onNode(hasSetTextAction()).performClick()
        waitForIdle()
        assertTrue(received.none { it.toString().contains("OnExpandedChanged") }, received.toString())
    }

    @Test
    fun runningASearchCollapsesAnExpandedBarAndStillFiresOnSearch() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        show(bar(expanded = true), received)
        onNode(hasSetTextAction()).performImeAction()
        waitForIdle()
        waitForIdle()

        assertTrue(received.any { it.toString().contains("OnExpandedChanged(expanded=false)") }, received.toString())
        assertTrue("search" in fired(received), received.toString())
    }

    @Test
    fun theExpandAndCollapseTriggersFireOncePerChangeAndOnlyWhenDeclared() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        var tile by mutableStateOf(bar(expanded = false, declareTriggers = true))
        setContent {
            MaterialTheme {
                MaterialSymbolsRenderingScope(MaterialSymbolFontsConfig()) {
                    CompositionLocalProvider(
                        LocalTileRendererManager provides TileRendererManager(childRenderers),
                        LocalScreenTilesBroadcastChannel provides ScreenTilesBroadcastChannel()
                    ) {
                        val scope = TileRenderingScope(tile.id, tile.events, { received += it })
                        with(SearchBarTileRenderer) { scope.Render(tile) }
                    }
                }
            }
        }
        fun expandThenCollapse(): List<String> {
            received.clear()
            waitForIdle()
            tile = tile.copy(expanded = true)
            waitForIdle()
            tile = tile.copy(expanded = false)
            waitForIdle()
            return fired(received).filter { it == "expand" || it == "collapse" }
        }

        assertEquals(listOf("expand", "collapse"), expandThenCollapse())

        tile = bar(expanded = false, declareTriggers = false)
        assertEquals(emptyList(), expandThenCollapse())
    }

    @Test
    fun theHolderReturnsTheSuggestionsAndFindsThemById() {
        val scope = BuilderScope(
            tileHolderBuilderManager = TileHolderBuilderManager(
                mapOf(SearchBarTileSchema::class to SearchBarTileHolderBuilder, BoxTileSchema::class to BoxTileHolderBuilder)
            ),
            eventHolderBuilderManager = EventHolderBuilderManager(emptyMap()),
            serializer = MosaicSerializer(),
            koinScope = koinApplication { }.koin.createScope<Any>("search-bar-holder-test")
        )
        val tile = bar(expanded = true).copy(events = null)

        val holder = with(scope) { with(SearchBarTileHolderBuilder) { build(tile) } }

        assertEquals(listOf("s1", "s2"), holder.get().suggestions?.map { it.id })
        assertEquals(true, holder.get().expanded)
        assertEquals("s2", holder.getTileHolder("s2")?.id)
    }

    @Test
    fun aSuggestionWithAClickEventCanBeClicked() = runComposeUiTest {
        val received = mutableListOf<UIEvent>()
        val clickable = suggestion("s1").copy(
            events = persistentListOf(TriggerEventEventSchema("picked", EventTriggers.onClick(), null, "target"))
        )
        show(bar(expanded = true).copy(suggestions = persistentListOf(clickable)), received)
        onNodeWithTag("s1").performClick()
        waitForIdle()
        waitForIdle()
        assertTrue("picked" in fired(received), received.toString())
    }
}
