package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelated
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSectionTitle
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
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 (expressive, experimental) toggle button with a label and/or icon. A tap flips the checked state on the client and fires OnCheck, OnUncheck and OnCheckChanged."
            )

            ShowroomSectionTitle("text, icon, checked")
            ShowroomDemoCard(title = "Text with an icon") {
                ToggleButton(checked = false, text = "Favorite", icon = icon("favorite", size = null))
            }

            ShowroomSectionTitle("buttonType")
            ShowroomDemoCard(title = "default, elevated, tonal and outlined") {
                Row(arrangement = arrangeHorizontallySpacedBy(12), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    ToggleButton(checked = true, text = "Default")
                    ToggleButton(checked = true, text = "Elevated", buttonType = elevatedToggleButton())
                    ToggleButton(checked = true, text = "Tonal", buttonType = tonalToggleButton())
                    ToggleButton(checked = true, text = "Outlined", buttonType = outlinedToggleButton())
                }
            }

            ShowroomSectionTitle("colors")
            ShowroomDemoCard(title = "Tertiary checked colors") {
                ToggleButton(
                    checked = true,
                    text = "Colored",
                    colors = toggleButtonColors(checkedContainerColor = color(themeColorTertiary()), checkedContentColor = color(themeColorOnTertiary()))
                )
            }

            ShowroomSectionTitle("enabled")
            ShowroomDemoCard(title = "Disabled") {
                ToggleButton(checked = false, text = "Disabled", enabled = false)
            }

            ShowroomSectionTitle("Triggers")
            ShowroomNote("OnCheckChanged carries the new state.")
            ShowroomDemoCard(title = "OnCheckChanged shows a snackbar") {
                ToggleButton(
                    checked = false,
                    text = "Notify",
                    events = { DisplaySnackbar(trigger = EventTriggers.onCheckChanged(), message = "Toggled") }
                )
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                ToggleButton(checked = false, text = "Favorite", icon = icon("favorite", size = null))
                """
            )

            ShowroomRelated(
                names = listOf("IconToggleButton", "Button", "ButtonGroup"),
                destination = "tileDetails"
            )
        }
    }
}
