package dev.catbit.mosaic.server.builder.tile.builders.grouping

import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.FlowRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyRowTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.PagerTileSchema
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToBottom
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ContainerParametersBuilderTest {

    private inline fun <reified T> build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as T

    private val padding = PaddingSchema(top = 1, end = 2, bottom = 3, start = 4)

    @Test
    fun untouchedTilesHaveNoneOfTheNewFields() {
        val lc = build<LazyColumnTileSchema> { LazyColumn { } }
        val lr = build<LazyRowTileSchema> { LazyRow { } }
        val pager = build<PagerTileSchema> { Pager { } }
        val flow = build<FlowRowTileSchema> { FlowRow { } }

        listOf(lc.contentPadding, lc.reverseLayout, lc.userScrollEnabled, lr.contentPadding, lr.reverseLayout, lr.userScrollEnabled)
            .forEach { assertNull(it) }
        listOf(pager.verticalAlignment, pager.userScrollEnabled, pager.reverseLayout).forEach { assertNull(it) }
        listOf(flow.itemVerticalAlignment, flow.maxLines, flow.overflow).forEach { assertNull(it) }
    }

    @Test
    fun theLazyListParametersReachTheSchema() {
        val lc = build<LazyColumnTileSchema> { LazyColumn(contentPadding = padding, reverseLayout = true, userScrollEnabled = false) { } }
        val lr = build<LazyRowTileSchema> { LazyRow(contentPadding = padding, reverseLayout = true, userScrollEnabled = false) { } }

        listOf(lc.contentPadding to lr.contentPadding).forEach { (a, b) -> assertEquals(padding, a); assertEquals(padding, b) }
        assertEquals(true, lc.reverseLayout)
        assertEquals(false, lc.userScrollEnabled)
        assertEquals(true, lr.reverseLayout)
        assertEquals(false, lr.userScrollEnabled)
    }

    @Test
    fun thePagerParametersReachTheSchema() {
        val pager = build<PagerTileSchema> {
            Pager(verticalAlignment = alignVerticallyToBottom(), userScrollEnabled = false, reverseLayout = true) { }
        }

        assertEquals(AlignmentSchema.Vertical.Bottom, pager.verticalAlignment)
        assertEquals(false, pager.userScrollEnabled)
        assertEquals(true, pager.reverseLayout)
    }

    @Test
    fun theFlowRowParametersAndOverflowHelpersReachTheSchema() {
        val visible = build<FlowRowTileSchema> {
            FlowRow(itemVerticalAlignment = alignVerticallyToCenter(), maxLines = 2, overflow = flowOverflowVisible()) { }
        }
        val clip = build<FlowRowTileSchema> { FlowRow(overflow = flowOverflowClip()) { } }

        assertEquals(AlignmentSchema.Vertical.Center, visible.itemVerticalAlignment)
        assertEquals(2, visible.maxLines)
        assertEquals(FlowRowTileSchema.FlowOverflowSchema.Visible, visible.overflow)
        assertEquals(FlowRowTileSchema.FlowOverflowSchema.Clip, clip.overflow)
    }
}
