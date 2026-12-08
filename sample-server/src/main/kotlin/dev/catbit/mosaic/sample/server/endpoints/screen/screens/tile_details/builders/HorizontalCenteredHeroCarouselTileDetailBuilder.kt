package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPageChangedEventTrigger
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCode
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelated
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSectionTitle
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.HorizontalCenteredHeroCarousel
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object HorizontalCenteredHeroCarouselTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "HorizontalCenteredHeroCarousel"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A Material 3 horizontal centered hero carousel: the focused item is large and centered, with a small item on each side. It fires OnPageChanged, OnDisplay and OnLongPress."
            )

            ShowroomSectionTitle("maxItemWidth, tiles")
            ShowroomDemoCard(title = "maxItemWidth = 220 lets the carousel add more large items while there is room (left unset, one large item fills the viewport)") {
                HorizontalCenteredHeroCarousel(
                    maxItemWidth = 220,
                    style = { size(width = fixedHorizontally(412), height = fixedVertically(160)) }
                ) {
                    repeat(4) { i -> FilledGridDemoCell(i, label = "#") }
                }
            }

            ShowroomSectionTitle("itemSpacing, contentPadding, minSmallItemWidth, maxSmallItemWidth")
            ShowroomDemoCard(title = "Spaced items with narrow side items") {
                HorizontalCenteredHeroCarousel(
                    maxItemWidth = 220,
                    itemSpacing = 8,
                    contentPadding = 16,
                    minSmallItemWidth = 40,
                    maxSmallItemWidth = 56,
                    style = { size(width = fixedHorizontally(412), height = fixedVertically(160)) }
                ) {
                    repeat(4) { i -> FilledGridDemoCell(i, label = "#") }
                }
            }

            ShowroomSectionTitle("userScrollEnabled")
            ShowroomDemoCard(title = "Scrolling off") {
                HorizontalCenteredHeroCarousel(
                    userScrollEnabled = false,
                    style = { size(width = fixedHorizontally(412), height = fixedVertically(120)) }
                ) {
                    repeat(3) { i -> FilledGridDemoCell(i, label = "#") }
                }
            }

            ShowroomSectionTitle("Triggers")
            ShowroomNote("OnPageChanged carries the index of the focused item.")
            ShowroomDemoCard(title = "Swiping shows a snackbar") {
                HorizontalCenteredHeroCarousel(
                    events = { DisplaySnackbar(trigger = EventTriggers.onPageChanged(OnPageChangedEventTrigger.Direction.Any), message = "Item changed") },
                    style = { size(width = fixedHorizontally(412), height = fixedVertically(120)) }
                ) {
                    repeat(4) { i -> FilledGridDemoCell(i, label = "#") }
                }
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                HorizontalCenteredHeroCarousel(
                    maxItemWidth = 220,
                    style = { size(width = fillHorizontally(), height = fixedVertically(160)) }
                ) {
                    repeat(4) { i -> SimpleText(text = "Item ${'$'}i", style = { padding(horizontal = 12, vertical = 12) }) }
                }
                """
            )

            ShowroomRelated(
                names = listOf("Carousel", "Pager", "VerticalPager"),
                destination = "tileDetails"
            )
        }
    }
}
