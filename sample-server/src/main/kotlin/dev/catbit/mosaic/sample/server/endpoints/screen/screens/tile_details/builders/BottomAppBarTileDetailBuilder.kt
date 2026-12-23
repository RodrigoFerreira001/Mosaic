package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorSurface
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.containerInsetsNavigationBar
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.BottomAppBar
import dev.catbit.mosaic.server.builder.tile.builders.buttons.FloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.standardFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton

object BottomAppBarTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "BottomAppBar"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 bottom bar with actions on the left and an optional FAB anchored " +
                    "on the right. actions runs inside a RowScope — children can use weight modifiers via " +
                    "LocalRowScope. floatingActionButton stays anchored on the right, separate from the " +
                    "normal actions flow.",
            code = """
                BottomAppBar(
                    id = "bottomBar",
                    actions = {
                        IconButton(icon = icon("delete"), events = { SendNetworkRequest(trigger = EventTriggers.onClick()) })
                        IconButton(icon = icon("share"), events = { TriggerEvent(eventId = "shareEvent", trigger = EventTriggers.onClick()) })
                    },
                    floatingActionButton = {
                        FloatingActionButton(icon = icon("add"), size = standardFloatingActionButton(), events = { Navigate(trigger = EventTriggers.onClick(), destination = "create") })
                    }
                )
                """,
            related = listOf(
            tileRelation("TopAppBar"),
            tileRelation("FloatingActionButton"),
            tileRelation("IconButton"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "2 actions + FAB, all firing real events") {
                    BottomAppBar(
                        style = { size(width = fillHorizontally()) },
                        actions = {
                            IconButton(
                                icon = icon("delete"),
                                events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Delete clicked") }
                            )
                            IconButton(
                                icon = icon("share"),
                                events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Share clicked") }
                            )
                        },
                        floatingActionButton = {
                            FloatingActionButton(
                                icon = icon("add"),
                                size = standardFloatingActionButton(),
                                events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "FAB clicked") }
                            )
                        }
                    )
                }

                ShowroomSubheading("actions sharing the width")
                ShowroomDemoCard(title = "Two buttons with weights 1 and 2: the second is twice as wide") {
                    BottomAppBar(
                        style = { size(width = fillHorizontally()) },
                        actions = {
                            Button(
                                text = "Cancel",
                                buttonType = textButton(),
                                style = { size(width = weightHorizontally(1f)) },
                                events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Cancel clicked") }
                            )
                            Button(
                                text = "Save",
                                style = { size(width = weightHorizontally(2f)) },
                                events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Save clicked") }
                            )
                        }
                    )
                }

                ShowroomSubheading("containerColor, contentColor, tonalElevation, contentPadding, containerInsets")
                ShowroomDemoCard(title = "A surface bar tinted by a 12dp tonal elevation, with primary content and 24dp padding; containerInsets = containerInsetsNavigationBar() puts the background under the gesture bar") {
                    BottomAppBar(
                        style = { size(width = fillHorizontally()) },
                        containerColor = color(themeColorSurface()),
                        contentColor = color(themeColorPrimary()),
                        tonalElevation = elevation(12),
                        contentPadding = paddingValues(horizontal = 24, vertical = 0),
                        containerInsets = containerInsetsNavigationBar(),
                        actions = {
                            IconButton(icon = icon("search"))
                            IconButton(icon = icon("favorite"))
                        }
                    )
                }

            
            }
        )
    }
}
