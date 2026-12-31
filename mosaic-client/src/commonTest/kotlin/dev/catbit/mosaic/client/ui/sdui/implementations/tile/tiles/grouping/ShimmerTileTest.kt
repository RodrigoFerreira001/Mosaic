package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.graphics.PixelMap
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.corner
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ShimmerTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.toPersistentList

class ShimmerTileTest : PlatformUiTest() {

    private fun shimmer(base: Base) = ShimmerTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, visibility = base.visibility
    )

    @Test
    fun itIsAContainerThatIsNeverClickable() = tileScreenTest {
        isAContainer(Gestures.NONE) { shimmer(it) }
    }

    @Test
    fun itStacksItsChildrenLikeABox() = tileScreenTest {
        val corner = given { block("i1", 20, 20, style = fixedStyle(20, 20).copy(align = AlignmentSchema.TwoDimensional.BottomEnd)) }
        val match = given { block("i2", 0, 0, style = sized().copy(matchParentSize = true)) }

        whenever { show(shimmer(Base(listOf(square("i0", 20), corner, match)))) }

        then { assertEquals(listOf("0,0 20x20", "80,80 20x20", "0,0 100x100"), List(3) { place("i$it") }) }
    }

    @Test
    fun theLightKeepsMovingOverItsChildrenOnly() = tileScreenTest {
        fun PixelMap.half(rows: IntRange) = rows.flatMap { y -> (0 until width).map { x -> at(x, y) } }

        val half = given { Base(listOf(block("i0", 100, 50, "#336699"))) }

        val frames = whenever { listOf(200L, 600L, 1000L).map { looks(shimmer(half), afterMillis = it) } }

        then {
            assertEquals(3, frames.map { it.half(0 until 50) }.toSet().size, "each frame draws the child differently")
            assertEquals(setOf(themeColor { background }), frames.flatMap { it.half(50 until 100) }.toSet(), "where there is no child nothing is drawn")
        }
    }
}
