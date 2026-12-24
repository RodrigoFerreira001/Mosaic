package dev.catbit.mosaic.sample.server.endpoints.screen.screens.mechanisms

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocEntry
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocExample
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.setText
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.table
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.builders.system.BroadcastToSystem
import dev.catbit.mosaic.server.builder.event.builders.system.inlineBroadcastData
import dev.catbit.mosaic.server.builder.event.builders.system.incomingBroadcastData
import dev.catbit.mosaic.server.builder.event.builders.tiles.AddTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.RemoveTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.ReplaceTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.WipeTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.insertAtStart
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.style.buttonColors
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.badges.Badge
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.navigation.Tabs
import dev.catbit.mosaic.server.builder.tile.builders.system.SystemBroadcastListener
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun tilesMechanismEntries() = listOf(
    renderingScopeEntry(),
    tilesEditorEntry(),
    tilesManagerEntry(),
    broadcastEntry(),
    sizeScopeEntry(),
    badgeEntry(),
    appearanceEntry(),
    topBarScrollEntry(),
)

private fun renderingScopeEntry() = DocEntry(
    title = "TileRenderingScope",
    text = "The receiver every TileRenderer runs in, created again for each Render call. It is how a tile talks to the rest of the screen.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "A renderer never touches the tile tree directly. It holds a tileId, the events declared on the tile and one callback, onEvent, and everything it does goes out through that callback as a UIEvent. The screen receives the UIEvent and acts on it.",
            ),
        ),
        DocPageSection(
            title = "What the scope gives",
            table = table(
                "Member" to 4, "What it does" to 6,
                rows = listOf(
                    listOf("triggerEvent(trigger, data)", "Keeps the tile's own events whose trigger equals the one given and emits them with data, the trigger and the tile's id as an EventSchemaHolderUIEvent. It emits on every call: with an empty list when no event matches, a tile with no events included, so nothing runs but a MosaicRuntimeObserver still hears of the trigger."),
                    listOf("dispatchEvent(tileEvent)", "Emits a TileEventHolderUIEvent for this tile. The holder applies it through onTileEvent, so the tile's own state changes."),
                    listOf("dispatchGroupEvent(event)", "Emits a TileGroupEventHolderUIEvent. Every holder that handles that event applies it."),
                    listOf("RenderChild(tile) and RenderChildren(tiles)", "Render children through the renderer registry, with the same onEvent, so their events reach the same screen."),
                ),
            ),
        ),
        DocPageSection(
            title = "In practice",
            examples = listOf(
                DocExample(
                    title = "A stateful tile in a custom renderer",
                    intro = "The local change goes first, so events that read the tile's own state see the new value.",
                    code = """
                        object MyToggleTileRenderer : TileRenderer<MyToggleTileSchema> {
                            @Composable
                            override fun TileRenderingScope.Render(tileSchema: MyToggleTileSchema) {
                                with(tileSchema) {
                                    Switch(
                                        checked = checked,
                                        onCheckedChange = { value ->
                                            dispatchEvent(MyToggleTileEvents.OnChanged(value))
                                            triggerEvent(EventTriggers.onCheckChanged())
                                        }
                                    )
                                }
                            }
                        }
                    """.trimIndent()
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "There is no live demo of the scope itself. Every demo of a tile in this showroom uses it, and the ordering of its two calls is demonstrated on the page of local TileEvent and remote EventTrigger.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("Button", ShowroomKind.TILE, "The simplest renderer to read."),
    ),
)

private fun TileSchemaBuilderScope.listItem(id: String, text: String) {
    SimpleText(id = id, text = text, typography = typographyBodyMedium(), style = full)
}

private fun tilesEditorEntry() = DocEntry(
    title = "TilesEditor",
    text = "The collaborator behind AddTiles, RemoveTiles, ReplaceTiles, WipeTiles and UpdateTiles. Each operation returns a Result, so a missing target is reported instead of crashing.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "Every mutating method is wrapped so that an exception becomes a failed Result, and the event that called it turns that into onFailure. Addressing a grouping tile that does not exist fails with a TileNotFoundException. After a change the owner of the tile is told to redraw.",
                "UpdateTiles is a JSON patch merged into the current tile, with style merged as its own object. If an update changes the events of a tile, the child event holders are rebuilt from scratch. There is no merge at event level.",
            ),
        ),
        DocPageSection(
            title = "The operations",
            table = table(
                "Operation" to 3, "When it fails" to 4, "Note" to 4,
                rows = listOf(
                    listOf("addTile(tile, groupingTileId, where)", "The grouping tile does not exist", "where is Start, End, before a tile, after a tile or an index."),
                    listOf("removeTile(s)(ids, groupingTileId)", "The grouping tile does not exist", "An id that is not a child is skipped without error."),
                    listOf("replaceTiles(tiles, groupingTileId)", "The grouping tile does not exist", "Empties the children, then adds the new ones."),
                    listOf("wipeTiles(groupingTileId)", "The grouping tile does not exist", "Removes every child."),
                    listOf("updateTile(tileId, data)", "The tile does not exist, or the patch cannot be decoded", "Also searches the tiles held by events."),
                    listOf("checkIfTileHasChildren, getTileChildrenCount", "Return false or null for an unknown tile", "Read only."),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: every operation and its failure",
            demoCaption = "The list has two items. Each button changes it and the line below shows which trigger the event fired.",
            demo = {
                Column(id = "mte_list", style = full) {
                    listItem("mte_1", "Item 1")
                    listItem("mte_2", "Item 2")
                }
                line("mte_status", "No operation yet")
                buttons {
                    labButton("Add at the end") {
                        AddTiles(
                            trigger = EventTriggers.onClick(),
                            groupingTileId = "mte_list",
                            tiles = { listItem(randomItemId(), "Added at the end") },
                            events = { setText(EventTriggers.onSuccess(), "mte_status", "AddTiles: onSuccess") }
                        )
                    }
                    labButton("Add at the start") {
                        AddTiles(
                            trigger = EventTriggers.onClick(),
                            groupingTileId = "mte_list",
                            position = insertAtStart(),
                            tiles = { listItem(randomItemId(), "Added at the start") },
                            events = { setText(EventTriggers.onSuccess(), "mte_status", "AddTiles at the start: onSuccess") }
                        )
                    }
                    labButton("Remove Item 1") {
                        RemoveTiles(
                            trigger = EventTriggers.onClick(),
                            groupingTileId = "mte_list",
                            tileIds = listOf("mte_1"),
                            events = { setText(EventTriggers.onSuccess(), "mte_status", "RemoveTiles: onSuccess, even if Item 1 was already gone") }
                        )
                    }
                    labButton("Add into a list that does not exist") {
                        AddTiles(
                            trigger = EventTriggers.onClick(),
                            groupingTileId = "mte_ghost",
                            tiles = { listItem(randomItemId(), "Never shown") },
                            events = {
                                setText(EventTriggers.onSuccess(), "mte_status", "AddTiles: onSuccess")
                                setText(EventTriggers.onFailure(), "mte_status", "AddTiles into mte_ghost: onFailure")
                            }
                        )
                    }
                    labButton("Wipe the list") {
                        WipeTiles(
                            trigger = EventTriggers.onClick(),
                            groupingTileId = "mte_list",
                            events = { setText(EventTriggers.onSuccess(), "mte_status", "WipeTiles: onSuccess") }
                        )
                    }
                    labButton("Reset", tonal = false) {
                        ReplaceTiles(
                            trigger = EventTriggers.onClick(),
                            groupingTileId = "mte_list",
                            tiles = {
                                listItem("mte_1", "Item 1")
                                listItem("mte_2", "Item 2")
                            },
                            events = { setText(EventTriggers.onSuccess(), "mte_status", "ReplaceTiles: back to two items") }
                        )
                    }
                }
            },
            callouts = listOf(
                ShowroomCalloutKind.INFO to "Removing an id that is not in the list still fires onSuccess. Only a grouping tile that does not exist fails.",
            ),
            examples = listOf(
                DocExample(
                    title = "Add a row and report a missing container",
                    intro = "The onFailure child is the only place a wrong groupingTileId is visible.",
                    code = """
                        AddTiles(
                            trigger = EventTriggers.onClick(),
                            groupingTileId = "messages",
                            position = insertAtStart(),
                            tiles = { SimpleText(text = "New message") },
                            events = { DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "List not found") }
                        )
                    """.trimIndent()
                ),
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("AddTiles", ShowroomKind.EVENT, "Inserts at a position."),
        ShowroomRelation("RemoveTiles", ShowroomKind.EVENT, "Removes by id."),
        ShowroomRelation("ReplaceTiles", ShowroomKind.EVENT, "Swaps all children."),
        ShowroomRelation("WipeTiles", ShowroomKind.EVENT, "Empties a container."),
        ShowroomRelation("UpdateTiles", ShowroomKind.EVENT, "Patches a tile."),
    ),
)

private fun randomItemId() = dev.catbit.mosaic.core.extensions.randomId()

private fun tilesManagerEntry() = DocEntry(
    title = "TilesManager and LocalTilesManager",
    text = "One TilesManager owns the whole tile tree of one screen and is the object every tile lookup goes through.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "It always wraps the tree in a synthetic root with the id mosaic::root, which authors never see. It implements the editor, the event dispatcher, the overlays editor, the event holder and the value producer, so one object answers every question about the screen: where is this tile, what is its value, which events match.",
                "A nested screen, such as the one inside a NestedNavigationGraph, is built with a parent manager. A lookup that misses locally continues in the parent, never in a child. So an event of the nested screen can reach a tile of the hosting screen, and the reverse is not possible.",
            ),
        ),
        DocPageSection(
            title = "What goes up to the parent",
            table = table(
                "Lookup" to 4, "Behaviour" to 6,
                rows = listOf(
                    listOf("A tile by id", "Searched in this screen, then in the parent."),
                    listOf("An event by id", "Same."),
                    listOf("Tiles that handle a group event", "Same. The parent is only asked when this screen has none."),
                    listOf("A tile that exists in neither", "A TileNotFoundException, which the editor turns into a failed Result."),
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Because the search stops at the first match, two screens that use the same tile id are told apart only by where the event runs: the nearest tile wins.",
                ShowroomCalloutKind.INFO to "There is no live demo: it needs a nested graph with a parent screen. The behaviour above was read from TilesManager.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("NestedNavigationGraph", ShowroomKind.TILE, "Creates a nested screen with a parent manager."),
    ),
)

private fun broadcastEntry() = DocEntry(
    title = "ScreenTilesBroadcastChannel and SystemBroadcastChannel",
    text = "Plain publish and subscribe: one part of the app says that something happened and another part reacts, with no reference between them.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "The screen channel belongs to the screen's state holder and reaches only that screen. broadcastData in the event scope delegates to it. The system channel is a single Koin instance for the whole app, meant for signals such as a push notification that every screen should hear.",
                "Both are a MutableSharedFlow with no replay. A broadcast is delivered only to whoever is collecting at that moment. One sent while nobody listens is lost.",
                "A SystemBroadcastListener tile subscribes while it is on screen and turns each broadcast into the trigger onSystemBroadcast(broadcastId), with the payload as incomingData.",
            ),
        ),
        DocPageSection(
            title = "The two channels",
            table = table(
                "" to 2, "Screen channel" to 4, "System channel" to 4,
                rows = listOf(
                    listOf("Reaches", "The tiles of one screen", "Every SystemBroadcastListener of the app"),
                    listOf("Payload", "A ScreenTilesBroadcastData: a command with an optional tileId, such as a scroll command", "A broadcastId and a value of any serializable type"),
                    listOf("Sent with", "broadcastData(...) in a runner, as the scroll events do", "BroadcastToSystem, or the host app"),
                    listOf("Received by", "A tile that calls observeScreenTileBroadcastChannel. Column, for one, handles ScrollToTop, ScrollTo and ScrollToBottom, and can filter by its own tile id", "SystemBroadcastListener"),
                    listOf("Replay", "None", "None"),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: a broadcast and a listener",
            demoCaption = "The listener reacts only to the id ping. A broadcast with another id has no matching event, and an incoming-data broadcast with nothing to send fails.",
            demo = {
                line("mb_status", "No broadcast yet")
                SystemBroadcastListener(
                    events = {
                        setText(EventTriggers.onSystemBroadcast("ping"), "mb_status", "Listener: received ping")
                    }
                ) {
                    SimpleText(id = "mb_listener_label", text = "Listener tile on screen", typography = typographyBodyMedium())
                }
                buttons {
                    labButton("Broadcast ping") {
                        BroadcastToSystem(
                            trigger = EventTriggers.onClick(),
                            broadcastId = "ping",
                            data = inlineBroadcastData("hello"),
                            events = { setText(EventTriggers.onSuccess(), "mb_status", "BroadcastToSystem: onSuccess, waiting for the listener") }
                        )
                    }
                    labButton("Broadcast another id") {
                        BroadcastToSystem(
                            trigger = EventTriggers.onClick(),
                            broadcastId = "other",
                            data = inlineBroadcastData("hello"),
                            events = { setText(EventTriggers.onSuccess(), "mb_status", "Sent other: onSuccess, but no event listens to it") }
                        )
                    }
                    labButton("Broadcast with no incomingData") {
                        BroadcastToSystem(
                            trigger = EventTriggers.onClick(),
                            broadcastId = "ping",
                            data = incomingBroadcastData(),
                            events = {
                                setText(EventTriggers.onSuccess(), "mb_status", "Sent")
                                setText(EventTriggers.onFailure(), "mb_status", "BroadcastToSystem: onFailure, nothing to broadcast")
                            }
                        )
                    }
                    labButton("Reset", tonal = false) {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = { update("mb_status", inlineTileUpdateData("text" to "No broadcast yet")) }
                        )
                    }
                }
            },
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "BroadcastToSystem fires onSuccess as soon as it has emitted, whether or not anyone received the broadcast. Success does not mean delivered.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("SystemBroadcastListener", ShowroomKind.TILE, "Turns broadcasts into triggers."),
        ShowroomRelation("BroadcastToSystem", ShowroomKind.EVENT, "Publishes on the system channel."),
    ),
)

private fun TileSchemaBuilderScope.weighted(id: String, text: String, weight: Float, fill: Boolean = true) {
    SimpleText(
        id = id,
        text = text,
        typography = typographyBodyMedium(),
        style = {
            size(width = weightHorizontally(weight), height = wrapVertically())
            background(color(if (fill) themeColorPrimaryContainer() else themeColorSecondaryContainer()))
            padding(horizontal = 8, vertical = 8)
        }
    )
}

private fun sizeScopeEntry() = DocEntry(
    title = "Size and the LocalXScope",
    text = "Weight, span and flex only take effect when the direct parent provides the scope that understands them. Without it the instruction is ignored.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "Compose offers weight only inside a Row or Column, and a grid span only inside a grid. The renderers publish the matching scope as a CompositionLocal (LocalRowScope, LocalGridScope and so on), and the size modifier looks it up. If the lookup finds nothing, the modifier is a no-op.",
                "Every container renders its children inside ProvideParentScope, which sets the one scope it passes and clears all the others, so a scope never reaches a grandchild. Box, Surface, PullToRefresh, Shimmer, AdaptiveVisibility, Popup, Menu and SystemBroadcastListener pass a box scope, Card, LazyTiles and Column a column scope. A pager page, a carousel item, a cell of a lazy grid and a slot such as the headline of a ListItem get none.",
            ),
        ),
        DocPageSection(
            title = "Which scope each instruction needs",
            table = table(
                "Instruction" to 4, "Scope it looks up" to 3, "Without it" to 3,
                rows = listOf(
                    listOf("weightHorizontally", "Lazy list (a fraction of it), FlowRow or Row", "Ignored"),
                    listOf("weightVertically", "Lazy list (a fraction of it) or Column", "Ignored"),
                    listOf("spanHorizontally and spanVertically", "Grid", "Ignored"),
                    listOf("flexHorizontally", "FlexBox", "Ignored"),
                    listOf("FillRow (vertical)", "FlowRow", "Ignored"),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: the same weights in a Row and in a Box",
            demoCaption = "Both blocks hold two tiles with weights 1 and 3. In the Row they share the width in that proportion. In the Box the weight is not read, so each tile keeps the size of its content and they stack on top of each other.",
            demo = {
                line("ms_row_label", "In a Row")
                Row(style = full, arrangement = arrangeHorizontallySpacedBy(8)) {
                    weighted("ms_r1", "weight 1", 1f)
                    weighted("ms_r2", "weight 3", 3f, fill = false)
                }
                line("ms_box_label", "In a Box")
                Box(style = full) {
                    weighted("ms_b1", "weight 1", 1f)
                    weighted("ms_b2", "weight 3", 3f, fill = false)
                }
            },
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "An instruction without its scope is ignored silently. There is no error and no log.",
                ShowroomCalloutKind.TIP to "A custom container that wants weight, span or align in its children renders them inside ProvideParentScope, passing its own scope.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("Row", ShowroomKind.TILE, "Provides the row scope."),
        ShowroomRelation("Grid", ShowroomKind.TILE, "Provides the grid scope for span."),
        ShowroomRelation("FlexBox", ShowroomKind.TILE, "Provides the flex scope."),
    ),
)

private fun badgeEntry() = DocEntry(
    title = "Badge slot",
    text = "A notification count rides on another tile through two extensions, one that takes a text and one that takes a tile.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "badgedWith wraps an icon or label in a BadgedBox from a text. The navigation bar and rail items and the Tabs items use it. badgedWithTile wraps a tile slot, which is how Icon and IconButton take a Badge tile.",
                "The host keeps the badge as its own holder but does not list it among its tiles, so AddTiles on the host's children is untouched.",
            ),
        ),
        DocPageSection(
            title = "What the text means",
            table = table(
                "badgeText" to 3, "Result" to 7,
                rows = listOf(
                    listOf("null", "No badge. The content is returned unchanged."),
                    listOf("\"\" (empty)", "The small dot."),
                    listOf("any other text", "A pill with that text."),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: the three states, on Tabs and on IconButton",
            demoCaption = "Tab one has no badge, tab two has the dot and tab three has the text 5. The two icon buttons carry a Badge tile, one with a text and one empty.",
            demo = {
                Tabs(
                    id = "mbd_tabs",
                    selectedTabId = "one",
                    tabItems = {
                        addTab(id = "one", label = "One")
                        addTab(id = "two", label = "Two", badgeText = "")
                        addTab(id = "three", label = "Three", badgeText = "5")
                    },
                    events = {
                        listOf("one", "two", "three").forEach { tab ->
                            UpdateTiles(
                                trigger = EventTriggers.onTabItemClick(itemId = tab),
                                updates = { update("mbd_tabs", inlineTileUpdateData("selectedTabId" to tab)) }
                            )
                        }
                    }
                )
                Row(style = full, arrangement = arrangeHorizontallySpacedBy(16)) {
                    IconButton(icon = icon("notifications"), badge = { Badge(content = "3") })
                    IconButton(icon = icon("mail"), badge = { Badge() })
                    IconButton(icon = icon("settings"))
                }
            },
            callouts = listOf(
                ShowroomCalloutKind.INFO to "On IconButton the badge is not drawn while loading is true, and only the last tile of the badge block is used.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("Badge", ShowroomKind.TILE, "The tile that goes in a badge slot."),
        ShowroomRelation("Tabs", ShowroomKind.TILE, "Takes badgeText per tab."),
        ShowroomRelation("IconButton", ShowroomKind.TILE, "Takes a badge tile."),
    ),
)

private fun appearanceEntry() = DocEntry(
    title = "Appearance schemas: absent means the Compose default",
    text = "The colors and elevation of Material 3 components come in one schema per Compose type, with every field optional and absent by default.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "The client never builds a Compose colors object from scratch. It takes the variant's own default and copies only the fields that were set, so a schema that sets one color changes that one and keeps the rest of the theme.",
                "Elevation has no copy in Compose, so one recipe per variant fills every state, and a test keeps those recipes in sync with Material.",
                "A component border is a BorderStrokeSchema drawn along the shape of the component. It is a different thing from style.border, which draws around the tile's box.",
            ),
        ),
        DocPageSection(
            title = "Accepted colors and where they apply",
            table = table(
                "Field" to 3, "Accepts" to 7,
                rows = listOf(
                    listOf("Any appearance color", "Hex, RGBA, a theme role, or a theme role with alpha."),
                    listOf("A field left out", "The default of the variant, which follows the theme and its light or dark mode."),
                    listOf("colors on a tile", "One schema per tile, such as buttonColors for Button and iconButtonColors for IconButton."),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: one set field, the rest stays",
            demoCaption = "The first button sets nothing. The second sets only the container color. Its text color is still the default of the variant.",
            demo = {
                buttons {
                    Button(text = "No colors set")
                    Button(
                        text = "Only containerColor set",
                        colors = buttonColors(containerColor = color(themeColorTertiary()))
                    )
                    Button(
                        text = "Container and content set",
                        colors = buttonColors(
                            containerColor = color(themeColorTertiaryContainer()),
                            contentColor = color(themeColorTertiary())
                        )
                    )
                }
            },
        ),
    ),
    related = listOf(
        ShowroomRelation("Button", ShowroomKind.TILE, "Takes ButtonColorsSchema."),
    ),
)

private fun topBarScrollEntry() = DocEntry(
    title = "Screen-level TopAppBar scroll behavior",
    text = "Why a large top bar can collapse when an unrelated list on the same screen scrolls, with no field on that list.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "The screen renderer creates a holder for a scroll behavior and applies a nested scroll connection to the box that holds the tiles of the screen. The top bar renderer registers its scroll behavior in that holder. A list inside the box reports its scrolling to the connection, and the bar reacts.",
                "Because the holder keeps one behavior, the last top bar composed on the screen is the one that is registered. Only vertical scroll is relevant to the bar.",
            ),
        ),
        DocPageSection(
            title = "What this means when authoring",
            table = table(
                "Situation" to 4, "Result" to 6,
                rows = listOf(
                    listOf("A large or medium top bar and a LazyColumn on the screen", "The bar collapses as the list scrolls. No wiring is needed."),
                    listOf("Two top bars on the same screen", "Only the last one composed receives the scroll behavior."),
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "There is no live demo: it needs a screen whose own top bar is a tile of the screen. The page you are reading uses the host's bar. The rows above were read from ScreenTileRenderer.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("TopAppBar", ShowroomKind.TILE, "The bar that registers the behavior."),
    ),
)
