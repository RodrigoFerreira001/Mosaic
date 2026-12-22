package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.screen_demo.SCREEN_BROKEN_ID
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.screen_demo.SCREEN_DEMO_ID
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.event.builders.networking.httpPost
import dev.catbit.mosaic.server.builder.event.builders.networking.timeout
import dev.catbit.mosaic.server.builder.event.builders.screen.ChangeScreenState
import dev.catbit.mosaic.server.builder.event.builders.screen.GetScreen
import dev.catbit.mosaic.server.builder.event.builders.screen.RefreshScreen
import dev.catbit.mosaic.server.builder.event.builders.screen.successState
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

private const val SCREEN_MISSING_ID = "showroomScreenMissing"

internal fun screenFetchEventsEditorial() = mapOf(
    "GetScreen" to getScreenEditorial(),
    "RefreshScreen" to refreshScreenEditorial(),
)

private fun EventSchemaBuilderScope.getAndShow(
    prefix: String,
    method: HttpMethod = httpGet(),
    body: Any? = null,
    headers: Map<String, String>? = null,
    timeouts: TimeoutsSchema? = null,
    sendNavigationData: Boolean = true,
    navigationDataKeys: List<String>? = null,
    trigger: EventTrigger = EventTriggers.onClick(),
) {
    GetScreen(
        trigger = trigger,
        method = method,
        body = body,
        headers = headers,
        timeouts = timeouts,
        sendNavigationData = sendNavigationData,
        navigationDataKeys = navigationDataKeys,
        events = {
            setText(EventTriggers.onStart(), "${prefix}_result", "onStart · the request is going out")
            ChangeScreenState(trigger = EventTriggers.onSuccess(), state = successState())
            setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "onFailure · <||>")
        }
    )
}

private fun EventSchemaBuilderScope.refreshAndShow(
    prefix: String,
    method: HttpMethod = httpGet(),
    body: Any? = null,
    headers: Map<String, String>? = null,
    timeouts: TimeoutsSchema? = null,
    sendNavigationData: Boolean = true,
    navigationDataKeys: List<String>? = null,
) {
    RefreshScreen(
        trigger = EventTriggers.onClick(),
        method = method,
        body = body,
        headers = headers,
        timeouts = timeouts,
        sendNavigationData = sendNavigationData,
        navigationDataKeys = navigationDataKeys,
        events = {
            setText(EventTriggers.onSuccess(), "sd_time", "RefreshScreen · onSuccess ran on the new screen")
            setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "onFailure · <||>")
        }
    )
}

private val demoArguments = mapOf("plan" to "pro", "seats" to 3, "beta" to true, "tags" to listOf("a", "b"))

private fun TileSchemaBuilderScope.argumentsFrame(prefix: String, refresh: Boolean) {
    val navigator = "${prefix}_nav"
    screenFrame(prefix, startEntryId = "${prefix}_start") {
        screenEntry(
            prefix = prefix,
            screenId = "${prefix}_start",
            initialTiles = {
                screenPanel(prefix, "A screen with no arguments", "This one was opened without any") {
                    editButtons {
                        editButton("Open the demo screen with arguments") {
                            Navigate(trigger = EventTriggers.onClick(), navigatorId = navigator, destination = SCREEN_DEMO_ID, data = demoArguments)
                        }
                    }
                }
            }
        )
        screenEntry(
            prefix = prefix,
            initialTiles = {
                screenPanel(prefix, "Opened with plan, seats, beta and tags", "Nothing sent yet") {
                    editButtons {
                        if (refresh) {
                            editButton("All arguments") { refreshAndShow(prefix) }
                            editButton("None", tonal = false) { refreshAndShow(prefix, sendNavigationData = false) }
                            editButton("Only plan and beta", tonal = false) { refreshAndShow(prefix, navigationDataKeys = listOf("plan", "beta")) }
                        } else {
                            editButton("All arguments") { getAndShow(prefix) }
                            editButton("None", tonal = false) { getAndShow(prefix, sendNavigationData = false) }
                            editButton("Only plan and beta", tonal = false) { getAndShow(prefix, navigationDataKeys = listOf("plan", "beta")) }
                        }
                        editButton("Back", tonal = false) { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = navigator) }
                    }
                }
            }
        )
    }
}

private fun TileSchemaBuilderScope.missingFrame(prefix: String, screenId: String, listeners: List<Int>, refresh: Boolean) {
    simpleScreenFrame(prefix, screenId = screenId) {
        screenPanel(prefix, "Initial state") {
            editButtons {
                editButton("No status listener") {
                    if (refresh) refreshAndShow(prefix) else getAndShow(prefix)
                }
                listeners.forEach { status ->
                    editButton("Listener for $status", tonal = false) {
                        val trigger = EventTriggers.onClick()
                        if (refresh) {
                            RefreshScreen(
                                trigger = trigger,
                                events = {
                                    setTextFromIncoming(EventTriggers.onNetworkFailure(status), "${prefix}_result", "onNetworkFailure($status) · <||>")
                                    setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "onFailure · <||>")
                                }
                            )
                        } else {
                            GetScreen(
                                trigger = trigger,
                                events = {
                                    setTextFromIncoming(EventTriggers.onNetworkFailure(status), "${prefix}_result", "onNetworkFailure($status) · <||>")
                                    setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "onFailure · <||>")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private enum class FetchOption(val label: String) {
    GET("GET"),
    POST("POST with a body"),
    GET_WITH_BODY("GET with a body"),
    HEADER("With a header"),
    SLOW("Slow server, 1 s limit"),
}

private fun TileSchemaBuilderScope.optionsFrame(prefix: String, refresh: Boolean, options: List<FetchOption>) {
    simpleScreenFrame(prefix) {
        screenPanel(prefix, "Initial state") {
            editButtons {
                options.forEachIndexed { index, option ->
                    editButton(option.label, tonal = index == 0) {
                        val method = if (option == FetchOption.POST) httpPost() else httpGet()
                        val body = if (option == FetchOption.POST || option == FetchOption.GET_WITH_BODY) mapOf("note" to "hello") else null
                        val headers = when (option) {
                            FetchOption.HEADER -> mapOf("X-Demo-Mode" to "sent by the event")
                            FetchOption.SLOW -> mapOf("X-Demo-Delay-Ms" to "3000")
                            else -> null
                        }
                        val timeouts = if (option == FetchOption.SLOW) timeout(requestTimeoutMillis = 1000) else null
                        if (refresh) {
                            refreshAndShow(prefix, method = method, body = body, headers = headers, timeouts = timeouts)
                        } else {
                            getAndShow(prefix, method = method, body = body, headers = headers, timeouts = timeouts)
                        }
                    }
                }
            }
        }
    }
}

private fun getScreenEditorial() = ShowroomEditorial(
    summary = "Fetches the payload of the screen the event lives in and passes it on, without applying it.",
    overview = "GetScreen requests the screen by its own id and hands the result to its child events as a ScreenModel. It installs nothing: the screen stays as it is until a ChangeScreenState puts the model in place, which is what lets you decide when, and in what order, the new content appears.\n\n" +
        "It acts on the screen that holds the event, so every demo below runs in a small screen of its own inside a NestedNavigationGraph. The server answers that screen with the time it was fetched, the method, the query arguments, the header and the body it received, so each option can be seen in the result.\n\n" +
        "onStart fires before the request, onSuccess with the ScreenModel, and onFailure with the Throwable. onNetworkFailure(status) fires only for an HTTP error whose exact status has an event wired to it.",
    use = listOf(
        "Loading a screen with your own loading and error flow.",
        "Fetching content now and applying it later, or only when something else is ready.",
        "Sending the request with a method, body, headers or limits of your own.",
    ),
    avoid = listOf(
        "Refetching the current screen and installing it at once: RefreshScreen does both.",
        "Expecting it to change anything on its own: it only passes the model on.",
        "Fetching a screen other than the one the event lives in: the id is always its own.",
    ),
    mainDemo = {
        simpleScreenFrame("gs_m") {
            screenPanel("gs_m", "Initial state") {
                editButtons {
                    editButton("GetScreen only") {
                        GetScreen(
                            trigger = EventTriggers.onClick(),
                            events = {
                                setText(EventTriggers.onStart(), "gs_m_result", "onStart")
                                setText(EventTriggers.onSuccess(), "gs_m_result", "onSuccess · the model came back and was not applied")
                                setTextFromIncoming(EventTriggers.onFailure(), "gs_m_result", "onFailure · <||>")
                            }
                        )
                    }
                    editButton("GetScreen, then apply", tonal = false) { getAndShow("gs_m") }
                }
            }
        }
    },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "method and body",
            signature = "HttpMethod · default GET · body: Any? · default null",
            description = "The method is GET unless set; httpPost(), httpPut(), httpPatch() and httpDelete() choose another. The body is sent as JSON. A GET cannot carry one: with a body of its own or one staged by SetIncomingDataToNetworkParamsHolderBody it fails with a GetRequestWithBodyException before anything is sent, the staged parameters are still cleared, and onFailure fires with the error. The sample server answers this screen for GET and POST, and the result lists the method and the body it received.",
            demo = { optionsFrame("gs_b", refresh = false, options = listOf(FetchOption.GET, FetchOption.POST, FetchOption.GET_WITH_BODY)) },
            code = """
                GetScreen(
                    trigger = EventTriggers.onClick(),
                    method = httpPost(),
                    body = mapOf("note" to "hello"),
                    events = {
                        ChangeScreenState(trigger = EventTriggers.onSuccess(), state = successState())
                    }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "headers",
            signature = "Map<String, String>? · default null",
            description = "Extra headers sent with the request. The sample server echoes X-Demo-Mode in the result. Press the second button and read the Header line of the fetched content.",
            demo = { optionsFrame("gs_h", refresh = false, options = listOf(FetchOption.GET, FetchOption.HEADER)) },
            code = """
                GetScreen(
                    trigger = EventTriggers.onClick(),
                    headers = mapOf("X-Demo-Mode" to "sent by the event"),
                    events = {
                        ChangeScreenState(trigger = EventTriggers.onSuccess(), state = successState())
                    }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "timeouts",
            signature = "TimeoutsSchema? · default null (client defaults)",
            description = "Per-request limits built with timeout(). A request that goes over fails with the Throwable. But the client keeps the last answer for each screen: when a request fails for a reason other than an HTTP error and a copy is already cached, that copy is returned and onSuccess fires. So the slow request fails the first time the screen is requested and succeeds with the old copy afterwards, here or in another demo that fetched the same screen.",
            demo = { optionsFrame("gs_t", refresh = false, options = listOf(FetchOption.GET, FetchOption.SLOW)) },
            code = """
                GetScreen(
                    trigger = EventTriggers.onClick(),
                    timeouts = timeout(requestTimeoutMillis = 1000),
                    events = {
                        ChangeScreenState(trigger = EventTriggers.onSuccess(), state = successState())
                        UpdateTiles(
                            trigger = EventTriggers.onFailure(),
                            updates = { update("status", mappedIncomingTileUpdateData("text" to "<||>")) }
                        )
                    }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "sendNavigationData and navigationDataKeys",
            signature = "Boolean · default true  ·  List<String>? · default null",
            description = "The arguments the screen was opened with are sent as query parameters. Only strings, booleans and numbers go: the list in the demo is left out. sendNavigationData = false sends none, and navigationDataKeys names the only keys to send.",
            demo = { argumentsFrame("gs_a", refresh = false) },
            code = """
                Navigate(
                    trigger = EventTriggers.onClick(),
                    navigatorId = "frame",
                    destination = "orders",
                    data = mapOf("plan" to "pro", "seats" to 3, "tags" to listOf("a", "b"))
                )

                GetScreen(trigger = EventTriggers.onClick(), navigationDataKeys = listOf("plan"))

                GetScreen(trigger = EventTriggers.onClick(), sendNavigationData = false)
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "onFailure and onNetworkFailure",
            signature = "an HTTP error: 404 and 500 below",
            description = "A failure fires onFailure with the Throwable. When it is an HTTP error and this event has a child wired to that exact status with onNetworkFailure(status), that one fires instead, with the failure. Only one of the two fires. The first screen does not exist on the server (404) and the second fails on purpose (500).",
            demo = {
                missingFrame("gs_n404", SCREEN_MISSING_ID, listeners = listOf(404, 500), refresh = false)
                missingFrame("gs_n500", SCREEN_BROKEN_ID, listeners = listOf(404, 500), refresh = false)
            },
            code = """
                GetScreen(
                    trigger = EventTriggers.onClick(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onNetworkFailure(404),
                            updates = { update("status", mappedIncomingTileUpdateData("text" to "<||>")) }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onFailure(),
                            updates = { update("status", mappedIncomingTileUpdateData("text" to "<||>")) }
                        )
                    }
                )
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "A screen that loads on display",
            scenario = "The entry fetches its own content when it is displayed, installs it on success and shows its failure state otherwise.",
            code = """
                entry(
                    screenId = "orders",
                    initialEvents = {
                        GetScreen(
                            trigger = EventTriggers.onDisplay(),
                            events = {
                                ChangeScreenState(trigger = EventTriggers.onSuccess(), state = successState())
                                ChangeScreenState(trigger = EventTriggers.onFailure(), state = failureState())
                            }
                        )
                    }
                )
            """.trimIndent(),
            demo = {
                simpleScreenFrame("gs_u1") {
                    screenPanel("gs_u1", "Initial state") {
                        editButtons {
                            editButton("Load the screen") { getAndShow("gs_u1") }
                        }
                    }
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "GetScreen does not change the screen. Without a ChangeScreenState on its onSuccess, the model is fetched and thrown away."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The request always targets the id of the screen the event lives in."),
    ),
    related = listOf(
        eventRelation("ChangeScreenState", "Installs the model GetScreen brings"),
        eventRelation("RefreshScreen", "Fetches and installs in one go"),
        eventRelation("SendNetworkRequest", "A request to any URL"),
    ),
)

private fun refreshScreenEditorial() = ShowroomEditorial(
    summary = "Fetches the screen the event lives in again and installs the result.",
    overview = "RefreshScreen sends the screen back to Initial, requests it by its own id and then moves it to Success with the new content or to Failure. Unlike GetScreen, nothing else is needed to install the answer. While it loads, the screen shows its initialTiles, which in the demos below are the buttons, and the server delays the Refresh button of the fetched content by a second so the Initial state can be seen.\n\n" +
        "It acts on the screen that holds the event, so every demo runs in a small screen of its own inside a NestedNavigationGraph. onSuccess fires after the new content is installed and carries the ScreenModel, and onFailure after the screen is moved to Failure and carries the Throwable. onNetworkFailure(status) fires instead of onFailure for an HTTP error whose exact status has an event wired to it.",
    use = listOf(
        "A manual or pull-to-refresh reload of a whole screen.",
        "A Try again button on a screen that failed.",
        "Reloading after a change that the screen's content depends on.",
    ),
    avoid = listOf(
        "Updating a single tile: UpdateTiles or GetData change only what you name.",
        "Custom loading flows: GetScreen with ChangeScreenState gives you the steps.",
    ),
    mainDemo = {
        simpleScreenFrame("rs_m") {
            screenPanel("rs_m", "Initial state") {
                editButtons {
                    editButton("Refresh") { refreshAndShow("rs_m") }
                }
            }
        }
    },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "What the screen goes through",
            signature = "Initial, then Success or Failure",
            description = "Press Refresh in the fetched content several times: each press shows the initial state for a moment and then new content with a new time. When the request fails, the screen ends in its failure state instead, and the error is in the child onFailure.",
            demo = {
                simpleScreenFrame("rs_p") {
                    screenPanel("rs_p", "Initial state") {
                        editButtons {
                            editButton("Refresh") { refreshAndShow("rs_p") }
                        }
                    }
                }
                simpleScreenFrame("rs_q", screenId = SCREEN_MISSING_ID) {
                    screenPanel("rs_q", "Initial state") {
                        editButtons {
                            editButton("Refresh a screen that fails") { refreshAndShow("rs_q") }
                        }
                    }
                }
            },
            code = """
                RefreshScreen(
                    trigger = EventTriggers.onClick(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onFailure(),
                            updates = { update("status", mappedIncomingTileUpdateData("text" to "<||>")) }
                        )
                    }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "method, body, headers and timeouts",
            signature = "same as GetScreen",
            description = "The request is shaped exactly as in GetScreen: GET by default, a JSON body, extra headers and per-request limits; a GET with a body fails before anything is sent and the screen goes to its failure state, with the same cache fallback when a request fails for a reason other than an HTTP error and a copy is cached.",
            demo = { optionsFrame("rs_o", refresh = true, options = FetchOption.entries) },
            code = """
                RefreshScreen(
                    trigger = EventTriggers.onClick(),
                    method = httpPost(),
                    body = mapOf("note" to "hello"),
                    headers = mapOf("X-Demo-Mode" to "sent by the event"),
                    timeouts = timeout(requestTimeoutMillis = 1000)
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "sendNavigationData and navigationDataKeys",
            signature = "Boolean · default true  ·  List<String>? · default null",
            description = "The arguments the screen was opened with are sent as query parameters, as in GetScreen: only strings, booleans and numbers, none with sendNavigationData = false, and only the named ones with navigationDataKeys.",
            demo = { argumentsFrame("rs_a", refresh = true) },
            code = """
                RefreshScreen(trigger = EventTriggers.onClick(), navigationDataKeys = listOf("plan"))

                RefreshScreen(trigger = EventTriggers.onClick(), sendNavigationData = false)
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "onFailure and onNetworkFailure",
            signature = "an HTTP error: 404 and 500 below",
            description = "As in GetScreen, an HTTP error fires onNetworkFailure(status) when this event has a child for that exact status, and onFailure otherwise. Either way the screen ends in its failure state.",
            demo = {
                missingFrame("rs_n404", SCREEN_MISSING_ID, listeners = listOf(404, 500), refresh = true)
                missingFrame("rs_n500", SCREEN_BROKEN_ID, listeners = listOf(404, 500), refresh = true)
            },
            code = """
                RefreshScreen(
                    trigger = EventTriggers.onClick(),
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onNetworkFailure(404),
                            updates = { update("status", mappedIncomingTileUpdateData("text" to "<||>")) }
                        )
                    }
                )
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Try again on a failed screen",
            scenario = "The failure screen offers a button that reloads the whole screen in one event.",
            code = """
                entry(
                    screenId = "orders",
                    failureTiles = {
                        Button(
                            text = "Try again",
                            events = { RefreshScreen(trigger = EventTriggers.onClick()) }
                        )
                    }
                )
            """.trimIndent(),
            demo = {
                simpleScreenFrame("rs_u1", screenId = SCREEN_MISSING_ID) {
                    screenPanel("rs_u1", "Initial state") {
                        editButtons {
                            editButton("Refresh a screen that fails") { refreshAndShow("rs_u1") }
                        }
                    }
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The tiles of the screen are rebuilt, so anything typed or set on them is gone after a refresh."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The request always targets the id of the screen the event lives in."),
    ),
    related = listOf(
        eventRelation("GetScreen", "Fetches without installing"),
        eventRelation("ChangeScreenState", "Sets the state directly"),
        eventRelation("StopRefreshing", "Ends a PullToRefresh spinner"),
    ),
)
