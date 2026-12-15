package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.event.builders.data.TransformData
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.incomingTileUpdateData
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToCenter
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToEnd
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToStart
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.search.SearchBar
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object ColumnTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "Column"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "Stacks child tiles from top to bottom — Mosaic's most-used vertical container. " +
                    "scrollable = true turns on vertical scrolling when every item is already known upfront " +
                    "(otherwise, use LazyColumn). filterChildrenByTerm filters children by their " +
                    "searchableTerms — exactly the mechanism this showroom's Tile and Event catalogs use.",
            code = """
                Column(
                    id = "environmentList",
                    arrangement = arrangeVerticallyToTop(),
                    style = { size(width = fillHorizontally(), height = fillVertically()) }
                ) {
                    environments.forEach { env -> EnvironmentTile(env) }
                    SimpleText(text = "Paid", style = { align(alignHorizontallyToEnd()) })
                }
                """,
            related = listOf(
            tileRelation("Row"),
            tileRelation("LazyColumn"),
            tileRelation("Box"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Search below — filterChildrenByTerm filters the items for real") {
                    SearchBar(
                        id = "column_demo_search",
                        placeholder = "Filter fruits",
                        events = {
                            TransformData(
                                trigger = EventTriggers.onQueryChanged(),
                                template = mapOf("filterChildrenByTerm" to "<||>"),
                                events = {
                                    UpdateTiles(
                                        trigger = EventTriggers.onSuccess(),
                                        updates = {
                                            update(tileId = "column_demo_list", updateData = incomingTileUpdateData())
                                        }
                                    )
                                }
                            )
                        }
                    )
                    Column(
                        id = "column_demo_list",
                        arrangement = arrangeVerticallySpacedBy(4)
                    ) {
                        listOf("Apple", "Banana", "Orange", "Grape", "Mango").forEach { fruit ->
                            SimpleText(text = fruit, searchableTerms = listOf(fruit))
                        }
                    }
                }

                ShowroomSubheading("alignment — start/center/end")
                ShowroomDemoCard(title = "Same 2 short items, alignHorizontallyToStart/Center/End()") {
                    Row(arrangement = arrangeHorizontallySpacedBy(16)) {
                        listOf(
                            "Start" to alignHorizontallyToStart(),
                            "Center" to alignHorizontallyToCenter(),
                            "End" to alignHorizontallyToEnd()
                        ).forEach { (label, alignment) ->
                            Column(
                                style = { size(width = fixedHorizontally(100), height = wrapVertically()) },
                                alignment = alignment,
                                arrangement = arrangeVerticallySpacedBy(4)
                            ) {
                                SimpleText(text = label)
                                SimpleText(text = "Hi")
                            }
                        }
                    }
                }

                ShowroomSubheading("style.align — one child out of line")
                ShowroomDemoCard(title = "The Column aligns to the start; the last item sets align(alignHorizontallyToEnd()) for itself") {
                    Column(
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        alignment = alignHorizontallyToStart(),
                        arrangement = arrangeVerticallySpacedBy(8)
                    ) {
                        SimpleText(text = "Total: \$ 128.00")
                        SimpleText(text = "Delivery in 3 days")
                        SimpleText(
                            text = "Paid",
                            style = {
                                size(width = wrapHorizontally(), height = wrapVertically())
                                align(alignHorizontallyToEnd())
                                background(color(themeColorPrimaryContainer()))
                                clip(roundedCornerShape(all = 8))
                                padding(horizontal = 12, vertical = 4)
                            }
                        )
                    }
                }

                ShowroomSubheading("scrollable = true")
                ShowroomDemoCard(title = "20 items in a fixed 150dp-tall box — scrolls vertically") {
                    Column(
                        style = { size(width = fillHorizontally(), height = fixedVertically(150)) },
                        scrollable = true,
                        arrangement = arrangeVerticallySpacedBy(6)
                    ) {
                        repeat(20) { i -> SimpleText(text = "Item ${i + 1}") }
                    }
                }

            
            }
        )
    }
}
