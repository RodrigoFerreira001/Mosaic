package dev.catbit.mosaic.sample.server.endpoints.screen.screens.mechanisms

import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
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
import dev.catbit.mosaic.server.builder.data.applicationPlainData
import dev.catbit.mosaic.server.builder.data.batchAccessMode
import dev.catbit.mosaic.server.builder.data.fullAccessMode
import dev.catbit.mosaic.server.builder.data.inlineData
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.data.screenPlainData
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.data.tile
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.CheckForReceivedData
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.data.RemoveData
import dev.catbit.mosaic.server.builder.event.builders.data.SendData
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitNullUpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun dataMechanismEntries() = listOf(
    dataSourcesEntry(),
    accessModesEntry(),
    dataHoldersEntry(),
    dataMailerEntry(),
    networkParametersEntry(),
    cacheEntry(),
    templateEntry(),
)

private fun dataSourcesEntry() = DocEntry(
    title = "DataSourceSchema",
    text = "Every GetData, UpdateData and RemoveData names a data source, and the source decides where the value lives and for how long.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "A data source is the place an event reads from or writes to. It is a sealed schema, so the server picks one with a helper and the client resolves it to the right store when the event runs. " +
                    "The same key can exist in several sources at once and they never see each other: writing \"k\" to screen memory does not touch \"k\" in the database.",
                "Three things separate the sources: how long a value lives (until the screen is left, until the app process ends, or across restarts), whether it can be written, and whether a missing value is an error for the event that reads it.",
            ),
        ),
        DocPageSection(
            title = "The nine sources",
            table = table(
                "Helper" to 4, "Where it lives and for how long" to 5, "Write" to 2,
                rows = listOf(
                    listOf("inlineData(\"k\" to v)", "In the event itself. Exists only while the event runs", "No, a literal"),
                    listOf("screenPlainData()", "Memory of one screen. Discarded when the screen leaves the back stack", "Yes"),
                    listOf("screenSegmentedData(segmentId)", "Memory of one screen, by segment. Same lifetime", "Yes"),
                    listOf("applicationPlainData()", "App memory. Survives navigation, lost when the process ends", "Yes"),
                    listOf("applicationSegmentedData(segmentId)", "App memory, by segment. Same lifetime", "Yes"),
                    listOf("plainDataBase()", "Local database (SQLite). Survives restarts", "Yes"),
                    listOf("segmentedDataBase(segmentId)", "Local database, by segment. Survives restarts. Read with the segmentId used to write", "Yes"),
                    listOf("screenNavigationData()", "The arguments the screen was opened with", "No"),
                    listOf("tile(tileId, dataKey)", "A tile on screen. Whatever it exposes right now", "No"),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: one key, three lifetimes",
            demoCaption = "Write the same key to screen memory, app memory and the database, then read each one back.",
            demo = {
                line("mds_screen", "Screen: not read yet")
                line("mds_app", "Application: not read yet")
                line("mds_db", "Database: not read yet")
                buttons {
                    labButton("Write A to the three") {
                        UpdateData(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update(screenPlainData(), explicitUpdateData("mds_k", "A"))
                                update(applicationPlainData(), explicitUpdateData("mds_k", "A"))
                                update(plainDataBase(), explicitUpdateData("mds_k", "A"))
                            }
                        )
                    }
                    labButton("Write null to the three") {
                        UpdateData(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update(screenPlainData(), explicitNullUpdateData("mds_k"))
                                update(applicationPlainData(), explicitNullUpdateData("mds_k"))
                                update(plainDataBase(), explicitNullUpdateData("mds_k"))
                            }
                        )
                    }
                    labButton("Read the three") {
                        listOf(
                            Triple("mds_screen", "Screen", screenPlainData()),
                            Triple("mds_app", "Application", applicationPlainData()),
                            Triple("mds_db", "Database", plainDataBase()),
                        ).forEach { (lineId, label, source) ->
                            GetData(
                                trigger = EventTriggers.onClick(),
                                readings = { reading(dataSource = source, accessMode = singleAccessMode("mds_k")) },
                                events = {
                                    setTextFromIncoming(EventTriggers.onSuccess(), lineId, "$label: <||>")
                                    setText(EventTriggers.onFailure(), lineId, "$label: missing")
                                }
                            )
                        }
                    }
                    labButton("Remove from the three", tonal = false) {
                        RemoveData(
                            trigger = EventTriggers.onClick(),
                            deletions = {
                                addDeletion(screenPlainData(), singleAccessMode("mds_k"))
                                addDeletion(applicationPlainData(), singleAccessMode("mds_k"))
                                addDeletion(plainDataBase(), singleAccessMode("mds_k"))
                            }
                        )
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("mds_screen", inlineTileUpdateData("text" to "Screen: not read yet"))
                                update("mds_app", inlineTileUpdateData("text" to "Application: not read yet"))
                                update("mds_db", inlineTileUpdateData("text" to "Database: not read yet"))
                            }
                        )
                    }
                }
            },
            callouts = listOf(
                ShowroomCalloutKind.INFO to "Write null stores a null entry in screen and application memory, which a Single read reports as missing, but the database skips a null write and keeps the value, so Database still reads A. To clear a database entry use RemoveData, the last button.",
                ShowroomCalloutKind.WARNING to "GetData in single mode fails with a DataNotFoundException when the key has no value, so a read of a key that was never written fires onFailure, not onSuccess with null. The demo turns that into the word missing.",
            ),
            examples = listOf(
                DocExample(
                    title = "Write and read",
                    intro = "Each source is chosen with its helper, and the access mode says which key.",
                    code = """
                        UpdateData(
                            trigger = EventTriggers.onClick(),
                            updates = { update(screenPlainData(), explicitUpdateData("draft", "A")) }
                        )
                        GetData(
                            trigger = EventTriggers.onClick(),
                            readings = { reading(dataSource = screenPlainData(), accessMode = singleAccessMode("draft")) },
                            events = { /* onSuccess carries "A"; onFailure carries a DataNotFoundException */ }
                        )
                    """.trimIndent()
                ),
            ),
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.INFO to "An UpdateData aimed at screenNavigationData(), a tile or inline data is silently ignored: those three are read only.",
                ShowroomCalloutKind.TIP to "A logged-in session belongs in application data or the database. A form draft belongs in screen data, so it does not leak into the next screen.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("GetData", ShowroomKind.EVENT, "Reads from any source."),
        ShowroomRelation("UpdateData", ShowroomKind.EVENT, "Writes to the writable sources."),
        ShowroomRelation("RemoveData", ShowroomKind.EVENT, "Deletes from them."),
        ShowroomRelation("EvaluateData", ShowroomKind.EVENT, "Tests a value read from a source."),
    ),
)

private fun accessModesEntry() = DocEntry(
    title = "AccessModeSchema",
    text = "The access mode says how much of a data source a read or a write touches: one key, every key, or a chosen set.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "The data source says where to look and the access mode says what to take. There are three: single, full and batch. They decide the shape of the result that GetData hands to its children, and whether a missing key stops the event.",
                "When one GetData has several readings, the results are gathered into one value. Later readings overwrite earlier ones on the same key. If any reading is a full read or a batch, the result is a Map. With only single readings, one reading gives the value itself and several give a List of the values.",
            ),
        ),
        DocPageSection(
            title = "The three modes in GetData",
            table = table(
                "Mode" to 3, "Result" to 3, "A key without a value" to 4,
                rows = listOf(
                    listOf("singleAccessMode(dataId)", "The value itself", "onFailure with a DataNotFoundException"),
                    listOf("fullAccessMode()", "A Map with every key of the source", "Nothing to fail: the map is just smaller"),
                    listOf("batchAccessMode(dataIds)", "A Map with the listed keys", "onFailure with a DataNotFoundException, at the first missing key"),
                    listOf("batchAccessMode(dataIds, allowMissingData = true)", "A Map with the keys that have a value", "Skipped, left out of the map"),
                    listOf("batchAccessMode(dataIds, unwrapValuesToList = true)", "A List with the values found, in order", "Same as the batch it modifies"),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: every mode against the same literal",
            demoCaption = "The source is inlineData(name = Ana, age = 30). Nothing is stored, so each button only changes the access mode.",
            demo = {
                line("mda_result", "Press a button")
                val source = inlineData("name" to "Ana", "age" to 30)
                buttons {
                    labButton("single name") { readMode(source, "single(name)") { singleAccessMode("name") } }
                    labButton("single email (missing)") { readMode(source, "single(email)") { singleAccessMode("email") } }
                    labButton("full") { readMode(source, "full") { fullAccessMode() } }
                    labButton("batch name, email") { readMode(source, "batch(name, email)") { batchAccessMode(listOf("name", "email")) } }
                    labButton("batch name, email, allowMissingData") {
                        readMode(source, "batch allowMissing") { batchAccessMode(listOf("name", "email"), allowMissingData = true) }
                    }
                    labButton("batch name, age, unwrapValuesToList") {
                        readMode(source, "batch unwrap") { batchAccessMode(listOf("name", "age"), unwrapValuesToList = true) }
                    }
                    labButton("two single readings") {
                        GetData(
                            trigger = EventTriggers.onClick(),
                            readings = {
                                reading(dataSource = source, accessMode = singleAccessMode("name"))
                                reading(dataSource = source, accessMode = singleAccessMode("age"))
                            },
                            events = {
                                setTextFromIncoming(EventTriggers.onSuccess(), "mda_result", "two single readings: <||>")
                                setText(EventTriggers.onFailure(), "mda_result", "two single readings: onFailure")
                            }
                        )
                    }
                    labButton("Reset", tonal = false) {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = { update("mda_result", inlineTileUpdateData("text" to "Press a button")) }
                        )
                    }
                }
            },
            examples = listOf(
                DocExample(
                    title = "A batch that tolerates a missing key",
                    intro = "Without allowMissingData the first key with no value fires onFailure and nothing is passed on.",
                    code = """
                        GetData(
                            trigger = EventTriggers.onClick(),
                            readings = {
                                reading(
                                    dataSource = screenPlainData(),
                                    accessMode = batchAccessMode(listOf("name", "email"), allowMissingData = true)
                                )
                            },
                            events = { /* onSuccess carries a Map with only the keys that exist */ }
                        )
                    """.trimIndent()
                ),
            ),
        ),
        DocPageSection(
            title = "Good to know",
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "The same mode can behave differently in another event. EvaluateData reads a missing single key as null instead of failing, so a validation that works there can fail in GetData. The page of each event says what it does.",
                ShowroomCalloutKind.INFO to "A tile source in full mode returns a Map with the single entry of that tile, and a tile with no value to give (an empty TextField) returns nothing.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("GetData", ShowroomKind.EVENT, "Where the three modes are documented in action."),
        ShowroomRelation("EvaluateData", ShowroomKind.EVENT, "Reads with the same modes, with other rules for a missing key."),
    ),
)

private fun EventSchemaBuilderScope.readMode(
    source: DataSourceSchema,
    label: String,
    mode: () -> AccessModeSchema,
) {
    GetData(
        trigger = EventTriggers.onClick(),
        readings = { reading(dataSource = source, accessMode = mode()) },
        events = {
            setTextFromIncoming(EventTriggers.onSuccess(), "mda_result", "$label: <||>")
            setText(EventTriggers.onFailure(), "mda_result", "$label: onFailure, a key has no value")
        }
    )
}

private fun dataHoldersEntry() = DocEntry(
    title = "ScreenDataHolder and ApplicationDataHolder",
    text = "Two in-memory stores with the same shape and two lifetimes: one dies with its screen, the other lives as long as the app process.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "Both hold a flat store and a segmented store of key and value, and both are what the screenPlainData, screenSegmentedData, applicationPlainData and applicationSegmentedData sources resolve to. They differ only in scope.",
                "ScreenDataHolder is created per screen and discarded when the screen leaves the back stack. It also exposes getNavigationData, the read-only arguments the screen was opened with. " +
                    "ApplicationDataHolder is a single instance for the whole app, so it survives navigation. Neither is persisted: after the process ends or the page reloads they start empty, and only the navigation arguments of a restored entry come back.",
            ),
        ),
        DocPageSection(
            title = "How to reach each one",
            table = table(
                "" to 2, "ScreenDataHolder" to 4, "ApplicationDataHolder" to 4,
                rows = listOf(
                    listOf("Instances", "One per screen", "One for the app"),
                    listOf("Ends", "When the screen leaves the back stack", "When the process ends"),
                    listOf("From an EventRunner", "EventRunningScope.screenDataHolder, there is no Koin lookup", "get<ApplicationDataHolder>()"),
                    listOf("Extra", "getNavigationData(dataId), read only", "None"),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: leave the page and come back",
            demoCaption = "Write a value to both, read it, then press back and open this page again: only the application value is still there.",
            demo = {
                line("mdh_screen", "Screen: not read yet")
                line("mdh_app", "Application: not read yet")
                buttons {
                    labButton("Write to both") {
                        UpdateData(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update(screenPlainData(), explicitUpdateData("mdh_k", "written earlier"))
                                update(applicationPlainData(), explicitUpdateData("mdh_k", "written earlier"))
                            }
                        )
                    }
                    labButton("Read both") {
                        listOf(
                            Triple("mdh_screen", "Screen", screenPlainData()),
                            Triple("mdh_app", "Application", applicationPlainData()),
                        ).forEach { (lineId, label, source) ->
                            GetData(
                                trigger = EventTriggers.onClick(),
                                readings = { reading(dataSource = source, accessMode = singleAccessMode("mdh_k")) },
                                events = {
                                    setTextFromIncoming(EventTriggers.onSuccess(), lineId, "$label: <||>")
                                    setText(EventTriggers.onFailure(), lineId, "$label: missing")
                                }
                            )
                        }
                    }
                }
            },
            examples = listOf(
                DocExample(
                    title = "From a custom EventRunner",
                    intro = "The two holders have the same methods, so moving a value between scopes is a change of where it is read from.",
                    code = """
                        object RememberDraftEventRunner : EventRunner<RememberDraftEventSchema> {
                            override suspend fun EventRunningScope.runEvent(event: RememberDraftEventSchema) {
                                screenDataHolder.addPlainData(data = incomingData, dataId = "draft")
                                get<ApplicationDataHolder>().addPlainData(data = incomingData, dataId = "lastDraft")
                                onTrigger(EventTriggers.onSuccess())
                            }
                        }
                    """.trimIndent()
                ),
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("UpdateData", ShowroomKind.EVENT, "Writes to both holders."),
        ShowroomRelation("RemoveData", ShowroomKind.EVENT, "Removes a key from them."),
    ),
)

private fun dataMailerEntry() = DocEntry(
    title = "DataMailer",
    text = "A one-shot mailbox that carries a value from one part of the app to another without passing it through navigation arguments or a shared data source.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "SendData puts a value in the mailbox under a key, and CheckForReceivedData takes it out. Reading removes the value, so a second read of the same key finds nothing until someone sends again. Sending again before anyone read overwrites the previous value.",
                "It is app-wide, so the sender and the reader can be on different screens. It is not persisted: after the process ends or the page reloads the mailbox is empty.",
            ),
        ),
        DocPageSection(
            title = "What each event does",
            table = table(
                "Event" to 3, "Behaviour" to 7,
                rows = listOf(
                    listOf("SendData(dataKey, data)", "Stores data under dataKey. When data is null it stores the incomingData instead. With neither, it fires onFailure and logs \"No data to send\". Otherwise onSuccess."),
                    listOf("CheckForReceivedData(dataKey)", "Takes the value under dataKey. If there is one, it fires onDataReceived and onSuccess, both carrying the value. If there is none, it fires onFailure with no data."),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: send once, read twice",
            demoCaption = "Type a message, send it, then read the mailbox twice. Send twice before reading to see the overwrite.",
            demo = {
                TextField(id = "mdm_field", label = "Message to send", style = full)
                line("mdm_result", "Mailbox: nothing checked yet")
                buttons {
                    labButton("Send the message") {
                        GetData(
                            trigger = EventTriggers.onClick(),
                            readings = { reading(dataSource = tile("mdm_field", "value"), accessMode = singleAccessMode("value")) },
                            events = {
                                SendData(
                                    trigger = EventTriggers.onSuccess(),
                                    dataKey = "mdm_key",
                                    events = { setText(EventTriggers.onSuccess(), "mdm_result", "Sent") }
                                )
                                setText(EventTriggers.onFailure(), "mdm_result", "Nothing to send: the field is empty")
                            }
                        )
                    }
                    labButton("Read the mailbox") {
                        CheckForReceivedData(
                            trigger = EventTriggers.onClick(),
                            dataKey = "mdm_key",
                            events = {
                                setTextFromIncoming(EventTriggers.onDataReceived(), "mdm_result", "Received: <||>")
                                setText(EventTriggers.onFailure(), "mdm_result", "Mailbox empty")
                            }
                        )
                    }
                }
            },
            examples = listOf(
                DocExample(
                    title = "Hand a value to another screen",
                    intro = "The sender needs no reference to the reader. Whoever shows up first with the same key takes it.",
                    code = """
                        SendData(trigger = EventTriggers.onClick(), dataKey = "pickedAddress", data = "Rua A, 10")

                        CheckForReceivedData(
                            trigger = EventTriggers.onDisplay(),
                            dataKey = "pickedAddress",
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onDataReceived(),
                                    updates = { update("address", mappedIncomingTileUpdateData("text" to "<||>")) }
                                )
                            }
                        )
                    """.trimIndent()
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Keys are global to the app. Two flows that use the same dataKey take each other's values, so name the key after the flow.",
                ShowroomCalloutKind.INFO to "An empty field is not sent: reading a tile TextField with no text gives nothing, so the GetData fails and the demo says so.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("SendData", ShowroomKind.EVENT, "Puts a value in the mailbox."),
        ShowroomRelation("CheckForReceivedData", ShowroomKind.EVENT, "Takes it out."),
    ),
)

private fun networkParametersEntry() = DocEntry(
    title = "NetworkParametersHolder",
    text = "A staging area that carries a value computed at runtime into the next network call, so a generic event does not need a field for something it cannot know in advance.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "Four optional slots: body, headers, url and query parameters. The SetIncomingDataToNetworkParamsHolder events fill one slot each from their incomingData, and the next network operation reads the slots and empties all four at once.",
                "Anything else as incomingData fires onFailure and logs an error, and the slot keeps what it had. Six operations consume it: getScreen, sendHttpRequest, downloadFileToMemory, downloadFileToDisk, downloadFile and uploadFile. Which one runs next is whichever comes first, not the one you meant, so stage right before the call you want.",
            ),
        ),
        DocPageSection(
            title = "The four slots",
            table = table(
                "Event" to 4, "Slot" to 2, "Accepts as incomingData" to 5,
                rows = listOf(
                    listOf("...Url", "url", "A String"),
                    listOf("...Body", "body", "Any value that is not null"),
                    listOf("...Headers", "headers", "A Map of String to String with at least one entry"),
                    listOf("...QueryParameters", "query parameters", "A Map with String keys"),
                ),
            ),
        ),
        DocPageSection(
            title = "How the staged values combine with the call",
            table = table(
                "Part of the call" to 3, "Rule" to 7,
                rows = listOf(
                    listOf("Body", "The body of the event if it has one, otherwise the staged body. A GET with a body throws."),
                    listOf("Headers", "Staged headers first, then the headers of the event, so the event wins on the same name."),
                    listOf("Query parameters", "Those of navigation first, then the staged ones, so the staged ones win on the same key. A null value is not sent."),
                    listOf("Screen cache key", "getScreen only reads the slots to build its cache key, so a staged body or query changes which cached copy is used. The network call then empties them."),
                ),
            ),
        ),
        DocPageSection(
            title = "In practice",
            examples = listOf(
                DocExample(
                    title = "Upload to a signed URL",
                    intro = "A request returns the URL and the next event uploads to it. UploadFile has no url field for a value that did not exist when the server built the screen.",
                    code = """
                        SendNetworkRequest(
                            trigger = EventTriggers.onClick(),
                            url = "https://api.example.com/upload-url",
                            events = {
                                SetIncomingDataToNetworkParamsHolderUrl(
                                    trigger = EventTriggers.onSuccess(),
                                    events = { UploadFile(trigger = EventTriggers.onSuccess() /* ... */) }
                                )
                            }
                        )
                    """.trimIndent()
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Staging is not tied to one call. A value staged and never consumed stays in the holder and goes out with the next network operation of any kind, including a screen load.",
                ShowroomCalloutKind.INFO to "There is no live demo: showing it needs a request that leaves the app. The behaviour above was read from MosaicNetworkImpl and MosaicRepositoryImpl.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("UploadFile", ShowroomKind.EVENT, "The main user of a staged url."),
        ShowroomRelation("SendNetworkRequest", ShowroomKind.EVENT, "Consumes the staged values."),
    ),
)

private fun cacheEntry() = DocEntry(
    title = "Cache with TTL and fallback",
    text = "Screens and the initial graph are cached locally and shown without a request while their ttl lasts.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "The repository keeps the last response for each screen and for the initial graph. The server can put a ttl on a Screen or a Graph: a LocalDateTime, read as UTC. While it is in the future the client shows the cached copy and sends no request. Without a ttl, with one the client cannot read, or once it has passed, the client asks the server every time and keeps the cached copy only as a fallback.",
                "A screen without a ttl, the common case, is always fetched; the cache only helps when the request fails.",
            ),
        ),
        DocPageSection(
            title = "What getScreen does",
            table = table(
                "Cache state" to 3, "What happens" to 7,
                rows = listOf(
                    listOf("No copy", "Asks the server. A success is stored and returned. A failure is an error."),
                    listOf("A copy whose ttl is in the future", "Returns the cached copy without asking the server. Parameters staged with SetNetworkParameters are used up, as if the request had been sent."),
                    listOf("A copy with no ttl, an unreadable one or one that has passed", "Asks the server. A success replaces the copy and is returned. An error response from the server (a NetworkResponseException) is thrown. Any other failure, such as being offline or an answer that cannot be read, returns the cached copy."),
                ),
            ),
        ),
        DocPageSection(
            title = "What the cache is keyed by",
            paragraphs = listOf(
                "A screen is stored under its screenId, plus its query parameters sorted by key (navigation ones and staged ones), plus the body when there is one. The same screen opened with other arguments is another entry.",
                "The initial graph follows the same rule as a screen, except that any failure, including an error response, returns the cached graph.",
            ),
        ),
        DocPageSection(
            title = "Dropping the cache",
            table = table(
                "Operation" to 3, "Effect" to 7,
                rows = listOf(
                    listOf("getVersion()", "Compares the version of the server with the stored one. If the remote is greater, or there is none stored, it drops the screens cache and the initial graph cache and stores the new version."),
                    listOf("dropCaches(...)", "Drops the screens, the initial graph or the version, each chosen by its own flag. It is what the DropCaches event runs."),
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "A ttl far in the future keeps the cached copy on screen until then, even when the server already has something new. To push fresh content before it expires, raise the version on the server or run DropCaches.",
                ShowroomCalloutKind.INFO to "There is no live demo: it needs a cached copy and the app offline. The behaviour above was read from MosaicRepositoryImpl and is covered by MosaicRepositoryTest.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("DropCaches", ShowroomKind.EVENT, "Drops screens, the initial graph or the version."),
        ShowroomRelation("GetScreen", ShowroomKind.EVENT, "The event that goes through this cache."),
    ),
)

private fun templateEntry() = DocEntry(
    title = "TemplateProcessor",
    text = "The placeholder engine that reshapes the incomingData of one event into the fields another event expects, without Kotlin on the client.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "A template is a string with placeholders, and the client resolves each one against the incomingData. A template can also be a map or a list: the engine walks it and resolves every string inside, so one template can build a whole payload. Numbers, booleans and null inside a template are left as they are.",
                "It is used by TransformData and by the Mapped mode of UpdateTiles. It is internal to mosaic-client, so a custom event that needs the same idea has to reimplement it.",
            ),
        ),
        DocPageSection(
            title = "The syntax",
            table = table(
                "Template" to 4, "Result" to 6,
                rows = listOf(
                    listOf("<|user.name|>", "Raw. Walks the path with dots. When it is the whole string, the value keeps its type: a number stays a number, a map stays a map."),
                    listOf("</user.name/>", "String. The same path, always converted to text, even when it is the whole string."),
                    listOf("<|scores[1]|>", "Brackets pick an element of a list, from zero. Both together work: people[1].name."),
                    listOf("<||> and <//>", "An empty path is the whole incomingData, raw or as text."),
                    listOf("Hi <|user.name|>, <|n|>", "Mixed text. Each placeholder is replaced by its text, and both delimiters behave the same here. A path that resolves to null inside text fails."),
                    listOf("A key that exists with a null value", "<|k|> as the whole string gives null. </k/> as the whole string gives the text \"null\". Inside mixed text it fails."),
                    listOf("<|a/> or <a>", "Not a placeholder. Both delimiters must match, so the text stays exactly as written."),
                ),
            ),
        ),
        DocPageSection(
            title = "Try it: one payload, five templates",
            demoCaption = "The payload is user = (name Ana, scores 7 and 9, age 30). Each button resolves one template and shows the result on the line.",
            demo = {
                line("mdt_result", "Press a button")
                val source = inlineData("user" to mapOf("name" to "Ana", "scores" to listOf(7, 9), "age" to 30))
                buttons {
                    listOf(
                        "<|user.name|>" to "<|user.name|>",
                        "Hi <|user.name|>, you scored <|user.scores[1]|>" to "mixed text",
                        "</user.age/>" to "string placeholder",
                        "<|user.missing|>" to "a path that does not exist",
                        "<|user.scores[5]|>" to "an index out of range",
                    ).forEach { (template, label) ->
                        labButton(label) {
                            GetData(
                                trigger = EventTriggers.onClick(),
                                readings = { reading(dataSource = source, accessMode = fullAccessMode()) },
                                events = {
                                    UpdateTiles(
                                        trigger = EventTriggers.onSuccess(),
                                        updates = { update("mdt_result", mappedIncomingTileUpdateData("text" to template)) },
                                        events = {
                                            setText(EventTriggers.onSuccess(), "mdt_status", "onSuccess")
                                            setText(EventTriggers.onFailure(), "mdt_status", "onFailure: the template could not be resolved")
                                        }
                                    )
                                }
                            )
                        }
                    }
                    labButton("Reset", tonal = false) {
                        UpdateTiles(
                            trigger = EventTriggers.onClick(),
                            updates = {
                                update("mdt_result", inlineTileUpdateData("text" to "Press a button"))
                                update("mdt_status", inlineTileUpdateData("text" to "No template resolved yet"))
                            }
                        )
                    }
                }
                line("mdt_status", "No template resolved yet")
            },
            examples = listOf(
                DocExample(
                    title = "Fill a tile from a request",
                    intro = "GetData brings the user and UpdateTiles in Mapped mode writes one template per field of the target tile.",
                    code = """
                        GetData(
                            trigger = EventTriggers.onClick(),
                            events = {
                                UpdateTiles(
                                    trigger = EventTriggers.onSuccess(),
                                    updates = {
                                        update("greeting", mappedIncomingTileUpdateData("text" to "Hello, <|user.firstName|> <|user.lastName|>"))
                                        update("followers", mappedIncomingTileUpdateData("text" to "</user.followers/> followers"))
                                    }
                                )
                            }
                        )
                    """.trimIndent()
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "A path that does not exist, an index out of range, or a step through something that is not a map or list throws. In UpdateTiles that entry fails, onFailure fires and the tile is left as it was.",
                ShowroomCalloutKind.INFO to "A key that contains a dot cannot be reached, because the dot is the path separator. Placeholder paths cannot contain the characters | / or >.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("TransformData", ShowroomKind.EVENT, "The engine as an event."),
        ShowroomRelation("UpdateTiles", ShowroomKind.EVENT, "Mapped mode writes a template per field of a tile."),
        ShowroomRelation("GetData", ShowroomKind.EVENT, "Where most of the incomingData you reshape comes from."),
    ),
)
