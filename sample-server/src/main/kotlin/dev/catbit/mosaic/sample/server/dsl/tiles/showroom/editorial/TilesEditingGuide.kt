package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.tiles.AddTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.RemoveTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.ReplaceTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.WipeTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.insertAfterTile
import dev.catbit.mosaic.server.builder.event.builders.tiles.insertAtEnd
import dev.catbit.mosaic.server.builder.event.builders.tiles.insertAtIndex
import dev.catbit.mosaic.server.builder.event.builders.tiles.insertAtStart
import dev.catbit.mosaic.server.builder.event.builders.tiles.insertBeforeTile
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal val editFull: dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope.() -> Unit = {
    size(width = fillHorizontally(), height = wrapVertically())
}

internal fun TileSchemaBuilderScope.editItems(prefix: String, names: List<String>) {
    names.forEach { SimpleText(id = "${prefix}_$it", text = "Item $it", typography = typographyBodyMedium(), style = editFull) }
}

internal fun TileSchemaBuilderScope.editList(prefix: String, names: List<String>) {
    editListOf(prefix) { editItems(prefix, names) }
}

internal fun TileSchemaBuilderScope.editListOf(prefix: String, content: TileSchemaBuilderScope.() -> Unit) {
    Column(
        id = "${prefix}_list",
        arrangement = arrangeVerticallySpacedBy(6),
        style = {
            size(width = fillHorizontally(), height = wrapVertically())
            background(color(themeColorSurfaceContainerHighest()))
            clip(roundedCornerShape(16))
            padding(horizontal = 14, vertical = 12)
        }
    ) { content() }
}

internal fun TileSchemaBuilderScope.editResult(prefix: String, text: String = "Nothing sent yet") {
    SimpleText(id = "${prefix}_result", text = text, typography = typographyBodyMedium(), style = editFull)
}

internal fun TileSchemaBuilderScope.editButtons(content: TileSchemaBuilderScope.() -> Unit) {
    FlowRow(
        style = editFull,
        horizontalArrangement = arrangeHorizontallySpacedBy(8),
        verticalArrangement = arrangeVerticallySpacedBy(8),
        tiles = content
    )
}

internal fun TileSchemaBuilderScope.editButton(text: String, tonal: Boolean = true, events: EventSchemaBuilderScope.() -> Unit) {
    Button(text = text, buttonType = if (tonal) filledTonalButton() else textButton(), events = events)
}

internal fun editOutcome(prefix: String, success: String = "onSuccess", failure: String = "onFailure"): EventSchemaBuilderScope.() -> Unit = {
    setText(EventTriggers.onSuccess(), "${prefix}_result", success)
    setText(EventTriggers.onFailure(), "${prefix}_result", failure)
}

internal fun TileSchemaBuilderScope.editReset(prefix: String, names: List<String>, label: String = "Reset") {
    editButton(label, tonal = false) {
        ReplaceTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "${prefix}_list",
            events = {
                setText(EventTriggers.onSuccess(), "${prefix}_result", "Nothing sent yet")
            },
            tiles = { editItems(prefix, names) }
        )
    }
}

internal fun editRef(name: String, kind: String, description: String) =
    ShowroomProperty(name = name, type = kind, default = "", description = description)

internal fun addTilesGuide() = listOf(addGroupingGuide(), addTilesListGuide(), addPositionGuide())

private val abc = listOf("a", "b", "c")

private fun addGroupingGuide() = ShowroomPropertyGuide(
    name = "groupingTileId",
    signature = "String · required · the id of a container tile",
    description = "The tile that receives the new children. The client searches the screen for it, going up to the parent screens when it is not found locally, and inserts the new tiles into its list of children. " +
        "Any container works: Column, Row, FlowRow, Box, a lazy list.",
    points = listOf(
        "An id that matches no tile fires onFailure with the exception as data, and logs the error. Nothing is inserted.",
        "Only containers are targets, the tiles with a single list of children: Row, Column, Box, the lazy lists, Card, Surface and the like. A tile that takes tiles in slots, such as a Popup, a TopAppBar or a ListItem, is not: put a container in the slot and use its id.",
        "A tile that exists but has no children, such as a text or a button, is not an error: nothing is inserted and onSuccess still fires, so check the id and the tile type on the server.",
        "Give the container an explicit id in the DSL. A random id changes on every server build and cannot be targeted.",
    ),
    demo = {
        editList("agi", abc)
        editResult("agi")
        editButtons {
            editButton("Add to the list") {
                AddTiles(
                    trigger = EventTriggers.onClick(),
                    groupingTileId = "agi_list",
                    events = editOutcome("agi", success = "onSuccess: the tile was added"),
                    tiles = { SimpleText(id = "agi_new", text = "New item", typography = typographyBodyMedium(), style = editFull) }
                )
            }
            editButton("Add to a container that does not exist", tonal = false) {
                AddTiles(
                    trigger = EventTriggers.onClick(),
                    groupingTileId = "agi_ghost",
                    events = editOutcome("agi", failure = "onFailure: no tile has the id agi_ghost"),
                    tiles = { SimpleText(id = "agi_never", text = "Never shown") }
                )
            }
            editButton("Add to a text tile, which cannot hold children", tonal = false) {
                AddTiles(
                    trigger = EventTriggers.onClick(),
                    groupingTileId = "agi_result",
                    events = editOutcome("agi", success = "onSuccess, but a text tile has no children and nothing was added"),
                    tiles = { SimpleText(id = "agi_leaf", text = "Added to a text") }
                )
            }
            editReset("agi", abc)
        }
    },
    code = """
        AddTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "list",
            tiles = { SimpleText(id = "new", text = "New item") }
        )
    """.trimIndent()
)

private fun addTilesListGuide() = ShowroomPropertyGuide(
    name = "tiles",
    signature = "TileSchemaBuilderScope.() -> Unit · required · the trailing lambda",
    description = "The tiles to insert, declared like any other tile block, so they can carry their own events, styles and nested children. Several tiles are inserted together, as one block, in the order they are written.",
    points = listOf(
        "Ids are not checked for uniqueness. Adding the same id twice leaves two children with that id, and a later RemoveTiles or UpdateTiles by that id finds the first one only.",
        "The tiles are fixed when the screen is built. To insert different content each time, send it from the server and rebuild with ReplaceTiles.",
    ),
    demo = {
        editList("atl", abc)
        editResult("atl")
        editButtons {
            editButton("Add one tile") {
                AddTiles(
                    trigger = EventTriggers.onClick(),
                    groupingTileId = "atl_list",
                    events = editOutcome("atl"),
                    tiles = { SimpleText(id = "atl_one", text = "One new tile", typography = typographyBodyMedium(), style = editFull) }
                )
            }
            editButton("Add three tiles") {
                AddTiles(
                    trigger = EventTriggers.onClick(),
                    groupingTileId = "atl_list",
                    events = editOutcome("atl"),
                    tiles = {
                        SimpleText(id = "atl_x", text = "Block 1 of 3", typography = typographyBodyMedium(), style = editFull)
                        SimpleText(id = "atl_y", text = "Block 2 of 3", typography = typographyBodyMedium(), style = editFull)
                        SimpleText(id = "atl_z", text = "Block 3 of 3", typography = typographyBodyMedium(), style = editFull)
                    }
                )
            }
            editButton("Add an empty block") {
                AddTiles(trigger = EventTriggers.onClick(), groupingTileId = "atl_list", events = editOutcome("atl", success = "onSuccess, and nothing was added"), tiles = {})
            }
            editReset("atl", abc)
        }
    },
    code = """
        AddTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "list",
            tiles = {
                SimpleText(id = "x", text = "Block 1 of 3")
                SimpleText(id = "y", text = "Block 2 of 3")
                SimpleText(id = "z", text = "Block 3 of 3")
            }
        )
    """.trimIndent()
)

private val positionReference = listOf(
    editRef("insertAtStart()", "Start", "Before every child."),
    editRef("insertAtEnd()", "End · the default", "After every child."),
    editRef("insertBeforeTile(id)", "BeforeTile", "Right before the child with that id. An id that is not a child puts the tiles at the end."),
    editRef("insertAfterTile(id)", "AfterTile", "Right after the child with that id. An id that is not a child puts the tiles at the end."),
    editRef("insertAtIndex(n)", "AtIndex", "At position n, counted from zero. Values below 0 act as 0 and values above the size act as the end."),
)

private fun addPositionGuide() = ShowroomPropertyGuide(
    name = "position",
    signature = "InsertionPosition · default insertAtEnd()",
    description = "Where the new tiles go among the existing children. The five helpers build the five subtypes. A position never fails: when it cannot be satisfied it falls back to the end of the list, and onSuccess still fires.",
    reference = positionReference,
    referenceHeaders = Triple("Helper", "Subtype", "Where it goes"),
    points = listOf(
        "The tiles added in one call keep their own order at the chosen point.",
        "Positions count only the children that exist when the event runs, so an index computed on the server can be off after earlier edits.",
    ),
    demo = {
        editList("apo", abc)
        editResult("apo")
        editButtons {
            editButton("Start") {
                AddTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "apo_list", position = insertAtStart(), events = editOutcome("apo"),
                    tiles = { SimpleText(id = "apo_start", text = "New at start", typography = typographyBodyMedium(), style = editFull) }
                )
            }
            editButton("End") {
                AddTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "apo_list", position = insertAtEnd(), events = editOutcome("apo"),
                    tiles = { SimpleText(id = "apo_end", text = "New at end", typography = typographyBodyMedium(), style = editFull) }
                )
            }
            editButton("Before b") {
                AddTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "apo_list", position = insertBeforeTile("apo_b"), events = editOutcome("apo"),
                    tiles = { SimpleText(id = "apo_before", text = "New before b", typography = typographyBodyMedium(), style = editFull) }
                )
            }
            editButton("After b") {
                AddTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "apo_list", position = insertAfterTile("apo_b"), events = editOutcome("apo"),
                    tiles = { SimpleText(id = "apo_after", text = "New after b", typography = typographyBodyMedium(), style = editFull) }
                )
            }
            editButton("Index 1") {
                AddTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "apo_list", position = insertAtIndex(1), events = editOutcome("apo"),
                    tiles = { SimpleText(id = "apo_i1", text = "New at index 1", typography = typographyBodyMedium(), style = editFull) }
                )
            }
            editButton("Index 99") {
                AddTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "apo_list", position = insertAtIndex(99), events = editOutcome("apo"),
                    tiles = { SimpleText(id = "apo_i99", text = "New at index 99", typography = typographyBodyMedium(), style = editFull) }
                )
            }
            editButton("Index -5") {
                AddTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "apo_list", position = insertAtIndex(-5), events = editOutcome("apo"),
                    tiles = { SimpleText(id = "apo_im5", text = "New at index -5", typography = typographyBodyMedium(), style = editFull) }
                )
            }
            editButton("Before a tile that is not there") {
                AddTiles(
                    trigger = EventTriggers.onClick(), groupingTileId = "apo_list", position = insertBeforeTile("zzz"), events = editOutcome("apo"),
                    tiles = { SimpleText(id = "apo_zzz", text = "New before zzz", typography = typographyBodyMedium(), style = editFull) }
                )
            }
            editReset("apo", abc)
        }
    },
    code = """
        AddTiles(
            trigger = EventTriggers.onClick(),
            groupingTileId = "list",
            position = insertAfterTile("b"),
            tiles = { SimpleText(id = "new", text = "New after b") }
        )
    """.trimIndent()
)
