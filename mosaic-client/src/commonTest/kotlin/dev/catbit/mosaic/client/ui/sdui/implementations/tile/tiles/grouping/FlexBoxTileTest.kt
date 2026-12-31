package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema.Behavior.Horizontal.Flex
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexAlignContentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexAlignItemsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexDirectionSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexJustifyContentSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlexBoxTileSchema.FlexWrapSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlinx.collections.immutable.toPersistentList

class FlexBoxTileTest : PlatformUiTest() {

    private fun flexBox(base: Base, filter: String? = null) = FlexBoxTileSchema(
        id = TILE, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, filterChildrenByTerm = filter, visibility = base.visibility
    )

    private val two = Base(listOf(block("i0", 20, 20), block("i1", 20, 40)))

    /** Three children of 40 by 20: two in the first line of a tile of 100, one in the second. */
    private val threeInTwoLines = Base(List(3) { block("i$it", 40, 20) })

    @Test
    fun itIsAContainer() = tileScreenTest { isAContainer { flexBox(it) } }

    @Test
    fun itFiltersItsChildren() = tileScreenTest { filtersItsChildren { term, tiles -> flexBox(Base(tiles), term) } }

    @Test
    fun theDirectionLaysTheChildrenAlongItsAxis() = tileScreenTest {
        show(flexBox(two))
        assertEquals(listOf("0,0", "20,0"), starts(2), "by default")
        mapOf(
            FlexDirectionSchema.Row to listOf("0,0", "20,0"),
            FlexDirectionSchema.RowReverse to listOf("80,0", "60,0"),
            FlexDirectionSchema.Column to listOf("0,0", "0,20"),
            FlexDirectionSchema.ColumnReverse to listOf("0,80", "0,40")
        ).forEach { (direction, expected) ->
            show(flexBox(two).copy(direction = direction))
            assertEquals(expected, starts(2), "$direction")
        }
    }

    @Test
    fun justifyContentSharesTheFreeSpaceOfTheMainAxis() = tileScreenTest {
        mapOf(
            FlexJustifyContentSchema.Start to listOf(0, 20),
            FlexJustifyContentSchema.Center to listOf(30, 50),
            FlexJustifyContentSchema.End to listOf(60, 80),
            FlexJustifyContentSchema.SpaceBetween to listOf(0, 80),
            FlexJustifyContentSchema.SpaceAround to listOf(15, 65),
            FlexJustifyContentSchema.SpaceEvenly to listOf(20, 60)
        ).forEach { (justify, expected) ->
            show(flexBox(Base(List(2) { square("i$it", 20) })).copy(justifyContent = justify))
            assertEquals(expected.map { "$it,0" }, starts(2), "$justify")
            update("direction" to "column")
            assertEquals(expected.map { "0,$it" }, starts(2), "$justify, in a column")
        }
    }

    @Test
    fun alignItemsPlacesTheChildrenAcrossTheirLine() = tileScreenTest {
        val wrapping = block("i1", 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Fixed(20)))
        mapOf(
            FlexAlignItemsSchema.Start to "0,0 20x20",
            FlexAlignItemsSchema.Center to "0,40 20x20",
            FlexAlignItemsSchema.End to "0,80 20x20"
        ).forEach { (align, expected) ->
            show(flexBox(Base(listOf(square("i0", 20), wrapping))).copy(alignItems = align))
            assertEquals(expected, place("i0"), "$align")
            assertEquals("20x0", sizeOf("i1"), "$align keeps the height of a child")
        }
        show(flexBox(Base(listOf(square("i0", 20), wrapping))).copy(alignItems = FlexAlignItemsSchema.Stretch))
        assertEquals("20,0 20x100", place("i1"))
    }

    @Test
    fun aLineOfTextsCanShareItsBaseline() = tileScreenTest {
        suspend fun baselines(align: FlexAlignItemsSchema): List<Int> {
            val texts = listOf(text("i0", "x", 32), text("i1", "x", 12))
            show(flexBox(Base(texts)).copy(alignItems = align))
            return texts.map { (place(it.id).substringBefore(" ").substringAfter(",").toInt() + textLayout(it.id).firstBaseline).toInt() }
        }
        baselines(FlexAlignItemsSchema.Baseline).let { (first, second) -> assertEquals(first, second) }
        baselines(FlexAlignItemsSchema.Start).let { (first, second) -> assertNotEquals(first, second) }
    }

    @Test
    fun wrapDecidesWhetherAndWhereLinesStart() = tileScreenTest {
        show(flexBox(threeInTwoLines))
        assertEquals(1, starts(3).map { it.substringAfter(",") }.toSet().size, "one line by default")
        mapOf(
            FlexWrapSchema.Wrap to listOf("0,0", "40,0", "0,20"),
            FlexWrapSchema.WrapReverse to listOf("0,80", "40,80", "0,60")
        ).forEach { (wrap, expected) ->
            show(flexBox(threeInTwoLines).copy(wrap = wrap))
            assertEquals(expected, starts(3), "$wrap")
        }
    }

    @Test
    fun alignContentSharesTheSpaceTheLinesLeave() = tileScreenTest {
        mapOf(
            FlexAlignContentSchema.Start to listOf(0, 20),
            FlexAlignContentSchema.Center to listOf(30, 50),
            FlexAlignContentSchema.End to listOf(60, 80),
            FlexAlignContentSchema.SpaceBetween to listOf(0, 80),
            FlexAlignContentSchema.SpaceAround to listOf(15, 65),
            FlexAlignContentSchema.Stretch to listOf(0, 50)
        ).forEach { (align, expected) ->
            show(flexBox(threeInTwoLines).copy(wrap = FlexWrapSchema.Wrap, alignContent = align))
            assertEquals(expected, listOf("i0", "i2").map { place(it).substringBefore(" ").substringAfter(",").toInt() }, "$align")
        }
    }

    @Test
    fun theGapsSeparateChildrenAndLines() = tileScreenTest {
        show(flexBox(threeInTwoLines).copy(wrap = FlexWrapSchema.Wrap, columnGap = 15, rowGap = 7))
        assertEquals(listOf("0,0", "55,0", "0,27"), starts(3))
        show(flexBox(threeInTwoLines).copy(wrap = FlexWrapSchema.Wrap, columnGap = 21))
        assertEquals(listOf("0,0", "0,20", "0,40"), starts(3), "a gap counts when deciding what fits")
    }

    @Test
    fun aChildSaysHowItGrowsShrinksAndPlacesItself() = tileScreenTest {
        fun flex(id: String, grow: Float? = null, shrink: Float? = null, basis: Flex.FlexBasis? = null, self: Flex.FlexAlignSelf? = null, order: Int? = null) =
            block(id, 0, 0, style = sized(Flex(grow, shrink, basis, self, order), SizeSchema.Behavior.Vertical.Fixed(20)))
        suspend fun widths(vararg children: TileSchema): List<Int> {
            show(flexBox(Base(children.toList())))
            return children.map { sizeOf(it.id).substringBefore("x").toInt() }
        }
        assertEquals(listOf(20, 20, 60), widths(square("i0", 20), flex("i1", grow = 1f), flex("i2", grow = 3f)), "grow shares what is left")
        assertEquals(listOf(30, 25), widths(flex("i0", basis = Flex.FlexBasis.Fixed(30)), flex("i1", basis = Flex.FlexBasis.Fraction(0.25f))), "basis")
        assertEquals(
            listOf(80, 20),
            widths(flex("i0", basis = Flex.FlexBasis.Fixed(80), shrink = 0f), flex("i1", basis = Flex.FlexBasis.Fixed(80), shrink = 1f)), "shrink"
        )

        show(flexBox(Base(listOf(flex("i0", basis = Flex.FlexBasis.Fixed(20), self = Flex.FlexAlignSelf.End), square("i1", 20)))))
        assertEquals(listOf("0,80", "20,0"), starts(2), "alignSelf")
        show(flexBox(Base(listOf(flex("i0", basis = Flex.FlexBasis.Fixed(20), order = 1), square("i1", 20)))))
        assertEquals(listOf("20,0", "0,0"), starts(2), "order")
    }
}
