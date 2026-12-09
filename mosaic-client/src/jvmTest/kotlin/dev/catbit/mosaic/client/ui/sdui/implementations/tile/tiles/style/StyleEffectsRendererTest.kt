package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.style

import androidx.compose.runtime.ProvidedValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.at
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.box.BoxTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.row.RowTileRenderer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.renderTile
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.AspectRatioSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BackgroundSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ClipSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ScaleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShadowSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.TranslateSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.BoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.RowTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.abs
import kotlin.reflect.KClass
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class StyleEffectsRendererTest {

    private val red = Color(0xFFFF0000)
    private val blue = Color(0xFF0000FF)
    private val children: Map<KClass<out TileSchema>, TileRenderer<*>> =
        mapOf(BoxTileSchema::class to BoxTileRenderer, RowTileSchema::class to RowTileRenderer)

    private fun style(w: Int, h: Int?, color: String, alpha: Float = 1f) = StyleSchema(
        size = SizeSchema(
            SizeSchema.Behavior.Horizontal.Fixed(w),
            if (h != null) SizeSchema.Behavior.Vertical.Fixed(h) else SizeSchema.Behavior.Vertical.Wrap
        ),
        background = BackgroundSchema.SolidColor(ColorSchema.Hex(color), alpha)
    )

    private fun box(id: String, style: StyleSchema, kids: List<TileSchema> = emptyList(), clickable: Boolean = false) = BoxTileSchema(
        id = id, tiles = persistentListOf(*kids.toTypedArray()),
        events = if (clickable) persistentListOf(TriggerEventEventSchema("e_$id", EventTriggers.onClick(), null, "t")) else null,
        style = style, searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        alignment = AlignmentSchema.TwoDimensional.TopStart
    )

    private val spacer = box("spacer", StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(100), SizeSchema.Behavior.Vertical.Fixed(200))))

    private fun row(vararg kids: TileSchema) = RowTileSchema(
        id = "row", tiles = persistentListOf(spacer, *kids, spacer), events = null,
        style = StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap)),
        searchableTerms = null, filterChildrenByTerm = null, visibility = TileSchema.Visibility.VISIBLE,
        arrangement = ArrangementSchema.Horizontal.Start, alignment = AlignmentSchema.Vertical.Center
    )

    private fun ComposeUiTest.show(tile: TileSchema, onEvent: (UIEvent) -> Unit = {}, providers: Array<ProvidedValue<*>> = emptyArray()) {
        @Suppress("UNCHECKED_CAST")
        val renderer = (if (tile is RowTileSchema) RowTileRenderer else BoxTileRenderer) as TileRenderer<TileSchema>
        renderTile(renderer, tile, onEvent = onEvent, childRenderers = children, density = 1f, providers = providers)
    }

    private fun ComposeUiTest.shot(): PixelMap = onRoot().captureToImage().toPixelMap()

    private data class Bounds(val left: Int, val top: Int, val right: Int, val bottom: Int) {
        val width get() = right - left + 1
        val height get() = bottom - top + 1
    }

    private fun PixelMap.bounds(color: Color): Bounds? {
        var l = Int.MAX_VALUE; var t = Int.MAX_VALUE; var r = -1; var b = -1
        for (y in 0 until height) for (x in 0 until width) if (at(x, y) == color) {
            l = minOf(l, x); r = maxOf(r, x); t = minOf(t, y); b = maxOf(b, y)
        }
        return if (r < 0) null else Bounds(l, t, r, b)
    }

    private fun near(expected: Number, actual: Number, tolerance: Float = 3f, note: String = "") =
        assertTrue(abs(expected.toFloat() - actual.toFloat()) <= tolerance, "expected ~$expected but was $actual $note")

    @Test
    fun alphaFadesTheWholeTileAndItsChildren() = runComposeUiTest {
        val child = box("c", style(50, 50, "#0000FF"))
        show(box("p", style(100, 100, "#FF0000").copy(alpha = 0.5f), listOf(child)))
        val map = shot()

        near(0.5f, map.at(100, 100).green, 0.05f)
        near(0.5f, map.at(33, 33).red, 0.05f)
    }

    @Test
    fun alphaAndTheBackgroundAlphaMultiply() = runComposeUiTest {
        show(box("p", style(100, 100, "#FF0000", alpha = 0.5f).copy(alpha = 0.5f)))

        near(0.75f, shot().at(58, 58).green, 0.05f)
    }

    @Test
    fun anUntouchedStyleDrawsTheSolidColor() = runComposeUiTest {
        show(box("p", style(100, 100, "#FF0000")))

        assertEquals(red, shot().at(58, 58))
    }

    @Test
    fun rotateTurnsTheTileAndLeavesItsNeighborWhereItWas() = runComposeUiTest {
        val neighbor = box("n", style(20, 20, "#0000FF"))
        show(row(box("a", style(100, 40, "#FF0000").copy(rotate = 90f)), neighbor))
        val map = shot()
        val turned = map.bounds(red)!!

        near(40, turned.width)
        near(100, turned.height)
        assertEquals(208, map.bounds(blue)!!.left)
    }

    @Test
    fun scaleGrowsTheTileAroundItsCenterWithoutMovingTheNeighbor() = runComposeUiTest {
        show(row(box("a", style(50, 50, "#FF0000").copy(scale = ScaleSchema(2f))), box("n", style(20, 20, "#0000FF"))))
        val map = shot()
        val grown = map.bounds(red)!!

        near(100, grown.width)
        near(100, grown.height)
        assertEquals(158, map.bounds(blue)!!.left)
    }

    @Test
    fun scaleWithOnlyXKeepsYSameAsX() = runComposeUiTest {
        show(row(box("a", style(40, 40, "#FF0000").copy(scale = ScaleSchema(2f, 0.5f)))))
        val b = shot().bounds(red)!!

        near(80, b.width)
        near(20, b.height)
    }

    @Test
    fun translateMovesTheDrawnTileAndAClickLandsThere() {
        val received = mutableListOf<UIEvent>()
        runComposeUiTest {
            val moved = box("a", style(50, 50, "#FF0000").copy(translate = TranslateSchema(20, 10)), clickable = true)
            show(row(moved, box("n", style(20, 20, "#0000FF"))), onEvent = { received += it })
            val map = shot()

            assertEquals(128, map.bounds(red)!!.left)
            assertEquals(93, map.bounds(red)!!.top)
            assertEquals(158, map.bounds(blue)!!.left)

            val baseline = received.size
            onRoot().performTouchInput { click(Offset(110f, 85f)) }
            waitForIdle()
            assertEquals(baseline, received.size, "a tap where the tile was must not click it")

            onRoot().performTouchInput { click(Offset(170f, 140f)) }
            waitForIdle()
            assertEquals(baseline + 1, received.size, "a tap where the tile is drawn clicks it")
        }
    }

    @Test
    fun aShadowIsDrawnOutsideTheTileEdge() = runComposeUiTest {
        val shadow = ShadowSchema(ElevationSchema.Dp(16), clip = false)
        show(box("a", style(50, 50, "#FF0000").copy(shadow = shadow), listOf()), providers = emptyArray())
        val map = shot()

        assertTrue(map.at(33, 8 + 50 + 4) != Color.White, "a shadow under the bottom edge")
    }

    @Test
    fun aShadowShapeCutsTheContentUnlessClipIsOff() {
        fun corner(clip: Boolean?): Color {
            var c = Color.Unspecified
            runComposeUiTest {
                val shadow = ShadowSchema(ElevationSchema.Dp(8), ShapeSchema.Circle, clip)
                show(box("a", style(50, 50, "#FF0000").copy(shadow = shadow)))
                c = shot().at(9, 9)
            }
            return c
        }

        assertEquals(red, corner(false))
        assertTrue(corner(null) != red, "the default clips to the circle")
    }

    @Test
    fun theShadowFollowsTheClipShapeWhenItHasNone() = runComposeUiTest {
        val s = style(50, 50, "#FF0000").copy(clip = ClipSchema(ShapeSchema.Circle), shadow = ShadowSchema(ElevationSchema.Dp(8)))
        show(box("a", s))

        assertTrue(shot().at(9, 9) != red)
    }

    @Test
    fun anAspectRatioGivesTheHeightFromTheWidth() = runComposeUiTest {
        show(box("a", style(100, null, "#FF0000").copy(aspectRatio = AspectRatioSchema(2f))))
        val b = shot().bounds(red)!!

        near(100, b.width)
        near(50, b.height)
    }

    @Test
    fun aSquareRatioMakesAWrappedHeightEqualTheWidth() = runComposeUiTest {
        show(box("a", style(80, null, "#FF0000").copy(aspectRatio = AspectRatioSchema(1f))))
        val b = shot().bounds(red)!!

        near(80, b.height)
    }

    @Test
    fun aRatioOfZeroIsIgnoredAndFixedSizesWin() {
        runComposeUiTest {
            show(box("a", style(100, 30, "#FF0000").copy(aspectRatio = AspectRatioSchema(0f))))
            val b = shot().bounds(red)!!
            near(30, b.height, 3f, "ratio 0 $b")
        }
        runComposeUiTest {
            show(box("a", style(100, 30, "#FF0000").copy(aspectRatio = AspectRatioSchema(1f))))
            val b = shot().bounds(red)!!
            near(30, b.height, 3f, "ratio 1 $b")
        }
    }

    @Test
    fun matchParentSizeIgnoresTheAspectRatio() = runComposeUiTest {
        val filler = box("f", style(60, 60, "#FF0000").copy(matchParentSize = true, aspectRatio = AspectRatioSchema(5f)))
        show(box("p", style(60, 60, "#0000FF"), listOf(filler)))
        val b = shot().bounds(red)!!

        near(60, b.width)
        near(60, b.height)
    }

    @Test
    fun aHigherZIndexIsDrawnOverALaterSibling() {
        fun center(zIndex: Float?): Color {
            var c = Color.Unspecified
            runComposeUiTest {
                val first = box("first", style(50, 50, "#FF0000").copy(zIndex = zIndex))
                val second = box("second", style(50, 50, "#0000FF"))
                show(box("p", style(50, 50, "#FFFFFF"), listOf(first, second)))
                c = shot().at(33, 33)
            }
            return c
        }

        assertEquals(blue, center(null))
        assertEquals(red, center(1f))
    }

    @Test
    fun theHandCursorIsInTheChainOnlyWhenTheTileHandlesAClick() {
        fun hasHand(onClick: (() -> Unit)?, onLongClick: (() -> Unit)?): Boolean {
            var chain: Modifier = Modifier
            runComposeUiTest {
                setContent { chain = Modifier.styledWith(style(50, 50, "#FF0000"), onClick, onLongClick) }
                waitForIdle()
            }
            return chain.any { it::class.qualifiedName.orEmpty().contains("PointerHoverIcon") }
        }

        assertTrue(hasHand({}, null))
        assertTrue(hasHand(null, {}))
        assertTrue(!hasHand(null, null))
    }
}
