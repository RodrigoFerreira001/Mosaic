package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema.Permissions
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.networking.timeout
import dev.catbit.mosaic.server.builder.event.builders.screen.GetScreen
import dev.catbit.mosaic.server.builder.event.builders.security.RequestPermission
import dev.catbit.mosaic.server.builder.event.builders.security.cameraPermission
import dev.catbit.mosaic.server.builder.event.builders.security.contactsPermission
import dev.catbit.mosaic.server.builder.event.builders.security.galleryPermission
import dev.catbit.mosaic.server.builder.event.builders.security.locationPermission
import dev.catbit.mosaic.server.builder.event.builders.security.microphonePermission
import dev.catbit.mosaic.server.builder.event.builders.security.notificationPermission
import dev.catbit.mosaic.server.builder.event.builders.security.storagePermission
import dev.catbit.mosaic.server.builder.event.builders.system.CheckIfHasInternetConnection
import dev.catbit.mosaic.server.builder.event.builders.system.DropCaches
import dev.catbit.mosaic.server.builder.event.builders.system.OpenExternalLink
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun securitySystemEventsEditorial() = mapOf(
    "BroadcastToSystem" to broadcastToSystemEditorial(),
    "CheckIfHasInternetConnection" to checkConnectionEditorial(),
    "DropCaches" to dropCachesEditorial(),
    "OpenExternalLink" to openExternalLinkEditorial(),
    "RequestPermission" to requestPermissionEditorial(),
)

private fun TileSchemaBuilderScope.board(prefix: String, names: List<String>) {
    names.forEach { SimpleText(id = "${prefix}_b_$it", text = "$it: not fired", typography = typographyBodyMedium(), style = editFull) }
}

private fun EventSchemaBuilderScope.clearBoard(prefix: String, names: List<String>) {
    names.forEach { setText(EventTriggers.onClick(), "${prefix}_b_$it", "$it: not fired") }
}

private fun EventSchemaBuilderScope.mark(trigger: EventTrigger, prefix: String, name: String) {
    setText(trigger, "${prefix}_b_$name", "$name: fired")
}

private val connectionTriggers = listOf("onStart", "onSuccess", "onFailure")

private fun EventSchemaBuilderScope.check(prefix: String) {
    clearBoard(prefix, connectionTriggers)
    CheckIfHasInternetConnection(
        trigger = EventTriggers.onClick(),
        events = {
            mark(EventTriggers.onStart(), prefix, "onStart")
            mark(EventTriggers.onSuccess(), prefix, "onSuccess")
            mark(EventTriggers.onFailure(), prefix, "onFailure")
        }
    )
}

private fun checkConnectionEditorial() = ShowroomEditorial(
    summary = "Asks the client whether it can reach the server, and branches on the answer.",
    overview = "CheckIfHasInternetConnection makes one small request and fires onSuccess when it worked and onFailure when it did not. onStart fires first, before the request goes out. It takes no parameters and does not read incoming data.\n\n" +
        "What it really checks is the Mosaic server, not the internet in general: the client sends a GET to its own base address plus /version, with a 5 second limit, and counts it as connected only when the answer has a success status. A timeout, a network error, an error status or a server that is down all mean onFailure, because the request is a yes-or-no question and nothing is thrown. No data is passed on any trigger.",
    use = listOf(
        "Telling the user to reconnect before a request that cannot work offline.",
        "Choosing between a live path and a cached one.",
        "Deciding whether to retry after a failure.",
    ),
    avoid = listOf(
        "Telling why it failed: the answer is only yes or no.",
        "Checking another host: it always asks the Mosaic server.",
        "Replacing the failure handling of the request itself, which can still fail after a good check.",
    ),
    mainDemo = {
        editButtons { editButton("Check the connection") { check("cc_m") } }
        board("cc_m", connectionTriggers)
    },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "onStart, onSuccess and onFailure",
            signature = "onStart, then onSuccess or onFailure",
            description = "onStart fires before the request, so it is the place for a Checking line. Then exactly one of onSuccess and onFailure fires, with no data. Press the button below and read the board: onStart and onSuccess fire while the server is reachable. To see onFailure, take the browser offline (DevTools, Network, Offline) and press it again.",
            demo = {
                editButtons { editButton("Check the connection") { check("cc_t") } }
                board("cc_t", connectionTriggers)
            },
            code = """
                CheckIfHasInternetConnection(
                    trigger = EventTriggers.onClick(),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onStart(), updates = { update("status", inlineTileUpdateData("text" to "Checking")) })
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", inlineTileUpdateData("text" to "Online")) })
                        UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("status", inlineTileUpdateData("text" to "Offline")) })
                    }
                )
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Check before sending a report",
            scenario = "Send report asks for the connection first. When there is one it goes on, and otherwise it tells the user to reconnect and try again. The line starts empty and always ends with one of the two messages.",
            code = """
                Button(
                    text = "Send report",
                    events = {
                        CheckIfHasInternetConnection(
                            trigger = EventTriggers.onClick(),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", inlineTileUpdateData("text" to "Report sent")) })
                                UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("status", inlineTileUpdateData("text" to "You are offline")) })
                            }
                        )
                    }
                )
            """.trimIndent(),
            demo = {
                editResult("cc_u", "The report was not sent yet")
                editButtons {
                    editButton("Send report") {
                        CheckIfHasInternetConnection(
                            trigger = EventTriggers.onClick(),
                            events = {
                                setText(EventTriggers.onStart(), "cc_u_result", "Checking the connection")
                                setText(EventTriggers.onSuccess(), "cc_u_result", "Report sent")
                                setText(EventTriggers.onFailure(), "cc_u_result", "You are offline, reconnect and try again")
                            }
                        )
                    }
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "A server that is down counts as no connection, since the check asks the Mosaic server itself."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The check runs off the main thread, with a limit of 5 seconds."),
    ),
    related = listOf(
        eventRelation("GetScreen", "Fetching a screen, with its own failure handling"),
        eventRelation("BroadcastToSystem", "Another system event"),
    ),
)

private fun TileSchemaBuilderScope.cacheFrame(prefix: String) {
    simpleScreenFrame(prefix) {
        screenPanel(prefix, "A screen with a cached copy", "Press 1 to fetch, then 2") {
            editButtons {
                editButton("1 · Fetch the screen") {
                    GetScreen(
                        trigger = EventTriggers.onClick(),
                        events = {
                            setText(EventTriggers.onSuccess(), "${prefix}_result", "Fetched · onSuccess, the answer is stored")
                            setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "Fetch · onFailure · <||>")
                        }
                    )
                }
                editButton("2 · Slow fetch, 1 s limit", tonal = false) {
                    GetScreen(
                        trigger = EventTriggers.onClick(),
                        headers = mapOf("X-Demo-Delay-Ms" to "3000"),
                        timeouts = timeout(requestTimeoutMillis = 1000),
                        events = {
                            setText(EventTriggers.onSuccess(), "${prefix}_result", "Slow fetch · onSuccess, the stored copy was returned")
                            setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "Slow fetch · onFailure · <||>")
                        }
                    )
                }
                editButton("Drop the screens cache", tonal = false) {
                    DropCaches(
                        trigger = EventTriggers.onClick(),
                        dropScreensCache = true,
                        dropInitialGraphCache = false,
                        dropVersionCache = false,
                        events = {
                            setText(EventTriggers.onSuccess(), "${prefix}_result", "Screens cache dropped · onSuccess")
                            setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "Drop · onFailure · <||>")
                        }
                    )
                }
                editButton("Drop nothing", tonal = false) {
                    DropCaches(
                        trigger = EventTriggers.onClick(),
                        dropScreensCache = false,
                        dropInitialGraphCache = false,
                        dropVersionCache = false,
                        events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "All three flags false · onSuccess, nothing was dropped") }
                    )
                }
            }
        }
    }
}

private fun dropCachesEditorial() = ShowroomEditorial(
    summary = "Clears the client's stored copies of screens, of the initial graph and of the cache version.",
    overview = "The client keeps three things on the device so that it can start and show screens without the server: the payload of each screen it fetched, the initial navigation graph, and a version marker that says which generation of the server's content those copies belong to. DropCaches empties the ones you select. Each flag is required and none has a default, so the author decides every one on purpose.\n\n" +
        "The version marker is how the client notices that the server's content changed: at startup it compares the server's version with the stored one and, when the server's is newer or nothing is stored, it drops the screens and the graph copies and stores the new version. Dropping the marker therefore makes the next start refresh both. onSuccess fires when the selected stores were cleared, with no data; onFailure fires with the Throwable when clearing failed, and the error is logged.",
    use = listOf(
        "A sign-out that must not leave one user's screens for the next.",
        "A Refresh data action in settings.",
        "Forcing the next start to reload everything.",
    ),
    avoid = listOf(
        "Refreshing one screen: RefreshScreen.",
        "Clearing data you keep yourself: DataSource handles that.",
        "Dropping everything out of habit: the next screens have to be fetched again.",
    ),
    mainDemo = { cacheFrame("dc_m") },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "dropScreensCache",
            signature = "Boolean · required",
            description = "Clears the stored payload of every screen. It matters when the server is not answering: a screen that was fetched before can still be shown from its stored copy, and after this flag a fetch that fails has nothing to fall back on. Do it in order: press 1 so a copy is stored, press 2, which times out and is answered from the copy (onSuccess), then drop the screens cache and press 2 again, which now fails with the timeout.",
            demo = { cacheFrame("dc_s") },
            code = """
                DropCaches(
                    trigger = EventTriggers.onClick(),
                    dropScreensCache = true,
                    dropInitialGraphCache = false,
                    dropVersionCache = false
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "dropInitialGraphCache",
            signature = "Boolean · required",
            description = "Clears the stored initial navigation graph. The client asks the server for the graph at startup and falls back to the stored one when it cannot be reached, so with this flag a start without the server has no graph to show. The effect appears on the next start, so this page cannot show it. The button only confirms that the event completes.",
            demo = {
                editResult("dc_g")
                editButtons {
                    editButton("Drop the initial graph cache") {
                        DropCaches(
                            trigger = EventTriggers.onClick(),
                            dropScreensCache = false,
                            dropInitialGraphCache = true,
                            dropVersionCache = false,
                            events = editOutcome("dc_g", success = "Initial graph cache dropped · onSuccess", failure = "onFailure")
                        )
                    }
                }
            },
            code = """
                DropCaches(
                    trigger = EventTriggers.onClick(),
                    dropScreensCache = false,
                    dropInitialGraphCache = true,
                    dropVersionCache = false
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "dropVersionCache",
            signature = "Boolean · required",
            description = "Clears the stored version marker. At the next start the client finds no stored version, treats it as older than the server's, drops the screens and the graph copies and stores the new version. Dropping the marker is the way to force a full refresh on the next start without dropping the other two now. You can see it with the first demo: press 1 to store a copy, press the button below, reload the page, and press 2: it now fails with the timeout, where without the drop it would have been answered from the stored copy.",
            demo = {
                editResult("dc_v")
                editButtons {
                    editButton("Drop the version cache") {
                        DropCaches(
                            trigger = EventTriggers.onClick(),
                            dropScreensCache = false,
                            dropInitialGraphCache = false,
                            dropVersionCache = true,
                            events = editOutcome("dc_v", success = "Version cache dropped · onSuccess", failure = "onFailure")
                        )
                    }
                }
            },
            code = """
                DropCaches(
                    trigger = EventTriggers.onClick(),
                    dropScreensCache = false,
                    dropInitialGraphCache = false,
                    dropVersionCache = true
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "All three false",
            signature = "dropScreensCache = false, dropInitialGraphCache = false, dropVersionCache = false",
            description = "Nothing is cleared and the event still ends with onSuccess. The Drop nothing button in the first demo does it: press 1, then Drop nothing, then 2 and the stored copy is still there.",
            code = """
                DropCaches(
                    trigger = EventTriggers.onClick(),
                    dropScreensCache = false,
                    dropInitialGraphCache = false,
                    dropVersionCache = false
                )
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Sign out and forget the screens",
            scenario = "A sign-out clears the stored screens and, once that succeeded, confirms. The screens of one account then cannot be shown to the next, because the next fetch has no stored copy to fall back on.",
            code = """
                DropCaches(
                    trigger = EventTriggers.onClick(),
                    dropScreensCache = true,
                    dropInitialGraphCache = false,
                    dropVersionCache = false,
                    events = { DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Signed out") }
                )
            """.trimIndent(),
            demo = {
                editButtons {
                    editButton("Sign out") {
                        DropCaches(
                            trigger = EventTriggers.onClick(),
                            dropScreensCache = true,
                            dropInitialGraphCache = false,
                            dropVersionCache = false,
                            events = { toast(EventTriggers.onSuccess(), "Signed out, the stored screens were cleared") }
                        )
                    }
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "The graph and version flags change what happens at the next start. The version flag can be seen by reloading the page after dropping it, the graph flag only without the server. Their buttons confirm that the event completes."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "While the server answers, a fetch refreshes the stored copy, unless the screen set a ttl that has not passed yet: then the stored copy is shown without a request. Otherwise the cache matters when the server does not answer."),
    ),
    related = listOf(
        eventRelation("GetScreen", "Fetching a screen, with its stored copy"),
        eventRelation("RefreshScreen", "Reloading the current screen"),
    ),
)

private fun TileSchemaBuilderScope.openButtons(prefix: String, items: List<Pair<String, String>>) {
    editResult(prefix)
    editButtons {
        items.forEachIndexed { index, (label, url) ->
            editButton(label, tonal = index == 0) {
                OpenExternalLink(
                    trigger = EventTriggers.onClick(),
                    url = url,
                    events = {
                        setText(EventTriggers.onSuccess(), "${prefix}_result", "$label · onSuccess")
                        setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "$label · onFailure · <||>")
                    }
                )
            }
        }
    }
}

private const val DOCS_URL = "https://kotlinlang.org/docs/multiplatform.html"
private const val UNREACHABLE_URL = "https://mosaic-no-such-host.invalid/"

private fun openExternalLinkEditorial() = ShowroomEditorial(
    summary = "Opens a URL outside the app, in the system browser or the app that handles it.",
    overview = "OpenExternalLink gives a `url` to the platform and lets it decide how to open it. In a browser it opens a new tab, on desktop it uses the default browser, on Android it starts a view intent and on iOS it opens the URL. It does not read incoming data.\n\n" +
        "onSuccess fires after the platform accepted the request, with no data. onFailure fires with the Throwable when nothing on the device handles the address or the browser blocks the new tab, and the error is logged. Accepted is not the same as useful: the browser accepts a URL whose host does not exist and shows its own error page, so onSuccess says only that the request was handed over.",
    use = listOf(
        "Linking to documentation, terms or a help page.",
        "Opening a map, a phone or a mail address by its scheme.",
        "Anything that must leave the app instead of navigating inside it.",
    ),
    avoid = listOf(
        "Moving between screens of the app: Navigate.",
        "Knowing whether the page loaded: the event cannot tell.",
        "Showing a web page inside the app.",
    ),
    mainDemo = { openButtons("oel_m", listOf("Open the Kotlin docs" to DOCS_URL)) },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "url",
            signature = "String · required",
            description = "The address to open, as a full URL with its scheme. https addresses open the browser. The first button opens a real page in a new tab, and the second an address whose host does not exist: the tab opens with the browser's own error and the event still fires onSuccess, because the request was accepted. The result line says what the event reported, and the new tab is whatever the browser made of the address.",
            demo = { openButtons("oel_u", listOf("Open the Kotlin docs" to DOCS_URL, "Open an unreachable host" to UNREACHABLE_URL)) },
            code = """
                OpenExternalLink(
                    trigger = EventTriggers.onClick(),
                    url = "https://kotlinlang.org/docs/multiplatform.html"
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "onSuccess and onFailure by platform",
            signature = "what throws where",
            description = "The runner reports onFailure whenever the platform call throws, so where a failure can happen depends on the platform's call. The browser call never throws for an unknown or unreachable address. The others can throw, which is when onFailure fires with the exception.",
            reference = listOf(
                ShowroomProperty("Browser (Wasm)", "window.open(url, _blank)", "", "Opens a new tab and does not throw on a bad address. A blocked pop-up is not reported as a failure either."),
                ShowroomProperty("Desktop (JVM)", "Desktop.browse(URI(url))", "", "Throws on a malformed URI or when the desktop cannot open it, which fires onFailure."),
                ShowroomProperty("Android", "startActivity(ACTION_VIEW)", "", "Throws when no app handles the address, which fires onFailure."),
                ShowroomProperty("iOS", "UIApplication.openURL", "", "Opens the URL through the system."),
            ),
            referenceHeaders = Triple("Platform", "Call", "When it throws"),
            code = """
                OpenExternalLink(
                    trigger = EventTriggers.onClick(),
                    url = "https://example.org",
                    events = {
                        UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("status", mappedIncomingTileUpdateData("text" to "<||>")) })
                    }
                )
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "A help link in the footer",
            scenario = "Help opens the documentation in a new tab and, once the request was accepted, says so under the button. Nothing is shown when the user does not press it.",
            code = """
                Button(
                    text = "Help",
                    events = {
                        OpenExternalLink(
                            trigger = EventTriggers.onClick(),
                            url = "https://kotlinlang.org/docs/multiplatform.html",
                            events = { UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("note", inlineTileUpdateData("text" to "Opened in a new tab")) }) }
                        )
                    }
                )
            """.trimIndent(),
            demo = { openButtons("oel_c", listOf("Help" to DOCS_URL)) }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "onSuccess means the platform accepted the request, not that the address exists or that a page loaded."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "A browser can block a new tab that was not opened by a user gesture, and then onFailure fires. Open it from a click."),
    ),
    related = listOf(
        eventRelation("Navigate", "Moving inside the app"),
        eventRelation("RequestPermission", "Another system event"),
    ),
)

private val permissionTriggers = listOf("onPermissionsAcquired", "onPermissionsDenied", "onPermissionRationale", "onSuccess", "onFailure")

private fun EventSchemaBuilderScope.ask(prefix: String, permissions: List<Permissions>) {
    clearBoard(prefix, permissionTriggers)
    RequestPermission(
        trigger = EventTriggers.onClick(),
        permissions = permissions,
        events = {
            mark(EventTriggers.onPermissionsAcquired(), prefix, "onPermissionsAcquired")
            mark(EventTriggers.onPermissionsDenied(), prefix, "onPermissionsDenied")
            mark(EventTriggers.onPermissionRationale(), prefix, "onPermissionRationale")
            mark(EventTriggers.onSuccess(), prefix, "onSuccess")
            mark(EventTriggers.onFailure(), prefix, "onFailure")
        }
    )
}

private fun TileSchemaBuilderScope.permissionDemo(prefix: String, items: List<Pair<String, List<Permissions>>>) {
    editButtons {
        items.forEachIndexed { index, (label, permissions) ->
            editButton(label, tonal = index == 0) { ask(prefix, permissions) }
        }
    }
    board(prefix, permissionTriggers)
}

private fun requestPermissionEditorial() = ShowroomEditorial(
    summary = "Asks the platform for runtime permissions and branches on the outcome.",
    overview = "RequestPermission asks for the permissions in `permissions` through the platform's permission manager and fires triggers for the outcome. When everything was granted, onPermissionsAcquired fires and then onSuccess. When the request was denied, onPermissionsDenied fires and then onFailure. When the platform wants a rationale shown before asking again, onPermissionRationale fires alone. No trigger carries data.\n\n" +
        "How a permission is asked belongs to the platform. In a browser, camera and microphone call getUserMedia (the stream is stopped at once), location asks for the position, and notification asks the notification permission; the browser shows its own prompt. Gallery, storage and contacts are not asked in a browser and count as granted. The permissions are requested one after the other and the first one that is not granted ends the request, so the ones after it are not asked. The desktop client grants everything without asking.",
    use = listOf(
        "Asking just before a feature that needs the permission, such as the camera for a scan.",
        "Explaining why when the user refused, using onPermissionsDenied.",
        "Chaining the feature itself onto onSuccess.",
    ),
    avoid = listOf(
        "Asking for everything at startup.",
        "Assuming a refusal is final: the user can allow it later in the settings.",
        "Relying on onPermissionRationale outside Android: other platforms never fire it.",
    ),
    mainDemo = { permissionDemo("rp_m", listOf("Ask for the gallery" to listOf(galleryPermission()), "Ask for the camera" to listOf(cameraPermission()))) },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "permissions",
            signature = "List<Permissions> · required",
            description = "The permissions to request, built with cameraPermission(), galleryPermission(), storagePermission(), microphonePermission(), locationPermission(), notificationPermission() and contactsPermission(). In a browser gallery, storage and contacts are granted without a prompt, so those buttons always end in onSuccess. The others open the browser's own prompt. Allow and Block decide the outcome, and a permission the browser has already blocked is denied without a prompt. Camera and microphone are also denied when the device has none.",
            demo = {
                permissionDemo(
                    "rp_p",
                    listOf(
                        "Gallery" to listOf(galleryPermission()),
                        "Storage" to listOf(storagePermission()),
                        "Contacts" to listOf(contactsPermission()),
                        "Camera" to listOf(cameraPermission()),
                        "Microphone" to listOf(microphonePermission()),
                        "Location" to listOf(locationPermission()),
                        "Notification" to listOf(notificationPermission()),
                    )
                )
            },
            code = """
                RequestPermission(
                    trigger = EventTriggers.onClick(),
                    permissions = listOf(cameraPermission(), microphonePermission()),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", inlineTileUpdateData("text" to "Ready")) })
                        UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("status", inlineTileUpdateData("text" to "Permission needed")) })
                    }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "Several permissions, and an empty list",
            signature = "permissions = listOf(a, b, c)",
            description = "The permissions are asked in the order of the list and the first one that is not granted ends the request. With Gallery then Camera, the gallery is granted and the camera decides the outcome. With Camera first and refused, the gallery is never asked. An empty list asks for nothing and counts as granted: onPermissionsAcquired and onSuccess fire.",
            demo = {
                permissionDemo(
                    "rp_s",
                    listOf(
                        "Gallery, then camera" to listOf(galleryPermission(), cameraPermission()),
                        "Camera, then gallery" to listOf(cameraPermission(), galleryPermission()),
                        "Empty list" to emptyList(),
                    )
                )
            },
            code = """
                RequestPermission(trigger = EventTriggers.onClick(), permissions = listOf(galleryPermission(), cameraPermission()))

                RequestPermission(trigger = EventTriggers.onClick(), permissions = emptyList())
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "The five triggers",
            signature = "onPermissionsAcquired · onPermissionsDenied · onPermissionRationale · onSuccess · onFailure",
            description = "Granted fires onPermissionsAcquired and then onSuccess, so use the first for what belongs to the permission and the second for the next step. Denied fires onPermissionsDenied and then onFailure. onPermissionRationale fires alone, without onSuccess or onFailure, only when the platform says to explain first, which is an Android behavior. The boards above show which ones fired for each press.",
            reference = listOf(
                ShowroomProperty("onPermissionsAcquired", "then onSuccess", "", "Every requested permission was granted."),
                ShowroomProperty("onPermissionsDenied", "then onFailure", "", "The request was denied."),
                ShowroomProperty("onPermissionRationale", "alone", "", "The platform wants an explanation before asking again. Chain it and request once more."),
            ),
            referenceHeaders = Triple("Trigger", "Followed by", "When"),
            code = """
                RequestPermission(
                    trigger = EventTriggers.onClick(),
                    permissions = listOf(cameraPermission()),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onPermissionsDenied(), updates = { update("hint", inlineTileUpdateData("text" to "Allow the camera in the settings")) })
                        UpdateTiles(trigger = EventTriggers.onPermissionRationale(), updates = { update("hint", inlineTileUpdateData("text" to "The camera is used to scan the code")) })
                    }
                )
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Ask for the camera only when scanning",
            scenario = "Scan a code asks for the camera. When it is granted the scan starts, and when it is denied the line explains where to allow it. The line starts empty and always ends in one of the two.",
            code = """
                Button(
                    text = "Scan a code",
                    events = {
                        RequestPermission(
                            trigger = EventTriggers.onClick(),
                            permissions = listOf(cameraPermission()),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", inlineTileUpdateData("text" to "Scanning")) })
                                UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("status", inlineTileUpdateData("text" to "Allow the camera in the settings")) })
                            }
                        )
                    }
                )
            """.trimIndent(),
            demo = {
                editResult("rp_u", "No scan yet")
                editButtons {
                    editButton("Scan a code") {
                        RequestPermission(
                            trigger = EventTriggers.onClick(),
                            permissions = listOf(cameraPermission()),
                            events = {
                                setText(EventTriggers.onSuccess(), "rp_u_result", "Scanning")
                                setText(EventTriggers.onFailure(), "rp_u_result", "Allow the camera in the settings")
                            }
                        )
                    }
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "The first permission that is not granted ends the request, so later ones in the list are not asked."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "Which permissions need a prompt depends on the platform. In a browser gallery, storage and contacts never do."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Ask just before the feature, and explain a refusal in onPermissionsDenied."),
    ),
    related = listOf(
        eventRelation("TakePicture", "Needs the camera"),
        eventRelation("OpenExternalLink", "Another system event"),
    ),
)
