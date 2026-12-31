package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.performMouseInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.SelectionContainerTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.toPersistentList

class SelectionContainerTileTest : PlatformUiTest() {

    private fun selection(base: Base) = SelectionContainerTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, visibility = base.visibility
    )

    @Test
    fun itIsAContainerThatFiresNothing() = tileScreenTest { isAContainer(Gestures.NONE, displays = false) { selection(it) } }

    @Test
    fun itStacksItsChildren() = tileScreenTest {
        val children = listOf(square("i0", 20), square("i1", 40))
        show(selection(Base(children, style = sized())))
        assertEquals(listOf("0,0 20x20", "0,0 40x40"), List(2) { place("i$it") })
        show(selection(Base(children)))
        assertEquals(listOf("0,0 100x100", "0,0 100x100"), List(2) { place("i$it") }, "a tile with a size of its own gives it to its children")
    }

    /** With the mouse: the magnifier of a selection by touch crashes under Robolectric, which gives it no surface. */
    @Test
    fun aDoubleClickSelectsTheWordUnderItOnlyInsideTheTile() = tileScreenTest {
        val style = fixedStyle(200, 100)
        suspend fun selects(tile: TileSchema): Boolean {
            show(tile)
            val before = pixels()
            node("text").performMouseInput { doubleClick() }
            waitForIdle()
            return !before.sameAs(pixels())
        }
        val text = text("text", "order", 32)
        assertTrue(selects(selection(Base(listOf(text), style = style))))
        assertEquals(false, selects(inBox(text, id = TILE, style = style)))
    }
}
