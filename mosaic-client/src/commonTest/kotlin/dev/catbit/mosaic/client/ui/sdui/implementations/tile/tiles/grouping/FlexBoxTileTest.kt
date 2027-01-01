package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import kotlin.test.assertTrue
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.SimpleTextTileSchema
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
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
    fun itIsAContainer() = tileScreenTest {
        isAContainer { flexBox(it) }
    }

    @Test
    fun itFiltersItsChildren() = tileScreenTest {
        filtersItsChildren { term, tiles -> flexBox(Base(tiles), term) }
    }

    @Test
    fun theDirectionLaysTheChildrenAlongItsAxis() = tileScreenTest {
        val table = given {
            mapOf(
                flexBox(two) to listOf("0,0", "20,0"),
                flexBox(two).copy(direction = FlexDirectionSchema.Row) to listOf("0,0", "20,0"),
                flexBox(two).copy(direction = FlexDirectionSchema.RowReverse) to listOf("80,0", "60,0"),
                flexBox(two).copy(direction = FlexDirectionSchema.Column) to listOf("0,0", "0,20"),
                flexBox(two).copy(direction = FlexDirectionSchema.ColumnReverse) to listOf("0,80", "0,40")
            )
        }

        forEachCase(table) { (tile, expected) ->
            whenever { show(tile) }

            then { assertEquals(expected, starts(2), "${tile.direction}") }
        }
    }

    @Test
    fun justifyContentSharesTheFreeSpaceOfTheMainAxis() = tileScreenTest {
        forEachCase(mapOf(
            FlexJustifyContentSchema.Start to listOf(0, 20),
            FlexJustifyContentSchema.Center to listOf(30, 50),
            FlexJustifyContentSchema.End to listOf(60, 80),
            FlexJustifyContentSchema.SpaceBetween to listOf(0, 80),
            FlexJustifyContentSchema.SpaceAround to listOf(15, 65),
            FlexJustifyContentSchema.SpaceEvenly to listOf(20, 60)
        )) { (justify, expected) ->
            given {
                show(flexBox(Base(List(2) { square("i$it", 20) })).copy(justifyContent = justify))
                assertEquals(expected.map { "$it,0" }, starts(2), "$justify")
            }

            whenever { update("direction" to "column") }

            then { assertEquals(expected.map { "0,$it" }, starts(2), "$justify, in a column") }
        }
    }

    @Test
    fun alignItemsPlacesTheChildrenAcrossTheirLine() = tileScreenTest {
        val wrapping = given { block("i1", 0, 0, style = sized(SizeSchema.Behavior.Horizontal.Fixed(20))) }

        val table = given {
            mapOf(
                FlexAlignItemsSchema.Start to listOf("0,0 20x20", "20x0"),
                FlexAlignItemsSchema.Center to listOf("0,40 20x20", "20x0"),
                FlexAlignItemsSchema.End to listOf("0,80 20x20", "20x0"),
                FlexAlignItemsSchema.Stretch to listOf("0,0 20x100", "20x100")
            )
        }

        forEachCase(table) { (align, expected) ->
            whenever { show(flexBox(Base(listOf(square("i0", 20), wrapping))).copy(alignItems = align)) }

            then { assertEquals(expected, listOf(place("i0"), sizeOf("i1")), "only Stretch changes the height of a child") }
        }
    }

    @Test
    fun aChildCanAlignItselfInsteadOfFollowingTheLine() = tileScreenTest {
        forEachCase(
            mapOf(
                null to "0,40 20x20",
                Flex.FlexAlignSelf.Auto to "0,40 20x20",
                Flex.FlexAlignSelf.Start to "0,0 20x20",
                Flex.FlexAlignSelf.Center to "0,40 20x20",
                Flex.FlexAlignSelf.End to "0,80 20x20",
                Flex.FlexAlignSelf.Stretch to "0,0 20x100"
            )
        ) { (self, expected) ->
            val flex = given { Flex(grow = null, shrink = null, basis = Flex.FlexBasis.Fixed(20), alignSelf = self, order = null) }

            val height = given { if (self == Flex.FlexAlignSelf.Stretch) SizeSchema.Behavior.Vertical.Wrap else SizeSchema.Behavior.Vertical.Fixed(20) }

            whenever { show(flexBox(Base(listOf(block("i0", 0, 0, style = sized(flex, height))))).copy(alignItems = FlexAlignItemsSchema.Center)) }

            then { assertEquals(expected, place("i0")) }
        }
    }

    @Test
    fun aLineOfTextsCanShareItsBaseline() = tileScreenTest {
        val texts = given { listOf(text("i0", "x", 32), text("i1", "x", 12)) }

        forEachCase(mapOf(FlexAlignItemsSchema.Baseline to true, FlexAlignItemsSchema.Start to false)) { (align, shared) ->
            whenever { show(flexBox(Base(texts)).copy(alignItems = align)) }

            then {
                val (first, second) = texts.map { (place(it.id).substringBefore(" ").substringAfter(",").toInt() + textLayout(it.id).firstBaseline).toInt() }
                assertEquals(shared, first == second, "$first, $second")
            }
        }
    }

    @Test
    fun childrenCanShareTheirBaselineByThemselvesAndKeepTheirOwnWidth() = tileScreenTest {
        val flex = given { Flex(grow = null, shrink = null, basis = Flex.FlexBasis.Auto, alignSelf = Flex.FlexAlignSelf.Baseline, order = null) }

        val texts = given { listOf(text("i0", "x", 32), text("i1", "x", 12)).map { (it as SimpleTextTileSchema).copy(style = sized(flex)) } }

        whenever { show(flexBox(Base(texts)).copy(alignItems = FlexAlignItemsSchema.Start)) }

        then {
            val (first, second) = texts.map { (place(it.id).substringBefore(" ").substringAfter(",").toInt() + textLayout(it.id).firstBaseline).toInt() }
            assertEquals(first, second)
            assertTrue(sizeOf("i0").substringBefore("x").toInt() > sizeOf("i1").substringBefore("x").toInt())
        }
    }

    @Test
    fun wrapDecidesWhetherAndWhereLinesStart() = tileScreenTest {
        case("one line by default") {
            whenever { show(flexBox(threeInTwoLines)) }

            then { assertEquals(1, starts(3).map { it.substringAfter(",") }.toSet().size) }
        }

        forEachCase(mapOf(FlexWrapSchema.Wrap to listOf("0,0", "40,0", "0,20"), FlexWrapSchema.WrapReverse to listOf("0,80", "40,80", "0,60"))) { (wrap, expected) ->
            whenever { show(flexBox(threeInTwoLines).copy(wrap = wrap)) }

            then { assertEquals(expected, starts(3)) }
        }
    }

    @Test
    fun alignContentSharesTheSpaceTheLinesLeave() = tileScreenTest {
        forEachCase(mapOf(
            FlexAlignContentSchema.Start to listOf(0, 20),
            FlexAlignContentSchema.Center to listOf(30, 50),
            FlexAlignContentSchema.End to listOf(60, 80),
            FlexAlignContentSchema.SpaceBetween to listOf(0, 80),
            FlexAlignContentSchema.SpaceAround to listOf(15, 65),
            FlexAlignContentSchema.Stretch to listOf(0, 50)
        )) { (align, expected) ->
            whenever { show(flexBox(threeInTwoLines).copy(wrap = FlexWrapSchema.Wrap, alignContent = align)) }

            then { assertEquals(expected, listOf("i0", "i2").map { place(it).substringBefore(" ").substringAfter(",").toInt() }, "$align") }
        }
    }

    @Test
    fun theGapsSeparateChildrenAndLines() = tileScreenTest {
        given {
            show(flexBox(threeInTwoLines).copy(wrap = FlexWrapSchema.Wrap, columnGap = 15, rowGap = 7))
            assertEquals(listOf("0,0", "55,0", "0,27"), starts(3))
        }

        whenever { show(flexBox(threeInTwoLines).copy(wrap = FlexWrapSchema.Wrap, columnGap = 21)) }

        then { assertEquals(listOf("0,0", "0,20", "0,40"), starts(3), "a gap counts when deciding what fits") }
    }

    @Test
    fun theChildrenThatGrowShareWhatIsLeft() = tileScreenTest {
        val result = whenever { widths(square("i0", 20), flex("i1", grow = 1f), flex("i2", grow = 3f)) }

        then { assertEquals(listOf(20, 20, 60), result) }
    }

    @Test
    fun theBasisIsTheWidthAChildStartsFrom() = tileScreenTest {
        val result = whenever { widths(flex("i0", basis = Flex.FlexBasis.Fixed(30)), flex("i1", basis = Flex.FlexBasis.Fraction(0.25f))) }

        then { assertEquals(listOf(30, 25), result) }
    }

    @Test
    fun onlyTheChildrenThatShrinkGiveUpTheWidthThatIsMissing() = tileScreenTest {
        val result = whenever {
            widths(flex("i0", basis = Flex.FlexBasis.Fixed(80), shrink = 0f), flex("i1", basis = Flex.FlexBasis.Fixed(80), shrink = 1f))
        }

        then { assertEquals(listOf(80, 20), result) }
    }

    @Test
    fun aChildAlignsItself() = tileScreenTest {
        whenever { show(flexBox(Base(listOf(flex("i0", basis = Flex.FlexBasis.Fixed(20), self = Flex.FlexAlignSelf.End), square("i1", 20))))) }

        then { assertEquals(listOf("0,80", "20,0"), starts(2)) }
    }

    @Test
    fun theOrderOfAChildMovesItAfterTheOthers() = tileScreenTest {
        whenever { show(flexBox(Base(listOf(flex("i0", basis = Flex.FlexBasis.Fixed(20), order = 1), square("i1", 20))))) }

        then { assertEquals(listOf("20,0", "0,0"), starts(2)) }
    }

    private fun flex(id: String, grow: Float? = null, shrink: Float? = null, basis: Flex.FlexBasis? = null, self: Flex.FlexAlignSelf? = null, order: Int? = null) =
        block(id, 0, 0, style = sized(Flex(grow, shrink, basis, self, order), SizeSchema.Behavior.Vertical.Fixed(20)))

    private suspend fun TileScreen.widths(vararg children: TileSchema): List<Int> {
        show(flexBox(Base(children.toList())))
        return children.map { sizeOf(it.id).substringBefore("x").toInt() }
    }
}
