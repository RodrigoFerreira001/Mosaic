package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars

import androidx.compose.foundation.layout.height
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.toSize
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.isNotInteractive
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list.plainText
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.TestCase
import kotlinx.collections.immutable.toPersistentList
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private fun weighted(id: String, weight: Float) = checkbox(id).copy(
    style = StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Weight(weight), SizeSchema.Behavior.Vertical.Fixed(20)))
)

/** The tiles of the row of a bar share its width by their weights, whatever holds the bar. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.theRowSharesItsWidthByWeight(make: (List<TileSchema>) -> TileSchema) {
    fun TileScreen.width(tag: String) = node(tag).fetchSemanticsNode().size.width

    val bar = given { make(listOf(weighted("one", 1f), weighted("three", 3f))) }

    forEachCase(listOf<List<TileSchema>>(listOf(bar), listOf(column("holder", bar)))) { tiles ->
        whenever { show(*tiles.toTypedArray()) }

        then {
            assertTrue(width("one") > 20, "one is ${width("one")} wide")
            assertEquals(3f, width("three").toFloat() / width("one"), 0.1f)
        }
    }
}

/** The tiles of the row of a bar can each choose where they are across it. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.theRowAlignsEachTile(make: (List<TileSchema>) -> TileSchema) {
    val alignments = given { listOf(AlignmentSchema.Vertical.Top, AlignmentSchema.Vertical.Center, AlignmentSchema.Vertical.Bottom) }

    given {
        show(make(alignments.mapIndexed { index, alignment -> plainText("$index", fixedStyle(20, 10).copy(align = alignment)) } + plainText("tall", fixedStyle(20, 40))))
    }

    val tops = whenever { alignments.indices.map { place("$it").top } }

    then { assertTrue(tops[0] < tops[1] && tops[1] < tops[2], "$tops") }
}

/** Where the tile tagged [tag] is, from the top start of the bar; the title of a medium or large bar is there twice, the shown one last. */
@OptIn(ExperimentalTestApi::class)
fun TileScreen.place(tag: String): Rect = onAllNodesWithTag(tag, useUnmergedTree = true).onLast().fetchSemanticsNode().let {
    Rect(it.positionInRoot - node().fetchSemanticsNode().positionInRoot, it.size.toSize())
}

/** The bar neither fires nor offers a gesture, whatever events it declares, and its tiles still do. */
@OptIn(ExperimentalTestApi::class)
suspend fun TestCase<TileScreen>.onlyItsTilesAreClickable(tile: TileSchema, inside: String) {
    case("a tap on the bar") {
        given {
            show(tile)
            node().assert(isNotInteractive)
        }

        whenever {
            node().performTouchInput { click(Offset(width - 2f, height - 2f)) }
            waitForIdle()
        }

        then { assertEquals(emptyList(), harness.ran) }
    }

    case("a tap on its tile") {
        whenever {
            node(inside).performClick()
            waitForIdle()
        }

        then { node(inside).assertIsOn() }
    }
}

val barListeners = listOf(listener("click", EventTriggers.onClick()), listener("long", EventTriggers.onLongPress())).toPersistentList()

fun decodeTile(json: String): TileSchema = MosaicSerializer().decodeFromString(PolymorphicSerializer(TileSchema::class), json)

const val REQUIRED = """"id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE""""
