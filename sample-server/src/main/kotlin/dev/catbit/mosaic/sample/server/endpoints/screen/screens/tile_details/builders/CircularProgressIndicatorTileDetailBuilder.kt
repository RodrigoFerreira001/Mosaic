package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.tile.builders.progress.strokeCapSquare
import dev.catbit.mosaic.server.builder.tile.builders.progress.strokeCapButt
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
import dev.catbit.mosaic.server.builder.tile.builders.progress.CircularProgressIndicator

object CircularProgressIndicatorTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "CircularProgressIndicator"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 circular indicator — determinate (0.0–1.0) or indeterminate " +
                    "(progress = null, spinning forever). Use indeterminate while the operation's duration is " +
                    "unknown, and determinate when there's a real progress fraction (upload, download). " +
                    "progress is updatable via UpdateTiles at any time.",
            code = """
                CircularProgressIndicator(
                    id = "uploadProgress",
                    progress = null,
                    style = { size(fixedHorizontally(48), fixedVertically(48)) }
                )
                """,
            related = listOf(
            tileRelation("LinearProgressIndicator"),
            tileRelation("PullToRefresh"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Each button fires a real UpdateTiles(\"progress\" to ...)") {
                    CircularProgressIndicator(
                        id = "circular_progress_demo",
                        progress = null
                    )
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Button(
                            text = "Indeterminate",
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onClick(),
                                    updates = {
                                        update(tileId = "circular_progress_demo", updateData = inlineTileUpdateData("progress" to null))
                                    }
                                )
                            }
                        )
                        Button(
                            text = "25%",
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onClick(),
                                    updates = {
                                        update(tileId = "circular_progress_demo", updateData = inlineTileUpdateData("progress" to 0.25f))
                                    }
                                )
                            }
                        )
                        Button(
                            text = "75%",
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onClick(),
                                    updates = {
                                        update(tileId = "circular_progress_demo", updateData = inlineTileUpdateData("progress" to 0.75f))
                                    }
                                )
                            }
                        )
                        Button(
                            text = "100%",
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onClick(),
                                    updates = {
                                        update(tileId = "circular_progress_demo", updateData = inlineTileUpdateData("progress" to 1f))
                                    }
                                )
                            }
                        )
                    }
                }

                ShowroomSubheading("color, trackColor, strokeWidth, strokeCap")
                ShowroomDemoCard(title = "A determinate ring of 10dp with a square cap, and an indeterminate one of 6dp with a butt cap, each with its own colors") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(24), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        CircularProgressIndicator(
                            progress = 0.65f,
                            color = color(themeColorTertiary()),
                            trackColor = color(themeColorTertiaryContainer()),
                            strokeWidth = 10,
                            strokeCap = strokeCapSquare()
                        )
                        CircularProgressIndicator(color = color(themeColorError()), strokeWidth = 6, strokeCap = strokeCapButt())
                    }
                }

            
            }
        )
    }
}
