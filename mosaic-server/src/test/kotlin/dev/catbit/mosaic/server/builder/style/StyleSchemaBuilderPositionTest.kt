package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToEnd
import dev.catbit.mosaic.server.builder.placement.alignToTopEnd
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToBottom
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StyleSchemaBuilderPositionTest {

    private fun style(block: StyleSchemaBuilderScope.() -> Unit) = StyleSchemaBuilderScope().apply(block).buildStyle()

    @Test
    fun anUntouchedStyleHasNeitherField() = testCase {
        val built = whenever { style { } }

        then {
            assertNull(built.align)
            assertNull(built.matchParentSize)
        }
    }

    @Test
    fun theAlignmentHelpersOfEveryKindReachTheStyle() = testCase {
        val results = whenever {
            listOf(
                style { align(alignToTopEnd()) }.align,
                style { align(alignHorizontallyToEnd()) }.align,
                style { align(alignVerticallyToBottom()) }.align
            )
        }

        then {
            assertEquals(listOf(AlignmentSchema.TwoDimensional.TopEnd, AlignmentSchema.Horizontal.End, AlignmentSchema.Vertical.Bottom), results)
        }
    }

    @Test
    fun matchParentSizeDefaultsToTrueAndCanBeTurnedOff() = testCase {
        val results = whenever { listOf(style { matchParentSize() }.matchParentSize, style { matchParentSize(false) }.matchParentSize) }

        then { assertEquals(listOf(true, false), results) }
    }

    @Test
    fun theLastCallWins() = testCase {
        val built = whenever {
            style {
                align(alignToTopEnd())
                align(alignHorizontallyToEnd())
            }
        }

        then { assertEquals(AlignmentSchema.Horizontal.End, built.align) }
    }
}
