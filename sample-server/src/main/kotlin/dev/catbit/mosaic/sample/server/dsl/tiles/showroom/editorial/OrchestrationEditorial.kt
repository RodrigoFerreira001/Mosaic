package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.sample.server.BuildConfig
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.server.builder.data.fullAccessMode
import dev.catbit.mosaic.server.builder.data.inlineData
import dev.catbit.mosaic.server.builder.data.screenPlainData
import dev.catbit.mosaic.server.builder.data.applicationPlainData
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.event.builders.navigation.poppingUpTo
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.seconds
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitIncomingUpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.RemoveData
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.CancelEvents
import dev.catbit.mosaic.server.builder.event.builders.event.RunCancellableEvents
import dev.catbit.mosaic.server.builder.event.builders.event.RunEvents
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.event.builders.event.UpdateEvents
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun orchestrationEventsEditorial() = mapOf(
    "RunEvents" to runEventsEditorial(),
    "RunCancellableEvents" to runCancellableEditorial(),
    "CancelEvents" to cancelEventsEditorial(),
    "TriggerEvent" to triggerEventEditorial(),
    "UpdateEvents" to updateEventsEditorial(),
)

private val slowUrl = BuildConfig.BASE_URL + "/slow-response?ms=1500"

private fun TileSchemaBuilderScope.stepLines(prefix: String, count: Int = 3) {
    (1..count).forEach {
        SimpleText(id = "${prefix}_s$it", text = "Step $it: waiting", typography = typographyBodyMedium(), style = editFull)
    }
}

private fun TileSchemaBuilderScope.stepsReset(prefix: String, count: Int = 3, extra: () -> Unit = {}) {
    editButton("Reset", tonal = false) {
        (1..count).forEach { setText(EventTriggers.onClick(), "${prefix}_s$it", "Step $it: waiting") }
        setText(EventTriggers.onClick(), "${prefix}_result", "Nothing sent yet")
        RemoveData(trigger = EventTriggers.onClick(), deletions = { addDeletion(screenPlainData(), singleAccessMode("oe_probe")) })
    }
}

private fun runEventsEditorial() = ShowroomEditorial(
    summary = "Runs a list of events in order, all at once, from a single trigger.",
    overview = "RunEvents does not chain: the events you put inside it are the work it does. They run one after the other, right away, each receiving the incomingData that reached RunEvents, whatever trigger they declare.\n\n" +
        "Use it to fan one trigger out into several actions, or to group actions you want to run together.",
    use = listOf(
        "One click has to do several independent things, and each needs the same incoming value.",
        "A set of actions is reused as a unit and has to run in a fixed order.",
    ),
    avoid = listOf(
        "The second action needs the result of the first: chain it with onSuccess instead.",
        "You want to run something only when a previous event succeeded: RunEvents runs everything.",
    ),
    mainDemo = {
        stepLines("rem")
        editResult("rem")
        editButtons {
            editButton("Run the three steps") {
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(inlineData("who" to "Ana"), singleAccessMode("who")) },
                    events = {
                        RunEvents(
                            trigger = EventTriggers.onSuccess(),
                            events = {
                                setTextFromIncoming(EventTriggers.inline(), "rem_s1", "Step 1 received <||>")
                                setTextFromIncoming(EventTriggers.inline(), "rem_s2", "Step 2 received <||>")
                                setTextFromIncoming(EventTriggers.inline(), "rem_s3", "Step 3 received <||>")
                            }
                        )
                    }
                )
            }
            stepsReset("rem")
        }
    },
    replacesVariations = true,
    propertyGuide = runEventsGuides(),
    useCases = listOf(saveEffectsUseCase(), sharedReadUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "An entry that declares onSuccess or onFailure runs twice: once as part of the list and once more when RunEvents fires that trigger, then without incomingData. Declare entries with EventTriggers.inline()."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "A failing entry does not stop the next ones. The event manager catches and logs whatever an entry throws, so with the built-in events RunEvents always fires onSuccess and onFailure does not happen."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Entries run one after the other, so an entry that waits, such as a network request, delays the ones after it. Use RunCancellableEvents when the whole list has to run in the background."
        ),
    ),
    related = listOf(
        eventRelation("RunCancellableEvents", "The same, but it can be stopped"),
        eventRelation("TriggerEvent", "Run one event declared elsewhere"),
    ),
)

private fun runEventsGuides() = listOf(
    ShowroomPropertyGuide(
        name = "events",
        signature = "block · the events to run, in order",
        description = "Here the events block is the work, not a chain that follows. Each entry runs as soon as the one before it finished, whatever trigger it declares.",
        points = listOf(
            "The trigger of an entry is not checked. EventTriggers.inline() is the neutral choice for entries that exist only to be run.",
            "An empty block runs nothing.",
        ),
        demo = {
            stepLines("rev")
            editResult("rev")
            editButtons {
                editButton("Run in order") {
                    RunEvents(
                        trigger = EventTriggers.onClick(),
                        events = {
                            setText(EventTriggers.inline(), "rev_s1", "Step 1 ran")
                            setText(EventTriggers.inline(), "rev_s2", "Step 2 ran")
                            setText(EventTriggers.inline(), "rev_s3", "Step 3 ran")
                        }
                    )
                }
                editButton("Entries with other triggers", tonal = false) {
                    RunEvents(
                        trigger = EventTriggers.onClick(),
                        events = {
                            setText(EventTriggers.onClick(), "rev_s1", "Step 1 ran, declared with onClick")
                            setText(EventTriggers.onDisplay(), "rev_s2", "Step 2 ran, declared with onDisplay")
                        }
                    )
                }
                editButton("Empty block", tonal = false) {
                    RunEvents(trigger = EventTriggers.onClick(), events = {})
                    setText(EventTriggers.onClick(), "rev_result", "An empty RunEvents ran and did nothing")
                }
                stepsReset("rev")
            }
        },
        code = """
            RunEvents(
                trigger = EventTriggers.onClick(),
                events = {
                    UpdateTiles(trigger = EventTriggers.inline(), updates = { update("a", inlineTileUpdateData("text" to "A")) })
                    UpdateTiles(trigger = EventTriggers.inline(), updates = { update("b", inlineTileUpdateData("text" to "B")) })
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "incomingData",
        signature = "Forwarded to every entry",
        description = "RunEvents hands its own incomingData, unchanged, to each entry. Entries do not see each other's results.",
        points = listOf(
            "Without incomingData, entries that need one find nothing and do nothing.",
        ),
        demo = {
            stepLines("rei")
            editResult("rei")
            editButtons {
                editButton("With incoming data") {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("who" to "Ana"), singleAccessMode("who")) },
                        events = {
                            RunEvents(
                                trigger = EventTriggers.onSuccess(),
                                events = {
                                    setTextFromIncoming(EventTriggers.inline(), "rei_s1", "Step 1 received <||>")
                                    setTextFromIncoming(EventTriggers.inline(), "rei_s2", "Step 2 received <||>")
                                    setTextFromIncoming(EventTriggers.inline(), "rei_s3", "Step 3 received <||>")
                                }
                            )
                        }
                    )
                }
                editButton("Without incoming data", tonal = false) {
                    RunEvents(
                        trigger = EventTriggers.onClick(),
                        events = {
                            setTextFromIncoming(EventTriggers.inline(), "rei_s1", "Step 1 received <||>")
                        }
                    )
                    setText(EventTriggers.onClick(), "rei_result", "Step 1 had nothing to show: the text above did not change")
                }
                stepsReset("rei")
            }
        },
        code = """
            GetData(
                trigger = EventTriggers.onClick(),
                readings = { reading(screenPlainData(), singleAccessMode("who")) },
                events = {
                    RunEvents(
                        trigger = EventTriggers.onSuccess(),
                        events = {
                            UpdateTiles(trigger = EventTriggers.inline(), updates = { update("a", mappedIncomingTileUpdateData("text" to "<||>")) })
                            UpdateTiles(trigger = EventTriggers.inline(), updates = { update("b", mappedIncomingTileUpdateData("text" to "<||>")) })
                        }
                    )
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess and onFailure",
        signature = "Two triggers, and an entry that declares one is run twice",
        description = "After the entries ran, RunEvents fires onSuccess, or onFailure when one of them threw. An entry that declares onSuccess or onFailure is also an entry of the list, so it is run once as part of the list and once more when the trigger fires.",
        points = listOf(
            "Do not put entries that declare onSuccess or onFailure in a RunEvents: they run twice, the second time with no incomingData.",
            "A failing entry does not stop the next ones.",
        ),
        demo = {
            stepLines("reo", 1)
            editResult("reo")
            editButtons {
                editButton("Entry that declares onSuccess") {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("who" to "Ana"), singleAccessMode("who")) },
                        events = {
                            RunEvents(
                                trigger = EventTriggers.onSuccess(),
                                events = {
                                    UpdateData(
                                        trigger = EventTriggers.onSuccess(),
                                        updates = { update(screenPlainData(), explicitIncomingUpdateData("oe_probe")) }
                                    )
                                }
                            )
                        }
                    )
                }
                gdReadButton("reo", "Read what it stored", screenPlainData(), fullAccessMode())
                editButton("A failing entry", tonal = false) {
                    RunEvents(
                        trigger = EventTriggers.onClick(),
                        events = {
                            GetData(
                                trigger = EventTriggers.inline(),
                                readings = { reading(inlineData("a" to 1), singleAccessMode("missing")) }
                            )
                            setText(EventTriggers.inline(), "reo_s1", "The entry after the failing one still ran")
                        }
                    )
                }
                stepsReset("reo", 1)
            }
        },
        code = """
            RunEvents(
                trigger = EventTriggers.onClick(),
                events = {
                    GetData(trigger = EventTriggers.inline(), readings = { reading(screenPlainData(), singleAccessMode("missing")) })
                    UpdateTiles(trigger = EventTriggers.inline(), updates = { update("b", inlineTileUpdateData("text" to "Still ran")) })
                }
            )
        """.trimIndent()
    ),
)

private fun saveEffectsUseCase() = ShowroomUseCase(
    title = "One click, three effects",
    scenario = "Confirming an order has to update the status line, show a snackbar and fill a receipt line. The three are independent, so one RunEvents on the button groups them under a single trigger.",
    code = """
        Button(
            text = "Confirm order",
            events = {
                RunEvents(
                    trigger = EventTriggers.onClick(),
                    events = {
                        UpdateTiles(trigger = EventTriggers.inline(), updates = { update("status", inlineTileUpdateData("text" to "Order confirmed")) })
                        DisplaySnackbar(trigger = EventTriggers.inline(), message = "Order confirmed")
                        UpdateTiles(trigger = EventTriggers.inline(), updates = { update("receipt", inlineTileUpdateData("text" to "Receipt #1042")) })
                    }
                )
            }
        )
    """,
    demo = {
        SimpleText(id = "reu1_status", text = "Status: open", typography = typographyBodyMedium(), style = editFull)
        SimpleText(id = "reu1_receipt", text = "Receipt: none", typography = typographyBodyMedium(), style = editFull)
        editButtons {
            editButton("Confirm order") {
                RunEvents(
                    trigger = EventTriggers.onClick(),
                    events = {
                        setText(EventTriggers.inline(), "reu1_status", "Status: order confirmed")
                        DisplaySnackbar(trigger = EventTriggers.inline(), message = "Order confirmed")
                        setText(EventTriggers.inline(), "reu1_receipt", "Receipt: #1042")
                    }
                )
            }
            editButton("Reopen", tonal = false) {
                RunEvents(
                    trigger = EventTriggers.onClick(),
                    events = {
                        setText(EventTriggers.inline(), "reu1_status", "Status: open")
                        setText(EventTriggers.inline(), "reu1_receipt", "Receipt: none")
                    }
                )
            }
        }
    }
)

private fun sharedReadUseCase() = ShowroomUseCase(
    title = "Show one read in several places",
    scenario = "A read gives the user's name. The header, the badge and the welcome line all show it. A single RunEvents under onSuccess hands the same value to each tile, with no chain between them.",
    code = """
        GetData(
            trigger = EventTriggers.onClick(),
            readings = { reading(screenPlainData(), singleAccessMode("name")) },
            events = {
                RunEvents(
                    trigger = EventTriggers.onSuccess(),
                    events = {
                        UpdateTiles(trigger = EventTriggers.inline(), updates = { update("header", mappedIncomingTileUpdateData("text" to "<||>")) })
                        UpdateTiles(trigger = EventTriggers.inline(), updates = { update("badge", mappedIncomingTileUpdateData("text" to "<||>")) })
                        UpdateTiles(trigger = EventTriggers.inline(), updates = { update("welcome", mappedIncomingTileUpdateData("text" to "Welcome, <||>")) })
                    }
                )
            }
        )
    """,
    demo = {
        SimpleText(id = "reu2_header", text = "Header: -", typography = typographyBodyMedium(), style = editFull)
        SimpleText(id = "reu2_badge", text = "Badge: -", typography = typographyBodyMedium(), style = editFull)
        SimpleText(id = "reu2_welcome", text = "Welcome line: -", typography = typographyBodyMedium(), style = editFull)
        editButtons {
            editButton("Read the user") {
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(inlineData("name" to "Ana"), singleAccessMode("name")) },
                    events = {
                        RunEvents(
                            trigger = EventTriggers.onSuccess(),
                            events = {
                                setTextFromIncoming(EventTriggers.inline(), "reu2_header", "Header: <||>")
                                setTextFromIncoming(EventTriggers.inline(), "reu2_badge", "Badge: <||>")
                                setTextFromIncoming(EventTriggers.inline(), "reu2_welcome", "Welcome line: Welcome, <||>")
                            }
                        )
                    }
                )
            }
            editButton("Clear", tonal = false) {
                RunEvents(
                    trigger = EventTriggers.onClick(),
                    events = {
                        setText(EventTriggers.inline(), "reu2_header", "Header: -")
                        setText(EventTriggers.inline(), "reu2_badge", "Badge: -")
                        setText(EventTriggers.inline(), "reu2_welcome", "Welcome line: -")
                    }
                )
            }
        }
    }
)

private fun EventSchemaBuilderScope.jobSteps(prefix: String) {
    (1..2).forEach { step ->
        SendNetworkRequest(
            trigger = EventTriggers.inline(),
            url = slowUrl,
            method = HttpMethod.GET,
            events = { setText(EventTriggers.onSuccess(), "${prefix}_s$step", "Step $step: done") }
        )
    }
}

private fun EventSchemaBuilderScope.markSteps(prefix: String, label: String) {
    (1..2).forEach { setText(EventTriggers.onClick(), "${prefix}_s$it", "Step $it: $label") }
}

private fun TileSchemaBuilderScope.jobButtons(prefix: String, jobId: String = "${prefix}_job") {
    editButton("Start the job") {
        markSteps(prefix, "running")
        RunCancellableEvents(
            trigger = EventTriggers.onClick(),
            cancellableEventId = jobId,
            events = { jobSteps(prefix) }
        )
        setText(EventTriggers.onClick(), "${prefix}_result", "Job registered, running in the background")
    }
    editButton("Cancel the job", tonal = false) {
        CancelEvents(
            trigger = EventTriggers.onClick(),
            cancellableEventId = jobId,
            events = {
                setText(EventTriggers.onSuccess(), "${prefix}_result", "Cancel: onSuccess, the job was stopped")
                setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "Cancel: onFailure <||>")
            }
        )
    }
    editButton("Reset", tonal = false) {
        markSteps(prefix, "waiting")
        setText(EventTriggers.onClick(), "${prefix}_result", "Nothing sent yet")
    }
}

private fun runCancellableEditorial() = ShowroomEditorial(
    summary = "Runs a list of events in the background, under an id that lets CancelEvents stop it.",
    overview = "RunCancellableEvents works like RunEvents, with two differences: the list runs in its own background job, and the job is registered under a cancellableEventId. The event itself finishes as soon as the job is registered; the steps keep going after that.\n\n" +
        "A later CancelEvents with the same id stops the job at its next waiting point, so a step that is waiting for a network response is abandoned and the steps after it never start.",
    use = listOf(
        "A multi-step flow that takes time and that the user can abandon, such as a sync or an upload.",
        "A new request replaces an old one: cancel the previous job, then start the new one.",
        "Work that belongs to the screen, such as polling while it is open: tie the job to the screen with tieToScreenLifecycle.",
    ),
    avoid = listOf(
        "The steps are instant, or nothing will ever need to stop them: RunEvents is enough.",
        "The next action must wait for the whole list to end: this event does not wait.",
    ),
    mainDemo = {
        SimpleText(id = "rcm_s1", text = "Step 1: waiting", typography = typographyBodyMedium(), style = editFull)
        SimpleText(id = "rcm_s2", text = "Step 2: waiting", typography = typographyBodyMedium(), style = editFull)
        editResult("rcm")
        editButtons { jobButtons("rcm") }
    },
    replacesVariations = true,
    propertyGuide = runCancellableGuides(),
    useCases = listOf(restartJobUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Starting a second job under an id that is still running cancels the first one, so an id always refers to the latest job. Use different ids for jobs that must run at the same time."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "An entry that declares onSuccess runs twice: when the job is registered, and again as part of the list. Declare entries with EventTriggers.inline()."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "Jobs are kept in memory by the client. They do not survive the app, and a finished job is forgotten."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "By default a job is not tied to the screen: it keeps running after the user left, and a countdown or loop inside it keeps firing its events. Set tieToScreenLifecycle = true for work that must end with the screen, or cancel it with CancelEvents before navigating."
        ),
    ),
    related = listOf(
        eventRelation("CancelEvents", "Stop a job by its id"),
        eventRelation("RunEvents", "The same list, run to the end"),
        eventRelation("SendNetworkRequest", "A step that is worth cancelling"),
    ),
)

private fun runCancellableGuides() = listOf(
    ShowroomPropertyGuide(
        name = "cancellableEventId",
        signature = "String · required · the name of the job",
        description = "The key the job is registered under. CancelEvents with the same string stops it.",
        points = listOf(
            "The id is global to the client, not to the screen: pick one that nobody else uses.",
            "When the job ends, by finishing or by being cancelled, the id is free again.",
            "Starting a job under an id that is still running cancels that job first.",
        ),
        demo = {
            SimpleText(id = "rci_s1", text = "Step 1: waiting", typography = typographyBodyMedium(), style = editFull)
            SimpleText(id = "rci_s2", text = "Step 2: waiting", typography = typographyBodyMedium(), style = editFull)
            editResult("rci")
            editButtons { jobButtons("rci") }
        },
        code = """
            RunCancellableEvents(
                trigger = EventTriggers.onClick(),
                cancellableEventId = "sync",
                events = {
                    SendNetworkRequest(trigger = EventTriggers.inline(), url = "https://example.com/a", method = HttpMethod.GET)
                }
            )

            CancelEvents(trigger = EventTriggers.onClick(), cancellableEventId = "sync")
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "tieToScreenLifecycle",
        signature = "Boolean · default false",
        description = "false: the job is independent of the screen that started it and keeps running after the user left, until it ends or a CancelEvents stops it. true: the job belongs to that screen and is cancelled, and forgotten by the client, when the screen is removed from the back stack. Each counter counts down from 120, one per second, into the app's data. Start both on screen A, cover A with B and read them: both keep going, because A is only covered. Replace A with B and read again: the tied counter stopped where it was when A left, and the independent one keeps going down.",
        points = listOf(
            "Removed from the back stack means popped or replaced. A screen that is only covered by another one keeps its tied jobs running, because it can be shown again.",
            "It cancels the whole job, including a StartCountdownTimer or StartTimeLoop inside it, so the onTimeFinish of a tied countdown never fires after the screen is gone.",
            "A job started with true is still stopped by a CancelEvents with its id, and starting the same id again replaces the previous job together with its setting.",
            "It is the screen that started the job that owns it, not the one that is on top when it ends.",
        ),
        demo = {
            screenFrame("rcn", startEntryId = "rcn_a", height = 380) {
                screenEntry("rcn_a", screenId = "rcn_a", initialTiles = {
                    screenPanel("rcn_a", "Screen A", "Nothing started") {
                        editButtons {
                            editButton("Start tied") {
                                RunCancellableEvents(
                                    trigger = EventTriggers.onClick(),
                                    cancellableEventId = "rcn_tied_job",
                                    tieToScreenLifecycle = true,
                                    events = { lifecycleCounter("rcn_tied") }
                                )
                                setText(EventTriggers.onClick(), "rcn_a_result", "Tied counter started at 120")
                            }
                            editButton("Start independent") {
                                RunCancellableEvents(
                                    trigger = EventTriggers.onClick(),
                                    cancellableEventId = "rcn_free_job",
                                    events = { lifecycleCounter("rcn_free") }
                                )
                                setText(EventTriggers.onClick(), "rcn_a_result", "Independent counter started at 120")
                            }
                            gdReadButton("rcn_a", "Tied counter", applicationPlainData(), gdSingle("rcn_tied"))
                            gdReadButton("rcn_a", "Independent counter", applicationPlainData(), gdSingle("rcn_free"))
                            editButton("Cover A with B", tonal = false) {
                                Navigate(trigger = EventTriggers.onClick(), navigatorId = "rcn_nav", destination = "rcn_b")
                            }
                            editButton("Replace A with B", tonal = false) {
                                Navigate(
                                    trigger = EventTriggers.onClick(),
                                    navigatorId = "rcn_nav",
                                    destination = "rcn_b",
                                    popUpTo = poppingUpTo("rcn_a", inclusive = true)
                                )
                            }
                        }
                    }
                })
                screenEntry("rcn_b", screenId = "rcn_b", initialTiles = {
                    screenPanel("rcn_b", "Screen B", "Read the counters") {
                        editButtons {
                            gdReadButton("rcn_b", "Tied counter", applicationPlainData(), gdSingle("rcn_tied"))
                            gdReadButton("rcn_b", "Independent counter", applicationPlainData(), gdSingle("rcn_free"))
                            editButton("Back", tonal = false) {
                                NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "rcn_nav")
                            }
                            editButton("Stop both and start over", tonal = false) {
                                CancelEvents(trigger = EventTriggers.onClick(), cancellableEventId = "rcn_tied_job")
                                CancelEvents(trigger = EventTriggers.onClick(), cancellableEventId = "rcn_free_job")
                                Navigate(
                                    trigger = EventTriggers.onClick(),
                                    navigatorId = "rcn_nav",
                                    destination = "rcn_a",
                                    popUpTo = poppingUpTo("rcn_b", inclusive = true)
                                )
                            }
                        }
                    }
                })
            }
        },
        code = """
            RunCancellableEvents(
                trigger = EventTriggers.onClick(),
                cancellableEventId = "poll",
                tieToScreenLifecycle = true,
                events = {
                    StartTimeLoop(
                        trigger = EventTriggers.inline(),
                        timeData = seconds(delay = 5),
                        events = {
                            CheckIfHasInternetConnection(trigger = EventTriggers.onTimeLoop())
                        }
                    )
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "events",
        signature = "block · the steps, run in order inside the job",
        description = "The entries run one after the other, like in RunEvents, each receiving the incomingData that reached the event. A step that waits, such as a network request, delays the ones after it.",
        points = listOf(
            "The trigger of an entry is not checked.",
            "The event does not wait for the entries: it returns as soon as the job is registered.",
        ),
        demo = {
            SimpleText(id = "rce_s1", text = "Step 1: waiting", typography = typographyBodyMedium(), style = editFull)
            SimpleText(id = "rce_s2", text = "Step 2: waiting", typography = typographyBodyMedium(), style = editFull)
            editResult("rce")
            editButtons {
                editButton("Run and wait for the end") {
                    markSteps("rce", "running")
                    RunCancellableEvents(
                        trigger = EventTriggers.onClick(),
                        cancellableEventId = "rce_job",
                        events = { jobSteps("rce") }
                    )
                    setText(EventTriggers.onClick(), "rce_result", "Returned at once. The steps finish by themselves in about three seconds")
                }
                editButton("Forward incoming data", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("who" to "Ana"), singleAccessMode("who")) },
                        events = {
                            RunCancellableEvents(
                                trigger = EventTriggers.onSuccess(),
                                cancellableEventId = "rce_job",
                                events = { setTextFromIncoming(EventTriggers.inline(), "rce_s1", "Step 1 received <||>") }
                            )
                        }
                    )
                }
                editButton("Reset", tonal = false) {
                    markSteps("rce", "waiting")
                    setText(EventTriggers.onClick(), "rce_result", "Nothing sent yet")
                }
            }
        },
        code = """
            RunCancellableEvents(
                trigger = EventTriggers.onClick(),
                cancellableEventId = "sync",
                events = {
                    SendNetworkRequest(trigger = EventTriggers.inline(), url = "https://example.com/a", method = HttpMethod.GET)
                    SendNetworkRequest(trigger = EventTriggers.inline(), url = "https://example.com/b", method = HttpMethod.GET)
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess and onFailure",
        signature = "onSuccess when registered, not when finished",
        description = "onSuccess fires as soon as the job is registered, not when the steps end. onFailure fires when there is nothing to run, which the DSL does not produce.",
        points = listOf(
            "To react when the steps end, make the last step do it.",
            "An entry that declares onSuccess is run again at registration time, without incomingData. This is the trap from the warning above.",
        ),
        demo = {
            SimpleText(id = "rcg_s1", text = "Step 1: waiting", typography = typographyBodyMedium(), style = editFull)
            SimpleText(id = "rcg_s2", text = "Step 2: waiting", typography = typographyBodyMedium(), style = editFull)
            editResult("rcg")
            editButtons {
                editButton("Entry that declares onSuccess") {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("who" to "Ana"), singleAccessMode("who")) },
                        events = {
                            RunCancellableEvents(
                                trigger = EventTriggers.onSuccess(),
                                cancellableEventId = "rcg_job",
                                events = {
                                    jobSteps("rcg")
                                    UpdateData(
                                        trigger = EventTriggers.onSuccess(),
                                        updates = { update(screenPlainData(), explicitIncomingUpdateData("oe_probe")) }
                                    )
                                }
                            )
                        }
                    )
                }
                gdReadButton("rcg", "Read what it stored", screenPlainData(), fullAccessMode())
                stepsReset("rcg", 2)
            }
        },
        code = """
            RunCancellableEvents(
                trigger = EventTriggers.onClick(),
                cancellableEventId = "sync",
                events = {
                    SendNetworkRequest(trigger = EventTriggers.inline(), url = "https://example.com/a", method = HttpMethod.GET)
                    UpdateTiles(trigger = EventTriggers.inline(), updates = { update("status", inlineTileUpdateData("text" to "Done")) })
                }
            )
        """.trimIndent()
    ),
)

private fun restartJobUseCase() = ShowroomUseCase(
    title = "Restart a job without overlap",
    scenario = "Pressing Start again must not leave the old run behind. Starting a job under the id cancels the one still running, so the button only has to start again, and the steps restart from the first one every time.",
    code = """
        Button(
            text = "Start",
            events = {
                RunCancellableEvents(
                    trigger = EventTriggers.onClick(),
                    cancellableEventId = "sync",
                    events = {
                        SendNetworkRequest(trigger = EventTriggers.inline(), url = "https://example.com/a", method = HttpMethod.GET)
                    }
                )
            }
        )
    """,
    demo = {
        SimpleText(id = "rcu_s1", text = "Step 1: waiting", typography = typographyBodyMedium(), style = editFull)
        SimpleText(id = "rcu_s2", text = "Step 2: waiting", typography = typographyBodyMedium(), style = editFull)
        editResult("rcu")
        editButtons {
            editButton("Start or restart") {
                markSteps("rcu", "running")
                RunCancellableEvents(
                    trigger = EventTriggers.onClick(),
                    cancellableEventId = "rcu_job",
                    events = { jobSteps("rcu") }
                )
                setText(EventTriggers.onClick(), "rcu_result", "Started a fresh run")
            }
            editButton("Cancel the job", tonal = false) {
                CancelEvents(
                    trigger = EventTriggers.onClick(),
                    cancellableEventId = "rcu_job",
                    events = {
                        setText(EventTriggers.onSuccess(), "rcu_result", "Cancel: onSuccess, the latest run was stopped")
                        setTextFromIncoming(EventTriggers.onFailure(), "rcu_result", "Cancel: onFailure <||>")
                    }
                )
            }
            editButton("Reset", tonal = false) {
                CancelEvents(trigger = EventTriggers.onClick(), cancellableEventId = "rcu_job")
                markSteps("rcu", "waiting")
                setText(EventTriggers.onClick(), "rcu_result", "Nothing sent yet")
            }
        }
    }
)

private fun cancelEventsEditorial() = ShowroomEditorial(
    summary = "Stops a background job started by RunCancellableEvents.",
    overview = "CancelEvents looks up the job registered under cancellableEventId and cancels it. The job stops at its next waiting point, such as a network response, and the steps that had not started never do.\n\n" +
        "It reports whether there was something to cancel. A job that already ended, or that never ran, is not an error in the framework's eyes but it does fire onFailure, with an exception that says so.",
    use = listOf(
        "The user leaves a screen or taps Cancel while a multi-step job is running.",
        "A new request replaces an old one: cancel the old job before starting the new.",
    ),
    avoid = listOf(
        "You want to undo what the steps already did: cancelling only stops what has not happened yet.",
    ),
    mainDemo = {
        SimpleText(id = "cem_s1", text = "Step 1: waiting", typography = typographyBodyMedium(), style = editFull)
        SimpleText(id = "cem_s2", text = "Step 2: waiting", typography = typographyBodyMedium(), style = editFull)
        editResult("cem")
        editButtons { jobButtons("cem") }
    },
    replacesVariations = true,
    propertyGuide = cancelGuides(),
    useCases = listOf(restartJobUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onFailure carries a NoSuchElementException saying that no running events are registered under the id, and the error is logged."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "Calling CancelEvents before every RunCancellableEvents is a safe way to restart a job: when nothing runs, the failure has no consequences."
        ),
    ),
    related = listOf(
        eventRelation("RunCancellableEvents", "Start the job that this stops"),
        eventRelation("RunEvents", "A list that cannot be stopped"),
    ),
)

private fun cancelGuides() = listOf(
    ShowroomPropertyGuide(
        name = "cancellableEventId",
        signature = "String · required · the job to stop",
        description = "Must match the id given to RunCancellableEvents, character for character.",
        points = listOf(
            "A job that is running is cancelled and onSuccess fires.",
            "An id nobody registered, a job that already finished, and a job that was already cancelled all fire onFailure.",
        ),
        demo = {
            SimpleText(id = "cei_s1", text = "Step 1: waiting", typography = typographyBodyMedium(), style = editFull)
            SimpleText(id = "cei_s2", text = "Step 2: waiting", typography = typographyBodyMedium(), style = editFull)
            editResult("cei")
            editButtons {
                jobButtons("cei")
                editButton("Cancel another id", tonal = false) {
                    CancelEvents(
                        trigger = EventTriggers.onClick(),
                        cancellableEventId = "cei_other",
                        events = {
                            setText(EventTriggers.onSuccess(), "cei_result", "Other id: onSuccess")
                            setTextFromIncoming(EventTriggers.onFailure(), "cei_result", "Other id: onFailure <||>")
                        }
                    )
                }
            }
        },
        code = """
            CancelEvents(
                trigger = EventTriggers.onClick(),
                cancellableEventId = "sync",
                events = {
                    UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", inlineTileUpdateData("text" to "Stopped")) })
                    DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Nothing was running")
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess and onFailure",
        signature = "Two triggers",
        description = "onSuccess fires, with no data, when a running job was found and cancelled. onFailure fires with the NoSuchElementException when nothing is registered under the id.",
        demo = {
            SimpleText(id = "ceg_s1", text = "Step 1: waiting", typography = typographyBodyMedium(), style = editFull)
            SimpleText(id = "ceg_s2", text = "Step 2: waiting", typography = typographyBodyMedium(), style = editFull)
            editResult("ceg")
            editButtons {
                jobButtons("ceg")
                editButton("Cancel twice", tonal = false) {
                    CancelEvents(
                        trigger = EventTriggers.onClick(),
                        cancellableEventId = "ceg_job",
                        events = {
                            CancelEvents(
                                trigger = EventTriggers.onSuccess(),
                                cancellableEventId = "ceg_job",
                                events = {
                                    setText(EventTriggers.onSuccess(), "ceg_result", "Twice: second cancel onSuccess")
                                    setTextFromIncoming(EventTriggers.onFailure(), "ceg_result", "Twice: second cancel onFailure <||>")
                                }
                            )
                        }
                    )
                }
            }
        },
        code = """
            CancelEvents(
                trigger = EventTriggers.onClick(),
                cancellableEventId = "sync",
                events = { DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Nothing was running") }
            )
        """.trimIndent()
    ),
)

private fun TileSchemaBuilderScope.targetButton(
    text: String,
    eventId: String,
    resultId: String,
    result: String,
    extra: EventSchemaBuilderScope.() -> Unit = {}
) {
    Button(
        text = text,
        buttonType = filledTonalButton(),
        events = {
            UpdateTiles(
                id = eventId,
                trigger = EventTriggers.onClick(),
                updates = { update(resultId, inlineTileUpdateData("text" to result)) },
                events = extra
            )
        }
    )
}

private fun triggerEventEditorial() = ShowroomEditorial(
    summary = "Runs an event that is declared somewhere else on the screen, by its id.",
    overview = "Every event can carry an id. TriggerEvent takes that id, finds the event anywhere on the screen, and runs it right now, with the incomingData it received, whatever trigger it was declared with. Its own child events run too.\n\n" +
        "It is how one handler is written once and used from several places, or how an event declared on one tile is started from another.",
    use = listOf(
        "Two buttons have to do the same thing: declare it once and point both at it.",
        "A retry button has to run again what a load button did.",
        "An event deep inside a chain has to be started from outside it.",
    ),
    avoid = listOf(
        "The target is a one-off: write it where it is used.",
        "You need to change the target first: UpdateEvents rewrites it, then TriggerEvent runs the new version.",
    ),
    mainDemo = {
        editResult("tem")
        editButtons {
            targetButton("Target, click it", "tem_target", "tem_result", "The target ran from its own click")
            editButton("Trigger the target") {
                TriggerEvent(
                    trigger = EventTriggers.onClick(),
                    eventId = "tem_target",
                    events = editOutcome("tem", success = "The target ran from TriggerEvent, onSuccess fired", failure = "onFailure")
                )
            }
        }
    },
    replacesVariations = true,
    propertyGuide = triggerEventGuides(),
    useCases = listOf(retryUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires after the target ran, which includes the target's own children, and carries no data. onFailure fires, with no data and an error in the log, only when no event has that id. A target that fails reports it through its own onFailure; whatever it throws is caught and logged by the event manager, and TriggerEvent still fires onSuccess."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "The id must be unique on the screen. When two events share an id, the first one found is the one that runs."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The search covers the whole screen, events nested inside other events included, and then the screens it was opened from."
        ),
    ),
    related = listOf(
        eventRelation("UpdateEvents", "Rewrite the target before triggering it"),
        eventRelation("RunEvents", "Run events declared right here"),
    ),
)

private fun triggerEventGuides() = listOf(
    ShowroomPropertyGuide(
        name = "eventId",
        signature = "String · required · the id of the target event",
        description = "Looked up on the screen when TriggerEvent runs, not when the screen is built.",
        points = listOf(
            "The target is found wherever it is: on a tile, nested in another event's children.",
            "The target's own trigger is ignored. It runs even if its trigger is onClick and nothing was clicked.",
            "An id that does not exist fires onFailure.",
        ),
        demo = {
            editResult("tei")
            editButtons {
                targetButton(
                    "Parent, click it", "tei_parent", "tei_result", "The parent ran from its own click",
                    extra = {
                        UpdateTiles(
                            id = "tei_child",
                            trigger = EventTriggers.onSuccess(),
                            updates = { update("tei_result", inlineTileUpdateData("text" to "The nested child ran after its parent")) }
                        )
                    }
                )
                editButton("Trigger the parent") {
                    TriggerEvent(trigger = EventTriggers.onClick(), eventId = "tei_parent", events = editOutcome("tei", success = "Parent triggered: onSuccess", failure = "Parent triggered: onFailure"))
                }
                editButton("Trigger the nested child", tonal = false) {
                    TriggerEvent(trigger = EventTriggers.onClick(), eventId = "tei_child", events = editOutcome("tei", success = "Nested child triggered: onSuccess", failure = "onFailure"))
                }
                editButton("An id that does not exist", tonal = false) {
                    TriggerEvent(trigger = EventTriggers.onClick(), eventId = "tei_ghost", events = editOutcome("tei", success = "onSuccess", failure = "Ghost id: onFailure, nothing was found"))
                }
            }
        },
        code = """
            Button(
                text = "Save",
                events = {
                    UpdateTiles(id = "save", trigger = EventTriggers.onClick(), updates = { update("status", inlineTileUpdateData("text" to "Saved")) })
                }
            )
            Button(
                text = "Save from here too",
                events = { TriggerEvent(trigger = EventTriggers.onClick(), eventId = "save") }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "incomingData",
        signature = "Forwarded unchanged to the target",
        description = "The target receives the incomingData of TriggerEvent, as if it had been fired by the previous event of the chain.",
        demo = {
            editResult("tev")
            editButtons {
                Button(
                    text = "Echo target",
                    buttonType = filledTonalButton(),
                    events = {
                        UpdateTiles(
                            id = "tev_target",
                            trigger = EventTriggers.onClick(),
                            updates = { update("tev_result", mappedIncomingTileUpdateData("text" to "The target received <||>")) }
                        )
                    }
                )
                editButton("Trigger with incoming data") {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("who" to "Ana"), singleAccessMode("who")) },
                        events = { TriggerEvent(trigger = EventTriggers.onSuccess(), eventId = "tev_target") }
                    )
                }
                editButton("Trigger without incoming data", tonal = false) {
                    TriggerEvent(trigger = EventTriggers.onClick(), eventId = "tev_target", events = editOutcome("tev", success = "Triggered with no data: the target had nothing to show"))
                }
            }
        },
        code = """
            GetData(
                trigger = EventTriggers.onClick(),
                readings = { reading(screenPlainData(), singleAccessMode("who")) },
                events = { TriggerEvent(trigger = EventTriggers.onSuccess(), eventId = "echo") }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess and onFailure",
        signature = "Two triggers",
        description = "onSuccess fires after the target and all of its own children ran. onFailure fires when the id is unknown, with no data, or when running the target throws, with the exception.",
        demo = {
            editResult("teg")
            editButtons {
                targetButton("Slow target, click it", "teg_target", "teg_result", "The target ran")
                editButton("Trigger it") {
                    TriggerEvent(trigger = EventTriggers.onClick(), eventId = "teg_target", events = editOutcome("teg", success = "onSuccess after the target", failure = "onFailure"))
                }
                editButton("Unknown id", tonal = false) {
                    TriggerEvent(trigger = EventTriggers.onClick(), eventId = "teg_ghost", events = editOutcome("teg", success = "onSuccess", failure = "onFailure, no data"))
                }
            }
        },
        code = """
            TriggerEvent(
                trigger = EventTriggers.onClick(),
                eventId = "save",
                events = {
                    DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Done")
                    DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "No such event")
                }
            )
        """.trimIndent()
    ),
)

private fun retryUseCase() = ShowroomUseCase(
    title = "A retry button that runs the load again",
    scenario = "The load is declared once, on a Load button, with an id. When it fails the user taps Retry, and Retry does not repeat the request: it triggers the same event, which keeps one definition of the URL and of the handlers.",
    code = """
        Button(
            text = "Load",
            events = {
                SendNetworkRequest(
                    id = "load",
                    trigger = EventTriggers.onClick(),
                    url = "https://example.com/items",
                    method = HttpMethod.GET,
                    events = { UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("status", inlineTileUpdateData("text" to "Failed")) }) }
                )
            }
        )
        Button(
            text = "Retry",
            events = { TriggerEvent(trigger = EventTriggers.onClick(), eventId = "load") }
        )
    """,
    demo = {
        editResult("teu", "Not loaded")
        editButtons {
            Button(
                text = "Load",
                buttonType = filledTonalButton(),
                events = {
                    SendNetworkRequest(
                        id = "teu_load",
                        trigger = EventTriggers.onClick(),
                        url = BuildConfig.BASE_URL + "/lazy-tiles/counter?fail=true",
                        method = HttpMethod.GET,
                        events = {
                            setText(EventTriggers.onStart(), "teu_result", "Loading")
                            setText(EventTriggers.onFailure(), "teu_result", "Failed, tap Retry")
                        }
                    )
                }
            )
            editButton("Retry", tonal = false) {
                TriggerEvent(trigger = EventTriggers.onClick(), eventId = "teu_load")
            }
        }
    }
)

private fun TileSchemaBuilderScope.snackTarget(prefix: String) {
    Button(
        text = "Show the message",
        buttonType = filledTonalButton(),
        events = {
            DisplaySnackbar(
                id = "${prefix}_snack",
                trigger = EventTriggers.onClick(),
                message = "Original message"
            )
        }
    )
}

private fun updateEventsEditorial() = ShowroomEditorial(
    summary = "Changes the parameters of an event that is already on the screen, before it runs.",
    overview = "UpdateEvents is UpdateTiles for events. Each update names an event by id and gives a map of fields to overwrite. The event is rebuilt with those fields and every later run uses the new version.\n\n" +
        "It is the way to make a fixed event behave differently depending on state: another message, another URL, another target.",
    use = listOf(
        "An event's text or target depends on something that changed after the screen was built.",
        "Two states of the same screen need the same event with different parameters.",
    ),
    avoid = listOf(
        "You can write the event with the final value from the start: declare it that way.",
        "You need to change a tile: UpdateTiles.",
    ),
    mainDemo = {
        editResult("uem")
        editButtons {
            snackTarget("uem")
            editButton("Change the message") {
                UpdateEvents(
                    trigger = EventTriggers.onClick(),
                    updates = { update("uem_snack", mapOf("message" to "A new message")) },
                    events = editOutcome("uem", success = "Changed, now tap Show the message", failure = "onFailure")
                )
            }
            editButton("Restore", tonal = false) {
                UpdateEvents(
                    trigger = EventTriggers.onClick(),
                    updates = { update("uem_snack", mapOf("message" to "Original message")) },
                    events = editOutcome("uem", success = "Restored", failure = "onFailure")
                )
            }
        }
    },
    replacesVariations = true,
    propertyGuide = updateEventsGuides(),
    useCases = listOf(stateMessageUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires when every update was applied. onFailure fires once at the end, with no data, when at least one failed: the id does not exist, or the merged event cannot be decoded."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Keys are the names the event has on the wire, the same ones as in its JSON, not Kotlin parameter names. A key the event does not have is not an error."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The merge is shallow: a key replaces the whole field, so to change one entry of a map or a list you must send the complete new value."
        ),
    ),
    related = listOf(
        eventRelation("TriggerEvent", "Run the event after changing it"),
        eventRelation("UpdateTiles", "The same idea, for tiles"),
    ),
)

private fun updateEventsGuides() = listOf(
    ShowroomPropertyGuide(
        name = "updates",
        signature = "block, one update(eventId, data) per entry · required",
        description = "The list of patches. Each one targets an event by id. They are all attempted, and a failing one does not stop the others.",
        points = listOf(
            "The change stays: every later run of that event uses the new fields, until another update changes them.",
            "A block with no updates succeeds and changes nothing.",
        ),
        demo = {
            editResult("uep")
            editButtons {
                snackTarget("uep")
                editButton("Update one") {
                    UpdateEvents(
                        trigger = EventTriggers.onClick(),
                        updates = { update("uep_snack", mapOf("message" to "First change")) },
                        events = editOutcome("uep", success = "Updated one event")
                    )
                }
                editButton("Update the same id twice", tonal = false) {
                    UpdateEvents(
                        trigger = EventTriggers.onClick(),
                        updates = {
                            update("uep_snack", mapOf("message" to "Twice, first"))
                            update("uep_snack", mapOf("message" to "Twice, second"))
                        },
                        events = editOutcome("uep", success = "Updated twice, the last one wins")
                    )
                }
                editButton("One unknown id and one valid", tonal = false) {
                    UpdateEvents(
                        trigger = EventTriggers.onClick(),
                        updates = {
                            update("uep_ghost", mapOf("message" to "Nobody"))
                            update("uep_snack", mapOf("message" to "The valid one still applied"))
                        },
                        events = editOutcome("uep", success = "onSuccess", failure = "onFailure, and the valid update still applied")
                    )
                }
                editButton("No updates", tonal = false) {
                    UpdateEvents(trigger = EventTriggers.onClick(), updates = { }, events = editOutcome("uep", success = "No updates: onSuccess"))
                }
                editButton("Restore", tonal = false) {
                    UpdateEvents(
                        trigger = EventTriggers.onClick(),
                        updates = { update("uep_snack", mapOf("message" to "Original message")) },
                        events = editOutcome("uep", success = "Restored")
                    )
                }
            }
        },
        code = """
            UpdateEvents(
                trigger = EventTriggers.onClick(),
                updates = {
                    update("welcome", mapOf("message" to "Welcome back"))
                    update("retry", mapOf("message" to "Try again"))
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "update: eventId and data",
        signature = "update(eventId: String, data: Map<String, Any?>)",
        description = "eventId names the target. data is merged into the target as it is now: each key overwrites the field of the same name, and the other fields stay.",
        points = listOf(
            "A value of the wrong type for the field makes the merged event impossible to decode. The update fails and the event is left as it was.",
            "A key the event does not have is ignored.",
        ),
        demo = {
            editResult("ued")
            editButtons {
                snackTarget("ued")
                editButton("Two fields") {
                    UpdateEvents(
                        trigger = EventTriggers.onClick(),
                        updates = { update("ued_snack", mapOf("message" to "Two fields changed", "duration" to "Long")) },
                        events = editOutcome("ued", success = "Changed message and duration")
                    )
                }
                editButton("A key the event does not have", tonal = false) {
                    UpdateEvents(
                        trigger = EventTriggers.onClick(),
                        updates = { update("ued_snack", mapOf("nothing" to "x")) },
                        events = editOutcome("ued", success = "Unknown key: onSuccess", failure = "Unknown key: onFailure")
                    )
                }
                editButton("A value of the wrong type", tonal = false) {
                    UpdateEvents(
                        trigger = EventTriggers.onClick(),
                        updates = { update("ued_snack", mapOf("message" to listOf(1, 2))) },
                        events = editOutcome("ued", success = "Wrong type: onSuccess", failure = "Wrong type: onFailure, the event is unchanged")
                    )
                }
                editButton("Restore", tonal = false) {
                    UpdateEvents(
                        trigger = EventTriggers.onClick(),
                        updates = { update("ued_snack", mapOf("message" to "Original message", "duration" to "Short")) },
                        events = editOutcome("ued", success = "Restored")
                    )
                }
            }
        },
        code = """
            UpdateEvents(
                trigger = EventTriggers.onClick(),
                updates = { update("toast", mapOf("message" to "Saved", "duration" to "Long")) }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess and onFailure",
        signature = "Two triggers, no data",
        description = "onSuccess fires when every update applied. onFailure fires once, at the end, when at least one did not.",
        demo = {
            editResult("ueg")
            editButtons {
                snackTarget("ueg")
                editButton("All good") {
                    UpdateEvents(
                        trigger = EventTriggers.onClick(),
                        updates = { update("ueg_snack", mapOf("message" to "All good")) },
                        events = editOutcome("ueg", success = "onSuccess", failure = "onFailure")
                    )
                }
                editButton("Unknown id", tonal = false) {
                    UpdateEvents(
                        trigger = EventTriggers.onClick(),
                        updates = { update("ueg_ghost", mapOf("message" to "x")) },
                        events = editOutcome("ueg", success = "onSuccess", failure = "onFailure, no event has that id")
                    )
                }
            }
        },
        code = """
            UpdateEvents(
                trigger = EventTriggers.onClick(),
                updates = { update("toast", mapOf("message" to "Saved")) },
                events = { DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Could not change it") }
            )
        """.trimIndent()
    ),
)

private fun stateMessageUseCase() = ShowroomUseCase(
    title = "Change a message when the state changes",
    scenario = "A Show message button always shows the same event. When the user switches to the long form, UpdateEvents rewrites that event once, and every later press shows the new text for longer. The button itself was never touched.",
    code = """
        Button(
            text = "Show the message",
            events = {
                DisplaySnackbar(id = "notice", trigger = EventTriggers.onClick(), message = "Short notice")
            }
        )

        UpdateEvents(
            trigger = EventTriggers.onClick(),
            updates = { update("notice", mapOf("message" to "A longer notice with more detail", "duration" to "Long")) }
        )
    """,
    demo = {
        editResult("ueu")
        editButtons {
            Button(
                text = "Show the message",
                buttonType = filledTonalButton(),
                events = {
                    DisplaySnackbar(id = "ueu_notice", trigger = EventTriggers.onClick(), message = "Short notice")
                }
            )
            editButton("Switch to the long form") {
                UpdateEvents(
                    trigger = EventTriggers.onClick(),
                    updates = { update("ueu_notice", mapOf("message" to "A longer notice with more detail", "duration" to "Long")) },
                    events = editOutcome("ueu", success = "Long form on")
                )
            }
            editButton("Switch back", tonal = false) {
                UpdateEvents(
                    trigger = EventTriggers.onClick(),
                    updates = { update("ueu_notice", mapOf("message" to "Short notice", "duration" to "Short")) },
                    events = editOutcome("ueu", success = "Short form on")
                )
            }
        }
    }
)

private fun EventSchemaBuilderScope.lifecycleCounter(key: String) {
    StartCountdownTimer(
        trigger = EventTriggers.inline(),
        timerData = seconds(initial = 120, step = 1),
        events = {
            UpdateData(
                trigger = EventTriggers.onTimeTick(),
                updates = { update(applicationPlainData(), explicitIncomingUpdateData(key)) }
            )
        }
    )
}
