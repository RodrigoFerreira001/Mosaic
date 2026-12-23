package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.menuItemColors
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.MenuItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.menu.Menu

object MenuTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "Menu"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A box that overlays a DropdownMenu on top of its anchor content — contextual " +
                    "action menus, dropdown pickers. expanded opens it, from the anchor's click. A tap outside or going back " +
                    "closes it in the client, with no round trip; picking an item does not, so the item's event " +
                    "has to write expanded = false.",
            code = """
                Menu(
                    id = "actionsMenu",
                    expanded = false,
                    items = {
                        addMenuItem(id = "edit", label = "Edit", leadingIcon = icon("edit"))
                        addMenuItem(id = "delete", label = "Delete", leadingIcon = icon("delete"))
                    },
                    tiles = {
                        IconButton(
                            icon = icon("more_vert"),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onClick(), updates = {
                                    update(tileId = "actionsMenu", updateData = inlineTileUpdateData("expanded" to true))
                                })
                            }
                        )
                    },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onMenuItemClick(itemId = "edit"),
                            updates = { update(tileId = "actionsMenu", updateData = inlineTileUpdateData("expanded" to false)) }
                        )
                    }
                )
                """,
            related = listOf(
            tileRelation("Popup"),
            tileRelation("DropdownList"),
            tileRelation("IconButton"),
            ),
            variations = {
                ShowroomSubheading("offsetX, offsetY and the popup properties")
                ShowroomDemoCard(title = "The dropdown opens 24dp to the right and 100dp lower; focusable and dismissOnBackPress are set too, and dismissOnClickOutside = false keeps it open when you tap outside, so close it with an item") {
                    StyledMenu(id = "menu_position_demo", offsetX = 24, offsetY = 100, focusable = true, dismissOnBackPress = false, dismissOnClickOutside = false)
                }

                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Tap the icon, pick an item — fires a real event") {
                    Menu(
                        id = "menu_demo",
                        expanded = false,
                        items = {
                            addMenuItem(id = "edit", label = "Edit", leadingIcon = icon("edit"))
                            addMenuItem(id = "share", label = "Share", leadingIcon = icon("share"))
                            addMenuItem(id = "shortcut", label = "Rename", trailingIcon = icon("keyboard"))
                            addMenuItem(id = "delete", label = "Delete", leadingIcon = icon("delete"))
                        },
                        tiles = {
                            IconButton(
                                icon = icon("more_vert"),
                                events = {
                                    UpdateTiles(
                                        trigger = EventTriggers.onClick(),
                                        updates = { update(tileId = "menu_demo", updateData = inlineTileUpdateData("expanded" to true)) }
                                    )
                                }
                            )
                        },
                        events = {
                            listOf("edit", "share", "shortcut", "delete").forEach { id ->
                                UpdateTiles(
                                    trigger = EventTriggers.onMenuItemClick(itemId = id),
                                    updates = { update(tileId = "menu_demo", updateData = inlineTileUpdateData("expanded" to false)) }
                                )
                                DisplaySnackbar(
                                    trigger = EventTriggers.onMenuItemClick(itemId = id),
                                    message = "Item \"$id\" clicked"
                                )
                            }
                        }
                    )
                }

                ShowroomSubheading("shape, containerColor, elevations, border")
                ShowroomDemoCard(title = "A cut-corner dropdown in the tertiary container color, with a 6dp shadow and a border") {
                    StyledMenu(
                        id = "menu_appearance_demo",
                        shape = cutCornerShape(all = 12),
                        containerColor = color(themeColorTertiaryContainer()),
                        tonalElevation = elevation(2),
                        shadowElevation = elevation(6),
                        border = borderStroke(color(themeColorTertiary()), 2)
                    )
                }

                ShowroomSubheading("colors, contentPadding, item enabled")
                ShowroomDemoCard(title = "Primary item text, 32dp of padding inside every item, and a disabled last item") {
                    StyledMenu(
                        id = "menu_items_demo",
                        colors = menuItemColors(textColor = color(themeColorPrimary())),
                        contentPadding = paddingValues(horizontal = 32, vertical = 12),
                        disableLast = true
                    )
                }

            
            }
        )
    }
}

private fun TileSchemaBuilderScope.StyledMenu(
    id: String,
    offsetX: Int? = null,
    offsetY: Int? = null,
    focusable: Boolean? = null,
    dismissOnBackPress: Boolean? = null,
    dismissOnClickOutside: Boolean? = null,
    shape: ShapeSchema? = null,
    containerColor: ColorSchema? = null,
    tonalElevation: ElevationSchema? = null,
    shadowElevation: ElevationSchema? = null,
    border: BorderStrokeSchema? = null,
    colors: MenuItemColorsSchema? = null,
    contentPadding: PaddingSchema? = null,
    disableLast: Boolean = false
) {
    Menu(
        id = id,
        offsetX = offsetX,
        offsetY = offsetY,
        focusable = focusable,
        dismissOnBackPress = dismissOnBackPress,
        dismissOnClickOutside = dismissOnClickOutside,
        shape = shape,
        containerColor = containerColor,
        tonalElevation = tonalElevation,
        shadowElevation = shadowElevation,
        border = border,
        colors = colors,
        contentPadding = contentPadding,
        items = {
            addMenuItem(id = "edit", label = "Edit", leadingIcon = icon("edit"))
            addMenuItem(id = "share", label = "Share", leadingIcon = icon("share"))
            addMenuItem(id = "delete", label = "Delete", leadingIcon = icon("delete"), enabled = if (disableLast) false else null)
        },
        tiles = {
            IconButton(
                icon = icon("more_vert"),
                events = {
                    UpdateTiles(
                        trigger = EventTriggers.onClick(),
                        updates = { update(tileId = id, updateData = inlineTileUpdateData("expanded" to true)) }
                    )
                }
            )
        },
        events = {
            listOf("edit", "share", "delete").forEach { item ->
                UpdateTiles(
                    trigger = EventTriggers.onMenuItemClick(itemId = item),
                    updates = { update(tileId = id, updateData = inlineTileUpdateData("expanded" to false)) }
                )
            }
        }
    )
}
