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
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.progress.ContainedLoadingIndicator

object ContainedLoadingIndicatorTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "ContainedLoadingIndicator"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 (expressive, experimental) loading indicator drawn inside a container with its own color and shape."
            )

            ShowroomSectionTitle("indeterminate")
            ShowroomDemoCard(title = "No progress") {
                ContainedLoadingIndicator()
            }

            ShowroomSectionTitle("progress")
            ShowroomDemoCard(title = "Three quarters") {
                ContainedLoadingIndicator(progress = 0.75f)
            }

            ShowroomSectionTitle("containerColor, indicatorColor, containerShape")
            ShowroomDemoCard(title = "Tertiary colors in a rounded square") {
                ContainedLoadingIndicator(
                    containerColor = color(themeColorTertiaryContainer()),
                    indicatorColor = color(themeColorOnTertiaryContainer()),
                    containerShape = roundedCornerShape(all = 12)
                )
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                ContainedLoadingIndicator()
                """
            )

            ShowroomRelated(
                names = listOf("LoadingIndicator", "CircularProgressIndicator", "CircularWavyProgressIndicator"),
                destination = "tileDetails"
            )
        }
    }
}
