package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyRow
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object LazyRowTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "LazyRow"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A lazy horizontal list — carousels of text items, category chips, thumbnail " +
                    "strips. It uses the same pagination mechanism as LazyColumn, just on the horizontal axis: " +
                    "scrollThreshold + OnScrollThresholdReached.",
            code = """
                LazyRow(
                    id = "categoryRow",
                    arrangement = arrangeHorizontallySpacedBy(8)
                ) {
                    categories.forEach { cat ->
                        FilterChip(id = "cat_${'$'}{cat.id}", text = cat.name, selected = cat.isSelected)
                    }
                }
                """,
            related = listOf(
            tileRelation("LazyColumn"),
            tileRelation("Row"),
            tileRelation("Carousel"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "A horizontal strip of 50 cards, with displayScrollbar = true — scroll sideways") {
                    LazyRow(
                        style = { size(width = fillHorizontally(), height = fixedVertically(72)) },
                        arrangement = arrangeHorizontallySpacedBy(8),
                        displayScrollbar = true
                    ) {
                        repeat(50) { i ->
                            Box(
                                style = {
                                    size(width = fixedHorizontally(72), height = fixedVertically(72))
                                    clip(roundedCornerShape(all = 12))
                                    background(color(themeColorSecondaryContainer()))
                                }
                            ) {
                                SimpleText(text = "${i + 1}")
                            }
                        }
                    }
                }

                ShowroomSubheading("OnLongPress — only when declared")
                ShowroomDemoCard(title = "Long press the list itself — an item without its own long press falls through to the list") {
                    LazyRow(
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onLongPress(),
                                updates = {
                                    update(tileId = "lazy_row_long_press_status", updateData = inlineTileUpdateData("text" to "Long pressed"))
                                }
                            )
                        },
                        style = { size(width = fillHorizontally(), height = fixedVertically(72)) }
                    ) {
                        repeat(8) { i -> SimpleText(text = "Item $i", style = { padding(horizontal = 12, vertical = 12) }) }
                    }
                    SimpleText(id = "lazy_row_long_press_status", text = "Nothing yet")
                }

                ShowroomSubheading("contentPadding, reverseLayout, userScrollEnabled")
                ShowroomDemoCard(title = "Padding of 24dp around the items, so the last item scrolls clear of the edge") {
                    LazyRow(
                        style = { size(width = fillHorizontally(), height = fixedVertically(56)) },
                        contentPadding = paddingValues(all = 24)
                    ) {
                        repeat(6) { i -> SimpleText(text = "Item $i", style = { padding(horizontal = 12, vertical = 12) }) }
                    }
                }
                ShowroomDemoCard(title = "reverseLayout = true — the list still starts at the first item, which now sits at the end") {
                    LazyRow(
                        style = { size(width = fillHorizontally(), height = fixedVertically(56)) },
                        reverseLayout = true
                    ) {
                        repeat(6) { i -> SimpleText(text = "Item $i", style = { padding(horizontal = 12, vertical = 12) }) }
                    }
                }
                ShowroomDemoCard(title = "userScrollEnabled = false — dragging does nothing; ScrollColumnTile-style commands still scroll it") {
                    LazyRow(
                        style = { size(width = fillHorizontally(), height = fixedVertically(56)) },
                        userScrollEnabled = false
                    ) {
                        repeat(6) { i -> SimpleText(text = "Item $i", style = { padding(horizontal = 12, vertical = 12) }) }
                    }
                }

            
            }
        )
    }
}
