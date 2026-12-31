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
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ContainerParametersBuilderTest {

    private inline fun <reified T> build(block: TileSchemaBuilderScope.() -> Unit) =
        TileSchemaBuilderScope().apply(block).build().single() as T

    private val padding = PaddingSchema(top = 1, end = 2, bottom = 3, start = 4)

    @Test
    fun anUntouchedLazyColumnHasNoOptionalFields() = testCase {
        val lc = whenever { build<LazyColumnTileSchema> { LazyColumn { } } }

        then { listOf(lc.contentPadding, lc.reverseLayout, lc.userScrollEnabled).forEach { assertNull(it) } }
    }

    @Test
    fun anUntouchedLazyRowHasNoOptionalFields() = testCase {
        val lr = whenever { build<LazyRowTileSchema> { LazyRow { } } }

        then { listOf(lr.contentPadding, lr.reverseLayout, lr.userScrollEnabled).forEach { assertNull(it) } }
    }

    @Test
    fun anUntouchedPagerHasNoOptionalFields() = testCase {
        val pager = whenever { build<PagerTileSchema> { Pager { } } }

        then { listOf(pager.verticalAlignment, pager.userScrollEnabled, pager.reverseLayout).forEach { assertNull(it) } }
    }

    @Test
    fun anUntouchedFlowRowHasNoOptionalFields() = testCase {
        val flow = whenever { build<FlowRowTileSchema> { FlowRow { } } }

        then { listOf(flow.itemVerticalAlignment, flow.maxLines, flow.overflow).forEach { assertNull(it) } }
    }

    @Test
    fun theLazyListParametersReachTheSchema() = testCase {
        val lc = given { build<LazyColumnTileSchema> { LazyColumn(contentPadding = padding, reverseLayout = true, userScrollEnabled = false) { } } }

        val lr = whenever { build<LazyRowTileSchema> { LazyRow(contentPadding = padding, reverseLayout = true, userScrollEnabled = false) { } } }

        then {
            listOf(lc.contentPadding to lr.contentPadding).forEach { (a, b) -> assertEquals(padding, a); assertEquals(padding, b) }
            assertEquals(true, lc.reverseLayout)
            assertEquals(false, lc.userScrollEnabled)
            assertEquals(true, lr.reverseLayout)
            assertEquals(false, lr.userScrollEnabled)
        }
    }

    @Test
    fun thePagerParametersReachTheSchema() = testCase {
        val pager = whenever {
            build<PagerTileSchema> {
                Pager(verticalAlignment = alignVerticallyToBottom(), userScrollEnabled = false, reverseLayout = true) { }
            }
        }

        then {
            assertEquals(AlignmentSchema.Vertical.Bottom, pager.verticalAlignment)
            assertEquals(false, pager.userScrollEnabled)
            assertEquals(true, pager.reverseLayout)
        }
    }

    @Test
    fun theFlowRowParametersAndOverflowHelpersReachTheSchema() = testCase {
        val visible = given {
            build<FlowRowTileSchema> {
                FlowRow(itemVerticalAlignment = alignVerticallyToCenter(), maxLines = 2, overflow = flowOverflowVisible()) { }
            }
        }

        val clip = whenever { build<FlowRowTileSchema> { FlowRow(overflow = flowOverflowClip()) { } } }

        then {
            assertEquals(AlignmentSchema.Vertical.Center, visible.itemVerticalAlignment)
            assertEquals(2, visible.maxLines)
            assertEquals(FlowRowTileSchema.FlowOverflowSchema.Visible, visible.overflow)
            assertEquals(FlowRowTileSchema.FlowOverflowSchema.Clip, clip.overflow)
        }
    }
}
