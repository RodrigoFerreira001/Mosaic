package dev.catbit.mosaic.server.builder

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPageChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.text.AutoSizeSchema
import dev.catbit.mosaic.core.data.schemas.text.FontFamilySchema
import dev.catbit.mosaic.core.data.schemas.text.FontStyleSchema
import dev.catbit.mosaic.core.data.schemas.text.FontWeightSchema
import dev.catbit.mosaic.core.data.schemas.text.TextAlignSchema
import dev.catbit.mosaic.core.data.schemas.text.TextDecorationSchema
import dev.catbit.mosaic.core.data.schemas.text.TextOverflowSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.GridCellsSchema
import dev.catbit.mosaic.core.data.schemas.typography.TypographySchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorSecondary
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.icon.sharpIcon
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToEnd
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToBottom
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.text.stepBasedAutoSize
import dev.catbit.mosaic.server.builder.tile.TileList
import dev.catbit.mosaic.server.builder.tile.builders.divider.HorizontalDivider
import dev.catbit.mosaic.server.builder.tile.builders.grouping.adaptiveGridCells
import dev.catbit.mosaic.server.builder.tile.builders.grouping.fixedGridCells
import dev.catbit.mosaic.server.builder.tile.builders.grouping.fixedSizeGridCells
import dev.catbit.mosaic.server.builder.tile.invisible
import dev.catbit.mosaic.server.builder.tile.visible
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.trigger.on_page_changed.onPageChangedToIndex
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ParameterHelpersTest {

    @Test
    fun colorBuildsAHexAnRgbaOrAThemeColor() = testCase {
        val results = whenever { listOf(color("#FF0000"), color(r = 0.1f, g = 0.2f, b = 0.3f, alpha = 0.4f), color(), color(themeColorSecondary(), 0.6f)) }

        then {
            assertEquals(
                listOf(
                    ColorSchema.Hex("#FF0000"),
                    ColorSchema.Rgba(r = 0.1f, g = 0.2f, b = 0.3f, alpha = 0.4f),
                    ColorSchema.Rgba(r = 0f, g = 0f, b = 0f, alpha = 1f),
                    ColorSchema.Theme(ColorSchema.Theme.Color.SECONDARY, alpha = 0.6f)
                ),
                results
            )
        }
    }

    @Test
    fun iconIsAnOutlined24WithoutColorByDefault() = testCase {
        val results = whenever { listOf(icon("home"), icon("star", color = color("#123456"), size = null, style = sharpIcon())) }

        then {
            assertEquals(
                listOf(
                    IconSchema(name = "home", color = null, size = 24, style = IconSchema.Style.OUTLINED),
                    IconSchema(name = "star", color = ColorSchema.Hex("#123456"), size = null, style = IconSchema.Style.SHARP)
                ),
                results
            )
        }
    }

    @Test
    fun spacedByArrangementsAlignToTheStartByDefault() = testCase {
        val results = whenever {
            listOf(
                arrangeVerticallySpacedBy(8),
                arrangeVerticallySpacedBy(12, alignVerticallyToBottom()),
                arrangeHorizontallySpacedBy(4),
                arrangeHorizontallySpacedBy(6, alignHorizontallyToEnd())
            )
        }

        then {
            assertEquals(
                listOf(
                    ArrangementSchema.Vertical.SpacedBy(8, AlignmentSchema.Vertical.Top),
                    ArrangementSchema.Vertical.SpacedBy(12, AlignmentSchema.Vertical.Bottom),
                    ArrangementSchema.Horizontal.SpacedBy(4, AlignmentSchema.Horizontal.Start),
                    ArrangementSchema.Horizontal.SpacedBy(6, AlignmentSchema.Horizontal.End)
                ),
                results
            )
        }
    }

    @Test
    fun theRemainingParameterHelpersCarryTheirValues() = testCase {
        val values = whenever {
            listOf<Pair<Any?, Any?>>(
                stepBasedAutoSize(minFontSize = 10f, maxFontSize = 20f, stepSize = 2f) to AutoSizeSchema.StepBased(minFontSize = 10f, maxFontSize = 20f, stepSize = 2f),
                fixedGridCells(2) to GridCellsSchema.Fixed(2),
                adaptiveGridCells(120) to GridCellsSchema.Adaptive(120),
                fixedSizeGridCells(80) to GridCellsSchema.FixedSize(80),
                onPageChangedToIndex(3) to OnPageChangedEventTrigger.Direction.Index(3),
                listOf(visible(), invisible(), gone()) to listOf(TileSchema.Visibility.VISIBLE, TileSchema.Visibility.INVISIBLE, TileSchema.Visibility.GONE)
            )
        }

        then { values.forEach { (built, expected) -> assertEquals(expected, built) } }
    }

    @Test
    fun tileListBuildsTheDeclaredTilesAndIsEmptyByDefault() = testCase {
        val (declared, empty) = whenever { TileList { HorizontalDivider(id = "a"); HorizontalDivider(id = "b") } to TileList() }

        then {
            assertEquals(listOf("a", "b"), declared.map { it.id })
            assertEquals(emptyList<TileSchema>(), empty)
        }
    }

    @Test
    fun everyEntryOfTheValueEnumsHasAHelper() = testCase {
        val entries = given {
            listOf<List<Any>>(
                TypographySchema.entries, FontFamilySchema.entries, FontStyleSchema.entries, FontWeightSchema.entries,
                TextAlignSchema.entries, TextDecorationSchema.entries, TextOverflowSchema.entries, IconSchema.Style.entries,
                ColorSchema.Theme.Color.entries
            ).flatten()
        }

        val withoutAHelper = whenever { entries - ValueHelpersTest.helperValues() }

        then { assertEquals(emptyList(), withoutAHelper) }
    }
}
