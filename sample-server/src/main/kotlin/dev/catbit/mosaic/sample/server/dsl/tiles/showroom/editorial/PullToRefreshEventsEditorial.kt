package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.BuildConfig
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.event.builders.pull_to_refresh.StopRefreshing
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.LazyColumn
import dev.catbit.mosaic.server.builder.tile.builders.grouping.PullToRefresh
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge

internal fun pullToRefreshEventsEditorial() = mapOf(
    "StopRefreshing" to stopRefreshingEditorial(),
)

private fun TileSchemaBuilderScope.refreshFeed(prefix: String) {
    PullToRefresh(
        id = "${prefix}_ptr",
        style = { size(width = fillHorizontally(), height = fixedVertically(120)) },
        events = {
            workThenStop(EventTriggers.onPull(), prefix, "/status/200", stopOnFailure = true, label = "Pulled")
        },
        tiles = {
            LazyColumn(style = { size(width = fillHorizontally(), height = fillVertically()) }) {
                listOf("Build 482 finished", "Ana commented on the release plan").forEach { line ->
                    Row(
                        arrangement = arrangeHorizontallySpacedBy(12),
                        alignment = alignVerticallyToCenter(),
                        style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 8, vertical = 10) }
                    ) {
                        Icon(icon = icon("notifications"))
                        SimpleText(text = line, typography = typographyBodyLarge())
                    }
                }
            }
        }
    )
}

private fun EventSchemaBuilderScope.startRefreshing(trigger: dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger, prefix: String, text: String) {
    setTileField(trigger, "${prefix}_ptr", "isRefreshing", true)
    setText(trigger, "${prefix}_result", text)
}

private fun EventSchemaBuilderScope.workThenStop(
    trigger: dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger,
    prefix: String,
    path: String,
    stopOnFailure: Boolean,
    label: String,
) {
    startRefreshing(trigger, prefix, "$label · refreshing")
    afterSeconds(trigger, 2) {
        SendNetworkRequest(
            trigger = EventTriggers.onTimeFinish(),
            url = BuildConfig.BASE_URL + path,
            method = httpGet(),
            events = {
                StopRefreshing(
                    trigger = EventTriggers.onSuccess(),
                    tileId = "${prefix}_ptr",
                    events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "$label · request succeeded, StopRefreshing sent") }
                )
                if (stopOnFailure) {
                    StopRefreshing(
                        trigger = EventTriggers.onFailure(),
                        tileId = "${prefix}_ptr",
                        events = { setText(EventTriggers.onSuccess(), "${prefix}_result", "$label · request failed, StopRefreshing sent") }
                    )
                } else {
                    setText(EventTriggers.onFailure(), "${prefix}_result", "$label · request failed, no StopRefreshing: the spinner stays")
                }
            }
        )
    }
}

private fun TileSchemaBuilderScope.resetRefresh(prefix: String) {
    editButton("Reset", tonal = false) {
        setTileField(EventTriggers.onClick(), "${prefix}_ptr", "isRefreshing", false)
        setText(EventTriggers.onClick(), "${prefix}_result", "Nothing sent yet")
    }
}

private fun stopRefreshingEditorial() = ShowroomEditorial(
    summary = "Stops the loading indicator of a PullToRefresh tile.",
    overview = "StopRefreshing looks the PullToRefresh up by `tileId` and sends it its own stop event, which sets `isRefreshing` to false. The tile never hides the spinner by itself: pulling only sets `isRefreshing` to true and fires OnPull, so the server has to end every refresh flow with this event, on the success branch and on the failure branch alike.\n\n" +
        "onSuccess fires when the signal reached a tile with that id, and carries no data. onFailure carries the Throwable when no tile with that id is on the screen. StopRefreshing does not use incomingData.",
    use = listOf(
        "Ending the refresh after the data came back.",
        "Ending the refresh when the request failed, so the spinner does not run forever.",
        "Cutting a refresh short from another tile.",
    ),
    avoid = listOf(
        "Starting a refresh: the pull gesture, or a patch of `isRefreshing`, does that.",
        "Ending it only on success: a failed request would leave the spinner running.",
    ),
    mainDemo = {
        editResult("sr_m")
        refreshFeed("sr_m")
        editButtons {
            editButton("Refresh that succeeds") { workThenStop(EventTriggers.onClick(), "sr_m", "/status/200", true, "Refresh") }
            resetRefresh("sr_m")
        }
    },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "tileId",
            signature = "String · required",
            description = "The id of the PullToRefresh tile. Its own id stops the spinner. An id that is not on the screen fails, and onFailure carries a TileNotFoundException. The id of a tile of another type is ignored and onSuccess still fires. Start refreshing first, then try each case.",
            demo = {
                editResult("sr_i")
                refreshFeed("sr_i")
                SimpleText(id = "sr_i_label", text = "A plain text tile")
                editButtons {
                    editButton("Start refreshing") { startRefreshing(EventTriggers.onClick(), "sr_i", "Refreshing, nothing will stop it yet") }
                    editButton("Stop: its own id", tonal = false) {
                        StopRefreshing(
                            trigger = EventTriggers.onClick(),
                            tileId = "sr_i_ptr",
                            events = {
                            setText(EventTriggers.onSuccess(), "sr_i_result", "Own id · onSuccess")
                            }
                        )
                    }
                    editButton("Stop: unknown id", tonal = false) {
                        StopRefreshing(
                            trigger = EventTriggers.onClick(),
                            tileId = "sr_i_missing",
                            events = {
                            setTextFromIncoming(EventTriggers.onFailure(), "sr_i_result", "Unknown id · onFailure · <||>")
                            }
                        )
                    }
                    editButton("Stop: a text tile's id", tonal = false) {
                        StopRefreshing(
                            trigger = EventTriggers.onClick(),
                            tileId = "sr_i_label",
                            events = {
                            setText(EventTriggers.onSuccess(), "sr_i_result", "Text tile's id · onSuccess, the spinner keeps running")
                            }
                        )
                    }
                    resetRefresh("sr_i")
                }
            },
            code = """
                StopRefreshing(trigger = EventTriggers.onSuccess(), tileId = "feed_ptr")

                StopRefreshing(
                    trigger = EventTriggers.onClick(),
                    tileId = "unknown",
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
            name = "Both branches of the refresh",
            signature = "onSuccess and onFailure",
            description = "Each button starts a refresh, waits two seconds as the work and then calls the sample server. The first request succeeds and the second fails with a 500. Both stop the spinner. In the third the failure branch has no StopRefreshing, so the spinner stays until Reset.",
            demo = {
                editResult("sr_b")
                refreshFeed("sr_b")
                editButtons {
                    editButton("Request succeeds") { workThenStop(EventTriggers.onClick(), "sr_b", "/status/200", true, "Succeeds") }
                    editButton("Request fails, both stop", tonal = false) { workThenStop(EventTriggers.onClick(), "sr_b", "/status/500", true, "Fails") }
                    editButton("Request fails, only success stops", tonal = false) { workThenStop(EventTriggers.onClick(), "sr_b", "/status/500", false, "Fails") }
                    resetRefresh("sr_b")
                }
            },
            code = """
                PullToRefresh(
                    id = "feed_ptr",
                    events = {
                        SendNetworkRequest(
                            trigger = EventTriggers.onPull(),
                            url = "https://api.example.com/feed",
                            method = httpGet(),
                            events = {
                                StopRefreshing(trigger = EventTriggers.onSuccess(), tileId = "feed_ptr")
                                StopRefreshing(trigger = EventTriggers.onFailure(), tileId = "feed_ptr")
                            }
                        )
                    },
                    tiles = { LazyColumn { /* rows */ } }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "Stopping when nothing is running",
            signature = "isRefreshing is already false",
            description = "StopRefreshing sets `isRefreshing` to false whatever it was. When no refresh is running it changes nothing and onSuccess still fires, so it is safe to send it twice.",
            demo = {
                editResult("sr_n")
                refreshFeed("sr_n")
                editButtons {
                    editButton("Stop (idle)") {
                        StopRefreshing(
                            trigger = EventTriggers.onClick(),
                            tileId = "sr_n_ptr",
                            events = {
                            setText(EventTriggers.onSuccess(), "sr_n_result", "Stopped an idle tile · onSuccess")
                            }
                        )
                    }
                    resetRefresh("sr_n")
                }
            },
            code = """
                StopRefreshing(trigger = EventTriggers.onClick(), tileId = "feed_ptr")
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "A feed that always ends its refresh",
            scenario = "Pulling the list down, or pressing the button, starts a refresh. Whether the request works or fails, the spinner ends and a line says which happened.",
            code = """
                PullToRefresh(
                    id = "feed_ptr",
                    events = {
                        SendNetworkRequest(
                            trigger = EventTriggers.onPull(),
                            url = "https://api.example.com/feed",
                            method = httpGet(),
                            events = {
                                StopRefreshing(trigger = EventTriggers.onSuccess(), tileId = "feed_ptr")
                                StopRefreshing(trigger = EventTriggers.onFailure(), tileId = "feed_ptr")
                            }
                        )
                    },
                    tiles = { LazyColumn { /* rows */ } }
                )
            """.trimIndent(),
            demo = {
                editResult("sr_u1")
                refreshFeed("sr_u1")
                editButtons {
                    editButton("Refresh") { workThenStop(EventTriggers.onClick(), "sr_u1", "/status/200", true, "Refresh") }
                    editButton("Refresh (server down)", tonal = false) { workThenStop(EventTriggers.onClick(), "sr_u1", "/status/500", true, "Refresh") }
                    resetRefresh("sr_u1")
                }
            }
        ),
        ShowroomUseCase(
            title = "Cancel a refresh from another tile",
            scenario = "A Cancel button outside the list ends the refresh that is running, without waiting for the request.",
            code = """
                Button(
                    text = "Cancel",
                    events = { StopRefreshing(trigger = EventTriggers.onClick(), tileId = "feed_ptr") }
                )
            """.trimIndent(),
            demo = {
                editResult("sr_u2")
                refreshFeed("sr_u2")
                editButtons {
                    editButton("Start refreshing") { startRefreshing(EventTriggers.onClick(), "sr_u2", "Refreshing") }
                    editButton("Cancel", tonal = false) {
                        StopRefreshing(
                            trigger = EventTriggers.onClick(),
                            tileId = "sr_u2_ptr",
                            events = {
                            setText(EventTriggers.onSuccess(), "sr_u2_result", "Cancelled · onSuccess")
                            }
                        )
                    }
                    resetRefresh("sr_u2")
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "The spinner never stops by itself. Put a StopRefreshing on the failure branch as well as on the success branch."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The pull gesture needs touch: with a mouse it does not trigger. The demo buttons start the refresh by patching `isRefreshing`, the state the gesture sets, so they work with a mouse. With touch emulation, dragging the list down ran the same flow: the indicator followed the drag, OnPull fired on release, the request ran and StopRefreshing ended the spinner."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The event is delivered to whichever tile has the id. If it is a tile of another type, nothing happens to it and onSuccess still fires."),
    ),
    related = listOf(
        tileRelation("PullToRefresh", "The tile this event stops"),
        eventRelation("SendNetworkRequest", "The usual refresh work"),
        eventRelation("UpdateTiles", "Patch isRefreshing"),
        eventRelation("StartCountdownTimer", "Simulate the work"),
    ),
)
