package dev.catbit.mosaic.sample.server.endpoints.screen.screens.mechanisms

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocEntry
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocExample
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.setText
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.setTextFromIncoming
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.table
import dev.catbit.mosaic.server.builder.data.inlineData
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.data.tile
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.CheckForReceivedData
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.data.SendData
import dev.catbit.mosaic.server.builder.event.builders.event.CancelEvents
import dev.catbit.mosaic.server.builder.event.builders.event.RunCancellableEvents
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.seconds
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.inputs.Checkbox
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.inputs.RadioButton
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter

internal fun eventsMechanismEntries() = listOf(
    triggerMatchingEntry(),
    runningScopeEntry(),
    incomingDataEntry(),
    localAndRemoteEntry(),
    groupEventEntry(),
    cancellableEntry(),
    screenStateEntry(),
)

private fun triggerMatchingEntry() = DocEntry(
    title = "Trigger matching and event chaining",
    text = "Every event has a trigger and a list of child events. When an event finishes it fires a trigger, and only the children whose trigger equals it run.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "There is no listener registry. When a runner calls onTrigger, the framework takes the events nested under the running event and keeps the ones whose trigger is equal to the fired one. Equality is data class equality, so a parameterized trigger also compares its parameter.",
                "That is why an UpdateData nested in a SendNetworkRequest with onSuccess runs only when the request succeeds. A tile does the same with its own events when the user taps it.",
            ),
        ),
        DocPageSection(
            title = "The rules, read from the code",
            table = table(
                "Rule" to 3, "What happens" to 7,
                rows = listOf(
                    listOf("Matching", "children.filter { it.trigger == firedTrigger }, evaluated each time a trigger fires."),
                    listOf("Order", "Matching children run in the order they were declared, one after the other. Each one finishes, together with its own matching children, before the next starts."),
                    listOf("No match", "Nothing happens and nothing is reported. A trigger that does not exist for that event still compiles and serializes, and the child never runs."),
                    listOf("An error in a runner", "The runner's exception is caught by EventManager.runEvent and logged. No trigger fires, so no child runs, not even an onFailure."),
                    listOf("Events that do not wait", "Events that launch their own coroutine, such as StartTimeLoop, StartCountdownTimer and RunCancellableEvents, return at once. The chain continues while they keep running."),
                    listOf("Screen-level triggers", "A trigger such as onDisplay or onScreenStart is not fired by an event. EventManager looks up every event of the screen declared with it and runs them."),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: which children run",
            demoCaption = "The same GetData has two onSuccess children, one onFailure child and one child waiting for onDisplay. Each button fires a different trigger.",
            demo = {
                line("mt_first", "First onSuccess or onFailure child: nothing yet")
                line("mt_second", "Second onSuccess child: nothing yet")
                line("mt_display", "Child waiting for onDisplay: has not run")
                buttons {
                    listOf("Read a key that exists" to "k", "Read a key that does not exist" to "missing").forEach { (label, key) ->
                        labButton(label) {
                            GetData(
                                trigger = EventTriggers.onClick(),
                                readings = { reading(dataSource = inlineData("k" to 1), accessMode = singleAccessMode(key)) },
                                events = {
                                    setText(EventTriggers.onSuccess(), "mt_first", "First child: onSuccess fired")
                                    setText(EventTriggers.onSuccess(), "mt_second", "Second child: also ran")
                                    setText(EventTriggers.onFailure(), "mt_first", "First child: onFailure fired")
                                    setText(EventTriggers.onFailure(), "mt_second", "Second onSuccess child: did not run")
                                    setText(EventTriggers.onDisplay(), "mt_display", "Child waiting for onDisplay: ran")
                                }
                            )
                        }
                    }
                    labButton("Reset", tonal = false) {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("mt_first", inlineTileUpdateData("text" to "First onSuccess or onFailure child: nothing yet"))
                                update("mt_second", inlineTileUpdateData("text" to "Second onSuccess child: nothing yet"))
                                update("mt_display", inlineTileUpdateData("text" to "Child waiting for onDisplay: has not run"))
                            }
                        )
                    }
                }
            },
            callouts = listOf(
                ShowroomCalloutKind.INFO to "The onDisplay child never runs in either button. A GetData does not fire onDisplay, and the framework does not run an event of another trigger as a substitute.",
            ),
            examples = listOf(
                DocExample(
                    title = "A request with both outcomes",
                    intro = "The two children belong to the same event and are told apart only by the trigger.",
                    code = """
                        SendNetworkRequest(
                            trigger = EventTriggers.onClick(),
                            url = "https://api.example.com/save",
                            events = {
                                DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Saved")
                                DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Could not save")
                            }
                        )
                    """.trimIndent()
                ),
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("TriggerEvent", ShowroomKind.EVENT, "Fires a trigger by hand."),
        ShowroomRelation("RunEvents", ShowroomKind.EVENT, "Runs a list of events inline."),
    ),
)

private fun runningScopeEntry() = DocEntry(
    title = "EventRunningScope",
    text = "The receiver every EventRunner runs in. One fresh instance is built for each execution of an event.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "A custom runner reaches everything it needs through this scope: the data it received, the tile tree, the screen data and the Koin container. The same scope is what every built-in runner uses, so a custom event can do anything a built-in one does.",
            ),
        ),
        DocPageSection(
            title = "What the scope gives",
            table = table(
                "Member" to 4, "What it is" to 6,
                rows = listOf(
                    listOf("incomingData", "The value the previous event passed with onTrigger, or null."),
                    listOf("onTrigger(trigger, data)", "Runs the children of this event that match the trigger, handing them data as their incomingData."),
                    listOf("runEventInline(event, data) and runEventsInline(events, data)", "Runs an event, or a list in order, right now, without matching a trigger."),
                    listOf("broadcastData(data)", "Sends a ScreenTilesBroadcastData to the tiles of the screen."),
                    listOf("tilesEditor, tilesEventDispatcher, tilesOverlaysEditor, tilesValueProducer", "Edit tiles, dispatch tile events, manage overlays and read tile values."),
                    listOf("screenDataHolder and screenBehaviorsHolder", "The data and behaviors of this screen. There is no Koin lookup for them."),
                    listOf("screenId and triggerOwner", "The screen the event runs on and the schema being run."),
                    listOf("get, getOrNull and getAll", "Resolve a class from the Koin scope. get throws when it is missing, getOrNull returns null."),
                    listOf("asMapAny() and asMapString()", "Cast incomingData to a Map. asMapString keeps only the entries whose value is a String."),
                    listOf("log and logError", "Write through MosaicLogger. logError prefixes the message with the tag and the stack trace."),
                ),
            ),
        ),
        DocPageSection(
            title = "In practice",
            examples = listOf(
                DocExample(
                    title = "A custom runner",
                    intro = "It reads incomingData, uses two holders and reports through a trigger. A failure is reported by the runner, because an uncaught exception would only be logged.",
                    code = """
                        object RememberDraftEventRunner : EventRunner<RememberDraftEventSchema> {
                            override suspend fun EventRunningScope.runEvent(event: RememberDraftEventSchema) {
                                val draft = incomingData as? String
                                if (draft == null) {
                                    onTrigger(EventTriggers.onFailure())
                                    return
                                }
                                screenDataHolder.addPlainData(data = draft, dataId = "draft")
                                get<ApplicationDataHolder>().addPlainData(data = draft, dataId = "lastDraft")
                                onTrigger(EventTriggers.onSuccess(), data = draft)
                            }
                        }
                    """.trimIndent()
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "An exception that escapes a runner is logged and swallowed, and no trigger fires. Catch what can fail and report it with onFailure, or the chain stops without a trace on screen.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("TriggerEvent", ShowroomKind.EVENT, "A small event that only calls onTrigger."),
    ),
)

private fun incomingDataEntry() = DocEntry(
    title = "incomingData and the field ?: incomingData fallback",
    text = "Events share no mutable context. A value travels only down the chain, as the incomingData of the next event.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "Each onTrigger call passes data to the matching children, and each child receives it as its incomingData. It can read it, ignore it or pass something else forward. Nothing checks that the value is the type the next event expects, so that match is a convention of whoever writes the chain.",
                "Several schemas accept a literal value and fall back to incomingData when it is omitted. SendData is the clearest: its data field, when null, is replaced by incomingData, and with neither it fires onFailure.",
            ),
        ),
        DocPageSection(
            title = "Try it: the fallback and the literal",
            demoCaption = "GetData reads name = Ana from a literal. SendData without data sends what GetData passed. SendData with data sends the literal and ignores it.",
            demo = {
                line("mi_status", "Mailbox: nothing sent yet")
                buttons {
                    labButton("SendData without data") {
                        GetData(
                            trigger = EventTriggers.onClick(),
                            readings = { reading(dataSource = inlineData("name" to "Ana"), accessMode = singleAccessMode("name")) },
                            events = {
                                SendData(
                                    trigger = EventTriggers.onSuccess(),
                                    dataKey = "mi_key",
                                    events = { setText(EventTriggers.onSuccess(), "mi_status", "Sent: fell back to incomingData") }
                                )
                            }
                        )
                    }
                    labButton("SendData with data = literal") {
                        GetData(
                            trigger = EventTriggers.onClick(),
                            readings = { reading(dataSource = inlineData("name" to "Ana"), accessMode = singleAccessMode("name")) },
                            events = {
                                SendData(
                                    trigger = EventTriggers.onSuccess(),
                                    dataKey = "mi_key",
                                    data = "literal",
                                    events = { setText(EventTriggers.onSuccess(), "mi_status", "Sent: the literal won over incomingData") }
                                )
                            }
                        )
                    }
                    labButton("SendData with nothing to send") {
                        SendData(
                            trigger = EventTriggers.onClick(),
                            dataKey = "mi_key",
                            events = {
                                setText(EventTriggers.onSuccess(), "mi_status", "Sent")
                                setText(EventTriggers.onFailure(), "mi_status", "onFailure: no data and no incomingData")
                            }
                        )
                    }
                    labButton("Read the mailbox") {
                        CheckForReceivedData(
                            trigger = EventTriggers.onClick(),
                            dataKey = "mi_key",
                            events = {
                                setTextFromIncoming(EventTriggers.onDataReceived(), "mi_status", "Mailbox holds: <||>")
                                setText(EventTriggers.onFailure(), "mi_status", "Mailbox empty")
                            }
                        )
                    }
                }
            },
        ),
        DocPageSection(
            title = "Through RunCancellableEvents",
            demoCaption = "GetData passes Ana to RunCancellableEvents. The job writes one line with a plain text, to prove it ran, and one line that reads its incomingData, which is the Ana that GetData produced.",
            demo = {
                line("mi_ran", "Job: has not run")
                line("mi_forward", "Press the button")
                buttons {
                    labButton("GetData, then RunCancellableEvents") {
                        GetData(
                            trigger = EventTriggers.onClick(),
                            readings = { reading(dataSource = inlineData("name" to "Ana"), accessMode = singleAccessMode("name")) },
                            events = {
                                RunCancellableEvents(
                                    trigger = EventTriggers.onSuccess(),
                                    cancellableEventId = "mi_forward_job",
                                    events = {
                                        setText(EventTriggers.inline(), "mi_ran", "Job: ran")
                                        setTextFromIncoming(EventTriggers.inline(), "mi_forward", "Child received: <||>")
                                    }
                                )
                            }
                        )
                    }
                    labButton("Reset", tonal = false) {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("mi_forward", inlineTileUpdateData("text" to "Press the button"))
                                update("mi_ran", inlineTileUpdateData("text" to "Job: has not run"))
                                update("mi_status", inlineTileUpdateData("text" to "Mailbox: nothing sent yet"))
                            }
                        )
                    }
                }
            },
            callouts = listOf(
                ShowroomCalloutKind.INFO to "RunCancellableEvents forwards its own incomingData to the events it runs, as the other events that run children do, so the job reads Ana without reading the source again.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("SendData", ShowroomKind.EVENT, "The clearest field ?: incomingData fallback."),
        ShowroomRelation("GetData", ShowroomKind.EVENT, "The usual source of incomingData."),
    ),
)

private fun localAndRemoteEntry() = DocEntry(
    title = "Local TileEvent and remote EventTrigger on the same tap",
    text = "A stateful tile changes at once on tap with no round trip, and still lets the server-authored events react. Two different calls make that happen, and their order matters.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "dispatchEvent sends a local TileEvent that the tile's holder applies synchronously, so the new state exists before the call returns. triggerEvent fires a remote trigger, and the DSL events it starts are only scheduled on the screen's coroutine scope.",
                "So the tile's holder holds the new state when the events run only if dispatchEvent was called first. That is the order the renderers below use since 2.0.1.",
            ),
        ),
        DocPageSection(
            title = "The two calls",
            table = table(
                "Call" to 3, "What it does" to 4, "When the effect is visible" to 3,
                rows = listOf(
                    listOf("dispatchEvent(tileEvent)", "Applies a local TileEvent through the holder's onTileEvent", "Before it returns"),
                    listOf("triggerEvent(trigger, data)", "Runs the DSL events of the tile that match the trigger", "Later, scheduled"),
                    listOf("dispatchGroupEvent(event)", "Applies a group event to every tile that handles it", "Before it returns"),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: an event that reads its own tile",
            demoCaption = "The checkbox's onCheckChanged runs a GetData that reads the checkbox's own checked value. With dispatchEvent first it sees the new value.",
            demo = {
                Checkbox(
                    id = "ml_check",
                    events = {
                        GetData(
                            trigger = EventTriggers.onCheckChanged(),
                            readings = { reading(dataSource = tile("ml_check", "checked"), accessMode = singleAccessMode("checked")) },
                            events = {
                                setTextFromIncoming(EventTriggers.onSuccess(), "ml_line", "onCheckChanged read checked = <||>")
                            }
                        )
                    }
                )
                line("ml_line", "Tick and untick the box")
            },
            callouts = listOf(
                ShowroomCalloutKind.INFO to "Expect true after ticking and false after unticking. Before 2.0.1 the renderers called triggerEvent first and the same event read the value from before the tap.",
            ),
        ),
        DocPageSection(
            title = "Which tiles use which order",
            paragraphs = listOf(
                "Converted to dispatchEvent first in 2.0.1: Checkbox, TriStateCheckbox, Switch, ToggleButton, IconToggleButton, FilterChip, InputChip, Slider, RangeSlider and TextField.",
                "Not changed: RadioButton, the segmented button rows, ButtonGroup, FloatingActionButtonMenu, Surface, Tabs, the navigation bars and rails, the search bars and the list item family still call triggerEvent first. An event of one of these that reads the tapped tile's own state may still see the old state. Test it before relying on it.",
            ),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "A custom TileRenderer must call dispatchEvent before triggerEvent if its events read the tile's own state.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("Checkbox", ShowroomKind.TILE, "The live demo with the three-state sequence."),
    ),
)

private fun TileSchemaBuilderScope.radio(id: String, group: String, label: String) {
    Row(
        style = full,
        arrangement = arrangeHorizontallySpacedBy(8),
        alignment = alignVerticallyToCenter()
    ) {
        RadioButton(id = id, groupId = group, events = {})
        SimpleText(id = "${id}_label", text = label, typography = typographyBodyMedium())
    }
}

private fun groupEventEntry() = DocEntry(
    title = "TileGroupEvent",
    text = "Mutual exclusion without a central registry: an event is sent to every tile that opts in, and each one decides by itself whether to react.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "A TileGroupEvent is an empty marker interface. dispatchGroupEvent delivers it to every TileHolder whose handlesGroupEvent returns true, and each holder compares the data in the event with its own to decide what to do. Tiles that do not handle it are not touched.",
                "RadioButton is the built-in user. Its event carries a groupId and the id of the tile tapped. Each radio with the same groupId sets selected to whether its id is the tapped one. A radio in another group ignores the event. The hooks are open, so a custom tile can use the same pattern.",
            ),
        ),
        DocPageSection(
            title = "What RadioButton does on a tap",
            table = table(
                "Step" to 3, "What happens" to 7,
                rows = listOf(
                    listOf("1", "dispatchGroupEvent(OnRadioSelected(selectedTileId, groupId)) is delivered to every radio. Those with the same groupId update selected."),
                    listOf("2", "If the radio was not selected, triggerEvent(onSelect) schedules its DSL events, so they run with the group already updated. A tap on a radio that is already selected does not fire onSelect."),
                    listOf("Other groups", "A radio with a different groupId does nothing."),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: two groups on one screen",
            demoCaption = "Tap radios in each group. Only the group you tap changes. Tapping the selected radio again changes nothing.",
            demo = {
                line("mg_title_a", "Group fruit")
                radio("mg_a1", "mg_fruit", "Apple")
                radio("mg_a2", "mg_fruit", "Pear")
                radio("mg_a3", "mg_fruit", "Plum")
                line("mg_title_b", "Group size")
                radio("mg_b1", "mg_size", "Small")
                radio("mg_b2", "mg_size", "Large")
            },
            callouts = listOf(
                ShowroomCalloutKind.INFO to "Read from RadioButtonTileRenderer and kept by a unit test: the group event is dispatched before the onSelect trigger, the same order as the other stateful tiles, so an event under onSelect runs after the radios of the group have been updated.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("RadioButton", ShowroomKind.TILE, "The built-in user of group events."),
    ),
)

private fun EventSchemaBuilderScope.startCountdown(line: String, label: String) {
    RunCancellableEvents(
        trigger = EventTriggers.onClick(),
        cancellableEventId = "mc_shared",
        events = {
            StartCountdownTimer(
                trigger = EventTriggers.inline(),
                timerData = seconds(initial = 6, step = 1),
                events = {
                    setTextFromIncoming(EventTriggers.onTimeTick(), line, "$label: <||> s left")
                    setText(EventTriggers.onTimeFinish(), line, "$label: finished")
                }
            )
        }
    )
}

private fun cancellableEntry() = DocEntry(
    title = "CancellableEventsHolder",
    text = "Makes a long chain, such as a timer or a poll, stoppable later from another place, using an id chosen by whoever starts it.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "It is a Koin single with one map from the id to a coroutine job. RunCancellableEvents starts the events nested under it in a new job and registers it under the id. CancelEvents with the same id cancels that job.",
                "The job lives in its own scope, with the immediate main dispatcher and its own supervisor. Nothing in the holder ties it to a screen, so leaving the screen does not stop it.",
            ),
        ),
        DocPageSection(
            title = "What each event does",
            table = table(
                "Event" to 3, "Behaviour" to 7,
                rows = listOf(
                    listOf("RunCancellableEvents", "Runs all its nested events inline, in order, whatever their trigger, then fires onSuccess as soon as the job is registered, not when the events finish. With no events it fires onFailure."),
                    listOf("CancelEvents", "Cancels the job with that id and fires onSuccess. With no running job under the id it fires onFailure with a NoSuchElementException, and logs it."),
                    listOf("Id", "A plain string shared by the whole app, not scoped to a screen."),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: start, replace, cancel",
            demoCaption = "Two countdowns of 6 seconds use the same id. Start A, then B. Starting B cancels A, so A stops counting. Cancel then stops B.",
            demo = {
                line("mc_a", "A: idle")
                line("mc_b", "B: idle")
                line("mc_cancel", "Cancel: not pressed")
                buttons {
                    labButton("Start A") { startCountdown("mc_a", "A") }
                    labButton("Start B (same id)") { startCountdown("mc_b", "B") }
                    labButton("CancelEvents") {
                        CancelEvents(
                            trigger = EventTriggers.onClick(),
                            cancellableEventId = "mc_shared",
                            events = {
                                setText(EventTriggers.onSuccess(), "mc_cancel", "Cancel: onSuccess, one job stopped")
                                setText(EventTriggers.onFailure(), "mc_cancel", "Cancel: onFailure, no job under this id")
                            }
                        )
                    }
                    labButton("Reset the lines", tonal = false) {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("mc_a", inlineTileUpdateData("text" to "A: idle"))
                                update("mc_b", inlineTileUpdateData("text" to "B: idle"))
                                update("mc_cancel", inlineTileUpdateData("text" to "Cancel: not pressed"))
                            }
                        )
                    }
                }
            },
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Registering a second job under the same id cancels the first one, so an id always refers to the latest job. Use a different id for each job that has to run at the same time.",
                ShowroomCalloutKind.INFO to "A job is independent of the screen by default: it keeps running after the user left, until it ends or a CancelEvents stops it. RunCancellableEvents with tieToScreenLifecycle = true ties it to the screen that started it, and the job is cancelled when that screen is removed from the back stack. A screen only covered by another one keeps its jobs.",
                ShowroomCalloutKind.INFO to "Every countdown ends by itself after 6 seconds, or is cancelled, so the demo never leaves anything running. Reset only rewrites the lines, so press it after the countdowns end.",
            ),
            examples = listOf(
                DocExample(
                    title = "A stoppable loop",
                    intro = "The loop is nested with the inline trigger so it runs inside the job. A second tap on Stop finds nothing and fires onFailure.",
                    code = """
                        RunCancellableEvents(
                            trigger = EventTriggers.onClick(),
                            cancellableEventId = "poll",
                            events = {
                                StartTimeLoop(
                                    trigger = EventTriggers.inline(),
                                    timeData = seconds(5),
                                    events = { /* run on each onTimeLoop */ }
                                )
                            }
                        )

                        CancelEvents(trigger = EventTriggers.onClick(), cancellableEventId = "poll")
                    """.trimIndent()
                ),
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("RunCancellableEvents", ShowroomKind.EVENT, "Starts the job."),
        ShowroomRelation("CancelEvents", ShowroomKind.EVENT, "Stops it."),
        ShowroomRelation("StartTimeLoop", ShowroomKind.EVENT, "The usual thing to cancel."),
    ),
)

private fun screenStateEntry() = DocEntry(
    title = "GetScreen and ChangeScreenState",
    text = "Fetching a screen and installing it are two events, so an author can put a loading state or an animation in between.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "GetScreen fetches the screen the event lives in and hands the result to its onSuccess children as incomingData, without applying it. ChangeScreenState moves the screen to a state: Initial (the loading state), Failure, or Success with content. For Success the content is the state's own data when declared, otherwise the incomingData, which has to be a ScreenModel.",
                "Most screens want exactly that pair, so it is the default initialEvents of every entry, of the root graph and of a NestedNavigationGraph alike, with the fixed ids <screenId>::getScreen and <screenId>::changeScreenState. RefreshScreen fuses both: it moves the screen to Initial, refetches, and applies the result or the failure state.",
            ),
        ),
        DocPageSection(
            title = "The three events",
            table = table(
                "Event" to 3, "Triggers" to 4, "Notes" to 4,
                rows = listOf(
                    listOf("GetScreen", "onStart before the request, onSuccess with the ScreenModel, onNetworkFailure, onFailure", "onNetworkFailure fires only when an event for that exact HTTP status is declared. Otherwise onFailure fires. Never both."),
                    listOf("ChangeScreenState", "onSuccess, onFailure", "Success without declared data and without a ScreenModel in incomingData fires onFailure and logs."),
                    listOf("RefreshScreen", "onSuccess with the ScreenModel, onNetworkFailure, onFailure", "The screen is left in its failure state on any failure."),
                ),
            ),
        ),
        DocPageSection(
            title = "Navigation arguments in the request",
            paragraphs = listOf(
                "GetScreen and RefreshScreen send the arguments the screen was opened with as query parameters, so the same screen id and arguments always produce the same request. Only strings, booleans and numbers are sent. sendNavigationData = false sends none, and navigationDataKeys names the keys to send. Parameters staged by the network-parameter events are applied on top and win on a shared key.",
            ),
            examples = listOf(
                DocExample(
                    title = "A loading state of your own",
                    intro = "Fetching and installing are separated, so something can happen in between.",
                    code = """
                        GetScreen(
                            trigger = EventTriggers.onScreenStart(),
                            events = {
                                ChangeScreenState(trigger = EventTriggers.onSuccess(), state = successState())
                                ChangeScreenState(trigger = EventTriggers.onFailure(), state = failureState())
                            }
                        )
                    """.trimIndent()
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "There is no live demo: swapping the screen would replace this page. The behaviour above is read from the KDoc of the three schemas.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("GetScreen", ShowroomKind.EVENT, "Fetches without applying."),
        ShowroomRelation("ChangeScreenState", ShowroomKind.EVENT, "Installs a state."),
        ShowroomRelation("RefreshScreen", ShowroomKind.EVENT, "Both in one."),
    ),
)
