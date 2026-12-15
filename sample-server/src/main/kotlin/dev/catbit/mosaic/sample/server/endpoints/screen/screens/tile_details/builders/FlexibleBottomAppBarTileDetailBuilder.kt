package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeSpaceEvenly
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.FlexibleBottomAppBar
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton

object FlexibleBottomAppBarTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "FlexibleBottomAppBar"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 (expressive, experimental) flexible bottom app bar: the content tiles are laid out freely in a row. It dispatches no trigger; wire events on the content tiles.",
            code = """
                FlexibleBottomAppBar {
                    IconButton(icon = icon("menu"))
                    IconButton(icon = icon("search"))
                    IconButton(icon = icon("more_vert"))
                }
                """,
            related = listOf(
            tileRelation("BottomAppBar"),
            tileRelation("TopAppBar"),
            tileRelation("ShortNavigationBar"),
            ),
            variations = {
                ShowroomSubheading("content")
                ShowroomDemoCard(title = "Three icon buttons") {
                    FlexibleBottomAppBar {
                        IconButton(icon = icon("menu"))
                        IconButton(icon = icon("search"))
                        IconButton(icon = icon("more_vert"))
                    }
                }

                ShowroomSubheading("horizontalArrangement, expandedHeight, contentPadding")
                ShowroomDemoCard(title = "Spaced content in a taller bar") {
                    FlexibleBottomAppBar(
                        horizontalArrangement = arrangeSpaceEvenly(),
                        expandedHeight = 96,
                        contentPadding = paddingValues(start = 24, end = 24)
                    ) {
                        IconButton(icon = icon("home"))
                        IconButton(icon = icon("favorite"))
                    }
                }

                ShowroomSubheading("containerColor, contentColor")
                ShowroomDemoCard(title = "Tertiary colors") {
                    FlexibleBottomAppBar(
                        containerColor = color(themeColorTertiaryContainer()),
                        contentColor = color(themeColorOnTertiaryContainer())
                    ) {
                        IconButton(icon = icon("home"))
                        IconButton(icon = icon("favorite"))
                    }
                }

            
            }
        )
    }
}
