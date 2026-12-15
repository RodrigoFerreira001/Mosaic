package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.server.builder.tile.builders.badges.Badge
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorError
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.iconButtonColors
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeLarge
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.defaultIconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledIconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalIconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedIconButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object IconButtonTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "IconButton"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 button with no label, just an icon — for toolbar actions and " +
                    "compact controls (back, search, close). Like Button, but without text: only the icon " +
                    "and the buttonType (visual style) matter. Prefer IconButton when the icon's meaning is " +
                    "already obvious from context — otherwise use Button with icon + text.",
            code = """
                IconButton(
                    id = "backButton",
                    icon = icon("arrow_back"),
                    buttonType = defaultIconButton(),
                    shape = circleShape(),
                    colors = iconButtonColors(contentColor = color(themeColorTertiary())),
                    events = {
                        NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "root")
                    }
                )
                """,
            related = listOf(
            tileRelation("Button"),
            tileRelation("FloatingActionButton"),
            tileRelation("Tooltip"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "The 4 buttonType values all update the same label when tapped") {
                    SimpleText(id = "icon_button_counter", text = "Tap any button")
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        IconButton(
                            icon = icon("add_circle"),
                            buttonType = defaultIconButton(),
                            events = { iconButtonFeedback() }
                        )
                        IconButton(
                            icon = icon("add_circle"),
                            buttonType = filledIconButton(),
                            events = { iconButtonFeedback() }
                        )
                        IconButton(
                            icon = icon("add_circle"),
                            buttonType = filledTonalIconButton(),
                            events = { iconButtonFeedback() }
                        )
                        IconButton(
                            icon = icon("add_circle"),
                            buttonType = outlinedIconButton(),
                            events = { iconButtonFeedback() }
                        )
                    }
                }

                ShowroomSubheading("enabled / loading")
                ShowroomDemoCard(title = "enabled = false disables interactivity for real; loading = true forces disabled + spinner") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        IconButton(icon = icon("delete"), buttonType = filledIconButton(), enabled = true)
                        IconButton(icon = icon("delete"), buttonType = filledIconButton(), enabled = false)
                        IconButton(icon = icon("delete"), buttonType = filledIconButton(), enabled = true, loading = true)
                    }
                }

                ShowroomSubheading("colors — iconButtonColors(...)")
                ShowroomDemoCard(title = "Each color set replaces that one color of the variant's defaults") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        IconButton(
                            icon = icon("favorite"),
                            buttonType = filledIconButton(),
                            enabled = true,
                            colors = iconButtonColors(
                                containerColor = color(themeColorTertiary()),
                                contentColor = color(themeColorOnTertiary())
                            )
                        )
                        IconButton(
                            icon = icon("favorite"),
                            buttonType = filledTonalIconButton(),
                            enabled = true,
                            colors = iconButtonColors(contentColor = color(themeColorError()))
                        )
                        IconButton(
                            icon = icon("favorite"),
                            buttonType = outlinedIconButton(),
                            enabled = true,
                            colors = iconButtonColors(contentColor = color(themeColorTertiary()))
                        )
                    }
                }

                ShowroomSubheading("shape — any ShapeSchema, on all four variants")
                ShowroomDemoCard(title = "null keeps the variant default; here a rectangle, a cut corner, a theme token and a circle") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        IconButton(icon = icon("star"), buttonType = filledIconButton(), enabled = true, shape = rectangleShape())
                        IconButton(icon = icon("star"), buttonType = filledTonalIconButton(), enabled = true, shape = cutCornerShape(all = 10))
                        IconButton(icon = icon("star"), buttonType = outlinedIconButton(), enabled = true, shape = themeShape(themeShapeLarge()))
                        IconButton(icon = icon("star"), buttonType = defaultIconButton(), enabled = true, shape = circleShape())
                    }
                }

                ShowroomSubheading("border — borderStroke(color, thickness), outlined only")
                ShowroomDemoCard(title = "Replaces the outlined default; on the other variants it has no effect, as in Compose") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8), itemVerticalAlignment = alignVerticallyToCenter()) {
                        IconButton(
                            icon = icon("share"),
                            buttonType = outlinedIconButton(),
                            enabled = true,
                            border = borderStroke(color(themeColorTertiary()), 3)
                        )
                        IconButton(
                            icon = icon("share"),
                            buttonType = filledIconButton(),
                            enabled = true,
                            border = borderStroke(color(themeColorTertiary()), 3)
                        )
                    }
                }

                ShowroomSubheading("badge")
                ShowroomNote("A tile drawn at the top end of the button's icon; the button still fires its events and the badge is not drawn while loading.")
                ShowroomDemoCard(title = "A count badge on a filled icon button and a dot badge on a default one") {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(24), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        IconButton(buttonType = filledIconButton(), icon = icon("mail"), badge = { Badge(content = "3") })
                        IconButton(icon = icon("notifications"), badge = { Badge() })
                    }
                }

            
            }
        )
    }
}

private fun dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope.iconButtonFeedback() {
    UpdateTiles(
        trigger = EventTriggers.onClick(),
        updates = {
            update(
                tileId = "icon_button_counter",
                updateData = inlineTileUpdateData("text" to "UpdateTiles fired by IconButton")
            )
        }
    )
}
