package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnPageChangedEventTrigger
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.scroll.column.ScrollColumn
import dev.catbit.mosaic.server.builder.event.builders.scroll.column.scrollColumnTo
import dev.catbit.mosaic.server.builder.event.builders.scroll.column.scrollColumnToBottom
import dev.catbit.mosaic.server.builder.event.builders.scroll.column.scrollColumnToTop
import dev.catbit.mosaic.server.builder.event.builders.scroll.pager.ScrollPager
import dev.catbit.mosaic.server.builder.event.builders.scroll.pager.scrollPageToBegin
import dev.catbit.mosaic.server.builder.event.builders.scroll.pager.scrollPageToEnd
import dev.catbit.mosaic.server.builder.event.builders.scroll.pager.scrollPageToNextPage
import dev.catbit.mosaic.server.builder.event.builders.scroll.pager.scrollPageToPreviousPage
import dev.catbit.mosaic.server.builder.event.builders.scroll.row.ScrollRow
import dev.catbit.mosaic.server.builder.event.builders.scroll.row.scrollRowTo
import dev.catbit.mosaic.server.builder.event.builders.scroll.row.scrollRowToEnd
import dev.catbit.mosaic.server.builder.event.builders.scroll.row.scrollRowToStart
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToCenter
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Carousel
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.HorizontalCenteredHeroCarousel
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyColumn
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyRow
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Pager
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.grouping.VerticalPager
import dev.catbit.mosaic.server.builder.tile.builders.grouping.multiBrowse
import dev.catbit.mosaic.server.builder.tile.builders.grouping.pageFill
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

internal fun scrollEventsEditorial() = mapOf(
    "ScrollColumnTile" to scrollListEditorial(vertical = true),
    "ScrollRowTile" to scrollListEditorial(vertical = false),
    "ScrollPagerTile" to scrollPagerEditorial(),
)

private sealed interface Target {
    data object Start : Target
    data object End : Target
    data class To(val position: Int) : Target
}

private fun EventSchemaBuilderScope.scroll(
    vertical: Boolean,
    tileId: String,
    target: Target,
    smoothly: Boolean = true,
    onDone: String,
    resultId: String?,
) {
    val trigger = EventTriggers.onClick()
    val events: EventSchemaBuilderScope.() -> Unit = { if (resultId != null) setText(EventTriggers.onSuccess(), resultId, onDone) }
    if (vertical) {
        ScrollColumn(
            trigger = trigger,
            tileId = tileId,
            where = when (target) {
                Target.Start -> scrollColumnToTop()
                Target.End -> scrollColumnToBottom()
                is Target.To -> scrollColumnTo(target.position)
            },
            smoothly = smoothly,
            events = events
        )
    } else {
        ScrollRow(
            trigger = trigger,
            tileId = tileId,
            where = when (target) {
                Target.Start -> scrollRowToStart()
                Target.End -> scrollRowToEnd()
                is Target.To -> scrollRowTo(target.position)
            },
            smoothly = smoothly,
            events = events
        )
    }
}

private fun TileSchemaBuilderScope.cell(index: Int, vertical: Boolean) {
    if (vertical) {
        Row(
            alignment = alignVerticallyToCenter(),
            style = {
                size(width = fillHorizontally(), height = fixedVertically(48))
                padding(horizontal = 16)
                clip(roundedCornerShape(12))
                background(color(themeColorSurfaceContainerHighest()))
            }
        ) { SimpleText(text = "Item $index", typography = typographyBodyMedium()) }
    } else {
        Column(
            alignment = alignHorizontallyToCenter(),
            arrangement = arrangeVerticallySpacedBy(0, alignment = AlignmentSchema.Vertical.Center),
            style = {
                size(width = fixedHorizontally(96), height = fixedVertically(72))
                clip(roundedCornerShape(12))
                background(color(themeColorSurfaceContainerHighest()))
            }
        ) { SimpleText(text = "Item $index", typography = typographyBodyMedium()) }
    }
}

private fun TileSchemaBuilderScope.scroller(id: String, vertical: Boolean, lazy: Boolean, count: Int = 20, scrollable: Boolean = true) {
    val box: dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope.() -> Unit = {
        if (vertical) size(width = fillHorizontally(), height = fixedVertically(150)) else size(width = fillHorizontally(), height = fixedVertically(72))
    }
    if (vertical) {
        if (lazy) LazyColumn(id = id, arrangement = arrangeVerticallySpacedBy(6), style = box) { repeat(count) { cell(it + 1, true) } }
        else Column(id = id, arrangement = arrangeVerticallySpacedBy(6), scrollable = scrollable, style = box) { repeat(count) { cell(it + 1, true) } }
    } else {
        if (lazy) LazyRow(id = id, arrangement = arrangeHorizontallySpacedBy(8), style = box) { repeat(count) { cell(it + 1, false) } }
        else Row(id = id, arrangement = arrangeHorizontallySpacedBy(8), scrollable = scrollable, style = box) { repeat(count) { cell(it + 1, false) } }
    }
}

private fun scrollListEditorial(vertical: Boolean): ShowroomEditorial {
    val name = if (vertical) "ScrollColumn" else "ScrollRow"
    val plain = if (vertical) "Column" else "Row"
    val lazyName = if (vertical) "LazyColumn" else "LazyRow"
    val start = if (vertical) "top" else "start"
    val end = if (vertical) "bottom" else "end"
    val startFn = if (vertical) "scrollColumnToTop()" else "scrollRowToStart()"
    val endFn = if (vertical) "scrollColumnToBottom()" else "scrollRowToEnd()"
    val toFn = if (vertical) "scrollColumnTo" else "scrollRowTo"
    val p = if (vertical) "sc" else "sr"
    val axis = if (vertical) "vertical" else "horizontal"

    fun TileSchemaBuilderScope.buttons(prefix: String, tileId: String, vararg items: Pair<String, Target>, smoothly: Boolean = true) {
        editButtons {
            items.forEachIndexed { index, (label, target) ->
                editButton(label, tonal = index == 0) {
                    scroll(vertical, tileId, target, smoothly, "$label · onSuccess", "${prefix}_result")
                }
            }
        }
    }

    return ShowroomEditorial(
        summary = "Scrolls a $plain or $lazyName to its $start, its $end or a position.",
        overview = "$name sends a scroll command to the $plain or $lazyName with the given `tileId`, over the broadcast channel of the screen the event lives in. `where` is $startFn, $endFn or $toFn(position), and `smoothly` chooses an animated scroll or an immediate jump.\n\n" +
            "The command is fire-and-forget: onSuccess fires right after it was sent, with no data, whether or not a tile with that id exists, whether or not it is scrollable, and whether or not it moved. There is no onFailure.\n\n" +
            "The position of $toFn means two things: a pixel offset in a $plain and a child index in a $lazyName. The demos below put both side by side.",
        use = listOf(
            "A back-to-$start button on a long list.",
            "Jumping to a section of a $axis list.",
            "Bringing the newest item into view after adding it.",
        ),
        avoid = listOf(
            "Knowing whether the scroll happened: the event cannot tell.",
            "A $plain that is not scrollable: the command does nothing there.",
            "Scrolling a tile of another type: use the event of that tile.",
        ),
        mainDemo = {
            editResult("${p}_m")
            buttons("${p}_m", "${p}_m_list", "To the $start" to Target.Start, "To the $end" to Target.End)
            scroller("${p}_m_list", vertical, lazy = false)
        },
        replacesVariations = true,
        propertyGuide = listOf(
            ShowroomPropertyGuide(
                name = "tileId",
                signature = "String · required",
                description = "The id of the $plain or $lazyName to scroll. An id that is on the screen but belongs to something that cannot scroll (a $plain with scrollable = false, or a text) moves nothing, and an id that is not on the screen moves nothing either. All of them fire onSuccess, so check the result line and the lists.",
                demo = {
                    editResult("${p}_i")
                    SimpleText(id = "${p}_i_label", text = "This text tile has the id ${p}_i_label", typography = typographyBodyMedium())
                    fun EventSchemaBuilderScope.backToStart() = scroll(vertical, "${p}_i_list", Target.Start, false, "", null)
                    editButtons {
                        editButton("Its own id") { scroll(vertical, "${p}_i_list", Target.End, true, "Id ${p}_i_list · the first list scrolled to the $end · onSuccess", "${p}_i_result") }
                        editButton("Unknown id", tonal = false) { backToStart(); scroll(vertical, "${p}_i_missing", Target.End, true, "Id ${p}_i_missing, no such tile · the first list stayed at the $start · onSuccess", "${p}_i_result") }
                        editButton("A text tile's id", tonal = false) { backToStart(); scroll(vertical, "${p}_i_label", Target.End, true, "Id ${p}_i_label, a text · the first list stayed at the $start · onSuccess", "${p}_i_result") }
                        editButton("A $plain that does not scroll", tonal = false) { backToStart(); scroll(vertical, "${p}_i_still", Target.End, true, "Id ${p}_i_still, scrollable = false · the second list did not move · onSuccess", "${p}_i_result") }
                        editButton("Back to the $start", tonal = false) { scroll(vertical, "${p}_i_list", Target.Start, false, "First list back to the $start", "${p}_i_result") }
                    }
                    SimpleText(text = "First list, id ${p}_i_list, scrollable", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                    scroller("${p}_i_list", vertical, lazy = false)
                    SimpleText(text = "Second list, id ${p}_i_still, scrollable = false", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                    scroller("${p}_i_still", vertical, lazy = false, scrollable = false)
                },
                code = """
                    $name(trigger = EventTriggers.onClick(), tileId = "list", where = $endFn)

                    $name(trigger = EventTriggers.onClick(), tileId = "no-such-tile", where = $endFn)
                """.trimIndent()
            ),
            ShowroomPropertyGuide(
                name = "where: $start and $end",
                signature = "$startFn · $endFn",
                description = "Both work the same on a $plain and on a $lazyName. In a $lazyName the $end goes to the last child.",
                demo = {
                    editResult("${p}_w")
                    buttons("${p}_w", "${p}_w_plain", "To the $start" to Target.Start, "To the $end" to Target.End)
                    SimpleText(text = plain, typography = typographyTitleMedium())
                    scroller("${p}_w_plain", vertical, lazy = false)
                    editButtons {
                        editButton("$lazyName to the $start") { scroll(vertical, "${p}_w_lazy", Target.Start, true, "$lazyName to the $start · onSuccess", "${p}_w_result") }
                        editButton("$lazyName to the $end", tonal = false) { scroll(vertical, "${p}_w_lazy", Target.End, true, "$lazyName to the $end · onSuccess", "${p}_w_result") }
                    }
                    SimpleText(text = lazyName, typography = typographyTitleMedium())
                    scroller("${p}_w_lazy", vertical, lazy = true)
                },
                code = """
                    $name(trigger = EventTriggers.onClick(), tileId = "list", where = $startFn)

                    $name(trigger = EventTriggers.onClick(), tileId = "list", where = $endFn)
                """.trimIndent()
            ),
            ShowroomPropertyGuide(
                name = "where: $toFn",
                signature = "$toFn(position: Int)",
                description = "A $plain reads the position as a pixel offset and a $lazyName as the index of a child. $toFn(4) moves the $plain by 4 pixels and puts item 5 first in the $lazyName (the index starts at 0 and the items are numbered from 1). $toFn(200) moves the $plain by 200 pixels and takes the $lazyName to its last child, because an index past the end is clamped. Each list has its own button row.",
                demo = {
                    editResult("${p}_t")
                    SimpleText(text = plain, typography = typographyTitleMedium())
                    buttons("${p}_t", "${p}_t_plain", "$toFn(4)" to Target.To(4), "$toFn(200)" to Target.To(200), "Back to the $start" to Target.Start)
                    scroller("${p}_t_plain", vertical, lazy = false)
                    SimpleText(text = lazyName, typography = typographyTitleMedium())
                    buttons("${p}_t", "${p}_t_lazy", "$toFn(4)" to Target.To(4), "$toFn(200)" to Target.To(200), "Back to the $start" to Target.Start)
                    scroller("${p}_t_lazy", vertical, lazy = true)
                },
                code = """
                    $name(trigger = EventTriggers.onClick(), tileId = "column", where = $toFn(200))

                    $name(trigger = EventTriggers.onClick(), tileId = "lazy", where = $toFn(4))
                """.trimIndent()
            ),
            ShowroomPropertyGuide(
                name = "smoothly",
                signature = "Boolean · default true",
                description = "true animates the scroll and false jumps to the target at once. Press Animated and the list glides; press Jump and it is there immediately.",
                demo = {
                    editResult("${p}_s")
                    editButtons {
                        editButton("Animated to the $end") { scroll(vertical, "${p}_s_list", Target.End, true, "Animated · onSuccess", "${p}_s_result") }
                        editButton("Jump to the $end", tonal = false) { scroll(vertical, "${p}_s_list", Target.End, false, "Jump · onSuccess", "${p}_s_result") }
                        editButton("Back to the $start", tonal = false) { scroll(vertical, "${p}_s_list", Target.Start, false, "Back to the $start · onSuccess", "${p}_s_result") }
                    }
                    scroller("${p}_s_list", vertical, lazy = true)
                },
                code = """
                    $name(trigger = EventTriggers.onClick(), tileId = "list", where = $endFn)

                    $name(trigger = EventTriggers.onClick(), tileId = "list", where = $endFn, smoothly = false)
                """.trimIndent()
            ),
        ),
        useCases = listOf(
            ShowroomUseCase(
                title = if (vertical) "A back-to-top button" else "A strip that returns to its start",
                scenario = if (vertical) "A long list with a button under it that sends it back to the top, so the user does not drag all the way up." else "A strip of cards with a button that sends it back to the first card.",
                code = """
                    Button(
                        text = "Back to the $start",
                        events = {
                            $name(trigger = EventTriggers.onClick(), tileId = "list", where = $startFn)
                        }
                    )
                """.trimIndent(),
                demo = {
                    editResult("${p}_u1")
                    scroller("${p}_u1_list", vertical, lazy = true, count = 30)
                    editButtons {
                        editButton("Scroll to the $end") { scroll(vertical, "${p}_u1_list", Target.End, true, "Scrolled to the $end · onSuccess", "${p}_u1_result") }
                        editButton("Back to the $start", tonal = false) { scroll(vertical, "${p}_u1_list", Target.Start, true, "Back to the $start · onSuccess", "${p}_u1_result") }
                    }
                }
            ),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "onSuccess fires even when nothing scrolled: the id may be wrong, the tile may not be scrollable, or it may already be at the target."),
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "$toFn(position) is a pixel offset in a $plain and a child index in a $lazyName."),
        ),
        related = listOf(
            tileRelation(lazyName, "Reads the position as an index"),
            tileRelation(plain, "Reads the position as pixels"),
            eventRelation(if (vertical) "ScrollRowTile" else "ScrollColumnTile", "The other axis"),
            eventRelation("ScrollPagerTile", "Pager and Carousel"),
        ),
    )
}

private fun TileSchemaBuilderScope.pageCard(index: Int, count: Int) {
    val tint = when (index % 3) {
        0 -> themeColorPrimaryContainer()
        1 -> themeColorSecondaryContainer()
        else -> themeColorTertiaryContainer()
    }
    Column(
        alignment = alignHorizontallyToCenter(),
        arrangement = arrangeVerticallySpacedBy(0, alignment = AlignmentSchema.Vertical.Center),
        style = { size(width = fillHorizontally(), height = fillVertically()); clip(roundedCornerShape(16)); background(color(tint)) }
    ) {
        SimpleText(text = "Page ${index + 1} of $count", typography = typographyTitleMedium())
    }
}

private enum class PagerKind(val label: String) { PAGER("Pager"), VERTICAL("VerticalPager"), CAROUSEL("Carousel"), HERO("HorizontalCenteredHeroCarousel") }

private fun TileSchemaBuilderScope.paged(kind: PagerKind, id: String, line: String?, count: Int = 5, height: Int = 110, lineLabel: String = "Page index (starts at 0)") {
    val events: EventSchemaBuilderScope.() -> Unit = {
        if (line != null) setTextFromIncoming(EventTriggers.onPageChanged(OnPageChangedEventTrigger.Direction.Any), line, "$lineLabel: <||>")
    }
    val box: dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope.() -> Unit = { size(width = fillHorizontally(), height = fixedVertically(height)) }
    when (kind) {
        PagerKind.PAGER -> Pager(id = id, pageSize = pageFill(), pageSpacing = 8, style = box, events = events) { repeat(count) { pageCard(it, count) } }
        PagerKind.VERTICAL -> VerticalPager(id = id, pageSpacing = 8, style = box, events = events) { repeat(count) { pageCard(it, count) } }
        PagerKind.CAROUSEL -> Carousel(id = id, type = multiBrowse(preferredItemWidth = 200), itemSpacing = 8, style = box, events = events) { repeat(count) { pageCard(it, count) } }
        PagerKind.HERO -> HorizontalCenteredHeroCarousel(id = id, maxItemWidth = 220, itemSpacing = 8, style = box, events = events) { repeat(count) { pageCard(it, count) } }
    }
}

private fun EventSchemaBuilderScope.page(tileId: String, where: dev.catbit.mosaic.core.data.schemas.event.events.scroll.pager.ScrollPagerTileEventSchema.Where, smoothly: Boolean, resultId: String, text: String) {
    ScrollPager(
        trigger = EventTriggers.onClick(),
        tileId = tileId,
        where = where,
        smoothly = smoothly,
        events = { setText(EventTriggers.onSuccess(), resultId, text) }
    )
}

private fun TileSchemaBuilderScope.pageButtons(prefix: String, tileId: String, smoothly: Boolean = true) {
    editButtons {
        editButton("Begin") { page(tileId, scrollPageToBegin(), smoothly, "${prefix}_result", "Begin · onSuccess") }
        editButton("Previous", tonal = false) { page(tileId, scrollPageToPreviousPage(), smoothly, "${prefix}_result", "Previous · onSuccess") }
        editButton("Next", tonal = false) { page(tileId, scrollPageToNextPage(), smoothly, "${prefix}_result", "Next · onSuccess") }
        editButton("End", tonal = false) { page(tileId, scrollPageToEnd(), smoothly, "${prefix}_result", "End · onSuccess") }
    }
}

private fun TileSchemaBuilderScope.pagerWithLine(prefix: String, kind: PagerKind = PagerKind.PAGER) {
    editResult(prefix)
    SimpleText(id = "${prefix}_line", text = "Page index (starts at 0): 0", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
    pageButtons(prefix, "${prefix}_pager")
    paged(kind, "${prefix}_pager", "${prefix}_line")
}

private fun scrollPagerEditorial() = ShowroomEditorial(
    summary = "Moves a Pager or a Carousel to its first, last, next or previous page.",
    overview = "ScrollPager sends a command to the Pager, VerticalPager, Carousel or HorizontalCenteredHeroCarousel with the given `tileId`, over the broadcast channel of the screen the event lives in. `where` is scrollPageToBegin(), scrollPageToEnd(), scrollPageToNextPage() or scrollPageToPreviousPage(), and `smoothly` chooses an animated move or an immediate jump.\n\n" +
        "There is no way to ask for a page by number, only for these four. The target is clamped to the first and the last page, so asking for the next page on the last one, or the previous on the first, does nothing.\n\n" +
        "onSuccess fires right after the command was sent, with no data, whether or not a tile has that id and whether or not the page changed. There is no onFailure. To know which page is showing, listen to OnPageChanged on the pager, as the demos do.",
    use = listOf(
        "Next and Back buttons on an onboarding.",
        "A Skip button that goes straight to the last page.",
        "Moving a carousel from outside it.",
    ),
    avoid = listOf(
        "Jumping to a page by number: there is no such option.",
        "Knowing whether the page changed: use OnPageChanged.",
        "Scrolling a list: ScrollColumn and ScrollRow do that.",
    ),
    mainDemo = { pagerWithLine("sp_m") },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "tileId",
            signature = "String · required",
            description = "The id of the Pager, VerticalPager, Carousel or HorizontalCenteredHeroCarousel to move. An id that is not on the screen, or that belongs to another kind of tile, moves nothing, and onSuccess still fires.",
            demo = {
                editResult("sp_i")
                SimpleText(id = "sp_i_label", text = "This text tile has the id sp_i_label", typography = typographyBodyMedium())
                editButtons {
                    editButton("Its own id") { page("sp_i_pager", scrollPageToNextPage(), true, "sp_i_result", "Id sp_i_pager · the pager moved to the next page · onSuccess") }
                    editButton("Unknown id", tonal = false) { page("sp_i_missing", scrollPageToNextPage(), true, "sp_i_result", "Id sp_i_missing, no such tile · the pager did not move · onSuccess") }
                    editButton("A text tile's id", tonal = false) { page("sp_i_label", scrollPageToNextPage(), true, "sp_i_result", "Id sp_i_label, a text · the pager did not move · onSuccess") }
                    editButton("Back to the beginning", tonal = false) { page("sp_i_pager", scrollPageToBegin(), false, "sp_i_result", "Pager back to the beginning") }
                }
                SimpleText(id = "sp_i_line", text = "Pager sp_i_pager · page index (starts at 0): 0", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                paged(PagerKind.PAGER, "sp_i_pager", "sp_i_line", lineLabel = "Pager sp_i_pager · page index (starts at 0)")
            },
            code = """
                ScrollPager(trigger = EventTriggers.onClick(), tileId = "onboarding", where = scrollPageToNextPage())

                ScrollPager(trigger = EventTriggers.onClick(), tileId = "no-such-tile", where = scrollPageToNextPage())
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "where",
            signature = "scrollPageToBegin() · scrollPageToEnd() · scrollPageToNextPage() · scrollPageToPreviousPage()",
            description = "Begin goes to the first page and End to the last. Next and Previous move by one. The result is clamped, so Previous on the first page and Next on the last leave the pager where it is, and onSuccess fires anyway. Press Previous right away and read the index.",
            demo = { pagerWithLine("sp_w") },
            code = """
                ScrollPager(trigger = EventTriggers.onClick(), tileId = "pages", where = scrollPageToBegin())

                ScrollPager(trigger = EventTriggers.onClick(), tileId = "pages", where = scrollPageToEnd())

                ScrollPager(trigger = EventTriggers.onClick(), tileId = "pages", where = scrollPageToNextPage())

                ScrollPager(trigger = EventTriggers.onClick(), tileId = "pages", where = scrollPageToPreviousPage())
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "smoothly",
            signature = "Boolean · default true",
            description = "true animates the move to the page and false jumps to it. Press Animated to the end and the pages slide by; press Jump to the end and the last page is there at once.",
            demo = {
                editResult("sp_s")
                SimpleText(id = "sp_s_line", text = "Page index (starts at 0): 0", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                editButtons {
                    editButton("Animated to the end") { page("sp_s_pager", scrollPageToEnd(), true, "sp_s_result", "Animated · onSuccess") }
                    editButton("Jump to the end", tonal = false) { page("sp_s_pager", scrollPageToEnd(), false, "sp_s_result", "Jump · onSuccess") }
                    editButton("Jump to the beginning", tonal = false) { page("sp_s_pager", scrollPageToBegin(), false, "sp_s_result", "Back to the beginning · onSuccess") }
                }
                paged(PagerKind.PAGER, "sp_s_pager", "sp_s_line", count = 8)
            },
            code = """
                ScrollPager(trigger = EventTriggers.onClick(), tileId = "pages", where = scrollPageToEnd())

                ScrollPager(trigger = EventTriggers.onClick(), tileId = "pages", where = scrollPageToEnd(), smoothly = false)
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "Which tiles obey",
            signature = "Pager · VerticalPager · Carousel · HorizontalCenteredHeroCarousel",
            description = "The four tiles listen for the same command, each by its own id, and each button here sends four events, one per tile. The two pagers report their new index; each carousel moves until its content ends: with five slides in a wide box a carousel is already near its end, so one Next brings it to the last position and the first slide shows partly out of view. Animated and jump both move all four, because a command addressed to another tile never interrupts the animation of this one.",
            demo = {
                editResult("sp_k")
                editButtons {
                    editButton("Next on all four, animated") {
                        PagerKind.entries.forEach { kind ->
                            ScrollPager(trigger = EventTriggers.onClick(), tileId = "sp_k_${kind.name}", where = scrollPageToNextPage())
                        }
                        setText(EventTriggers.onClick(), "sp_k_result", "Animated Next sent to the four tiles")
                    }
                    editButton("Next on all four, jump", tonal = false) {
                        PagerKind.entries.forEach { kind ->
                            ScrollPager(trigger = EventTriggers.onClick(), tileId = "sp_k_${kind.name}", where = scrollPageToNextPage(), smoothly = false)
                        }
                        setText(EventTriggers.onClick(), "sp_k_result", "Jump Next sent to the four tiles")
                    }
                    editButton("Back to the beginning", tonal = false) {
                        PagerKind.entries.forEach { kind ->
                            ScrollPager(trigger = EventTriggers.onClick(), tileId = "sp_k_${kind.name}", where = scrollPageToBegin(), smoothly = false)
                        }
                        setText(EventTriggers.onClick(), "sp_k_result", "Begin sent to the four tiles")
                    }
                }
                PagerKind.entries.forEach { kind ->
                    val indexed = kind == PagerKind.PAGER || kind == PagerKind.VERTICAL
                    SimpleText(id = "sp_k_${kind.name}_line", text = if (indexed) "${kind.label} · page index (starts at 0): 0" else kind.label, typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                    paged(kind, "sp_k_${kind.name}", if (indexed) "sp_k_${kind.name}_line" else null, height = 90, lineLabel = "${kind.label} · page index (starts at 0)")
                }
            },
            code = """
                ScrollPager(trigger = EventTriggers.onClick(), tileId = "pager", where = scrollPageToNextPage())

                ScrollPager(trigger = EventTriggers.onClick(), tileId = "carousel", where = scrollPageToNextPage())
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "An onboarding with Next and Skip",
            scenario = "Five pages, a Next button that moves one page and a Skip that goes to the last page. On the last page Next does nothing, as the pager clamps it.",
            code = """
                Button(
                    text = "Next",
                    events = { ScrollPager(trigger = EventTriggers.onClick(), tileId = "onboarding", where = scrollPageToNextPage()) }
                )
                Button(
                    text = "Skip",
                    events = { ScrollPager(trigger = EventTriggers.onClick(), tileId = "onboarding", where = scrollPageToEnd()) }
                )
            """.trimIndent(),
            demo = {
                editResult("sp_u1")
                SimpleText(id = "sp_u1_line", text = "Page index (starts at 0): 0", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                editButtons {
                    editButton("Next") { page("sp_u1_pager", scrollPageToNextPage(), true, "sp_u1_result", "Next · onSuccess") }
                    editButton("Skip", tonal = false) { page("sp_u1_pager", scrollPageToEnd(), true, "sp_u1_result", "Skip · onSuccess") }
                    editButton("Start again", tonal = false) { page("sp_u1_pager", scrollPageToBegin(), false, "sp_u1_result", "Start again · onSuccess") }
                }
                paged(PagerKind.PAGER, "sp_u1_pager", "sp_u1_line")
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "onSuccess fires even when the page did not change. Listen to OnPageChanged on the pager to know where it is."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "There is no option for a page by number, only begin, end, next and previous."),
    ),
    related = listOf(
        tileRelation("Pager", "A horizontal pager"),
        tileRelation("VerticalPager", "A vertical pager"),
        tileRelation("Carousel", "A carousel"),
        eventRelation("ScrollColumnTile", "Lists"),
    ),
)
