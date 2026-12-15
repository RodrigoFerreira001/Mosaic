package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.BuildConfig
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.event.builders.tiles.AddTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.CheckIfTileContainsChildren
import dev.catbit.mosaic.server.builder.event.builders.tiles.GetTileChildrenCount
import dev.catbit.mosaic.server.builder.event.builders.tiles.ReloadLazyTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.RemoveTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.ReplaceTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.WipeTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.insertAtStart
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyTiles
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

private val lazyCounterUrl = BuildConfig.BASE_URL + "/lazy-tiles/counter"
private val lazyFailUrl = BuildConfig.BASE_URL + "/lazy-tiles/counter?fail=true"

internal fun tilesInspectionEventsEditorial() = mapOf(
    "GetTileChildrenCount" to getTileChildrenCountEditorial(),
    "ReloadLazyTiles" to reloadLazyTilesEditorial(),
    "CheckIfTileContainsChildren" to checkChildrenEditorial(),
)

private val trio = listOf("a", "b", "c")

private fun TileSchemaBuilderScope.countButtons(prefix: String) {
    editButton("Count") {
        GetTileChildrenCount(
            trigger = EventTriggers.onClick(),
            groupingTileId = "${prefix}_list",
            events = {
                setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_result", "onSuccess: <||> children")
                setText(EventTriggers.onFailure(), "${prefix}_result", "onFailure: no count")
            }
        )
    }
    editButton("Add a tile") {
        AddTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "${prefix}_list",
            tiles = { SimpleText(id = "${prefix}_new", text = "New item", typography = typographyBodyMedium(), style = editFull) }
        )
    }
    editButton("Remove a") {
        RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "${prefix}_list", tileIds = listOf("${prefix}_a"))
    }
}

private fun getTileChildrenCountEditorial() = ShowroomEditorial(
    summary = "Reads how many direct children a container holds right now, and passes the number down the chain.",
    overview = "GetTileChildrenCount looks up a container by id and answers with the size of its list of children at that moment. The answer travels as the incomingData of onSuccess, as an Int, so the next events can show it, compare it or branch on it.\n\n" +
        "It reads the live screen, not the schema the server sent: tiles added or removed by AddTiles, RemoveTiles, ReplaceTiles or WipeTiles are already reflected. Only direct children are counted, not the tiles nested inside them.",
    use = listOf(
        "A label has to follow the size of a list: a cart badge, a results counter.",
        "A chain has to decide on whether a region is empty before it adds or clears content.",
        "A limit has to be checked, for example no more than five attachments.",
    ),
    avoid = listOf(
        "You only need to know whether specific ids are present: CheckIfTileContainsChildren answers that.",
        "The count is known on the server: send it as text instead of reading it back.",
        "You want to count the items of a LazyTiles that has not loaded yet: it counts what the tile holds now.",
    ),
    mainDemo = {
        editList("gcm", trio)
        editResult("gcm")
        editButtons {
            countButtons("gcm")
            editReset("gcm", trio)
        }
    },
    replacesVariations = true,
    propertyGuide = countGuides(),
    useCases = listOf(cartBadgeUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess carries the count as an Int. onFailure carries no data, and it fires when no tile has the groupingTileId and also when the tile exists but has no list of children, so the two cases cannot be told apart downstream."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "An empty container is a success with a count of 0. Only a tile that cannot hold children is a failure."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Chain it under the success of AddTiles or RemoveTiles to keep a label in step with the list."
        ),
    ),
    related = listOf(
        eventRelation("CheckIfTileContainsChildren", "Check for specific ids"),
        eventRelation("AddTiles", "Grow the container"),
        eventRelation("RemoveTiles", "Shrink the container"),
        eventRelation("WipeTiles", "Empty the container"),
        tileRelation("Column", "The usual container"),
    ),
)

private fun countGuides() = listOf(
    ShowroomPropertyGuide(
        name = "groupingTileId",
        signature = "String · required · the id of the container to count",
        description = "The container whose children are counted. The client searches the screen for it, going up to the parent screens when it is not found locally, and answers with the number of its direct children.",
        points = listOf(
            "An id that matches no tile fires onFailure, with no data.",
            "A tile that has no list of children, such as a text, also fires onFailure. A container with no children is not that case: it answers 0.",
            "The count is read when the event runs. Run it again after a change to read the new value.",
        ),
        demo = {
            editList("gcg", trio)
            editResult("gcg")
            editButtons {
                countButtons("gcg")
                editButton("Wipe the list") {
                    WipeTiles(trigger = EventTriggers.onClick(), groupingTileId = "gcg_list")
                }
                editButton("Count a container that does not exist", tonal = false) {
                    GetTileChildrenCount(
                        trigger = EventTriggers.onClick(),
                        groupingTileId = "gcg_ghost",
                        events = {
                            setTextFromIncoming(EventTriggers.onSuccess(), "gcg_result", "onSuccess: <||> children")
                            setText(EventTriggers.onFailure(), "gcg_result", "onFailure: no tile has the id gcg_ghost")
                        }
                    )
                }
                editButton("Count a text tile", tonal = false) {
                    GetTileChildrenCount(
                        trigger = EventTriggers.onClick(),
                        groupingTileId = "gcg_result",
                        events = {
                            setTextFromIncoming(EventTriggers.onSuccess(), "gcg_result", "onSuccess: <||> children")
                            setText(EventTriggers.onFailure(), "gcg_result", "onFailure: a text tile has no children list")
                        }
                    )
                }
                editReset("gcg", trio)
            }
        },
        code = """
            GetTileChildrenCount(
                trigger = EventTriggers.onClick(),
                groupingTileId = "list",
                events = {
                    UpdateTiles(
                        trigger = EventTriggers.onSuccess(),
                        updates = { update("label", mappedIncomingTileUpdateData("text" to "<||> children")) }
                    )
                }
            )
        """.trimIndent()
    ),
)

private fun cartBadgeUseCase() = ShowroomUseCase(
    title = "A cart label that follows the list",
    scenario = "Adding or removing an item changes the list, and a label shows how many items it holds. The count is not kept on the side: after each change the chain reads the list again and writes the result to the label, so it cannot drift.",
    code = """
        AddTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "cart",
            tiles = { SimpleText(id = "item", text = "Item") },
            events = {
                GetTileChildrenCount(
                    trigger = EventTriggers.onSuccess(),
                    groupingTileId = "cart",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSuccess(),
                            updates = { update("badge", mappedIncomingTileUpdateData("text" to "Cart: <||>")) }
                        )
                    }
                )
            }
        )
    """,
    demo = {
        editList("cb", listOf("a", "b"))
        SimpleText(id = "cb_badge", text = "Cart: 2", typography = typographyBodyMedium(), style = editFull)
        editButtons {
            editButton("Add an item") {
                AddTiles(
                    trigger = EventTriggers.onClick(),
                    groupingTileId = "cb_list",
                    tiles = { SimpleText(id = "cb_item", text = "Another item", typography = typographyBodyMedium(), style = editFull) },
                    events = {
                        GetTileChildrenCount(
                            trigger = EventTriggers.onSuccess(),
                            groupingTileId = "cb_list",
                            events = { setTextFromIncoming(EventTriggers.onSuccess(), "cb_badge", "Cart: <||>") }
                        )
                    }
                )
            }
            editButton("Remove the first item") {
                RemoveTiles(
                    trigger = EventTriggers.onClick(),
                    groupingTileId = "cb_list",
                    tileIds = listOf("cb_a"),
                    events = {
                        GetTileChildrenCount(
                            trigger = EventTriggers.onSuccess(),
                            groupingTileId = "cb_list",
                            events = { setTextFromIncoming(EventTriggers.onSuccess(), "cb_badge", "Cart: <||>") }
                        )
                    }
                )
            }
            editButton("Reset", tonal = false) {
                ReplaceTiles(
                    trigger = EventTriggers.onClick(),
                    groupingTileId = "cb_list",
                    tiles = { editItems("cb", listOf("a", "b")) },
                    events = { setText(EventTriggers.onSuccess(), "cb_badge", "Cart: 2") }
                )
            }
        }
    }
)

private fun TileSchemaBuilderScope.lazyDemo(prefix: String, url: String) {
    SimpleText(id = "${prefix}_status", text = "Status: waiting", typography = typographyBodyMedium(), style = editFull)
    LazyTiles(
        id = "${prefix}_lazy",
        url = url,
        style = editFull,
        placeholderTiles = { SimpleText(text = "Loading...", typography = typographyBodyMedium()) },
        failureTiles = { SimpleText(text = "The load failed", typography = typographyBodyMedium()) },
        events = {
            setText(EventTriggers.onLoadTilesStart(), "${prefix}_status", "Status: request sent")
            setText(EventTriggers.onLoadTilesSuccess(), "${prefix}_status", "Status: loaded")
            setText(EventTriggers.onLoadTilesFailure(), "${prefix}_status", "Status: the load failed")
        }
    )
}

private fun reloadLazyTilesEditorial() = ShowroomEditorial(
    summary = "Sends a LazyTiles tile back to its loading state, which makes it request its content again.",
    overview = "ReloadLazyTiles targets a LazyTiles tile by id. The tile drops the tiles it had loaded and clears its failure flag, so it shows its placeholder and fires its request again. It is the way to refresh remote content after a change, and the way to retry after a failed load.\n\n" +
        "The event reports the reset, not the load. Its onSuccess fires as soon as the signal reached the tile. How the new load ended arrives later, through the tile's own load triggers.",
    use = listOf(
        "A list or section fetched by a LazyTiles has to refresh after something was saved or deleted.",
        "A failed load shows a Retry button that has to try the request again.",
        "A pull or a timer has to refresh remote content on demand.",
    ),
    avoid = listOf(
        "The container holds fixed tiles and not a LazyTiles: there is nothing to refetch. Use ReplaceTiles or WipeTiles.",
        "You need to know whether the new load worked: listen to onLoadTilesSuccess and onLoadTilesFailure on the tile, not to this event.",
    ),
    mainDemo = {
        lazyDemo("rlm", lazyCounterUrl)
        editButtons {
            editButton("Reload") {
                ReloadLazyTiles(trigger = EventTriggers.onClick(), lazyTileId = "rlm_lazy")
            }
        }
    },
    replacesVariations = true,
    propertyGuide = reloadGuides(),
    useCases = emptyList(),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess means the signal reached a tile with that id, with no data, even if that tile is not a LazyTiles and ignored it. onFailure carries the exception and fires only when no tile with that id is on screen."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The request is made by the tile itself, so the same url, method, headers and body are sent again. To load something different, change the tile first."
        ),
    ),
    related = listOf(
        tileRelation("LazyTiles", "The tile this event reloads"),
        eventRelation("ReplaceTiles", "Swap fixed children"),
        eventRelation("WipeTiles", "Empty a container"),
    ),
)

private fun reloadGuides() = listOf(
    ShowroomPropertyGuide(
        name = "lazyTileId",
        signature = "String · required · the id of a LazyTiles tile",
        description = "The LazyTiles tile to reset. The client finds it by id on the screen, going up to the parent screens when it is not local, and sends it the reload signal.",
        points = listOf(
            "An id that matches no tile fires onFailure with the exception as data, and logs the error.",
            "A tile that is not a LazyTiles ignores the signal, and onSuccess still fires with nothing reloaded. Only a missing id fails.",
            "A successful reload shows the placeholder again and requests the content again, so the counter below goes up on every press.",
        ),
        demo = {
            lazyDemo("rlg", lazyCounterUrl)
            editResult("rlg")
            editButtons {
                editButton("Reload") {
                    ReloadLazyTiles(trigger = EventTriggers.onClick(), lazyTileId = "rlg_lazy", events = editOutcome("rlg", success = "onSuccess: the tile was reset"))
                }
                editButton("Reload a tile that does not exist", tonal = false) {
                    ReloadLazyTiles(trigger = EventTriggers.onClick(), lazyTileId = "rlg_ghost", events = editOutcome("rlg", failure = "onFailure: no tile has the id rlg_ghost"))
                }
                editButton("Reload a text tile", tonal = false) {
                    ReloadLazyTiles(trigger = EventTriggers.onClick(), lazyTileId = "rlg_status", events = editOutcome("rlg", success = "onSuccess, but a text tile is not a LazyTiles and nothing reloaded", failure = "onFailure"))
                }
            }
        },
        code = """
            ReloadLazyTiles(
                trigger = EventTriggers.onClick(),
                lazyTileId = "recommendations"
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess and the load outcome",
        signature = "Two different moments",
        description = "The reload has two steps. The event resets the tile and fires onSuccess. The tile then loads again and fires its own onLoadTilesStart, then onLoadTilesSuccess or onLoadTilesFailure. Chain what depends on the content on those triggers, not on the event.",
        points = listOf(
            "A load that fails again leaves the tile on its failureTiles, and Reload tries once more each time it is pressed.",
        ),
        demo = {
            lazyDemo("rlf", lazyFailUrl)
            editButtons {
                editButton("Reload") {
                    ReloadLazyTiles(trigger = EventTriggers.onClick(), lazyTileId = "rlf_lazy")
                }
            }
        },
        code = """
            LazyTiles(
                id = "section",
                url = "https://example.com/section",
                events = {
                    UpdateTiles(
                        trigger = EventTriggers.onLoadTilesFailure(),
                        updates = { update("status", inlineTileUpdateData("text" to "The load failed")) }
                    )
                }
            )
        """.trimIndent()
    ),
)

private fun TileSchemaBuilderScope.checkList(prefix: String) {
    editListOf(prefix) {
        editItems(prefix, listOf("a", "b"))
        Column(id = "${prefix}_box", style = editFull, arrangement = arrangeVerticallySpacedBy(6)) {
            SimpleText(id = "${prefix}_deep", text = "Item deep, inside a nested column", typography = typographyBodyMedium(), style = editFull)
        }
    }
}

private fun EventSchemaBuilderScope.checkProbe(trigger: EventTrigger, prefix: String, ids: List<String>) {
    val label = if (ids.isEmpty()) "[]" else ids.joinToString()
    CheckIfTileContainsChildren(
        trigger = trigger,
        groupingTileId = "${prefix}_list",
        childrenIds = ids.map { "${prefix}_$it" },
        events = editOutcome(prefix, success = "onSuccess for $label", failure = "onFailure for $label")
    )
}

private fun TileSchemaBuilderScope.checkProbeButton(prefix: String, ids: List<String>, label: String = ids.joinToString().ifEmpty { "Empty list" }) {
    editButton(label) { checkProbe(EventTriggers.onClick(), prefix, ids) }
}

private fun checkResetButton(prefix: String): TileSchemaBuilderScope.() -> Unit = {
    editButton("Reset", tonal = false) {
        ReplaceTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "${prefix}_list",
            tiles = {
                editItems(prefix, listOf("a", "b"))
                Column(id = "${prefix}_box", style = editFull, arrangement = arrangeVerticallySpacedBy(6)) {
                    SimpleText(id = "${prefix}_deep", text = "Item deep, inside a nested column", typography = typographyBodyMedium(), style = editFull)
                }
            },
            events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "Nothing sent yet") }
        )
    }
}

private fun checkChildrenEditorial() = ShowroomEditorial(
    summary = "Answers whether a container has every one of a list of ids among its direct children, and branches on it.",
    overview = "CheckIfTileContainsChildren looks up a container by id and tests whether each id in childrenIds is the id of one of its direct children. If all are, onSuccess fires. If any is not, or the container is not there, onFailure fires. It carries no data: it is a pure branch.\n\n" +
        "Two details define it. Only direct children count: the id of a tile nested one level deeper does not match. And extra children are fine: the container may hold tiles that are not in the list. The question is \"does it contain all of these\", not \"does it contain exactly these\".",
    use = listOf(
        "A chain has to take a different path depending on whether a region already holds some tiles, for example add a banner only if it is not there yet.",
        "A guard has to check that a set of required tiles is mounted before running something that depends on them.",
    ),
    avoid = listOf(
        "You need the number of children, or to compare against an exact set: GetTileChildrenCount gives the count.",
        "The tile you look for is nested deeper than the direct children: it will not be found.",
    ),
    mainDemo = {
        checkList("cim")
        editResult("cim")
        editButtons {
            checkProbeButton("cim", listOf("a", "b"))
            checkProbeButton("cim", listOf("a", "z"))
            checkProbeButton("cim", listOf("a", "b", "box"))
            checkProbeButton("cim", listOf("deep"), label = "deep (nested)")
            checkResetButton("cim")()
        }
    },
    replacesVariations = true,
    propertyGuide = checkGuides(),
    useCases = listOf(showOnceUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess and onFailure both carry no data. onFailure fires for a missing id, for a container that is not on screen, and for a tile that has no children list, so the causes cannot be told apart downstream."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The check reads the live tree: tiles added or removed by AddTiles, RemoveTiles, ReplaceTiles or WipeTiles are already counted."
        ),
    ),
    related = listOf(
        eventRelation("GetTileChildrenCount", "Count the children"),
        eventRelation("AddTiles", "Insert what is missing"),
        eventRelation("RemoveTiles", "Remove children by id"),
        eventRelation("EvaluateData", "Branch on a value instead"),
        tileRelation("Column", "The usual container"),
    ),
)

private fun checkGuides() = listOf(
    ShowroomPropertyGuide(
        name = "groupingTileId",
        signature = "String · required · the id of the container to inspect",
        description = "The container whose direct children are tested. The client searches the screen for it, going up to the parent screens when it is not found locally.",
        points = listOf(
            "An id that matches no tile fires onFailure, even when childrenIds is empty.",
            "A tile that has no children list, such as a text, fires onFailure for any list, including an empty one. A container with an empty list of children is different: it has a list, so an empty childrenIds succeeds.",
        ),
        demo = {
            checkList("cig")
            editResult("cig")
            editButtons {
                checkProbeButton("cig", listOf("a", "b"))
                editButton("A container that does not exist", tonal = false) {
                    CheckIfTileContainsChildren(
                        trigger = EventTriggers.onClick(),
                        groupingTileId = "cig_ghost",
                        childrenIds = listOf("cig_a"),
                        events = editOutcome("cig", success = "onSuccess", failure = "onFailure: no tile has the id cig_ghost")
                    )
                }
                editButton("A text tile with an empty list", tonal = false) {
                    CheckIfTileContainsChildren(
                        trigger = EventTriggers.onClick(),
                        groupingTileId = "cig_result",
                        childrenIds = emptyList(),
                        events = editOutcome("cig", success = "onSuccess", failure = "onFailure: a text tile has no children list")
                    )
                }
                editButton("Wipe the list") {
                    WipeTiles(trigger = EventTriggers.onClick(), groupingTileId = "cig_list")
                }
                checkProbeButton("cig", emptyList())
                checkResetButton("cig")()
            }
        },
        code = """
            CheckIfTileContainsChildren(
                trigger = EventTriggers.onClick(),
                groupingTileId = "list",
                childrenIds = listOf("a", "b"),
                events = {
                    UpdateTiles(
                        trigger = EventTriggers.onSuccess(),
                        updates = { update("result", inlineTileUpdateData("text" to "onSuccess")) }
                    )
                    UpdateTiles(
                        trigger = EventTriggers.onFailure(),
                        updates = { update("result", inlineTileUpdateData("text" to "onFailure")) }
                    )
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "childrenIds",
        signature = "List<String> · required · the ids that must all be direct children",
        description = "Every id in the list has to be the id of a direct child of the container. One id missing is enough for onFailure.",
        points = listOf(
            "A subset passes: with a and b in the container, listing only a succeeds. Extra children are ignored.",
            "An id that is not there fails, however many others are.",
            "A nested id fails: the deep tile lives inside the nested column, not directly in the list. The column itself, listed by its own id, passes.",
            "An empty list succeeds on any container that has a children list, even an empty one.",
            "A repeated id is the same as one: [a, a] succeeds when a is there.",
        ),
        demo = {
            checkList("cic")
            editResult("cic")
            editButtons {
                checkProbeButton("cic", listOf("a"))
                checkProbeButton("cic", listOf("a", "b", "box"))
                checkProbeButton("cic", listOf("a", "a"))
                checkProbeButton("cic", listOf("a", "z"))
                checkProbeButton("cic", listOf("deep"), label = "deep (nested)")
                checkProbeButton("cic", emptyList())
                editButton("Remove a") {
                    RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "cic_list", tileIds = listOf("cic_a"))
                }
                checkResetButton("cic")()
            }
        },
        code = """
            CheckIfTileContainsChildren(
                trigger = EventTriggers.onClick(),
                groupingTileId = "list",
                childrenIds = listOf("a", "b", "box")
            )
        """.trimIndent()
    ),
)

private fun showOnceUseCase() = ShowroomUseCase(
    title = "Show a notice only once",
    scenario = "A button adds a notice to the top of a list. Pressing it again would stack a second copy, so the chain first asks whether the notice is already a child: onSuccess says it is, and a toast tells the user so, and onFailure adds it.",
    code = """
        CheckIfTileContainsChildren(
            trigger = EventTriggers.onClick(),
            groupingTileId = "feed",
            childrenIds = listOf("notice"),
            events = {
                DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Already showing")
                AddTiles(
                    trigger = EventTriggers.onFailure(),
                    groupingTileId = "feed",
                    position = insertAtStart(),
                    tiles = { SimpleText(id = "notice", text = "Notice") }
                )
            }
        )
    """,
    demo = {
        editListOf("so") { editItems("so", listOf("a", "b")) }
        editButtons {
            editButton("Show the notice") {
                CheckIfTileContainsChildren(
                    trigger = EventTriggers.onClick(),
                    groupingTileId = "so_list",
                    childrenIds = listOf("so_notice"),
                    events = {
                        toast(EventTriggers.onSuccess(), "Already showing")
                        AddTiles(
                            trigger = EventTriggers.onFailure(),
                            groupingTileId = "so_list",
                            position = insertAtStart(),
                            tiles = { SimpleText(id = "so_notice", text = "Notice: your changes were saved", typography = typographyBodyMedium(), style = editFull) }
                        )
                    }
                )
            }
            editButton("Reset", tonal = false) {
                ReplaceTiles(trigger = EventTriggers.onClick(), groupingTileId = "so_list", tiles = { editItems("so", listOf("a", "b")) })
            }
        }
    }
)
