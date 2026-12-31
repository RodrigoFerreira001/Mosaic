package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToBottom
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPageChangedEventTrigger
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Pager
import dev.catbit.mosaic.server.builder.tile.builders.grouping.pageFill
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object PagerTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "Pager"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A swipeable horizontal pager — each child tile occupies a full page. Great for " +
                    "onboarding, galleries, and wizards. OnPageChanged fires with a Direction (Any/Start/End/" +
                    "Index(n)) every time the page settles on a new one (the initial page is skipped), carrying " +
                    "the new 0-based page index as incomingData.",
            code = """
                Pager(
                    id = "onboardingPager",
                    pageSize = pageFill(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onPageChanged(OnPageChangedEventTrigger.Direction.Any),
                            updates = {
                                update(
                                    tileId = "pageIndicator",
                                    updateData = mappedIncomingTileUpdateData("text" to "Page <||>")
                                )
                            }
                        )
                    }
                ) {
                    onboardingPages.forEach { page -> Column(id = "page_${'$'}{page.index}") { SimpleText(text = page.title) } }
                }
                """,
            related = listOf(
            tileRelation("Carousel"),
            tileRelation("Tabs"),
            tileRelation("LazyRow"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Swipe between the 3 pages — the indicator below reacts for real") {
                    Pager(
                        id = "pager_demo",
                        pageSize = pageFill(),
                        style = { size(width = fillHorizontally(), height = fixedVertically(100)) },
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onPageChanged(OnPageChangedEventTrigger.Direction.Any),
                                updates = {
                                    update(
                                        tileId = "pager_demo_indicator",
                                        updateData = mappedIncomingTileUpdateData("text" to "Current page index: <||>")
                                    )
                                }
                            )
                        }
                    ) {
                        listOf("0", "1", "2").forEach { page ->
                            Box(
                                style = {
                                    size(width = fillHorizontally(), height = fillVertically())
                                    clip(roundedCornerShape(all = 12))
                                    background(color(themeColorPrimaryContainer()))
                                },
                                alignment = alignToCenter()
                            ) {
                                SimpleText(text = "Page index $page", color = color(themeColorOnPrimaryContainer()))
                            }
                        }
                    }
                    SimpleText(id = "pager_demo_indicator", text = "Current page index: 0", color = color(themeColorOnSurfaceVariant()))
                }

                ShowroomSubheading("OnLongPress — only when declared")
                ShowroomDemoCard(title = "Long press the pager — it fires OnLongPress only, never OnClick") {
                    Pager(
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onLongPress(),
                                updates = {
                                    update(tileId = "pager_long_press_status", updateData = inlineTileUpdateData("text" to "Long pressed"))
                                }
                            )
                        },
                        pageSize = pageFill(),
                        style = { size(width = fillHorizontally(), height = fixedVertically(80)) }
                    ) {
                        repeat(3) { i -> SimpleText(text = "Page $i", style = { padding(horizontal = 12, vertical = 12) }) }
                    }
                    SimpleText(id = "pager_long_press_status", text = "Nothing yet")
                }

                ShowroomSubheading("verticalAlignment, userScrollEnabled, reverseLayout")
                ShowroomDemoCard(title = "verticalAlignment aligns a page shorter than the pager; reverseLayout brings the next page from the other side") {
                    Pager(
                        pageSize = pageFill(),
                        style = { size(width = fillHorizontally(), height = fixedVertically(80)) },
                        verticalAlignment = alignVerticallyToBottom(),
                        reverseLayout = true
                    ) {
                        repeat(3) { i -> SimpleText(text = "Page $i (bottom, reversed)") }
                    }
                }
                ShowroomDemoCard(title = "userScrollEnabled = false — swiping does nothing; a ScrollPagerTile event still turns the page") {
                    Pager(
                        pageSize = pageFill(),
                        style = { size(width = fillHorizontally(), height = fixedVertically(60)) },
                        userScrollEnabled = false
                    ) {
                        repeat(3) { i -> SimpleText(text = "Locked page $i") }
                    }
                }

            
            }
        )
    }
}
