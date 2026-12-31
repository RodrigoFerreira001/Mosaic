package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyHorizontalStaggeredGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.adaptiveGridCells
import dev.catbit.mosaic.server.builder.tile.builders.grouping.fixedGridCells
import dev.catbit.mosaic.server.builder.tile.builders.grouping.fixedSizeGridCells
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object LazyHorizontalStaggeredGridTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "LazyHorizontalStaggeredGrid"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Lazy horizontal staggered grid with cells of different widths. It fires OnDisplay, OnClick and OnLongPress; there is no scroll trigger because the Compose scroll helpers belong to LazyListState.",
            code = """
                LazyHorizontalStaggeredGrid(
                    rows = fixedGridCells(2),
                    style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                ) {
                    repeat(8) { i -> SimpleText(text = "Cell ${'$'}i", style = { padding(horizontal = 12, vertical = 12) }) }
                }
                """,
            related = listOf(
            tileRelation("LazyHorizontalGrid"),
            tileRelation("LazyVerticalStaggeredGrid"),
            tileRelation("LazyRow"),
            ),
            variations = {
                ShowroomSubheading("rows")
                ShowroomDemoCard(title = "Two fixed rows") {
                    LazyHorizontalStaggeredGrid(
                        rows = fixedGridCells(2),
                        style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                    ) {
                        repeat(8) { i -> HorizontalGridDemoCell(i, width = staggeredExtent(i)) }
                    }
                }

                ShowroomSubheading("rows with adaptiveGridCells and fixedSizeGridCells")
                ShowroomDemoCard(title = "Adaptive rows of at least 80 dp") {
                    LazyHorizontalStaggeredGrid(
                        rows = adaptiveGridCells(80),
                        style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                    ) {
                        repeat(8) { i -> HorizontalGridDemoCell(i, width = staggeredExtent(i)) }
                    }
                }

                ShowroomDemoCard(title = "Rows of exactly 96 dp, whatever is left over stays empty") {
                    LazyHorizontalStaggeredGrid(
                        rows = fixedSizeGridCells(96),
                        style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                    ) {
                        repeat(8) { i -> HorizontalGridDemoCell(i, width = staggeredExtent(i)) }
                    }
                }

                ShowroomSubheading("contentPadding, verticalSpacing, horizontalSpacing")
                ShowroomDemoCard(title = "Padded cells with gaps") {
                    LazyHorizontalStaggeredGrid(
                        rows = fixedGridCells(2),
                        contentPadding = paddingValues(all = 12),
                        verticalSpacing = 8,
                        horizontalSpacing = 8,
                        style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                    ) {
                        repeat(8) { i -> HorizontalGridDemoCell(i, width = staggeredExtent(i)) }
                    }
                }

                ShowroomSubheading("reverseLayout, userScrollEnabled, filterChildrenByTerm")
                ShowroomDemoCard(title = "Reversed and not scrollable") {
                    LazyHorizontalStaggeredGrid(
                        rows = fixedGridCells(2),
                        reverseLayout = true,
                        userScrollEnabled = false,
                        style = { size(width = fillHorizontally(), height = fixedVertically(160)) }
                    ) {
                        repeat(6) { i -> HorizontalGridDemoCell(i, width = staggeredExtent(i)) }
                    }
                }

                ShowroomDemoCard(title = "filterChildrenByTerm = \"fruit\" keeps the children whose searchableTerms contain it") {
                    LazyHorizontalStaggeredGrid(
                        rows = fixedGridCells(2),
                        filterChildrenByTerm = "fruit",
                        style = { size(width = fillHorizontally(), height = fixedVertically(120)) }
                    ) {
                        listOf("Apple" to "fruit", "Carrot" to "vegetable", "Banana" to "fruit", "Potato" to "vegetable").forEach { (name, group) ->
                            SimpleText(text = name, searchableTerms = listOf(group), style = { padding(horizontal = 12, vertical = 12) })
                        }
                    }
                }

                ShowroomSubheading("Triggers")
                ShowroomNote("OnClick and OnLongPress fire on the grid itself, OnDisplay when it enters the screen.")
                ShowroomDemoCard(title = "OnClick shows a snackbar") {
                    LazyHorizontalStaggeredGrid(
                        rows = fixedGridCells(2),
                        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Grid tapped") },
                        style = { size(width = fillHorizontally(), height = fixedVertically(160)) }
                    ) {
                        repeat(6) { i -> HorizontalGridDemoCell(i, width = staggeredExtent(i)) }
                    }
                }

            
            }
        )
    }
}
