package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.progress.LoadingIndicator

object LoadingIndicatorTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "LoadingIndicator"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 (expressive, experimental) loading indicator: a morphing shape that spins while loading, or follows a progress value.",
            code = """
                LoadingIndicator()
                """,
            related = listOf(
            tileRelation("ContainedLoadingIndicator"),
            tileRelation("CircularProgressIndicator"),
            tileRelation("CircularWavyProgressIndicator"),
            ),
            variations = {
                ShowroomSubheading("indeterminate")
                ShowroomDemoCard(title = "No progress: it keeps animating") {
                    LoadingIndicator()
                }

                ShowroomSubheading("progress")
                ShowroomNote("0 to 1")
                ShowroomDemoCard(title = "Half way") {
                    LoadingIndicator(progress = 0.5f)
                }

                ShowroomSubheading("color")
                ShowroomDemoCard(title = "Tertiary color") {
                    LoadingIndicator(color = color(themeColorTertiary()))
                }

            
            }
        )
    }
}
