package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelated
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSectionTitle
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyHorizontalGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.adaptiveGridCells
import dev.catbit.mosaic.server.builder.tile.builders.grouping.fixedGridCells
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object LazyHorizontalGridTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "LazyHorizontalGrid"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Lazy horizontal grid that only composes the visible cells. It fires OnDisplay, OnClick and OnLongPress; there is no scroll trigger because the Compose scroll helpers belong to LazyListState."
            )

            ShowroomSectionTitle("rows")
            ShowroomDemoCard(title = "Two fixed lines") {
                LazyHorizontalGrid(
                    rows = fixedGridCells(2),
                    style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                ) {
                    repeat(8) { i -> SimpleText(text = "Cell $i", style = { padding(horizontal = 12, vertical = 12) }) }
                }
            }

            ShowroomSectionTitle("rows with adaptiveGridCells and fixedSizeGridCells")
            ShowroomDemoCard(title = "Adaptive lines of at least 80 dp") {
                LazyHorizontalGrid(
                    rows = adaptiveGridCells(80),
                    style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                ) {
                    repeat(8) { i -> SimpleText(text = "Cell $i", style = { padding(horizontal = 12, vertical = 12) }) }
                }
            }

            ShowroomSectionTitle("contentPadding, verticalSpacing, horizontalSpacing")
            ShowroomDemoCard(title = "Padded cells with gaps") {
                LazyHorizontalGrid(
                    rows = fixedGridCells(2),
                    contentPadding = paddingValues(all = 12),
                    verticalSpacing = 8,
                    horizontalSpacing = 8,
                    style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                ) {
                    repeat(8) { i -> SimpleText(text = "Cell $i") }
                }
            }

            ShowroomSectionTitle("reverseLayout, userScrollEnabled, filterChildrenByTerm")
            ShowroomDemoCard(title = "Reversed and not scrollable") {
                LazyHorizontalGrid(
                    rows = fixedGridCells(2),
                    reverseLayout = true,
                    userScrollEnabled = false,
                    style = { size(width = fillHorizontally(), height = fixedVertically(160)) }
                ) {
                    repeat(6) { i -> SimpleText(text = "Cell $i") }
                }
            }

            ShowroomSectionTitle("Triggers")
            ShowroomNote("OnClick and OnLongPress fire on the grid itself, OnDisplay when it enters the screen.")
            ShowroomDemoCard(title = "OnClick shows a snackbar") {
                LazyHorizontalGrid(
                    rows = fixedGridCells(2),
                    events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Grid tapped") },
                    style = { size(width = fillHorizontally(), height = fixedVertically(160)) }
                ) {
                    repeat(6) { i -> SimpleText(text = "Cell $i") }
                }
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                LazyHorizontalGrid(
                    rows = fixedGridCells(2),
                    style = { size(width = fillHorizontally(), height = fixedVertically(200)) }
                ) {
                    repeat(8) { i -> SimpleText(text = "Cell ${'$'}i", style = { padding(horizontal = 12, vertical = 12) }) }
                }
                """
            )

            ShowroomRelated(
                names = listOf("LazyColumn", "Grid", "LazyVerticalGrid"),
                destination = "tileDetails"
            )
        }
    }
}
