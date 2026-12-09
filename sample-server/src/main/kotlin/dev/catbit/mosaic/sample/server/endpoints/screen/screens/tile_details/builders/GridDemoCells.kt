package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

private val StaggeredExtents = listOf(80, 112, 96, 136)

internal fun staggeredExtent(index: Int) = StaggeredExtents[index % StaggeredExtents.size]

internal fun TileSchemaBuilderScope.VerticalGridDemoCell(index: Int, height: Int = 56) {
    Box(style = { size(width = fillHorizontally(), height = fixedVertically(height)); padding(horizontal = 4, vertical = 4) }) {
        FilledGridDemoCell(index)
    }
}

internal fun TileSchemaBuilderScope.FilledGridDemoCell(index: Int, label: String = "Cell") {
    Box(
        style = {
            size(width = fillHorizontally(), height = fillVertically())
            clip(roundedCornerShape(all = 12))
            background(color(themeColorPrimaryContainer()))
        },
        alignment = alignToCenter()
    ) {
        SimpleText(text = "$label $index", color = color(themeColorOnPrimaryContainer()))
    }
}

internal fun TileSchemaBuilderScope.HorizontalGridDemoCell(index: Int, width: Int = 88) {
    Box(style = { size(width = fixedHorizontally(width), height = fillVertically()); padding(horizontal = 4, vertical = 4) }) {
        FilledGridDemoCell(index)
    }
}
