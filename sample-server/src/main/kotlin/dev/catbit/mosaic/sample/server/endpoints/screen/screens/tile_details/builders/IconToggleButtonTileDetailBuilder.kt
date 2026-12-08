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
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.iconToggleButtonColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledIconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalIconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedIconToggleButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row

object IconToggleButtonTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "IconToggleButton"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 icon toggle button. A tap flips the checked state on the client with no round trip and fires OnCheck, OnUncheck and OnCheckChanged; the variant, colors, shape and border are all optional."
            )

            ShowroomSectionTitle("icon, checked")
            ShowroomNote("checked decides the state shown; a tap flips it on the client")
            ShowroomDemoCard(title = "A bookmark that toggles") {
                IconToggleButton(icon = icon("bookmark_border"), checked = false, checkedIcon = icon("bookmark"))
            }

            ShowroomSectionTitle("buttonType")
            ShowroomDemoCard(title = "default, filled, tonal and outlined") {
                Row(arrangement = arrangeHorizontallySpacedBy(12), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    IconToggleButton(icon = icon("favorite"), checked = true)
                    IconToggleButton(icon = icon("favorite"), checked = true, buttonType = filledIconToggleButton())
                    IconToggleButton(icon = icon("favorite"), checked = true, buttonType = filledTonalIconToggleButton())
                    IconToggleButton(icon = icon("favorite"), checked = true, buttonType = outlinedIconToggleButton())
                }
            }

            ShowroomSectionTitle("colors, shape, border")
            ShowroomDemoCard(title = "Tertiary checked color with a circle shape") {
                IconToggleButton(
                    icon = icon("star"),
                    checked = true,
                    buttonType = filledIconToggleButton(),
                    colors = iconToggleButtonColors(checkedContainerColor = color(themeColorTertiary())),
                    shape = circleShape()
                )
            }

            ShowroomSectionTitle("enabled")
            ShowroomNote("enabled = false ignores touch and fires nothing")
            ShowroomDemoCard(title = "Disabled") {
                IconToggleButton(icon = icon("lock"), checked = false, enabled = false)
            }

            ShowroomSectionTitle("Triggers")
            ShowroomNote("OnCheck and OnUncheck fire on the flip, OnCheckChanged on both with the new state.")
            ShowroomDemoCard(title = "OnCheckChanged shows a snackbar") {
                IconToggleButton(
                    icon = icon("notifications"),
                    checked = false,
                    events = { DisplaySnackbar(trigger = EventTriggers.onCheckChanged(), message = "State changed") }
                )
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                IconToggleButton(icon = icon("bookmark_border"), checked = false, checkedIcon = icon("bookmark"))
                """
            )

            ShowroomRelated(
                names = listOf("IconButton", "ToggleButton", "Switch"),
                destination = "tileDetails"
            )
        }
    }
}
