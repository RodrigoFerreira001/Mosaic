package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPageChangedEventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnScrolledEventTrigger
import dev.catbit.mosaic.sample.server.BuildConfig
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorOutlineVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.EvaluateData
import dev.catbit.mosaic.server.builder.event.builders.data.incomingData
import dev.catbit.mosaic.server.builder.event.builders.data.isEqualsTo
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToCenter
import dev.catbit.mosaic.server.builder.placement.alignToBottomStart
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.text.centerTextAlign
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Card
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Carousel
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.HorizontalCenteredHeroCarousel
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyColumn
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyHorizontalGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyHorizontalStaggeredGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyRow
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyTiles
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyVerticalGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyVerticalStaggeredGrid
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Pager
import dev.catbit.mosaic.server.builder.tile.builders.grouping.PullToRefresh
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Shimmer
import dev.catbit.mosaic.server.builder.tile.builders.grouping.VerticalPager
import dev.catbit.mosaic.server.builder.tile.builders.grouping.adaptiveGridCells
import dev.catbit.mosaic.server.builder.tile.builders.grouping.fixedGridCells
import dev.catbit.mosaic.server.builder.tile.builders.grouping.multiBrowse
import dev.catbit.mosaic.server.builder.tile.builders.grouping.outlinedCard
import dev.catbit.mosaic.server.builder.tile.builders.grouping.pageFill
import dev.catbit.mosaic.server.builder.tile.builders.grouping.uncontained
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyHeadlineSmall
import dev.catbit.mosaic.server.builder.typography.typographyLabelLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleSmall

internal fun collectionsEditorial() = mapOf(
    "LazyColumn" to lazyListEditorial(vertical = true),
    "LazyRow" to lazyListEditorial(vertical = false),
    "Carousel" to carouselEditorial(hero = false),
    "HorizontalCenteredHeroCarousel" to carouselEditorial(hero = true),
    "Pager" to pagerEditorial(vertical = false),
    "VerticalPager" to pagerEditorial(vertical = true),
    "PullToRefresh" to pullToRefreshEditorial(),
    "LazyTiles" to lazyTilesEditorial(),
    "LazyVerticalGrid" to gridFamilyEditorial(GridKind.VERTICAL),
    "LazyHorizontalGrid" to gridFamilyEditorial(GridKind.HORIZONTAL),
    "LazyVerticalStaggeredGrid" to gridFamilyEditorial(GridKind.VERTICAL_STAGGERED),
    "LazyHorizontalStaggeredGrid" to gridFamilyEditorial(GridKind.HORIZONTAL_STAGGERED),
)

private val subjects = listOf(
    "Design review moved to 3 pm", "Your invoice for November", "New comment on the release plan", "Welcome to the team",
    "Build 482 finished", "Lunch on Friday?", "Quarterly goals draft", "Reminder: update your profile",
)

private fun TileSchemaBuilderScope.messageRow(index: Int) {
    val sender = contacts[index % contacts.size]
    Row(
        arrangement = arrangeHorizontallySpacedBy(12),
        alignment = alignVerticallyToCenter(),
        style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 4, vertical = 8) }
    ) {
        avatar(sender.initials, index)
        Column(arrangement = arrangeVerticallySpacedBy(2), style = { size(width = weightHorizontally(1f), height = wrapVertically()) }) {
            SimpleText(text = sender.name, typography = typographyTitleSmall())
            SimpleText(text = subjects[index % subjects.size], typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
        }
        SimpleText(text = "${8 + index % 12}:${(index * 7) % 6}0", typography = typographyLabelLarge(), color = color(themeColorOnSurfaceVariant()))
    }
}

private fun TileSchemaBuilderScope.watchCard(index: Int) {
    val place = places[index % places.size]
    Column(arrangement = arrangeVerticallySpacedBy(8), style = { size(width = fixedHorizontally(200), height = wrapVertically()) }) {
        photo(place.photoId + index / places.size * 20, 200, 112, place.name, style = { size(width = fixedHorizontally(200), height = fixedVertically(112)); clip(roundedCornerShape(16)) })
        SimpleText(text = place.name, typography = typographyTitleSmall())
        SimpleText(text = place.detail, typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
    }
}

private fun lazyListEditorial(vertical: Boolean): ShowroomEditorial {
    val name = if (vertical) "LazyColumn" else "LazyRow"
    val p = name.lowercase()
    val forward = if (vertical) OnScrolledEventTrigger.ScrollDirection.Bottom else OnScrolledEventTrigger.ScrollDirection.End
    val back = if (vertical) OnScrolledEventTrigger.ScrollDirection.Top else OnScrolledEventTrigger.ScrollDirection.Start
    val box: StyleSchemaBuilderScope.() -> Unit = { size(width = fillHorizontally(), height = fixedVertically(if (vertical) 320 else 190)) }
    fun TileSchemaBuilderScope.list(id: String, events: EventSchemaBuilderScope.() -> Unit = {}) {
        if (vertical) {
            LazyColumn(id = id, style = box, events = events) { repeat(40) { messageRow(it) } }
        } else {
            LazyRow(id = id, arrangement = arrangeHorizontallySpacedBy(16), style = box, events = events) { repeat(12) { watchCard(it) } }
        }
    }
    return ShowroomEditorial(
        summary = if (vertical) "A virtualized vertical list: only the visible children are composed." else "The horizontal counterpart of LazyColumn: a virtualized row.",
        overview = "$name composes only the children that are on screen, one lazy item per child keyed by its `id`, which makes it the tile for long or paginated content. It supports `scrollThreshold` for " +
            "infinite scroll, `reverseLayout`, `userScrollEnabled` and `filterChildrenByTerm`.\n\nIt reports the scroll direction with OnScrolled ($forward when the content moves " +
            "forward, $back when it comes back) and, with a threshold, OnScrollThresholdReached so the server can add the next page. The example below is " +
            (if (vertical) "an inbox of forty messages" else "a Continue watching shelf of twelve cards") + " that says which way the user is scrolling.",
        use = if (vertical) listOf("Long lists and feeds.", "A paginated list with `scrollThreshold`.", "An inbox, a timeline, a chat.", "A list that reacts to the scroll direction.")
        else listOf("Shelves of cards that scroll sideways.", "A paginated strip with `scrollThreshold`.", "Suggested items under a header.", "A strip that reacts to the scroll direction."),
        avoid = listOf("A handful of children: ${if (vertical) "Column" else "Row"}.", "Content that must be measured all at once.", "A list nested in another lazy list of the same direction.", "A grid: LazyVerticalGrid."),
        mainDemo = { list("${p}_try") },
        useCases = listOf(
            ShowroomUseCase(
                title = if (vertical) "An inbox that reports the scroll direction" else "A shelf that reports the scroll direction",
                scenario = "The list has a fixed height, so it scrolls inside the page. The line under it says whether the user is moving forward or coming back, from OnScrolled, and starts at Not scrolled yet so it is never blank. " +
                    "Reset puts the line back, because the trigger only fires when the direction changes.",
                code = """
                    $name(
                        id = "feed",
                        style = { size(width = fillHorizontally(), height = fixedVertically(${if (vertical) 320 else 190})) },
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onScrolled(OnScrolledEventTrigger.ScrollDirection.$forward),
                                updates = { update("feed_line", inlineTileUpdateData("text" to "Scrolling forward")) }
                            )
                        }
                    ) { /* items */ }
                """,
                demo = {
                    list("${p}_use") {
                        setText(EventTriggers.onScrolled(forward), "${p}_line", "Scrolling forward")
                        setText(EventTriggers.onScrolled(back), "${p}_line", "Scrolling back")
                    }
                    SimpleText(id = "${p}_line", text = "Not scrolled yet", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                    Button(text = "Reset line", buttonType = textButton(), events = { setText(EventTriggers.onClick(), "${p}_line", "Not scrolled yet") })
                }
            ),
        ),
        related = listOf(
            tileRelation(if (vertical) "Column" else "Row", "The non-lazy version"),
            tileRelation(if (vertical) "LazyRow" else "LazyColumn", "The other direction"),
            tileRelation("LazyVerticalGrid", "A lazy grid"),
            tileRelation("PullToRefresh", "Refresh a list"),
            eventRelation("AddTiles", "Add the next page"),
            eventRelation(if (vertical) "ScrollColumnTile" else "ScrollRowTile", "Move the scroll position"),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "Each lazy item is keyed by the child's `id`. Give children stable ids so their state survives."),
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "A lazy list needs a bounded size on its scroll axis. Inside a page that scrolls, give it a fixed height${if (vertical) "" else " and let the cards set their own width"}."),
            ShowroomCalloutContent(ShowroomCalloutKind.TIP, "`scrollThreshold` fires OnScrollThresholdReached near the end. Answer it with AddTiles to build infinite scroll."),
        ),
        replacesVariations = true,
    )
}

private fun TileSchemaBuilderScope.slides() {
    places.forEachIndexed { i, place ->
        Box(alignment = alignToBottomStart(), style = { size(width = fillHorizontally(), height = fillVertically()); clip(roundedCornerShape(28)) }) {
            photo(place.photoId, 420, 240, place.name, style = { size(width = fillHorizontally(), height = fillVertically()) })
            Box(style = { padding(12) }) { captionOverlay(place.name, place.detail) }
        }
    }
}

private fun carouselEditorial(hero: Boolean): ShowroomEditorial {
    val name = if (hero) "HorizontalCenteredHeroCarousel" else "Carousel"
    val p = if (hero) "hero" else "car"
    val box: StyleSchemaBuilderScope.() -> Unit = { size(width = fillHorizontally(), height = fixedVertically(if (hero) 220 else 200)) }
    fun TileSchemaBuilderScope.carousel(id: String, events: EventSchemaBuilderScope.() -> Unit = {}) {
        if (hero) HorizontalCenteredHeroCarousel(id = id, maxItemWidth = 340, itemSpacing = 8, style = box, events = events) { slides() }
        else Carousel(id = id, type = multiBrowse(preferredItemWidth = 260), itemSpacing = 8, style = box, events = events) { slides() }
    }
    return ShowroomEditorial(
        summary = if (hero) "A carousel whose focused item is large and centered, flanked by smaller ones." else "A Material 3 horizontal carousel in multi-browse or uncontained style.",
        overview = (if (hero) "HorizontalCenteredHeroCarousel centers the focused item and shows a smaller one on each side. `maxItemWidth` caps the focused item, `minSmallItemWidth` and `maxSmallItemWidth` bound the side items, "
        else "Carousel shows one child per item. `type` picks the layout: multiBrowse, where items vary in size and the edges shrink, or uncontained, where items keep their own width. ") +
            "`itemSpacing` separates the items and `userScrollEnabled` can turn swiping off. It fires OnPageChanged whenever the current item changes, with the new index as incoming data.\n\n" +
            "The demo is a destinations gallery: each slide is a photo with its own caption, so the carousel explains itself and the index line only shows what the trigger delivers.",
        use = listOf("Featured content, such as a gallery or promotions.", "Cards that can be browsed sideways.", "A highlight with a clear focus${if (hero) " (the centered item)" else ""}.", "A strip of pictures."),
        avoid = listOf("Content that must be seen all at once.", "Many small controls: Row or LazyRow.", "Long text slides.", "Navigation between screens: Tabs."),
        mainDemo = { carousel("${p}_try") },
        useCases = listOf(
            ShowroomUseCase(
                title = "A destinations gallery",
                scenario = "Six destinations, each a photo with its name and its trail. Swiping updates the line under the carousel with the current index, which starts at 0 so the line is never blank, and follows every swipe in either direction.",
                code = """
                    $name(
                        style = { size(width = fillHorizontally(), height = fixedVertically(200)) },
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onPageChanged(OnPageChangedEventTrigger.Direction.Any),
                                updates = { update("gallery_line", mappedIncomingTileUpdateData("text" to "Current index: <||>")) }
                            )
                        }
                    ) { /* one Box per destination: photo and caption */ }
                """,
                demo = {
                    carousel("${p}_use") {
                        UpdateTiles(
                            trigger = EventTriggers.onPageChanged(OnPageChangedEventTrigger.Direction.Any),
                            updates = { update("${p}_line", mappedIncomingTileUpdateData("text" to "Current index (starts at 0): <||>")) }
                        )
                    }
                    pagerControls("${p}_use")
                    SimpleText(id = "${p}_line", text = "Current index (starts at 0): 0", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                }
            ),
        ),
        related = listOf(
            tileRelation(if (hero) "Carousel" else "HorizontalCenteredHeroCarousel", "The other carousel"),
            tileRelation("Pager", "Full-width pages"),
            tileRelation("LazyRow", "A plain scrolling row"),
            tileRelation("Card", "A typical slide"),
            eventRelation("UpdateTiles", "React to OnPageChanged"),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "OnPageChanged fires once per matching direction when the current item changes. Direction.Any always matches."),
            ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Each slide fills its cell, so give the carousel a fixed height."),
        ),
        replacesVariations = !hero,
        variations = if (hero) null else {
            {
                ShowroomSubheadingLocal("type")
                ShowroomDemoCardLocal("uncontained(itemWidth = 200): items keep their own width") {
                    Carousel(type = uncontained(itemWidth = 200), itemSpacing = 12, style = { size(width = fillHorizontally(), height = fixedVertically(160)) }) { slides() }
                }
            }
        },
    )
}

private fun TileSchemaBuilderScope.dots(prefix: String, count: Int) {
    Row(arrangement = arrangeToCenter(), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
        Row(arrangement = arrangeHorizontallySpacedBy(8)) {
            repeat(count) { i ->
                Box(alignment = alignToCenter(), style = { size(width = fixedHorizontally(24), height = fixedVertically(8)) }) {
                    Box(style = { size(width = fixedHorizontally(8), height = fixedVertically(8)); background(color(themeColorOutlineVariant())); clip(circleShape()) }) { }
                    Box(id = "${prefix}_dot_$i", visibility = if (i == 0) dev.catbit.mosaic.server.builder.tile.visible() else gone(), style = { size(width = fixedHorizontally(24), height = fixedVertically(8)); background(color(themeColorPrimary())); clip(circleShape()) }) { }
                }
            }
        }
    }
}

private fun EventSchemaBuilderScope.onPageIndex(index: Int, events: EventSchemaBuilderScope.() -> Unit) {
    EvaluateData(
        trigger = EventTriggers.onPageChanged(OnPageChangedEventTrigger.Direction.Any),
        expression = incomingData().isEqualsTo(index),
        events = events
    )
}

private fun pagerEditorial(vertical: Boolean): ShowroomEditorial {
    val name = if (vertical) "VerticalPager" else "Pager"
    val p = name.lowercase()
    val onboarding = listOf(
        Triple("explore", "Find your next trail", "Browse routes by distance, difficulty and season."),
        Triple("download", "Take it offline", "Save a route and follow it without a connection."),
        Triple("group", "Hike together", "Share your plan and see where everyone is."),
    )
    val tips = listOf("Swipe up for the next tip", "Tap a card to open it", "Pull down to refresh the list")
    fun TileSchemaBuilderScope.pages() {
        if (vertical) {
            tips.forEachIndexed { i, tip ->
                Box(alignment = alignToCenter(), style = { size(width = fillHorizontally(), height = fillVertically()); background(color(listOf(themeColorPrimaryContainer(), themeColorSecondaryContainer(), themeColorTertiaryContainer())[i])); clip(roundedCornerShape(24)) }) {
                    SimpleText(text = tip, typography = typographyTitleMedium(), textAlign = centerTextAlign())
                }
            }
        } else {
            onboarding.forEach { (glyph, title, text) ->
                Box(alignment = alignToCenter(), style = { size(width = fillHorizontally(), height = fillVertically()); background(color(themeColorPrimaryContainer())); clip(roundedCornerShape(28)) }) {
                    Column(alignment = alignHorizontallyToCenter(), arrangement = arrangeVerticallySpacedBy(8), style = { padding(24) }) {
                        Icon(icon = icon(glyph), style = { size(width = fixedHorizontally(48), height = fixedVertically(48)) })
                        SimpleText(text = title, typography = typographyHeadlineSmall(), textAlign = centerTextAlign())
                        SimpleText(text = text, typography = typographyBodyLarge(), color = color(themeColorOnPrimaryContainer()), textAlign = centerTextAlign())
                    }
                }
            }
        }
    }
    val box: StyleSchemaBuilderScope.() -> Unit = { size(width = fillHorizontally(), height = fixedVertically(if (vertical) 120 else 240)) }
    val pagerEvents: EventSchemaBuilderScope.() -> Unit = {
        if (vertical) {
            tips.indices.forEach { i -> onPageIndex(i) { setText(EventTriggers.onSuccess(), "${p}_line", "Tip ${i + 1} of ${tips.size}") } }
        } else {
            onboarding.indices.forEach { i ->
                onPageIndex(i) {
                    patch(EventTriggers.onSuccess(), *onboarding.indices.map { j -> if (j == i) shown("${p}_dot_$j") else hidden("${p}_dot_$j") }.toTypedArray())
                }
            }
        }
    }
    return ShowroomEditorial(
        summary = if (vertical) "Full-extent pages that the user swipes vertically." else "Full-width pages that the user swipes horizontally.",
        overview = "$name shows one child per page and settles on a page after each swipe. `pageSize` is Fill or a fixed size, `pageSpacing` separates pages, `beyondViewportPageCount` keeps neighbours composed, " +
            "`reverseLayout` flips the order and `userScrollEnabled` can turn swiping off. It fires OnPageChanged each time the settled page changes, with the new index as incoming data.\n\n" +
            (if (vertical) "The example is a stack of tips: each page is one tip, and the line under it says which tip is showing."
            else "The example is an onboarding. Each page has an icon, a title and a sentence, and the dots under it follow the page, which is the first thing a pager needs and costs one patch per page."),
        use = listOf("Onboarding and intros.", "Equal-weight pages the user swipes through.", "A gallery with one item at a time.", if (vertical) "Story-like feeds." else "Tab content that follows a swipe."),
        avoid = listOf("Content that must be seen together: Column.", "Varied-width items: Carousel.", "Navigation between screens.", "A list of many pages loaded lazily."),
        mainDemo = {
            if (vertical) VerticalPager(id = "${p}_try", style = box) { pages() } else Pager(id = "${p}_try", pageSize = pageFill(), style = box) { pages() }
        },
        useCases = listOf(
            ShowroomUseCase(
                title = if (vertical) "Tips that say which one you are on" else "An onboarding with a page indicator",
                scenario = if (vertical) "Three tips. Each swipe writes Tip n of 3 under the pager, starting at Tip 1 of 3 so the line is never blank, and it follows swipes in both directions. Previous and Next do the same with ScrollPagerTile, for mouse users."
                else "Three pages and three dots. The dot of the current page is wide and the others are round. Each swipe moves the wide dot, starting on the first page, and it follows swipes and the Previous and Next buttons in both directions. Swiping needs touch; with a mouse use the buttons, which send ScrollPagerTile.",
                code = """
                    $name(
                        id = "pages",
                        events = {
                            EvaluateData(
                                trigger = EventTriggers.onPageChanged(OnPageChangedEventTrigger.Direction.Any),
                                expression = incomingData().isEqualsTo(1),
                                events = { /* update the line or the dots for page 1 */ }
                            )
                        }
                    ) { /* pages */ }
                """,
                demo = {
                    if (vertical) {
                        VerticalPager(id = "${p}_use", style = box, events = pagerEvents) { pages() }
                        pagerControls("${p}_use")
                        SimpleText(id = "${p}_line", text = "Tip 1 of ${tips.size}", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                    } else {
                        Column(arrangement = arrangeVerticallySpacedBy(12), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                            Pager(id = "${p}_use", pageSize = pageFill(), style = box, events = pagerEvents) { pages() }
                            dots(p, onboarding.size)
                            pagerControls("${p}_use")
                        }
                    }
                }
            ),
        ),
        related = listOf(
            tileRelation(if (vertical) "Pager" else "VerticalPager", "The other axis"),
            tileRelation("Carousel", "Several items in view"),
            tileRelation("Tabs", "Labelled sections"),
            eventRelation("EvaluateData", "Compare the page index"),
            eventRelation("UpdateTiles", "React to OnPageChanged"),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "OnPageChanged fires once per matching direction on every settled page change. Direction.Any always matches, and the incoming data is the new index."),
            ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Each page fills the pager, so give the pager a fixed height."),
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`userScrollEnabled` false stops swiping, and commands addressed to the pager still move it."),
        ),
        replacesVariations = true,
    )
}

private fun pullToRefreshEditorial(): ShowroomEditorial {
    val updates = listOf("Build 482 finished", "Ana commented on the release plan", "Your invoice is ready")
    fun TileSchemaBuilderScope.feed(prefix: String) {
        PullToRefresh(
            id = "${prefix}_ptr",
            isRefreshing = false,
            style = { size(width = fillHorizontally(), height = fixedVertically(200)) },
            events = {
                patch(EventTriggers.onPull(), FieldUpdate("${prefix}_ptr", "isRefreshing", true), FieldUpdate("${prefix}_line", "text", "Refreshing"))
                afterSeconds(EventTriggers.onPull(), 2) { patch(EventTriggers.onTimeFinish(), FieldUpdate("${prefix}_ptr", "isRefreshing", false), FieldUpdate("${prefix}_line", "text", "Up to date")) }
            },
            tiles = {
                LazyColumn(style = { size(width = fillHorizontally(), height = fillVertically()) }) {
                    updates.forEach { u ->
                        Row(arrangement = arrangeHorizontallySpacedBy(12), alignment = alignVerticallyToCenter(), style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 8, vertical = 12) }) {
                            Icon(icon = icon("notifications"))
                            SimpleText(text = u, typography = typographyBodyLarge())
                        }
                    }
                }
            }
        )
        SimpleText(id = "${prefix}_line", text = "Up to date", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
    }
    return ShowroomEditorial(
        summary = "The Material 3 pull-to-refresh box around scrollable content.",
        overview = "PullToRefresh wraps its `tiles` in a pull gesture and shows the refresh indicator while `isRefreshing` is true. The gesture only reports itself: OnPull fires when the user completes a pull, and the " +
            "server decides what to do, which usually means patching `isRefreshing` to true, doing the work and then ending it, with a StopRefreshing event or a patch back to false. `threshold` sets how far the user must pull, " +
            "`enabled` turns the gesture off and `indicator` replaces the spinner.\n\nThe gesture is a touch gesture. On a phone, or in a browser with touch emulation, drag the list down. With a mouse on a desktop or a wide web window " +
            "it does not trigger, so the demos below also have a Refresh button that runs the same flow, patching `isRefreshing` by hand. Real screens should offer a refresh button too wherever a mouse is possible.",
        use = listOf("A list that can be refreshed by the user on a touch device.", "A screen that reloads from the server.", "A refresh with its own indicator.", "A gesture that can be disabled while busy."),
        avoid = listOf("Desktop-only screens: the gesture needs touch, offer a button.", "Content that is not scrollable: there is nothing to pull.", "A refresh with no end.", "Automatic polling: StartTimeLoop."),
        mainDemo = {
            feed("ptr_try")
            Row(arrangement = arrangeHorizontallySpacedBy(8)) {
                Button(
                    text = "Refresh",
                    buttonType = outlinedButton(),
                    events = {
                        patch(EventTriggers.onClick(), FieldUpdate("ptr_try_ptr", "isRefreshing", true), FieldUpdate("ptr_try_line", "text", "Refreshing"))
                        afterSeconds(EventTriggers.onClick(), 2) { patch(EventTriggers.onTimeFinish(), FieldUpdate("ptr_try_ptr", "isRefreshing", false), FieldUpdate("ptr_try_line", "text", "Up to date")) }
                    }
                )
            }
        },
        useCases = listOf(
            ShowroomUseCase(
                title = "A notifications feed that always finishes refreshing",
                scenario = "Pulling the list down on a touch device, or pressing Refresh, shows the indicator and the line Refreshing. Two seconds later the indicator stops and the line says Up to date, so the refresh always ends. " +
                    "Reset ends a refresh that is running and puts the line back.",
                code = """
                    PullToRefresh(
                        id = "feed_ptr",
                        events = {
                            UpdateTiles(trigger = EventTriggers.onPull(), updates = { update("feed_ptr", inlineTileUpdateData("isRefreshing" to true)) })
                            StartCountdownTimer(
                                trigger = EventTriggers.onPull(),
                                timerData = seconds(initial = 2, step = 1),
                                events = { StopRefreshing(trigger = EventTriggers.onTimeFinish(), tileId = "feed_ptr") }
                            )
                        },
                        tiles = { LazyColumn { /* rows */ } }
                    )
                """,
                demo = {
                    feed("ptr_use")
                    Row(arrangement = arrangeHorizontallySpacedBy(8)) {
                        Button(
                            text = "Refresh",
                            buttonType = outlinedButton(),
                            events = {
                                patch(EventTriggers.onClick(), FieldUpdate("ptr_use_ptr", "isRefreshing", true), FieldUpdate("ptr_use_line", "text", "Refreshing"))
                                afterSeconds(EventTriggers.onClick(), 2) { patch(EventTriggers.onTimeFinish(), FieldUpdate("ptr_use_ptr", "isRefreshing", false), FieldUpdate("ptr_use_line", "text", "Up to date")) }
                            }
                        )
                        Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("ptr_use_ptr", "isRefreshing", false), FieldUpdate("ptr_use_line", "text", "Up to date")) })
                    }
                }
            ),
        ),
        related = listOf(
            tileRelation("LazyColumn", "The usual content"),
            tileRelation("Shimmer", "A skeleton while it reloads"),
            eventRelation("StopRefreshing", "End the refresh"),
            eventRelation("StartCountdownTimer", "Simulate the work"),
            eventRelation("GetData", "The real reload"),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "The pull gesture needs touch. With a mouse on desktop or a wide browser window it does not fire, so offer a Refresh button too."),
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The gesture only fires OnPull. The indicator shows only while `isRefreshing` is true, so you must patch it."),
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "Give every path an end: patch `isRefreshing` to false on success and on failure, or the indicator spins forever."),
        ),
        replacesVariations = true,
    )
}

private fun lazyTilesEditorial(): ShowroomEditorial {
    val base = BuildConfig.BASE_URL
    fun TileSchemaBuilderScope.panel(prefix: String, title: String, url: String) {
        Card(kind = outlinedCard(), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
            Column(arrangement = arrangeVerticallySpacedBy(8), style = { size(width = fillHorizontally(), height = wrapVertically()); padding(16) }) {
                Row(arrangement = arrangeHorizontallySpacedBy(8), alignment = alignVerticallyToCenter(), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                    SimpleText(text = title, typography = typographyTitleMedium(), style = { size(width = weightHorizontally(1f), height = wrapVertically()) })
                    SimpleText(id = "${prefix}_line", text = "Waiting", typography = typographyLabelLarge(), color = color(themeColorOnSurfaceVariant()))
                }
                LazyTiles(
                    id = "${prefix}_lt",
                    url = url,
                    style = { size(width = fillHorizontally(), height = wrapVertically()) },
                    placeholderTiles = {
                        Shimmer(style = { size(width = fillHorizontally(), height = fixedVertically(240)) }) {
                            Column(arrangement = arrangeVerticallySpacedBy(16), style = { size(width = fillHorizontally(), height = fillVertically()) }) {
                                repeat(3) {
                                    Row(arrangement = arrangeHorizontallySpacedBy(16), alignment = alignVerticallyToCenter()) {
                                        Box(style = { size(width = fixedHorizontally(72), height = fixedVertically(72)); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(16)) }) { }
                                        Column(arrangement = arrangeVerticallySpacedBy(8)) {
                                            Box(style = { size(width = fixedHorizontally(160), height = fixedVertically(14)); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(7)) }) { }
                                            Box(style = { size(width = fixedHorizontally(100), height = fixedVertically(12)); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(6)) }) { }
                                        }
                                    }
                                }
                            }
                        }
                    },
                    failureTiles = {
                        Row(arrangement = arrangeHorizontallySpacedBy(12), alignment = alignVerticallyToCenter(), style = { size(width = fillHorizontally(), height = wrapVertically()); padding(vertical = 8) }) {
                            Icon(icon = icon("cloud_off"))
                            Column(arrangement = arrangeVerticallySpacedBy(2)) {
                                SimpleText(text = "Recommendations are unavailable", typography = typographyTitleSmall())
                                SimpleText(text = "The server returned an error. Try again later.", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                            }
                        }
                    },
                    events = {
                        setText(EventTriggers.onLoadTilesStart(), "${prefix}_line", "Loading")
                        setText(EventTriggers.onLoadTilesSuccess(), "${prefix}_line", "Loaded")
                        setText(EventTriggers.onLoadTilesFailure(), "${prefix}_line", "Failed")
                    }
                )
            }
        }
    }
    return ShowroomEditorial(
        summary = "A column whose content is fetched from a URL when it is displayed.",
        overview = "LazyTiles issues its own request when it is displayed, outside the event pipeline, and renders the tiles the endpoint returns. While the request runs it draws `placeholderTiles`, and if the request or " +
            "the decoding fails it draws `failureTiles`. `method`, `body` and `headers` shape the request. It fires OnLoadTilesStart before the request and then exactly one of OnLoadTilesSuccess or OnLoadTilesFailure.\n\n" +
            "The point of the tile is a region of a screen that loads on its own: recommendations, a feed, a panel that is expensive to build. The examples point at a real endpoint of this sample server, the second one asks it to fail, " +
            "so both outcomes are visible, each with a skeleton while it waits.",
        use = listOf("A region that loads after the screen is shown.", "A panel that is expensive to build.", "Content personalised by the request.", "A section that can fail without breaking the screen."),
        avoid = listOf("The first content of a screen: send it with the screen.", "Data that other tiles need: GetData.", "Content that must be refreshed often: events.", "A failure with no failureTiles."),
        mainDemo = { panel("lt_try", "Recommended trails", "$base/lazy-tiles/recommendations") },
        useCases = listOf(
            ShowroomUseCase(
                title = "A recommendations panel that handles success and failure",
                scenario = "Two panels, one with the working endpoint and one with the same endpoint asked to fail. Each shows a skeleton while it loads, then either the list of trails with photos or a clear message with an icon, and the label " +
                    "at the top right of each card follows the triggers: Loading, then Loaded or Failed.",
                code = """
                    LazyTiles(
                        url = "${'$'}base/lazy-tiles/recommendations",
                        placeholderTiles = { Shimmer { /* skeleton rows */ } },
                        failureTiles = { Row { Icon(icon = icon("cloud_off")); SimpleText(text = "Recommendations are unavailable") } },
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onLoadTilesFailure(),
                                updates = { update("status", inlineTileUpdateData("text" to "Failed")) }
                            )
                        }
                    )
                """,
                demo = {
                    Column(arrangement = arrangeVerticallySpacedBy(16), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
                        panel("lt_ok", "Works", "$base/lazy-tiles/recommendations")
                        panel("lt_bad", "Server error", "$base/lazy-tiles/recommendations?fail=true")
                    }
                }
            ),
        ),
        related = listOf(
            tileRelation("Shimmer", "A skeleton as the placeholder"),
            tileRelation("Column", "What it renders into"),
            eventRelation("SendNetworkRequest", "The event-based request"),
            eventRelation("GetData", "Data other tiles can read"),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "It is the only tile that makes its own network call. The three load triggers are the only way to react to it."),
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "An empty `failureTiles` leaves a blank region when the request fails. Always give the user something to read."),
            ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Use a Shimmer skeleton shaped like the result as the placeholder, so the layout does not jump when it arrives."),
        ),
        replacesVariations = true,
    )
}

private enum class GridKind(val tile: String, val vertical: Boolean, val staggered: Boolean) {
    VERTICAL("LazyVerticalGrid", true, false),
    HORIZONTAL("LazyHorizontalGrid", false, false),
    VERTICAL_STAGGERED("LazyVerticalStaggeredGrid", true, true),
    HORIZONTAL_STAGGERED("LazyHorizontalStaggeredGrid", false, true),
}

private fun gridFamilyEditorial(kind: GridKind): ShowroomEditorial {
    val p = kind.tile.lowercase()
    val count = 18
    fun TileSchemaBuilderScope.cell(index: Int, tappable: Boolean) {
        val place = places[index % places.size]
        val extent = listOf(120, 180, 150)[index % 3]
        photo(
            photoId = 10 + index,
            width = 240,
            height = 240,
            description = place.name,
            style = {
                if (kind.vertical) size(width = fillHorizontally(), height = fixedVertically(if (kind.staggered) extent else 132))
                else size(width = fixedHorizontally(if (kind.staggered) extent + 40 else 168), height = fillVertically())
                clip(roundedCornerShape(16))
            },
            events = { if (tappable) toast(EventTriggers.onClick(), "Opening ${place.name}") }
        )
    }
    val axis = if (kind.vertical) "columns" else "rows"
    val box: StyleSchemaBuilderScope.() -> Unit = { size(width = fillHorizontally(), height = fixedVertically(if (kind.vertical) 360 else 280)) }
    fun TileSchemaBuilderScope.grid(id: String, tappable: Boolean) {
        val content: TileSchemaBuilderScope.() -> Unit = { repeat(count) { cell(it, tappable) } }
        val cells = if (kind.vertical) adaptiveGridCells(160) else fixedGridCells(2)
        when (kind) {
            GridKind.VERTICAL -> LazyVerticalGrid(id = id, columns = cells, verticalSpacing = 12, horizontalSpacing = 12, style = box, tiles = content)
            GridKind.HORIZONTAL -> LazyHorizontalGrid(id = id, rows = cells, verticalSpacing = 12, horizontalSpacing = 12, style = box, tiles = content)
            GridKind.VERTICAL_STAGGERED -> LazyVerticalStaggeredGrid(id = id, columns = cells, verticalSpacing = 12, horizontalSpacing = 12, style = box, tiles = content)
            GridKind.HORIZONTAL_STAGGERED -> LazyHorizontalStaggeredGrid(id = id, rows = cells, verticalSpacing = 12, horizontalSpacing = 12, style = box, tiles = content)
        }
    }
    return ShowroomEditorial(
        summary = "A virtualized ${if (kind.staggered) "staggered " else ""}grid that scrolls ${if (kind.vertical) "vertically" else "horizontally"}.",
        overview = "${kind.tile} composes only the visible children, one per cell, and divides the cross axis with `$axis`, built with `fixedGridCells`, `adaptiveGridCells` or `fixedSizeGridCells`. " +
            (if (kind.staggered) "Items keep their own ${if (kind.vertical) "height" else "width"}, so ${if (kind.vertical) "columns" else "rows"} are not aligned. " else "Every cell has the same size along the cross axis. ") +
            "`verticalSpacing` and `horizontalSpacing` separate the cells, `reverseLayout` flips the order, `userScrollEnabled` can turn scrolling off and `filterChildrenByTerm` filters by `searchableTerms`.\n\n" +
            "The example is a photo gallery of eighteen pictures." + if (kind.vertical && !kind.staggered) " It uses adaptive cells, so the number of columns grows with the window." else "",
        use = listOf("Galleries and product grids.", "Many equal items in a compact area.", "A grid whose items may differ in size${if (kind.staggered) " (this one)" else ": the staggered grids"}.", "A filtered collection."),
        avoid = listOf("A handful of known cells: Grid.", "A single column: LazyColumn.", "Wrapping chips: FlowRow.", "Anything with no scroll."),
        mainDemo = { grid("${p}_try", false) },
        useCases = listOf(
            ShowroomUseCase(
                title = "A photo gallery that opens a photo",
                scenario = "Eighteen pictures in a fixed-height grid. Tapping one shows a message with the place it opened, a message that disappears on its own, so there is no state to reset and tapping the same photo again just shows it again.",
                code = """
                    ${kind.tile}(
                        $axis = ${if (kind.vertical) "adaptiveGridCells(160)" else "fixedGridCells(2)"},
                        verticalSpacing = 12,
                        horizontalSpacing = 12,
                        style = { size(width = fillHorizontally(), height = fixedVertically(${if (kind.vertical) 360 else 280})) }
                    ) {
                        AsyncImage(
                            model = urlImageModel(url),
                            events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Opening the photo") }
                        )
                    }
                """,
                demo = { grid("${p}_use", true) }
            ),
        ),
        related = listOf(
            tileRelation(if (kind.vertical) "LazyHorizontalGrid" else "LazyVerticalGrid", "The other axis"),
            tileRelation(if (kind.staggered) "LazyVerticalGrid" else "LazyVerticalStaggeredGrid", if (kind.staggered) "Aligned cells" else "Cells of different sizes"),
            tileRelation("Grid", "A small, known grid"),
            tileRelation("AsyncImage", "The cells"),
            eventRelation("DisplaySnackbar", "Feedback on a tap"),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "Only visible cells are composed. Give each child a stable `id`."),
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "A lazy grid needs a bounded size on its scroll axis. Inside a scrolling page, give it a fixed height."),
            ShowroomCalloutContent(ShowroomCalloutKind.TIP, "`adaptiveGridCells` fits as many cells as the minimum size allows, which is the responsive choice for wide windows."),
        ),
        replacesVariations = true,
    )
}
