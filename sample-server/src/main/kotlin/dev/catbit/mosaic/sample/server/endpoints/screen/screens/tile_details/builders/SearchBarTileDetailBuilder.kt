package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.cutCornerShape
import dev.catbit.mosaic.server.builder.style.borderStroke
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.incomingTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyColumn
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.search.SearchBar
import dev.catbit.mosaic.server.builder.tile.builders.search.outlinedSearchBarClearIcon
import dev.catbit.mosaic.server.builder.tile.builders.search.roundedSearchBarClearIcon
import dev.catbit.mosaic.server.builder.tile.builders.search.sharpSearchBarClearIcon
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object SearchBarTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "SearchBar"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 search bar with a placeholder, optional leading/trailing icon, and " +
                    "a built-in animated clear button. Fixed height of 56dp. query is server-controlled — you " +
                    "need to resend it via UpdateTiles on every onQueryChanged to stay in sync. It's only the " +
                    "input field unless you give it suggestions, which open in a docked dropdown under it. " +
                    "To filter a list, pair it with a LazyColumn whose filterChildrenByTerm tracks the query, as shown below.",
            code = """
                SearchBar(
                    id = "searchBar",
                    placeholder = "Search environments...",
                    leadingIcon = { Icon(icon = icon("search")) },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onQueryChanged(),
                            updates = {
                                update(tileId = "searchBar", updateData = incomingTileUpdateData())
                                update(
                                    tileId = "environmentList",
                                    updateData = mappedIncomingTileUpdateData("filterChildrenByTerm" to "<//>")
                                )
                            }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onQueryCleared(),
                            updates = {
                                update(tileId = "searchBar", updateData = inlineTileUpdateData("query" to ""))
                                update(tileId = "environmentList", updateData = inlineTileUpdateData("filterChildrenByTerm" to null))
                            }
                        )
                        SendNetworkRequest(
                            trigger = EventTriggers.onSearch(),
                            request = get(url = "/search", queryParameters = { "q" to incomingData })
                        )
                    }
                )
                LazyColumn(id = "environmentList") {
                    environments.forEach { env -> SimpleText(text = env.name, searchableTerms = listOf(env.name)) }
                }
                """,
            related = listOf(
            tileRelation("TextField"),
            tileRelation("SuggestionChip"),
            tileRelation("LazyColumn"),
            ),
            variations = {
                ShowroomSubheading("Real usage: filtering a real list live")
                ShowroomDemoCard(title = "Type a fruit name — the list below filters via LazyColumn's filterChildrenByTerm") {
                    SearchBar(
                        id = "search_bar_filter_demo",
                        placeholder = "Search fruit...",
                        leadingIcon = { Icon(icon = icon("search")) },
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onQueryChanged(),
                                updates = {
                                    update(tileId = "search_bar_filter_demo", updateData = incomingTileUpdateData())
                                    update(
                                        tileId = "search_bar_filter_results",
                                        updateData = mappedIncomingTileUpdateData("filterChildrenByTerm" to "<//>")
                                    )
                                }
                            )
                            UpdateTiles(
                                trigger = EventTriggers.onQueryCleared(),
                                updates = {
                                    update(tileId = "search_bar_filter_demo", updateData = inlineTileUpdateData("query" to ""))
                                    update(tileId = "search_bar_filter_results", updateData = inlineTileUpdateData("filterChildrenByTerm" to null))
                                }
                            )
                            DisplaySnackbar(
                                trigger = EventTriggers.onSearch(),
                                message = "OnSearch fired — the IME search key was pressed"
                            )
                        }
                    )
                    LazyColumn(
                        id = "search_bar_filter_results",
                        style = { size(width = fillHorizontally(), height = fixedVertically(220)) },
                        arrangement = arrangeVerticallySpacedBy(4)
                    ) {
                        listOf("Apple", "Apricot", "Banana", "Blueberry", "Cherry", "Grape", "Mango", "Orange", "Papaya", "Peach")
                            .forEach { fruit ->
                                SimpleText(
                                    text = fruit,
                                    searchableTerms = listOf(fruit),
                                    style = { padding(vertical = 8) }
                                )
                            }
                    }
                }
                ShowroomNote(
                    text = "filterChildrenByTerm matches each child's own searchableTerms (case-insensitive " +
                        "substring) — children without searchableTerms are filtered out entirely, which is why " +
                        "every fruit item above declares its name as its searchableTerms."
                )

                ShowroomSubheading("leadingIcon vs trailingIcon")
                ShowroomDemoCard(title = "trailingIcon only shows while query is empty — cross-fades to the built-in clear button once you type") {
                    SearchBar(
                        id = "search_bar_leading_demo",
                        placeholder = "Leading icon only",
                        leadingIcon = { Icon(icon = icon("search")) },
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onQueryChanged(),
                                updates = { update(tileId = "search_bar_leading_demo", updateData = incomingTileUpdateData()) }
                            )
                            UpdateTiles(
                                trigger = EventTriggers.onQueryCleared(),
                                updates = { update(tileId = "search_bar_leading_demo", updateData = inlineTileUpdateData("query" to "")) }
                            )
                        }
                    )
                    SearchBar(
                        id = "search_bar_trailing_demo",
                        placeholder = "Leading + trailing icon",
                        leadingIcon = { Icon(icon = icon("search")) },
                        trailingIcon = { Icon(icon = icon("tune")) },
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onQueryChanged(),
                                updates = { update(tileId = "search_bar_trailing_demo", updateData = incomingTileUpdateData()) }
                            )
                            UpdateTiles(
                                trigger = EventTriggers.onQueryCleared(),
                                updates = { update(tileId = "search_bar_trailing_demo", updateData = inlineTileUpdateData("query" to "")) }
                            )
                        }
                    )
                    SimpleText(
                        text = "tune icon disappears as soon as you type — the clear button takes over the same slot",
                        color = color(themeColorOnSurfaceVariant())
                    )
                }

                ShowroomSubheading("clearIconStyle")
                ShowroomDemoCard(title = "outlinedSearchBarClearIcon(), roundedSearchBarClearIcon(), sharpSearchBarClearIcon() — each bar starts filled so its clear button is visible; tap it to empty the bar") {
                    SearchBar(
                        id = "search_bar_clear_outlined_demo",
                        placeholder = "Outlined clear icon",
                        query = "type here",
                        clearIconStyle = outlinedSearchBarClearIcon()
                    )
                    SearchBar(
                        id = "search_bar_clear_rounded_demo",
                        placeholder = "Rounded clear icon",
                        query = "type here",
                        clearIconStyle = roundedSearchBarClearIcon()
                    )
                    SearchBar(
                        id = "search_bar_clear_sharp_demo",
                        placeholder = "Sharp clear icon",
                        query = "type here",
                        clearIconStyle = sharpSearchBarClearIcon()
                    )
                }

                ShowroomSubheading("shape, containerColor, contentColor, elevations, border")
                ShowroomDemoCard(title = "A rectangular tertiary search bar with a 4dp shadow and a border") {
                    SearchBar(
                        placeholder = "Styled",
                        shape = cutCornerShape(all = 12),
                        containerColor = color(themeColorTertiaryContainer()),
                        contentColor = color(themeColorOnTertiaryContainer()),
                        shadowElevation = elevation(4),
                        border = borderStroke(color(themeColorTertiary()), 2)
                    )
                }

                ShowroomSubheading("suggestions and expanded")
                ShowroomDemoCard(title = "Focus the field: a docked dropdown opens under it. Suggestions are ordinary tiles, and SimpleText fires no trigger, so each one is wrapped in a Box with its own onClick event; a search, a tap outside or Back closes it") {
                    SearchBar(
                        id = "search_suggestions_demo",
                        placeholder = "Try focusing me",
                        suggestions = {
                            Box(
                                style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 16, vertical = 12) },
                                events = {
                                    DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Picked kotlin")
                                    UpdateTiles(
                                        trigger = EventTriggers.onClick(),
                                        updates = {
                                            update(
                                                tileId = "search_suggestions_demo",
                                                updateData = inlineTileUpdateData("query" to "kotlin", "expanded" to false)
                                            )
                                        }
                                    )
                                }
                            ) {
                                SimpleText(text = "Recent: kotlin")
                            }
                            Box(
                                style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 16, vertical = 12) },
                                events = {
                                    DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Picked compose")
                                    UpdateTiles(
                                        trigger = EventTriggers.onClick(),
                                        updates = {
                                            update(
                                                tileId = "search_suggestions_demo",
                                                updateData = inlineTileUpdateData("query" to "compose", "expanded" to false)
                                            )
                                        }
                                    )
                                }
                            ) {
                                SimpleText(text = "Recent: compose")
                            }
                            Box(
                                style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 16, vertical = 12) },
                                events = {
                                    DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Picked mosaic")
                                    UpdateTiles(
                                        trigger = EventTriggers.onClick(),
                                        updates = {
                                            update(
                                                tileId = "search_suggestions_demo",
                                                updateData = inlineTileUpdateData("query" to "mosaic", "expanded" to false)
                                            )
                                        }
                                    )
                                }
                            ) {
                                SimpleText(text = "Recent: mosaic")
                            }
                        },
                        events = {
                            DisplaySnackbar(trigger = EventTriggers.onSearchBarExpand(), message = "Suggestions opened")
                            DisplaySnackbar(trigger = EventTriggers.onSearchBarCollapse(), message = "Suggestions closed")
                        }
                    )
                }

            
            }
        )
    }
}
