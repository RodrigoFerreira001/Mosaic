package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPageChangedEventTrigger
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.HorizontalCenteredHeroCarousel
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object HorizontalCenteredHeroCarouselTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "HorizontalCenteredHeroCarousel"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 horizontal centered hero carousel: the focused item is large and centered, with a small item on each side. It fires OnPageChanged, OnDisplay and OnLongPress.",
            code = """
                HorizontalCenteredHeroCarousel(
                    maxItemWidth = 220,
                    style = { size(width = fillHorizontally(), height = fixedVertically(160)) }
                ) {
                    repeat(4) { i -> SimpleText(text = "Item ${'$'}i", style = { padding(horizontal = 12, vertical = 12) }) }
                }
                """,
            related = listOf(
            tileRelation("Carousel"),
            tileRelation("Pager"),
            tileRelation("VerticalPager"),
            ),
            variations = {
                ShowroomSubheading("maxItemWidth, tiles")
                ShowroomDemoCard(title = "maxItemWidth = 220 lets the carousel add more large items while there is room (left unset, one large item fills the viewport)") {
                    HorizontalCenteredHeroCarousel(
                        maxItemWidth = 220,
                        style = { size(width = fillHorizontally(max = 412), height = fixedVertically(160)) }
                    ) {
                        repeat(4) { i -> FilledGridDemoCell(i, label = "#") }
                    }
                }

                ShowroomSubheading("itemSpacing, contentPadding, minSmallItemWidth, maxSmallItemWidth")
                ShowroomDemoCard(title = "Spaced items with narrow side items") {
                    HorizontalCenteredHeroCarousel(
                        maxItemWidth = 220,
                        itemSpacing = 8,
                        contentPadding = 16,
                        minSmallItemWidth = 40,
                        maxSmallItemWidth = 56,
                        style = { size(width = fillHorizontally(max = 412), height = fixedVertically(160)) }
                    ) {
                        repeat(4) { i -> FilledGridDemoCell(i, label = "#") }
                    }
                }

                ShowroomSubheading("userScrollEnabled")
                ShowroomDemoCard(title = "Scrolling off") {
                    HorizontalCenteredHeroCarousel(
                        userScrollEnabled = false,
                        style = { size(width = fillHorizontally(max = 412), height = fixedVertically(120)) }
                    ) {
                        repeat(3) { i -> FilledGridDemoCell(i, label = "#") }
                    }
                }

                ShowroomSubheading("Triggers")
                ShowroomNote("OnPageChanged carries the index of the focused item.")
                ShowroomDemoCard(title = "Swiping shows a snackbar") {
                    HorizontalCenteredHeroCarousel(
                        events = { DisplaySnackbar(trigger = EventTriggers.onPageChanged(OnPageChangedEventTrigger.Direction.Any), message = "Item changed") },
                        style = { size(width = fillHorizontally(max = 412), height = fixedVertically(120)) }
                    ) {
                        repeat(4) { i -> FilledGridDemoCell(i, label = "#") }
                    }
                }

            
            }
        )
    }
}
