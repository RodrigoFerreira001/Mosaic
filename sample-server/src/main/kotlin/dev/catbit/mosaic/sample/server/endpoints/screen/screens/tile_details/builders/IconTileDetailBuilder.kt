package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.tile.builders.badges.Badge
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.icon.outlinedIcon
import dev.catbit.mosaic.server.builder.icon.roundedIcon
import dev.catbit.mosaic.server.builder.icon.sharpIcon
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyLabelMedium

object IconTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "Icon"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "Renders a single Material Symbols icon using Mosaic's Icon composable, " +
                    "resolved from an IconSchema. By default it does not respond to touch: declare an OnClick or " +
                    "OnLongPress event to make it tappable, and set a contentDescription so a screen reader can name it. " +
                    "Use Icon for decorative or " +
                    "informative elements that don't respond to touch — a status indicator, a marker next to " +
                    "text, an icon inside a Row. For clickable icons, use IconButton or wrap the icon in a " +
                    "Button. The IconSchema is built with the icon(name, color, size, style) helper, where " +
                    "style controls the Material Symbol's visual variant: outlinedIcon() (default), " +
                    "roundedIcon(), or sharpIcon().",
            code = """
                Icon(
                    id = "statusIcon",
                    icon = icon("check_circle"),
                    style = { size(width = fixedHorizontally(24), height = fixedVertically(24)) }
                )
                """,
            related = listOf(
            tileRelation("IconButton"),
            tileRelation("Image"),
            tileRelation("AsyncImage"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "4 real icons, each with a different name, size, and color") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(20), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        Icon(
                            icon = icon("favorite", size = 24, color = color(themeColorError()))
                        )
                        Icon(
                            icon = icon("star", size = 32, color = color(themeColorTertiary()), style = roundedIcon())
                        )
                        Icon(
                            icon = icon("verified", size = 40, color = color(themeColorPrimary()))
                        )
                        Icon(
                            icon = icon("notifications", size = 28, style = outlinedIcon())
                        )
                    }
                }

                ShowroomSubheading("style — all 3 Material Symbol variants, same glyph")
                ShowroomDemoCard(title = "outlinedIcon() / roundedIcon() / sharpIcon()") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(24), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            Icon(icon = icon("settings", size = 36, style = outlinedIcon()))
                            SimpleText(text = "outlinedIcon()", typography = typographyLabelMedium())
                        }
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            Icon(icon = icon("settings", size = 36, style = roundedIcon()))
                            SimpleText(text = "roundedIcon()", typography = typographyLabelMedium())
                        }
                        Column(arrangement = arrangeVerticallySpacedBy(6)) {
                            Icon(icon = icon("settings", size = 36, style = sharpIcon()))
                            SimpleText(text = "sharpIcon()", typography = typographyLabelMedium())
                        }
                    }
                }

                ShowroomSubheading("Tappable — OnClick and OnLongPress")
                ShowroomNote("A tile is tappable only when it declares an event for the trigger; one with neither has no click target. Tap it, then press and hold it, and watch the status.")
                ShowroomDemoCard(title = "One tile, an event per trigger, a status that follows") {
                    Column(arrangement = arrangeVerticallySpacedBy(12)) {
                        Icon(
                            id = "icon_tap",
                            icon = icon("favorite", size = 32, color = color(themeColorError())),
                            contentDescription = "Favorite",
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onClick(),
                                    updates = {
                                        update(tileId = "icon_tap_status", updateData = inlineTileUpdateData("text" to "Tapped"))
                                    }
                                )
                                UpdateTiles(
                                    trigger = EventTriggers.onLongPress(),
                                    updates = {
                                        update(tileId = "icon_tap_status", updateData = inlineTileUpdateData("text" to "Long pressed"))
                                    }
                                )
                            }
                        )
                        SimpleText(id = "icon_tap_status", text = "Nothing yet")
                    }
                }

                ShowroomSubheading("contentDescription")
                ShowroomNote("The text a screen reader reads for the icon. Left out, the icon has no description, which is right for a decorative one.")
                ShowroomDemoCard(title = "A decorative icon, and the same icon with a description") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(20), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        Icon(icon = icon("verified", size = 32))
                        Icon(icon = icon("verified", size = 32), contentDescription = "Verified account")
                    }
                }

                ShowroomSubheading("badge")
                ShowroomNote("A tile (typically a Badge) drawn at the top end of the icon, overlapping it without enlarging the tile. A Badge with no content is the small dot.")
                ShowroomDemoCard(title = "A count badge, a dot badge and a badge with its own color") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(24), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Icon(icon = icon("mail", size = 32), badge = { Badge(content = "3") })
                        Icon(icon = icon("notifications", size = 32), badge = { Badge() })
                        Icon(icon = icon("shopping_cart", size = 32), badge = { Badge(content = "99", containerColor = color(themeColorTertiary())) })
                    }
                }

            
            }
        )
    }
}
