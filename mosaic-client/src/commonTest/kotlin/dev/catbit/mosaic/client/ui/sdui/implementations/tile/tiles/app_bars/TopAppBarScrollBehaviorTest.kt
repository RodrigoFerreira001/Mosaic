package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars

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
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.swipeDown
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalScreenTilesBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalTileRendererManager
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalTopAppBarScrollBehaviorHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.TopAppBarScrollBehaviorHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.system_broadcast.SystemBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRendererManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.top_app_bar.TopAppBarTileRenderer
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.column.ColumnTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_column.LazyColumnTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_row.LazyRowTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TopAppBarColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyRowTileSchema
import kotlinx.collections.immutable.persistentListOf
import org.koin.dsl.module
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TopAppBarScrollBehaviorTest : PlatformUiTest() {

    private val blue = Color(0xFF336699)
    private val plum = Color(0xFF993366)
    private val green = Color(0xFF00FF00)
    private val gray = Color(0xFFCCCCCC)

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> = mapOf(
        BoxTileSchema::class to BoxTileRenderer,
        ColumnTileSchema::class to ColumnTileRenderer,
        LazyColumnTileSchema::class to LazyColumnTileRenderer,
        LazyRowTileSchema::class to LazyRowTileRenderer,
        TopAppBarTileSchema::class to TopAppBarTileRenderer
    )

    private val koin = module {
        single { SystemBroadcastChannel() }
    }

    private fun hex(c: Color) = "#" + ((c.value shr 32).toInt() and 0xFFFFFF).toString(16).padStart(6, '0')

    private fun style(width: SizeSchema.Behavior.Horizontal, height: SizeSchema.Behavior.Vertical, color: Color? = null) = StyleSchema(
        size = SizeSchema(width, height),
        background = color?.let { BackgroundSchema.SolidColor(ColorSchema.Hex(hex(it))) }
    )

    private fun swatch(id: String, color: Color, width: Int = 40, height: Int = 20) = BoxTileSchema(
        id = id, tiles = persistentListOf(), events = null,
        style = style(SizeSchema.Behavior.Horizontal.Fixed(width), SizeSchema.Behavior.Vertical.Fixed(height), color),
        searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun bar(
        id: String,
        container: Color,
        barStyle: TopAppBarTileSchema.TopAppBarStyle,
        behavior: TopAppBarTileSchema.TopAppBarScrollBehaviorSchema?,
        scrolled: Color? = null
    ) = TopAppBarTileSchema(
        id = id, events = null, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        style = style(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Wrap),
        title = swatch("title_$id", Color.White), barStyle = barStyle, scrollBehavior = behavior,
        colors = TopAppBarColorsSchema(
            containerColor = ColorSchema.Hex(hex(container)),
            scrolledContainerColor = scrolled?.let { ColorSchema.Hex(hex(it)) }
        )
    )

    private fun list() = LazyColumnTileSchema(
        id = "list", tiles = persistentListOf(*(0 until 14).map { swatch("item$it", gray, 100, 100) }.toTypedArray()),
        events = null, searchableTerms = null, filterChildrenByTerm = null,
        visibility = TileSchema.Visibility.VISIBLE,
        style = style(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Weight(1f)),
        arrangement = ArrangementSchema.Vertical.Top, alignment = AlignmentSchema.Horizontal.Start
    )

    private fun row() = LazyRowTileSchema(
        id = "row", tiles = persistentListOf(*(0 until 14).map { swatch("cell$it", gray, 200, 40) }.toTypedArray()),
        events = null, searchableTerms = null, filterChildrenByTerm = null,
        visibility = TileSchema.Visibility.VISIBLE,
        style = style(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fixed(60)),
        arrangement = ArrangementSchema.Horizontal.Start, alignment = AlignmentSchema.Vertical.Top
    )

    private fun screen(vararg children: TileSchema) = ScreenTileSchema(
        id = "screen",
        tiles = persistentListOf(
            ColumnTileSchema(
                id = "column", tiles = persistentListOf(*children), events = null,
                style = style(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fill()),
                searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
                arrangement = ArrangementSchema.Vertical.Top, alignment = AlignmentSchema.Horizontal.Start
            )
        ),
        events = null, navigationDrawerTiles = null, state = ScreenTileSchema.State.DISPLAYING
    )

    private suspend fun ComposeUiTest.show(screen: ScreenTileSchema) =
        renderTile(ScreenTileRenderer, screen, childRenderers = childRenderers, density = 1f, koinModule = koin)

    private fun ComposeUiTest.snapshot(): PixelMap {
        mainClock.advanceTimeBy(1_500)
        waitForIdle()
        return onRoot().captureToImage().toPixelMap()
    }

    private fun PixelMap.heightOf(color: Color): Int {
        var top = Int.MAX_VALUE
        var bottom = -1
        for (y in 0 until height) if (at(8, y) == color) { top = minOf(top, y); bottom = maxOf(bottom, y) }
        return if (bottom < 0) 0 else bottom - top + 1
    }

    private val listNode = hasScrollToIndexAction()

    private fun ComposeUiTest.dragUp() = onNode(listNode).performTouchInput { swipeUp(durationMillis = 200) }

    @Test
    fun aLargeBarWithExitUntilCollapsedCollapsesWhenTheListScrollsUp() = composeTestCase {
        given {
            show(screen(bar("bar", blue, TopAppBarTileSchema.TopAppBarStyle.LARGE, TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED, scrolled = blue), list()))
        }

        val before = given { snapshot().heightOf(blue) }

        val after = whenever {
            dragUp()
            snapshot().heightOf(blue)
        }

        then {
            assertTrue(after in 1 until before, "collapsed from $before to $after")
            assertTrue(after >= 56, "keeps its collapsed height: $after")
        }
    }

    @Test
    fun aSmallBarWithEnterAlwaysHidesOnScrollUpAndReturnsOnScrollDown() = composeTestCase {
        given {
            show(screen(bar("bar", blue, TopAppBarTileSchema.TopAppBarStyle.DEFAULT, TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.ENTER_ALWAYS), list()))
        }

        val full = given { snapshot().heightOf(blue) }

        given { dragUp() }

        val hidden = given { snapshot().heightOf(blue) }

        val back = whenever {
            onNode(listNode).performTouchInput { swipeDown(durationMillis = 200) }
            snapshot().heightOf(blue)
        }

        then {
            assertTrue(hidden < full, "hidden $hidden of $full")
            assertEquals(full, back)
        }
    }

    @Test
    fun aPinnedBarKeepsItsHeightAndTakesTheScrolledContainerColor() = composeTestCase {
        given {
            show(screen(bar("bar", blue, TopAppBarTileSchema.TopAppBarStyle.DEFAULT, TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.PINNED, scrolled = green), list()))
        }

        val initial = given { snapshot() }
        val full = given { initial.heightOf(blue) }

        val scrolled = whenever {
            dragUp()
            snapshot()
        }

        then {
            assertEquals(blue, initial.at(8, 8))
            assertEquals(full, scrolled.heightOf(green))
            assertEquals(0, scrolled.heightOf(blue))
        }
    }

    @Test
    fun aBarWithoutAScrollBehaviorDoesNotMove() = composeTestCase {
        given { show(screen(bar("bar", blue, TopAppBarTileSchema.TopAppBarStyle.LARGE, null), list())) }

        val before = given { snapshot().heightOf(blue) }

        whenever { dragUp() }

        then { assertEquals(before, snapshot().heightOf(blue)) }
    }

    @Test
    fun aHorizontalListDoesNotMoveTheBar() = composeTestCase {
        given {
            show(screen(bar("bar", blue, TopAppBarTileSchema.TopAppBarStyle.LARGE, TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED), row()))
        }

        val before = given { snapshot().heightOf(blue) }

        whenever {
            onNode(SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsActions.ScrollBy))
                .performTouchInput { swipeLeft(durationMillis = 200) }
        }

        then { assertEquals(before, snapshot().heightOf(blue)) }
    }

    @Test
    fun theLastOfTwoBarsDrivesTheScroll() = composeTestCase {
        given {
            show(
                screen(
                    bar("first", blue, TopAppBarTileSchema.TopAppBarStyle.LARGE, TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED),
                    bar("last", plum, TopAppBarTileSchema.TopAppBarStyle.LARGE, TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.EXIT_UNTIL_COLLAPSED),
                    list()
                )
            )
        }

        val initial = given { snapshot() }
        val firstBefore = given { initial.heightOf(blue) }
        val lastBefore = given { initial.heightOf(plum) }

        val after = whenever {
            dragUp()
            snapshot()
        }

        then {
            assertEquals(firstBefore, after.heightOf(blue))
            assertTrue(after.heightOf(plum) < lastBefore)
        }
    }

    @Test
    fun aBarThatLeavesTheScreenReleasesTheHolder() = composeTestCase {
        val holder = given { TopAppBarScrollBehaviorHolder() }

        var present by mutableStateOf(true)

        val tile = given { bar("bar", blue, TopAppBarTileSchema.TopAppBarStyle.LARGE, TopAppBarTileSchema.TopAppBarScrollBehaviorSchema.PINNED) }

        given {
            setContent {
                MaterialTheme {
                    CompositionLocalProvider(
                        LocalTopAppBarScrollBehaviorHolder provides holder,
                        LocalTileRendererManager provides TileRendererManager(childRenderers),
                        LocalScreenTilesBroadcastChannel provides ScreenTilesBroadcastChannel()
                    ) {
                        if (present) with(TopAppBarTileRenderer) { TileRenderingScope(tile.id, tile.events, {}).Render(tile) }
                    }
                }
            }
            waitForIdle()
        }

        val held = given { assertNotNull(holder.behavior) }

        whenever {
            present = false
            waitForIdle()
        }

        then { assertNull(holder.behavior) }
    }
}
