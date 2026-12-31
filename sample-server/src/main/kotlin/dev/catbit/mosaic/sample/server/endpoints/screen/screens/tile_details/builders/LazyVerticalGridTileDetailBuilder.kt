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
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyVerticalGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.adaptiveGridCells
import dev.catbit.mosaic.server.builder.tile.builders.grouping.fixedGridCells
import dev.catbit.mosaic.server.builder.tile.builders.grouping.fixedSizeGridCells
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object LazyVerticalGridTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "LazyVerticalGrid"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Lazy vertical grid that only composes the visible cells. It fires OnDisplay, OnClick and OnLongPress; there is no scroll trigger because the Compose scroll helpers belong to LazyListState.",
            code = """
                LazyVerticalGrid(
                    columns = fixedGridCells(2),
                    style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                ) {
                    repeat(8) { i -> SimpleText(text = "Cell ${'$'}i", style = { padding(horizontal = 12, vertical = 12) }) }
                }
                """,
            related = listOf(
            tileRelation("LazyHorizontalGrid"),
            tileRelation("LazyVerticalStaggeredGrid"),
            tileRelation("Grid"),
            ),
            variations = {
                ShowroomSubheading("columns")
                ShowroomDemoCard(title = "Two fixed columns") {
                    LazyVerticalGrid(
                        columns = fixedGridCells(2),
                        style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                    ) {
                        repeat(8) { i -> VerticalGridDemoCell(i) }
                    }
                }

                ShowroomSubheading("columns with adaptiveGridCells and fixedSizeGridCells")
                ShowroomDemoCard(title = "Adaptive columns of at least 80 dp") {
                    LazyVerticalGrid(
                        columns = adaptiveGridCells(80),
                        style = { size(width = fillHorizontally(), height = fixedVertically(72)) }
                    ) {
                        repeat(8) { i -> VerticalGridDemoCell(i) }
                    }
                }

                ShowroomDemoCard(title = "Columns of exactly 96 dp, whatever is left over stays empty") {
                    LazyVerticalGrid(
                        columns = fixedSizeGridCells(96),
                        style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                    ) {
                        repeat(8) { i -> VerticalGridDemoCell(i) }
                    }
                }

                ShowroomSubheading("contentPadding, verticalSpacing, horizontalSpacing")
                ShowroomDemoCard(title = "Padded cells with gaps") {
                    LazyVerticalGrid(
                        columns = fixedGridCells(2),
                        contentPadding = paddingValues(all = 12),
                        verticalSpacing = 8,
                        horizontalSpacing = 8,
                        style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                    ) {
                        repeat(8) { i -> VerticalGridDemoCell(i) }
                    }
                }

                ShowroomSubheading("reverseLayout, userScrollEnabled, filterChildrenByTerm")
                ShowroomDemoCard(title = "Reversed and not scrollable") {
                    LazyVerticalGrid(
                        columns = fixedGridCells(2),
                        reverseLayout = true,
                        userScrollEnabled = false,
                        style = { size(width = fillHorizontally(), height = fixedVertically(168)) }
                    ) {
                        repeat(6) { i -> VerticalGridDemoCell(i) }
                    }
                }

                ShowroomDemoCard(title = "filterChildrenByTerm = \"fruit\" keeps the children whose searchableTerms contain it") {
                    LazyVerticalGrid(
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
                    LazyVerticalGrid(
                        columns = fixedGridCells(2),
                        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Grid tapped") },
                        style = { size(width = fillHorizontally(), height = fixedVertically(160)) }
                    ) {
                        repeat(6) { i -> VerticalGridDemoCell(i) }
                    }
                }

            
            }
        )
    }
}
