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
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToEnd
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.VerticalPager
import dev.catbit.mosaic.server.builder.tile.builders.grouping.pageFixed
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object VerticalPagerTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "VerticalPager"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A vertical pager: each child tile is a page and the user swipes up and down. It mirrors Pager and fires OnPageChanged, OnDisplay and OnLongPress.",
            code = """
                VerticalPager(style = { size(width = fillHorizontally(), height = fixedVertically(160)) }) {
                    repeat(3) { i -> SimpleText(text = "Page ${'$'}i", style = { padding(horizontal = 12, vertical = 12) }) }
                }
                """,
            related = listOf(
            tileRelation("Pager"),
            tileRelation("HorizontalCenteredHeroCarousel"),
            tileRelation("LazyColumn"),
            ),
            variations = {
                ShowroomSubheading("pageSize, tiles")
                ShowroomDemoCard(title = "Three full pages") {
                    VerticalPager(style = { size(width = fillHorizontally(), height = fixedVertically(160)) }) {
                        repeat(3) { i -> SimpleText(text = "Page $i", style = { padding(horizontal = 12, vertical = 12) }) }
                    }
                }

                ShowroomSubheading("pageSpacing, contentPadding, beyondViewportPageCount")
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

                ShowroomSubheading("horizontalAlignment, userScrollEnabled, reverseLayout")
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

                ShowroomSubheading("Triggers")
                ShowroomNote("OnPageChanged carries the new page index.")
                ShowroomDemoCard(title = "Swiping shows a snackbar") {
                    VerticalPager(
                        events = { DisplaySnackbar(trigger = EventTriggers.onPageChanged(OnPageChangedEventTrigger.Direction.Any), message = "Page changed") },
                        style = { size(width = fillHorizontally(), height = fixedVertically(120)) }
                    ) {
                        repeat(3) { i -> SimpleText(text = "Page $i") }
                    }
                }

            
            }
        )
    }
}
