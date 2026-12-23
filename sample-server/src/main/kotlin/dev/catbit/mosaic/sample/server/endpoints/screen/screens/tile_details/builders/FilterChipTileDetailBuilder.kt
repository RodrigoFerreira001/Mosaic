package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.filterChipColors
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.style.selectableChipElevation
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeLarge
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.chips.FilterChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.defaultFilterChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.elevatedFilterChip
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row

private val filters = listOf("active" to "Active", "archived" to "Archived", "starred" to "Starred")

object FilterChipTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "FilterChip"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 chip with a toggleable selected state — used to filter content. " +
                    "A tap flips selected on the client right away, with no round trip, and then fires onCheck or onUncheck " +
                    "followed by onCheckChanged. Being selected adds no check icon by itself: here UpdateTiles sets the " +
                    "leading one Material 3 shows on a selected filter chip.",
            code = """
                FilterChip(
                    id = "activeFilter",
                    text = "Active",
                    selected = false,
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onCheck(),
                            updates = { update(tileId = "activeFilter", updateData = inlineTileUpdateData("leadingIcon" to mapOf("name" to "check", "size" to 18))) }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onUncheck(),
                            updates = { update(tileId = "activeFilter", updateData = inlineTileUpdateData("leadingIcon" to null)) }
                        )
                    }
                )
                """,
            related = listOf(
            tileRelation("AssistChip"),
            tileRelation("InputChip"),
            tileRelation("Checkbox"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Tap several — they're all independent (multi-select)") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        filters.forEach { (id, label) ->
                            FilterChip(
                                id = "filter_chip_demo_$id",
                                text = label,
                                selected = false,
                                events = {
                                    UpdateTiles(
                                        trigger = EventTriggers.onCheck(),
                                        updates = {
                                            update(
                                                tileId = "filter_chip_demo_$id",
                                                updateData = inlineTileUpdateData("leadingIcon" to mapOf("name" to "check", "size" to 18))
                                            )
                                        }
                                    )
                                    UpdateTiles(
                                        trigger = EventTriggers.onUncheck(),
                                        updates = {
                                            update(
                                                tileId = "filter_chip_demo_$id",
                                                updateData = inlineTileUpdateData("leadingIcon" to null)
                                            )
                                        }
                                    )
                                }
                            )
                        }
                    }
                }

                ShowroomSubheading("variant, selected = true, enabled = false, trailingIcon")
                ShowroomDemoCard(title = "Static examples of every other configuration") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        FilterChip(text = "Default", selected = false, variant = defaultFilterChip())
                        FilterChip(text = "Elevated", selected = false, variant = elevatedFilterChip())
                        FilterChip(text = "Pre-selected", selected = true, leadingIcon = icon("check"))
                        FilterChip(text = "Trailing icon", selected = false, trailingIcon = icon("arrow_drop_down"))
                        FilterChip(text = "Disabled", selected = false, enabled = false)
                    }
                }

                ShowroomSubheading("shape — any ShapeSchema")
                ShowroomDemoCard(title = "null keeps the chip's default; here a theme token, a cut corner and a rectangle") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        FilterChip(text = "default", selected = true)
                        FilterChip(text = "theme large", selected = true, shape = themeShape(themeShapeLarge()))
                        FilterChip(text = "cut 10", selected = true, shape = cutCornerShape(all = 10))
                        FilterChip(text = "rectangle", selected = true, shape = rectangleShape())
                    }
                }

                ShowroomSubheading("colors — filterChipColors(...)")
                ShowroomDemoCard(title = "Each color set replaces that one color of the variant's defaults") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        FilterChip(text = "container", selected = true, colors = filterChipColors(selectedContainerColor = color(themeColorTertiary()), selectedLabelColor = color(themeColorOnTertiary())))
                        FilterChip(text = "label", selected = true, colors = filterChipColors(selectedLabelColor = color(themeColorError()), iconColor = color(themeColorError())))
                    }
                }

                ShowroomSubheading("elevation — selectableChipElevation(...)")
                ShowroomDemoCard(title = "Press and hold to see the states; a state left out keeps its default") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        FilterChip(text = "resting 6", selected = true, elevation = selectableChipElevation(elevation = elevation(6)), variant = elevatedFilterChip())
                        FilterChip(text = "pressed 12", selected = true, elevation = selectableChipElevation(pressedElevation = elevation(12)), variant = elevatedFilterChip())
                    }
                }

                ShowroomSubheading("border — borderStroke(color, thickness)")
                ShowroomDemoCard(title = "The chip's own border, drawn along its shape; by default only an unselected chip of the default variant has one") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        FilterChip(text = "replaces the outline", selected = true, border = borderStroke(color(themeColorTertiary()), 3))
                        FilterChip(text = "elevated + border", selected = true, border = borderStroke(color(themeColorTertiary()), 2), variant = elevatedFilterChip())
                    }
                }

                ShowroomSubheading("horizontalArrangement and contentPadding")
                ShowroomDemoCard(title = "The layout of icon and label, and the space inside the container (not style { padding })") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        FilterChip(text = "default", selected = true)
                        FilterChip(text = "tight", selected = true, contentPadding = paddingValues(horizontal = 4, vertical = 0))
                        FilterChip(text = "wide", selected = true, contentPadding = paddingValues(horizontal = 32, vertical = 4))
                        FilterChip(text = "spaced", selected = true, leadingIcon = icon("star"), horizontalArrangement = arrangeHorizontallySpacedBy(24))
                    }
                }

            
            }
        )
    }
}
