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
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeSpaceEvenly
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.FlexibleBottomAppBar
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton

object FlexibleBottomAppBarTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "FlexibleBottomAppBar"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 (expressive, experimental) flexible bottom app bar: the content tiles are laid out freely in a row. It dispatches no trigger; wire events on the content tiles."
            )

            ShowroomSectionTitle("content")
            ShowroomDemoCard(title = "Three icon buttons") {
                FlexibleBottomAppBar {
                    IconButton(icon = icon("menu"))
                    IconButton(icon = icon("search"))
                    IconButton(icon = icon("more_vert"))
                }
            }

            ShowroomSectionTitle("horizontalArrangement, expandedHeight, contentPadding")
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

            ShowroomSectionTitle("containerColor, contentColor")
            ShowroomDemoCard(title = "Tertiary colors") {
                FlexibleBottomAppBar(
                    containerColor = color(themeColorTertiaryContainer()),
                    contentColor = color(themeColorOnTertiaryContainer())
                ) {
                    IconButton(icon = icon("home"))
                    IconButton(icon = icon("favorite"))
                }
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                FlexibleBottomAppBar {
                    IconButton(icon = icon("menu"))
                    IconButton(icon = icon("search"))
                    IconButton(icon = icon("more_vert"))
                }
                """
            )

            ShowroomRelated(
                names = listOf("BottomAppBar", "TopAppBar", "ShortNavigationBar"),
                destination = "tileDetails"
            )
        }
    }
}
