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
import dev.catbit.mosaic.server.builder.style.switchColors
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Switch
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object SwitchTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "Switch"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 switch whose on/off state is fully server-controlled — same trigger " +
                    "semantics as Checkbox. Use it for on/off settings — notification preferences, user-visible " +
                    "feature flags. Like Checkbox, it's a fully controlled component: the server must confirm " +
                    "the change via UpdateTiles.",
            code = """
                Switch(
                    id = "notificationsSwitch",
                    checked = user.notificationsEnabled,
                    events = {
                        UpdateData(
                            trigger = EventTriggers.onCheck(),
                            updates = {
                                update(dataSource = screenPlainData(), updateData = inlineUpdateData("notifications_enabled" to true))
                            }
                        )
                        UpdateData(
                            trigger = EventTriggers.onUncheck(),
                            updates = {
                                update(dataSource = screenPlainData(), updateData = inlineUpdateData("notifications_enabled" to false))
                            }
                        )
                    }
                )
                """,
            related = listOf(
            tileRelation("Checkbox"),
            tileRelation("RadioButton"),
            tileRelation("FilterChip"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Toggle it and watch the status change live") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        Switch(
                            id = "switch_demo_toggle",
                            checked = false,
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onCheck(),
                                    updates = {
                                        update(tileId = "switch_demo_toggle", updateData = inlineTileUpdateData("checked" to true))
                                        update(tileId = "switch_demo_status", updateData = inlineTileUpdateData("text" to "Notifications: on"))
                                    }
                                )
                                UpdateTiles(
                                    trigger = EventTriggers.onUncheck(),
                                    updates = {
                                        update(tileId = "switch_demo_toggle", updateData = inlineTileUpdateData("checked" to false))
                                        update(tileId = "switch_demo_status", updateData = inlineTileUpdateData("text" to "Notifications: off"))
                                    }
                                )
                            }
                        )
                        SimpleText(id = "switch_demo_status", text = "Notifications: off")
                    }
                }

                ShowroomSubheading("enabled = false")
                ShowroomDemoCard(title = "On and off, both disabled") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(24), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            Switch(checked = true, enabled = false)
                            SimpleText(text = "On, disabled")
                        }
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            Switch(checked = false, enabled = false)
                            SimpleText(text = "Off, disabled")
                        }
                    }
                }

                ShowroomSubheading("colors")
                ShowroomNote("Each color set replaces the matching color of the default colors; every color left out keeps the Material 3 default.")
                ShowroomDemoCard(title = "checkedTrackColor, checkedThumbColor and uncheckedTrackColor") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(24), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            Switch(
                                checked = true,
                                colors = switchColors(
                                    checkedTrackColor = color(themeColorTertiary()),
                                    checkedThumbColor = color(themeColorOnTertiary())
                                )
                            )
                            SimpleText(text = "Tertiary track")
                        }
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            Switch(
                                checked = false,
                                colors = switchColors(uncheckedTrackColor = color(themeColorError()))
                            )
                            SimpleText(text = "Error track when off")
                        }
                    }
                }

                ShowroomSubheading("thumbIcon")
                ShowroomNote("An icon drawn inside the thumb in both states. Its color comes from colors (checkedIconColor, uncheckedIconColor).")
                ShowroomDemoCard(title = "A check icon in the thumb, with and without icon colors") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(24), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            Switch(checked = true, thumbIcon = icon("check", size = 16))
                            SimpleText(text = "Default icon color")
                        }
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            Switch(
                                checked = true,
                                thumbIcon = icon("check", size = 16),
                                colors = switchColors(checkedIconColor = color(themeColorError()))
                            )
                            SimpleText(text = "checkedIconColor")
                        }
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            Switch(checked = false, thumbIcon = icon("close", size = 16))
                            SimpleText(text = "Unchecked")
                        }
                    }
                }

            
            }
        )
    }
}
