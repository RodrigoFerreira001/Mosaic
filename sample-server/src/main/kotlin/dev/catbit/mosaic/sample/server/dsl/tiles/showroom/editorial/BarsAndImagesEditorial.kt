package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeSpaceEvenly
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.resourcePainter
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.BottomAppBar
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.FlexibleBottomAppBar
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.TopAppBar
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.FloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.standardFloatingActionButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.image.AsyncImage
import dev.catbit.mosaic.server.builder.tile.builders.image.Image
import dev.catbit.mosaic.server.builder.tile.builders.image.cropContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.imageFitContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.urlImageModel
import dev.catbit.mosaic.server.builder.tile.builders.navigation.DismissibleNavigationDrawer
import dev.catbit.mosaic.server.builder.tile.builders.navigation.ModalNavigationDrawer
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NavigationDrawerItem
import dev.catbit.mosaic.server.builder.tile.builders.navigation.PermanentNavigationDrawer
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.tile.gone
import dev.catbit.mosaic.server.builder.tile.visible
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleLarge

internal fun barsAndImagesEditorial() = mapOf(
    "TopAppBar" to topAppBarEditorial(),
    "BottomAppBar" to bottomAppBarEditorial(),
    "FlexibleBottomAppBar" to flexibleBottomEditorial(),
    "Image" to imageEditorial(),
    "AsyncImage" to asyncImageEditorial(),
    "ModalNavigationDrawer" to drawerEditorial(DrawerKind.MODAL),
    "DismissibleNavigationDrawer" to drawerEditorial(DrawerKind.DISMISSIBLE),
    "PermanentNavigationDrawer" to drawerEditorial(DrawerKind.PERMANENT),
)


private fun topAppBarEditorial(): ShowroomEditorial {
    fun TileSchemaBuilderScope.selectionBar(p: String) {
        TopAppBar(
            id = "${p}_bar",
            style = { size(width = fillHorizontally(), height = wrapVertically()) },
            navigationIcon = {
                IconButton(icon = icon("arrow_back"), events = { toast(EventTriggers.onClick(), "Back") })
            },
            actions = {
                Row(id = "${p}_normal") {
                    IconButton(icon = icon("search"), events = { toast(EventTriggers.onClick(), "Search") })
                    IconButton(
                        icon = icon("checklist"),
                        events = { patch(EventTriggers.onClick(), hidden("${p}_normal"), shown("${p}_select"), FieldUpdate("${p}_title", "text", "Selecting")) }
                    )
                }
                Row(id = "${p}_select", visibility = gone()) {
                    IconButton(
                        icon = icon("delete"),
                        events = {
                            toast(EventTriggers.onClick(), "Deleted")
                            patch(EventTriggers.onClick(), shown("${p}_normal"), hidden("${p}_select"), FieldUpdate("${p}_title", "text", "Inbox"))
                        }
                    )
                    IconButton(
                        icon = icon("close"),
                        events = { patch(EventTriggers.onClick(), shown("${p}_normal"), hidden("${p}_select"), FieldUpdate("${p}_title", "text", "Inbox")) }
                    )
                }
            }
        ) {
            SimpleText(id = "${p}_title", text = "Inbox", typography = typographyTitleLarge())
        }
    }
    return ShowroomEditorial(
        summary = "The Material 3 top app bar: a title, a leading icon and trailing actions, in four heights.",
        overview = "TopAppBar fills three slots with ordinary tiles: `title` (required), `navigationIcon` and `actions`. `barStyle` picks the composable, DEFAULT, CENTER_ALIGNED, MEDIUM or LARGE, and " +
            "`scrollBehavior` makes the bar react to the screen's scroll. The bar fires no trigger of its own, so every reaction is wired on the tiles inside the slots, usually IconButtons.\n\n`title`, " +
            "`navigationIcon` and `subtitle` keep only the last tile declared in them, while `actions` lays all of its tiles in a row. Because the slots are tiles, the bar can change state at runtime like any other tile: patch the title's `text`, " +
            "or swap two groups of actions with `visibility`, which is how a selection mode is built.",
        use = listOf("The title and primary actions of a screen.", "A bar that changes mode, for example into a selection mode.", "A collapsing header with MEDIUM or LARGE and a scroll behavior.", "A screen that needs a back arrow."),
        avoid = listOf("Navigation between top-level destinations: a bar or a rail.", "More than three or four actions: move the rest into a Menu.", "A title that must wrap on several lines in DEFAULT: use MEDIUM or LARGE.", "Content that scrolls away with no reason: a plain Text."),
        mainDemo = {
            TopAppBar(
                id = "tb_try_bar",
                style = { size(width = fillHorizontally(), height = wrapVertically()) },
                navigationIcon = { IconButton(icon = icon("arrow_back"), events = { setText(EventTriggers.onClick(), "tb_try_line", "Back was tapped") }) },
                actions = { IconButton(icon = icon("refresh"), events = { setText(EventTriggers.onClick(), "tb_try_line", "Refresh was tapped") }) }
            ) { SimpleText(text = "Environments", typography = typographyTitleLarge()) }
            SimpleText(id = "tb_try_line", text = "Tap an icon", typography = typographyBodyLarge())
            Button(text = "Reset", buttonType = textButton(), events = { setText(EventTriggers.onClick(), "tb_try_line", "Tap an icon") })
        },
        useCases = listOf(
            ShowroomUseCase(
                title = "A mailbox bar with a selection mode",
                scenario = "Normally the bar shows Search and a Select action next to the title Inbox. Select hides that group, shows Delete and Cancel and renames the title to Selecting. Delete shows a message and goes back to the " +
                    "normal bar, and Cancel goes back without a message. Both exits restore the same title, so the bar can be entered and left as many times as needed.",
                code = """
                    TopAppBar(
                        navigationIcon = { IconButton(icon = icon("arrow_back")) },
                        actions = {
                            Row(id = "normal") {
                                IconButton(icon = icon("search"))
                                IconButton(icon = icon("checklist"), events = { /* hide normal, show select, title = Selecting */ })
                            }
                            Row(id = "select", visibility = gone()) {
                                IconButton(icon = icon("delete"))
                                IconButton(icon = icon("close"))
                            }
                        }
                    ) { SimpleText(id = "title", text = "Inbox") }
                """,
                demo = { selectionBar("tb_sel") }
            ),
            ShowroomUseCase(
                title = "A title that follows the folder",
                scenario = "Three buttons choose the folder and write its name into the title tile. The title tile is the only thing that changes, so the bar keeps its icons, and Reset returns to Inbox.",
                code = """
                    Button(
                        text = "Sent",
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onClick(),
                                updates = { update("folder_title", inlineTileUpdateData("text" to "Sent")) }
                            )
                        }
                    )
                """,
                demo = {
                    TopAppBar(
                        id = "tb_folder_bar",
                        style = { size(width = fillHorizontally(), height = wrapVertically()) },
                        actions = { IconButton(icon = icon("more_vert"), events = { toast(EventTriggers.onClick(), "More") }) }
                    ) { SimpleText(id = "tb_folder_title", text = "Inbox", typography = typographyTitleLarge()) }
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        listOf("Inbox", "Sent", "Drafts").forEach { name ->
                            Button(text = name, buttonType = outlinedButton(), events = { setText(EventTriggers.onClick(), "tb_folder_title", name) })
                        }
                    }
                }
            ),
        ),
        related = listOf(
            tileRelation("BottomAppBar", "The bar for the bottom edge"),
            tileRelation("IconButton", "The usual slot content"),
            tileRelation("Menu", "Overflow actions"),
            tileRelation("SearchBar", "A search that replaces the title"),
            eventRelation("Navigate", "The back arrow"),
            eventRelation("UpdateTiles", "Change the title or the actions"),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The bar fires no trigger. Wire events on the tiles inside `navigationIcon` and `actions`."),
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "`title` is required, and `title`, `navigationIcon` and `subtitle` keep only the last tile declared in them. `actions` takes several."),
            ShowroomCalloutContent(ShowroomCalloutKind.TIP, "A mode change is a swap of two groups by `visibility`, plus the title's `text`. Make every exit restore both."),
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`scrollBehavior` only reacts when the screen has scrolling content, and `subtitle` applies to DEFAULT only."),
        ),
    )
}

private fun bottomAppBarEditorial() = ShowroomEditorial(
    summary = "The Material 3 bottom app bar: actions on the leading side and an optional floating action button.",
    overview = "BottomAppBar lays its `actions` tiles in a row on the leading side and docks one optional `floatingActionButton` at the trailing edge. It fires no trigger and is not clickable itself, so the " +
        "behavior lives in the tiles you put inside it. The floating slot keeps only the last tile declared.\n\nBecause the actions are real tiles, the bar is a good place for a short-lived state: an action " +
        "can reveal a line of feedback with an Undo that must also be able to disappear, which is what the example below does.",
    use = listOf("The primary actions of a screen, within thumb reach.", "A screen with one main action, as the docked button.", "Feedback and Undo for a destructive action.", "A bar that complements the top bar."),
    avoid = listOf("Navigation between destinations: NavigationBar.", "More than four actions: use a menu.", "A free row of arbitrary content: FlexibleBottomAppBar.", "Several floating buttons: only the last one is kept."),
    mainDemo = {
        BottomAppBar(
            style = { size(width = fillHorizontally(), height = wrapVertically()) },
            actions = {
                IconButton(icon = icon("delete"), events = { setText(EventTriggers.onClick(), "bb_try_line", "Delete was tapped") })
                IconButton(icon = icon("share"), events = { setText(EventTriggers.onClick(), "bb_try_line", "Share was tapped") })
            },
            floatingActionButton = {
                FloatingActionButton(icon = icon("add"), size = standardFloatingActionButton(), events = { setText(EventTriggers.onClick(), "bb_try_line", "Add was tapped") })
            }
        )
        SimpleText(id = "bb_try_line", text = "Tap an action", typography = typographyBodyLarge())
        Button(text = "Reset", buttonType = textButton(), events = { setText(EventTriggers.onClick(), "bb_try_line", "Tap an action") })
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Delete with Undo",
            scenario = "Delete shows the line Message deleted together with an Undo button. Undo hides both and writes Restored. Tapping Delete twice leaves the same single line, because showing is idempotent, " +
                "and Reset hides the feedback entirely.",
            code = """
                BottomAppBar(
                    actions = {
                        IconButton(
                            icon = icon("delete"),
                            events = { /* show the line and Undo */ }
                        )
                    },
                    floatingActionButton = { FloatingActionButton(icon = icon("add"), size = standardFloatingActionButton()) }
                )
            """,
            demo = {
                BottomAppBar(
                    style = { size(width = fillHorizontally(), height = wrapVertically()) },
                    actions = {
                        IconButton(
                            icon = icon("delete"),
                            events = { patch(EventTriggers.onClick(), FieldUpdate("bb_del_line", "text", "Message deleted"), shown("bb_del_undo")) }
                        )
                        IconButton(icon = icon("archive"), events = { patch(EventTriggers.onClick(), FieldUpdate("bb_del_line", "text", "Message archived"), hidden("bb_del_undo")) })
                    },
                    floatingActionButton = {
                        FloatingActionButton(icon = icon("edit"), size = standardFloatingActionButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("bb_del_line", "text", "New message"), hidden("bb_del_undo")) })
                    }
                )
                FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(8), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                    SimpleText(id = "bb_del_line", text = "Nothing yet", typography = typographyBodyLarge())
                    Button(id = "bb_del_undo", text = "Undo", buttonType = textButton(), visibility = gone(), events = { patch(EventTriggers.onClick(), FieldUpdate("bb_del_line", "text", "Restored"), hidden("bb_del_undo")) })
                }
                Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("bb_del_line", "text", "Nothing yet"), hidden("bb_del_undo")) })
            }
        ),
    ),
    related = listOf(
        tileRelation("TopAppBar", "The bar for the top edge"),
        tileRelation("FlexibleBottomAppBar", "A bar with free content"),
        tileRelation("FloatingActionButton", "The docked button"),
        tileRelation("IconButton", "The usual actions"),
        eventRelation("DisplaySnackbar", "A message with an action"),
        eventRelation("UpdateTiles", "Show and hide the feedback"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The bar fires no trigger. Wire events on the tiles inside `actions` and `floatingActionButton`."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "`floatingActionButton` keeps only the last tile declared in it."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Every action that reveals feedback needs a way to hide it. Pair Undo with a Reset or a second action that clears the line."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "`containerInsets` is the bar's own window insets, set it to the navigation bar insets on edge-to-edge screens."),
    ),
)

private fun flexibleBottomEditorial() = ShowroomEditorial(
    summary = "The expressive bottom bar whose content tiles are laid out freely in a row.",
    overview = "FlexibleBottomAppBar is experimental and takes a `content` list of tiles placed along a row, with `horizontalArrangement` choosing the spacing and `expandedHeight` the height. There is no docked " +
        "button: anything you want in the bar is a content tile. It fires no trigger and is not clickable, so the controls inside carry the events.\n\nThat makes it the natural home for a compact control surface, " +
        "such as media controls, where one tile replaces another when the state changes. The example swaps Play and Pause by visibility, and both states are reachable from the other.",
    use = listOf("A set of controls with even spacing, such as media controls.", "A bar that mixes buttons and text.", "A taller bar that needs `expandedHeight`.", "Apps already using the expressive components."),
    avoid = listOf("A bar with a floating action button: BottomAppBar.", "Top-level navigation: NavigationBar.", "Stable production screens that cannot take an experimental API.", "A single action: a plain button."),
    mainDemo = {
        FlexibleBottomAppBar(
            horizontalArrangement = arrangeSpaceEvenly(),
            expandedHeight = 88
        ) {
            IconButton(icon = icon("home"), events = { setText(EventTriggers.onClick(), "fb_try_line", "Home") })
            IconButton(icon = icon("favorite"), events = { setText(EventTriggers.onClick(), "fb_try_line", "Favorites") })
            IconButton(icon = icon("person"), events = { setText(EventTriggers.onClick(), "fb_try_line", "Profile") })
        }
        SimpleText(id = "fb_try_line", text = "Tap an icon", typography = typographyBodyLarge())
        Button(text = "Reset", buttonType = textButton(), events = { setText(EventTriggers.onClick(), "fb_try_line", "Tap an icon") })
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "Media controls with Play and Pause",
            scenario = "Previous, a Play or Pause button and Next. Play hides itself and shows Pause and the line Playing, and Pause does the opposite. Previous and Next write which track change was asked and also " +
                "leave the player paused, so the pair is never out of sync. Reset returns to Paused.",
            code = """
                FlexibleBottomAppBar(horizontalArrangement = arrangeSpaceEvenly()) {
                    IconButton(icon = icon("skip_previous"))
                    IconButton(id = "play", icon = icon("play_arrow"))
                    IconButton(id = "pause", icon = icon("pause"), visibility = gone())
                    IconButton(icon = icon("skip_next"))
                }
            """,
            demo = {
                FlexibleBottomAppBar(horizontalArrangement = arrangeSpaceEvenly(), expandedHeight = 88) {
                    IconButton(icon = icon("skip_previous"), events = { patch(EventTriggers.onClick(), FieldUpdate("fb_media_line", "text", "Previous track, paused"), shown("fb_play"), hidden("fb_pause")) })
                    IconButton(id = "fb_play", icon = icon("play_arrow"), events = { patch(EventTriggers.onClick(), FieldUpdate("fb_media_line", "text", "Playing"), hidden("fb_play"), shown("fb_pause")) })
                    IconButton(id = "fb_pause", icon = icon("pause"), visibility = gone(), events = { patch(EventTriggers.onClick(), FieldUpdate("fb_media_line", "text", "Paused"), shown("fb_play"), hidden("fb_pause")) })
                    IconButton(icon = icon("skip_next"), events = { patch(EventTriggers.onClick(), FieldUpdate("fb_media_line", "text", "Next track, paused"), shown("fb_play"), hidden("fb_pause")) })
                }
                SimpleText(id = "fb_media_line", text = "Paused", typography = typographyBodyLarge())
                Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), FieldUpdate("fb_media_line", "text", "Paused"), shown("fb_play"), hidden("fb_pause")) })
            }
        ),
    ),
    related = listOf(
        tileRelation("BottomAppBar", "Actions plus a docked button"),
        tileRelation("TopAppBar", "The bar for the top edge"),
        tileRelation("IconButton", "The usual content"),
        tileRelation("NavigationBar", "Top-level destinations"),
        eventRelation("UpdateTiles", "Swap one control for another"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The bar fires no trigger and is not clickable. The controls in `content` carry the events."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "The component is experimental in Material 3 Expressive. Every field left null keeps the Compose default."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "When two controls replace each other, make every handler set both, so a tap on a neighbor cannot leave the pair out of sync."),
    ),
)

private fun imageEditorial() = ShowroomEditorial(
    summary = "A drawable bundled with the client, drawn by its resource name.",
    overview = "Image looks `resourceName` up in the client's drawable registry and draws it with a `contentScale`, an `alpha`, an `alignment` and an optional `colorFilter`. The image is part of the app, not " +
        "downloaded, so it is instant and works offline, but the name has to be registered by the client at startup: when nothing is registered under that name, nothing is drawn, with no fallback and no error.\n\n" +
        "An image can be tapped or long pressed. OnClick and OnLongPress fire only when the tile declares an event for them, and an image that is made tappable should have a `contentDescription`.",
    use = listOf("Logos, illustrations and decorations shipped with the app.", "An image that must work offline.", "A tappable picture with a click or long press.", "A tinted drawable with `colorFilter`."),
    avoid = listOf("Pictures from a server: AsyncImage.", "A small symbol: Icon.", "A name that the client may not have registered: nothing will be drawn.", "A picture that carries meaning with no `contentDescription`."),
    mainDemo = {
        Image(
            resourceName = "mosaic_logo",
            contentScale = imageFitContentScale(),
            contentDescription = "Mosaic logo",
            style = { size(width = fixedHorizontally(160), height = fixedVertically(160)) },
            events = {
                setText(EventTriggers.onClick(), "img_try_line", "Tapped")
                setText(EventTriggers.onLongPress(), "img_try_line", "Long pressed")
            }
        )
        SimpleText(id = "img_try_line", text = "Tap or hold the logo", typography = typographyBodyLarge())
        Button(text = "Reset", buttonType = textButton(), events = { setText(EventTriggers.onClick(), "img_try_line", "Tap or hold the logo") })
    },
    useCases = listOf(
        ShowroomUseCase(
            title = "A logo that reveals the version",
            scenario = "A tap on the logo shows the line Mosaic showroom with the About hint, and a second tap hides it again, so the line toggles instead of piling up. A long press writes a different line, so both " +
                "triggers are visible, and Reset hides everything.",
            code = """
                Image(
                    resourceName = "mosaic_logo",
                    contentDescription = "Mosaic logo",
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = { update("about_line", inlineTileUpdateData("visibility" to "VISIBLE")) }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onLongPress(),
                            updates = { update("about_line", inlineTileUpdateData("text" to "Hidden menu")) }
                        )
                    }
                )
            """,
            demo = {
                Image(
                    resourceName = "mosaic_logo",
                    contentScale = imageFitContentScale(),
                    contentDescription = "Mosaic logo",
                    style = { size(width = fixedHorizontally(120), height = fixedVertically(120)) },
                    events = {
                        patch(EventTriggers.onClick(), FieldUpdate("img_about_line", "text", "Mosaic showroom"), shown("img_about_line"))
                        patch(EventTriggers.onLongPress(), FieldUpdate("img_about_line", "text", "Long press: hidden menu"), shown("img_about_line"))
                    }
                )
                SimpleText(id = "img_about_line", text = "Mosaic showroom", typography = typographyBodyLarge(), visibility = gone())
                Button(text = "Reset", buttonType = textButton(), events = { hiddenOnly("img_about_line") })
            }
        ),
    ),
    related = listOf(
        tileRelation("AsyncImage", "Pictures loaded from a URL"),
        tileRelation("Icon", "Small symbols"),
        tileRelation("Card", "A picture inside a card"),
        eventRelation("DisplaySnackbar", "Feedback on a tap"),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "A `resourceName` that the client did not register draws nothing: no fallback and no error trigger."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "OnClick and OnLongPress fire only when the tile declares events for them. Without events there is no click target."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "`contentScale` matters only when the box has another aspect ratio than the picture. FIT shows it whole, CROP fills the box and cuts the edges."),
    ),
)

private fun EventSchemaBuilderScope.hiddenOnly(id: String) {
    patch(EventTriggers.onClick(), hidden(id))
}

private fun asyncImageEditorial(): ShowroomEditorial {
    val goodUrl = "https://picsum.photos/id/237/320/200"
    val brokenUrl = "https://invalid.example/missing.png"
    fun TileSchemaBuilderScope.statusImage(p: String, url: String) {
        AsyncImage(
            id = "${p}_img",
            model = urlImageModel(url),
            contentDescription = "Remote picture",
            contentScale = cropContentScale(),
            placeholder = resourcePainter("mosaic_logo"),
            error = resourcePainter("mosaic_logo"),
            style = { size(width = fixedHorizontally(240), height = fixedVertically(150)) },
            events = {
                setText(EventTriggers.onAsyncImageLoadStart(), "${p}_line", "Loading")
                setText(EventTriggers.onAsyncImageLoadSuccess(), "${p}_line", "Loaded")
                setText(EventTriggers.onAsyncImageLoadFailure(), "${p}_line", "Could not load, showing the fallback")
            }
        )
    }
    return ShowroomEditorial(
        summary = "An image loaded from a URL, bytes or base64, with placeholder, error and fallback painters.",
        overview = "AsyncImage hands its `model` to Coil: `urlImageModel(url)` for a remote picture, or bytes or base64 that the client decodes. While it loads it draws `placeholder`, when loading fails it draws `error`, " +
            "and when the model is empty, a blank URL for example, it draws `fallback`. It also fires three triggers, OnAsyncImageLoadStart, OnAsyncImageLoadSuccess and OnAsyncImageLoadFailure, and each can fire " +
            "more than once over the tile's lifetime.\n\nThose triggers are what make a remote picture honest in a real screen: they let you say Loading, hide the spinner once it is drawn and tell the user when it failed, " +
            "instead of leaving a blank box. The examples below load a real picture and an address that cannot load, side by side.",
        use = listOf("Avatars, covers and photos served by the backend.", "Pictures that change per user.", "Images that need loading and failure states.", "Bytes or base64 already in the response."),
        avoid = listOf("Drawables bundled with the app: Image.", "Tiny symbols: Icon.", "Screens that must work offline with no placeholder.", "A picture with no `contentDescription`."),
        mainDemo = {
            statusImage("ai_try", goodUrl)
            SimpleText(id = "ai_try_line", text = "Loading", typography = typographyBodyLarge())
        },
        useCases = listOf(
            ShowroomUseCase(
                title = "An avatar that reports its own loading state",
                scenario = "Two avatars sit side by side, one with a real address and one that cannot load. Each writes its state under itself: Loading while the request runs, Loaded when the picture is drawn, and Could not load " +
                    "when it fails, in which case the error painter is what the user sees, never an empty box.",
                code = """
                    AsyncImage(
                        model = urlImageModel(user.avatarUrl),
                        contentDescription = "Avatar",
                        placeholder = resourcePainter("avatar_placeholder"),
                        error = resourcePainter("avatar_placeholder"),
                        events = {
                            UpdateTiles(
                                trigger = EventTriggers.onAsyncImageLoadFailure(),
                                updates = { update("avatar_status", inlineTileUpdateData("text" to "Could not load")) }
                            )
                        }
                    )
                """,
                demo = {
                    FlowRow(horizontalArrangement = arrangeHorizontallySpacedBy(16), verticalArrangement = arrangeVerticallySpacedBy(8)) {
                        Column(arrangement = arrangeVerticallySpacedBy(8)) {
                            statusImage("ai_ok", goodUrl)
                            SimpleText(id = "ai_ok_line", text = "Loading", typography = typographyBodyLarge())
                        }
                        Column(arrangement = arrangeVerticallySpacedBy(8)) {
                            statusImage("ai_bad", brokenUrl)
                            SimpleText(id = "ai_bad_line", text = "Loading", typography = typographyBodyLarge())
                        }
                    }
                }
            ),
        ),
        related = listOf(
            tileRelation("Image", "Drawables bundled with the app"),
            tileRelation("Shimmer", "A skeleton while loading"),
            tileRelation("Icon", "Small symbols"),
            eventRelation("DisplaySnackbar", "Tell the user a picture failed"),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The three load triggers can each fire more than once, including on every reload caused by a new `model`."),
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "`error` null draws nothing when loading fails, and `fallback` null uses `error` for an empty model. Set both on anything a user looks at."),
            ShowroomCalloutContent(ShowroomCalloutKind.TIP, "`clipToBounds` is true by default. Combine CROP with a fixed size and a rounded `clip` for an avatar."),
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The demo with the real picture needs network access from the browser. Without it, both images show the error state."),
        ),
    )
}

private enum class DrawerKind(val tile: String) { MODAL("ModalNavigationDrawer"), DISMISSIBLE("DismissibleNavigationDrawer"), PERMANENT("PermanentNavigationDrawer") }

private val drawerIds = listOf("inbox", "sent", "trash")
private val drawerNames = listOf("Inbox", "Sent", "Trash")
private val drawerIcons = listOf("inbox", "send", "delete")

private fun drawerEditorial(kind: DrawerKind): ShowroomEditorial {
    val p = kind.tile.take(3).lowercase() + "d"
    val toggleable = kind != DrawerKind.PERMANENT
    fun TileSchemaBuilderScope.drawer(prefix: String, opened: Boolean) {
        val items: TileSchemaBuilderScope.() -> Unit = {
            drawerIds.forEachIndexed { i, id ->
                NavigationDrawerItem(
                    id = "${prefix}_$id",
                    label = drawerNames[i],
                    selected = i == 0,
                    icon = icon(drawerIcons[i]),
                    events = {
                        patch(
                            EventTriggers.onClick(),
                            *(drawerIds.mapIndexed { j, other -> FieldUpdate("${prefix}_$other", "selected", j == i) } +
                                FieldUpdate("${prefix}_line", "text", "${drawerNames[i]} is open") +
                                (if (toggleable) listOf(FieldUpdate("${prefix}_drawer", "opened", false)) else emptyList())).toTypedArray()
                        )
                    }
                )
            }
        }
        val content: TileSchemaBuilderScope.() -> Unit = {
            Column(arrangement = arrangeVerticallySpacedBy(8), style = { padding(16) }) {
                if (toggleable) {
                    IconButton(icon = icon("menu"), events = { patch(EventTriggers.onClick(), FieldUpdate("${prefix}_drawer", "opened", true)) })
                }
                SimpleText(id = "${prefix}_line", text = "Inbox is open", typography = typographyBodyLarge())
            }
        }
        val box: dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope.() -> Unit = { size(width = fillHorizontally(), height = fixedVertically(300)) }
        when (kind) {
            DrawerKind.MODAL -> ModalNavigationDrawer(
                id = "${prefix}_drawer", opened = opened, style = box, drawerContent = items, content = content,
                events = { patch(EventTriggers.onDrawerClose(), FieldUpdate("${prefix}_drawer", "opened", false)) }
            )
            DrawerKind.DISMISSIBLE -> DismissibleNavigationDrawer(
                id = "${prefix}_drawer", opened = opened, style = box, drawerContent = items, content = content,
                events = { patch(EventTriggers.onDrawerClose(), FieldUpdate("${prefix}_drawer", "opened", false)) }
            )
            DrawerKind.PERMANENT -> PermanentNavigationDrawer(id = "${prefix}_drawer", style = box, drawerContent = items, content = content)
        }
    }
    fun resetUpdates(prefix: String) = drawerIds.mapIndexed { j, id -> FieldUpdate("${prefix}_$id", "selected", j == 0) } +
        FieldUpdate("${prefix}_line", "text", "Inbox is open") + (if (toggleable) listOf(FieldUpdate("${prefix}_drawer", "opened", false)) else emptyList())
    return ShowroomEditorial(
        summary = when (kind) {
            DrawerKind.MODAL -> "A drawer that slides over the content with a scrim, closed by a tap outside or a swipe."
            DrawerKind.DISMISSIBLE -> "A drawer that pushes the content aside when open and that the user can dismiss."
            DrawerKind.PERMANENT -> "A drawer that is always visible beside the content, for wide screens."
        },
        overview = when (kind) {
            DrawerKind.MODAL -> "ModalNavigationDrawer draws `drawerContent` in a sheet over `content`, dims the content with a scrim and closes on a tap on the scrim or a swipe. `opened` says whether it is open, `gesturesEnabled` " +
                "can turn the swipe and the scrim tap off, and the colors, shape and elevation of the sheet are overridable. It fires OnDrawerOpen and OnDrawerClose."
            DrawerKind.DISMISSIBLE -> "DismissibleNavigationDrawer shows `drawerContent` beside `content` and pushes the content aside while it is open, instead of covering it. `opened` says whether it is open and " +
                "`gesturesEnabled` can turn the swipe off. It fires OnDrawerOpen and OnDrawerClose."
            DrawerKind.PERMANENT -> "PermanentNavigationDrawer always shows `drawerContent` next to `content`: there is no open state, no scrim and no gesture, and it fires no trigger. It suits wide windows, usually " +
                "next to a layout that switches to a modal drawer on narrow ones."
        } + "\n\nThe drawer holds ordinary tiles, typically NavigationDrawerItem, and the item selection is yours: a tap writes `selected` on every item${if (toggleable) " and closes the drawer by patching `opened` to false, " +
            "and a close by the user is also reported to the server, so the server's flag never stays open after the sheet is gone" else ""}.",
        use = when (kind) {
            DrawerKind.MODAL -> listOf("Many destinations on a phone.", "A menu opened from a menu icon.", "Destinations that should not take space until needed.", "A drawer closed by the user's tap outside.")
            DrawerKind.DISMISSIBLE -> listOf("Tablets and desktops where the content can move over.", "A drawer the user opens and closes while working.", "Keeping the content visible beside the drawer.", "A drawer toggled by a menu icon.")
            DrawerKind.PERMANENT -> listOf("Desktop-width windows.", "Destinations that should always be reachable.", "A layout with a stable left column.", "Pairing with a modal drawer on narrow windows.")
        },
        avoid = listOf("Three destinations: a bar.", "A compact layout with a permanent drawer: it takes the screen.", "A tap that does not close the drawer when it should.", "Items without a selection: write `selected` on every tap."),
        mainDemo = {
            drawer("${p}t", opened = kind == DrawerKind.PERMANENT)
            Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), *resetUpdates("${p}t").toTypedArray()) })
        },
        useCases = listOf(
            ShowroomUseCase(
                title = "A mailbox menu",
                scenario = "Inbox, Sent and Trash as drawer items." + if (toggleable) " The menu icon opens the drawer and a tap on an item selects it, writes it in the content and closes the drawer. Closing with a tap outside also resets the server's " +
                    "flag, so the menu icon opens it again every time, and Reset returns to Inbox with the drawer closed." else " A tap on an item selects it and writes it in the content, with the others unselected, and Reset returns to Inbox.",
                code = """
                    ${kind.tile}(
                        id = "mail_drawer",
                        ${if (toggleable) "opened = false," else ""}
                        drawerContent = {
                            NavigationDrawerItem(id = "inbox", label = "Inbox", selected = true, icon = icon("inbox"))
                            NavigationDrawerItem(id = "sent", label = "Sent", selected = false, icon = icon("send"))
                        },
                        content = { SimpleText(id = "mail_line", text = "Inbox is open") }
                    )
                """,
                demo = {
                    drawer(p, opened = kind == DrawerKind.PERMANENT)
                    Button(text = "Reset", buttonType = textButton(), events = { patch(EventTriggers.onClick(), *resetUpdates(p).toTypedArray()) })
                }
            ),
        ),
        related = listOf(
            tileRelation("NavigationDrawerItem", "The drawer's destinations"),
            tileRelation(if (kind == DrawerKind.MODAL) "DismissibleNavigationDrawer" else "ModalNavigationDrawer", "Another way to show the drawer"),
            tileRelation("NavigationRail", "Destinations as a narrow rail"),
            tileRelation("WideNavigationRail", "A rail that expands"),
            eventRelation("UpdateTiles", "Patch `opened` and `selected`"),
        ),
        callouts = listOf(
            ShowroomCalloutContent(ShowroomCalloutKind.INFO, if (toggleable) "OnDrawerOpen and OnDrawerClose fire when the drawer opens and closes, including when the user closes it." else "The drawer fires no trigger. The events live on the items and the content."),
            ShowroomCalloutContent(ShowroomCalloutKind.WARNING, if (toggleable) "A drawer closed by the user must also be closed on the server: patch `opened` to false on OnDrawerClose, or the menu icon's next patch will do nothing." else "There is no open state: on a narrow window the permanent drawer takes the screen. Switch to a modal drawer with AdaptiveVisibility."),
            ShowroomCalloutContent(ShowroomCalloutKind.TIP, "`drawerContent` and `content` are tile lists drawn in a column. A group of items is one piece of state, so a tap writes `selected` on every item."),
        ),
    )
}
