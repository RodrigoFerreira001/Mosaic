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
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.color.themeColorOnError
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.inputChipColors
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.style.selectableChipElevation
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeLarge
import dev.catbit.mosaic.server.builder.typography.typographyLabelSmall
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.tiles.RemoveTiles
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.chips.InputChip
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object InputChipTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "InputChip"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 chip representing a discrete value chosen by the user — tags, " +
                    "contacts, removable items. There's no elevated variant (Material 3 doesn't define one " +
                    "for InputChip). The trailingIcon (usually a \"close\") is purely visual — clicking " +
                    "anywhere on the chip fires onCheck/onUncheck; it's the server that decides to remove the " +
                    "tile with RemoveTiles.",
            code = """
                InputChip(
                    id = "tag_${'$'}{tag.id}",
                    text = tag.name,
                    trailingIcon = icon("close"),
                    selected = true,
                    events = {
                        RemoveTiles(
                            trigger = EventTriggers.onUncheck(),
                            groupingTileId = "tagContainer",
                            tileIds = listOf("tag_${'$'}{tag.id}")
                        )
                    }
                )
                """,
            related = listOf(
            tileRelation("AssistChip"),
            tileRelation("FilterChip"),
            tileRelation("SuggestionChip"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Tap a chip to really remove it via RemoveTiles") {
                    Row(
                        id = "input_chip_demo_container",
                        arrangement = arrangeHorizontallySpacedBy(8)
                    ) {
                        listOf("kotlin", "compose", "ktor").forEach { tag ->
                            InputChip(
                                id = "input_chip_demo_$tag",
                                text = tag,
                                trailingIcon = icon("close"),
                                selected = true,
                                events = {
                                    RemoveTiles(
                                        trigger = EventTriggers.onUncheck(),
                                        groupingTileId = "input_chip_demo_container",
                                        tileIds = listOf("input_chip_demo_$tag")
                                    )
                                }
                            )
                        }
                    }
                    SimpleText(text = "Reload the page to bring the chips back")
                }

                ShowroomSubheading("selected = false, enabled = false")
                ShowroomDemoCard(title = "Unselected (unchecked look) vs disabled") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        InputChip(text = "Unselected", trailingIcon = icon("close"), selected = false)
                        InputChip(text = "Disabled", trailingIcon = icon("close"), selected = true, enabled = false)
                    }
                }

                ShowroomSubheading("shape — any ShapeSchema")
                ShowroomDemoCard(title = "null keeps the chip's default; here a theme token, a cut corner and a rectangle") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        InputChip(text = "default", selected = true)
                        InputChip(text = "theme large", selected = true, shape = themeShape(themeShapeLarge()))
                        InputChip(text = "cut 10", selected = true, shape = cutCornerShape(all = 10))
                        InputChip(text = "rectangle", selected = true, shape = rectangleShape())
                    }
                }

                ShowroomSubheading("colors — inputChipColors(...)")
                ShowroomDemoCard(title = "Each color set replaces that one color of the variant's defaults") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        InputChip(text = "container", selected = true, colors = inputChipColors(selectedContainerColor = color(themeColorTertiary()), selectedLabelColor = color(themeColorOnTertiary())))
                        InputChip(text = "label", selected = true, colors = inputChipColors(selectedLabelColor = color(themeColorError())))
                    }
                }

                ShowroomSubheading("elevation — selectableChipElevation(...)")
                ShowroomDemoCard(title = "Press and hold to see the states; a state left out keeps its default") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        InputChip(text = "resting 6", selected = true, elevation = selectableChipElevation(elevation = elevation(6)))
                        InputChip(text = "pressed 12", selected = true, elevation = selectableChipElevation(pressedElevation = elevation(12)))
                    }
                }

                ShowroomSubheading("border — borderStroke(color, thickness)")
                ShowroomDemoCard(title = "The chip's own border, drawn along its shape; on the elevated variant there is none by default") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        InputChip(text = "replaces the outline", selected = true, border = borderStroke(color(themeColorTertiary()), 3))
                        InputChip(text = "elevated + border", selected = true, border = borderStroke(color(themeColorError()), 2), shape = cutCornerShape(all = 10))
                    }
                }

                ShowroomSubheading("horizontalArrangement and contentPadding")
                ShowroomDemoCard(title = "The layout of icon and label, and the space inside the container (not style { padding })") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        InputChip(text = "default", selected = true)
                        InputChip(text = "tight", selected = true, contentPadding = paddingValues(horizontal = 4, vertical = 0))
                        InputChip(text = "wide", selected = true, contentPadding = paddingValues(horizontal = 32, vertical = 4))
                        InputChip(text = "spaced", selected = true, leadingIcon = icon("star"), horizontalArrangement = arrangeHorizontallySpacedBy(24))
                    }
                }

                ShowroomSubheading("avatar — a child tile at the start of the chip")
                ShowroomDemoCard(title = "Any tile can be the avatar; it keeps its own events and style and can be updated by its id") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        InputChip(
                            text = "Ana",
                            selected = false,
                            avatar = {
                                Box(
                                    style = {
                                        size(width = fixedHorizontally(24), height = fixedVertically(24))
                                        clip(circleShape())
                                        background(color(themeColorTertiary()))
                                    },
                                    alignment = alignToCenter()
                                ) {
                                    SimpleText(text = "A", typography = typographyLabelSmall(), color = color(themeColorOnTertiary()))
                                }
                            }
                        )
                        InputChip(
                            text = "Bruno",
                            selected = true,
                            avatar = {
                                Box(
                                    style = {
                                        size(width = fixedHorizontally(24), height = fixedVertically(24))
                                        clip(circleShape())
                                        background(color(themeColorError()))
                                    },
                                    alignment = alignToCenter()
                                ) {
                                    SimpleText(text = "B", typography = typographyLabelSmall(), color = color(themeColorOnError()))
                                }
                            }
                        )
                    }
                }

            
            }
        )
    }
}
