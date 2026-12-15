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
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.divider.VerticalDivider
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object VerticalDividerTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "VerticalDivider"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A thin vertical line, as tall as the space its parent gives it, that separates " +
                    "content side by side. It is the Material 3 VerticalDivider: 1dp wide and in the theme " +
                    "divider color until you say otherwise.",
            code = """
                Row(style = { size(width = wrapHorizontally(), height = fixedVertically(48)) }) {
                    SimpleText(text = "Left")
                    VerticalDivider()
                    SimpleText(text = "Right")
                }
                """,
            related = listOf(
            tileRelation("HorizontalDivider"),
            tileRelation("Row"),
            ),
            variations = {
                ShowroomSubheading("Default")
                ShowroomDemoCard(title = "No parameter: 1dp, the divider color, the parent's full height (a Row of fixed height)") {
                    Row(
                        arrangement = arrangeHorizontallySpacedBy(12),
                        style = { size(width = wrapHorizontally(), height = fixedVertically(48)) }
                    ) {
                        SimpleText(text = "Left")
                        VerticalDivider()
                        SimpleText(text = "Right")
                    }
                }

                ShowroomSubheading("thickness")
                ShowroomDemoCard(title = "thickness = 1, 4 and 8, in dp; 0 draws no line") {
                    Row(
                        arrangement = arrangeHorizontallySpacedBy(12),
                        style = { size(width = wrapHorizontally(), height = fixedVertically(48)) }
                    ) {
                        VerticalDivider(thickness = 1)
                        VerticalDivider(thickness = 4)
                        VerticalDivider(thickness = 8)
                    }
                }

                ShowroomSubheading("color")
                ShowroomDemoCard(title = "color takes any ColorSchema, here two theme roles") {
                    Row(
                        arrangement = arrangeHorizontallySpacedBy(12),
                        style = { size(width = wrapHorizontally(), height = fixedVertically(48)) }
                    ) {
                        VerticalDivider(thickness = 4, color = color(themeColorPrimary()))
                        VerticalDivider(thickness = 4, color = color(themeColorTertiary()))
                    }
                }

                ShowroomSubheading("style")
                ShowroomDemoCard(title = "A vertical margin from the style shortens the line at both ends") {
                    Row(
                        arrangement = arrangeHorizontallySpacedBy(12),
                        style = { size(width = wrapHorizontally(), height = fixedVertically(48)) }
                    ) {
                        VerticalDivider(thickness = 4, style = { margin(top = 12, bottom = 12) })
                    }
                }

                ShowroomNote(
                    "A divider dispatches no trigger and is not clickable, so any events declared on it never fire. " +
                        "It needs a parent of bounded height, such as a Row with a fixed height."
                )

            
            }
        )
    }
}
