package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.elevationLevel4
import dev.catbit.mosaic.server.builder.style.floatingActionButtonElevation
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeLarge
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.FloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.expressiveMediumFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.smallFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.largeFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.standardFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row

object FloatingActionButtonTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "FloatingActionButton"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 FAB showing a single icon, in four sizes (small, standard, medium, large) — a screen's primary, " +
                    "most persistent action. Use it for the screen's most prominent action (e.g. compose, add, " +
                    "create), which should stay reachable even while the screen scrolls. Unlike Button, the " +
                    "FAB only has an icon — no text label — and it has no enabled/loading state: Material 3 " +
                    "FABs don't support being disabled in place.",
            code = """
                FloatingActionButton(
                    id = "addFab",
                    icon = icon("add"),
                    size = standardFloatingActionButton(),
                    shape = cutCornerShape(all = 16),
                    containerColor = color(themeColorTertiary()),
                    events = {
                        Navigate(trigger = EventTriggers.onClick(), navigatorId = "root", destination = "create_item")
                    }
                )

                // Hiding it when the action isn't available right now:
                UpdateTiles(
                    trigger = EventTriggers.onSuccess(),
                    updates = { update(tileId = "addFab", updateData = inlineTileUpdateData("visibility" to "GONE")) }
                )
                """,
            related = listOf(
            tileRelation("IconButton"),
            tileRelation("Button"),
            tileRelation("BottomAppBar"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "The 4 Material 3 sizes (40, 56, 80 and 96dp), one DisplaySnackbar per click") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        FloatingActionButton(
                            icon = icon("add"),
                            size = smallFloatingActionButton(),
                            events = {
                                DisplaySnackbar(trigger = EventTriggers.onClick(), message = "smallFloatingActionButton()")
                            }
                        )
                        FloatingActionButton(
                            icon = icon("edit"),
                            size = standardFloatingActionButton(),
                            events = {
                                DisplaySnackbar(trigger = EventTriggers.onClick(), message = "standardFloatingActionButton()")
                            }
                        )
                        FloatingActionButton(
                            icon = icon("star"),
                            size = expressiveMediumFloatingActionButton(),
                            events = {
                                DisplaySnackbar(trigger = EventTriggers.onClick(), message = "expressiveMediumFloatingActionButton()")
                            }
                        )
                        FloatingActionButton(
                            icon = icon("create"),
                            size = largeFloatingActionButton(),
                            events = {
                                DisplaySnackbar(trigger = EventTriggers.onClick(), message = "largeFloatingActionButton()")
                            }
                        )
                    }
                }

                ShowroomSubheading("shape — any ShapeSchema")
                ShowroomDemoCard(title = "null keeps the size's default; each size shown with a custom shape") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        FloatingActionButton(icon = icon("add"), size = smallFloatingActionButton(), shape = circleShape())
                        FloatingActionButton(icon = icon("edit"), size = standardFloatingActionButton(), shape = cutCornerShape(all = 16))
                        FloatingActionButton(icon = icon("star"), size = expressiveMediumFloatingActionButton(), shape = themeShape(themeShapeLarge()))
                        FloatingActionButton(icon = icon("create"), size = largeFloatingActionButton(), shape = rectangleShape())
                    }
                }

                ShowroomSubheading("containerColor and contentColor")
                ShowroomDemoCard(title = "A container color alone also changes the content color, so the icon stays readable") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        FloatingActionButton(
                            icon = icon("favorite"),
                            size = standardFloatingActionButton(),
                            containerColor = color(themeColorTertiary())
                        )
                        FloatingActionButton(
                            icon = icon("favorite"),
                            size = standardFloatingActionButton(),
                            containerColor = color(themeColorTertiary()),
                            contentColor = color(themeColorError())
                        )
                        FloatingActionButton(
                            icon = icon("favorite"),
                            size = standardFloatingActionButton(),
                            containerColor = color(themeColorError()),
                            contentColor = color(themeColorOnTertiary())
                        )
                    }
                }

                ShowroomSubheading("elevation — floatingActionButtonElevation(...)")
                ShowroomDemoCard(title = "Press and hover to see the states; a state left out keeps its default") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        FloatingActionButton(
                            icon = icon("add"),
                            size = standardFloatingActionButton(),
                            elevation = floatingActionButtonElevation(hoveredElevation = elevation(elevationLevel4()))
                        )
                        FloatingActionButton(
                            icon = icon("add"),
                            size = standardFloatingActionButton(),
                            elevation = floatingActionButtonElevation(
                                defaultElevation = elevation(0),
                                pressedElevation = elevation(0),
                                focusedElevation = elevation(0),
                                hoveredElevation = elevation(0)
                            )
                        )
                    }
                }

                ShowroomSubheading("Hiding a FAB whose action isn't available")
                ShowroomDemoCard(title = "No enabled — toggle visibility instead") {
                    Box(style = { size(width = fillHorizontally(), height = fixedVertically(72)) }) {
                        FloatingActionButton(
                            id = "fab_visibility_demo",
                            icon = icon("add"),
                            size = standardFloatingActionButton()
                        )
                    }
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Button(
                            text = "Hide FAB",
                            buttonType = outlinedButton(),
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onClick(),
                                    updates = {
                                        update(tileId = "fab_visibility_demo", updateData = inlineTileUpdateData("visibility" to "GONE"))
                                    }
                                )
                            }
                        )
                        Button(
                            text = "Show FAB",
                            buttonType = outlinedButton(),
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onClick(),
                                    updates = {
                                        update(tileId = "fab_visibility_demo", updateData = inlineTileUpdateData("visibility" to "VISIBLE"))
                                    }
                                )
                            }
                        )
                    }
                }
                ShowroomNote(
                    "Material 3 FABs intentionally have no enabled parameter — a disabled-but-visible FAB fights " +
                        "the emphasis it's supposed to carry. Hide it entirely with the visibility field every tile " +
                        "has (mirrors an AnimatedVisibility around the FAB in plain Compose) instead of trying to " +
                        "gray it out."
                )

            
            }
        )
    }
}
