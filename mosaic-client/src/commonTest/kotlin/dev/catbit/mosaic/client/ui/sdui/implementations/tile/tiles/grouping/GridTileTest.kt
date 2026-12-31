package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.GridTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.GridTileSchema.GridFlowSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.GridTileSchema.GridTrackSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList

class GridTileTest : PlatformUiTest() {

    private fun grid(base: Base, vararg columns: GridTrackSchema = arrayOf(GridTrackSchema.Fixed(40), GridTrackSchema.Fixed(40)), filter: String? = null) = GridTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, filterChildrenByTerm = filter, visibility = base.visibility, columns = columns.toList().toPersistentList()
    )

    private fun squares20(count: Int) = Base(List(count) { square("i$it", 20) })

    /** A tile that fills its cell, so its size is that of the cell. */
    private fun filling(id: String) = block(id, 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Fill()))

    @Test
    fun itIsAContainer() = tileScreenTest {
        isAContainer { grid(it) }
    }

    @Test
    fun itFiltersItsChildren() = tileScreenTest {
        filtersItsChildren { term, tiles -> grid(Base(tiles), filter = term) }
    }

    @Test
    fun itFillsRowsFirstByDefaultWithRowsAsTallAsTheirChildren() = tileScreenTest {
        whenever { show(grid(squares20(3))) }

        then { assertEquals(listOf("0,0", "40,0", "0,20"), starts(3), "rows first by default, with rows as tall as their children") }
    }

    @Test
    fun theRowFlowFillsRowsFirst() = tileScreenTest {
        val rows = given { persistentListOf<GridTrackSchema>(GridTrackSchema.Fixed(30), GridTrackSchema.Fixed(30)) }

        whenever { show(grid(squares20(3)).copy(rows = rows, flow = GridFlowSchema.Row)) }

        then { assertEquals(listOf("0,0", "40,0", "0,30"), starts(3)) }
    }

    @Test
    fun theColumnFlowFillsColumnsFirst() = tileScreenTest {
        val rows = given { persistentListOf<GridTrackSchema>(GridTrackSchema.Fixed(30), GridTrackSchema.Fixed(30)) }

        whenever { show(grid(squares20(3)).copy(rows = rows, flow = GridFlowSchema.Column)) }

        then { assertEquals(listOf("0,0", "0,30", "40,0"), starts(3)) }
    }

    @Test
    fun theGapsSeparateTheTracks() = tileScreenTest {
        whenever { show(grid(squares20(3)).copy(columnGap = 5, rowGap = 7)) }

        then { assertEquals(listOf("0,0", "45,0", "0,27"), starts(3)) }
    }

    @Test
    fun aTrackOfAGivenSizeTakesItWhateverItHolds() = tileScreenTest {
        val tracks = given { arrayOf(GridTrackSchema.Fixed(20), GridTrackSchema.Fraction(0.3f), GridTrackSchema.Flexible(1f), GridTrackSchema.Flexible(4f)) }

        given {
            show(grid(Base(List(4) { filling("i$it") }), *tracks).copy(rows = persistentListOf(GridTrackSchema.Fixed(10))))
            assertEquals(listOf("0,0 20x10", "20,0 30x10", "50,0 10x10", "60,0 40x10"), List(4) { place("i$it") }, "columns")
        }

        whenever { show(grid(Base(List(4) { filling("i$it") }), GridTrackSchema.Fixed(10)).copy(rows = tracks.toList().toPersistentList())) }

        then { assertEquals(listOf("0,0 10x20", "0,20 10x30", "0,50 10x10", "0,60 10x40"), List(4) { place("i$it") }, "rows") }
    }

    @Test
    fun aTrackSizedByItsContentFollowsIt() = tileScreenTest {
        val words = given { "wide narrow" }

        given { show(text("whole", words)) }

        val whole = given { sizeOf("whole").substringBefore("x").toInt() }

        given { show(text("longest", "narrow")) }

        val longest = given { sizeOf("longest").substringBefore("x").toInt() }

        forEachCase(mapOf(GridTrackSchema.MaxContent to whole, GridTrackSchema.MinContent to longest)) { (track, expected) ->
            val start = whenever {
                show(grid(Base(listOf(text("i0", words), square("i1", 10)), style = fixedStyle(300, 100)), track, GridTrackSchema.Fixed(10)))
                starts(2).last().substringBefore(",").toInt()
            }

            then { assertTrue(start in expected - 1..expected + 1, "$track: $start, a text $expected wide, rounded") }
        }

        forEachCase(listOf(GridTrackSchema.Auto, GridTrackSchema.MaxContent, GridTrackSchema.MinContent)) { track ->
            whenever { show(grid(squares20(2), GridTrackSchema.Fixed(40)).copy(rows = persistentListOf(track, GridTrackSchema.Fixed(10)))) }

            then { assertEquals("0,20", starts(2).last(), "a row of $track") }
        }
    }

    @Test
    fun anAutomaticColumnFitsItsContentWithinTheSpaceThereIs() = tileScreenTest {
        whenever {
            show(grid(Base(listOf(square("i0", 30), square("i1", 10)), style = fixedStyle(300, 100)), GridTrackSchema.Auto, GridTrackSchema.Fixed(10)))
        }

        then { assertEquals("30,0", starts(2).last()) }
    }

    @Test
    fun aChildCanSpanColumnsRowsOrBoth() = tileScreenTest {
        val tracks = given { Array<GridTrackSchema>(3) { GridTrackSchema.Fixed(20) } }

        val table = given {
            mapOf(
                sized(SizeSchema.Behavior.Horizontal.Span(2), SizeSchema.Behavior.Vertical.Fixed(20)) to listOf("40,0", "0,20", "20,20"),
                sized(SizeSchema.Behavior.Horizontal.Fixed(20), SizeSchema.Behavior.Vertical.Span(2)) to listOf("20,0", "40,0", "20,20"),
                sized(SizeSchema.Behavior.Horizontal.Span(2), SizeSchema.Behavior.Vertical.Span(2)) to listOf("40,0", "40,20", "0,40")
            )
        }

        forEachCase(table) { (style, around) ->
            whenever {
                show(grid(Base(listOf(block("i0", 0, 0, style = style), square("i1", 20), square("i2", 20), square("i3", 20))), *tracks).copy(rows = tracks.toList().toPersistentList()))
            }

            then { assertEquals(around, starts(4).drop(1)) }
        }
    }
}
