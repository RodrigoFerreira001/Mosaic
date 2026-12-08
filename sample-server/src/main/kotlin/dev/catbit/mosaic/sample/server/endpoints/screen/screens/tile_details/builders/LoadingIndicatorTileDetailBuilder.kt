package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelated
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSectionTitle
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.progress.LoadingIndicator

object LoadingIndicatorTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "LoadingIndicator"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 (expressive, experimental) loading indicator: a morphing shape that spins while loading, or follows a progress value."
            )

            ShowroomSectionTitle("indeterminate")
            ShowroomDemoCard(title = "No progress: it keeps animating") {
                LoadingIndicator()
            }

            ShowroomSectionTitle("progress")
            ShowroomNote("0 to 1")
            ShowroomDemoCard(title = "Half way") {
                LoadingIndicator(progress = 0.5f)
            }

            ShowroomSectionTitle("color")
            ShowroomDemoCard(title = "Tertiary color") {
                LoadingIndicator(color = color(themeColorTertiary()))
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                LoadingIndicator()
                """
            )

            ShowroomRelated(
                names = listOf("ContainedLoadingIndicator", "CircularProgressIndicator", "CircularWavyProgressIndicator"),
                destination = "tileDetails"
            )
        }
    }
}
