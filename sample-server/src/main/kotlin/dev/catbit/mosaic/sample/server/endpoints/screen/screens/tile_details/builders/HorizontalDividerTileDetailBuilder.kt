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
        ShowroomScaffold {
            ShowroomHero(
                description = "A thin horizontal line, as wide as the space its parent gives it, that separates " +
                    "content. It is the Material 3 HorizontalDivider: 1dp thick and in the theme divider color " +
                    "until you say otherwise."
            )

            ShowroomSectionTitle("Default")
            ShowroomDemoCard(title = "No parameter: 1dp, the divider color, the parent's full width") {
                Column(arrangement = arrangeVerticallySpacedBy(8)) {
                    SimpleText(text = "Above the divider")
                    HorizontalDivider()
                    SimpleText(text = "Below the divider")
                }
            }

            ShowroomSectionTitle("thickness")
            ShowroomDemoCard(title = "thickness = 1, 4 and 8, in dp; 0 draws no line") {
                Column(arrangement = arrangeVerticallySpacedBy(12)) {
                    HorizontalDivider(thickness = 1)
                    HorizontalDivider(thickness = 4)
                    HorizontalDivider(thickness = 8)
                }
            }

            ShowroomSectionTitle("color")
            ShowroomDemoCard(title = "color takes any ColorSchema, here two theme roles") {
                Column(arrangement = arrangeVerticallySpacedBy(12)) {
                    HorizontalDivider(thickness = 4, color = color(themeColorPrimary()))
                    HorizontalDivider(thickness = 4, color = color(themeColorTertiary()))
                }
            }

            ShowroomSectionTitle("style")
            ShowroomDemoCard(title = "A margin from the style insets the line on both sides") {
                HorizontalDivider(thickness = 4, style = { margin(start = 32, end = 32) })
            }

            ShowroomNote(
                "A divider dispatches no trigger and is not clickable, so any events declared on it never fire. " +
                    "A thickness of 0 draws no line."
            )

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                HorizontalDivider(thickness = 2, color = color(themeColorPrimary()))
                """
            )

            ShowroomRelated(
                names = listOf("VerticalDivider", "Column"),
                destination = "tileDetails"
            )
        }
    }
}
