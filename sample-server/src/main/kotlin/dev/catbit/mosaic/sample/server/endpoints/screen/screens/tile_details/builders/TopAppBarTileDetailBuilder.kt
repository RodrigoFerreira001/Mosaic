package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.exitUntilCollapsedScrollBehavior
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyColumn
import dev.catbit.mosaic.server.builder.style.topAppBarColors
import dev.catbit.mosaic.server.builder.style.paddingValues
import dev.catbit.mosaic.server.builder.style.containerInsetsStatusBar
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToCenter
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.app_bars.TopAppBarTileSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.TopAppBar
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object TopAppBarTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "TopAppBar"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "A Material 3 top bar in 4 styles: DEFAULT, CENTER_ALIGNED, MEDIUM (collapsible), " +
                    "and LARGE (collapsible). title, navigationIcon, and actions are independent slots — they " +
                    "aren't part of the normal RenderChildren tree. This is exactly the tile that builds the " +
                    "app bar on this very detail screen you're reading right now.",
            code = """
                TopAppBar(
                    id = "topBar",
                    barStyle = TopAppBarTileSchema.TopAppBarStyle.DEFAULT,
                    navigationIcon = {
                        IconButton(icon = icon("arrow_back"), events = { NavigateUp(trigger = EventTriggers.onClick()) })
                    },
                    actions = {
                        IconButton(icon = icon("settings"), events = { Navigate(trigger = EventTriggers.onClick(), destination = "settings") })
                    }
                ) {
                    SimpleText(text = "Environments", typography = typographyTitleLarge())
                }
                """,
            related = listOf(
            tileRelation("BottomAppBar"),
            tileRelation("IconButton"),
            tileRelation("NavigationBar"),
            ),
            variations = {
                ShowroomSubheading("scrollBehavior — the screen drives the bar")
                ShowroomDemoCard(title = "A LARGE bar with exitUntilCollapsedScrollBehavior(): scroll the list and the bar collapses; scrolling this page drives it too, and it expands again once the page is back at the top, since the screen is what applies the behavior") {
                    Column(style = { size(width = fillHorizontally(), height = fixedVertically(360)) }) {
                        TopAppBar(
                            barStyle = TopAppBarTileSchema.TopAppBarStyle.LARGE,
                            style = { size(width = fillHorizontally()) },
                            scrollBehavior = exitUntilCollapsedScrollBehavior(),
                            navigationIcon = { IconButton(icon = icon("menu")) }
                        ) { SimpleText(text = "Collapses on scroll") }
                        LazyColumn(style = { size(width = fillHorizontally(), height = weightVertically(1f)) }) {
                            repeat(20) { i -> SimpleText(text = "Row $i", style = { padding(horizontal = 16, vertical = 12) }) }
                        }
                    }
                }

                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Title + navigationIcon + action, each one really clickable") {
                    TopAppBar(
                        barStyle = TopAppBarTileSchema.TopAppBarStyle.CENTER_ALIGNED,
                        style = { size(width = fillHorizontally()) },
                        navigationIcon = {
                            IconButton(
                                icon = icon("menu"),
                                events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "navigationIcon clicked") }
                            )
                        },
                        actions = {
                            IconButton(
                                icon = icon("more_vert"),
                                events = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "action clicked") }
                            )
                        }
                    ) {
                        SimpleText(text = "CENTER_ALIGNED")
                    }
                }

                ShowroomSubheading("barStyle — the other 3 values")
                ShowroomDemoCard(title = "DEFAULT, MEDIUM, LARGE — without scrollBehavior none of them reacts to scrolling") {
                    Column(arrangement = arrangeVerticallySpacedBy(8)) {
                        TopAppBar(
                            barStyle = TopAppBarTileSchema.TopAppBarStyle.DEFAULT,
                            style = { size(width = fillHorizontally()) },
                            navigationIcon = { IconButton(icon = icon("menu")) }
                        ) { SimpleText(text = "DEFAULT") }
                        TopAppBar(
                            barStyle = TopAppBarTileSchema.TopAppBarStyle.MEDIUM,
                            style = { size(width = fillHorizontally()) },
                            navigationIcon = { IconButton(icon = icon("menu")) }
                        ) { SimpleText(text = "MEDIUM") }
                        TopAppBar(
                            barStyle = TopAppBarTileSchema.TopAppBarStyle.LARGE,
                            style = { size(width = fillHorizontally()) },
                            navigationIcon = { IconButton(icon = icon("menu")) }
                        ) { SimpleText(text = "LARGE") }
                    }
                }

                ShowroomSubheading("colors, expandedHeight, contentPadding")
                ShowroomDemoCard(title = "colors = topAppBarColors(containerColor, titleContentColor), expandedHeight = 96, contentPadding = 24dp") {
                    TopAppBar(
                        style = { size(width = fillHorizontally()) },
                        colors = topAppBarColors(
                            containerColor = color(themeColorPrimaryContainer()),
                            titleContentColor = color(themeColorOnPrimaryContainer())
                        ),
                        expandedHeight = 96,
                        contentPadding = paddingValues(horizontal = 24, vertical = 0),
                        navigationIcon = { IconButton(icon = icon("menu")) }
                    ) { SimpleText(text = "Custom colors and height") }
                }

                ShowroomSubheading("subtitle, titleHorizontalAlignment (Expressive overload)")
                ShowroomDemoCard(title = "A subtitle tile under the title and a centered title; experimental in the Material 3 version in use") {
                    TopAppBar(
                        style = { size(width = fillHorizontally()) },
                        expandedHeight = 88,
                        titleHorizontalAlignment = alignHorizontallyToCenter(),
                        subtitle = { SimpleText(text = "3 new messages") }
                    ) { SimpleText(text = "Inbox") }
                }

                ShowroomSubheading("collapsedHeight, containerInsets")
                ShowroomDemoCard(title = "A MEDIUM bar with collapsedHeight = 48 (the default is 64): scroll the list and the bar collapses to 48dp. collapsedHeight applies to MEDIUM and LARGE only; containerInsets = containerInsetsStatusBar() puts the background under the status bar") {
                    Column(style = { size(width = fillHorizontally(), height = fixedVertically(300)) }) {
                        TopAppBar(
                            barStyle = TopAppBarTileSchema.TopAppBarStyle.MEDIUM,
                            style = { size(width = fillHorizontally()) },
                            scrollBehavior = exitUntilCollapsedScrollBehavior(),
                            collapsedHeight = 48,
                            containerInsets = containerInsetsStatusBar()
                        ) { SimpleText(text = "MEDIUM, collapsed at 48dp") }
                        LazyColumn(style = { size(width = fillHorizontally(), height = weightVertically(1f)) }) {
                            repeat(20) { i -> SimpleText(text = "Row $i", style = { padding(horizontal = 16, vertical = 12) }) }
                        }
                    }
                }

            
            }
        )
    }
}
