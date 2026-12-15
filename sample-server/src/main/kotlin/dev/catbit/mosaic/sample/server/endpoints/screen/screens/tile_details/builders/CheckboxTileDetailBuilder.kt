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
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.style.checkboxColors
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Checkbox
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object CheckboxTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "Checkbox"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 checkbox whose checked/unchecked state is fully controlled by the " +
                    "server. It's a 100% controlled component: the visual always reverts to the checked value " +
                    "the server last sent. A click fires OnCheck or OnUncheck — it's up to the server to " +
                    "respond with UpdateTiles confirming (or denying) the change.",
            code = """
                Checkbox(
                    id = "termsCheckbox",
                    checked = false,
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onCheck(),
                            updates = {
                                update(tileId = "termsCheckbox", updateData = inlineTileUpdateData("checked" to true))
                                update(tileId = "submitButton", updateData = inlineTileUpdateData("enabled" to true))
                            }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onUncheck(),
                            updates = {
                                update(tileId = "termsCheckbox", updateData = inlineTileUpdateData("checked" to false))
                                update(tileId = "submitButton", updateData = inlineTileUpdateData("enabled" to false))
                            }
                        )
                    }
                )
                """,
            related = listOf(
            tileRelation("Switch"),
            tileRelation("RadioButton"),
            tileRelation("FilterChip"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Accepting the terms unlocks the button — just like a real form") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        Checkbox(
                            id = "checkbox_demo_terms",
                            checked = false,
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onCheck(),
                                    updates = {
                                        update(tileId = "checkbox_demo_terms", updateData = inlineTileUpdateData("checked" to true))
                                        update(tileId = "checkbox_demo_submit", updateData = inlineTileUpdateData("enabled" to true))
                                    }
                                )
                                UpdateTiles(
                                    trigger = EventTriggers.onUncheck(),
                                    updates = {
                                        update(tileId = "checkbox_demo_terms", updateData = inlineTileUpdateData("checked" to false))
                                        update(tileId = "checkbox_demo_submit", updateData = inlineTileUpdateData("enabled" to false))
                                    }
                                )
                            }
                        )
                        SimpleText(text = "I accept the terms of use")
                    }
                    Button(
                        id = "checkbox_demo_submit",
                        text = "Submit",
                        enabled = false
                    )
                }

                ShowroomSubheading("enabled = false")
                ShowroomDemoCard(title = "Checked and unchecked, both disabled") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(24), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            Checkbox(checked = true, enabled = false)
                            SimpleText(text = "Checked, disabled")
                        }
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            Checkbox(checked = false, enabled = false)
                            SimpleText(text = "Unchecked, disabled")
                        }
                    }
                }

                ShowroomSubheading("colors")
                ShowroomNote("Each color set replaces the matching color of the default colors; every color left out keeps the Material 3 default.")
                ShowroomDemoCard(title = "checkedBoxColor and checkedCheckmarkColor, a custom border, and disabled colors") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(24), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            Checkbox(
                                checked = true,
                                colors = checkboxColors(
                                    checkedBoxColor = color(themeColorTertiary()),
                                    checkedCheckmarkColor = color(themeColorOnTertiary())
                                )
                            )
                            SimpleText(text = "Tertiary")
                        }
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            Checkbox(
                                checked = false,
                                colors = checkboxColors(uncheckedBorderColor = color(themeColorError()))
                            )
                            SimpleText(text = "Error border when unchecked")
                        }
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            Checkbox(
                                checked = true,
                                enabled = false,
                                colors = checkboxColors(disabledCheckedBoxColor = color(themeColorError()))
                            )
                            SimpleText(text = "Disabled colors")
                        }
                    }
                }

            
            }
        )
    }
}
