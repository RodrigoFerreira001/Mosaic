package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.data.fullAccessMode
import dev.catbit.mosaic.server.builder.data.screenNavigationData
import dev.catbit.mosaic.server.builder.data.tile
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.event.builders.navigation.poppingUpTo
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NestedNavigationGraph
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

internal val navFull: StyleSchemaBuilderScope.() -> Unit = {
    size(width = fillHorizontally(), height = wrapVertically())
}

internal fun TileSchemaBuilderScope.navButtons(content: TileSchemaBuilderScope.() -> Unit) {
    FlowRow(
        style = navFull,
        horizontalArrangement = arrangeHorizontallySpacedBy(8),
        verticalArrangement = arrangeVerticallySpacedBy(8),
        tiles = content
    )
}

internal fun TileSchemaBuilderScope.navButton(
    text: String,
    tonal: Boolean = true,
    id: String = randomId(),
    enabled: Boolean = true,
    events: EventSchemaBuilderScope.() -> Unit,
) {
    Button(id = id, text = text, enabled = enabled, buttonType = if (tonal) filledTonalButton() else textButton(), events = events)
}

internal fun TileSchemaBuilderScope.backButton(prefix: String) {
    navButton("Back", tonal = false, id = "${prefix}_back", enabled = false) {
        NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "${prefix}_nav")
    }
}

internal fun TileSchemaBuilderScope.flowBox(
    prefix: String,
    entries: List<String>,
    height: Int = 96,
    receiver: Boolean = false,
) {
    Column(
        style = {
            size(width = fillHorizontally(), height = fixedVertically(height))
            background(color(themeColorSurfaceContainerHighest()))
            clip(roundedCornerShape(20))
        }
    ) {
        NestedNavigationGraph(
            id = "${prefix}_graph",
            navigatorId = "${prefix}_nav",
            startEntryId = "${prefix}_${entries.first()}",
            style = { size(width = fillHorizontally(), height = fillVertically()) },
            events = {
                entries.forEach { name ->
                    setText(EventTriggers.onNavigationEntrySet("${prefix}_$name"), "${prefix}_line", "On screen: $name")
                    setTileField(EventTriggers.onNavigationEntrySet("${prefix}_$name"), "${prefix}_back", "enabled", name != entries.first())
                }
            },
            entries = {
                entries.forEach { name ->
                    entry(
                        screenId = "${prefix}_$name",
                        initialEvents = {
                            if (receiver && name == entries.last()) {
                                GetData(
                                    trigger = EventTriggers.onDisplay(),
                                    readings = { reading(dataSource = screenNavigationData(), accessMode = fullAccessMode()) },
                                    events = {
                                        setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_received", "Received: <||>")
                                        setText(EventTriggers.onFailure(), "${prefix}_received", "Received: nothing")
                                    }
                                )
                            }
                        },
                        initialTiles = {
                            Column(
                                style = { size(width = fillHorizontally(), height = fillVertically()); padding(16) },
                                arrangement = arrangeVerticallySpacedBy(4)
                            ) {
                                SimpleText(text = "Screen $name", typography = typographyTitleMedium())
                                if (receiver && name == entries.last()) {
                                    SimpleText(id = "${prefix}_received", text = "Received: waiting", typography = typographyBodyMedium())
                                }
                            }
                        }
                    )
                }
            }
        )
    }
    SimpleText(id = "${prefix}_line", text = "On screen: ${entries.first()}", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()), style = navFull)
}

private fun ref(name: String, kind: String, description: String) =
    ShowroomProperty(name = name, type = kind, default = "", description = description)

internal fun navigateGuide() = listOf(
    navDestinationGuide(),
    navNavigatorIdGuide(),
    navPopUpToGuide(),
    navLaunchSingleTopGuide(),
    navDataGuide(),
    navChainGuide(),
)

private fun navDestinationGuide() = ShowroomPropertyGuide(
    name = "destination",
    signature = "String · required · the screen id of an entry in the graph",
    description = "The screen to open. It is the screenId of an entry declared in the graph named by navigatorId, and the entry is pushed on top of the back stack, so Back returns to the screen the user came from. " +
        "In a nested graph it is the id you gave to entry(screenId = ...), and in the app graph it is the id of a screen the server answers for.",
    points = listOf(
        "The destination is pushed, never swapped: use popUpTo when the screen it replaces must go.",
        "The screen already on top is not pushed again while launchSingleTop is on, which is the default.",
        "An id the graph does not declare is refused: nothing is pushed, onFailure fires with no data and the error is logged. The back stack stays as it was.",
    ),
    demo = {
        flowBox("ngd", listOf("a", "b", "c"))
        SimpleText(id = "ngd_result", text = "Nothing sent yet", typography = typographyBodyMedium(), style = navFull)
        navButtons {
            listOf("a", "b", "c").forEach { name ->
                navButton("Open $name") {
                    Navigate(
                        trigger = EventTriggers.onClick(),
                        navigatorId = "ngd_nav",
                        destination = "ngd_$name",
                        events = {
                            setText(EventTriggers.onSuccess(), "ngd_result", "onSuccess: opened $name")
                        }
                    )
                }
            }
            navButton("Open d, which is not declared", tonal = false) {
                Navigate(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "ngd_nav",
                    destination = "ngd_d",
                    events = {
                        setText(EventTriggers.onSuccess(), "ngd_result", "onSuccess: opened d")
                        setText(EventTriggers.onFailure(), "ngd_result", "onFailure: the graph does not declare d")
                    }
                )
            }
            backButton("ngd")
        }
    },
    code = """
        NestedNavigationGraph(
            navigatorId = "flow",
            startEntryId = "a",
            entries = {
                entry(screenId = "a", initialEvents = {}, initialTiles = { SimpleText(text = "Screen a") })
                entry(screenId = "b", initialEvents = {}, initialTiles = { SimpleText(text = "Screen b") })
            }
        )

        Navigate(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            destination = "b"
        )
        Navigate(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            destination = "d",
            events = { /* onFailure: the graph does not declare d */ }
        )
        NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "flow")
    """.trimIndent()
)

private fun navNavigatorIdGuide() = ShowroomPropertyGuide(
    name = "navigatorId",
    signature = "String · required · the id of a graph",
    description = "Which graph to navigate. Every Graph and NestedNavigationGraph registers under its own id, and the event goes to that graph wherever the button that fired it sits: a button outside a graph can drive it, and a button inside one graph can drive another. " +
        "The id of the app's main graph is \"root\".",
    points = listOf(
        "Nothing is inferred from where the event runs, so a copy-pasted button keeps driving the original graph until its navigatorId changes.",
        "An id no graph has registered fails: onFailure fires, with no data, and the error is logged.",
    ),
    demo = {
        flowBox("ngn1", listOf("a", "b", "c"), height = 72)
        flowBox("ngn2", listOf("x", "y", "z"), height = 72)
        SimpleText(id = "ngn_result", text = "Nothing sent yet", typography = typographyBodyMedium(), style = navFull)
        navButtons {
            navButton("Graph 1 to c") { Navigate(trigger = EventTriggers.onClick(), navigatorId = "ngn1_nav", destination = "ngn1_c") }
            navButton("Graph 2 to z") { Navigate(trigger = EventTriggers.onClick(), navigatorId = "ngn2_nav", destination = "ngn2_z") }
            navButton("Graph 1 to a", tonal = false) {
                Navigate(trigger = EventTriggers.onClick(), navigatorId = "ngn1_nav", destination = "ngn1_a", popUpTo = poppingUpTo("ngn1_a", inclusive = true))
            }
            navButton("Graph 2 to x", tonal = false) {
                Navigate(trigger = EventTriggers.onClick(), navigatorId = "ngn2_nav", destination = "ngn2_x", popUpTo = poppingUpTo("ngn2_x", inclusive = true))
            }
            navButton("A graph nobody registered") {
                Navigate(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "ghost",
                    destination = "anything",
                    events = {
                        setText(EventTriggers.onSuccess(), "ngn_result", "onSuccess")
                        setText(EventTriggers.onFailure(), "ngn_result", "onFailure: no graph is registered as ghost")
                    }
                )
            }
        }
    },
    code = """
        NestedNavigationGraph(navigatorId = "graph1", startEntryId = "a", entries = { /* a, b, c */ })
        NestedNavigationGraph(navigatorId = "graph2", startEntryId = "x", entries = { /* x, y, z */ })

        Navigate(trigger = EventTriggers.onClick(), navigatorId = "graph1", destination = "c")
        Navigate(trigger = EventTriggers.onClick(), navigatorId = "graph2", destination = "z")
        Navigate(
            trigger = EventTriggers.onClick(),
            navigatorId = "ghost",
            destination = "anything",
            events = { /* onFailure: no graph is registered as ghost */ }
        )
    """.trimIndent()
)

private val popUpToReference = listOf(
    ref("poppingUpTo(\"b\", inclusive = false)", "PopUpTo", "Pops every entry above b, keeps b, then pushes the destination. Back from the destination lands on b."),
    ref("poppingUpTo(\"b\", inclusive = true)", "PopUpTo", "Pops every entry above b and b itself, then pushes the destination. Back from the destination lands on whatever was under b."),
    ref("poppingUpTo(\"a\", inclusive = true)", "Reset", "With the first screen of the graph this clears the stack and leaves the destination alone: a fresh start."),
    ref("popUpTo = null", "Default", "Nothing is popped: the destination is only pushed."),
    ref("a screen not in the stack", "No match", "Nothing is popped, and the destination is pushed on top as usual."),
)

private fun navPopUpToGuide() = ShowroomPropertyGuide(
    name = "popUpTo",
    signature = "PopUpTo(destination, inclusive)? · default none",
    description = "Removes entries from the back stack before the destination is pushed, so a flow does not leave its own steps behind it. " +
        "destination is the screen to pop back to, and inclusive decides whether that screen is removed too.",
    points = listOf(
        "The pop runs before the push.",
        "Nothing is popped when launchSingleTop skips the call because the destination is already on top.",
        "Use it to end a flow (checkout, onboarding), to go back to a known screen with new content, and to restart a flow.",
    ),
    reference = popUpToReference,
    referenceHeaders = Triple("Value", "Kind", "Effect"),
    demo = {
        flowBox("ngp", listOf("a", "b", "c", "d"))
        SimpleText(text = "Try: Push b, Push c, then one of the two Go to d buttons, then Back.", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()), style = navFull)
        navButtons {
            navButton("Push b") { Navigate(trigger = EventTriggers.onClick(), navigatorId = "ngp_nav", destination = "ngp_b") }
            navButton("Push c") { Navigate(trigger = EventTriggers.onClick(), navigatorId = "ngp_nav", destination = "ngp_c") }
            navButton("Go to d popping b (inclusive = false)") {
                Navigate(trigger = EventTriggers.onClick(), navigatorId = "ngp_nav", destination = "ngp_d", popUpTo = poppingUpTo("ngp_b", inclusive = false))
            }
            navButton("Go to d popping b (inclusive = true)") {
                Navigate(trigger = EventTriggers.onClick(), navigatorId = "ngp_nav", destination = "ngp_d", popUpTo = poppingUpTo("ngp_b", inclusive = true))
            }
            backButton("ngp")
            navButton("Reset", tonal = false) {
                Navigate(trigger = EventTriggers.onClick(), navigatorId = "ngp_nav", destination = "ngp_a", popUpTo = poppingUpTo("ngp_a", inclusive = true))
            }
        }
    },
    code = """
        Navigate(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            destination = "d",
            popUpTo = poppingUpTo("b", inclusive = false)
        )
        Navigate(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            destination = "d",
            popUpTo = poppingUpTo("b", inclusive = true)
        )
        Navigate(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            destination = "a",
            popUpTo = poppingUpTo("a", inclusive = true)
        )
    """.trimIndent()
)

private fun navLaunchSingleTopGuide() = ShowroomPropertyGuide(
    name = "launchSingleTop",
    signature = "Boolean · default true",
    description = "Whether to skip the call when the destination is already the top entry. With true, navigating to the screen on top does nothing at all: nothing is pushed, popUpTo is not applied and the new data is not delivered. " +
        "With false, a new entry of the same screen is pushed on top of it with its own data, and Back returns to the previous one.",
    points = listOf(
        "In both cases onSuccess fires, because the call was made. Check the screen to see whether a new entry arrived.",
        "The default keeps a double tap from stacking the same screen twice.",
        "Use false when the screen on top has to open again with other data, such as a related item opened from an item's own detail.",
    ),
    demo = {
        flowBox("ngs", listOf("a", "b"), height = 120, receiver = true)
        SimpleText(id = "ngs_result", text = "Try: Open b with id 1, then one of the two id 2 buttons, then Back.", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()), style = navFull)
        navButtons {
            navButton("Open b with id 1") {
                Navigate(trigger = EventTriggers.onClick(), navigatorId = "ngs_nav", destination = "ngs_b", data = mapOf("id" to 1))
            }
            navButton("Open b with id 2, launchSingleTop true") {
                Navigate(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "ngs_nav",
                    destination = "ngs_b",
                    data = mapOf("id" to 2),
                    events = { setText(EventTriggers.onSuccess(), "ngs_result", "onSuccess, launchSingleTop true") }
                )
            }
            navButton("Open b with id 2, launchSingleTop false") {
                Navigate(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "ngs_nav",
                    destination = "ngs_b",
                    launchSingleTop = false,
                    data = mapOf("id" to 2),
                    events = { setText(EventTriggers.onSuccess(), "ngs_result", "onSuccess, launchSingleTop false") }
                )
            }
            backButton("ngs")
        }
    },
    code = """
        Navigate(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            destination = "b",
            launchSingleTop = false,
            data = mapOf("id" to 2)
        )
    """.trimIndent()
)

private val dataReference = listOf(
    ref("data = mapOf(\"k\" to v)", "Map<String, Any>", "Arguments fixed on the server. Values are never null: the DSL does not compile one, and a null written in the JSON makes the event fail to decode."),
    ref("incomingData", "Map", "If the event received a map, its entries are sent too. Anything else, including null, contributes nothing."),
    ref("same key in both", "Collision", "The value in data wins."),
    ref("null values", "Dropped", "A null in the incomingData map is removed, because navigation arguments are never null."),
    ref("reading them", "screenNavigationData()", "On the destination, read the arguments with GetData over screenNavigationData(). A screen the server answers for also receives them as query parameters."),
)

private fun navDataGuide() = ShowroomPropertyGuide(
    name = "data",
    signature = "Map<String, Any>? · default none",
    description = "The arguments the destination receives. They are the incomingData of the Navigate event, when it is a map, merged with this fixed map, and the result is what the destination reads. " +
        "That lets a screen carry both what the user produced a moment ago and what the server already knows.",
    points = listOf(
        "Send the id of what the user picked and let the destination load the rest, instead of copying the whole record.",
    ),
    reference = dataReference,
    referenceHeaders = Triple("Source", "Kind", "Effect"),
    demo = {
        TextField(id = "ngx_field", label = "Value typed by the user", style = navFull)
        flowBox("ngx", listOf("home", "receiver"), height = 120, receiver = true)
        navButtons {
            navButton("Send data only") {
                Navigate(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "ngx_nav",
                    destination = "ngx_receiver",
                    data = mapOf("source" to "the button", "plan" to "pro"),
                    popUpTo = poppingUpTo("ngx_home", inclusive = false)
                )
            }
            navButton("Send the typed value and data") {
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(dataSource = tile("ngx_field", "value"), accessMode = fullAccessMode()) },
                    events = {
                        Navigate(
                            trigger = EventTriggers.onSuccess(),
                            navigatorId = "ngx_nav",
                            destination = "ngx_receiver",
                            data = mapOf("source" to "the button"),
                            popUpTo = poppingUpTo("ngx_home", inclusive = false)
                        )
                    }
                )
            }
            navButton("Collision: data and the typed value both set value") {
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(dataSource = tile("ngx_field", "value"), accessMode = fullAccessMode()) },
                    events = {
                        Navigate(
                            trigger = EventTriggers.onSuccess(),
                            navigatorId = "ngx_nav",
                            destination = "ngx_receiver",
                            data = mapOf("value" to "set by data"),
                            popUpTo = poppingUpTo("ngx_home", inclusive = false)
                        )
                    }
                )
            }
            backButton("ngx")
        }
    },
    code = """
        Navigate(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            destination = "receiver",
            data = mapOf("source" to "the button", "plan" to "pro")
        )

        GetData(
            trigger = EventTriggers.onClick(),
            readings = { reading(dataSource = tile("field", "value"), accessMode = fullAccessMode()) },
            events = {
                Navigate(
                    trigger = EventTriggers.onSuccess(),
                    navigatorId = "flow",
                    destination = "receiver",
                    data = mapOf("source" to "the button")
                )
            }
        )

        entry(
            screenId = "receiver",
            initialEvents = {
                GetData(
                    trigger = EventTriggers.onDisplay(),
                    readings = { reading(dataSource = screenNavigationData(), accessMode = fullAccessMode()) },
                    events = { /* the arguments arrive as the incomingData */ }
                )
            },
            initialTiles = { /* ... */ }
        )
    """.trimIndent()
)

private fun navChainGuide() = ShowroomPropertyGuide(
    name = "trigger, events, id",
    signature = "EventTrigger · required · events and id optional",
    description = "trigger decides when to navigate. events are the children, wired to onSuccess when the navigation was performed and onFailure when the graph is unknown or refused it, and neither carries data. ",
    points = listOf(
        "A Navigate inside an onSuccess is a way to chain screens, but each one is pushed: pair it with popUpTo when the user should not go back through them.",
        "NavigateUp and NavigateClearingStack are the siblings for going back and for resetting a graph.",
    ),
    demo = {
        flowBox("ngc", listOf("a", "b"), height = 72)
        SimpleText(id = "ngc_result", text = "Nothing sent yet", typography = typographyBodyMedium(), style = navFull)
        navButtons {
            navButton("Navigate and report") {
                Navigate(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "ngc_nav",
                    destination = "ngc_b",
                    events = {
                        setText(EventTriggers.onSuccess(), "ngc_result", "onSuccess: the navigation was performed")
                        setText(EventTriggers.onFailure(), "ngc_result", "onFailure")
                    }
                )
            }
            navButton("Reset", tonal = false) {
                Navigate(trigger = EventTriggers.onClick(), navigatorId = "ngc_nav", destination = "ngc_a", popUpTo = poppingUpTo("ngc_a", inclusive = true))
                UpdateTiles(
                    trigger = EventTriggers.onClick(),
                    updates = { update("ngc_result", inlineTileUpdateData("text" to "Nothing sent yet")) }
                )
            }
        }
    },
    code = """
        Navigate(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            destination = "b",
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onSuccess(),
                    updates = { update("result", inlineTileUpdateData("text" to "navigation performed")) }
                )
            }
        )
    """.trimIndent()
)

internal fun TileSchemaBuilderScope.navigateUpLastEntryDemo(prefix: String = "nul") {
    flowBox(prefix, listOf("a", "b"))
    SimpleText(id = "${prefix}_result", text = "Nothing sent yet", typography = typographyBodyMedium(), style = navFull)
    navButtons {
        navButton("Open b") {
            Navigate(trigger = EventTriggers.onClick(), navigatorId = "${prefix}_nav", destination = "${prefix}_b")
        }
        navButton("NavigateUp") {
            NavigateUp(
                trigger = EventTriggers.onClick(),
                navigatorId = "${prefix}_nav",
                events = {
                    setText(EventTriggers.onSuccess(), "${prefix}_result", "onSuccess: an entry was popped")
                    setText(EventTriggers.onFailure(), "${prefix}_result", "onFailure: there is no entry to go back to")
                }
            )
        }
    }
}
