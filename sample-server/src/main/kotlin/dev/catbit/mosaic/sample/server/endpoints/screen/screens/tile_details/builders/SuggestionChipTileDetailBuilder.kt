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
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.chips.SuggestionChip
import dev.catbit.mosaic.server.builder.tile.builders.chips.elevatedSuggestionChip
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object SuggestionChipTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "SuggestionChip"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 chip displaying dynamically generated suggestions — search, " +
                    "autocomplete, quick replies. Visually similar to AssistChip, but semantically it represents " +
                    "a generated suggestion (not a fixed action). A common use: filling a search field on tap.",
            code = """
                SuggestionChip(
                    id = "suggestion_${'$'}{suggestion.id}",
                    text = suggestion.text,
                    icon = icon("lightbulb"),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update(tileId = "searchBar", updateData = inlineTileUpdateData("query" to suggestion.text))
                            }
                        )
                    }
                )
                """,
            related = listOf(
            tileRelation("AssistChip"),
            tileRelation("SearchBar"),
            tileRelation("InputChip"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Tap a suggestion — it really fills the text below") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        listOf("Mosaic SDUI", "Jetpack Compose", "Kotlin Multiplatform").forEach { suggestion ->
                            SuggestionChip(
                                id = "suggestion_chip_demo_${suggestion.hashCode()}",
                                text = suggestion,
                                icon = icon("lightbulb"),
                                events = {
                                    UpdateTiles(
                                        trigger = EventTriggers.onClick(),
                                        updates = {
                                            update(
                                                tileId = "suggestion_chip_demo_result",
                                                updateData = inlineTileUpdateData("text" to "You picked: $suggestion")
                                            )
                                        }
                                    )
                                }
                            )
                        }
                    }
                    SimpleText(id = "suggestion_chip_demo_result", text = "No suggestion picked yet")
                }

                ShowroomSubheading("variant, enabled = false")
                ShowroomDemoCard(title = "defaultSuggestionChip() (outlined) vs elevatedSuggestionChip()") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        SuggestionChip(text = "Elevated", icon = icon("lightbulb"), variant = elevatedSuggestionChip())
                        SuggestionChip(text = "Disabled", icon = icon("lightbulb"), enabled = false)
                    }
                }

                ShowroomSubheading("shape — any ShapeSchema")
                ShowroomDemoCard(title = "null keeps the chip's default; here a theme token, a cut corner and a rectangle") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        SuggestionChip(text = "default")
                        SuggestionChip(text = "theme large", shape = themeShape(themeShapeLarge()))
                        SuggestionChip(text = "cut 10", shape = cutCornerShape(all = 10))
                        SuggestionChip(text = "rectangle", shape = rectangleShape())
                    }
                }

                ShowroomSubheading("colors — chipColors(...)")
                ShowroomDemoCard(title = "Each color set replaces that one color of the variant's defaults") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        SuggestionChip(text = "container", colors = chipColors(containerColor = color(themeColorTertiary()), labelColor = color(themeColorOnTertiary())))
                        SuggestionChip(text = "label", colors = chipColors(labelColor = color(themeColorError())))
                    }
                }

                ShowroomSubheading("elevation — chipElevation(...)")
                ShowroomDemoCard(title = "Press and hold to see the states; a state left out keeps its default") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        SuggestionChip(text = "resting 6", elevation = chipElevation(elevation = elevation(6)), variant = elevatedSuggestionChip())
                        SuggestionChip(text = "pressed 12", elevation = chipElevation(pressedElevation = elevation(12)), variant = elevatedSuggestionChip())
                    }
                }

                ShowroomSubheading("border — borderStroke(color, thickness)")
                ShowroomDemoCard(title = "The chip's own border, drawn along its shape; on the elevated variant there is none by default") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        SuggestionChip(text = "replaces the outline", border = borderStroke(color(themeColorTertiary()), 3))
                        SuggestionChip(text = "elevated + border", border = borderStroke(color(themeColorTertiary()), 2), variant = elevatedSuggestionChip())
                    }
                }

                ShowroomSubheading("horizontalArrangement and contentPadding")
                ShowroomDemoCard(title = "The layout of icon and label, and the space inside the container (not style { padding })") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        SuggestionChip(text = "default")
                        SuggestionChip(text = "tight", contentPadding = paddingValues(horizontal = 4, vertical = 0))
                        SuggestionChip(text = "wide", contentPadding = paddingValues(horizontal = 32, vertical = 4))
                        SuggestionChip(text = "spaced", icon = icon("star"), horizontalArrangement = arrangeHorizontallySpacedBy(24))
                    }
                }

            
            }
        )
    }
}
