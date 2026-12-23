package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToStart
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.FloatingActionButtonMenu
import dev.catbit.mosaic.server.builder.tile.builders.buttons.largeFabMenuSize

object FloatingActionButtonMenuTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "FloatingActionButtonMenu"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 (expressive, experimental) floating action button menu. The toggle button opens a column of labeled items; OnCheck and OnUncheck fire on open and close, OnFabMenuItemClick carries the item id.",
            code = """
                FloatingActionButtonMenu(
                    icon = icon("add"),
                    checkedIcon = icon("close"),
                    style = { size(width = fillHorizontally(), height = fixedVertically(280)) }
                ) {
                    item(id = "photo", label = "Photo", icon = icon("photo_camera"))
                    item(id = "video", label = "Video", icon = icon("videocam"))
                    item(id = "file", label = "File", icon = icon("attach_file"))
                }
                """,
            related = listOf(
            tileRelation("FloatingActionButton"),
            tileRelation("ExtendedFloatingActionButton"),
            tileRelation("SplitButton"),
            ),
            variations = {
                ShowroomSubheading("icon, checkedIcon, items")
                ShowroomDemoCard(title = "A menu with three actions") {
                    FloatingActionButtonMenu(
                        icon = icon("add"),
                        checkedIcon = icon("close"),
                        style = { size(width = fillHorizontally(), height = fixedVertically(280)) }
                    ) {
                        item(id = "photo", label = "Photo", icon = icon("photo_camera"))
                        item(id = "video", label = "Video", icon = icon("videocam"))
                        item(id = "file", label = "File", icon = icon("attach_file"))
                    }
                }

                ShowroomSubheading("expanded")
                ShowroomNote("expanded = true starts the menu open")
                ShowroomDemoCard(title = "Starts open") {
                    FloatingActionButtonMenu(
                        icon = icon("add"),
                        expanded = true,
                        style = { size(width = fillHorizontally(), height = fixedVertically(280)) }
                    ) {
                        item(id = "a", label = "First", icon = icon("looks_one"))
                        item(id = "b", label = "Second", icon = icon("looks_two"))
                    }
                }

                ShowroomSubheading("itemsAlignment, size, colors")
                ShowroomDemoCard(title = "Large button with tertiary colors") {
                    FloatingActionButtonMenu(
                        icon = icon("add"),
                        size = largeFabMenuSize(),
                        itemsAlignment = alignHorizontallyToStart(),
                        buttonContainerColor = color(themeColorTertiaryContainer()),
                        buttonCheckedContainerColor = color(themeColorTertiary()),
                        style = { size(width = fillHorizontally(), height = fixedVertically(300)) }
                    ) {
                        item(id = "a", label = "First", icon = icon("looks_one"), containerColor = color(themeColorTertiaryContainer()))
                    }
                }

                ShowroomNote("icon and checkedIcon keep their own color. Their size is ignored: the button animates it according to size.")
                ShowroomDemoCard(title = "An error colored icon while closed") {
                    FloatingActionButtonMenu(
                        icon = icon("favorite", color = color(themeColorError())),
                        style = { size(width = fillHorizontally(), height = fixedVertically(240)) }
                    ) {
                        item(id = "a", label = "First", icon = icon("looks_one"))
                    }
                }

                ShowroomSubheading("Triggers")
                ShowroomNote("OnFabMenuItemClick carries the id of the tapped item.")
                ShowroomDemoCard(title = "An item shows a snackbar") {
                    FloatingActionButtonMenu(
                        icon = icon("add"),
                        events = { DisplaySnackbar(trigger = EventTriggers.onFabMenuItemClick("photo"), message = "Photo chosen") },
                        style = { size(width = fillHorizontally(), height = fixedVertically(240)) }
                    ) {
                        item(id = "photo", label = "Photo", icon = icon("photo_camera"))
                    }
                }

            
            }
        )
    }
}
