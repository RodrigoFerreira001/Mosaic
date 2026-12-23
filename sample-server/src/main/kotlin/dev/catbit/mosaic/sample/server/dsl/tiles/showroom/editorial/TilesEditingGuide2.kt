package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.server.builder.event.builders.tiles.RemoveTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.ReplaceTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.WipeTiles
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal val abcd = listOf("a", "b", "c", "d")

private fun TileSchemaBuilderScope.removeIdsContent() {
    editItems("rid", abcd)
    Column(id = "rid_sub", style = editFull) {
        SimpleText(id = "rid_deep", text = "Item deep, inside a nested column", typography = typographyBodyMedium(), style = editFull)
    }
}

internal fun removeTilesGuide() = listOf(removeGroupingGuide(), removeIdsGuide())

private fun removeGroupingGuide() = ShowroomPropertyGuide(
    name = "groupingTileId",
    signature = "String · required · the id of the container that holds the children",
    description = "The container whose children are removed. The ids in tileIds are looked up only among its direct children, so the container has to be the parent of the tiles, not an ancestor of them.",
    points = listOf(
        "An id that matches no tile fires onFailure with the exception as data, and logs the error.",
        "Only containers are targets, the tiles with a single list of children: Row, Column, Box, the lazy lists, Card, Surface and the like. A tile that takes tiles in slots, such as a Popup, a TopAppBar or a ListItem, is not: put a container in the slot and use its id.",
        "A tile with no children list, such as a text, is not an error: nothing is removed and onSuccess still fires.",
    ),
    demo = {
        editList("rgi", abcd)
        editResult("rgi")
        editButtons {
            editButton("Remove a from the list") {
                RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "rgi_list", tileIds = listOf("rgi_a"), events = editOutcome("rgi"))
            }
            editButton("Remove b from a container that does not exist", tonal = false) {
                RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "rgi_ghost", tileIds = listOf("rgi_b"), events = editOutcome("rgi", failure = "onFailure: no tile has the id rgi_ghost"))
            }
            editButton("Remove from a text tile", tonal = false) {
                RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "rgi_result", tileIds = listOf("rgi_b"), events = editOutcome("rgi", success = "onSuccess, but a text tile has no children"))
            }
            editReset("rgi", abcd)
        }
    },
    code = """
        RemoveTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "list",
            tileIds = listOf("a")
        )
    """.trimIndent()
)

private fun removeIdsGuide() = ShowroomPropertyGuide(
    name = "tileIds",
    signature = "List<String> · required",
    description = "The ids of the children to remove. Every direct child whose id is in the list is removed, in one pass, so several tiles go together and the screen updates once.",
    points = listOf(
        "Ids that are not direct children are ignored, with no error. That includes a tile nested deeper: to remove it, name its own parent as the groupingTileId.",
        "If two children share an id, both are removed.",
        "Running the same removal again is safe: the ids are already gone, and onSuccess fires again.",
    ),
    demo = {
        editListOf("rid") { removeIdsContent() }
        editResult("rid")
        editButtons {
            editButton("Remove a") {
                RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "rid_list", tileIds = listOf("rid_a"), events = editOutcome("rid"))
            }
            editButton("Remove b and c together") {
                RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "rid_list", tileIds = listOf("rid_b", "rid_c"), events = editOutcome("rid"))
            }
            editButton("Remove an id that is not there") {
                RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "rid_list", tileIds = listOf("rid_zzz"), events = editOutcome("rid", success = "onSuccess, and nothing was removed"))
            }
            editButton("Remove an empty list") {
                RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "rid_list", tileIds = emptyList(), events = editOutcome("rid", success = "onSuccess, and nothing was removed"))
            }
            editButton("Remove the id of a tile nested deeper") {
                RemoveTiles(trigger = EventTriggers.onClick(), groupingTileId = "rid_list", tileIds = listOf("rid_deep"), events = editOutcome("rid", success = "onSuccess, and nothing was removed"))
            }
            editButton("Reset", tonal = false) {
                ReplaceTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "rid_list", events = { setText(EventTriggers.onSuccess(), "rid_result", "Nothing sent yet") },
                    tiles = { removeIdsContent() }
                )
            }
        }
    },
    code = """
        RemoveTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "list",
            tileIds = listOf("b", "c")
        )
    """.trimIndent()
)

internal fun replaceTilesGuide() = listOf(replaceGroupingGuide(), replaceTilesListGuide())

private fun replaceGroupingGuide() = ShowroomPropertyGuide(
    name = "groupingTileId",
    signature = "String · required · the id of the container to rebuild",
    description = "The container whose children are swapped. All of them are removed and the new tiles are inserted in their place, in one update, so the container itself keeps its id, its style and its position.",
    points = listOf(
        "An id that matches no tile fires onFailure with the exception as data, and logs the error.",
        "Only containers are targets, the tiles with a single list of children: Row, Column, Box, the lazy lists, Card, Surface and the like. A tile that takes tiles in slots, such as a Popup, a TopAppBar or a ListItem, is not: put a container in the slot and use its id.",
        "A tile with no children list is not an error: nothing changes and onSuccess still fires.",
    ),
    demo = {
        editList("rpg", listOf("a", "b", "c"))
        editResult("rpg")
        editButtons {
            editButton("Replace with x and y") {
                ReplaceTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "rpg_list", events = editOutcome("rpg"),
                    tiles = {
                        SimpleText(id = "rpg_x", text = "Item x", typography = typographyBodyMedium(), style = editFull)
                        SimpleText(id = "rpg_y", text = "Item y", typography = typographyBodyMedium(), style = editFull)
                    }
                )
            }
            editButton("Replace in a container that does not exist", tonal = false) {
                ReplaceTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "rpg_ghost", events = editOutcome("rpg", failure = "onFailure: no tile has the id rpg_ghost"),
                    tiles = { SimpleText(id = "rpg_never", text = "Never shown") }
                )
            }
            editButton("Replace in a text tile", tonal = false) {
                ReplaceTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "rpg_result", events = editOutcome("rpg", success = "onSuccess, but a text tile has no children"),
                    tiles = { SimpleText(id = "rpg_leaf", text = "Never shown") }
                )
            }
            editReset("rpg", listOf("a", "b", "c"))
        }
    },
    code = """
        ReplaceTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "list",
            tiles = {
                SimpleText(id = "x", text = "Item x")
                SimpleText(id = "y", text = "Item y")
            }
        )
    """.trimIndent()
)

private fun replaceTilesListGuide() = ShowroomPropertyGuide(
    name = "tiles",
    signature = "TileSchemaBuilderScope.() -> Unit · required · the trailing lambda",
    description = "The new children, declared like any tile block. They are built fresh, so a tile that has the same id as one that was replaced is a new tile, and anything it held, such as typed text, starts again from what the schema says.",
    points = listOf(
        "An empty block removes every child and adds none: the container is left empty, and onSuccess fires.",
        "Because the old children are discarded, ReplaceTiles is also the way to reset a region to its initial content.",
    ),
    demo = {
        Column(id = "rtl_list", arrangement = arrangeVerticallySpacedBy(6), style = editFull) {
            TextField(id = "rtl_field", label = "Type here", style = editFull)
            SimpleText(id = "rtl_label", text = "A text under the field", typography = typographyBodyMedium(), style = editFull)
        }
        editResult("rtl")
        editButtons {
            editButton("Replace with the same content") {
                ReplaceTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "rtl_list", events = editOutcome("rtl", success = "onSuccess: the field is a new tile"),
                    tiles = {
                        TextField(id = "rtl_field", label = "Type here", style = editFull)
                        SimpleText(id = "rtl_label", text = "A text under the field", typography = typographyBodyMedium(), style = editFull)
                    }
                )
            }
            editButton("Replace with nothing") {
                ReplaceTiles(trigger = EventTriggers.onClick(), groupingTileId = "rtl_list", events = editOutcome("rtl", success = "onSuccess: the container is empty"), tiles = {})
            }
            editButton("Restore", tonal = false) {
                ReplaceTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "rtl_list", events = editOutcome("rtl", success = "Restored"),
                    tiles = {
                        TextField(id = "rtl_field", label = "Type here", style = editFull)
                        SimpleText(id = "rtl_label", text = "A text under the field", typography = typographyBodyMedium(), style = editFull)
                    }
                )
            }
        }
    },
    code = """
        ReplaceTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "form",
            tiles = { TextField(id = "name", label = "Type here") }
        )
    """.trimIndent()
)

internal fun wipeTilesGuide() = listOf(wipeGroupingGuide())

private fun wipeGroupingGuide() = ShowroomPropertyGuide(
    name = "groupingTileId",
    signature = "String · required · the id of the container to empty",
    description = "The container whose children are all removed. It is its only parameter: the container stays on screen with its id and style and holds no children, so tiles can be added again later.",
    points = listOf(
        "Wiping an empty container is not an error: onSuccess fires again.",
        "An id that matches no tile fires onFailure with the exception as data, and logs the error.",
        "Only containers are targets, the tiles with a single list of children: Row, Column, Box, the lazy lists, Card, Surface and the like. A tile that takes tiles in slots, such as a Popup, a TopAppBar or a ListItem, is not: put a container in the slot and use its id.",
        "A tile with no children list, such as a text, is not an error: nothing changes and onSuccess still fires.",
    ),
    demo = {
        editList("wgi", abcd)
        editResult("wgi")
        editButtons {
            editButton("Wipe the list") {
                WipeTiles(trigger = EventTriggers.onClick(), groupingTileId = "wgi_list", events = editOutcome("wgi"))
            }
            editButton("Wipe a container that does not exist", tonal = false) {
                WipeTiles(trigger = EventTriggers.onClick(), groupingTileId = "wgi_ghost", events = editOutcome("wgi", failure = "onFailure: no tile has the id wgi_ghost"))
            }
            editButton("Wipe a text tile", tonal = false) {
                WipeTiles(trigger = EventTriggers.onClick(), groupingTileId = "wgi_result", events = editOutcome("wgi", success = "onSuccess, but a text tile has no children"))
            }
            editReset("wgi", abcd)
        }
    },
    code = """
        WipeTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "list"
        )
    """.trimIndent()
)
