package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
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

object SegmentedListItemTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "SegmentedListItem"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A list row of a visually segmented group: the same slots as ListItem, a required " +
                    "shapes that gives each row its own corners, and the segmented colors by default. Stack the " +
                    "rows in a Column spaced by the Material 3 segment gap. Experimental in Material 3.",
            code = """
                Column(arrangement = arrangeVerticallySpacedBy(2)) {
                    SegmentedListItem(shapes = listItemShapes(shape = roundedCornerShape(12))) { SimpleText(text = "Wi-Fi") }
                    SegmentedListItem(shapes = listItemShapes(shape = roundedCornerShape(12))) { SimpleText(text = "Bluetooth") }
                }
                """,
            related = listOf(
            tileRelation("ListItem"),
            tileRelation("Surface"),
            ),
            variations = {
                ShowroomSubheading("shapes")
                ShowroomDemoCard(title = "A segmented group: rounded outer corners, small inner ones") {
                    Column(arrangement = arrangeVerticallySpacedBy(2)) {
                        SegmentedListItem(
                            shapes = listItemShapes(shape = roundedCornerShape(topStart = 20, topEnd = 20, bottomEnd = 4, bottomStart = 4)),
                            events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Wi-Fi") }
                        ) { SimpleText(text = "Wi-Fi") }
                        SegmentedListItem(
                            shapes = listItemShapes(shape = roundedCornerShape(4)),
                            events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Bluetooth") }
                        ) { SimpleText(text = "Bluetooth") }
                        SegmentedListItem(
                            shapes = listItemShapes(shape = roundedCornerShape(topStart = 4, topEnd = 4, bottomEnd = 20, bottomStart = 20)),
                            events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Airplane mode") }
                        ) { SimpleText(text = "Airplane mode") }
                    }
                }

                ShowroomSubheading("overline, supporting, leading and trailing")
                ShowroomDemoCard(title = "The same slots as ListItem") {
                    SegmentedListItem(
                        shapes = listItemShapes(shape = roundedCornerShape(16)),
                        overline = { SimpleText(text = "NETWORK") },
                        supporting = { SimpleText(text = "Connected") },
                        leading = { Icon(icon = icon("wifi")) },
                        trailing = { SimpleText(text = "5 GHz") }
                    ) { SimpleText(text = "Home Wi-Fi") }
                }

                ShowroomSubheading("colors")
                ShowroomDemoCard(title = "colors replaces the segmented defaults color by color") {
                    SegmentedListItem(
                        shapes = listItemShapes(shape = roundedCornerShape(16)),
                        colors = listItemColors(
                            containerColor = color(themeColorPrimaryContainer()),
                            contentColor = color(themeColorOnPrimaryContainer())
                        )
                    ) { SimpleText(text = "Colored segment") }
                }

                ShowroomSubheading("selected")
                ShowroomDemoCard(title = "selected uses the selectedShape and the selected colors") {
                    SegmentedListItem(
                        selected = true,
                        shapes = listItemShapes(shape = roundedCornerShape(8), selectedShape = roundedCornerShape(24)),
                        colors = listItemColors(selectedContainerColor = color(themeColorSecondaryContainer()))
                    ) { SimpleText(text = "Selected segment") }
                }

                ShowroomSubheading("checked")
                ShowroomDemoCard(title = "checked makes the row toggleable and fires OnCheck, OnUncheck and OnCheckChanged") {
                    SegmentedListItem(
                        checked = false,
                        shapes = listItemShapes(shape = roundedCornerShape(16)),
                        events = {
                            DisplaySnackbar(trigger = EventTriggers.onCheck(), message = "Checked")
                            DisplaySnackbar(trigger = EventTriggers.onUncheck(), message = "Unchecked")
                        }
                    ) { SimpleText(text = "Tap to toggle") }
                }

                ShowroomSubheading("enabled")
                ShowroomDemoCard(title = "enabled = false stops the row from reacting") {
                    SegmentedListItem(
                        enabled = false,
                        shapes = listItemShapes(shape = roundedCornerShape(16)),
                        events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Never shown") }
                    ) { SimpleText(text = "Disabled segment") }
                }

                ShowroomSubheading("elevation, verticalAlignment, contentPadding and onLongClickLabel")
                ShowroomDemoCard(title = "The remaining interactive parameters work as on ListItem") {
                    SegmentedListItem(
                        shapes = listItemShapes(shape = roundedCornerShape(16)),
                        elevation = listItemElevation(elevation = elevation(4), draggedElevation = elevation(8)),
                        verticalAlignment = alignVerticallyToTop(),
                        contentPadding = paddingValues(horizontal = 24, vertical = 8),
                        onLongClickLabel = "Show more",
                        events = { DisplaySnackbar(trigger = EventTriggers.onLongPress(), message = "Long-pressed") },
                        supporting = { SimpleText(text = "Long-press me") }
                    ) { SimpleText(text = "Raised, padded segment") }
                }

                ShowroomNote(
                    "A SegmentedListItem is selectable with selected, toggleable with checked (which wins over selected) " +
                        "and clickable otherwise. A row that declares no event is a clickable one whose click does " +
                        "nothing, because the Compose overloads need a click. It has no tonalElevation or shadowElevation."
                )

            
            }
        )
    }
}
