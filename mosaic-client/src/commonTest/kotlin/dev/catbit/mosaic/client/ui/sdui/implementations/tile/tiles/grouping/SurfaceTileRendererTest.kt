package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import dev.catbit.mosaic.client.test.support.tileTest
import dev.catbit.mosaic.client.test.support.TileSwitcher
import kotlinx.coroutines.test.TestResult
import dev.catbit.mosaic.client.test.PlatformUiTest
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.surface.SurfaceTileRenderer
import dev.catbit.mosaic.client.test.support.renderTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.text.simple_text.SimpleTextTileRenderer
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MarginSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.SurfaceTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.SimpleTextTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class SurfaceTileRendererTest : PlatformUiTest() {

    private val surfaceColor = Color(0xFF336699)
    private val red = Color(0xFFFF0000)
    private val white = Color.White

    private fun style(margin: Int = 0) = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(100), SizeSchema.Behavior.Vertical.Fixed(100)),
        margin = if (margin > 0) MarginSchema(margin, margin, margin, margin) else null
    )

    private val childRenderers: Map<KClass<out TileSchema>, TileRenderer<*>> =
        mapOf(BoxTileSchema::class to BoxTileRenderer, SimpleTextTileSchema::class to SimpleTextTileRenderer)

    private fun events(vararg triggers: EventTrigger): List<EventSchema> =
        triggers.mapIndexed { index, trigger -> TriggerEventEventSchema("e$index", trigger, null, "target") }

    private fun swatch(align: AlignmentSchema? = null) = BoxTileSchema(
        id = "swatch",
        tiles = persistentListOf(),
        events = null,
        style = StyleSchema(
            size = SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(20), SizeSchema.Behavior.Vertical.Fixed(20)),
            background = BackgroundSchema.SolidColor(color = ColorSchema.Hex("#FF0000")),
            align = align
        ),
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        alignment = AlignmentSchema.TwoDimensional.Center
    )

    private fun text() = SimpleTextTileSchema(
        id = "t", events = null, style = StyleSchema.default(), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        text = "MMMM", color = null, typography = null, autoSize = null, fontSize = 40f, fontStyle = null, fontWeight = null,
        fontFamily = null, letterSpacing = null, textDecoration = null, textAlign = null, lineHeight = null, overflow = null,
        softWrap = null, maxLines = null, minLines = null
    )

    private fun surface(
        list: List<EventSchema> = emptyList(),
        children: List<TileSchema> = emptyList(),
        style: StyleSchema = style(),
        shape: ShapeSchema? = null,
        color: ColorSchema? = ColorSchema.Hex("#336699"),
        contentColor: ColorSchema? = null,
        tonalElevation: ElevationSchema? = null,
        shadowElevation: ElevationSchema? = null,
        border: BorderStrokeSchema? = null,
        enabled: Boolean? = null,
        selected: Boolean? = null,
        checked: Boolean? = null
    ) = SurfaceTileSchema(
        id = "surface", tiles = persistentListOf(*children.toTypedArray()), events = persistentListOf(*list.toTypedArray()),
        style = style, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE, shape = shape, color = color,
        contentColor = contentColor, tonalElevation = tonalElevation, shadowElevation = shadowElevation, border = border,
        enabled = enabled, selected = selected, checked = checked
    )

    private fun surfaceTest(block: suspend TileSwitcher<SurfaceTileSchema>.(received: MutableList<UIEvent>) -> Unit): TestResult {
        val received = mutableListOf<UIEvent>()
        return tileTest(SurfaceTileRenderer, onEvent = { received += it }, childRenderers = childRenderers, density = 1f) { block(received) }
    }

    private suspend fun TileSwitcher<SurfaceTileSchema>.pixels(tile: SurfaceTileSchema) = withTile(tile) { onRoot().captureToImage().toPixelMap() }

    private fun fired(received: List<UIEvent>) =
        received.filterIsInstance<UIEvent.EventSchemaHolderUIEvent>().flatMap { it.events }

    private fun PixelMap.hasColor(color: Color): Boolean {
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) return true
        return false
    }

    private suspend fun TileSwitcher<SurfaceTileSchema>.tap(tile: SurfaceTileSchema, received: MutableList<UIEvent>): List<EventSchema> {
        received.clear()
        show(tile)
        onNode(hasClickAction()).performClick()
        waitForIdle()
        return fired(received)
    }

    @Test
    fun aSurfaceFillsItsShapeWithItsColor() = surfaceTest {
        with(pixels(surface())) { assertEquals(surfaceColor, at(10, 10)) }
        with(pixels(surface(shape = ShapeSchema.Circle))) {
            assertEquals(surfaceColor, at(58, 58))
            assertEquals(white, at(9, 9))
        }
    }

    @Test
    fun aSurfaceWithNoColorUsesTheThemeSurfaceColor() = surfaceTest {
        with(pixels(surface(color = null))) { assertNotEquals(white, at(58, 58)) }
    }

    @Test
    fun theBorderIsDrawnAlongTheShape() = surfaceTest {
        with(pixels(surface(shape = ShapeSchema.Rectangle, border = BorderStrokeSchema(ColorSchema.Hex("#FF0000"), 4)))) {
            assertEquals(red, at(10, 58))
        }
    }

    @Test
    fun theContentColorReachesTextWithNoColorOfItsOwn() = surfaceTest {
        with(pixels(surface(children = listOf(text()), contentColor = ColorSchema.Hex("#FF0000")))) { assertTrue(hasColor(red)) }
        with(pixels(surface(children = listOf(text()), color = ColorSchema.Hex("#FFFFFF")))) { assertTrue(!hasColor(red)) }
    }

    @Test
    fun theTonalElevationTintsTheColor() = surfaceTest {
        var flat: Color? = null
        with(pixels(surface(color = null))) { flat = at(58, 58) }
        with(pixels(surface(color = null, tonalElevation = ElevationSchema.Dp(16)))) { assertNotEquals(flat, at(58, 58)) }
    }

    @Test
    fun theShadowIsDrawnOutsideTheEdge() = surfaceTest {
        with(pixels(surface(style = style(margin = 16), shadowElevation = ElevationSchema.Dp(12)))) {
            assertNotEquals(white, at(8 + 16 - 3, 8 + 16 + 50))
        }
        with(pixels(surface(style = style(margin = 16)))) {
            assertEquals(white, at(8 + 16 - 3, 8 + 16 + 50))
        }
    }

    @Test
    fun aPlainSurfaceHasNoClickActionAndFiresNothing() = surfaceTest {
        show(surface(children = listOf(swatch())))
        onAllNodes(hasClickAction()).assertCountEquals(0)
    }

    @Test
    fun aSurfaceWithOnClickFiresItOnATap() = surfaceTest { received ->
        val onClick = events(EventTriggers.onClick())

        assertEquals(onClick, tap(surface(onClick), received))
    }

    @Test
    fun aSelectableSurfaceFiresOnClick() = surfaceTest { received ->
        val onClick = events(EventTriggers.onClick())

        assertEquals(onClick, tap(surface(onClick, selected = true), received))
        assertEquals(emptyList(), tap(surface(selected = false), received))
    }

    @Test
    fun aToggleableSurfaceFiresOnCheckThenOnCheckChangedWhenUnchecked() = surfaceTest { received ->
        val list = events(EventTriggers.onCheck(), EventTriggers.onUncheck(), EventTriggers.onCheckChanged(), EventTriggers.onClick())

        val fired = tap(surface(list, checked = false), received)

        assertEquals(listOf(list[0], list[2]), fired)
    }

    @Test
    fun aCheckedSurfaceFiresOnUncheckWhenTapped() = surfaceTest { received ->
        val list = events(EventTriggers.onCheck(), EventTriggers.onUncheck(), EventTriggers.onCheckChanged())

        assertEquals(listOf(list[1], list[2]), tap(surface(list, checked = true), received))
    }

    @Test
    fun checkedWinsOverSelected() = surfaceTest { received ->
        val list = events(EventTriggers.onCheck(), EventTriggers.onClick())

        assertEquals(listOf(list[0]), tap(surface(list, selected = true, checked = false), received))
    }

    @Test
    fun aDisabledSurfaceFiresNothing() = surfaceTest { received ->
        val list = events(EventTriggers.onClick(), EventTriggers.onCheck(), EventTriggers.onCheckChanged())

        listOf(surface(list, enabled = false), surface(list, enabled = false, selected = true), surface(list, enabled = false, checked = false))
            .forEach { tile ->
                received.clear()
                show(tile)
                onNode(hasClickAction()).performClick()
                waitForIdle()
                assertTrue(fired(received).isEmpty())
            }
    }

    @Test
    fun theSurfaceGivesItsChildrenABoxScope() = surfaceTest {
        with(pixels(surface(children = listOf(swatch(AlignmentSchema.TwoDimensional.BottomEnd))))) {
            assertEquals(red, at(100, 100))
            assertEquals(surfaceColor, at(10, 10))
        }
    }
}
