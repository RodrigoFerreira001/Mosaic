package dev.catbit.mosaic.server.builder.tile.builders.list

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.ListItemTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.list.SegmentedListItemTileSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToTop
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.listItemColors
import dev.catbit.mosaic.server.builder.style.listItemElevation
import dev.catbit.mosaic.server.builder.style.listItemShapes
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.divider.HorizontalDivider
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class ListItemTileSchemaBuildersTest {

    private fun build(block: TileSchemaBuilderScope.() -> Unit) = TileSchemaBuilderScope().apply(block).build().single()

    @Test
    fun anUntouchedListItemHasOnlyItsHeadline() = testCase {
        val l = whenever { build { ListItem { HorizontalDivider(id = "h") } } as ListItemTileSchema }

        then {
            assertEquals("h", l.headline.id)
            listOf(
                l.overline, l.supporting, l.leading, l.trailing, l.colors, l.tonalElevation, l.shadowElevation, l.elevation,
                l.shapes, l.enabled, l.selected, l.checked, l.verticalAlignment, l.contentPadding, l.onLongClickLabel
            ).forEach { assertNull(it) }
        }
    }

    @Test
    fun everyListItemParameterAndSlotReachesTheSchema() = testCase {
        val l = whenever {
            build {
                ListItem(
                    id = "l", colors = listItemColors(containerColor = color(themeColorPrimary())),
                    tonalElevation = elevation(1), shadowElevation = elevation(2),
                    elevation = listItemElevation(elevation(3), elevation(4)), shapes = listItemShapes(shape = circleShape()),
                    enabled = false, selected = true, checked = false, verticalAlignment = alignVerticallyToTop(),
                    contentPadding = paddingValues(all = 8), onLongClickLabel = "label",
                    overline = { HorizontalDivider(id = "o") }, supporting = { HorizontalDivider(id = "s") },
                    leading = { HorizontalDivider(id = "le") }, trailing = { HorizontalDivider(id = "t") }
                ) { HorizontalDivider(id = "h") }
            } as ListItemTileSchema
        }

        then {
            assertEquals(listOf("o", "s", "le", "t", "h"), listOf(l.overline, l.supporting, l.leading, l.trailing, l.headline).map { it?.id })
            assertEquals(color(themeColorPrimary()), l.colors?.containerColor)
            assertEquals(ElevationSchema.Dp(1), l.tonalElevation)
            assertEquals(ElevationSchema.Dp(2), l.shadowElevation)
            assertEquals(ElevationSchema.Dp(4), l.elevation?.draggedElevation)
            assertEquals(circleShape(), l.shapes?.shape)
            assertEquals(listOf(false, true, false), listOf(l.enabled, l.selected, l.checked))
            assertEquals("label", l.onLongClickLabel)
        }
    }

    @Test
    fun theSegmentedItemRequiresItsShapesAndKeepsTheRest() = testCase {
        val s = whenever {
            build {
                SegmentedListItem(
                    shapes = listItemShapes(shape = rectangleShape()), colors = listItemColors(contentColor = color(themeColorPrimary())),
                    elevation = listItemElevation(draggedElevation = elevation(6)), selected = true, onLongClickLabel = "x",
                    leading = { HorizontalDivider(id = "le") }
                ) { HorizontalDivider(id = "h") }
            } as SegmentedListItemTileSchema
        }

        then {
            assertEquals(rectangleShape(), s.shapes.shape)
            assertEquals(color(themeColorPrimary()), s.colors?.contentColor)
            assertEquals(ElevationSchema.Dp(6), s.elevation?.draggedElevation)
            assertEquals("le", s.leading?.id)
            assertNull(s.supporting)
        }
    }

    @Test
    fun theColorsShapesAndElevationHelpersCoverEveryField() = testCase {
        val colors = given {
            listItemColors(
                containerColor = ColorSchema.Hex("#000001"), disabledLeadingContentColor = ColorSchema.Hex("#000002"),
                selectedSupportingContentColor = ColorSchema.Hex("#000003"), draggedTrailingContentColor = ColorSchema.Hex("#000004")
            )
        }

        val shapes = whenever { listItemShapes(pressedShape = circleShape(), focusedShape = circleShape(), hoveredShape = rectangleShape()) }

        then {
            assertEquals(ColorSchema.Hex("#000002"), colors.disabledLeadingContentColor)
            assertEquals(ColorSchema.Hex("#000004"), colors.draggedTrailingContentColor)
            assertNull(colors.contentColor)
            assertEquals(rectangleShape(), shapes.hoveredShape)
            assertNull(shapes.shape)
        }
    }

    @Test
    fun aListItemWithoutAHeadlineFails() = testCase {
        val failure = whenever { failureOf { build { ListItem {} } } }

        then { assertIs<IllegalArgumentException>(failure) }
    }
}
