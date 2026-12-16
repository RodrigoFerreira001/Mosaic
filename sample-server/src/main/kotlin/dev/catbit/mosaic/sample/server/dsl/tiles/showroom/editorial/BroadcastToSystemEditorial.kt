package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.system.BroadcastToSystem
import dev.catbit.mosaic.server.builder.event.builders.system.incomingBroadcastData
import dev.catbit.mosaic.server.builder.event.builders.system.inlineBroadcastData
import dev.catbit.mosaic.server.builder.event.builders.tiles.AddTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.ReplaceTiles
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.system.SystemBroadcastListener
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

private fun TileSchemaBuilderScope.listenerFor(prefix: String, ids: List<String>) {
    SystemBroadcastListener(
        id = "${prefix}_listener",
        tiles = {
            Column(arrangement = arrangeVerticallySpacedBy(4)) {
                ids.forEach { SimpleText(id = "${prefix}_$it", text = "$it: nothing received", typography = typographyBodyMedium()) }
            }
        },
        events = {
            ids.forEach { setTextFromIncoming(EventTriggers.onSystemBroadcast(it), "${prefix}_$it", "$it: received <||>") }
        }
    )
}

private fun EventSchemaBuilderScope.send(prefix: String, broadcastId: String, value: Any, label: String) {
    BroadcastToSystem(
        trigger = EventTriggers.onClick(),
        broadcastId = broadcastId,
        data = inlineBroadcastData(value),
        events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "$label · onSuccess") }
    )
}

internal fun broadcastToSystemEditorial() = ShowroomEditorial(
    summary = "Publishes a value on the app-wide system broadcast channel under an id.",
    overview = "BroadcastToSystem hands a payload to the client's system broadcast channel, tagged with a `broadcastId`. Whatever is listening for that id receives the payload as incoming data: a SystemBroadcastListener tile, an event declared on a screen, or native code in the host app that collects the channel.\n\n" +
        "The channel belongs to the whole app, not to one screen, so the sender needs to know only an id and a payload and the receiver can be on another screen. It has no memory: a value reaches only the listeners that are mounted at that moment, and a broadcast nobody listens to is dropped without an error.\n\n" +
        "`data` chooses the payload. inlineBroadcastData(value) publishes a literal declared on the event, and incomingBroadcastData() publishes the incoming data of the event, which is the only case that can fail: with null there is nothing to publish and onFailure fires.",
    use = listOf(
        "Telling another screen that something changed.",
        "Several tiles reacting to one signal without knowing each other.",
        "Handing a value to native code in the host app.",
    ),
    avoid = listOf(
        "Updating a tile of the same screen: UpdateTiles reaches it directly.",
        "A signal that must be kept for a screen not open yet: the channel does not replay.",
        "Sending data to a server: SendNetworkRequest.",
    ),
    mainDemo = {
        editResult("bts_m")
        listenerFor("bts_m", listOf("bts_try"))
        editButtons {
            editButton("Send hello") { send("bts_m", "bts_try", "hello", "hello") }
            editButton("Send a new value", tonal = false) { send("bts_m", "bts_try", "second value", "second value") }
        }
    },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "broadcastId",
            signature = "String · required",
            description = "The id the value is published under. A listener receives a broadcast only when its OnSystemBroadcast trigger carries exactly the same id, so the match is by equality and is case-sensitive. The id is shared by the whole app: two features that pick the same id will hear each other, so prefix it. A broadcast with an id nobody listens to still fires onSuccess.",
            demo = {
                editResult("bts_i")
                editButtons {
                    editButton("Send bts_i_a") { send("bts_i", "bts_i_a", "for a", "bts_i_a") }
                    editButton("Send bts_i_b", tonal = false) { send("bts_i", "bts_i_b", "for b", "bts_i_b") }
                    editButton("Send BTS_I_A, other case", tonal = false) { send("bts_i", "BTS_I_A", "wrong case", "BTS_I_A") }
                    editButton("Send bts_i_none, no listener", tonal = false) { send("bts_i", "bts_i_none", "nobody", "bts_i_none") }
                }
                listenerFor("bts_i", listOf("bts_i_a", "bts_i_b"))
            },
            code = """
                SystemBroadcastListener(
                    tiles = { SimpleText(id = "line_a", text = "nothing received") },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSystemBroadcast("bts_i_a"),
                            updates = { update("line_a", mappedIncomingTileUpdateData("text" to "received <||>")) }
                        )
                    }
                )

                BroadcastToSystem(
                    trigger = EventTriggers.onClick(),
                    broadcastId = "bts_i_a",
                    data = inlineBroadcastData("for a")
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "data: inlineBroadcastData(value)",
            signature = "inlineBroadcastData(data: AnySerializable)",
            description = "Publishes a literal. Any JSON-friendly value works, and the receiver gets it as incoming data: text, numbers, booleans, lists and maps. An empty string is a value like any other and is published. The demo sends one of each and the receiver writes what arrived.",
            demo = {
                editResult("bts_d")
                listenerFor("bts_d", listOf("bts_d_value"))
                editButtons {
                    editButton("Text") { send("bts_d", "bts_d_value", "hello", "Text") }
                    editButton("Empty text", tonal = false) { send("bts_d", "bts_d_value", "", "Empty text") }
                    editButton("Integer", tonal = false) { send("bts_d", "bts_d_value", 42, "Integer") }
                    editButton("Decimal", tonal = false) { send("bts_d", "bts_d_value", 3.5, "Decimal") }
                    editButton("Boolean", tonal = false) { send("bts_d", "bts_d_value", true, "Boolean") }
                    editButton("List", tonal = false) { send("bts_d", "bts_d_value", listOf("a", "b", 3), "List") }
                    editButton("Map", tonal = false) { send("bts_d", "bts_d_value", mapOf("plan" to "pro", "seats" to 3), "Map") }
                }
            },
            code = """
                BroadcastToSystem(
                    trigger = EventTriggers.onClick(),
                    broadcastId = "profile_changed",
                    data = inlineBroadcastData(mapOf("plan" to "pro", "seats" to 3))
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "data: incomingBroadcastData()",
            signature = "incomingBroadcastData()",
            description = "Publishes the incoming data of the event, so the payload is whatever the previous event or trigger delivered. Typing in the field below publishes each keystroke, and an empty field publishes an empty string, which is a value. A button has no incoming data, so the same event wired to a click has nothing to publish and fires onFailure with no data.",
            demo = {
                editResult("bts_c")
                listenerFor("bts_c", listOf("bts_c_text"))
                TextField(
                    id = "bts_c_field",
                    label = "Type to publish",
                    style = editFull,
                    events = {
                        BroadcastToSystem(
                            trigger = EventTriggers.onTextChanged(),
                            broadcastId = "bts_c_text",
                            data = incomingBroadcastData(),
                            events = {
                                setText(EventTriggers.onSuccess(), "bts_c_result", "Typing · onSuccess")
                                setText(EventTriggers.onFailure(), "bts_c_result", "Typing · onFailure")
                            }
                        )
                    }
                )
                editButtons {
                    editButton("Publish with no incoming data") {
                        BroadcastToSystem(
                            trigger = EventTriggers.onClick(),
                            broadcastId = "bts_c_text",
                            data = incomingBroadcastData(),
                            events = {
                                setText(EventTriggers.onSuccess(), "bts_c_result", "Click · onSuccess")
                                setText(EventTriggers.onFailure(), "bts_c_result", "Click · onFailure, nothing to publish")
                            }
                        )
                    }
                }
            },
            code = """
                TextField(
                    label = "Type to publish",
                    events = {
                        BroadcastToSystem(
                            trigger = EventTriggers.onTextChanged(),
                            broadcastId = "draft",
                            data = incomingBroadcastData(),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("status", inlineTileUpdateData("text" to "Nothing to publish")) })
                            }
                        )
                    }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "Who receives it",
            signature = "SystemBroadcastListener · the events of a screen",
            description = "Two kinds of receiver exist. A SystemBroadcastListener tile turns each broadcast into an OnSystemBroadcast trigger for its own events. The screen itself does the same for the events declared on it. A button or any other tile does not listen. The small screen below has both: the broadcast writes into the line of the listener tile and into the line the screen's own event writes.",
            demo = {
                simpleScreenFrame(
                    prefix = "bts_r",
                    initialEvents = { setTextFromIncoming(EventTriggers.onSystemBroadcast("bts_r_signal"), "bts_r_result", "Screen event: received <||>") }
                ) {
                    screenPanel("bts_r", "A screen with a listener inside") {
                        SystemBroadcastListener(
                            id = "bts_r_listener",
                            tiles = { SimpleText(id = "bts_r_tile", text = "Listener tile: nothing received", typography = typographyBodyMedium()) },
                            events = { setTextFromIncoming(EventTriggers.onSystemBroadcast("bts_r_signal"), "bts_r_tile", "Listener tile: received <||>") }
                        )
                        editButtons {
                            editButton("Send signal") {
                                BroadcastToSystem(trigger = EventTriggers.onClick(), broadcastId = "bts_r_signal", data = inlineBroadcastData("ping"))
                            }
                        }
                    }
                }
            },
            code = """
                entry(
                    screenId = "orders",
                    initialEvents = {
                        UpdateTiles(
                            trigger = EventTriggers.onSystemBroadcast("signal"),
                            updates = { update("status", mappedIncomingTileUpdateData("text" to "<||>")) }
                        )
                    },
                    initialTiles = { }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "No replay",
            signature = "a broadcast reaches only the listeners mounted when it is sent",
            description = "The channel keeps nothing. Press Send first: nobody listens yet, the value is dropped, and onSuccess fires anyway. Then mount the listener and press Send again: now it is heard. Mounting does not bring back the first one. The listener writes into the line that says what it heard. Reset takes the listener away again.",
            demo = {
                editResult("bts_n")
                editButtons {
                    editButton("Send bts_n_late") { send("bts_n", "bts_n_late", "ping", "Sent") }
                    editButton("Mount the listener", tonal = false) {
                        AddTiles(
                            trigger = EventTriggers.onClick(),
                            groupingTileId = "bts_n_host",
                            events = { setText(EventTriggers.onSuccess(), "bts_n_result", "Listener mounted") },
                            tiles = {
                                SystemBroadcastListener(
                                    id = "bts_n_l",
                                    tiles = { SimpleText(text = "Listener mounted and waiting", typography = typographyBodyMedium()) },
                                    events = { setTextFromIncoming(EventTriggers.onSystemBroadcast("bts_n_late"), "bts_n_heard", "Heard: <||>") }
                                )
                            }
                        )
                    }
                    editButton("Reset", tonal = false) {
                        ReplaceTiles(
                            trigger = EventTriggers.onClick(),
                            groupingTileId = "bts_n_host",
                            events = {
                                setText(EventTriggers.onSuccess(), "bts_n_result", "Listener removed")
                                setText(EventTriggers.onSuccess(), "bts_n_heard", "Nothing heard yet")
                            },
                            tiles = { SimpleText(text = "No listener mounted", typography = typographyBodyMedium()) }
                        )
                    }
                }
                SimpleText(id = "bts_n_heard", text = "Nothing heard yet", typography = typographyBodyMedium())
                Column(id = "bts_n_host", arrangement = arrangeVerticallySpacedBy(4)) {
                    SimpleText(text = "No listener mounted", typography = typographyBodyMedium())
                }
            },
            code = """
                BroadcastToSystem(trigger = EventTriggers.onClick(), broadcastId = "late", data = inlineBroadcastData("ping"))

                AddTiles(
                    trigger = EventTriggers.onClick(),
                    groupingTileId = "host",
                    tiles = { SystemBroadcastListener(tiles = { }, events = { }) }
                )
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "One signal, two tiles that never met",
            scenario = "A status chip and a footer note live in different containers and listen for the same sync broadcast. Start sync and Finish sync each publish one payload and both tiles write it, so they always agree, whichever button is pressed first and however often.",
            code = """
                SystemBroadcastListener(
                    tiles = { SimpleText(id = "chip", text = "Idle") },
                    events = {
                        UpdateTiles(
                            trigger = EventTriggers.onSystemBroadcast("sync"),
                            updates = { update("chip", mappedIncomingTileUpdateData("text" to "<||>")) }
                        )
                    }
                )

                BroadcastToSystem(trigger = EventTriggers.onClick(), broadcastId = "sync", data = inlineBroadcastData("Syncing"))
            """.trimIndent(),
            demo = {
                SimpleText(id = "bts_u1_chip", text = "Chip: Idle", typography = typographyBodyMedium())
                SimpleText(id = "bts_u1_note", text = "Footer: Idle", typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
                SystemBroadcastListener(
                    id = "bts_u1_listener",
                    tiles = { },
                    events = {
                        setTextFromIncoming(EventTriggers.onSystemBroadcast("bts_u1_sync"), "bts_u1_chip", "Chip: <||>")
                        setTextFromIncoming(EventTriggers.onSystemBroadcast("bts_u1_sync"), "bts_u1_note", "Footer: <||>")
                    }
                )
                editButtons {
                    editButton("Start sync") { send("bts_u1", "bts_u1_sync", "Syncing", "Start sync") }
                    editButton("Finish sync", tonal = false) { send("bts_u1", "bts_u1_sync", "Synced", "Finish sync") }
                    editButton("Back to idle", tonal = false) { send("bts_u1", "bts_u1_sync", "Idle", "Back to idle") }
                }
                editResult("bts_u1")
            }
        ),
        ShowroomUseCase(
            title = "Tell the app, then confirm to the user",
            scenario = "Choosing a preference publishes it for the rest of the app and, once it was published, shows a confirmation. The child event runs only after the value was sent, because it hangs on onSuccess.",
            code = """
                BroadcastToSystem(
                    trigger = EventTriggers.onClick(),
                    broadcastId = "density",
                    data = inlineBroadcastData("compact"),
                    events = { DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Preference saved") }
                )
            """.trimIndent(),
            demo = {
                listenerFor("bts_u2", listOf("bts_u2_density"))
                editButtons {
                    editButton("Compact") {
                        BroadcastToSystem(
                            trigger = EventTriggers.onClick(),
                            broadcastId = "bts_u2_density",
                            data = inlineBroadcastData("compact"),
                            events = { toast(EventTriggers.onSuccess(), "Preference saved: compact") }
                        )
                    }
                    editButton("Comfortable", tonal = false) {
                        BroadcastToSystem(
                            trigger = EventTriggers.onClick(),
                            broadcastId = "bts_u2_density",
                            data = inlineBroadcastData("comfortable"),
                            events = { toast(EventTriggers.onSuccess(), "Preference saved: comfortable") }
                        )
                    }
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "onSuccess means the value was published, not that someone heard it. With no mounted listener the value is dropped."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The channel is app-wide. Native code in the host app can also collect it through the SystemBroadcastChannel it gets from Koin."),
        ShowroomCalloutContent(ShowroomCalloutKind.TIP, "Prefix the broadcastId with the feature name. Every screen shares the same id space."),
    ),
    related = listOf(
        tileRelation("SystemBroadcastListener", "The tile that turns a broadcast into a trigger"),
        eventRelation("CheckIfHasInternetConnection", "Another system event"),
        eventRelation("UpdateTiles", "Reaching a tile of the same screen"),
    ),
)
