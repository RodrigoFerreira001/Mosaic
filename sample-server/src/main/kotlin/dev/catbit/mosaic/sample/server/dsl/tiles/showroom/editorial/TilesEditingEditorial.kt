package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.event.builders.tiles.AddTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.RemoveTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.ReplaceTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.WipeTiles
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.tiles.insertAtStart
import dev.catbit.mosaic.server.builder.event.builders.tiles.insertAfterTile
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun tilesEditingEventsEditorial() = mapOf(
    "AddTiles" to addTilesEditorial(),
    "RemoveTiles" to removeTilesEditorial(),
    "ReplaceTiles" to replaceTilesEditorial(),
    "WipeTiles" to wipeTilesEditorial(),
)

private fun addTilesEditorial() = ShowroomEditorial(
    summary = "Inserts new tiles into a container, at the start, the end, around a tile or at an index, without rebuilding the screen.",
    overview = "AddTiles grows a container that is already on screen. The event names the container by id, carries the tiles to insert and a position, and the client builds them and inserts them into the container's list of children. " +
        "Nothing else on the screen is touched, so a scrolled list stays where it is and a typed field keeps its text.\n\n" +
        "The tiles are part of the event, so they are fixed when the screen is built. It is the move for content that already exists on the server and appears on a user action, such as a banner, the next page of a list or a confirmation row.",
    use = listOf(
        "A list grows after a user action: the next page appended at the end, a new row after a save.",
        "A banner, hint or error row has to appear above or beside existing content.",
        "A step of a flow reveals the next block under the one that was just completed.",
        "A tile has to land at an exact place, before or after a sibling that is identified by its id.",
    ),
    avoid = listOf(
        "The tile already exists and only needs to appear: keep it in the screen and flip its visibility with UpdateTiles.",
        "You want to replace a whole region: use ReplaceTiles, which swaps every child in one move.",
        "You need different content on each press from the same event: the tiles are fixed in the event, so send them from the server instead.",
    ),
    mainDemo = {
        editList("amd", listOf("a", "b", "c"))
        editResult("amd")
        editButtons {
            editButton("Add at the end") {
                AddTiles(
                    trigger = EventTriggers.onClick(),
                    groupingTileId = "amd_list",
                    events = editOutcome("amd"),
                    tiles = { SimpleText(id = "amd_end", text = "New at the end", typography = typographyBodyMedium(), style = editFull) }
                )
            }
            editButton("Add at the start") {
                AddTiles(
                    trigger = EventTriggers.onClick(),
                    groupingTileId = "amd_list",
                    position = insertAtStart(),
                    events = editOutcome("amd"),
                    tiles = { SimpleText(id = "amd_start", text = "New at the start", typography = typographyBodyMedium(), style = editFull) }
                )
            }
            editReset("amd", listOf("a", "b", "c"))
        }
    },
    replacesVariations = true,
    propertyGuide = addTilesGuide(),
    useCases = listOf(loadMoreUseCase(), bannerUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Ids are not checked. Adding a tile whose id already exists leaves two tiles with that id, and later events that target the id reach only the first one."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires when the tiles were inserted, with no data. onFailure fires when no tile has the groupingTileId, carrying the exception, and the error is logged."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "A position that cannot be satisfied does not fail: a missing reference tile or an index out of range falls back to the end, or to the start for a negative index, and onSuccess still fires."
        ),
    ),
    related = listOf(
        eventRelation("RemoveTiles", "Remove chosen children"),
        eventRelation("ReplaceTiles", "Swap every child at once"),
        eventRelation("WipeTiles", "Empty the container"),
        eventRelation("UpdateTiles", "Change a tile that already exists"),
        tileRelation("Column", "The usual container to grow"),
    ),
)

private fun loadMoreUseCase() = ShowroomUseCase(
    title = "Load more: append rows and retire the button",
    scenario = "A list ends with a Load more button. Pressing it appends two rows at the end of the list and removes the button itself, so the list ends where the data ends.",
    code = """
        Button(
            id = "more",
            text = "Load more",
            events = {
                AddTiles(
                    trigger = EventTriggers.onClick(),
                    groupingTileId = "list",
                    tiles = {
                        SimpleText(id = "row4", text = "Item d")
                        SimpleText(id = "row5", text = "Item e")
                    },
                    events = {
                        RemoveTiles(
                            trigger = EventTriggers.onSuccess(),
                            groupingTileId = "page",
                            tileIds = listOf("more")
                        )
                    }
                )
            }
        )
    """,
    demo = {
        Column(id = "lm_outer", arrangement = arrangeVerticallySpacedBy(8), style = editFull) {
            Column(id = "lm_page", arrangement = arrangeVerticallySpacedBy(8), style = editFull) { loadMorePage() }
            editButton("Reset", tonal = false) {
                ReplaceTiles(trigger = EventTriggers.onClick(), groupingTileId = "lm_page", tiles = { loadMorePage() })
            }
        }
    }
)

private fun TileSchemaBuilderScope.loadMorePage() {
    editList("lm", listOf("a", "b", "c"))
    Button(
        id = "lm_more",
        text = "Load more",
        events = {
            AddTiles(
                trigger = EventTriggers.onClick(),
                groupingTileId = "lm_list",
                tiles = {
                    SimpleText(id = "lm_d", text = "Item d", typography = typographyBodyMedium(), style = editFull)
                    SimpleText(id = "lm_e", text = "Item e", typography = typographyBodyMedium(), style = editFull)
                },
                events = {
                    RemoveTiles(trigger = EventTriggers.onSuccess(), groupingTileId = "lm_page", tileIds = listOf("lm_more"))
                }
            )
        }
    )
}

private fun bannerUseCase() = ShowroomUseCase(
    title = "A warning banner that appears above the content",
    scenario = "A check fails and a banner has to appear at the top of the form without moving anything else. AddTiles inserts it at the start; a second press adds a second banner, which is why the real flow removes it first or guards the event.",
    code = """
        AddTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "form",
            position = insertAtStart(),
            tiles = { SimpleText(id = "banner", text = "Check the fields in red") }
        )
    """,
    demo = {
        editList("bn", listOf("name", "email"))
        editButtons {
            editButton("Run the check") {
                AddTiles(
                    trigger = EventTriggers.onClick(),
                    groupingTileId = "bn_list",
                    position = insertAtStart(),
                    tiles = { SimpleText(id = "bn_banner", text = "Check the fields in red", typography = typographyBodyMedium(), style = editFull) }
                )
            }
            editReset("bn", listOf("name", "email"))
        }
    }
)

private val chips = listOf("a", "b", "c")

private fun removeTilesEditorial() = ShowroomEditorial(
    summary = "Removes chosen children from a container, by id, without rebuilding the screen.",
    overview = "RemoveTiles takes a container and a list of ids, and removes the children of that container whose id is in the list. The rest of the screen is untouched, so what the user typed elsewhere stays.\n\n" +
        "It looks only at the direct children of the container you name. That is what makes it precise, and it is also the usual reason for a removal that seems to do nothing: the id belongs to a tile that sits one level deeper.",
    use = listOf(
        "A row, card or banner has to disappear after a user action, such as dismiss or delete.",
        "Several items have to go at once, for example everything that was marked as done.",
        "A temporary tile, such as a Load more button or a hint, has to leave after it served its purpose.",
    ),
    avoid = listOf(
        "You want to empty the container: use WipeTiles, which needs no ids.",
        "You want to swap the content for other tiles: use ReplaceTiles.",
        "You only want to hide the tile and show it again later: keep it and change its visibility with UpdateTiles.",
    ),
    mainDemo = {
        editList("rmd", abcd)
        editResult("rmd")
        editButtons {
            editButton("Remove b") {
                RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "rmd_list", tileIds = listOf("rmd_b"), events = editOutcome("rmd"))
            }
            editButton("Remove a and d") {
                RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "rmd_list", tileIds = listOf("rmd_a", "rmd_d"), events = editOutcome("rmd"))
            }
            editReset("rmd", abcd)
        }
    },
    replacesVariations = true,
    propertyGuide = removeTilesGuide(),
    useCases = listOf(dismissCardUseCase(), clearDoneUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Only the direct children of groupingTileId are searched. An id that belongs to a tile nested deeper is ignored, with no error, so onSuccess fires and nothing is removed."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires when the removal ran, even if no id matched, with no data. onFailure fires only when no tile has the groupingTileId, carrying the exception, and the error is logged. A tile with that id that has no children, such as a text or a button, is not a failure: nothing changes and onSuccess fires."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "A tile can remove itself: put the RemoveTiles in its own events and name its parent as the groupingTileId."
        ),
    ),
    related = listOf(
        eventRelation("AddTiles", "Insert new children"),
        eventRelation("ReplaceTiles", "Swap every child at once"),
        eventRelation("WipeTiles", "Empty the container"),
        eventRelation("UpdateTiles", "Hide a tile without removing it"),
        tileRelation("Column", "The usual container"),
    ),
)

private fun dismissCardUseCase() = ShowroomUseCase(
    title = "Dismiss a card from a feed",
    scenario = "Each card has its own Dismiss button. The button removes its own card from the feed, using the feed as the groupingTileId and the card id as the only id, and the cards below move up.",
    code = """
        Column(id = "feed") {
            Column(id = "card1") {
                SimpleText(text = "Card 1")
                Button(
                    text = "Dismiss",
                    events = {
                        RemoveTiles(
                            trigger = EventTriggers.onClick(),
                            groupingTileId = "feed",
                            tileIds = listOf("card1")
                        )
                    }
                )
            }
        }
    """,
    demo = {
        editListOf("dc") { dismissCards() }
        editButton("Reset", tonal = false) {
            ReplaceTiles(trigger = EventTriggers.onClick(), groupingTileId = "dc_list", tiles = { dismissCards() })
        }
    }
)

private fun TileSchemaBuilderScope.dismissCards() {
    listOf("1", "2", "3").forEach { n ->
        Column(id = "dc_card$n", style = editFull) {
            SimpleText(id = "dc_text$n", text = "Card $n", typography = typographyBodyMedium(), style = editFull)
            editButton("Dismiss", tonal = false) {
                RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "dc_list", tileIds = listOf("dc_card$n"))
            }
        }
    }
}

private fun clearDoneUseCase() = ShowroomUseCase(
    title = "Clear everything that is done, in one move",
    scenario = "A task list where some tasks are done. Clear done removes all the finished tasks with a single event and a list of ids, so the list updates once.",
    code = """
        RemoveTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "tasks",
            tileIds = listOf("task1", "task3")
        )
    """,
    demo = {
        editListOf("cd") { tasks() }
        editResult("cd")
        editButtons {
            editButton("Clear done") {
                RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "cd_list", tileIds = listOf("cd_t1", "cd_t3"), events = editOutcome("cd", success = "Done tasks cleared"))
            }
            editButton("Reset", tonal = false) {
                ReplaceTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "cd_list",
                    events = { setText(EventTriggers.onSuccess(), "cd_result", "Nothing sent yet") },
                    tiles = { tasks() }
                )
            }
        }
    }
)

private fun TileSchemaBuilderScope.tasks() {
    listOf("t1" to "Task 1 (done)", "t2" to "Task 2", "t3" to "Task 3 (done)", "t4" to "Task 4").forEach { (id, text) ->
        SimpleText(id = "cd_$id", text = text, typography = typographyBodyMedium(), style = editFull)
    }
}

private fun replaceTilesEditorial() = ShowroomEditorial(
    summary = "Swaps all the children of a container for a new set, in one update.",
    overview = "ReplaceTiles removes every child of a container and inserts the tiles you send in their place, as a single update. The container keeps its id, style and place on the screen, so it is the way to change what a region shows without touching the region.\n\n" +
        "The new tiles are built fresh. A tile with the same id as an old one is a new tile and starts from the schema, so typed text and similar state do not survive a replace.",
    use = listOf(
        "A region changes its whole content: tabs, filters, a list that has been re-ordered.",
        "A screen moves between states such as loading, error and content inside the same container.",
        "A region has to return to its initial content, since the old children are discarded.",
    ),
    avoid = listOf(
        "Only some children change: use AddTiles and RemoveTiles, or UpdateTiles for the fields of one tile.",
        "The user is typing in a field inside the region and has to keep the text: a replace discards it.",
        "You only want the container empty: use WipeTiles.",
    ),
    mainDemo = {
        editList("rmn", listOf("a", "b", "c"))
        editResult("rmn")
        editButtons {
            editButton("Show fruit") {
                ReplaceTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "rmn_list", events = editOutcome("rmn"),
                    tiles = {
                        SimpleText(id = "rmn_f1", text = "Apple", typography = typographyBodyMedium(), style = editFull)
                        SimpleText(id = "rmn_f2", text = "Pear", typography = typographyBodyMedium(), style = editFull)
                    }
                )
            }
            editButton("Show vegetables") {
                ReplaceTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "rmn_list", events = editOutcome("rmn"),
                    tiles = {
                        SimpleText(id = "rmn_v1", text = "Carrot", typography = typographyBodyMedium(), style = editFull)
                        SimpleText(id = "rmn_v2", text = "Leek", typography = typographyBodyMedium(), style = editFull)
                        SimpleText(id = "rmn_v3", text = "Beet", typography = typographyBodyMedium(), style = editFull)
                    }
                )
            }
            editReset("rmn", listOf("a", "b", "c"))
        }
    },
    replacesVariations = true,
    propertyGuide = replaceTilesGuide(),
    useCases = listOf(retryUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "The old children are discarded, not updated. A TextField inside the region loses what the user typed, even when the new tile has the same id."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires when the swap ran, with no data. onFailure fires when no tile has the groupingTileId, carrying the exception, and the error is logged. A tile with that id that has no children, such as a text or a button, is not a failure: nothing changes and onSuccess fires."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Use it as a reset: replacing a region with its own initial tiles returns it to the state it had when the screen was built."
        ),
    ),
    related = listOf(
        eventRelation("AddTiles", "Insert new children"),
        eventRelation("RemoveTiles", "Remove chosen children"),
        eventRelation("WipeTiles", "Empty the container"),
        eventRelation("UpdateTiles", "Change fields of one tile"),
        tileRelation("Column", "The usual container"),
    ),
)

private fun retryUseCase() = ShowroomUseCase(
    title = "Error state with a retry that swaps back to the content",
    scenario = "A region shows an error with a Retry button. Retry replaces the error with the content, and a button simulates the failure so the region can be swapped back. The container never moves, only its children change.",
    code = """
        ReplaceTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "panel",
            tiles = {
                SimpleText(id = "content", text = "Content loaded")
            }
        )
    """,
    demo = {
        editListOf("rt") { retryError() }
        editButton("Simulate a failure", tonal = false) {
            ReplaceTiles(trigger = EventTriggers.onClick(), groupingTileId = "rt_list", tiles = { retryError() })
        }
    }
)

private fun TileSchemaBuilderScope.retryError() {
    SimpleText(id = "rt_msg", text = "Something went wrong", typography = typographyBodyMedium(), style = editFull)
    editButton("Retry") {
        ReplaceTiles(
            trigger = EventTriggers.onClick(), groupingTileId = "rt_list",
            tiles = { SimpleText(id = "rt_content", text = "Content loaded", typography = typographyBodyMedium(), style = editFull) }
        )
    }
}

private fun wipeTilesEditorial() = ShowroomEditorial(
    summary = "Removes every child of a container and leaves the container itself on screen, empty.",
    overview = "WipeTiles takes only the container's id. Every child is removed in one update, and the container stays, with its id and style, ready to receive new tiles.\n\n" +
        "It is the shortest way to clear a region, and because it is chained like any event it pairs well with AddTiles to show an empty state right after the clear.",
    use = listOf(
        "A log, chat or results area has to be cleared.",
        "A region is emptied before new content arrives from another event.",
        "You want an empty container followed by AddTiles with an explicit empty message.",
    ),
    avoid = listOf(
        "You want to keep some children: use RemoveTiles with the ids to drop.",
        "You want other tiles in the container right away: ReplaceTiles does the clear and the insert in one step.",
    ),
    mainDemo = {
        editList("wmd", abcd)
        editResult("wmd")
        editButtons {
            editButton("Wipe") {
                WipeTiles(trigger = EventTriggers.onClick(), groupingTileId = "wmd_list", events = editOutcome("wmd"))
            }
            editReset("wmd", abcd)
        }
    },
    replacesVariations = true,
    propertyGuide = wipeTilesGuide(),
    useCases = listOf(emptyStateUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires when the clear ran, with no data, even if the container was already empty. onFailure fires when no tile has the groupingTileId, carrying the exception, and the error is logged. A tile with that id that has no children, such as a text or a button, is not a failure: nothing changes and onSuccess fires."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Chain AddTiles under onSuccess to leave an empty-state message in the cleared container."
        ),
    ),
    related = listOf(
        eventRelation("AddTiles", "Insert new children"),
        eventRelation("RemoveTiles", "Remove chosen children"),
        eventRelation("ReplaceTiles", "Swap every child at once"),
        tileRelation("Column", "The usual container"),
    ),
)

private fun emptyStateUseCase() = ShowroomUseCase(
    title = "Clear a log and show an empty message",
    scenario = "A log of events with a Clear button. Clear wipes the log and, when the wipe is done, adds a single line saying there is nothing to show. The empty message is only added after the wipe succeeded.",
    code = """
        WipeTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "log",
            events = {
                AddTiles(
                    trigger = EventTriggers.onSuccess(),
                    groupingTileId = "log",
                    tiles = { SimpleText(id = "empty", text = "Nothing to show") }
                )
            }
        )
    """,
    demo = {
        editList("es", chips)
        editButtons {
            editButton("Clear") {
                WipeTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "es_list",
                    events = {
                        AddTiles(
                            trigger = EventTriggers.onSuccess(), groupingTileId = "es_list",
                            tiles = { SimpleText(id = "es_empty", text = "Nothing to show", typography = typographyBodyMedium(), style = editFull) }
                        )
                    }
                )
            }
            editButton("Reset", tonal = false) {
                ReplaceTiles(trigger = EventTriggers.onClick(), groupingTileId = "es_list", tiles = { editItems("es", chips) })
            }
        }
    }
)
