package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.search.ExpandedFullScreenSearchBar
import dev.catbit.mosaic.server.builder.tile.builders.search.roundedSearchBarClearIcon
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object ExpandedFullScreenSearchBarTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "ExpandedFullScreenSearchBar"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 search bar that expands to a full-screen dialog with the suggestions. The query and the expanded state are kept on the client.",
            code = """
                ExpandedFullScreenSearchBar(
                    query = "",
                    placeholder = "Search fruit",
                    leadingIcon = { Icon(icon = icon("search")) },
                    style = { size(width = fillHorizontally(), height = wrapVertically()) },
                    suggestions = {
                        SimpleText(text = "Apple", style = { padding(horizontal = 16, vertical = 12) })
                        SimpleText(text = "Banana", style = { padding(horizontal = 16, vertical = 12) })
                    }
                )
                """,
            related = listOf(
            tileRelation("SearchBar"),
            tileRelation("DockedSearchBar"),
            tileRelation("TextField"),
            ),
            variations = {
                ShowroomSubheading("query, placeholder, leadingIcon")
                ShowroomDemoCard(title = "A search bar with a leading icon") {
                    ExpandedFullScreenSearchBar(
                        id = "expandedfullscreensearchbar_fruit_demo",
                        query = "",
                        placeholder = "Search fruit",
                        leadingIcon = { Icon(icon = icon("search")) },
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        suggestions = {
                            Box(
                                style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 16, vertical = 12) },
                                events = {
                                    UpdateTiles(
                                        trigger = EventTriggers.onClick(),
                                        updates = {
                                            update(
                                                tileId = "expandedfullscreensearchbar_fruit_demo",
                                                updateData = inlineTileUpdateData("query" to "Apple", "expanded" to false)
                                            )
                                        }
                                    )
                                }
                            ) {
                                SimpleText(text = "Apple")
                            }
                            Box(
                                style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 16, vertical = 12) },
                                events = {
                                    UpdateTiles(
                                        trigger = EventTriggers.onClick(),
                                        updates = {
                                            update(
                                                tileId = "expandedfullscreensearchbar_fruit_demo",
                                                updateData = inlineTileUpdateData("query" to "Banana", "expanded" to false)
                                            )
                                        }
                                    )
                                }
                            ) {
                                SimpleText(text = "Banana")
                            }
                        }
                    )
                }

                ShowroomSubheading("trailingIcon, clearIconStyle")
                ShowroomDemoCard(title = "A trailing icon while empty and a rounded clear icon") {
                    ExpandedFullScreenSearchBar(
                        query = "",
                        placeholder = "Search",
                        trailingIcon = { Icon(icon = icon("mic")) },
                        clearIconStyle = roundedSearchBarClearIcon(),
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        suggestions = {
                            SimpleText(text = "Suggestion", style = { padding(horizontal = 16, vertical = 12) })
                        }
                    )
                }

                ShowroomSubheading("containerColor, dividerColor, tonalElevation, shadowElevation")
                ShowroomDemoCard(title = "Tertiary container") {
                    ExpandedFullScreenSearchBar(
                        query = "",
                        placeholder = "Search",
                        containerColor = color(themeColorTertiaryContainer()),
                        dividerColor = color(themeColorTertiary()),
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        suggestions = {
                            SimpleText(text = "Suggestion", style = { padding(horizontal = 16, vertical = 12) })
                        }
                    )
                }

                ShowroomSubheading("expanded, enabled")
                ShowroomDemoCard(title = "expanded = true opens the full-screen surface: the button sets it from the server, Escape closes it") {
                    Button(
                        text = "Open the search bar",
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = {
                                    update(tileId = "expandedfullscreensearchbar_expanded_demo", updateData = inlineTileUpdateData("expanded" to true))
                                }
                            )
                        }
                    )
                    ExpandedFullScreenSearchBar(
                        id = "expandedfullscreensearchbar_expanded_demo",
                        query = "ap",
                        placeholder = "Search",
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        suggestions = {
                            SimpleText(text = "Apple", style = { padding(horizontal = 16, vertical = 12) })
                        }
                    )
                }
                ShowroomDemoCard(title = "enabled = false: the field and its clear button ignore taps and typing") {
                    ExpandedFullScreenSearchBar(
                        query = "Disabled",
                        placeholder = "Search",
                        enabled = false,
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        suggestions = {
                            SimpleText(text = "Suggestion", style = { padding(horizontal = 16, vertical = 12) })
                        }
                    )
                }

                ShowroomSubheading("collapsedShape, dismissOnBackPress, dismissOnClickOutside")
                ShowroomDemoCard(title = "A squarer collapsed shape (8dp corners, the default is fully rounded) that stays open on outside taps") {
                    ExpandedFullScreenSearchBar(
                        query = "",
                        placeholder = "Search",
                        collapsedShape = roundedCornerShape(8),
                        dismissOnClickOutside = false,
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        suggestions = {
                            SimpleText(text = "Suggestion", style = { padding(horizontal = 16, vertical = 12) })
                        }
                    )
                }

                ShowroomSubheading("Triggers")
                ShowroomNote("OnQueryChanged, OnQueryCleared, OnSearch, OnSearchBarExpand and OnSearchBarCollapse.")
                ShowroomDemoCard(title = "Typing shows a snackbar") {
                    ExpandedFullScreenSearchBar(
                        query = "",
                        placeholder = "Type to search",
                        events = { DisplaySnackbar(trigger = EventTriggers.onQueryChanged(), message = "Query changed") },
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        suggestions = {
                            SimpleText(text = "Suggestion", style = { padding(horizontal = 16, vertical = 12) })
                        }
                    )
                }

            
            }
        )
    }
}
