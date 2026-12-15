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
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.progress.LinearWavyProgressIndicator

object LinearWavyProgressIndicatorTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "LinearWavyProgressIndicator"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 (expressive, experimental) linear progress indicator whose stroke is a wave. Indeterminate when progress is not set.",
            code = """
                LinearWavyProgressIndicator(style = { size(width = fillHorizontally(), height = wrapVertically()) })
                """,
            related = listOf(
            tileRelation("LinearProgressIndicator"),
            tileRelation("CircularWavyProgressIndicator"),
            tileRelation("LoadingIndicator"),
            ),
            variations = {
                ShowroomSubheading("indeterminate")
                ShowroomDemoCard(title = "Animated") {
                    LinearWavyProgressIndicator(style = { size(width = fillHorizontally(), height = wrapVertically()) })
                }

                ShowroomSubheading("progress")
                ShowroomDemoCard(title = "60 percent") {
                    LinearWavyProgressIndicator(progress = 0.6f, style = { size(width = fillHorizontally(), height = wrapVertically()) })
                }

                ShowroomSubheading("color, trackColor, strokeWidth, trackStrokeWidth, gapSize, stopSize")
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

                ShowroomSubheading("amplitude, wavelength, waveSpeed")
                ShowroomDemoCard(title = "A flatter wave (amplitude 0.3), longer and slower than the default") {
                    LinearWavyProgressIndicator(progress = 0.6f, amplitude = 0.3f, wavelength = 48, waveSpeed = 10, style = { size(width = fillHorizontally(), height = wrapVertically()) })
                }

            
            }
        )
    }
}
