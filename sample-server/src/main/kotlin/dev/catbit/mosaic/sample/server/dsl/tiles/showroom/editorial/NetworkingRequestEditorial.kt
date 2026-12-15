package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.BuildConfig
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.server.builder.data.fullAccessMode
import dev.catbit.mosaic.server.builder.data.inlineData
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.SetIncomingDataToNetworkParamsHolderBody
import dev.catbit.mosaic.server.builder.event.builders.networking.SetIncomingDataToNetworkParamsHolderHeaders
import dev.catbit.mosaic.server.builder.event.builders.networking.SetIncomingDataToNetworkParamsHolderQueryParameters
import dev.catbit.mosaic.server.builder.event.builders.networking.SetIncomingDataToNetworkParamsHolderUrl
import dev.catbit.mosaic.server.builder.event.builders.networking.httpDelete
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.event.builders.networking.httpPatch
import dev.catbit.mosaic.server.builder.event.builders.networking.httpPost
import dev.catbit.mosaic.server.builder.event.builders.networking.httpPut
import dev.catbit.mosaic.server.builder.event.builders.networking.timeout
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

internal fun networkingRequestEventsEditorial() = mapOf(
    "SendNetworkRequest" to sendNetworkRequestEditorial(),
    "SetIncomingDataToNetworkParamsHolderBody" to stagedBodyEditorial(),
    "SetIncomingDataToNetworkParamsHolderHeaders" to stagedHeadersEditorial(),
    "SetIncomingDataToNetworkParamsHolderQueryParameters" to stagedQueryEditorial(),
)

internal val echoUrl = BuildConfig.BASE_URL + "/echo"
internal val statusUrl = BuildConfig.BASE_URL + "/status"
internal val slowUrlBase = BuildConfig.BASE_URL + "/slow-response"
internal val uploadSinkUrl = BuildConfig.BASE_URL + "/upload-sink"

internal fun echoOutcome(prefix: String): EventSchemaBuilderScope.() -> Unit = {
    setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_result", "onSuccess · <|method|> · query <|query|> · headers <|headers|> · body <|body|>")
    setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "onFailure · <||>")
}

private fun sendNetworkRequestEditorial() = ShowroomEditorial(
    summary = "Sends an HTTP request and hands the response to the events inside it.",
    overview = "SendNetworkRequest is the general way to talk to a backend from an event chain. It sends the request, reads the response and fires exactly one outcome trigger: onSuccess for a 2xx status, onFailure for any other status or when the request itself fails.\n\n" +
        "A JSON response reaches the child events as plain maps, lists and primitives; any other content type reaches them as a ByteArray. Declare onNetworkResponse(status) or onNetworkFailure(status) to react to one exact HTTP status.\n\n" +
        "The demos below call the sample server's echo endpoint, which answers with the method, query, x-demo-* headers and body it received.",
    use = listOf(
        "Any call to an API: reading data, creating, updating, deleting, signing in.",
        "A different reaction per HTTP status, such as sending the user to sign in on a 401.",
        "The request needs values staged earlier in the chain, through the SetIncomingDataToNetworkParamsHolder events.",
    ),
    avoid = listOf(
        "Large files: DownloadFileToDisk and DownloadFileToMemory report progress, this event does not.",
        "Sending a local file: UploadFile reads the PlatformFile and streams it.",
        "A GET with a body: it is rejected on the client before anything is sent.",
    ),
    mainDemo = {
        editResult("snr")
        editButtons {
            editButton("GET with a query") {
                SendNetworkRequest(
                    trigger = EventTriggers.onClick(),
                    url = "$echoUrl?hello=world",
                    method = httpGet(),
                    events = echoOutcome("snr")
                )
            }
            editButton("Status 404", tonal = false) {
                SendNetworkRequest(
                    trigger = EventTriggers.onClick(),
                    url = "$statusUrl/404",
                    method = httpGet(),
                    events = echoOutcome("snr")
                )
            }
            editButton("Server unreachable", tonal = false) {
                SendNetworkRequest(
                    trigger = EventTriggers.onClick(),
                    url = "http://localhost:1/nothing",
                    method = httpGet(),
                    events = echoOutcome("snr")
                )
            }
            editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "snr_result", "Nothing sent yet") }
        }
    },
    replacesVariations = true,
    propertyGuide = sendNetworkRequestGuides(),
    useCases = listOf(signInByStatusUseCase(), fallbackUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "A request that stages nothing still consumes: every request reads and clears the values staged by the SetIncomingDataToNetworkParamsHolder events, so a value staged for one call never reaches a second one."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "On a transport failure, such as a timeout or no connectivity, onFailure carries the Throwable and the error is logged. On a non-2xx status it carries the parsed response body instead."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Declare onNetworkResponse(status) and onNetworkFailure(status) next to onSuccess and onFailure: the status-specific event wins for its exact status and the general one covers the rest."
        ),
    ),
    related = listOf(
        eventRelation("SetIncomingDataToNetworkParamsHolderBody", "Stage the body from the previous event"),
        eventRelation("SetIncomingDataToNetworkParamsHolderHeaders", "Stage headers from the previous event"),
        eventRelation("SetIncomingDataToNetworkParamsHolderQueryParameters", "Stage query parameters"),
        eventRelation("DownloadFileToMemory", "A download with progress"),
        eventRelation("UploadFile", "Send a local file"),
    ),
)

private fun sendNetworkRequestGuides() = listOf(
    ShowroomPropertyGuide(
        name = "url",
        signature = "String? · default null",
        description = "The address requested. It is sent as written: the client adds nothing to it, so use a full URL.",
        points = listOf(
            "When it is null, the URL staged by SetIncomingDataToNetworkParamsHolderUrl is used; with neither, the request fails with a MissingRequestUrlException and onFailure fires with it.",
            "A url written in the event always wins over a staged one.",
            "An address nobody answers fires onFailure with the Throwable, not a status.",
            "A status the server answers with, such as 404, fires onFailure with the parsed response body.",
        ),
        demo = {
            editResult("snu")
            editButtons {
                editButton("Echo endpoint") {
                    SendNetworkRequest(trigger = EventTriggers.onClick(), url = echoUrl, method = httpGet(), events = echoOutcome("snu"))
                }
                editButton("Status 404", tonal = false) {
                    SendNetworkRequest(trigger = EventTriggers.onClick(), url = "$statusUrl/404", method = httpGet(), events = echoOutcome("snu"))
                }
                editButton("Nobody answers", tonal = false) {
                    SendNetworkRequest(trigger = EventTriggers.onClick(), url = "http://localhost:1/nothing", method = httpGet(), events = echoOutcome("snu"))
                }
                editButton("No url, one staged", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("v" to echoUrl), singleAccessMode("v")) },
                        events = {
                            SetIncomingDataToNetworkParamsHolderUrl(
                                trigger = EventTriggers.onSuccess(),
                                events = { SendNetworkRequest(trigger = EventTriggers.onSuccess(), method = httpGet(), events = echoOutcome("snu")) }
                            )
                        }
                    )
                }
                editButton("No url, none staged", tonal = false) {
                    SendNetworkRequest(trigger = EventTriggers.onClick(), method = httpGet(), events = echoOutcome("snu"))
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "snu_result", "Nothing sent yet") }
            }
        },
        code = """
            SetIncomingDataToNetworkParamsHolderUrl(
                trigger = EventTriggers.onSuccess(),
                events = { SendNetworkRequest(trigger = EventTriggers.onSuccess(), method = httpGet()) }
            )

            SendNetworkRequest(
                trigger = EventTriggers.onClick(),
                url = "https://api.example.com/profile",
                method = httpGet(),
                events = {
                    UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("name", mappedIncomingTileUpdateData("text" to "<|name|>")) })
                    UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("name", inlineTileUpdateData("text" to "Could not load")) })
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "method",
        signature = "HttpMethod · required",
        description = "GET, POST, PUT, DELETE, PATCH, HEAD, OPTIONS, TRACE or QUERY, built with httpGet(), httpPost() and the other helpers.",
        points = listOf(
            "A GET that carries a body, from the body parameter or a staged body, is rejected before anything is sent: onFailure fires with a GetRequestWithBodyException.",
            "The browser client only reaches servers that allow the method through CORS.",
        ),
        demo = {
            editResult("snm")
            editButtons {
                editButton("GET") { SendNetworkRequest(trigger = EventTriggers.onClick(), url = echoUrl, method = httpGet(), events = echoOutcome("snm")) }
                editButton("POST") { SendNetworkRequest(trigger = EventTriggers.onClick(), url = echoUrl, method = httpPost(), events = echoOutcome("snm")) }
                editButton("PUT") { SendNetworkRequest(trigger = EventTriggers.onClick(), url = echoUrl, method = httpPut(), events = echoOutcome("snm")) }
                editButton("PATCH") { SendNetworkRequest(trigger = EventTriggers.onClick(), url = echoUrl, method = httpPatch(), events = echoOutcome("snm")) }
                editButton("DELETE") { SendNetworkRequest(trigger = EventTriggers.onClick(), url = echoUrl, method = httpDelete(), events = echoOutcome("snm")) }
                editButton("GET with a body", tonal = false) {
                    SendNetworkRequest(trigger = EventTriggers.onClick(), url = echoUrl, method = httpGet(), body = mapOf("a" to 1), events = echoOutcome("snm"))
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "snm_result", "Nothing sent yet") }
            }
        },
        code = """
            SendNetworkRequest(
                trigger = EventTriggers.onClick(),
                url = "https://api.example.com/items/7",
                method = httpDelete(),
                events = {
                    UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", inlineTileUpdateData("text" to "Deleted")) })
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "body",
        signature = "Any? · default null",
        description = "The request body, sent as JSON with the content type application/json. A map, a list, a number, a boolean and a String are all accepted and encoded as JSON.",
        points = listOf(
            "When the schema has no body, a body staged by SetIncomingDataToNetworkParamsHolderBody is used. A body on the schema always wins.",
            "A String is sent as a JSON string, so the server receives it with the quotes.",
            "With null and nothing staged, the request carries no body.",
        ),
        demo = {
            editResult("snb")
            editButtons {
                editButton("Map") {
                    SendNetworkRequest(trigger = EventTriggers.onClick(), url = echoUrl, method = httpPost(), body = mapOf("name" to "Ana", "age" to 31), events = echoOutcome("snb"))
                }
                editButton("String") {
                    SendNetworkRequest(trigger = EventTriggers.onClick(), url = echoUrl, method = httpPost(), body = "plain text", events = echoOutcome("snb"))
                }
                editButton("No body", tonal = false) {
                    SendNetworkRequest(trigger = EventTriggers.onClick(), url = echoUrl, method = httpPost(), events = echoOutcome("snb"))
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "snb_result", "Nothing sent yet") }
            }
        },
        code = """
            SendNetworkRequest(
                trigger = EventTriggers.onClick(),
                url = "https://api.example.com/users",
                method = httpPost(),
                body = mapOf("name" to "Ana", "age" to 31)
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "headers",
        signature = "Map<String, String>? · default null",
        description = "Headers added to the request. Headers staged by SetIncomingDataToNetworkParamsHolderHeaders are merged in, and on the same name the schema wins.",
        points = listOf(
            "A header the server does not list in its CORS rules blocks the request in the browser. The sample server allows names starting with x-demo-.",
            "Header values must be Strings.",
            "The client stamps its own x-mosaic-* headers, such as platform, locale and screen size, on every request it sends; they are not part of this parameter and cannot be removed here.",
        ),
        demo = {
            editResult("snh")
            editButtons {
                editButton("One header") {
                    SendNetworkRequest(trigger = EventTriggers.onClick(), url = echoUrl, method = httpGet(), headers = mapOf("x-demo-note" to "hello"), events = echoOutcome("snh"))
                }
                editButton("Two headers", tonal = false) {
                    SendNetworkRequest(trigger = EventTriggers.onClick(), url = echoUrl, method = httpGet(), headers = mapOf("x-demo-a" to "1", "x-demo-b" to "2"), events = echoOutcome("snh"))
                }
                editButton("Headers the client adds", tonal = false) {
                    SendNetworkRequest(
                        trigger = EventTriggers.onClick(),
                        url = echoUrl,
                        method = httpGet(),
                        events = {
                            setTextFromIncoming(EventTriggers.onSuccess(), "snh_result", "The client stamped <|platformHeaders|> x-mosaic-* headers on this request")
                            setTextFromIncoming(EventTriggers.onFailure(), "snh_result", "onFailure · <||>")
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "snh_result", "Nothing sent yet") }
            }
        },
        code = """
            SendNetworkRequest(
                trigger = EventTriggers.onClick(),
                url = "https://api.example.com/profile",
                method = httpGet(),
                headers = mapOf("Authorization" to "Bearer abc123")
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "timeouts",
        signature = "TimeoutsSchema? · default null (client defaults)",
        description = "Per-request limits built with timeout(). A request that exceeds one fires onFailure with the Throwable.",
        reference = listOf(
            ShowroomProperty("requestTimeoutMillis", "Long? · null", "", "The whole call, from sending the request to receiving the full response."),
            ShowroomProperty("connectTimeoutMillis", "Long? · null", "", "Time allowed to open the connection."),
            ShowroomProperty("socketTimeoutMillis", "Long? · null", "", "Longest silence between two data packets, including the wait for the response headers."),
        ),
        demo = {
            editResult("snt")
            editButtons {
                editButton("Server takes 3s, limit 1s") {
                    SendNetworkRequest(
                        trigger = EventTriggers.onClick(),
                        url = "$slowUrlBase?ms=3000",
                        method = httpGet(),
                        timeouts = timeout(requestTimeoutMillis = 1000),
                        events = {
                            setText(EventTriggers.onSuccess(), "snt_result", "onSuccess, the answer came in time")
                            setTextFromIncoming(EventTriggers.onFailure(), "snt_result", "onFailure · <||>")
                        }
                    )
                }
                editButton("Server takes 1s, limit 5s", tonal = false) {
                    SendNetworkRequest(
                        trigger = EventTriggers.onClick(),
                        url = "$slowUrlBase?ms=1000",
                        method = httpGet(),
                        timeouts = timeout(requestTimeoutMillis = 5000),
                        events = {
                            setText(EventTriggers.onSuccess(), "snt_result", "onSuccess, the answer came in time")
                            setTextFromIncoming(EventTriggers.onFailure(), "snt_result", "onFailure · <||>")
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "snt_result", "Nothing sent yet") }
            }
        },
        code = """
            SendNetworkRequest(
                trigger = EventTriggers.onClick(),
                url = "https://api.example.com/report",
                method = httpGet(),
                timeouts = timeout(requestTimeoutMillis = 15_000, socketTimeoutMillis = 15_000)
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "Response shape",
        signature = "the incomingData of onSuccess and onFailure",
        description = "What the child events receive depends on the content type of the answer.",
        reference = listOf(
            ShowroomProperty("application/json", "Map, List or primitive", "", "The body parsed into plain maps, lists, numbers, booleans and Strings."),
            ShowroomProperty("Any other type", "ByteArray", "", "The raw bytes, untouched."),
            ShowroomProperty("JSON that does not parse", "null", "", "The event still fires onSuccess or onFailure, with null as incomingData."),
        ),
        demo = {
            editResult("snp")
            editButtons {
                editButton("JSON answer") {
                    SendNetworkRequest(
                        trigger = EventTriggers.onClick(),
                        url = echoUrl,
                        method = httpGet(),
                        events = {
                            setTextFromIncoming(EventTriggers.onSuccess(), "snp_result", "A map arrived, its method is <|method|>")
                            setText(EventTriggers.onFailure(), "snp_result", "onFailure")
                        }
                    )
                }
                editButton("Binary answer", tonal = false) {
                    SendNetworkRequest(
                        trigger = EventTriggers.onClick(),
                        url = BuildConfig.BASE_URL + "/sample-file?kb=1&ms=0",
                        method = httpGet(),
                        events = {
                            setTextFromIncoming(EventTriggers.onSuccess(), "snp_result", "onSuccess · <||>")
                            setText(EventTriggers.onFailure(), "snp_result", "onFailure")
                        }
                    )
                }
                editButton("JSON that does not parse", tonal = false) {
                    SendNetworkRequest(
                        trigger = EventTriggers.onClick(),
                        url = BuildConfig.BASE_URL + "/bad-json",
                        method = httpGet(),
                        events = {
                            setText(EventTriggers.onSuccess(), "snp_result", "onSuccess, with no usable body")
                            setText(EventTriggers.onFailure(), "snp_result", "onFailure")
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "snp_result", "Nothing sent yet") }
            }
        },
        code = """
            SendNetworkRequest(
                trigger = EventTriggers.onClick(),
                url = "https://api.example.com/profile",
                method = httpGet(),
                events = {
                    UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("name", mappedIncomingTileUpdateData("text" to "<|name|>")) })
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "events",
        signature = "block · onStart, onSuccess, onFailure, onNetworkResponse(status), onNetworkFailure(status)",
        description = "Exactly one outcome trigger fires per response. onStart fires before the request leaves, then one of the others.",
        reference = listOf(
            ShowroomProperty("onStart", "no data", "", "Before the request is sent."),
            ShowroomProperty("onSuccess", "parsed body", "", "A 2xx status and no status-specific event declared."),
            ShowroomProperty("onFailure", "parsed body or Throwable", "", "Another status with no status-specific event, or the request itself failed."),
            ShowroomProperty("onNetworkResponse(status)", "parsed body", "", "Fires only for that exact 2xx status, and only when declared."),
            ShowroomProperty("onNetworkFailure(status)", "parsed body", "", "Fires only for that exact non-2xx status, and only when declared."),
        ),
        demo = {
            editResult("sne")
            editButtons {
                editButton("201, with onNetworkResponse(201)") {
                    SendNetworkRequest(
                        trigger = EventTriggers.onClick(),
                        url = "$statusUrl/201",
                        method = httpGet(),
                        events = {
                            setText(EventTriggers.onStart(), "sne_result", "onStart")
                            setText(EventTriggers.onNetworkResponse(201), "sne_result", "onNetworkResponse(201), onSuccess did not fire")
                            setText(EventTriggers.onSuccess(), "sne_result", "onSuccess")
                        }
                    )
                }
                editButton("404, with onNetworkFailure(404)", tonal = false) {
                    SendNetworkRequest(
                        trigger = EventTriggers.onClick(),
                        url = "$statusUrl/404",
                        method = httpGet(),
                        events = {
                            setText(EventTriggers.onNetworkFailure(404), "sne_result", "onNetworkFailure(404), onFailure did not fire")
                            setText(EventTriggers.onFailure(), "sne_result", "onFailure")
                        }
                    )
                }
                editButton("500, only 404 declared", tonal = false) {
                    SendNetworkRequest(
                        trigger = EventTriggers.onClick(),
                        url = "$statusUrl/500",
                        method = httpGet(),
                        events = {
                            setText(EventTriggers.onNetworkFailure(404), "sne_result", "onNetworkFailure(404)")
                            setText(EventTriggers.onFailure(), "sne_result", "onFailure, the 500 had no event of its own")
                        }
                    )
                }
                editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "sne_result", "Nothing sent yet") }
            }
        },
        code = """
            SendNetworkRequest(
                trigger = EventTriggers.onClick(),
                url = "https://api.example.com/me",
                method = httpGet(),
                events = {
                    Navigate(trigger = EventTriggers.onNetworkFailure(401), navigatorId = "root", destination = "login")
                    UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("name", mappedIncomingTileUpdateData("text" to "<|name|>")) })
                }
            )
        """.trimIndent()
    ),
)

private fun signInByStatusUseCase() = ShowroomUseCase(
    title = "Reacting to the status",
    scenario = "A sign-in request answers 200 when the credentials are right and 401 when they are not. Each status gets its own message.",
    code = """
        SendNetworkRequest(
            trigger = EventTriggers.onClick(),
            url = "https://api.example.com/sign-in",
            method = httpPost(),
            body = mapOf("user" to "ana", "password" to "secret"),
            events = {
                UpdateTiles(trigger = EventTriggers.onNetworkResponse(200), updates = { update("message", inlineTileUpdateData("text" to "Welcome")) })
                UpdateTiles(trigger = EventTriggers.onNetworkFailure(401), updates = { update("message", inlineTileUpdateData("text" to "Wrong password")) })
                UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("message", inlineTileUpdateData("text" to "Try again later")) })
            }
        )
    """.trimIndent(),
    demo = {
        editResult("snc1")
        editButtons {
            editButton("Right credentials") {
                SendNetworkRequest(
                    trigger = EventTriggers.onClick(),
                    url = "$statusUrl/200",
                    method = httpPost(),
                    events = {
                        setText(EventTriggers.onNetworkResponse(200), "snc1_result", "Welcome")
                        setText(EventTriggers.onNetworkFailure(401), "snc1_result", "Wrong password")
                        setText(EventTriggers.onFailure(), "snc1_result", "Try again later")
                    }
                )
            }
            editButton("Wrong password", tonal = false) {
                SendNetworkRequest(
                    trigger = EventTriggers.onClick(),
                    url = "$statusUrl/401",
                    method = httpPost(),
                    events = {
                        setText(EventTriggers.onNetworkResponse(200), "snc1_result", "Welcome")
                        setText(EventTriggers.onNetworkFailure(401), "snc1_result", "Wrong password")
                        setText(EventTriggers.onFailure(), "snc1_result", "Try again later")
                    }
                )
            }
            editButton("Server error", tonal = false) {
                SendNetworkRequest(
                    trigger = EventTriggers.onClick(),
                    url = "$statusUrl/503",
                    method = httpPost(),
                    events = {
                        setText(EventTriggers.onNetworkResponse(200), "snc1_result", "Welcome")
                        setText(EventTriggers.onNetworkFailure(401), "snc1_result", "Wrong password")
                        setText(EventTriggers.onFailure(), "snc1_result", "Try again later")
                    }
                )
            }
            editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "snc1_result", "Nothing sent yet") }
        }
    }
)

private fun fallbackUseCase() = ShowroomUseCase(
    title = "Falling back to a second server",
    scenario = "The primary endpoint is down. Its onFailure runs the same request against a mirror, and the screen says which one answered.",
    code = """
        SendNetworkRequest(
            trigger = EventTriggers.onClick(),
            url = "https://primary.example.com/prices",
            method = httpGet(),
            events = {
                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("source", inlineTileUpdateData("text" to "Primary")) })
                SendNetworkRequest(
                    trigger = EventTriggers.onFailure(),
                    url = "https://mirror.example.com/prices",
                    method = httpGet(),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("source", inlineTileUpdateData("text" to "Mirror")) })
                    }
                )
            }
        )
    """.trimIndent(),
    demo = {
        editResult("snc2")
        editButtons {
            editButton("Primary is down") {
                SendNetworkRequest(
                    trigger = EventTriggers.onClick(),
                    url = "$statusUrl/503",
                    method = httpGet(),
                    events = {
                        setText(EventTriggers.onSuccess(), "snc2_result", "Answered by the primary")
                        SendNetworkRequest(
                            trigger = EventTriggers.onFailure(),
                            url = echoUrl,
                            method = httpGet(),
                            events = {
                                setText(EventTriggers.onSuccess(), "snc2_result", "The primary failed, the mirror answered")
                                setText(EventTriggers.onFailure(), "snc2_result", "Both failed")
                            }
                        )
                    }
                )
            }
            editButton("Primary is up", tonal = false) {
                SendNetworkRequest(
                    trigger = EventTriggers.onClick(),
                    url = echoUrl,
                    method = httpGet(),
                    events = {
                        setText(EventTriggers.onSuccess(), "snc2_result", "Answered by the primary")
                        SendNetworkRequest(
                            trigger = EventTriggers.onFailure(),
                            url = echoUrl,
                            method = httpGet(),
                            events = { setText(EventTriggers.onSuccess(), "snc2_result", "The primary failed, the mirror answered") }
                        )
                    }
                )
            }
            editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "snc2_result", "Nothing sent yet") }
        }
    }
)

private fun EventSchemaBuilderScope.readMap(map: Map<String, Any?>, events: EventSchemaBuilderScope.() -> Unit) {
    GetData(
        trigger = EventTriggers.onClick(),
        readings = { reading(inlineData(map), fullAccessMode()) },
        events = events
    )
}

private fun EventSchemaBuilderScope.readValue(value: Any, events: EventSchemaBuilderScope.() -> Unit) {
    GetData(
        trigger = EventTriggers.onClick(),
        readings = { reading(inlineData("v" to value), singleAccessMode("v")) },
        events = events
    )
}

private fun TileSchemaBuilderScope.resetButton(prefix: String) {
    editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "${prefix}_result", "Nothing sent yet") }
}

private fun stagedOutcome(prefix: String): EventSchemaBuilderScope.() -> Unit = {
    setText(EventTriggers.onSuccess(), "${prefix}_result", "onSuccess, the value was staged")
    setText(EventTriggers.onFailure(), "${prefix}_result", "onFailure, nothing was staged")
}

private fun stagedUseCase(
    title: String,
    scenario: String,
    prefix: String,
    label: String,
    code: String,
    stage: EventSchemaBuilderScope.(EventSchemaBuilderScope.() -> Unit) -> Unit,
) = ShowroomUseCase(
    title = title,
    scenario = scenario,
    code = code.trimIndent(),
    demo = {
        editResult(prefix)
        editButtons {
            editButton(label) {
                stage(echoOutcome(prefix))
            }
            resetButton(prefix)
        }
    }
)

private fun stagedBodyEditorial() = ShowroomEditorial(
    summary = "Keeps the incoming data as the body of the next request.",
    overview = "The incoming data of this event is stored, as it is, in the client's network parameters. The next request that is sent picks it up as its body, so a body built by an earlier event, such as a GetData or a form, reaches the request without being written in the request's schema.\n\n" +
        "Staging a value does not send anything. It waits for the next SendNetworkRequest, download or upload, and that request clears it, whether or not it uses it.",
    use = listOf(
        "The body comes from an earlier event, such as a GetData reading or a TransformData result.",
        "The same request is reused with bodies that change at runtime.",
    ),
    avoid = listOf(
        "The body is fixed: write it in the body of SendNetworkRequest.",
        "The request is a GET: a GET with a body fails before it is sent.",
    ),
    mainDemo = {
        editResult("sdb")
        editButtons {
            editButton("Stage a body, then send") {
                readMap(mapOf("name" to "Ana", "age" to 31)) {
                    SetIncomingDataToNetworkParamsHolderBody(
                        trigger = EventTriggers.onSuccess(),
                        events = {
                            SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = echoUrl, method = httpPost(), events = echoOutcome("sdb"))
                        }
                    )
                }
            }
            resetButton("sdb")
        }
    },
    replacesVariations = true,
    propertyGuide = stagedBodyGuides(),
    useCases = listOf(
        stagedUseCase(
            title = "Send what an earlier event built",
            scenario = "A GetData collects the form values and the next request posts them, without repeating them in the request.",
            prefix = "sdc1",
            label = "Post the collected values",
            code = """
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(screenPlainData(), fullAccessMode()) },
                    events = {
                        SetIncomingDataToNetworkParamsHolderBody(
                            trigger = EventTriggers.onSuccess(),
                            events = {
                                SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = "https://api.example.com/forms", method = httpPost())
                            }
                        )
                    }
                )
            """,
            stage = { outcome ->
                readMap(mapOf("email" to "ana@example.com", "newsletter" to true)) {
                    SetIncomingDataToNetworkParamsHolderBody(
                        trigger = EventTriggers.onSuccess(),
                        events = { SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = echoUrl, method = httpPost(), events = outcome) }
                    )
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "The staged values are cleared by the next request of any kind, even one that does not use a body. Stage right before the request that needs it."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "When the request also has a body in its schema, the schema body wins and the staged one is discarded."
        ),
    ),
    related = listOf(
        eventRelation("SendNetworkRequest", "The request that picks the body up"),
        eventRelation("SetIncomingDataToNetworkParamsHolderHeaders", "Stage the headers"),
        eventRelation("GetData", "A common source of the body"),
    ),
)

private fun stagedBodyGuides() = listOf(
    ShowroomPropertyGuide(
        name = "incomingData",
        signature = "required · any non-null value",
        description = "Whatever reaches this event is stored without any conversion. When it is encoded for the request, a map, a list, a number, a boolean and a String all become JSON.",
        points = listOf(
            "A null or missing incomingData fires onFailure, stores nothing and logs the error.",
            "On success no data is passed on to the child events.",
        ),
        demo = {
            editResult("sdi")
            editButtons {
                editButton("A map") {
                    readMap(mapOf("name" to "Ana")) { SetIncomingDataToNetworkParamsHolderBody(trigger = EventTriggers.onSuccess(), events = stagedOutcome("sdi")) }
                }
                editButton("A String") {
                    readValue("plain text") { SetIncomingDataToNetworkParamsHolderBody(trigger = EventTriggers.onSuccess(), events = stagedOutcome("sdi")) }
                }
                editButton("Nothing to stage", tonal = false) {
                    SetIncomingDataToNetworkParamsHolderBody(trigger = EventTriggers.onClick(), events = stagedOutcome("sdi"))
                }
                resetButton("sdi")
            }
        },
        code = """
            GetData(
                trigger = EventTriggers.onClick(),
                readings = { reading(screenPlainData(), singleAccessMode("draft")) },
                events = {
                    SetIncomingDataToNetworkParamsHolderBody(trigger = EventTriggers.onSuccess())
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "Who wins over the schema",
        signature = "body on SendNetworkRequest",
        description = "A body written in the request's schema always wins. The staged body is read only when the schema has none.",
        demo = {
            editResult("sdw")
            editButtons {
                editButton("Staged body only") {
                    readMap(mapOf("from" to "staged")) {
                        SetIncomingDataToNetworkParamsHolderBody(
                            trigger = EventTriggers.onSuccess(),
                            events = { SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = echoUrl, method = httpPost(), events = echoOutcome("sdw")) }
                        )
                    }
                }
                editButton("Staged and schema body", tonal = false) {
                    readMap(mapOf("from" to "staged")) {
                        SetIncomingDataToNetworkParamsHolderBody(
                            trigger = EventTriggers.onSuccess(),
                            events = {
                                SendNetworkRequest(
                                    trigger = EventTriggers.onSuccess(),
                                    url = echoUrl,
                                    method = httpPost(),
                                    body = mapOf("from" to "schema"),
                                    events = echoOutcome("sdw")
                                )
                            }
                        )
                    }
                }
                resetButton("sdw")
            }
        },
        code = """
            SetIncomingDataToNetworkParamsHolderBody(
                trigger = EventTriggers.onSuccess(),
                events = {
                    SendNetworkRequest(
                        trigger = EventTriggers.onSuccess(),
                        url = "https://api.example.com/forms",
                        method = httpPost(),
                        body = mapOf("from" to "schema")
                    )
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "Used by one request only",
        signature = "the staged value is cleared by the next request",
        description = "The first request after staging takes the body and clears it. A second request finds nothing staged.",
        demo = {
            editResult("sd1")
            editResult("sd2", "Nothing sent yet")
            editButtons {
                editButton("Send two requests") {
                    readMap(mapOf("from" to "staged")) {
                        SetIncomingDataToNetworkParamsHolderBody(
                            trigger = EventTriggers.onSuccess(),
                            events = {
                                SendNetworkRequest(
                                    trigger = EventTriggers.onSuccess(),
                                    url = echoUrl,
                                    method = httpPost(),
                                    events = {
                                        setTextFromIncoming(EventTriggers.onSuccess(), "sd1_result", "First request, body <|body|>")
                                        SendNetworkRequest(
                                            trigger = EventTriggers.onSuccess(),
                                            url = echoUrl,
                                            method = httpPost(),
                                            events = { setTextFromIncoming(EventTriggers.onSuccess(), "sd2_result", "Second request, body <|body|>") }
                                        )
                                    }
                                )
                            }
                        )
                    }
                }
                editButton("Reset", tonal = false) {
                    setText(EventTriggers.onClick(), "sd1_result", "Nothing sent yet")
                    setText(EventTriggers.onClick(), "sd2_result", "Nothing sent yet")
                }
            }
        },
        code = """
            SetIncomingDataToNetworkParamsHolderBody(
                trigger = EventTriggers.onSuccess(),
                events = {
                    SendNetworkRequest(
                        trigger = EventTriggers.onSuccess(),
                        url = "https://api.example.com/forms",
                        method = httpPost(),
                        events = {
                            SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = "https://api.example.com/forms", method = httpPost())
                        }
                    )
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "With a GET",
        signature = "a GET cannot carry a body",
        description = "A staged body on a GET makes the request fail with a GetRequestWithBodyException before anything is sent. The staged value is still cleared.",
        demo = {
            editResult("sdg")
            editButtons {
                editButton("Stage, then GET") {
                    readMap(mapOf("from" to "staged")) {
                        SetIncomingDataToNetworkParamsHolderBody(
                            trigger = EventTriggers.onSuccess(),
                            events = { SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = echoUrl, method = httpGet(), events = echoOutcome("sdg")) }
                        )
                    }
                }
                resetButton("sdg")
            }
        },
        code = """
            SetIncomingDataToNetworkParamsHolderBody(
                trigger = EventTriggers.onSuccess(),
                events = {
                    SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = "https://api.example.com/items", method = httpGet())
                }
            )
        """.trimIndent()
    ),
)

private fun stagedHeadersEditorial() = ShowroomEditorial(
    summary = "Keeps the incoming map as the headers of the next request.",
    overview = "The incoming data must be a map. Its String entries are stored as headers and the next request adds them to the ones it sends. Entries whose value is not a String are dropped.\n\n" +
        "The headers wait for the next SendNetworkRequest, download or upload, which clears them whether or not it sends any.",
    use = listOf(
        "A token or locale read earlier has to travel as a header.",
        "The headers depend on data that only exists at runtime.",
    ),
    avoid = listOf(
        "The headers are fixed: write them in the headers of the request.",
        "The values are numbers or booleans: they are dropped, convert them to Strings first.",
    ),
    mainDemo = {
        editResult("shd")
        editButtons {
            editButton("Stage a header, then send") {
                readMap(mapOf("x-demo-token" to "abc123")) {
                    SetIncomingDataToNetworkParamsHolderHeaders(
                        trigger = EventTriggers.onSuccess(),
                        events = { SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = echoUrl, method = httpGet(), events = echoOutcome("shd")) }
                    )
                }
            }
            resetButton("shd")
        }
    },
    replacesVariations = true,
    propertyGuide = stagedHeadersGuides(),
    useCases = listOf(
        stagedUseCase(
            title = "Send a token read from the screen",
            scenario = "A GetData reads the session token and the next request carries it as a header.",
            prefix = "shc1",
            label = "Call with the token",
            code = """
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(screenPlainData(), fullAccessMode()) },
                    events = {
                        SetIncomingDataToNetworkParamsHolderHeaders(
                            trigger = EventTriggers.onSuccess(),
                            events = {
                                SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = "https://api.example.com/me", method = httpGet())
                            }
                        )
                    }
                )
            """,
            stage = { outcome ->
                readMap(mapOf("x-demo-token" to "session-42")) {
                    SetIncomingDataToNetworkParamsHolderHeaders(
                        trigger = EventTriggers.onSuccess(),
                        events = { SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = echoUrl, method = httpGet(), events = outcome) }
                    )
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "Staged headers and the headers of the request are merged. On the same header name, the one in the request's schema wins."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Entries whose value is not a String are dropped without warning. A map with no String value at all, and an empty map, fire onFailure."
        ),
    ),
    related = listOf(
        eventRelation("SendNetworkRequest", "The request that picks the headers up"),
        eventRelation("SetIncomingDataToNetworkParamsHolderBody", "Stage the body"),
        eventRelation("SetIncomingDataToNetworkParamsHolderQueryParameters", "Stage query parameters"),
    ),
)

private fun stagedHeadersGuides() = listOf(
    ShowroomPropertyGuide(
        name = "incomingData",
        signature = "required · map with at least one String value",
        description = "Only the entries whose value is a String are kept. The rest is dropped without any message.",
        points = listOf(
            "Not a map, missing, an empty map, or a map with no String value: onFailure fires, nothing is stored and the error is logged.",
            "On success no data is passed on to the child events.",
        ),
        demo = {
            editResult("shi")
            editButtons {
                editButton("Two Strings") {
                    readMap(mapOf("x-demo-a" to "1", "x-demo-b" to "2")) { SetIncomingDataToNetworkParamsHolderHeaders(trigger = EventTriggers.onSuccess(), events = stagedOutcome("shi")) }
                }
                editButton("A String and a number", tonal = false) {
                    readMap(mapOf("x-demo-a" to "1", "x-demo-n" to 5)) {
                        SetIncomingDataToNetworkParamsHolderHeaders(
                            trigger = EventTriggers.onSuccess(),
                            events = { SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = echoUrl, method = httpGet(), events = echoOutcome("shi")) }
                        )
                    }
                }
                editButton("Only a number", tonal = false) {
                    readMap(mapOf("x-demo-n" to 5)) { SetIncomingDataToNetworkParamsHolderHeaders(trigger = EventTriggers.onSuccess(), events = stagedOutcome("shi")) }
                }
                editButton("Empty map", tonal = false) {
                    readMap(emptyMap()) { SetIncomingDataToNetworkParamsHolderHeaders(trigger = EventTriggers.onSuccess(), events = stagedOutcome("shi")) }
                }
                editButton("A String, not a map", tonal = false) {
                    readValue("text") { SetIncomingDataToNetworkParamsHolderHeaders(trigger = EventTriggers.onSuccess(), events = stagedOutcome("shi")) }
                }
                resetButton("shi")
            }
        },
        code = """
            GetData(
                trigger = EventTriggers.onClick(),
                readings = { reading(screenPlainData(), fullAccessMode()) },
                events = {
                    SetIncomingDataToNetworkParamsHolderHeaders(
                        trigger = EventTriggers.onSuccess(),
                        events = {
                            UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("status", inlineTileUpdateData("text" to "No headers")) })
                        }
                    )
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "Merged with the request headers",
        signature = "on the same name the request schema wins",
        description = "The request sends the staged headers plus its own. If both define the same name, the value written in the request's schema is the one sent.",
        demo = {
            editResult("shm")
            editButtons {
                editButton("Different names") {
                    readMap(mapOf("x-demo-staged" to "from staged")) {
                        SetIncomingDataToNetworkParamsHolderHeaders(
                            trigger = EventTriggers.onSuccess(),
                            events = {
                                SendNetworkRequest(
                                    trigger = EventTriggers.onSuccess(),
                                    url = echoUrl,
                                    method = httpGet(),
                                    headers = mapOf("x-demo-own" to "from schema"),
                                    events = echoOutcome("shm")
                                )
                            }
                        )
                    }
                }
                editButton("Same name", tonal = false) {
                    readMap(mapOf("x-demo-same" to "from staged")) {
                        SetIncomingDataToNetworkParamsHolderHeaders(
                            trigger = EventTriggers.onSuccess(),
                            events = {
                                SendNetworkRequest(
                                    trigger = EventTriggers.onSuccess(),
                                    url = echoUrl,
                                    method = httpGet(),
                                    headers = mapOf("x-demo-same" to "from schema"),
                                    events = echoOutcome("shm")
                                )
                            }
                        )
                    }
                }
                resetButton("shm")
            }
        },
        code = """
            SendNetworkRequest(
                trigger = EventTriggers.onSuccess(),
                url = "https://api.example.com/me",
                method = httpGet(),
                headers = mapOf("x-demo-same" to "from schema")
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "Used by one request only",
        signature = "the staged headers are cleared by the next request",
        description = "The first request after staging sends the headers and clears them. A second request sends none of them.",
        demo = {
            editResult("sh1")
            editResult("sh2")
            editButtons {
                editButton("Send two requests") {
                    readMap(mapOf("x-demo-token" to "abc123")) {
                        SetIncomingDataToNetworkParamsHolderHeaders(
                            trigger = EventTriggers.onSuccess(),
                            events = {
                                SendNetworkRequest(
                                    trigger = EventTriggers.onSuccess(),
                                    url = echoUrl,
                                    method = httpGet(),
                                    events = {
                                        setTextFromIncoming(EventTriggers.onSuccess(), "sh1_result", "First request, headers <|headers|>")
                                        SendNetworkRequest(
                                            trigger = EventTriggers.onSuccess(),
                                            url = echoUrl,
                                            method = httpGet(),
                                            events = { setTextFromIncoming(EventTriggers.onSuccess(), "sh2_result", "Second request, headers <|headers|>") }
                                        )
                                    }
                                )
                            }
                        )
                    }
                }
                editButton("Reset", tonal = false) {
                    setText(EventTriggers.onClick(), "sh1_result", "Nothing sent yet")
                    setText(EventTriggers.onClick(), "sh2_result", "Nothing sent yet")
                }
            }
        },
        code = """
            SetIncomingDataToNetworkParamsHolderHeaders(
                trigger = EventTriggers.onSuccess(),
                events = {
                    SendNetworkRequest(
                        trigger = EventTriggers.onSuccess(),
                        url = "https://api.example.com/me",
                        method = httpGet(),
                        events = {
                            SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = "https://api.example.com/me", method = httpGet())
                        }
                    )
                }
            )
        """.trimIndent()
    ),
)

private fun stagedQueryEditorial() = ShowroomEditorial(
    summary = "Keeps the incoming map as the query parameters of the next request.",
    overview = "The incoming data must be a map keyed by String. Each entry becomes a query parameter on the next request, written as key=value after the URL.\n\n" +
        "The parameters wait for the next SendNetworkRequest, download or upload, which clears them whether or not it uses them.",
    use = listOf(
        "Filters, search terms or page numbers are produced by earlier events.",
        "The same endpoint is called with parameters that change at runtime.",
    ),
    avoid = listOf(
        "The parameters are fixed: write them in the URL.",
        "The request is sent with a different transport that ignores query parameters.",
    ),
    mainDemo = {
        editResult("sqd")
        editButtons {
            editButton("Stage filters, then send") {
                readMap(mapOf("search" to "milk", "page" to 2)) {
                    SetIncomingDataToNetworkParamsHolderQueryParameters(
                        trigger = EventTriggers.onSuccess(),
                        events = { SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = echoUrl, method = httpGet(), events = echoOutcome("sqd")) }
                    )
                }
            }
            resetButton("sqd")
        }
    },
    replacesVariations = true,
    propertyGuide = stagedQueryGuides(),
    useCases = listOf(
        stagedUseCase(
            title = "Search with what the user typed",
            scenario = "A GetData collects the search field and the page, and the next request sends them as query parameters.",
            prefix = "sqc1",
            label = "Search",
            code = """
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(screenPlainData(), fullAccessMode()) },
                    events = {
                        SetIncomingDataToNetworkParamsHolderQueryParameters(
                            trigger = EventTriggers.onSuccess(),
                            events = {
                                SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = "https://api.example.com/search", method = httpGet())
                            }
                        )
                    }
                )
            """,
            stage = { outcome ->
                readMap(mapOf("q" to "mosaic", "page" to 1)) {
                    SetIncomingDataToNetworkParamsHolderQueryParameters(
                        trigger = EventTriggers.onSuccess(),
                        events = { SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = echoUrl, method = httpGet(), events = outcome) }
                    )
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "Values of any type are accepted and written with toString(). An entry whose value is null is left out of the URL."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "An empty map is accepted and stages nothing useful. Only a value that is not a map, or a missing one, fires onFailure."
        ),
    ),
    related = listOf(
        eventRelation("SendNetworkRequest", "The request that picks the parameters up"),
        eventRelation("SetIncomingDataToNetworkParamsHolderHeaders", "Stage the headers"),
        eventRelation("SetIncomingDataToNetworkParamsHolderBody", "Stage the body"),
    ),
)

private fun stagedQueryGuides() = listOf(
    ShowroomPropertyGuide(
        name = "incomingData",
        signature = "required · map keyed by String",
        description = "Each entry becomes key=value in the URL. Numbers and booleans are written with toString(); null values are skipped.",
        points = listOf(
            "A value that is not a map, or no value, fires onFailure, stores nothing and logs the error.",
            "On success no data is passed on to the child events.",
        ),
        demo = {
            editResult("sqi")
            editButtons {
                editButton("Strings and a number") {
                    readMap(mapOf("search" to "milk", "page" to 2)) {
                        SetIncomingDataToNetworkParamsHolderQueryParameters(
                            trigger = EventTriggers.onSuccess(),
                            events = { SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = echoUrl, method = httpGet(), events = echoOutcome("sqi")) }
                        )
                    }
                }
                editButton("A boolean and a null", tonal = false) {
                    readMap(mapOf("inStock" to true, "brand" to null)) {
                        SetIncomingDataToNetworkParamsHolderQueryParameters(
                            trigger = EventTriggers.onSuccess(),
                            events = { SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = echoUrl, method = httpGet(), events = echoOutcome("sqi")) }
                        )
                    }
                }
                editButton("Empty map", tonal = false) {
                    readMap(emptyMap()) {
                        SetIncomingDataToNetworkParamsHolderQueryParameters(
                            trigger = EventTriggers.onSuccess(),
                            events = { SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = echoUrl, method = httpGet(), events = echoOutcome("sqi")) }
                        )
                    }
                }
                editButton("A String, not a map", tonal = false) {
                    readValue("text") { SetIncomingDataToNetworkParamsHolderQueryParameters(trigger = EventTriggers.onSuccess(), events = stagedOutcome("sqi")) }
                }
                resetButton("sqi")
            }
        },
        code = """
            GetData(
                trigger = EventTriggers.onClick(),
                readings = { reading(screenPlainData(), fullAccessMode()) },
                events = {
                    SetIncomingDataToNetworkParamsHolderQueryParameters(
                        trigger = EventTriggers.onSuccess(),
                        events = {
                            SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = "https://api.example.com/products", method = httpGet())
                        }
                    )
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "Together with a query in the URL",
        signature = "the staged parameters are added to the URL",
        description = "The parameters are appended to the ones already written in the URL; nothing is replaced.",
        demo = {
            editResult("sqt")
            editButtons {
                editButton("URL has its own query") {
                    readMap(mapOf("page" to 2)) {
                        SetIncomingDataToNetworkParamsHolderQueryParameters(
                            trigger = EventTriggers.onSuccess(),
                            events = { SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = "$echoUrl?search=milk", method = httpGet(), events = echoOutcome("sqt")) }
                        )
                    }
                }
                resetButton("sqt")
            }
        },
        code = """
            SendNetworkRequest(
                trigger = EventTriggers.onSuccess(),
                url = "https://api.example.com/products?search=milk",
                method = httpGet()
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "Used by one request only",
        signature = "the staged parameters are cleared by the next request",
        description = "The first request after staging carries the parameters and clears them. A second request carries none.",
        demo = {
            editResult("sq1")
            editResult("sq2")
            editButtons {
                editButton("Send two requests") {
                    readMap(mapOf("page" to 2)) {
                        SetIncomingDataToNetworkParamsHolderQueryParameters(
                            trigger = EventTriggers.onSuccess(),
                            events = {
                                SendNetworkRequest(
                                    trigger = EventTriggers.onSuccess(),
                                    url = echoUrl,
                                    method = httpGet(),
                                    events = {
                                        setTextFromIncoming(EventTriggers.onSuccess(), "sq1_result", "First request, query <|query|>")
                                        SendNetworkRequest(
                                            trigger = EventTriggers.onSuccess(),
                                            url = echoUrl,
                                            method = httpGet(),
                                            events = { setTextFromIncoming(EventTriggers.onSuccess(), "sq2_result", "Second request, query <|query|>") }
                                        )
                                    }
                                )
                            }
                        )
                    }
                }
                editButton("Reset", tonal = false) {
                    setText(EventTriggers.onClick(), "sq1_result", "Nothing sent yet")
                    setText(EventTriggers.onClick(), "sq2_result", "Nothing sent yet")
                }
            }
        },
        code = """
            SetIncomingDataToNetworkParamsHolderQueryParameters(
                trigger = EventTriggers.onSuccess(),
                events = {
                    SendNetworkRequest(
                        trigger = EventTriggers.onSuccess(),
                        url = "https://api.example.com/products",
                        method = httpGet(),
                        events = {
                            SendNetworkRequest(trigger = EventTriggers.onSuccess(), url = "https://api.example.com/products", method = httpGet())
                        }
                    )
                }
            )
        """.trimIndent()
    ),
)
