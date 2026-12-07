package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToEnd
import dev.catbit.mosaic.server.builder.placement.alignToTopEnd
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToBottom
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StyleSchemaBuilderPositionTest {

    private fun style(block: StyleSchemaBuilderScope.() -> Unit) = StyleSchemaBuilderScope().apply(block).buildStyle()

    @Test
    fun anUntouchedStyleHasNeitherField() {
        val built = style { }

        assertNull(built.align)
        assertNull(built.matchParentSize)
    }

    @Test
    fun theAlignmentHelpersOfEveryKindReachTheStyle() {
        assertEquals(AlignmentSchema.TwoDimensional.TopEnd, style { align(alignToTopEnd()) }.align)
        assertEquals(AlignmentSchema.Horizontal.End, style { align(alignHorizontallyToEnd()) }.align)
        assertEquals(AlignmentSchema.Vertical.Bottom, style { align(alignVerticallyToBottom()) }.align)
    }

    @Test
    fun matchParentSizeDefaultsToTrueAndCanBeTurnedOff() {
        assertEquals(true, style { matchParentSize() }.matchParentSize)
        assertEquals(false, style { matchParentSize(false) }.matchParentSize)
    }

    @Test
    fun theLastCallWins() {
        val built = style {
            align(alignToTopEnd())
            align(alignHorizontallyToEnd())
        }

        assertEquals(AlignmentSchema.Horizontal.End, built.align)
    }
}
