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
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyVerticalStaggeredGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.adaptiveGridCells
import dev.catbit.mosaic.server.builder.tile.builders.grouping.fixedGridCells
import dev.catbit.mosaic.server.builder.tile.builders.grouping.fixedSizeGridCells
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object LazyVerticalStaggeredGridTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "LazyVerticalStaggeredGrid"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Lazy vertical staggered grid with cells of different heights. It fires OnDisplay, OnClick and OnLongPress; there is no scroll trigger because the Compose scroll helpers belong to LazyListState.",
            code = """
                LazyVerticalStaggeredGrid(
                    columns = fixedGridCells(2),
                    style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                ) {
                    repeat(8) { i -> SimpleText(text = "Cell ${'$'}i", style = { padding(horizontal = 12, vertical = 12) }) }
                }
                """,
            related = listOf(
            tileRelation("LazyVerticalGrid"),
            tileRelation("LazyHorizontalStaggeredGrid"),
            tileRelation("LazyColumn"),
            ),
            variations = {
                ShowroomSubheading("columns")
                ShowroomDemoCard(title = "Two fixed columns") {
                    LazyVerticalStaggeredGrid(
                        columns = fixedGridCells(2),
                        style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                    ) {
                        repeat(8) { i -> VerticalGridDemoCell(i, height = staggeredExtent(i)) }
                    }
                }

                ShowroomSubheading("columns with adaptiveGridCells and fixedSizeGridCells")
                ShowroomDemoCard(title = "Adaptive columns of at least 80 dp") {
                    LazyVerticalStaggeredGrid(
                        columns = adaptiveGridCells(80),
                        style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                    ) {
                        repeat(8) { i -> VerticalGridDemoCell(i, height = staggeredExtent(i)) }
                    }
                }

                ShowroomDemoCard(title = "Columns of exactly 96 dp, whatever is left over stays empty") {
                    LazyVerticalStaggeredGrid(
                        columns = fixedSizeGridCells(96),
                        style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                    ) {
                        repeat(8) { i -> VerticalGridDemoCell(i, height = staggeredExtent(i)) }
                    }
                }

                ShowroomSubheading("contentPadding, verticalSpacing, horizontalSpacing")
                ShowroomDemoCard(title = "Padded cells with gaps") {
                    LazyVerticalStaggeredGrid(
                        columns = fixedGridCells(2),
                        contentPadding = paddingValues(all = 12),
                        verticalSpacing = 8,
                        horizontalSpacing = 8,
                        style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                    ) {
                        repeat(8) { i -> VerticalGridDemoCell(i, height = staggeredExtent(i)) }
                    }
                }

                ShowroomSubheading("reverseLayout, userScrollEnabled, filterChildrenByTerm")
                ShowroomDemoCard(title = "Reversed and not scrollable") {
                    LazyVerticalStaggeredGrid(
                        columns = fixedGridCells(2),
                        reverseLayout = true,
                        userScrollEnabled = false,
                        style = { size(width = fillHorizontally(), height = fixedVertically(160)) }
                    ) {
                        repeat(6) { i -> VerticalGridDemoCell(i, height = staggeredExtent(i)) }
                    }
                }

                ShowroomDemoCard(title = "filterChildrenByTerm = \"fruit\" keeps the children whose searchableTerms contain it") {
                    LazyVerticalStaggeredGrid(
                        columns = fixedGridCells(2),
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
                    LazyVerticalStaggeredGrid(
                        columns = fixedGridCells(2),
                        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Grid tapped") },
                        style = { size(width = fillHorizontally(), height = fixedVertically(160)) }
                    ) {
                        repeat(6) { i -> VerticalGridDemoCell(i, height = staggeredExtent(i)) }
                    }
                }

            
            }
        )
    }
}
