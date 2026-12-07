package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelated
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSectionTitle
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.Tooltip
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.tooltipPositionAbove
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.tooltipPositionBelow
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.tooltipPositionEnd
import dev.catbit.mosaic.server.builder.tile.builders.tooltip.tooltipPositionStart

object TooltipTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "Tooltip"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "Wraps an anchor tile and shows text on long-press/hover — the gesture is handled " +
                    "entirely by the client, with no server-side state. Unlike Menu/Popup, Tooltip has no " +
                    "server-controlled expanded — it's purely client-side. text, position, and appearance " +
                    "(shape, colors, elevations) are fixed in the schema. The only event is OnTooltipDismiss, " +
                    "fired when the user taps outside a shown tooltip."
            )

            ShowroomSectionTitle("Interactive demo")
            ShowroomDemoCard(title = "Long-press/hover each icon — 4 different positions") {
                Row(arrangement = arrangeHorizontallySpacedBy(16)) {
                    Tooltip(text = "Above", position = tooltipPositionAbove(), showCaret = true) {
                        IconButton(icon = icon("arrow_upward"))
                    }
                    Tooltip(text = "Below", position = tooltipPositionBelow(), showCaret = true) {
                        IconButton(icon = icon("arrow_downward"))
                    }
                    Tooltip(text = "Start", position = tooltipPositionStart(), showCaret = true) {
                        IconButton(icon = icon("arrow_back"))
                    }
                    Tooltip(text = "End", position = tooltipPositionEnd(), showCaret = true) {
                        IconButton(icon = icon("arrow_forward"))
                    }
                }
            }

            ShowroomSectionTitle("tonalElevation, shadowElevation")
            ShowroomDemoCard(title = "A tooltip raised with 6dp of tonal and 8dp of shadow elevation") {
                Tooltip(text = "Raised", tonalElevation = elevation(6), shadowElevation = elevation(8)) {
                    IconButton(icon = icon("layers"))
                }
            }

            ShowroomSectionTitle("enableUserInput, focusable, hasAction")
            ShowroomDemoCard(title = "enableUserInput = false: this tooltip never shows from a long press or hover; focusable and hasAction describe an actionable tooltip to assistive technology") {
                Row(arrangement = arrangeHorizontallySpacedBy(16)) {
                    Tooltip(text = "You will not see this", enableUserInput = false) {
                        IconButton(icon = icon("visibility_off"))
                    }
                    Tooltip(text = "Press and hold", focusable = true, hasAction = true) {
                        IconButton(icon = icon("accessibility"))
                    }
                }
            }

            ShowroomSectionTitle("OnTooltipDismiss")
            ShowroomDemoCard(title = "Show the tooltip, then tap outside it: the event fires and a snackbar confirms") {
                Tooltip(
                    text = "Tap outside me",
                    events = {
                        DisplaySnackbar(trigger = EventTriggers.onTooltipDismiss(), message = "Tooltip dismissed")
                    }
                ) {
                    IconButton(icon = icon("touch_app"))
                }
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                Tooltip(
                    text = "Start timer",
                    position = tooltipPositionBelow(),
                    showCaret = true
                ) {
                    IconButton(icon = icon("timer_play"), events = { RunCancellableEvents(trigger = EventTriggers.onClick(), cancellableEventId = "timer") })
                }
                """
            )

            ShowroomRelated(
                names = listOf("IconButton", "Popup", "Menu"),
                destination = "tileDetails"
            )
        }
    }
}
