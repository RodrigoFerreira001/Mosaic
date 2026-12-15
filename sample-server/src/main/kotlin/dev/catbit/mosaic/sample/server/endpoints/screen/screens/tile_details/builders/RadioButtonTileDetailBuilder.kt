package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.style.radioButtonColors
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.inputs.RadioButton
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

private val frequencies = listOf("daily" to "Daily", "weekly" to "Weekly", "monthly" to "Monthly")

object RadioButtonTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "RadioButton"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 radio button — tiles sharing the same groupId form a single-" +
                    "selection group. On tap, the client fires OnSelect with the tapped tile's id and groupId, " +
                    "but the server still decides who ends up selected: you need an UpdateTiles that manually " +
                    "deselects the other members of the group.",
            code = """
                listOf("daily", "weekly", "monthly").forEachIndexed { i, freq ->
                    RadioButton(
                        id = "freq_${'$'}freq",
                        groupId = "frequency_group",
                        selected = i == 0,
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onSelect(),
                                updates = {
                                    listOf("daily", "weekly", "monthly").forEach { f ->
                                        update(
                                            tileId = "freq_${'$'}f",
                                            updateData = inlineTileUpdateData("selected" to (f == freq))
                                        )
                                    }
                                }
                            )
                        }
                    )
                }
                """,
            related = listOf(
            tileRelation("Checkbox"),
            tileRelation("DropdownList"),
            tileRelation("Switch"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Pick a frequency — the other two get deselected") {
                    frequencies.forEach { (id, label) ->
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            RadioButton(
                                id = "radio_demo_$id",
                                groupId = "radio_demo_group",
                                selected = id == "daily",
                                events = {
                                    UpdateTiles(
                                        trigger = EventTriggers.onSelect(),
                                        updates = {
                                            frequencies.forEach { (otherId, _) ->
                                                update(
                                                    tileId = "radio_demo_$otherId",
                                                    updateData = inlineTileUpdateData("selected" to (otherId == id))
                                                )
                                            }
                                            update(
                                                tileId = "radio_demo_selected_label",
                                                updateData = inlineTileUpdateData("text" to "Selected: $label")
                                            )
                                        }
                                    )
                                }
                            )
                            SimpleText(text = label)
                        }
                    }
                    SimpleText(id = "radio_demo_selected_label", text = "Selected: Daily")
                }

                ShowroomSubheading("A second, independent group + enabled = false")
                ShowroomDemoCard(title = "Different groupId — selecting here doesn't touch the group above") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        RadioButton(id = "radio_group_b_a", groupId = "radio_demo_group_b", selected = true)
                        SimpleText(text = "Option A")
                        RadioButton(id = "radio_group_b_b", groupId = "radio_demo_group_b", selected = false)
                        SimpleText(text = "Option B")
                        RadioButton(id = "radio_group_b_disabled", groupId = "radio_demo_group_b", selected = false, enabled = false)
                        SimpleText(text = "Disabled")
                    }
                }

                ShowroomSubheading("colors")
                ShowroomNote("Each color set replaces the matching color of the default colors; every color left out keeps the Material 3 default.")
                ShowroomDemoCard(title = "selectedColor, unselectedColor and disabledSelectedColor") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        RadioButton(
                            id = "radio_colors_selected",
                            groupId = "radio_demo_group_colors",
                            selected = true,
                            colors = radioButtonColors(selectedColor = color(themeColorTertiary()))
                        )
                        SimpleText(text = "Tertiary selected")
                        RadioButton(
                            id = "radio_colors_unselected",
                            groupId = "radio_demo_group_colors",
                            selected = false,
                            colors = radioButtonColors(unselectedColor = color(themeColorError()))
                        )
                        SimpleText(text = "Error unselected")
                        RadioButton(
                            id = "radio_colors_disabled",
                            groupId = "radio_demo_group_colors_disabled",
                            selected = true,
                            enabled = false,
                            colors = radioButtonColors(disabledSelectedColor = color(themeColorError()))
                        )
                        SimpleText(text = "Disabled colors")
                    }
                }

            
            }
        )
    }
}
