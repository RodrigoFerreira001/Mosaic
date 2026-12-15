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
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Surface
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object SurfaceTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "Surface"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "The Material 3 surface: a container with a shape, a color, a content color, an " +
                    "elevation and a border. Unlike a Box with a background, it sets the color text and icons " +
                    "draw with, and it can be clickable, selectable or toggleable. Use a Card for the card look.",
            code = """
                Surface(
                    shape = roundedCornerShape(12),
                    color = color(themeColorPrimary()),
                    shadowElevation = elevation(4),
                    events = { SendNetworkRequest(trigger = EventTriggers.onClick(), url = "/buy") }
                ) {
                    SimpleText(text = "Buy now")
                }
                """,
            related = listOf(
            tileRelation("Card"),
            tileRelation("Box"),
            ),
            variations = {
                ShowroomSubheading("shape, color and border")
                ShowroomDemoCard(title = "A rounded, colored surface with its own border") {
                    Surface(
                        shape = roundedCornerShape(16),
                        color = color(themeColorTertiaryContainer()),
                        border = borderStroke(color(themeColorPrimary()), 2),
                        style = { padding(16) }
                    ) {
                        SimpleText(text = "Shape, color and border", style = { padding(horizontal = 16, vertical = 8) })
                    }
                }

                ShowroomSubheading("contentColor")
                ShowroomDemoCard(title = "Text with no color of its own follows contentColor") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(12), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Surface(
                            shape = roundedCornerShape(12),
                            color = color(themeColorTertiaryContainer()),
                            style = { padding(16) }
                        ) {
                            SimpleText(text = "contentColor left out", style = { padding(horizontal = 16, vertical = 8) })
                        }
                        Surface(
                            shape = roundedCornerShape(12),
                            color = color(themeColorTertiaryContainer()),
                            contentColor = color(themeColorPrimary()),
                            style = { padding(16) }
                        ) {
                            SimpleText(text = "contentColor = primary", style = { padding(horizontal = 16, vertical = 8) })
                        }
                    }
                }

                ShowroomSubheading("tonalElevation and shadowElevation")
                ShowroomDemoCard(title = "A tonal overlay tints the color, a shadow lifts the surface") {
                    Row(arrangement = arrangeHorizontallySpacedBy(16), style = { padding(8) }) {
                        Surface(shape = roundedCornerShape(12), tonalElevation = elevation(8)) {
                            SimpleText(text = "tonalElevation = 8", style = { padding(horizontal = 16, vertical = 8) })
                        }
                        Surface(shape = roundedCornerShape(12), shadowElevation = elevation(8)) {
                            SimpleText(text = "shadowElevation = 8", style = { padding(horizontal = 16, vertical = 8) })
                        }
                    }
                }

                ShowroomSubheading("Clickable")
                ShowroomDemoCard(title = "An OnClick event makes the surface clickable") {
                    Surface(
                        shape = roundedCornerShape(12),
                        color = color(themeColorTertiaryContainer()),
                        style = { padding(16) },
                        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Surface tapped") }
                    ) {
                        SimpleText(text = "Tap me", style = { padding(horizontal = 16, vertical = 8) })
                    }
                }

                ShowroomSubheading("selected")
                ShowroomDemoCard(title = "Selectable: the selection is state, flipped here by an UpdateTiles") {
                    Surface(
                        id = "surface_selectable_demo",
                        shape = roundedCornerShape(12),
                        selected = false,
                        style = { padding(16) },
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = { update(tileId = "surface_selectable_demo", updateData = inlineTileUpdateData("selected" to true)) }
                            )
                        }
                    ) {
                        SimpleText(text = "Tap to select (reaches accessibility, no visual change)", style = { padding(horizontal = 16, vertical = 8) })
                    }
                }

                ShowroomSubheading("checked")
                ShowroomDemoCard(title = "Toggleable: it flips itself and fires OnCheck, OnUncheck and OnCheckChanged") {
                    Surface(
                        shape = roundedCornerShape(12),
                        color = color(themeColorTertiaryContainer()),
                        checked = false,
                        style = { padding(16) },
                        events = {
                            DisplaySnackbar(trigger = EventTriggers.onCheck(), message = "Checked")
                            DisplaySnackbar(trigger = EventTriggers.onUncheck(), message = "Unchecked")
                        }
                    ) {
                        SimpleText(text = "Tap to toggle", style = { padding(horizontal = 16, vertical = 8) })
                    }
                }

                ShowroomSubheading("enabled")
                ShowroomDemoCard(title = "enabled = false turns the reaction off") {
                    Surface(
                        shape = roundedCornerShape(12),
                        enabled = false,
                        style = { padding(16) },
                        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Never shown") }
                    ) {
                        SimpleText(text = "Disabled", style = { padding(horizontal = 16, vertical = 8) })
                    }
                }

                ShowroomNote(
                    "The mode comes from what the tile declares: an OnClick event makes it clickable, selected makes " +
                        "it selectable and checked makes it toggleable, and checked wins over selected. Unlike the " +
                        "Compose Surface, children keep their own size and use align like in a Box."
                )

            
            }
        )
    }
}
