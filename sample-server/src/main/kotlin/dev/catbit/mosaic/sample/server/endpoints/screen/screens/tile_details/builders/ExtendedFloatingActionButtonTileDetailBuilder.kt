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
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.ExtendedFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.defaultExtendedFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.largeExtendedFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.mediumExtendedFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.smallExtendedFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row

object ExtendedFloatingActionButtonTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "ExtendedFloatingActionButton"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 extended floating action button: a label with an optional icon that can collapse to the icon alone, in four sizes, with shape, colors and elevation overrides and an OnClick trigger."
            )

            ShowroomSectionTitle("text and icon")
            ShowroomDemoCard(title = "The default size with an icon before the label") {
                ExtendedFloatingActionButton(text = "Compose", icon = icon("edit"))
            }

            ShowroomSectionTitle("size")
            ShowroomNote("small, default, medium and large follow the Compose heights")
            ShowroomDemoCard(title = "Four sizes side by side") {
                Row(arrangement = arrangeHorizontallySpacedBy(12), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    ExtendedFloatingActionButton(text = "Small", size = smallExtendedFloatingActionButton())
                    ExtendedFloatingActionButton(text = "Default", size = defaultExtendedFloatingActionButton())
                    ExtendedFloatingActionButton(text = "Medium", size = mediumExtendedFloatingActionButton())
                    ExtendedFloatingActionButton(text = "Large", size = largeExtendedFloatingActionButton())
                }
            }

            ShowroomSectionTitle("expanded")
            ShowroomNote("expanded = false collapses the button to its icon; without an icon the label stays")
            ShowroomDemoCard(title = "Collapsed to the icon") {
                ExtendedFloatingActionButton(text = "Compose", icon = icon("edit"), expanded = false)
            }

            ShowroomSectionTitle("shape, containerColor, contentColor, elevation")
            ShowroomDemoCard(title = "Circle shape with tertiary colors") {
                ExtendedFloatingActionButton(
                    text = "Share",
                    icon = icon("share"),
                    shape = circleShape(),
                    containerColor = color(themeColorTertiaryContainer()),
                    contentColor = color(themeColorOnTertiaryContainer())
                )
            }

            ShowroomSectionTitle("Triggers")
            ShowroomNote("OnClick fires when the button is tapped.")
            ShowroomDemoCard(title = "OnClick shows a snackbar") {
                ExtendedFloatingActionButton(
                    text = "Save",
                    icon = icon("save"),
                    events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Saved") }
                )
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                ExtendedFloatingActionButton(text = "Compose", icon = icon("edit"))
                """
            )

            ShowroomRelated(
                names = listOf("FloatingActionButton", "Button", "FloatingActionButtonMenu"),
                destination = "tileDetails"
            )
        }
    }
}
