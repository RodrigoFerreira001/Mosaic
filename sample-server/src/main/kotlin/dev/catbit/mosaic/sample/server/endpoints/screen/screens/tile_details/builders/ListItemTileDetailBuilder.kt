package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToTop
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.listItemColors
import dev.catbit.mosaic.server.builder.style.listItemElevation
import dev.catbit.mosaic.server.builder.style.listItemShapes
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Switch
import dev.catbit.mosaic.server.builder.tile.builders.list.ListItem
import dev.catbit.mosaic.server.builder.tile.builders.list.SegmentedListItem
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object ListItemTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "ListItem"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "The Material 3 list row: a headline with optional overline, supporting, leading and " +
                    "trailing parts, each of them a tile. With no event it is the stable ListItem; a click or " +
                    "long-press event, selected or checked turn it into the interactive form, which is " +
                    "experimental in Material 3.",
            code = """
                ListItem(
                    events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Opened") },
                    overline = { SimpleText(text = "ORDER #1234") },
                    supporting = { SimpleText(text = "Delivered on Tuesday") },
                    leading = { Icon(icon = icon("package_2")) },
                    trailing = { SimpleText(text = "$24.90") }
                ) {
                    SimpleText(text = "Headphones")
                }
                """,
            related = listOf(
            tileRelation("SegmentedListItem"),
            tileRelation("Surface"),
            ),
            variations = {
                ShowroomSubheading("headline")
                ShowroomDemoCard(title = "Only the required headline: a single-line row") {
                    ListItem { SimpleText(text = "Headline only") }
                }

                ShowroomSubheading("overline, supporting, leading and trailing")
                ShowroomDemoCard(title = "Every slot is a tile and a slot left out takes no space") {
                    Column(arrangement = arrangeVerticallySpacedBy(8)) {
                        ListItem(
                            overline = { SimpleText(text = "OVERLINE") },
                            supporting = { SimpleText(text = "Supporting text under the headline") },
                            leading = { Icon(icon = icon("person")) },
                            trailing = { SimpleText(text = "meta") }
                        ) { SimpleText(text = "Every slot") }
                        ListItem(leading = { Icon(icon = icon("person")) }) { SimpleText(text = "Leading only") }
                        ListItem(trailing = { Switch(checked = true) }) { SimpleText(text = "A switch in the trailing slot") }
                    }
                }

                ShowroomSubheading("colors")
                ShowroomDemoCard(title = "listItemColors(...) sets any of the 24 colors; the rest keep the default") {
                    ListItem(
                        colors = listItemColors(
                            containerColor = color(themeColorPrimaryContainer()),
                            contentColor = color(themeColorOnPrimaryContainer()),
                            supportingContentColor = color(themeColorOnPrimaryContainer())
                        ),
                        supporting = { SimpleText(text = "Supporting content color") }
                    ) { SimpleText(text = "Colored row") }
                }

                ShowroomSubheading("tonalElevation and shadowElevation")
                ShowroomDemoCard(title = "The stable form tints with tonalElevation and lifts with shadowElevation") {
                    Column(arrangement = arrangeVerticallySpacedBy(12), style = { padding(8) }) {
                        ListItem(tonalElevation = elevation(8)) { SimpleText(text = "tonalElevation = 8") }
                        ListItem(shadowElevation = elevation(8)) { SimpleText(text = "shadowElevation = 8") }
                    }
                }

                ShowroomSubheading("Clickable and onLongClickLabel")
                ShowroomDemoCard(title = "An OnClick or OnLongPress event makes the row interactive") {
                    ListItem(
                        onLongClickLabel = "Show more",
                        events = {
                            DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Row tapped")
                            DisplaySnackbar(trigger = EventTriggers.onLongPress(), message = "Row long-pressed")
                        },
                        supporting = { SimpleText(text = "Tap or long-press me") }
                    ) { SimpleText(text = "Clickable row") }
                }

                ShowroomSubheading("selected")
                ShowroomDemoCard(title = "A selectable row; its selected colors come from colors") {
                    ListItem(
                        selected = true,
                        colors = listItemColors(selectedContainerColor = color(themeColorSecondaryContainer())),
                        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Selected row tapped") }
                    ) { SimpleText(text = "Selected row") }
                }

                ShowroomSubheading("checked")
                ShowroomDemoCard(title = "A toggleable row flips itself and fires OnCheck, OnUncheck and OnCheckChanged") {
                    ListItem(
                        checked = false,
                        events = {
                            DisplaySnackbar(trigger = EventTriggers.onCheck(), message = "Checked")
                            DisplaySnackbar(trigger = EventTriggers.onUncheck(), message = "Unchecked")
                        }
                    ) { SimpleText(text = "Tap to toggle") }
                }

                ShowroomDemoCard(title = "The row flips before it fires, so an OnCheck event can refuse the check") {
                    ListItem(
                        id = "list_item_refused",
                        checked = false,
                        supporting = { SimpleText(id = "list_item_refused_line", text = "Tap me: the plan has no seat left") },
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onCheck(),
                                updates = {
                                    update("list_item_refused", inlineTileUpdateData("checked" to false))
                                    update("list_item_refused_line", inlineTileUpdateData("text" to "Refused: the plan has no seat left"))
                                }
                            )
                        }
                    ) { SimpleText(text = "Add a member") }
                }

                ShowroomSubheading("enabled")
                ShowroomDemoCard(title = "enabled = false stops the row from reacting and applies the disabled colors") {
                    ListItem(
                        enabled = false,
                        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Never shown") }
                    ) { SimpleText(text = "Disabled row") }
                }

                ShowroomSubheading("shapes")
                ShowroomDemoCard(title = "listItemShapes(...) shapes the row at rest, selected, pressed, focused, hovered and dragged") {
                    Column(arrangement = arrangeVerticallySpacedBy(8)) {
                        ListItem(
                            shapes = listItemShapes(shape = circleShape()),
                            colors = listItemColors(containerColor = color(themeColorPrimaryContainer())),
                            events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Pill row") }
                        ) { SimpleText(text = "Pill shape") }
                        ListItem(
                            selected = true,
                            shapes = listItemShapes(selectedShape = roundedCornerShape(4)),
                            colors = listItemColors(selectedContainerColor = color(themeColorSecondaryContainer()))
                        ) { SimpleText(text = "selectedShape = 4dp corners while selected") }
                    }
                }

                ShowroomSubheading("elevation")
                ShowroomDemoCard(title = "listItemElevation(...) sets the elevation at rest and while dragged (interactive forms)") {
                    ListItem(
                        elevation = listItemElevation(elevation = elevation(6), draggedElevation = elevation(12)),
                        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Raised row") }
                    ) { SimpleText(text = "Raised row") }
                }

                ShowroomSubheading("verticalAlignment")
                ShowroomDemoCard(title = "A tall row aligned to the top of its slots") {
                    ListItem(
                        verticalAlignment = alignVerticallyToTop(),
                        leading = { Icon(icon = icon("person")) },
                        supporting = { SimpleText(text = "A longer supporting text that makes the row taller than the leading icon") },
                        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Top aligned") }
                    ) { SimpleText(text = "Top aligned") }
                }

                ShowroomSubheading("contentPadding")
                ShowroomDemoCard(title = "paddingValues(...) replaces the padding inside the row") {
                    ListItem(
                        contentPadding = paddingValues(horizontal = 32, vertical = 4),
                        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Padded row") }
                    ) { SimpleText(text = "Wide horizontal padding") }
                }

                ShowroomNote(
                    "The form comes from what the tile declares: no event and no state is the stable ListItem, which " +
                        "ignores enabled, shapes, elevation, verticalAlignment, contentPadding and onLongClickLabel; " +
                        "the interactive forms ignore tonalElevation and shadowElevation. Adding a click event to a " +
                        "row changes its form, so its paddings and shape change too."
                )

            
            }
        )
    }
}
