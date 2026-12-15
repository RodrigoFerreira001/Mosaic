package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.SelectionContainer
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyLabelLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

object SelectionContainerTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "SelectionContainer"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "Wraps child tiles in Compose's SelectionContainer, letting text be selected and " +
                    "copied across multiple tiles as one contiguous selection. It has no arrangement/alignment " +
                    "or layout of its own — it's a transparent wrapper. It doesn't fire onClick/onLongPress/" +
                    "onDisplay: long-press is left free for Compose's own text-selection gesture.",
            code = """
                SelectionContainer(id = "profile_details") {
                    SimpleText(id = "profile_name", text = user.name)
                    SimpleText(id = "profile_email", text = user.email)
                }
                """,
            related = listOf(
            tileRelation("Column"),
            tileRelation("SimpleText"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Press and drag to select text across the two SimpleText below") {
                    SelectionContainer {
                        Column(arrangement = arrangeVerticallySpacedBy(4)) {
                            SimpleText(text = "Mosaic SDUI Framework", typography = typographyTitleMedium())
                            SimpleText(
                                text = "showroom@mosaic.dev — copy this text along with the title above",
                                typography = typographyLabelLarge(),
                                color = color(themeColorOnSurfaceVariant())
                            )
                        }
                    }
                }

            
            }
        )
    }
}
