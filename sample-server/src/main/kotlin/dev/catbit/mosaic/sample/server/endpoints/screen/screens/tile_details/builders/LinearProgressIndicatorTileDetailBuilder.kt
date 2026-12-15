package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.tile.builders.progress.strokeCapSquare
import dev.catbit.mosaic.server.builder.tile.builders.progress.strokeCapButt
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.progress.LinearProgressIndicator

object LinearProgressIndicatorTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "LinearProgressIndicator"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A full-width Material 3 progress bar — determinate (0.0-1.0) or indeterminate " +
                    "(progress = null). Shares the same semantics as CircularProgressIndicator, just in bar form " +
                    "— ideal for downloads, form submissions, or multi-step operations shown side by side.",
            code = """
                LinearProgressIndicator(
                    id = "downloadBar",
                    progress = 0.45f,
                    style = { size(width = fillHorizontally(), height = wrapVertically()) }
                )
                """,
            related = listOf(
            tileRelation("CircularProgressIndicator"),
            tileRelation("PullToRefresh"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Each button fires a real UpdateTiles(\"progress\" to ...)") {
                    LinearProgressIndicator(
                        id = "linear_progress_demo",
                        progress = null,
                        style = { size(width = fillHorizontally(), height = wrapVertically()) }
                    )
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Button(
                            text = "Indeterminate",
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onClick(),
                                    updates = { update(tileId = "linear_progress_demo", updateData = inlineTileUpdateData("progress" to null)) }
                                )
                            }
                        )
                        Button(
                            text = "30%",
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onClick(),
                                    updates = { update(tileId = "linear_progress_demo", updateData = inlineTileUpdateData("progress" to 0.3f)) }
                                )
                            }
                        )
                        Button(
                            text = "80%",
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onClick(),
                                    updates = { update(tileId = "linear_progress_demo", updateData = inlineTileUpdateData("progress" to 0.8f)) }
                                )
                            }
                        )
                    }
                }

                ShowroomSubheading("color, trackColor, strokeCap")
                ShowroomDemoCard(title = "A determinate bar with its own colors and a square cap, and an indeterminate one with a butt cap") {
                    Column(arrangement = arrangeVerticallySpacedBy(16)) {
                        LinearProgressIndicator(
                            progress = 0.4f,
                            color = color(themeColorTertiary()),
                            trackColor = color(themeColorTertiaryContainer()),
                            strokeCap = strokeCapSquare()
                        )
                        LinearProgressIndicator(color = color(themeColorError()), strokeCap = strokeCapButt())
                    }
                }

            
            }
        )
    }
}
