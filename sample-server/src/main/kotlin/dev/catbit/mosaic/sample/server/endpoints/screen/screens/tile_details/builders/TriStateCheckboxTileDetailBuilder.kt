package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.style.checkboxColors
import dev.catbit.mosaic.server.builder.style.toggleableIndeterminate
import dev.catbit.mosaic.server.builder.style.toggleableOff
import dev.catbit.mosaic.server.builder.style.toggleableOn
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Checkbox
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TriStateCheckbox

object TriStateCheckboxTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "TriStateCheckbox"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 checkbox that can be on, off or indeterminate, the state of a parent " +
                    "checkbox whose children are partly checked. A tap advances the state on the client (off or " +
                    "indeterminate becomes on, on becomes off) and fires OnCheck or OnUncheck, then OnCheckChanged.",
            code = """
                TriStateCheckbox(
                    id = "select_all",
                    state = toggleableIndeterminate(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onCheck(),
                            updates = { update(tileId = "child", updateData = inlineTileUpdateData("checked" to true)) }
                        )
                    }
                )
                """,
            related = listOf(
            tileRelation("Checkbox"),
            tileRelation("Switch"),
            tileRelation("RadioButton"),
            ),
            variations = {
                ShowroomSubheading("state")
                ShowroomDemoCard(title = "On, off and indeterminate") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(24), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            TriStateCheckbox(state = toggleableOn())
                            SimpleText(text = "On")
                        }
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            TriStateCheckbox(state = toggleableOff())
                            SimpleText(text = "Off")
                        }
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            TriStateCheckbox(state = toggleableIndeterminate())
                            SimpleText(text = "Indeterminate")
                        }
                    }
                }

                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "A parent over two children: the parent checks or clears both, a child makes it indeterminate") {
                    Column(arrangement = arrangeVerticallySpacedBy(4)) {
                        FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                            TriStateCheckbox(
                                id = "tri_demo_parent",
                                state = toggleableOff(),
                                events = {
                                    UpdateTiles(
                                        trigger = EventTriggers.onCheck(),
                                        updates = {
                                            update(tileId = "tri_demo_a", updateData = inlineTileUpdateData("checked" to true))
                                            update(tileId = "tri_demo_b", updateData = inlineTileUpdateData("checked" to true))
                                        }
                                    )
                                    UpdateTiles(
                                        trigger = EventTriggers.onUncheck(),
                                        updates = {
                                            update(tileId = "tri_demo_a", updateData = inlineTileUpdateData("checked" to false))
                                            update(tileId = "tri_demo_b", updateData = inlineTileUpdateData("checked" to false))
                                        }
                                    )
                                }
                            )
                            SimpleText(text = "Select all")
                        }
                        listOf("tri_demo_a" to "First", "tri_demo_b" to "Second").forEach { (id, label) ->
                            Row(
                                arrangement = arrangeHorizontallySpacedBy(8),
                                alignment = alignVerticallyToCenter(),
                                style = { padding(start = 24) }
                            ) {
                                Checkbox(
                                    id = id,
                                    checked = false,
                                    events = {
                                        UpdateTiles(
                                            trigger = EventTriggers.onCheckChanged(),
                                            updates = {
                                                update(tileId = "tri_demo_parent", updateData = inlineTileUpdateData("state" to "indeterminate"))
                                            }
                                        )
                                    }
                                )
                                SimpleText(text = label)
                            }
                        }
                    }
                }
                ShowroomNote(
                    "The parent starts off and goes to indeterminate whenever a child changes, even when the children end up " +
                        "all checked or all cleared: this demo only shows the three states. A backend that wants it to show " +
                        "on or off in those cases reads the children with EvaluateData and sets the state with UpdateTiles."
                )

                ShowroomSubheading("enabled")
                ShowroomDemoCard(title = "enabled = false ignores taps and fires nothing") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        TriStateCheckbox(state = toggleableIndeterminate(), enabled = false)
                        SimpleText(text = "Disabled")
                    }
                }

                ShowroomSubheading("colors")
                ShowroomNote("The same checkboxColors(...) that Checkbox uses; each color set replaces the matching default.")
                ShowroomDemoCard(title = "checkedBoxColor and checkmarkColor") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        TriStateCheckbox(
                            state = toggleableIndeterminate(),
                            colors = checkboxColors(checkedBoxColor = color(themeColorTertiary()))
                        )
                        SimpleText(text = "Tertiary box")
                    }
                }

            
            }
        )
    }
}
