package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorOutline
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.menuItemColors
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.style.textFieldColors
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeExtraLarge
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.inputs.DropdownList
import dev.catbit.mosaic.server.builder.tile.builders.inputs.errorDropdownList
import dev.catbit.mosaic.server.builder.tile.builders.inputs.filledDropdownList
import dev.catbit.mosaic.server.builder.tile.builders.inputs.outlinedDropdownList
import dev.catbit.mosaic.server.builder.tile.builders.inputs.selectOption
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object DropdownListTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "DropdownList"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "Material 3's ExposedDropdownMenuBox — choosing one option from a predefined " +
                    "list. The client always sends expanded = false — whether the menu is open is controlled " +
                    "by the client itself, not the server. The server only needs to react to " +
                    "OnDropdownListItemSelected(id) and keep selectedOptionId in sync.",
            code = """
                DropdownList(
                    id = "dd_status",
                    options = listOf(
                        selectOption("active", "Active"),
                        selectOption("inactive", "Inactive"),
                        selectOption("pending", "Pending"),
                    ),
                    selectedOptionId = "active",
                    kind = outlinedDropdownList(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onDropdownListItemSelected("inactive"),
                            updates = {
                                update(tileId = "warning_text", updateData = inlineTileUpdateData("visibility" to "VISIBLE"))
                            }
                        )
                    }
                )
                """,
            related = listOf(
            tileRelation("RadioButton"),
            tileRelation("TextField"),
            tileRelation("Menu"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Pick a status — each option fires its own trigger") {
                    DropdownList(
                        id = "dropdown_demo",
                        options = listOf(
                            selectOption("active", "Active"),
                            selectOption("inactive", "Inactive"),
                            selectOption("pending", "Pending"),
                        ),
                        selectedOptionId = "active",
                        kind = outlinedDropdownList(),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onDropdownListItemSelected("active"),
                                updates = {
                                    update(tileId = "dropdown_demo", updateData = inlineTileUpdateData("selectedOptionId" to "active"))
                                    update(tileId = "dropdown_demo_label", updateData = inlineTileUpdateData("text" to "Status: Active"))
                                }
                            )
                            UpdateTiles(
                                trigger = EventTriggers.onDropdownListItemSelected("inactive"),
                                updates = {
                                    update(tileId = "dropdown_demo", updateData = inlineTileUpdateData("selectedOptionId" to "inactive"))
                                    update(tileId = "dropdown_demo_label", updateData = inlineTileUpdateData("text" to "Status: Inactive"))
                                }
                            )
                            UpdateTiles(
                                trigger = EventTriggers.onDropdownListItemSelected("pending"),
                                updates = {
                                    update(tileId = "dropdown_demo", updateData = inlineTileUpdateData("selectedOptionId" to "pending"))
                                    update(tileId = "dropdown_demo_label", updateData = inlineTileUpdateData("text" to "Status: Pending"))
                                }
                            )
                        }
                    )
                    SimpleText(id = "dropdown_demo_label", text = "Status: Active")
                }

                ShowroomSubheading("kind, state, supportingText, enabled = false")
                ShowroomDemoCard(title = "filledDropdownList(), errorDropdownList() with supportingText, disabled") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        DropdownList(
                            options = listOf(selectOption("a", "Option A"), selectOption("b", "Option B")),
                            selectedOptionId = "a",
                            kind = filledDropdownList()
                        )
                        DropdownList(
                            options = listOf(selectOption("a", "Option A"), selectOption("b", "Option B")),
                            selectedOptionId = "a",
                            kind = outlinedDropdownList(),
                            state = errorDropdownList(),
                            supportingText = "Selection required"
                        )
                        DropdownList(
                            options = listOf(selectOption("a", "Option A"), selectOption("b", "Option B")),
                            selectedOptionId = "a",
                            kind = outlinedDropdownList(),
                            enabled = false
                        )
                    }
                }

                ShowroomSubheading("Anchor field — label, placeholder, shape, colors")
                ShowroomNote("The anchor field keeps the TextField names. Left out, each one keeps the default of the kind.")
                ShowroomDemoCard(title = "label and placeholder, a rectangle shape, and anchor colors") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        DropdownList(
                            options = listOf(selectOption("a", "Option A"), selectOption("b", "Option B")),
                            selectedOptionId = "a",
                            label = "Plan",
                            placeholder = "Pick a plan"
                        )
                        DropdownList(
                            options = listOf(selectOption("a", "Option A"), selectOption("b", "Option B")),
                            selectedOptionId = "a",
                            kind = filledDropdownList(),
                            label = "Rectangle",
                            shape = rectangleShape()
                        )
                        DropdownList(
                            options = listOf(selectOption("a", "Option A"), selectOption("b", "Option B")),
                            selectedOptionId = "a",
                            kind = filledDropdownList(),
                            label = "Colors",
                            colors = textFieldColors(unfocusedContainerColor = color(themeColorSecondaryContainer()))
                        )
                    }
                }

                ShowroomSubheading("Menu — menuShape, menuContainerColor, menuBorder, menuTonalElevation, menuShadowElevation, menuMatchAnchorWidth")
                ShowroomNote("Open each dropdown to see its menu. menuTonalElevation only tints a menu whose container color is the theme surface; menuMatchAnchorWidth = false sizes the menu by its content.")
                ShowroomDemoCard(title = "A tinted, bordered, extra large menu and a content-sized menu") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        DropdownList(
                            options = listOf(selectOption("a", "Option A"), selectOption("b", "Option B")),
                            selectedOptionId = "a",
                            label = "Styled menu",
                            menuShape = themeShape(themeShapeExtraLarge()),
                            menuContainerColor = color(themeColorTertiaryContainer()),
                            menuBorder = borderStroke(color(themeColorOutline()), 2),
                            menuShadowElevation = elevation(12)
                        )
                        DropdownList(
                            options = listOf(selectOption("a", "Option A"), selectOption("b", "Option B")),
                            selectedOptionId = "a",
                            label = "Content width",
                            menuMatchAnchorWidth = false
                        )
                        DropdownList(
                            options = listOf(selectOption("a", "Option A"), selectOption("b", "Option B")),
                            selectedOptionId = "a",
                            label = "Tonal elevation",
                            menuContainerColor = color(ColorSchema.Theme.Color.SURFACE),
                            menuTonalElevation = elevation(12)
                        )
                    }
                }

                ShowroomSubheading("Items — itemColors, itemContentPadding, option icons")
                ShowroomNote("itemColors and itemContentPadding apply to every item; leadingIcon and trailingIcon belong to each option.")
                ShowroomDemoCard(title = "Colored text, roomier items, and options with icons") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        DropdownList(
                            options = listOf(selectOption("a", "Option A"), selectOption("b", "Option B")),
                            selectedOptionId = "a",
                            label = "Item colors",
                            itemColors = menuItemColors(textColor = color(themeColorPrimary()))
                        )
                        DropdownList(
                            options = listOf(selectOption("a", "Option A"), selectOption("b", "Option B")),
                            selectedOptionId = "a",
                            label = "Item padding",
                            itemContentPadding = paddingValues(horizontal = 24, vertical = 16)
                        )
                        DropdownList(
                            options = listOf(
                                selectOption("home", "Home", leadingIcon = icon(name = "home")),
                                selectOption("starred", "Starred", leadingIcon = icon(name = "star"), trailingIcon = icon(name = "check")),
                                selectOption("trash", "Trash", leadingIcon = icon(name = "delete", color = color(themeColorError())))
                            ),
                            selectedOptionId = "home",
                            label = "Option icons"
                        )
                    }
                }

            
            }
        )
    }
}
