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
import kotlin.test.Test
import kotlin.test.assertEquals

class ParameterHelpersTest {

    @Test
    fun colorBuildsAHexAnRgbaOrAThemeColor() {
        assertEquals(ColorSchema.Hex("#FF0000"), color("#FF0000"))
        assertEquals(ColorSchema.Rgba(r = 0.1f, g = 0.2f, b = 0.3f, alpha = 0.4f), color(r = 0.1f, g = 0.2f, b = 0.3f, alpha = 0.4f))
        assertEquals(ColorSchema.Rgba(r = 0f, g = 0f, b = 0f, alpha = 1f), color())
        assertEquals(ColorSchema.Theme(ColorSchema.Theme.Color.SECONDARY, alpha = 0.6f), color(themeColorSecondary(), 0.6f))
    }

    @Test
    fun iconIsAnOutlined24WithoutColorByDefault() {
        assertEquals(IconSchema(name = "home", color = null, size = 24, style = IconSchema.Style.OUTLINED), icon("home"))
        assertEquals(
            IconSchema(name = "star", color = ColorSchema.Hex("#123456"), size = null, style = IconSchema.Style.SHARP),
            icon("star", color = color("#123456"), size = null, style = sharpIcon())
        )
    }

    @Test
    fun spacedByArrangementsAlignToTheStartByDefault() {
        assertEquals(ArrangementSchema.Vertical.SpacedBy(8, AlignmentSchema.Vertical.Top), arrangeVerticallySpacedBy(8))
        assertEquals(ArrangementSchema.Vertical.SpacedBy(12, AlignmentSchema.Vertical.Bottom), arrangeVerticallySpacedBy(12, alignVerticallyToBottom()))
        assertEquals(ArrangementSchema.Horizontal.SpacedBy(4, AlignmentSchema.Horizontal.Start), arrangeHorizontallySpacedBy(4))
        assertEquals(ArrangementSchema.Horizontal.SpacedBy(6, AlignmentSchema.Horizontal.End), arrangeHorizontallySpacedBy(6, alignHorizontallyToEnd()))
    }

    @Test
    fun theRemainingParameterHelpersCarryTheirValues() {
        assertEquals(AutoSizeSchema.StepBased(minFontSize = 10f, maxFontSize = 20f, stepSize = 2f), stepBasedAutoSize(minFontSize = 10f, maxFontSize = 20f, stepSize = 2f))
        assertEquals<GridCellsSchema>(GridCellsSchema.Fixed(2), fixedGridCells(2))
        assertEquals<GridCellsSchema>(GridCellsSchema.Adaptive(120), adaptiveGridCells(120))
        assertEquals<GridCellsSchema>(GridCellsSchema.FixedSize(80), fixedSizeGridCells(80))
        assertEquals<OnPageChangedEventTrigger.Direction>(OnPageChangedEventTrigger.Direction.Index(3), onPageChangedToIndex(3))
        assertEquals(
            listOf(TileSchema.Visibility.VISIBLE, TileSchema.Visibility.INVISIBLE, TileSchema.Visibility.GONE),
            listOf(visible(), invisible(), gone())
        )
    }

    @Test
    fun tileListBuildsTheDeclaredTilesAndIsEmptyByDefault() {
        assertEquals(listOf("a", "b"), TileList { HorizontalDivider(id = "a"); HorizontalDivider(id = "b") }.map { it.id })
        assertEquals(emptyList<TileSchema>(), TileList())
    }

    @Test
    fun everyEntryOfTheValueEnumsHasAHelper() {
        val covered = ValueHelpersTest.helperValues()
        listOf(
            TypographySchema.entries, FontFamilySchema.entries, FontStyleSchema.entries, FontWeightSchema.entries,
            TextAlignSchema.entries, TextDecorationSchema.entries, TextOverflowSchema.entries, IconSchema.Style.entries,
            ColorSchema.Theme.Color.entries
        ).forEach { entries -> assertEquals(emptyList(), entries - covered, "entries without a helper") }
    }
}
