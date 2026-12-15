package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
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
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.style.toggleButtonColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.elevatedToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.tonalToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row

object ToggleButtonTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "ToggleButton"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 (expressive, experimental) toggle button with a label and/or icon. A tap flips the checked state on the client and fires OnCheck, OnUncheck and OnCheckChanged.",
            code = """
                ToggleButton(checked = false, text = "Favorite", icon = icon("favorite", size = null))
                """,
            related = listOf(
            tileRelation("IconToggleButton"),
            tileRelation("Button"),
            tileRelation("ButtonGroup"),
            ),
            variations = {
                ShowroomSubheading("text, icon, checked")
                ShowroomDemoCard(title = "Text with an icon") {
                    ToggleButton(checked = false, text = "Favorite", icon = icon("favorite", size = null))
                }

                ShowroomSubheading("buttonType")
                ShowroomDemoCard(title = "default, elevated, tonal and outlined") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                        ToggleButton(checked = true, text = "Default")
                        ToggleButton(checked = true, text = "Elevated", buttonType = elevatedToggleButton())
                        ToggleButton(checked = true, text = "Tonal", buttonType = tonalToggleButton())
                        ToggleButton(checked = true, text = "Outlined", buttonType = outlinedToggleButton())
                    }
                }

                ShowroomSubheading("colors")
                ShowroomDemoCard(title = "Tertiary checked colors") {
                    ToggleButton(
                        checked = true,
                        text = "Colored",
                        colors = toggleButtonColors(checkedContainerColor = color(themeColorTertiary()), checkedContentColor = color(themeColorOnTertiary()))
                    )
                }

                ShowroomSubheading("enabled")
                ShowroomDemoCard(title = "Disabled") {
                    ToggleButton(checked = false, text = "Disabled", enabled = false)
                }

                ShowroomSubheading("Triggers")
                ShowroomNote("OnCheckChanged carries the new state.")
                ShowroomDemoCard(title = "OnCheckChanged shows a snackbar") {
                    ToggleButton(
                        checked = false,
                        text = "Notify",
                        events = { DisplaySnackbar(trigger = EventTriggers.onCheckChanged(), message = "Toggled") }
                    )
                }

            
            }
        )
    }
}
