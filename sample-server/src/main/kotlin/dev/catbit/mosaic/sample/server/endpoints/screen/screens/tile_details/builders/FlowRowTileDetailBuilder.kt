package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flowOverflowClip
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flowOverflowVisible
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.chips.FilterChip
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow

private val labels = listOf("Kotlin", "Compose", "Ktor", "SDUI", "Multiplatform", "Material 3", "Coroutines", "Serialization")

object FlowRowTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "FlowRow"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A row that automatically wraps to the next line when content exceeds the " +
                    "width — chip groups, tag clouds. Simpler than FlexBox when you only need standard " +
                    "horizontal wrapping, without direction/align control. maxItemsInEachRow limits how many " +
                    "items fit per row.",
            code = """
                FlowRow(
                    id = "filterChips",
                    horizontalArrangement = arrangeHorizontallySpacedBy(8),
                    verticalArrangement = arrangeVerticallySpacedBy(8)
                ) {
                    filters.forEach { f -> FilterChip(id = "filter_${'$'}{f.id}", text = f.label, selected = f.isActive) }
                }
                """,
            related = listOf(
            tileRelation("Row"),
            tileRelation("FlexBox"),
            tileRelation("FilterChip"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "8 FilterChip in a 360dp-wide FlowRow, so they really wrap — all clickable") {
                    FlowRow(
                        style = { size(width = fillHorizontally(max = 360), height = wrapVertically()) },
                        horizontalArrangement = arrangeHorizontallySpacedBy(8),
                        verticalArrangement = arrangeVerticallySpacedBy(8)
                    ) {
                        labels.forEach { label ->
                            FilterChip(
                                id = "flow_row_demo_$label",
                                text = label,
                                selected = false,
                                events = {
                                    UpdateTiles(
                                        trigger = EventTriggers.onCheck(),
                                        updates = {
                                            update(
                                                tileId = "flow_row_demo_$label",
                                                updateData = inlineTileUpdateData("selected" to true, "leadingIcon" to mapOf("name" to "check", "size" to 18))
                                            )
                                        }
                                    )
                                    UpdateTiles(
                                        trigger = EventTriggers.onUncheck(),
                                        updates = { update(tileId = "flow_row_demo_$label", updateData = inlineTileUpdateData("selected" to false, "leadingIcon" to null)) }
                                    )
                                }
                            )
                        }
                    }
                }

                ShowroomSubheading("maxItemsInEachRow — forcing a fixed number of columns")
                ShowroomDemoCard(title = "Same 8 items, maxItemsInEachRow = 3 — always exactly 3 per row") {
                    FlowRow(
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        horizontalArrangement = arrangeHorizontallySpacedBy(8),
                        verticalArrangement = arrangeVerticallySpacedBy(8),
                        maxItemsInEachRow = 3
                    ) {
                        labels.forEach { label ->
                            FilterChip(id = "flow_row_maxitems_demo_$label", text = label, selected = false)
                        }
                    }
                }

                ShowroomSubheading("OnLongPress — only when declared")
                ShowroomDemoCard(title = "Long press the flow row — it fires nothing unless the event is declared") {
                    FlowRow(
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onLongPress(),
                                updates = {
                                    update(tileId = "flow_row_long_press_status", updateData = inlineTileUpdateData("text" to "Long pressed"))
                                }
                            )
                        },
                        style = { size(width = fillHorizontally(), height = wrapVertically()) }
                    ) {
                        listOf("Kotlin", "Compose", "Mosaic").forEach { SimpleText(text = it, style = { padding(horizontal = 12, vertical = 12) }) }
                    }
                    SimpleText(id = "flow_row_long_press_status", text = "Nothing yet")
                }

                ShowroomSubheading("itemVerticalAlignment, maxLines, overflow")
                ShowroomDemoCard(title = "itemVerticalAlignment = alignVerticallyToCenter() — the short chips sit in the middle of the line") {
                    FlowRow(
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        itemVerticalAlignment = alignVerticallyToCenter()
                    ) {
                        SimpleText(text = "Short", style = { padding(horizontal = 16, vertical = 8); background(color(themeColorSecondaryContainer())); clip(roundedCornerShape(all = 8)) })
                        SimpleText(text = "Tall", style = { size(width = wrapHorizontally(), height = fixedVertically(64)); padding(horizontal = 16, vertical = 8); background(color(themeColorPrimaryContainer())); clip(roundedCornerShape(all = 8)) })
                        SimpleText(text = "Short", style = { padding(horizontal = 16, vertical = 8); background(color(themeColorSecondaryContainer())); clip(roundedCornerShape(all = 8)) })
                    }
                }
                ShowroomDemoCard(title = "maxLines = 1 — what does not fit in one line is clipped (flowOverflowClip())") {
                    FlowRow(
                        style = { size(width = fixedHorizontally(160), height = wrapVertically()) },
                        maxLines = 1,
                        overflow = flowOverflowClip()
                    ) {
                        listOf("Kotlin", "Compose", "Mosaic", "Server", "Driven", "UI").forEach { SimpleText(text = it, style = { padding(horizontal = 8, vertical = 8) }) }
                    }
                }
                ShowroomDemoCard(title = "overflow = flowOverflowVisible() — the items past the limit stay drawn instead of clipped away") {
                    FlowRow(
                        style = { size(width = fixedHorizontally(160), height = wrapVertically()) },
                        maxLines = 1,
                        overflow = flowOverflowVisible()
                    ) {
                        listOf("Kotlin", "Compose", "Mosaic", "Server", "Driven", "UI").forEach { SimpleText(text = it, style = { padding(horizontal = 8, vertical = 8) }) }
                    }
                }

            
            }
        )
    }
}
