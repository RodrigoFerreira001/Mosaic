package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CardTileSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelated
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSectionTitle
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.style.cardColors
import dev.catbit.mosaic.server.builder.style.cardElevation
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeLarge
import dev.catbit.mosaic.server.builder.tile.builders.grouping.elevatedCard
import dev.catbit.mosaic.server.builder.tile.builders.grouping.outlinedCard
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Card
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodySmall
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

object CardTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "Card"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 container with elevation, shape, and theme color — groups related " +
                    "content with visual emphasis. A card is clickable only when it declares an event: with " +
                    "none it is a plain surface, with OnClick it is tappable, with OnLongPress it reacts to a " +
                    "long press. shape, colors, elevation, border and enabled mirror the Compose Card. " +
                    "Internally it uses ColumnScope, so children can use Column modifiers."
            )

            ShowroomSectionTitle("Interactive demo")
            ShowroomDemoCard(title = "The 3 kinds side by side — all really clickable") {
                Row(arrangement = arrangeHorizontallySpacedBy(12)) {
                    listOf(
                        CardTileSchema.Kind.DEFAULT to "Default",
                        CardTileSchema.Kind.ELEVATED to "Elevated",
                        CardTileSchema.Kind.OUTLINED to "Outlined",
                    ).forEach { (kind, label) ->
                        Card(
                            kind = kind,
                            style = { size(width = weightHorizontally(1f), height = wrapVertically()) },
                            events = {
                                DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Card $label clicked")
                            }
                        ) {
                            SimpleText(
                                text = label,
                                typography = typographyTitleMedium(),
                                style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 16, vertical = 16) }
                            )
                            SimpleText(
                                text = "kind = CardTileSchema.Kind.${kind.name}",
                                typography = typographyBodySmall(),
                                color = color(themeColorOnSurfaceVariant()),
                                style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 16, bottom = 16) }
                            )
                        }
                    }
                }
            }

            ShowroomSectionTitle("Clickability — decided by the events it declares")
            ShowroomDemoCard(title = "No event: plain surface. OnClick: tappable. OnLongPress: reacts to a long press") {
                Row(arrangement = arrangeHorizontallySpacedBy(12)) {
                    Card(
                        style = { size(width = weightHorizontally(1f), height = wrapVertically()) }
                    ) {
                        SimpleText(
                            text = "No event",
                            typography = typographyTitleMedium(),
                            style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 16, vertical = 16) }
                        )
                    }
                    Card(
                        style = { size(width = weightHorizontally(1f), height = wrapVertically()) },
                        events = {
                            DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Tapped")
                        }
                    ) {
                        SimpleText(
                            text = "OnClick",
                            typography = typographyTitleMedium(),
                            style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 16, vertical = 16) }
                        )
                    }
                    Card(
                        style = { size(width = weightHorizontally(1f), height = wrapVertically()) },
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onLongPress(),
                                updates = {
                                    update(tileId = "card_long_press_status", updateData = inlineTileUpdateData("text" to "Long pressed"))
                                }
                            )
                        }
                    ) {
                        SimpleText(
                            text = "OnLongPress",
                            typography = typographyTitleMedium(),
                            style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 16, vertical = 16) }
                        )
                    }
                }
                SimpleText(id = "card_long_press_status", text = "Nothing yet")
            }

            ShowroomSectionTitle("shape, colors, elevation, border")
            ShowroomDemoCard(title = "Each parameter on its own; whatever is left out keeps the default of the kind") {
                Row(arrangement = arrangeHorizontallySpacedBy(12)) {
                    Card(
                        shape = cutCornerShape(all = 16),
                        style = { size(width = weightHorizontally(1f), height = wrapVertically()) }
                    ) {
                        SimpleText(text = "shape = cutCornerShape(16)", style = { padding(horizontal = 12, vertical = 12) })
                    }
                    Card(
                        colors = cardColors(
                            containerColor = color(themeColorPrimaryContainer()),
                            contentColor = color(themeColorOnPrimaryContainer())
                        ),
                        style = { size(width = weightHorizontally(1f), height = wrapVertically()) }
                    ) {
                        SimpleText(text = "colors = cardColors(...)", style = { padding(horizontal = 12, vertical = 12) })
                    }
                    Card(
                        kind = elevatedCard(),
                        elevation = cardElevation(defaultElevation = elevation(12)),
                        style = { size(width = weightHorizontally(1f), height = wrapVertically()) }
                    ) {
                        SimpleText(text = "elevation = 12dp", style = { padding(horizontal = 12, vertical = 12) })
                    }
                    Card(
                        kind = outlinedCard(),
                        border = borderStroke(color(themeColorPrimary()), 3),
                        style = { size(width = weightHorizontally(1f), height = wrapVertically()) }
                    ) {
                        SimpleText(text = "border = 3dp primary", style = { padding(horizontal = 12, vertical = 12) })
                    }
                }
            }

            ShowroomSectionTitle("enabled = false")
            ShowroomDemoCard(title = "A disabled card takes the disabled colors and ignores its OnClick") {
                Card(
                    enabled = false,
                    events = {
                        DisplaySnackbar(trigger = EventTriggers.onClick(), message = "You never see this")
                    }
                ) {
                    SimpleText(
                        text = "Disabled — tapping does nothing",
                        style = { padding(horizontal = 16, vertical = 16) }
                    )
                }
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                Card(
                    id = "env_card_${'$'}{env.id}",
                    kind = CardTileSchema.Kind.OUTLINED,
                    shape = themeShape(themeShapeLarge()),
                    border = borderStroke(color(themeColorPrimary()), 2),
                    events = {
                        Navigate(trigger = EventTriggers.onClick(), navigatorId = "root", destination = "env_detail")
                    }
                ) {
                    SimpleText(text = env.name, typography = typographyTitleMedium())
                    SimpleText(text = env.url, color = color(themeColorOnSurfaceVariant()))
                }
                """
            )

            ShowroomRelated(
                names = listOf("Column", "Box", "Carousel"),
                destination = "tileDetails"
            )
        }
    }
}
