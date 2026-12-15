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
import dev.catbit.mosaic.server.builder.tile.builders.progress.CircularWavyProgressIndicator

object CircularWavyProgressIndicatorTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "CircularWavyProgressIndicator"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 (expressive, experimental) circular progress indicator whose stroke is a wave. Indeterminate when progress is not set.",
            code = """
                CircularWavyProgressIndicator()
                """,
            related = listOf(
            tileRelation("CircularProgressIndicator"),
            tileRelation("LinearWavyProgressIndicator"),
            tileRelation("LoadingIndicator"),
            ),
            variations = {
                ShowroomSubheading("indeterminate")
                ShowroomDemoCard(title = "Animated") {
                    CircularWavyProgressIndicator()
                }

                ShowroomSubheading("progress")
                ShowroomDemoCard(title = "60 percent") {
                    CircularWavyProgressIndicator(progress = 0.6f)
                }

                ShowroomSubheading("color, trackColor, strokeWidth, trackStrokeWidth, gapSize")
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

                ShowroomSubheading("amplitude, wavelength, waveSpeed")
                ShowroomDemoCard(title = "A flatter wave (amplitude 0.3), longer and slower than the default") {
                    CircularWavyProgressIndicator(progress = 0.6f, amplitude = 0.3f, wavelength = 24, waveSpeed = 10)
                }

            
            }
        )
    }
}
