package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.GridCellsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import kotlin.test.assertEquals

/** The fields the four lazy grids share. The gaps are named after the axis the grid scrolls along ([main]) and the other ([cross]). */
internal class GridFields(
    val base: Base,
    val cells: GridCellsSchema = GridCellsSchema.Fixed(2),
    val filter: String? = null,
    val padding: PaddingSchema? = null,
    val main: Int? = null,
    val cross: Int? = null,
    val reverse: Boolean? = null,
    val userScroll: Boolean? = null
)

/**
 * Checks what the four lazy grids share, for the one [make] builds in a tile of 100 by 100. Positions are written as those of a
 * grid that scrolls down; for one that scrolls sideways, not [vertical], both axes are swapped. A [staggered] one puts
 * each child in the lane that ends first.
 */
@OptIn(ExperimentalTestApi::class)
internal suspend fun TileScreen.isALazyGrid(vertical: Boolean, staggered: Boolean, make: (GridFields) -> TileSchema) {
    fun swapped(text: String) = if (vertical) text else text.split(" ").joinToString(" ") { part ->
        val separator = if ("," in part) "," else "x"
        part.split(separator).reversed().joinToString(separator)
    }
    fun lane(id: String, across: Int, along: Int) = if (vertical) block(id, across, along) else block(id, along, across)
    suspend fun shows(expected: List<String>, fields: GridFields, message: String) {
        show(make(fields))
        assertEquals(expected.map(::swapped), starts(expected.size), message)
    }
    val four = Base(List(4) { square("i$it", 20) })

    isAContainer { make(GridFields(it)) }
    filtersItsChildren { term, tiles -> make(GridFields(Base(tiles), GridCellsSchema.Fixed(1), filter = term)) }

    shows(listOf("0,0", "50,0", "0,20", "50,20"), GridFields(four), "two lanes")
    shows(listOf("0,0", "0,20", "0,40"), GridFields(four, GridCellsSchema.Fixed(1)), "one lane")
    shows(listOf("0,0", "25,0", "50,0", "75,0"), GridFields(four, GridCellsSchema.Adaptive(24)), "as many lanes of at least 24 as fit")
    shows(listOf("0,0", "40,0", "0,20", "40,20"), GridFields(four, GridCellsSchema.FixedSize(40)), "as many lanes of 40 as fit")

    shows(listOf("0,0", "50,0", "0,25", "50,25"), GridFields(four, main = 5), "a gap along the scroll")
    shows(listOf("0,0", "55,0", "0,20", "55,20"), GridFields(four, cross = 10), "a gap between lanes")

    val padding = if (vertical) PaddingSchema(top = 10, end = 20, bottom = 30, start = 4) else PaddingSchema(top = 4, end = 30, bottom = 20, start = 10)
    shows(listOf("4,10", "42,10", "4,30", "42,30"), GridFields(four, padding = padding), "padding")

    val uneven = Base(listOf(lane("i0", 20, 50), lane("i1", 20, 20), lane("i2", 20, 20)))
    shows(listOf("0,0", "50,0", if (staggered) "50,20" else "0,50"), GridFields(uneven), "after a longer child")

    val many = Base(List(60) { square("i$it", 20) })
    show(make(GridFields(many)))
    assertEquals(true, isShown("i9"))
    assertEquals(false, isShown("i40"), "it composes only what is near the screen")

    fun swipe() {
        node().performTouchInput { if (vertical) swipeUp() else swipeLeft() }
        waitForIdle()
    }
    swipe()
    assertEquals(false, isShown("i0"), "a swipe scrolls it")
    show(make(GridFields(many, userScroll = false)))
    swipe()
    assertEquals("0,0", starts(1).single(), "unless the user cannot scroll it")

    shows(listOf("0,80", "50,80", "0,60", "50,60"), GridFields(four, reverse = true), "from the end")
    shows(listOf("0,80", "55,80", "0,55", "55,55"), GridFields(four, reverse = true, main = 5, cross = 10), "from the end with gaps")
    show(make(GridFields(many, reverse = true)))
    assertEquals(swapped("0,80"), starts(1).single(), "from the end, more than fits")
    node().performTouchInput { if (vertical) swipeDown() else swipeRight() }
    waitForIdle()
    assertEquals(false, isShown("i0"), "the next ones come from the other side")
}
