package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.events.time.StartCountdownTimerEventSchema.TimerData
import dev.catbit.mosaic.core.data.schemas.event.events.time.StartTimeLoopEventSchema.TimeData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.CancelEvents
import dev.catbit.mosaic.server.builder.event.builders.system.CheckIfHasInternetConnection
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.event.builders.event.RunCancellableEvents
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.StartTimeLoop
import dev.catbit.mosaic.server.builder.event.builders.time.milliseconds
import dev.catbit.mosaic.server.builder.event.builders.time.seconds
import dev.catbit.mosaic.server.builder.event.builders.tiles.AddTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.ReplaceTiles
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun timeEventsEditorial() = mapOf(
    "StartCountdownTimer" to countdownEditorial(),
    "StartTimeLoop" to timeLoopEditorial(),
)

private fun EventSchemaBuilderScope.countdown(
    prefix: String,
    timerData: TimerData,
    cancellableId: String? = null,
) {
    val timer: EventSchemaBuilderScope.(Boolean) -> Unit = { inline ->
        StartCountdownTimer(
            trigger = if (inline) EventTriggers.inline() else EventTriggers.onClick(),
            timerData = timerData,
            events = {
                setTextFromIncoming(EventTriggers.onTimeTick(), "${prefix}_result", "Remaining: <||>")
                setText(EventTriggers.onTimeFinish(), "${prefix}_result", "Finished · onTimeFinish")
            }
        )
    }
    if (cancellableId == null) {
        timer(false)
    } else {
        RunCancellableEvents(
            trigger = EventTriggers.onClick(),
            cancellableEventId = cancellableId,
            events = { timer(true) }
        )
    }
}

private fun EventSchemaBuilderScope.stop(prefix: String, cancellableId: String) {
    CancelEvents(
        trigger = EventTriggers.onClick(),
        cancellableEventId = cancellableId,
        events = {
            setText(EventTriggers.onSuccess(), "${prefix}_result", "Stopped · CancelEvents onSuccess")
            setText(EventTriggers.onFailure(), "${prefix}_result", "Nothing was running · CancelEvents onFailure")
        }
    )
}

private fun TileSchemaBuilderScope.status(prefix: String, line: String) {
    SimpleText(id = "${prefix}_result", text = line, typography = typographyBodyMedium(), style = editFull)
}

private fun countdownEditorial() = ShowroomEditorial(
    summary = "Counts down in the background and tells you at every tick and at the end.",
    overview = "StartCountdownTimer starts a countdown and returns at once, so the events after it keep running while the timer counts in the background. It fires onTimeTick for every tick, carrying the remaining amount as incoming data, and onTimeFinish once at the end. The first tick comes immediately, with the initial value, and after each tick the timer waits one step.\n\n" +
        "timerData is built with seconds(initial, step) or milliseconds(initial, step). The ticks are initial, initial minus step, and so on while the value is at least step, so the last tick is never zero: it is the step itself or the first value above it. onTimeFinish fires one step after the last tick, so a countdown of 5 seconds with a step of 1 ticks 5, 4, 3, 2, 1 and finishes at the fifth second. Nothing reports success or failure.",
    use = listOf(
        "A resend code button that comes back after a few seconds.",
        "An undo window after a destructive action.",
        "A delay before something happens, with the time left on screen.",
    ),
    avoid = listOf(
        "A repeating task with no end: StartTimeLoop.",
        "Waiting for a server answer: the request events report their own result.",
        "A countdown that must go on after the screen is left: a plain one stops with the screen, and a RunCancellableEvents one stops with it only when tieToScreenLifecycle is true.",
    ),
    mainDemo = {
        status("cdt_m", "Not started")
        editButtons {
            editButton("Start 5 seconds") { countdown("cdt_m", seconds(initial = 5, step = 1)) }
        }
    },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "timerData with seconds",
            signature = "seconds(initial: Int, step: Int)",
            description = "A countdown in whole seconds. The data of every tick is an integer. Press the button and read the line: 5, 4, 3, 2, 1 and then Finished, one per second. The server checks the numbers when the screen is built: initial and step have to be positive and step has to be smaller than initial, or building the screen throws.",
            demo = {
                status("cdt_s", "Not started")
                editButtons { editButton("Start seconds(5, 1)") { countdown("cdt_s", seconds(initial = 5, step = 1)) } }
            },
            code = """
                StartCountdownTimer(
                    trigger = EventTriggers.onClick(),
                    timerData = seconds(initial = 5, step = 1),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onTimeTick(), updates = { update("status", mappedIncomingTileUpdateData("text" to "Remaining: <||>")) })
                        UpdateTiles(trigger = EventTriggers.onTimeFinish(), updates = { update("status", inlineTileUpdateData("text" to "Finished")) })
                    }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "step",
            signature = "step: Int or Long, smaller than initial",
            description = "How much is taken at each tick, and also how long the timer waits between ticks, in the unit of the timer. It has to be positive: a step of 0 makes building the screen throw. With seconds(10, 3) the ticks are 10, 7 and 4, one every 3 seconds: the next value would be 1, which is below the step, so the countdown stops there. onTimeFinish comes 3 seconds after the 4, at the ninth second. With seconds(6, 2) the ticks are 6, 4 and 2.",
            demo = {
                status("cdt_p", "Not started")
                editButtons {
                    editButton("Start seconds(10, 3)") { countdown("cdt_p", seconds(initial = 10, step = 3)) }
                    editButton("Start seconds(6, 2)", tonal = false) { countdown("cdt_p", seconds(initial = 6, step = 2)) }
                }
            },
            code = """
                StartCountdownTimer(trigger = EventTriggers.onClick(), timerData = seconds(initial = 10, step = 3))
                StartCountdownTimer(trigger = EventTriggers.onClick(), timerData = seconds(initial = 6, step = 2))
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "timerData with milliseconds",
            signature = "milliseconds(initial: Long, step: Long)",
            description = "The same countdown in milliseconds, for a finer clock. The data of every tick is a long. With milliseconds(1000, 250) the ticks are 1000, 750, 500 and 250, one every quarter of a second, and the finish comes a quarter of a second after the last one.",
            demo = {
                status("cdt_ms", "Not started")
                editButtons { editButton("Start milliseconds(1000, 250)") { countdown("cdt_ms", milliseconds(initial = 1000, step = 250)) } }
            },
            code = """
                StartCountdownTimer(
                    trigger = EventTriggers.onClick(),
                    timerData = milliseconds(initial = 1000, step = 250)
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "onTimeTick and onTimeFinish",
            signature = "onTimeTick(data = remaining), onTimeFinish()",
            description = "onTimeTick fires once per tick with the remaining amount as incoming data, so map it into a tile with the <||> placeholder. onTimeFinish fires once, with no data, when the countdown ends. Nothing is fired for success or failure, and a countdown that is cancelled never fires onTimeFinish. The first line is the last tick received and the second says whether the finish arrived. The last tick is never 0, so onTimeFinish is where a clock writes its 0.",
            demo = {
                status("cdt_t", "Last tick: none")
                status("cdt_t_end", "Finish: not fired")
                editButtons {
                    editButton("Start") {
                        setText(EventTriggers.onClick(), "cdt_t_result", "Last tick: none")
                        setText(EventTriggers.onClick(), "cdt_t_end_result", "Finish: not fired")
                        StartCountdownTimer(
                            trigger = EventTriggers.onClick(),
                            timerData = seconds(initial = 3, step = 1),
                            events = {
                                setTextFromIncoming(EventTriggers.onTimeTick(), "cdt_t_result", "Last tick: <||>")
                                setText(EventTriggers.onTimeFinish(), "cdt_t_end_result", "Finish: fired, the clock can now show 0")
                            }
                        )
                    }
                }
            },
            code = """
                StartCountdownTimer(
                    trigger = EventTriggers.onClick(),
                    timerData = seconds(initial = 3, step = 1),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onTimeTick(), updates = { update("tick", mappedIncomingTileUpdateData("text" to "Last tick: <||>")) })
                        UpdateTiles(trigger = EventTriggers.onTimeFinish(), updates = { update("finish", inlineTileUpdateData("text" to "Finish: fired, the clock can now show 0")) })
                    }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "Stopping and starting twice",
            signature = "RunCancellableEvents { StartCountdownTimer }",
            description = "A countdown runs by itself until it ends. Started twice, two countdowns run at the same time and both write to the line, so it flickers between their values. Wrapped in a RunCancellableEvents with an id, starting it again cancels the first one, and a CancelEvents with the same id stops it, with no onTimeFinish. Press Start twice a second apart in each row and compare, then stop the second. One more difference, seen by leaving the page while the timer runs: a plain countdown stops with the screen and never fires onTimeFinish, while one inside RunCancellableEvents keeps going and still fires it after the screen was left, unless that RunCancellableEvents sets tieToScreenLifecycle = true, which stops it with the screen.",
            demo = {
                status("cdt_c", "Not started")
                editButtons {
                    editButton("Start, plain") { countdown("cdt_c", seconds(initial = 6, step = 1)) }
                    editButton("Start, cancellable", tonal = false) { countdown("cdt_c", seconds(initial = 6, step = 1), cancellableId = "cdt_c_job") }
                    editButton("Stop the cancellable", tonal = false) { stop("cdt_c", "cdt_c_job") }
                }
            },
            code = """
                RunCancellableEvents(
                    trigger = EventTriggers.onClick(),
                    cancellableEventId = "countdown",
                    events = {
                        StartCountdownTimer(trigger = EventTriggers.inline(), timerData = seconds(initial = 6, step = 1))
                    }
                )
                CancelEvents(trigger = EventTriggers.onClick(), cancellableEventId = "countdown")
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Resend the code in 5 seconds",
            scenario = "Pressing Resend disables the button and counts down on the line, and when the time is up the button is back. The line starts on Ready, so it is never blank.",
            code = """
                Button(
                    id = "resend",
                    text = "Resend code",
                    events = {
                        UpdateTiles(trigger = EventTriggers.onClick(), updates = { update("resend", inlineTileUpdateData("enabled" to false)) })
                        StartCountdownTimer(
                            trigger = EventTriggers.onClick(),
                            timerData = seconds(initial = 5, step = 1),
                            events = {
                                UpdateTiles(trigger = EventTriggers.onTimeTick(), updates = { update("status", mappedIncomingTileUpdateData("text" to "Resend in <||> s")) })
                                UpdateTiles(trigger = EventTriggers.onTimeFinish(), updates = {
                                    update("resend", inlineTileUpdateData("enabled" to true))
                                    update("status", inlineTileUpdateData("text" to "Ready"))
                                })
                            }
                        )
                    }
                )
            """.trimIndent(),
            demo = {
                status("cdt_u1", "Ready")
                editButtons {
                    Button(
                        id = "cdt_u1_btn",
                        text = "Resend code",
                        events = {
                            setTileField(EventTriggers.onClick(), "cdt_u1_btn", "enabled", false)
                            StartCountdownTimer(
                                trigger = EventTriggers.onClick(),
                                timerData = seconds(initial = 5, step = 1),
                                events = {
                                    setTextFromIncoming(EventTriggers.onTimeTick(), "cdt_u1_result", "Resend in <||> s")
                                    setText(EventTriggers.onTimeFinish(), "cdt_u1_result", "Ready")
                                    setTileField(EventTriggers.onTimeFinish(), "cdt_u1_btn", "enabled", true)
                                }
                            )
                        }
                    )
                }
            }
        ),
        ShowroomUseCase(
            title = "Undo for 5 seconds",
            scenario = "Delete starts a countdown that ends in Deleted for good, and Undo inside the window cancels it and writes Restored. The line starts on Nothing deleted and always ends in one of the two outcomes.",
            code = """
                Button(text = "Delete", events = {
                    RunCancellableEvents(
                        trigger = EventTriggers.onClick(),
                        cancellableEventId = "delete",
                        events = {
                            StartCountdownTimer(
                                trigger = EventTriggers.inline(),
                                timerData = seconds(initial = 5, step = 1),
                                events = {
                                    UpdateTiles(trigger = EventTriggers.onTimeTick(), updates = { update("status", mappedIncomingTileUpdateData("text" to "Deleting in <||> s")) })
                                    UpdateTiles(trigger = EventTriggers.onTimeFinish(), updates = { update("status", inlineTileUpdateData("text" to "Deleted for good")) })
                                }
                            )
                        }
                    )
                })
                Button(text = "Undo", events = {
                    CancelEvents(trigger = EventTriggers.onClick(), cancellableEventId = "delete", events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", inlineTileUpdateData("text" to "Restored")) })
                    })
                })
            """.trimIndent(),
            demo = {
                status("cdt_u2", "Nothing deleted")
                editButtons {
                    editButton("Delete") {
                        RunCancellableEvents(
                            trigger = EventTriggers.onClick(),
                            cancellableEventId = "cdt_u2_job",
                            events = {
                                StartCountdownTimer(
                                    trigger = EventTriggers.inline(),
                                    timerData = seconds(initial = 5, step = 1),
                                    events = {
                                        setTextFromIncoming(EventTriggers.onTimeTick(), "cdt_u2_result", "Deleting in <||> s")
                                        setText(EventTriggers.onTimeFinish(), "cdt_u2_result", "Deleted for good")
                                    }
                                )
                            }
                        )
                    }
                    editButton("Undo", tonal = false) {
                        CancelEvents(
                            trigger = EventTriggers.onClick(),
                            cancellableEventId = "cdt_u2_job",
                            events = {
                                setText(EventTriggers.onSuccess(), "cdt_u2_result", "Restored")
                                setText(EventTriggers.onFailure(), "cdt_u2_result", "Nothing to undo")
                            }
                        )
                    }
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The first tick fires at once with the initial value, and there is never a tick with zero: the last tick is the step, or the first value above it when initial is not a multiple of step. To show 0, write it from onTimeFinish."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "A countdown started twice runs twice. Wrap it in RunCancellableEvents with an id when a second press has to replace the first."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "Cancelling stops the ticks and the finish: onTimeFinish does not fire for a countdown that was cancelled."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "A countdown inside RunCancellableEvents is not tied to the screen by default: it goes on, and fires onTimeFinish, after the user left. Set tieToScreenLifecycle = true on the RunCancellableEvents, or cancel it before navigating, when that is not wanted."),
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "The step has to be positive: milliseconds and seconds throw when the screen is built with a step of 0."),
    ),
    related = listOf(
        eventRelation("StartTimeLoop", "A timer that never ends"),
        eventRelation("RunCancellableEvents", "Makes a countdown stoppable"),
        eventRelation("CancelEvents", "Stops it before it ends"),
    ),
)

private fun EventSchemaBuilderScope.loop(
    prefix: String,
    timeData: TimeData,
    cancellableId: String? = null,
) {
    val body: EventSchemaBuilderScope.(Boolean) -> Unit = { inline ->
        StartTimeLoop(
            trigger = if (inline) EventTriggers.inline() else EventTriggers.onClick(),
            timeData = timeData,
            events = {
                AddTiles(
                    trigger = EventTriggers.onTimeLoop(),
                    groupingTileId = "${prefix}_dots",
                    tiles = { SimpleText(text = "●", typography = typographyBodyMedium()) }
                )
            }
        )
    }
    if (cancellableId == null) {
        body(false)
    } else {
        RunCancellableEvents(
            trigger = EventTriggers.onClick(),
            cancellableEventId = cancellableId,
            events = { body(true) }
        )
    }
}

private fun EventSchemaBuilderScope.clearDots(prefix: String, label: String = "Ticks:") {
    ReplaceTiles(
        trigger = EventTriggers.onClick(),
        groupingTileId = "${prefix}_dots",
        tiles = { SimpleText(text = label, typography = typographyBodyMedium()) }
    )
}

private fun TileSchemaBuilderScope.dots(prefix: String) {
    FlowRow(
        id = "${prefix}_dots",
        style = editFull,
        horizontalArrangement = arrangeHorizontallySpacedBy(6),
        verticalArrangement = arrangeVerticallySpacedBy(4),
    ) { SimpleText(text = "Ticks:", typography = typographyBodyMedium()) }
}

private fun timeLoopEditorial() = ShowroomEditorial(
    summary = "Fires onTimeLoop again and again, once per period, until it is stopped.",
    overview = "StartTimeLoop starts a loop in the background and returns at once. Every period it fires onTimeLoop, with no data, and it never ends by itself. The first fire comes after the first delay, not immediately: with a period of 2 seconds, nothing happens for 2 seconds and then a tick arrives every 2 seconds.\n\n" +
        "timeData is built with seconds(delay) or milliseconds(delay), and the delay has to be positive. Since there is no end, the only way to stop it is to start it inside a RunCancellableEvents and cancel that id with CancelEvents. Nothing reports success or failure.",
    use = listOf(
        "Polling a status every few seconds while a screen is open.",
        "A heartbeat or a blinking indicator.",
        "Refreshing something on a fixed rhythm, with a way to stop.",
    ),
    avoid = listOf(
        "Something that should happen once after a delay: StartCountdownTimer.",
        "Starting it with no way to stop it: only leaving the screen ends a plain loop.",
        "A precise clock: the period is a wait between ticks, so it drifts.",
    ),
    mainDemo = {
        dots("stl_m")
        status("stl_m", "Stopped")
        editButtons {
            editButton("Start every 1 s") {
                clearDots("stl_m")
                setText(EventTriggers.onClick(), "stl_m_result", "Running, first tick in 1 s")
                loop("stl_m", seconds(delay = 1), cancellableId = "stl_m_job")
            }
            editButton("Stop", tonal = false) { stop("stl_m", "stl_m_job") }
        }
    },
    replacesVariations = true,
    propertyGuide = listOf(
        ShowroomPropertyGuide(
            name = "timeData with seconds",
            signature = "seconds(delay: Int)",
            description = "The period in whole seconds. The first tick arrives after one period, so right after pressing Start the row is empty, and a dot is added every 2 seconds. The delay has to be positive: building the screen throws for zero or a negative value.",
            demo = {
                dots("stl_s")
                status("stl_s", "Stopped")
                editButtons {
                    editButton("Start every 2 s") {
                        clearDots("stl_s")
                        setText(EventTriggers.onClick(), "stl_s_result", "Running, first tick in 2 s")
                        loop("stl_s", seconds(delay = 2), cancellableId = "stl_s_job")
                    }
                    editButton("Stop", tonal = false) { stop("stl_s", "stl_s_job") }
                }
            },
            code = """
                RunCancellableEvents(
                    trigger = EventTriggers.onClick(),
                    cancellableEventId = "loop",
                    events = {
                        StartTimeLoop(
                            trigger = EventTriggers.inline(),
                            timeData = seconds(delay = 2),
                            events = {
                                AddTiles(trigger = EventTriggers.onTimeLoop(), groupingTileId = "dots", tiles = { SimpleText(text = "●") })
                            }
                        )
                    }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "timeData with milliseconds",
            signature = "milliseconds(delay: Long)",
            description = "The period in milliseconds, for a faster rhythm. At 400 milliseconds about two and a half dots appear per second. The delay has to be positive here too.",
            demo = {
                dots("stl_ms")
                status("stl_ms", "Stopped")
                editButtons {
                    editButton("Start every 400 ms") {
                        clearDots("stl_ms")
                        setText(EventTriggers.onClick(), "stl_ms_result", "Running every 400 ms")
                        loop("stl_ms", milliseconds(delay = 400), cancellableId = "stl_ms_job")
                    }
                    editButton("Stop", tonal = false) { stop("stl_ms", "stl_ms_job") }
                }
            },
            code = """
                StartTimeLoop(
                    trigger = EventTriggers.inline(),
                    timeData = milliseconds(delay = 400),
                    events = { AddTiles(trigger = EventTriggers.onTimeLoop(), groupingTileId = "dots", tiles = { SimpleText(text = "●") }) }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "onTimeLoop",
            signature = "onTimeLoop()",
            description = "The only trigger. It fires once per period, for as long as the loop runs, and carries no data, so a tick that has to show a number needs state of its own: here every tick adds a dot to the row and the dots are the count. Nothing is fired for success or failure, and nothing fires when the loop is stopped.",
            demo = {
                dots("stl_t")
                status("stl_t", "Stopped")
                editButtons {
                    editButton("Start every 1 s") {
                        clearDots("stl_t")
                        setText(EventTriggers.onClick(), "stl_t_result", "Running")
                        loop("stl_t", seconds(delay = 1), cancellableId = "stl_t_job")
                    }
                    editButton("Stop", tonal = false) { stop("stl_t", "stl_t_job") }
                }
            },
            code = """
                StartTimeLoop(
                    trigger = EventTriggers.inline(),
                    timeData = seconds(delay = 1),
                    events = { AddTiles(trigger = EventTriggers.onTimeLoop(), groupingTileId = "dots", tiles = { SimpleText(text = "●") }) }
                )
            """.trimIndent()
        ),
        ShowroomPropertyGuide(
            name = "Stopping, and starting twice",
            signature = "RunCancellableEvents { StartTimeLoop } and CancelEvents",
            description = "Start it inside a RunCancellableEvents with an id and stop it with a CancelEvents with the same id. Starting again with the same id cancels the running loop and starts a new one, so pressing Start twice keeps one dot per second. Stop with nothing running makes CancelEvents fire onFailure, and the line says so. Press Start twice, then Stop twice, and read the line. A loop started with the last button, without the wrapper, cannot be stopped from the page: it ends only when the screen is left, and Stop reports that nothing was running. Inside the wrapper the loop is not tied to the screen by default, so it goes on after the user left until a CancelEvents stops it; tieToScreenLifecycle = true on the wrapper stops it with the screen.",
            demo = {
                dots("stl_c")
                status("stl_c", "Stopped")
                editButtons {
                    editButton("Start every 1 s") {
                        clearDots("stl_c")
                        setText(EventTriggers.onClick(), "stl_c_result", "Running")
                        loop("stl_c", seconds(delay = 1), cancellableId = "stl_c_job")
                    }
                    editButton("Stop", tonal = false) { stop("stl_c", "stl_c_job") }
                    editButton("Start, no wrapper", tonal = false) {
                        clearDots("stl_c")
                        setText(EventTriggers.onClick(), "stl_c_result", "Running with no way to stop it here")
                        loop("stl_c", seconds(delay = 1))
                    }
                }
            },
            code = """
                CancelEvents(
                    trigger = EventTriggers.onClick(),
                    cancellableEventId = "loop",
                    events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", inlineTileUpdateData("text" to "Stopped")) })
                        UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("status", inlineTileUpdateData("text" to "Nothing was running")) })
                    }
                )
            """.trimIndent()
        ),
    ),
    useCases = listOf(
        ShowroomUseCase(
            title = "Poll the server every 2 seconds",
            scenario = "Start polling asks the server for its version every 2 seconds and writes the answer on the line, and Stop ends it. The line starts on Not polling and is rewritten on every answer, so it never goes blank.",
            code = """
                Button(text = "Start polling", events = {
                    RunCancellableEvents(
                        trigger = EventTriggers.onClick(),
                        cancellableEventId = "poll",
                        events = {
                            StartTimeLoop(
                                trigger = EventTriggers.inline(),
                                timeData = seconds(delay = 2),
                                events = {
                                    CheckIfHasInternetConnection(
                                        trigger = EventTriggers.onTimeLoop(),
                                        events = {
                                            UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", inlineTileUpdateData("text" to "Online")) })
                                            UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("status", inlineTileUpdateData("text" to "Offline")) })
                                        }
                                    )
                                }
                            )
                        }
                    )
                })
            """.trimIndent(),
            demo = {
                status("stl_u1", "Not polling")
                editButtons {
                    editButton("Start polling") {
                        setText(EventTriggers.onClick(), "stl_u1_result", "Polling, first answer in 2 s")
                        RunCancellableEvents(
                            trigger = EventTriggers.onClick(),
                            cancellableEventId = "stl_u1_job",
                            events = {
                                StartTimeLoop(
                                    trigger = EventTriggers.inline(),
                                    timeData = seconds(delay = 2),
                                    events = {
                                        CheckIfHasInternetConnection(
                                            trigger = EventTriggers.onTimeLoop(),
                                            events = {
                                                setText(EventTriggers.onSuccess(), "stl_u1_result", "Online · answered")
                                                setText(EventTriggers.onFailure(), "stl_u1_result", "Offline · no answer")
                                            }
                                        )
                                    }
                                )
                            }
                        )
                    }
                    editButton("Stop", tonal = false) { stop("stl_u1", "stl_u1_job") }
                }
            }
        ),
        ShowroomUseCase(
            title = "A loop that stops itself after 5 seconds",
            scenario = "Start runs a loop that adds a dot per second and, in the same cancellable group, a countdown of 5 seconds that cancels the loop when it ends and writes Stopped after 5 s. A second press restarts both, and the line starts on Idle.",
            code = """
                RunCancellableEvents(
                    trigger = EventTriggers.onClick(),
                    cancellableEventId = "timeboxed",
                    events = {
                        StartTimeLoop(trigger = EventTriggers.inline(), timeData = seconds(delay = 1), events = {
                            AddTiles(trigger = EventTriggers.onTimeLoop(), groupingTileId = "dots", tiles = { SimpleText(text = "●") })
                        })
                        StartCountdownTimer(trigger = EventTriggers.inline(), timerData = seconds(initial = 5, step = 1), events = {
                            CancelEvents(trigger = EventTriggers.onTimeFinish(), cancellableEventId = "timeboxed", events = {
                                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", inlineTileUpdateData("text" to "Stopped after 5 s")) })
                            })
                        })
                    }
                )
            """.trimIndent(),
            demo = {
                dots("stl_u2")
                status("stl_u2", "Idle")
                editButtons {
                    editButton("Start for 5 s") {
                        clearDots("stl_u2")
                        setText(EventTriggers.onClick(), "stl_u2_result", "Running for 5 s")
                        RunCancellableEvents(
                            trigger = EventTriggers.onClick(),
                            cancellableEventId = "stl_u2_job",
                            events = {
                                StartTimeLoop(
                                    trigger = EventTriggers.inline(),
                                    timeData = seconds(delay = 1),
                                    events = {
                                        AddTiles(
                                            trigger = EventTriggers.onTimeLoop(),
                                            groupingTileId = "stl_u2_dots",
                                            tiles = { SimpleText(text = "●", typography = typographyBodyMedium()) }
                                        )
                                    }
                                )
                                StartCountdownTimer(
                                    trigger = EventTriggers.inline(),
                                    timerData = seconds(initial = 5, step = 1),
                                    events = {
                                        CancelEvents(
                                            trigger = EventTriggers.onTimeFinish(),
                                            cancellableEventId = "stl_u2_job",
                                            events = { setText(EventTriggers.onSuccess(), "stl_u2_result", "Stopped after 5 s") }
                                        )
                                    }
                                )
                            }
                        )
                    }
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.WARNING, "The loop never ends by itself. Inside a RunCancellableEvents it can be stopped, but by default it is not tied to the screen: it keeps running after the user left, polling included, until a CancelEvents stops it. Set tieToScreenLifecycle = true on the wrapper to stop it with the screen."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "Without the wrapper the loop stops when the screen is left, but nothing on the screen can stop it before."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "The first tick comes after one period, not at once. Fire the first run yourself if the first answer cannot wait."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "onTimeLoop carries no data. A visible count needs its own state, like the dots on this page."),
    ),
    related = listOf(
        eventRelation("StartCountdownTimer", "A timer that ends by itself"),
        eventRelation("RunCancellableEvents", "Makes the loop stoppable"),
        eventRelation("CancelEvents", "Stops it"),
    ),
)
