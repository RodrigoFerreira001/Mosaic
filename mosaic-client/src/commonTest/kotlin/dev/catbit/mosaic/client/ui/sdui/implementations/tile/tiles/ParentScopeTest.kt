package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.TilesEndpoint
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What a style asks of the direct parent (`weight`, `span`, `flex`, `fillRow`, `align`, `matchParentSize`)
 * is answered by the direct parent only. Each test puts a container between a child and every kind of
 * grandparent, and expects the child exactly where it is with no grandparent at all.
 */
class ParentScopeTest : PlatformUiTest() {

    @Test fun box() = belongsToItsParentOnly("Box", """,$TOP_START""")
    @Test fun surface() = belongsToItsParentOnly("Surface")
    @Test fun card() = belongsToItsParentOnly("Card", ""","kind":"DEFAULT"""")
    @Test fun shimmer() = belongsToItsParentOnly("Shimmer")
    @Test fun pullToRefresh() = belongsToItsParentOnly("PullToRefresh")
    @Test fun selectionContainer() = belongsToItsParentOnly("SelectionContainer")
    @Test fun adaptiveVisibility() = belongsToItsParentOnly("AdaptiveVisibility", ""","width_visibility":{"type":"visible_until","breakpoint":{"type":"extra_large"}},"height_visibility":{"type":"visible_until","breakpoint":{"type":"expanded"}}""")
    @Test fun row() = belongsToItsParentOnly("Row", ROW)
    @Test fun column() = belongsToItsParentOnly("Column", COLUMN)
    @Test fun flowRow() = belongsToItsParentOnly("FlowRow")
    @Test fun grid() = belongsToItsParentOnly("Grid", ""","columns":[{"type":"fixed","value":20},{"type":"fixed","value":20}]""")
    @Test fun flexBox() = belongsToItsParentOnly("FlexBox")
    @Test fun pager() = belongsToItsParentOnly("Pager")
    @Test fun verticalPager() = belongsToItsParentOnly("VerticalPager")
    @Test fun carousel() = belongsToItsParentOnly("Carousel", ""","carouselType":{"type":"uncontained","itemWidth":30}""")
    @Test fun heroCarousel() = belongsToItsParentOnly("HorizontalCenteredHeroCarousel")
    @Test fun lazyColumn() = belongsToItsParentOnly("LazyColumn", COLUMN)
    @Test fun lazyColumnWithAScrollbar() = belongsToItsParentOnly("LazyColumn", """$COLUMN,"displayScrollbar":true""")
    @Test fun lazyRow() = belongsToItsParentOnly("LazyRow", ROW)
    @Test fun lazyRowWithAScrollbar() = belongsToItsParentOnly("LazyRow", """$ROW,"displayScrollbar":true""")
    @Test fun lazyTiles() = belongsToItsParentOnly("LazyTiles", ""","placeholderTiles":[],"failureTiles":[],"url":"https://example.test","method":"GET"""")
    @Test fun lazyVerticalGrid() = belongsToItsParentOnly("LazyVerticalGrid", ""","columns":$CELLS""")
    @Test fun lazyHorizontalGrid() = belongsToItsParentOnly("LazyHorizontalGrid", ""","rows":$CELLS""")
    @Test fun lazyVerticalStaggeredGrid() = belongsToItsParentOnly("LazyVerticalStaggeredGrid", ""","columns":$CELLS""")
    @Test fun lazyHorizontalStaggeredGrid() = belongsToItsParentOnly("LazyHorizontalStaggeredGrid", ""","rows":$CELLS""")
    @Test fun animatedVisibility() = belongsToItsParentOnly("AnimatedVisibility", ""","enter":[],"exit":[]""")
    @Test fun animatedTransform() = belongsToItsParentOnly("AnimatedTransform")
    @Test fun animatedContent() = belongsToItsParentOnly("AnimatedContent") { child -> ""","currentKey":"a","contents":[{"key":"a","tiles":[$child]}]""" }
    @Test fun systemBroadcastListener() = belongsToItsParentOnly("SystemBroadcastListener")
    @Test fun popup() = belongsToItsParentOnly("Popup", ""","popupTiles":[],"expanded":false,$TOP_START,"offsetX":0,"offsetY":0,"focusable":false,"dismissOnBackPress":true,"dismissOnClickOutside":true""")
    @Test fun menu() = belongsToItsParentOnly("Menu", ""","items":[],"expanded":false""")
    @Test fun tooltip() = belongsToItsParentOnly("Tooltip", ""","text":"tip","position":"above","showCaret":false""")
    @Test fun aSlotOfAListItem() = belongsToItsParentOnly("ListItem") { child -> ""","headline":$child""" }

    private fun belongsToItsParentOnly(type: String, fields: String = "") =
        belongsToItsParentOnly(type) { child -> """$fields,"tiles":[$child]""" }

    private fun belongsToItsParentOnly(type: String, fields: (child: String) -> String) = tileScreenTest {
        given { additionalModule = TilesEndpoint().module }

        val alone = given { places(type, fields) { it } }

        forEachCase(GRANDPARENTS) { (grandparent, extra) ->
            val nested = whenever {
                places(type, fields) { """{"type":"$grandparent","id":"g${it.hashCode()}",${style(fixed(SIDE), fixed(SIDE))},"tiles":[$it]$extra}""" }
            }

            then { assertEquals(alone, nested, "children of a $type inside a $grandparent") }
        }
    }

    /** Where each kind of child is inside its parent, and its size. */
    private suspend fun TileScreen.places(type: String, fields: (child: String) -> String, inside: (String) -> String): Map<String, String> {
        val containers = CHILDREN.entries.withIndex().joinToString(",") { (index, child) ->
            inside("""{"type":"$type","id":"m$index",${style(fixed(SIDE), fixed(SIDE))}${fields("""{"type":"Box","id":"c$index",${child.value},$TOP_START,"tiles":[]}""")}}""")
        }
        show(decodeTile("""{"type":"Column","id":"tile",${style(fixed(SIDE), """{"type":"wrap"}""")}$COLUMN,"tiles":[$containers]}"""))

        return CHILDREN.keys.withIndex().associate { (index, name) ->
            val parent = node("m$index").fetchSemanticsNode()
            val child = node("c$index").fetchSemanticsNode()
            name to "${child.positionInRoot - parent.positionInRoot} ${child.size}"
        }
    }

    private companion object {
        const val SIDE = 48
        const val TOP_START = """"alignment":{"type":"top_start"}"""
        const val COLUMN = ""","arrangement":{"type":"Top"},"alignment":{"type":"start"}"""
        const val ROW = ""","arrangement":{"type":"Start"},"alignment":{"type":"top"}"""
        const val CELLS = """{"type":"fixed","count":1}"""

        fun fixed(value: Int) = """{"type":"fixed","value":$value}"""

        fun style(width: String, height: String, extra: String = "") =
            """"visibility":"VISIBLE","style":{"size":{"width":$width,"height":$height}$extra}"""

        val CHILDREN = mapOf(
            "width weight" to style("""{"type":"weight","value":1}""", fixed(10)),
            "height weight" to style(fixed(10), """{"type":"weight","value":1}"""),
            "span" to style("""{"type":"span","value":2}""", fixed(10)),
            "flex" to style("""{"type":"flex","grow":1}""", fixed(10)),
            "fill row" to style(fixed(10), """{"type":"fillRow"}"""),
            "align in a box" to style(fixed(10), fixed(10), ""","align":{"type":"bottom_end"}"""),
            "align in a column" to style(fixed(10), fixed(10), ""","align":{"type":"end"}"""),
            "align in a row" to style(fixed(10), fixed(10), ""","align":{"type":"bottom"}"""),
            "match parent" to style(fixed(10), fixed(10), ""","matchParentSize":true"""),
        )

        val GRANDPARENTS = mapOf(
            "Box" to ""","alignment":{"type":"top_start"}""",
            "Row" to ROW,
            "Column" to COLUMN,
            "FlowRow" to "",
            "Grid" to ""","columns":[{"type":"fixed","value":48}]""",
            "FlexBox" to "",
            "LazyColumn" to COLUMN,
        )
    }
}
