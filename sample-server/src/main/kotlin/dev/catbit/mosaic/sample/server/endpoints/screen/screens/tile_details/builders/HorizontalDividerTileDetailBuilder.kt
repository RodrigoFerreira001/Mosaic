package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.divider.HorizontalDivider
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object HorizontalDividerTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "HorizontalDivider"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A thin horizontal line, as wide as the space its parent gives it, that separates " +
                    "content. It is the Material 3 HorizontalDivider: 1dp thick and in the theme divider color " +
                    "until you say otherwise.",
            code = """
                HorizontalDivider(thickness = 2, color = color(themeColorPrimary()))
                """,
            related = listOf(
            tileRelation("VerticalDivider"),
            tileRelation("Column"),
            ),
            variations = {
                ShowroomSubheading("Default")
                ShowroomDemoCard(title = "No parameter: 1dp, the divider color, the parent's full width") {
                    Column(arrangement = arrangeVerticallySpacedBy(8)) {
                        SimpleText(text = "Above the divider")
                        HorizontalDivider()
                        SimpleText(text = "Below the divider")
                    }
                }

                ShowroomSubheading("thickness")
                ShowroomDemoCard(title = "thickness = 1, 4 and 8, in dp; 0 draws no line") {
                    Column(arrangement = arrangeVerticallySpacedBy(12)) {
                        HorizontalDivider(thickness = 1)
                        HorizontalDivider(thickness = 4)
                        HorizontalDivider(thickness = 8)
                    }
                }

                ShowroomSubheading("color")
                ShowroomDemoCard(title = "color takes any ColorSchema, here two theme roles") {
                    Column(arrangement = arrangeVerticallySpacedBy(12)) {
                        HorizontalDivider(thickness = 4, color = color(themeColorPrimary()))
                        HorizontalDivider(thickness = 4, color = color(themeColorTertiary()))
                    }
                }

                ShowroomSubheading("style")
                ShowroomDemoCard(title = "A margin from the style insets the line on both sides") {
                    HorizontalDivider(thickness = 4, style = { margin(start = 32, end = 32) })
                }

                ShowroomNote(
                    "A divider dispatches no trigger and is not clickable, so any events declared on it never fire. " +
                        "A thickness of 0 draws no line."
                )

            
            }
        )
    }
}
