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
import dev.catbit.mosaic.server.builder.tile.builders.progress.LinearWavyProgressIndicator

object LinearWavyProgressIndicatorTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "LinearWavyProgressIndicator"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 (expressive, experimental) linear progress indicator whose stroke is a wave. Indeterminate when progress is not set."
            )

            ShowroomSectionTitle("indeterminate")
            ShowroomDemoCard(title = "Animated") {
                LinearWavyProgressIndicator(style = { size(width = fillHorizontally(), height = wrapVertically()) })
            }

            ShowroomSectionTitle("progress")
            ShowroomDemoCard(title = "60 percent") {
                LinearWavyProgressIndicator(progress = 0.6f, style = { size(width = fillHorizontally(), height = wrapVertically()) })
            }

            ShowroomSectionTitle("color, trackColor, strokeWidth, trackStrokeWidth, gapSize, stopSize")
            ShowroomDemoCard(title = "Thicker stroke with colors") {
                LinearWavyProgressIndicator(
                    progress = 0.6f,
                    color = color(themeColorTertiary()),
                    trackColor = color(themeColorTertiaryContainer()),
                    strokeWidth = 8,
                    trackStrokeWidth = 6,
                    gapSize = 6,
                    stopSize = 6,
                    style = { size(width = fillHorizontally(), height = wrapVertically()) }
                )
            }

            ShowroomSectionTitle("amplitude, wavelength, waveSpeed")
            ShowroomDemoCard(title = "A flatter wave (amplitude 0.3), longer and slower than the default") {
                LinearWavyProgressIndicator(progress = 0.6f, amplitude = 0.3f, wavelength = 48, waveSpeed = 10, style = { size(width = fillHorizontally(), height = wrapVertically()) })
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                LinearWavyProgressIndicator(style = { size(width = fillHorizontally(), height = wrapVertically()) })
                """
            )

            ShowroomRelated(
                names = listOf("LinearProgressIndicator", "CircularWavyProgressIndicator", "LoadingIndicator"),
                destination = "tileDetails"
            )
        }
    }
}
