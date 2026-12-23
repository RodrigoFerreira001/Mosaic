package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.SplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.elevatedSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.extraSmallSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.largeSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.tonalSplitButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row

object SplitButtonTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "SplitButton"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 (expressive, experimental) split button. The leading button fires OnClick, the trailing arrow opens a menu and a menu item fires OnSplitButtonItemClick with its id.",
            code = """
                SplitButton(text = "Save") {
                    item(id = "save_as", label = "Save as")
                    item(id = "export", label = "Export", icon = icon("download", size = null))
                }
                """,
            related = listOf(
            tileRelation("Button"),
            tileRelation("ButtonGroup"),
            tileRelation("Menu"),
            ),
            variations = {
                ShowroomSubheading("text, items")
                ShowroomDemoCard(title = "A save button with two alternatives") {
                    SplitButton(text = "Save") {
                        item(id = "save_as", label = "Save as")
                        item(id = "export", label = "Export", icon = icon("download", size = null))
                    }
                }

                ShowroomSubheading("buttonType")
                ShowroomDemoCard(title = "filled, tonal, elevated and outlined") {
                    Column(arrangement = arrangeVerticallySpacedBy(8), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                        SplitButton(text = "Filled", buttonType = filledSplitButton()) { item(id = "a", label = "Option") }
                        SplitButton(text = "Tonal", buttonType = tonalSplitButton()) { item(id = "a", label = "Option") }
                        SplitButton(text = "Elevated", buttonType = elevatedSplitButton()) { item(id = "a", label = "Option") }
                        SplitButton(text = "Outlined", buttonType = outlinedSplitButton()) { item(id = "a", label = "Option") }
                    }
                }

                ShowroomSubheading("size")
                ShowroomDemoCard(title = "extra small and large") {
                    Row(arrangement = arrangeHorizontallySpacedBy(12), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                        SplitButton(text = "XS", size = extraSmallSplitButton()) { item(id = "a", label = "Option") }
                        SplitButton(text = "Large", size = largeSplitButton()) { item(id = "a", label = "Option") }
                    }
                }

                ShowroomSubheading("icon, enabled")
                ShowroomDemoCard(title = "Leading icon and a disabled button") {
                    SplitButton(text = "Share", icon = icon("share", size = null), enabled = false) { item(id = "a", label = "Option") }
                }

                ShowroomNote("Without a size the icon gets the one of the button size. With a size it keeps it, and the label moves to make room.")
                ShowroomDemoCard(title = "The same button with icon sizes null and 32") {
                    Column(arrangement = arrangeVerticallySpacedBy(8), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                        SplitButton(text = "Share", icon = icon("share", size = null)) { item(id = "a", label = "Option") }
                        SplitButton(text = "Share", icon = icon("share", size = 32)) { item(id = "a", label = "Option") }
                    }
                }

                ShowroomSubheading("Triggers")
                ShowroomNote("OnClick for the leading button, OnSplitButtonItemClick for a menu item.")
                ShowroomDemoCard(title = "Menu item shows a snackbar") {
                    SplitButton(
                        text = "Open",
                        events = { DisplaySnackbar(trigger = EventTriggers.onSplitButtonItemClick("recent"), message = "Recent files") }
                    ) {
                        item(id = "recent", label = "Recent files")
                    }
                }

            
            }
        )
    }
}
