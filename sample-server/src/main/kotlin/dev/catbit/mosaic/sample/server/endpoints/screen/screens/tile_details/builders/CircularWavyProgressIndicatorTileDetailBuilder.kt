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
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.progress.CircularWavyProgressIndicator

object CircularWavyProgressIndicatorTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "CircularWavyProgressIndicator"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 (expressive, experimental) circular progress indicator whose stroke is a wave. Indeterminate when progress is not set."
            )

            ShowroomSectionTitle("indeterminate")
            ShowroomDemoCard(title = "Animated") {
                CircularWavyProgressIndicator()
            }

            ShowroomSectionTitle("progress")
            ShowroomDemoCard(title = "60 percent") {
                CircularWavyProgressIndicator(progress = 0.6f)
            }

            ShowroomSectionTitle("color, trackColor, strokeWidth, trackStrokeWidth, gapSize")
            ShowroomDemoCard(title = "Thicker stroke with colors") {
                CircularWavyProgressIndicator(
                    progress = 0.6f,
                    color = color(themeColorTertiary()),
                    trackColor = color(themeColorTertiaryContainer()),
                    strokeWidth = 6,
                    trackStrokeWidth = 4,
                    gapSize = 6
                )
            }

            ShowroomSectionTitle("amplitude, wavelength, waveSpeed")
            ShowroomDemoCard(title = "A flatter wave (amplitude 0.3), longer and slower than the default") {
                CircularWavyProgressIndicator(progress = 0.6f, amplitude = 0.3f, wavelength = 24, waveSpeed = 10)
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                CircularWavyProgressIndicator()
                """
            )

            ShowroomRelated(
                names = listOf("CircularProgressIndicator", "LinearWavyProgressIndicator", "LoadingIndicator"),
                destination = "tileDetails"
            )
        }
    }
}
