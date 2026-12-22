package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.data.fullAccessMode
import dev.catbit.mosaic.server.builder.data.screenNavigationData
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.data.tile
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateClearingStack
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.navigation.NestedNavigationGraph
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun navigateClearingStackEditorial() = ShowroomEditorial(
    summary = "Replaces a navigator's whole back stack with one destination, so there is no history left to go back to.",
    overview = "NavigateClearingStack empties the back stack of a navigator and pushes the destination as its only entry. Everything the user walked through is gone, " +
        "including the start screen of the graph, and Back from the destination has nowhere to return to.\n\n" +
        "It is the move for a change of context, such as signing in or out. Like Navigate it carries data to the destination, and by default it does nothing when the destination is already on top.",
    use = listOf(
        "After a sign-in: the login screens leave the stack and the home screen becomes the only entry.",
        "After a sign-out or an expired session: the user lands on the login screen and cannot go back into the account.",
        "The end of an onboarding, so Back does not walk the user through it again.",
        "A reset of a flow that must start from a clean stack, carrying the reason as data.",
    ),
    avoid = listOf(
        "You want to keep part of the history: use Navigate with popUpTo, which drops only what is above a screen.",
        "You only want one step back: use NavigateUp.",
        "The user may need to return to what was there: clearing is not undoable, because the entries are gone.",
    ),
    mainDemo = {
        clearingMainDemo()
    },
    replacesVariations = true,
    propertyGuide = navigateClearingStackGuide(),
    useCases = listOf(signOutUseCase(), expiredSessionUseCase(), restartFlowUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "The start screen of a graph is removed too. After a clear the stack holds one entry, so NavigateUp fires onFailure until something is pushed on top."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "With launchSingleTop on, clearing to the screen that is already on top does nothing at all: the stack is not cleared and the data is not delivered. onSuccess still fires, because the call returned."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires when the call was made, with no data. onFailure fires when no navigator is registered under navigatorId or its graph does not declare destination. In both cases nothing changes."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "Only the stack of the named navigator is cleared. A nested graph clears its own stack and leaves the app's stack alone."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "The data is merged like in Navigate: map-shaped incomingData first, then the data parameter on top, and the null values of the incomingData are dropped. Send an id or a reason, and let the destination load the rest."
        ),
    ),
    related = listOf(
        eventRelation("Navigate", "Push a screen and keep the history"),
        eventRelation("NavigateUp", "Go back one step"),
        eventRelation("GetScreen", "Fetches the destination with the arguments"),
        eventRelation("RemoveData", "Clear the session data at sign-out"),
        tileRelation("NestedNavigationGraph", "A navigator inside a region of the screen"),
    ),
)

private fun TileSchemaBuilderScope.clearingGraph(
    prefix: String,
    screens: List<Triple<String, String, TileSchemaBuilderScope.() -> Unit>>,
    height: Int = 190,
    receiver: String? = null,
) {
    Column(style = { size(width = fillHorizontally(), height = fixedVertically(height)); background(color(themeColorSurfaceContainerHighest())); clip(roundedCornerShape(20)) }) {
        NestedNavigationGraph(
            id = "${prefix}_graph",
            navigatorId = "${prefix}_nav",
            startEntryId = "${prefix}_${screens.first().first}",
            style = { size(width = fillHorizontally(), height = fillVertically()) },
            entries = {
                screens.forEach { (name, title, actions) ->
                    entry(
                        screenId = "${prefix}_$name",
                        initialEvents = {
                            if (receiver == name) {
                                GetData(
                                    trigger = EventTriggers.onDisplay(),
                                    readings = { reading(dataSource = screenNavigationData(), accessMode = singleAccessMode("reason")) },
                                    events = {
                                        setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_received", "Reason: <||>")
                                        setText(EventTriggers.onFailure(), "${prefix}_received", "Reason: none")
                                    }
                                )
                            }
                        },
                        initialTiles = {
                            stepScreen(title, "Screen $name") {
                                actions()
                                if (receiver == name) SimpleText(id = "${prefix}_received", text = "Reason: none", typography = typographyBodyMedium())
                            }
                        }
                    )
                }
            }
        )
    }
}

private fun TileSchemaBuilderScope.clearingMainDemo() {
    SimpleText(id = "ncm_result", text = "Nothing sent yet", typography = typographyBodyMedium(), style = navFull)
    flowBox("ncm", listOf("a", "b", "c"), height = 96)
    navButtons {
        navButton("Open b") { Navigate(trigger = EventTriggers.onClick(), navigatorId = "ncm_nav", destination = "ncm_b") }
        navButton("Open c") { Navigate(trigger = EventTriggers.onClick(), navigatorId = "ncm_nav", destination = "ncm_c") }
        navButton("Clear to a") {
            NavigateClearingStack(
                trigger = EventTriggers.onClick(),
                navigatorId = "ncm_nav",
                destination = "ncm_a",
                events = { setText(EventTriggers.onSuccess(), "ncm_result", "onSuccess") }
            )
        }
        navButton("Clear to c") {
            NavigateClearingStack(
                trigger = EventTriggers.onClick(),
                navigatorId = "ncm_nav",
                destination = "ncm_c",
                events = { setText(EventTriggers.onSuccess(), "ncm_result", "onSuccess") }
            )
        }
        navButton("Up", tonal = false) {
            NavigateUp(
                trigger = EventTriggers.onClick(),
                navigatorId = "ncm_nav",
                events = {
                    setText(EventTriggers.onSuccess(), "ncm_result", "NavigateUp onSuccess")
                    setText(EventTriggers.onFailure(), "ncm_result", "NavigateUp onFailure: a single entry is left")
                }
            )
        }
    }
}

private fun navigateClearingStackGuide() = listOf(
    clearDestinationGuide(),
    clearNavigatorIdGuide(),
    clearDataGuide(),
    launchSingleTopGuide(),
)

private fun clearDestinationGuide() = ShowroomPropertyGuide(
    name = "destination",
    signature = "String · required · the screen id of an entry in the graph",
    description = "The screen that becomes the only entry. It is the screenId of an entry the graph of navigatorId declares. Everything that was on the stack is removed first, and the destination is pushed on the empty stack.",
    points = listOf(
        "An id the graph does not declare is refused: the stack is not cleared, onFailure fires with no data and the error is logged.",
        "The previous start screen cannot be reached again by Back. Only another Navigate or NavigateClearingStack can bring it back, as a new entry.",
    ),
    demo = {
        SimpleText(id = "ncd_result", text = "Nothing sent yet", typography = typographyBodyMedium(), style = navFull)
        flowBox("ncd", listOf("a", "b", "c"))
        navButtons {
            navButton("Open b") { Navigate(trigger = EventTriggers.onClick(), navigatorId = "ncd_nav", destination = "ncd_b") }
            navButton("Open c") { Navigate(trigger = EventTriggers.onClick(), navigatorId = "ncd_nav", destination = "ncd_c") }
            navButton("Clear to c") {
                NavigateClearingStack(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "ncd_nav",
                    destination = "ncd_c",
                    events = { setText(EventTriggers.onSuccess(), "ncd_result", "onSuccess: the stack now holds only c") }
                )
            }
            navButton("Clear to d, which is not declared", tonal = false) {
                NavigateClearingStack(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "ncd_nav",
                    destination = "ncd_d",
                    events = {
                        setText(EventTriggers.onSuccess(), "ncd_result", "onSuccess")
                        setText(EventTriggers.onFailure(), "ncd_result", "onFailure: the graph does not declare d, and the stack is untouched")
                    }
                )
            }
        }
    },
    code = """
        NavigateClearingStack(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            destination = "c"
        )
    """.trimIndent()
)

private fun clearNavigatorIdGuide() = ShowroomPropertyGuide(
    name = "navigatorId",
    signature = "String · required · the id of a graph",
    description = "Which back stack to clear. Each graph has its own stack, and the app's main graph is root by convention. Clearing one graph never touches another, so a nested graph can be reset while the app around it keeps its history.",
    points = listOf(
        "There is no default. An id that no graph has registered fires onFailure and nothing changes.",
    ),
    demo = {
        SimpleText(id = "ncn_result", text = "Nothing sent yet", typography = typographyBodyMedium(), style = navFull)
        flowBox("ncn1", listOf("a", "b", "c"), height = 72)
        flowBox("ncn2", listOf("x", "y", "z"), height = 72)
        navButtons {
            navButton("Graph 1 to c") { Navigate(trigger = EventTriggers.onClick(), navigatorId = "ncn1_nav", destination = "ncn1_c") }
            navButton("Graph 2 to z") { Navigate(trigger = EventTriggers.onClick(), navigatorId = "ncn2_nav", destination = "ncn2_z") }
            navButton("Clear graph 1 to b") {
                NavigateClearingStack(trigger = EventTriggers.onClick(), navigatorId = "ncn1_nav", destination = "ncn1_b")
            }
            navButton("Clear graph 2 to y") {
                NavigateClearingStack(trigger = EventTriggers.onClick(), navigatorId = "ncn2_nav", destination = "ncn2_y")
            }
            navButton("A graph nobody registered", tonal = false) {
                NavigateClearingStack(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "ghost",
                    destination = "anything",
                    events = {
                        setText(EventTriggers.onSuccess(), "ncn_result", "onSuccess")
                        setText(EventTriggers.onFailure(), "ncn_result", "onFailure: no graph is registered as ghost")
                    }
                )
            }
        }
    },
    code = """
        NavigateClearingStack(trigger = EventTriggers.onClick(), navigatorId = "graph1", destination = "b")
        NavigateClearingStack(trigger = EventTriggers.onClick(), navigatorId = "graph2", destination = "y")
    """.trimIndent()
)

private val clearDataReference = listOf(
    ShowroomProperty("incomingData", "Map", "", "Contributes its entries when it is a map. Null values are dropped."),
    ShowroomProperty("data", "Map? · null", "", "Fixed entries. They win over incomingData on a key clash."),
    ShowroomProperty("Anything else", "Not a map", "", "incomingData that is not a map contributes nothing."),
)

private fun clearDataGuide() = ShowroomPropertyGuide(
    name = "data",
    signature = "Map<String, Any>? · default none",
    description = "The arguments the destination receives, merged exactly like in Navigate: the incomingData of the event, when it is a map, with this fixed map on top, and the null values of the incomingData dropped. " +
        "The destination reads them from its navigation data, which is also what its GetScreen sends as query parameters.",
    reference = clearDataReference,
    referenceHeaders = Triple("Source", "Kind", "Effect"),
    points = listOf(
        "A reason or an id is the usual payload: it lets the new first screen say why the user is there.",
        "Nothing is delivered when launchSingleTop skips the call, because the screen on top is left as it is.",
    ),
    demo = {
        flowBox("ncx", listOf("home", "receiver"), height = 120, receiver = true)
        navButtons {
            navButton("Clear to the receiver with data") {
                NavigateClearingStack(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "ncx_nav",
                    destination = "ncx_receiver",
                    data = mapOf("reason" to "session expired", "plan" to "pro")
                )
            }
            navButton("Clear to home") {
                NavigateClearingStack(trigger = EventTriggers.onClick(), navigatorId = "ncx_nav", destination = "ncx_home")
            }
        }
    },
    code = """
        NavigateClearingStack(
            trigger = EventTriggers.onClick(),
            navigatorId = "app",
            destination = "login",
            data = mapOf("reason" to "session expired")
        )
    """.trimIndent()
)

private fun launchSingleTopGuide() = ShowroomPropertyGuide(
    name = "launchSingleTop",
    signature = "Boolean · default true",
    description = "Whether to skip the call when the destination is already the top entry. With true, clearing to the screen that is on top does nothing: the stack, the entry and its state stay. " +
        "With false, the stack is cleared and a new entry replaces it, so the screen starts again from nothing.",
    points = listOf(
        "In both cases onSuccess fires, because the call was made. Check the screen to see whether it was rebuilt.",
        "Use false when the same screen must be rebuilt with new data, such as a login screen that must clear a typed password.",
    ),
    demo = {
        SimpleText(id = "nlt_result", text = "Type something on screen b, then press one of the clear buttons", typography = typographyBodyMedium(), style = navFull)
        clearingGraph(
            prefix = "nlt",
            height = 230,
            screens = listOf(
                Triple("a", "Screen a") {
                    Button(text = "Open b", events = { Navigate(trigger = EventTriggers.onClick(), navigatorId = "nlt_nav", destination = "nlt_b") })
                },
                Triple("b", "Screen b") {
                    TextField(id = "nlt_field", label = "Type here", style = navFull)
                },
            )
        )
        navButtons {
            navButton("Open b") { Navigate(trigger = EventTriggers.onClick(), navigatorId = "nlt_nav", destination = "nlt_b") }
            navButton("Clear to b, launchSingleTop true") {
                NavigateClearingStack(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "nlt_nav",
                    destination = "nlt_b",
                    launchSingleTop = true,
                    events = { setText(EventTriggers.onSuccess(), "nlt_result", "onSuccess, launchSingleTop true") }
                )
            }
            navButton("Clear to b, launchSingleTop false") {
                NavigateClearingStack(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "nlt_nav",
                    destination = "nlt_b",
                    launchSingleTop = false,
                    events = { setText(EventTriggers.onSuccess(), "nlt_result", "onSuccess, launchSingleTop false") }
                )
            }
        }
    },
    code = """
        NavigateClearingStack(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            destination = "b",
            launchSingleTop = false
        )
    """.trimIndent()
)

private fun signOutUseCase() = ShowroomUseCase(
    title = "Sign out: land on the login and leave no way back",
    scenario = "Three screens inside a graph: login, home and account. Sign in goes to home, the account page has Sign out, and Sign out clears the stack to the login. " +
        "After it, Back has nothing to return to, so no one can step back into the account.",
    code = """
        Button(
            text = "Sign out",
            events = {
                NavigateClearingStack(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "app",
                    destination = "login"
                )
            }
        )
    """,
    demo = {
        clearingGraph(
            prefix = "nso",
            screens = listOf(
                Triple("login", "Login") {
                    Button(text = "Sign in", events = { NavigateClearingStack(trigger = EventTriggers.onClick(), navigatorId = "nso_nav", destination = "nso_home") })
                },
                Triple("home", "Home") {
                    Button(text = "Account", events = { Navigate(trigger = EventTriggers.onClick(), navigatorId = "nso_nav", destination = "nso_account") })
                },
                Triple("account", "Account") {
                    Button(text = "Sign out", events = { NavigateClearingStack(trigger = EventTriggers.onClick(), navigatorId = "nso_nav", destination = "nso_login") })
                    Button(text = "Back", buttonType = textButton(), events = { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "nso_nav") })
                },
            )
        )
    }
)

private fun expiredSessionUseCase() = ShowroomUseCase(
    title = "Session expired: the login says why",
    scenario = "Any screen can send the user to the login with a reason. The clear carries the reason as data, and the login reads its navigation data and shows it. " +
        "The first time the login is shown no reason was sent, so it says none.",
    code = """
        NavigateClearingStack(
            trigger = EventTriggers.onClick(),
            navigatorId = "app",
            destination = "login",
            data = mapOf("reason" to "session expired")
        )
    """,
    demo = {
        clearingGraph(
            prefix = "nex",
            receiver = "login",
            screens = listOf(
                Triple("login", "Login") {
                    Button(text = "Open the app", events = { Navigate(trigger = EventTriggers.onClick(), navigatorId = "nex_nav", destination = "nex_app") })
                },
                Triple("app", "The app") {
                    Button(
                        text = "Simulate an expired session",
                        events = {
                            NavigateClearingStack(
                                trigger = EventTriggers.onClick(),
                                navigatorId = "nex_nav",
                                destination = "nex_login",
                                data = mapOf("reason" to "session expired")
                            )
                        }
                    )
                },
            )
        )
    }
)

private fun restartFlowUseCase() = ShowroomUseCase(
    title = "Restart a flow from a clean stack",
    scenario = "A short flow of three steps. Restart clears the stack to step 1, so the old steps cannot be revisited. A restart built with popUpTo, instead, keeps what is below the screen it pops to.",
    code = """
        NavigateClearingStack(
            trigger = EventTriggers.onClick(),
            navigatorId = "flow",
            destination = "step1",
            launchSingleTop = false
        )
    """,
    demo = {
        clearingGraph(
            prefix = "nrf",
            screens = listOf(
                Triple("one", "Step 1") {
                    Button(text = "Next", events = { Navigate(trigger = EventTriggers.onClick(), navigatorId = "nrf_nav", destination = "nrf_two") })
                },
                Triple("two", "Step 2") {
                    Button(text = "Next", events = { Navigate(trigger = EventTriggers.onClick(), navigatorId = "nrf_nav", destination = "nrf_three") })
                },
                Triple("three", "Step 3") {
                    Button(
                        text = "Restart",
                        events = {
                            NavigateClearingStack(
                                trigger = EventTriggers.onClick(),
                                navigatorId = "nrf_nav",
                                destination = "nrf_one",
                                launchSingleTop = false
                            )
                        }
                    )
                    Button(text = "Back", buttonType = textButton(), events = { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "nrf_nav") })
                },
            )
        )
    }
)
