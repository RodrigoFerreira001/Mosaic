package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.progress.ContainedLoadingIndicator

object ContainedLoadingIndicatorTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "ContainedLoadingIndicator"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 (expressive, experimental) loading indicator drawn inside a container with its own color and shape.",
            code = """
                ContainedLoadingIndicator()
                """,
            related = listOf(
            tileRelation("LoadingIndicator"),
            tileRelation("CircularProgressIndicator"),
            tileRelation("CircularWavyProgressIndicator"),
            ),
            variations = {
                ShowroomSubheading("indeterminate")
                ShowroomDemoCard(title = "No progress") {
                    ContainedLoadingIndicator()
                }

                ShowroomSubheading("progress")
                ShowroomDemoCard(title = "Three quarters") {
                    ContainedLoadingIndicator(progress = 0.75f)
                }

                ShowroomSubheading("containerColor, indicatorColor, containerShape")
                ShowroomDemoCard(title = "Tertiary colors in a rounded square") {
                    ContainedLoadingIndicator(
                        containerColor = color(themeColorTertiaryContainer()),
                        indicatorColor = color(themeColorOnTertiaryContainer()),
                        containerShape = roundedCornerShape(all = 12)
                    )
                }

            
            }
        )
    }
}
