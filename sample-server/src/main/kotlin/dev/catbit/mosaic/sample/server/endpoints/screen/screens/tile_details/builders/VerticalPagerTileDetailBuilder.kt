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
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToEnd
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.VerticalPager
import dev.catbit.mosaic.server.builder.tile.builders.grouping.pageFixed
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object VerticalPagerTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "VerticalPager"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomScaffold {
            ShowroomHero(
                description = "A vertical pager: each child tile is a page and the user swipes up and down. It mirrors Pager and fires OnPageChanged, OnDisplay and OnLongPress."
            )

            ShowroomSectionTitle("pageSize, tiles")
            ShowroomDemoCard(title = "Three full pages") {
                VerticalPager(style = { size(width = fillHorizontally(), height = fixedVertically(160)) }) {
                    repeat(3) { i -> SimpleText(text = "Page $i", style = { padding(horizontal = 12, vertical = 12) }) }
                }
            }

            ShowroomSectionTitle("pageSpacing, contentPadding, beyondViewportPageCount")
            ShowroomDemoCard(title = "Spaced pages with padding") {
                VerticalPager(
                    pageSize = pageFixed(60),
                    pageSpacing = 8,
                    contentPadding = 12,
                    beyondViewportPageCount = 1,
                    style = { size(width = fillHorizontally(), height = fixedVertically(160)) }
                ) {
                    repeat(4) { i -> SimpleText(text = "Page $i", style = { padding(horizontal = 12, vertical = 12) }) }
                }
            }

            ShowroomSectionTitle("horizontalAlignment, userScrollEnabled, reverseLayout")
            ShowroomDemoCard(title = "Reversed, scrolling off") {
                VerticalPager(
                    horizontalAlignment = alignHorizontallyToEnd(),
                    userScrollEnabled = false,
                    reverseLayout = true,
                    style = { size(width = fillHorizontally(), height = fixedVertically(120)) }
                ) {
                    repeat(3) { i -> SimpleText(text = "Page $i") }
                }
            }

            ShowroomSectionTitle("Triggers")
            ShowroomNote("OnPageChanged carries the new page index.")
            ShowroomDemoCard(title = "Swiping shows a snackbar") {
                VerticalPager(
                    events = { DisplaySnackbar(trigger = EventTriggers.onPageChanged(OnPageChangedEventTrigger.Direction.Any), message = "Page changed") },
                    style = { size(width = fillHorizontally(), height = fixedVertically(120)) }
                ) {
                    repeat(3) { i -> SimpleText(text = "Page $i") }
                }
            }

            ShowroomSectionTitle("Code sample")
            ShowroomCode(
                """
                VerticalPager(style = { size(width = fillHorizontally(), height = fixedVertically(160)) }) {
                    repeat(3) { i -> SimpleText(text = "Page ${'$'}i", style = { padding(horizontal = 12, vertical = 12) }) }
                }
                """
            )

            ShowroomRelated(
                names = listOf("Pager", "HorizontalCenteredHeroCarousel", "LazyColumn"),
                destination = "tileDetails"
            )
        }
    }
}
