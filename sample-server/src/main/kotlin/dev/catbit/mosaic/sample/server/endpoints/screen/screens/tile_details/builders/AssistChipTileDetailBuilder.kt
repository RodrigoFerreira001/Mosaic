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
import dev.catbit.mosaic.server.builder.style.chipColors
import dev.catbit.mosaic.server.builder.style.chipElevation
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeLarge
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.builders.chips.AssistChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.defaultAssistChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.elevatedAssistChip
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row

object AssistChipTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "AssistChip"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 chip for smart/automated actions that cross apps — like " +
                    "\"Add to Calendar\" or \"Share\". Use it for actions triggered by context, not selection: " +
                    "unlike FilterChip/InputChip, AssistChip has no selected state — it's always an action " +
                    "button wearing a chip's appearance.",
            code = """
                AssistChip(
                    id = "calendarChip",
                    text = "Add to Calendar",
                    leadingIcon = icon("calendar_today"),
                    variant = defaultAssistChip(),
                    events = {
                        Navigate(trigger = EventTriggers.onClick(), screenId = "calendar")
                    }
                )
                """,
            related = listOf(
            tileRelation("FilterChip"),
            tileRelation("InputChip"),
            tileRelation("SuggestionChip"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Tap to fire a real action") {
                    AssistChip(
                        id = "assist_chip_demo",
                        text = "Add to calendar",
                        leadingIcon = icon("calendar_today"),
                        variant = defaultAssistChip(),
                        events = {
                            DisplaySnackbar(
                                trigger = EventTriggers.onClick(),
                                message = "AssistChip fired a real event"
                            )
                        }
                    )
                }

                ShowroomSubheading("variant — defaultAssistChip() vs elevatedAssistChip()")
                ShowroomDemoCard(title = "DEFAULT is outlined, ELEVATED adds a shadow. Also: trailingIcon and enabled = false") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        AssistChip(text = "Default", leadingIcon = icon("calendar_today"), variant = defaultAssistChip())
                        AssistChip(text = "Elevated", leadingIcon = icon("calendar_today"), variant = elevatedAssistChip())
                        AssistChip(text = "Trailing icon", trailingIcon = icon("open_in_new"))
                        AssistChip(text = "Disabled", leadingIcon = icon("calendar_today"), enabled = false)
                    }
                }

                ShowroomSubheading("shape — any ShapeSchema")
                ShowroomDemoCard(title = "null keeps the chip's default; here a theme token, a cut corner and a rectangle") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        AssistChip(text = "default")
                        AssistChip(text = "theme large", shape = themeShape(themeShapeLarge()))
                        AssistChip(text = "cut 10", shape = cutCornerShape(all = 10))
                        AssistChip(text = "rectangle", shape = rectangleShape())
                    }
                }

                ShowroomSubheading("colors — chipColors(...)")
                ShowroomDemoCard(title = "Each color set replaces that one color of the variant's defaults") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        AssistChip(text = "container", colors = chipColors(containerColor = color(themeColorTertiary()), labelColor = color(themeColorOnTertiary())))
                        AssistChip(text = "label", colors = chipColors(labelColor = color(themeColorError())))
                    }
                }

                ShowroomSubheading("elevation — chipElevation(...)")
                ShowroomDemoCard(title = "Press and hold to see the states; a state left out keeps its default") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        AssistChip(text = "resting 6", elevation = chipElevation(elevation = elevation(6)), variant = elevatedAssistChip())
                        AssistChip(text = "pressed 12", elevation = chipElevation(pressedElevation = elevation(12)), variant = elevatedAssistChip())
                    }
                }

                ShowroomSubheading("border — borderStroke(color, thickness)")
                ShowroomDemoCard(title = "The chip's own border, drawn along its shape; on the elevated variant there is none by default") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        AssistChip(text = "replaces the outline", border = borderStroke(color(themeColorTertiary()), 3))
                        AssistChip(text = "elevated + border", border = borderStroke(color(themeColorTertiary()), 2), variant = elevatedAssistChip())
                    }
                }

                ShowroomSubheading("horizontalArrangement and contentPadding")
                ShowroomDemoCard(title = "The layout of icon and label, and the space inside the container (not style { padding })") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        AssistChip(text = "default")
                        AssistChip(text = "tight", contentPadding = paddingValues(horizontal = 4, vertical = 0))
                        AssistChip(text = "wide", contentPadding = paddingValues(horizontal = 32, vertical = 4))
                        AssistChip(text = "spaced", leadingIcon = icon("star"), horizontalArrangement = arrangeHorizontallySpacedBy(24))
                    }
                }

            
            }
        )
    }
}
