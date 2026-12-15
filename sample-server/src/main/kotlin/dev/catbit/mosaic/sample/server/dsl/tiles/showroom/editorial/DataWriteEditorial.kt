package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.server.builder.data.applicationPlainData
import dev.catbit.mosaic.server.builder.data.applicationSegmentedData
import dev.catbit.mosaic.server.builder.data.batchAccessMode
import dev.catbit.mosaic.server.builder.data.fullAccessMode
import dev.catbit.mosaic.server.builder.data.inlineData
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.data.screenNavigationData
import dev.catbit.mosaic.server.builder.data.screenPlainData
import dev.catbit.mosaic.server.builder.data.screenSegmentedData
import dev.catbit.mosaic.server.builder.data.segmentedDataBase
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.data.tile
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.data.RemoveData
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitIncomingUpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitNullUpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitUpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.incomingUpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.inlineUpdateData
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun dataWriteEventsEditorial() = mapOf(
    "UpdateData" to updateDataEditorial(),
    "RemoveData" to removeDataEditorial(),
)

private fun TileSchemaBuilderScope.updateButton(
    prefix: String,
    label: String,
    tonal: Boolean = true,
    updates: dev.catbit.mosaic.server.builder.event.builders.data.UpdateDataUpdateBuilderScope.() -> Unit
) {
    editButton(label, tonal) {
        UpdateData(
            trigger = EventTriggers.onClick(),
            updates = updates,
            events = editOutcome(prefix, success = "$label: onSuccess", failure = "$label: onFailure")
        )
    }
}

private fun updateDataEditorial() = ShowroomEditorial(
    summary = "Writes values into the application, screen or database stores, with no network round trip.",
    overview = "UpdateData keeps state that is not a tile. Each update pairs a data source, which says where to write, with what to write: a literal map, the map the previous event passed, or one named entry. Once every write is done, onSuccess fires.\n\n" +
        "What is written is what GetData, EvaluateData and RemoveData see afterwards, so UpdateData is how a chain remembers something: a draft, a choice, the user's session. The memory stores forget on a restart. The database stores do not.",
    use = listOf(
        "A value has to be remembered for later steps or for another screen, such as a draft, a filter or the signed-in user.",
        "The result of a read has to be kept: GetData hands it down and UpdateData stores it.",
        "A preference has to survive a restart: write it to a database source.",
    ),
    avoid = listOf(
        "The value only matters on screen right now: change the tile with UpdateTiles.",
        "The value has to reach exactly one other screen once: SendData is a one-shot handover.",
        "You want to write to navigation arguments, a tile or an inline map: those are read-only, and the write is ignored.",
    ),
    mainDemo = {
        editResult("udm")
        editButtons {
            gdWriteButton("udm")
            gdReadButton("udm", "Read everything (screen plain)", screenPlainData(), fullAccessMode())
            gdResetButton("udm")
        }
    },
    replacesVariations = true,
    propertyGuide = updateDataGuides(),
    useCases = listOf(draftUseCase(), promoteUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires when every write finished. onFailure fires once, at the end, when at least one database write failed; every failure is logged and no data is passed. Memory writes cannot fail."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "A write to navigation data, to a tile or to an inline map is ignored silently, and onSuccess still fires. Check the source before assuming a write took effect."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The databases do not store null. An entry that resolves to null is skipped there and the old value stays. The memory stores keep the key with a null value: a Single read of it fails as if it was missing, and a Full read lists it as null."
        ),
    ),
    related = listOf(
        eventRelation("GetData", "Read what was written"),
        eventRelation("RemoveData", "Delete values"),
        eventRelation("SendData", "A one-shot handover to another screen"),
        eventRelation("UpdateTiles", "Change a tile instead"),
    ),
)

private fun updateDataGuides() = listOf(
    ShowroomPropertyGuide(
        name = "updates",
        signature = "block, one update(dataSource, updateData) per entry · required",
        description = "The list of writes. Updates that target the same source are applied together, in the order they were declared, so on a repeated key the last one wins.",
        points = listOf(
            "Updates to different sources are independent, and a failing database write does not stop the others.",
            "A block with no updates is a success that writes nothing.",
        ),
        demo = {
            editResult("udu")
            editButtons {
                updateButton("udu", "Two updates, same key") {
                    update(screenPlainData(), inlineUpdateData("gd_city" to "Porto"))
                    update(screenPlainData(), inlineUpdateData("gd_city" to "Faro"))
                }
                gdReadButton("udu", "Read gd_city", screenPlainData(), singleAccessMode("gd_city"))
                updateButton("udu", "Two sources", tonal = false) {
                    update(screenPlainData(), inlineUpdateData("gd_city" to "Lisbon"))
                    update(applicationPlainData(), inlineUpdateData("gd_city" to "Braga"))
                }
                gdReadButton("udu", "Read gd_city (application)", applicationPlainData(), singleAccessMode("gd_city"))
                updateButton("udu", "No updates", tonal = false) { }
                gdResetButton("udu")
            }
        },
        code = """
            UpdateData(
                trigger = EventTriggers.onClick(),
                updates = {
                    update(screenPlainData(), inlineUpdateData("city" to "Porto"))
                    update(screenPlainData(), inlineUpdateData("city" to "Faro"))
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "dataSource",
        signature = "DataSourceSchema · required · where to write",
        description = "Six sources accept writes: the application and screen holders and the local databases, each plain or segmented. The other three do not.",
        reference = listOf(
            ShowroomProperty("applicationPlainData()", "writable", "memory", "Shared by every screen until the process ends."),
            ShowroomProperty("applicationSegmentedData(id)", "writable", "memory", "Same, split into named segments."),
            ShowroomProperty("screenPlainData()", "writable", "memory", "Belongs to the current screen and goes away with it."),
            ShowroomProperty("screenSegmentedData(id)", "writable", "memory", "Same, split into named segments."),
            ShowroomProperty("plainDataBase()", "writable", "database", "Kept on the device. A write can fail, which makes the event fire onFailure at the end."),
            ShowroomProperty("segmentedDataBase(id)", "writable", "database", "Same, split into named segments."),
            ShowroomProperty("screenNavigationData()", "ignored", "", "Navigation arguments are fixed for the life of the screen."),
            ShowroomProperty("tile(tileId, dataKey)", "ignored", "", "A tile's value is changed with UpdateTiles."),
            ShowroomProperty("inlineData(map)", "ignored", "", "A literal in the event has nowhere to be stored."),
        ),
        referenceHeaders = Triple("Source", "Writes", "Notes"),
        demo = {
            editResult("uds")
            editButtons {
                updateButton("uds", "Write to the six sources") {
                    persistentAndMemorySources.forEach { src -> update(src.source(), inlineUpdateData("gd_where" to src.label)) }
                }
                persistentAndMemorySources.forEach { src ->
                    gdReadButton("uds", src.label, src.source(), singleAccessMode("gd_where"))
                }
                updateButton("uds", "Write to the three ignored", tonal = false) {
                    update(screenNavigationData(), inlineUpdateData("gd_where" to "changed"))
                    update(tile("uds_field", "value"), inlineUpdateData("gd_where" to "changed"))
                    update(inlineData("gd_where" to "x"), inlineUpdateData("gd_where" to "changed"))
                }
                gdReadButton("uds", "Navigation data", screenNavigationData(), fullAccessMode())
                gdResetButton("uds")
            }
        },
        code = """
            UpdateData(
                trigger = EventTriggers.onClick(),
                updates = {
                    update(screenPlainData(), inlineUpdateData("where" to "Screen plain"))
                    update(segmentedDataBase("prefs"), inlineUpdateData("where" to "Database segmented"))
                }
            )
        """.trimIndent()
    ),
) + updateDataKinds()

private fun updateDataKinds() = listOf(
    ShowroomPropertyGuide(
        name = "updateData: inlineUpdateData and incomingUpdateData",
        signature = "Entries from a literal map, or from the map the previous event passed",
        description = "inlineUpdateData writes each key of a literal map as its own entry. incomingUpdateData does the same with the map that arrives as incomingData, which is how the result of a Full read is copied somewhere else.",
        points = listOf(
            "When the incomingData is not a map, incomingUpdateData writes nothing, and onSuccess still fires.",
            "A null value inside an inline map is kept as a null entry in the memory stores (a Full read lists it as null, a Single read fails), and is skipped in the databases.",
        ),
        demo = {
            editResult("udi")
            editButtons {
                updateButton("udi", "Write an inline map") {
                    update(screenPlainData(), inlineUpdateData("gd_city" to "Lisbon", "gd_where" to "inline"))
                }
                editButton("Copy a map with incoming") {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("gd_city" to "Madrid", "gd_where" to "from a read"), fullAccessMode()) },
                        events = {
                            UpdateData(
                                trigger = EventTriggers.onSuccess(),
                                updates = { update(screenPlainData(), incomingUpdateData()) },
                                events = editOutcome("udi", success = "Copied the map")
                            )
                        }
                    )
                }
                editButton("Incoming that is not a map", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("gd_city" to "Ignored"), singleAccessMode("gd_city")) },
                        events = {
                            UpdateData(
                                trigger = EventTriggers.onSuccess(),
                                updates = { update(screenPlainData(), incomingUpdateData()) },
                                events = editOutcome("udi", success = "onSuccess, but a text is not a map: nothing was written")
                            )
                        }
                    )
                }
                updateButton("udi", "Null in an inline map", tonal = false) {
                    update(screenPlainData(), inlineUpdateData("gd_city" to null))
                }
                gdReadButton("udi", "Read everything", screenPlainData(), fullAccessMode())
                gdResetButton("udi")
            }
        },
        code = """
            GetData(
                trigger = EventTriggers.onClick(),
                readings = { reading(screenPlainData(), fullAccessMode()) },
                events = {
                    UpdateData(
                        trigger = EventTriggers.onSuccess(),
                        updates = { update(applicationPlainData(), incomingUpdateData()) }
                    )
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "updateData: explicitUpdateData",
        signature = "One entry whose key is known ahead of time",
        description = "explicitUpdateData(dataId, value) writes one entry with a literal value. explicitIncomingUpdateData(dataId) writes the incomingData as it is, whatever it is, under the key. explicitNullUpdateData(dataId) writes null.",
        points = listOf(
            "The explicit forms are the only way to store a value that is itself a map or a list as one entry: incomingUpdateData would spread the map into separate entries.",
            "Null is written as given: the memory stores keep the key with a null value, and a database skips it and keeps the old value.",
        ),
        demo = {
            editResult("ude")
            editButtons {
                updateButton("ude", "Explicit literal") { update(screenPlainData(), explicitUpdateData("gd_city", "Evora")) }
                editButton("Incoming as one entry") {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("gd_a" to 1, "gd_b" to 2), fullAccessMode()) },
                        events = {
                            UpdateData(
                                trigger = EventTriggers.onSuccess(),
                                updates = { update(screenPlainData(), explicitIncomingUpdateData("gd_whole")) },
                                events = editOutcome("ude", success = "Stored the whole map under gd_whole")
                            )
                        }
                    )
                }
                updateButton("ude", "Explicit null, memory", tonal = false) { update(screenPlainData(), explicitNullUpdateData("gd_city")) }
                updateButton("ude", "Write the database", tonal = false) { update(plainDataBase(), explicitUpdateData("gd_city", "Lisbon")) }
                updateButton("ude", "Explicit null, database", tonal = false) { update(plainDataBase(), explicitNullUpdateData("gd_city")) }
                gdReadButton("ude", "Read gd_city (screen)", screenPlainData(), singleAccessMode("gd_city"))
                gdReadButton("ude", "Read gd_city (database)", plainDataBase(), singleAccessMode("gd_city"))
                gdReadButton("ude", "Read gd_whole", screenPlainData(), singleAccessMode("gd_whole"))
                gdResetButton("ude")
            }
        },
        code = """
            UpdateData(
                trigger = EventTriggers.onClick(),
                updates = {
                    update(screenPlainData(), explicitUpdateData("city", "Evora"))
                    update(screenPlainData(), explicitIncomingUpdateData("whole"))
                    update(screenPlainData(), explicitNullUpdateData("city"))
                }
            )
        """.trimIndent()
    ),
)

private fun draftUseCase() = ShowroomUseCase(
    title = "Keep a draft while the user types",
    scenario = "Every change in the field stores its text as the draft, with no tile involved. The draft is read back whenever it is needed, here with a button, and could just as well be read when the screen is shown again.",
    code = """
        TextField(
            id = "note",
            label = "Note",
            events = {
                UpdateData(
                    trigger = EventTriggers.onTextChanged(),
                    updates = { update(screenPlainData(), explicitIncomingUpdateData("draft")) }
                )
            }
        )
    """,
    demo = {
        TextField(
            id = "udd_field",
            label = "Note",
            style = editFull,
            events = {
                UpdateData(
                    trigger = EventTriggers.onTextChanged(),
                    updates = { update(screenPlainData(), explicitIncomingUpdateData("gd_draft")) }
                )
            }
        )
        SimpleText(id = "udd_result", text = "Nothing sent yet", typography = typographyBodyMedium(), style = editFull)
        editButtons {
            gdReadButton("udd", "Read the draft", screenPlainData(), singleAccessMode("gd_draft"))
        }
    }
)

private fun promoteUseCase() = ShowroomUseCase(
    title = "Promote screen values to the whole app",
    scenario = "A screen collects values in its own store. When the user confirms, the chain reads everything the screen holds and copies it to the application store, where other screens can see it. The screen store is dropped with the screen, so the copy is what remains.",
    code = """
        GetData(
            trigger = EventTriggers.onClick(),
            readings = { reading(screenPlainData(), fullAccessMode()) },
            events = {
                UpdateData(
                    trigger = EventTriggers.onSuccess(),
                    updates = { update(applicationPlainData(), incomingUpdateData()) }
                )
            }
        )
    """,
    demo = {
        editResult("udp")
        editButtons {
            updateButton("udp", "Collect on this screen") {
                update(screenPlainData(), inlineUpdateData("gd_city" to "Lisbon", "gd_where" to "collected"))
            }
            editButton("Confirm") {
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(screenPlainData(), fullAccessMode()) },
                    events = {
                        UpdateData(
                            trigger = EventTriggers.onSuccess(),
                            updates = { update(applicationPlainData(), incomingUpdateData()) },
                            events = editOutcome("udp", success = "Copied to the application store")
                        )
                    }
                )
            }
            gdReadButton("udp", "Read the application store", applicationPlainData(), batchAccessMode(listOf("gd_city", "gd_where"), allowMissingData = true))
            gdResetButton("udp")
        }
    }
)

private fun removeDataEditorial() = ShowroomEditorial(
    summary = "Deletes entries from the application, screen or database stores.",
    overview = "RemoveData is the counterpart of UpdateData. Each deletion pairs a data source with an access mode: one id, a list of ids, or the whole source. All deletions are attempted, and when they are done onSuccess fires.\n\n" +
        "Deleting something that is not there is not an error. The event only fails when a database delete fails.",
    use = listOf(
        "A session ends and what belonged to it has to go: the signed-in user, a cache, a draft.",
        "A value has to be cleared so that the next read reports it as missing.",
    ),
    avoid = listOf(
        "You want to empty a field on screen: change the tile with UpdateTiles.",
        "A whole store has to go but other screens keep their own keys in it: delete the keys one by one, or keep yours in a segment and wipe the segment.",
    ),
    mainDemo = {
        editResult("rdm")
        editButtons {
            gdWriteButton("rdm")
            gdReadButton("rdm", "Read everything (screen plain)", screenPlainData(), fullAccessMode())
            editButton("Remove gd_city", tonal = false) {
                RemoveData(
                    trigger = EventTriggers.onClick(),
                    deletions = { addDeletion(screenPlainData(), singleAccessMode("gd_city")) },
                    events = editOutcome("rdm", success = "Removed gd_city", failure = "onFailure")
                )
            }
            gdResetButton("rdm")
        }
    },
    replacesVariations = true,
    propertyGuide = removeDataGuides(),
    useCases = listOf(signOutUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires when every deletion finished, and onFailure once at the end when at least one database delete failed. Neither carries data. A failed deletion does not stop the next ones."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "fullAccessMode wipes the whole source. On applicationPlainData() or screenPlainData() that includes keys other parts of the app put there. Prefer a segment of your own and wipe only that."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "A deletion that targets navigation data, a tile or an inline map is ignored, and onSuccess still fires."
        ),
    ),
    related = listOf(
        eventRelation("UpdateData", "Write values"),
        eventRelation("GetData", "Check what is left"),
    ),
)

private fun removeDataGuides() = listOf(
    ShowroomPropertyGuide(
        name = "deletions",
        signature = "block, one addDeletion(dataSource, accessMode) per entry · required",
        description = "The list of deletions. They run in order, and each one targets a source with an access mode.",
        points = listOf(
            "Every deletion is attempted, even after a failed one.",
            "A block with no deletions succeeds and deletes nothing.",
        ),
        demo = {
            editResult("rdd")
            editButtons {
                gdWriteButton("rdd")
                editButton("Remove from two sources", tonal = false) {
                    RemoveData(
                        trigger = EventTriggers.onClick(),
                        deletions = {
                            addDeletion(screenPlainData(), singleAccessMode("gd_city"))
                            addDeletion(applicationPlainData(), singleAccessMode("gd_city"))
                        },
                        events = editOutcome("rdd", success = "Removed gd_city from screen and application")
                    )
                }
                gdReadButton("rdd", "Read gd_city (screen)", screenPlainData(), singleAccessMode("gd_city"))
                gdReadButton("rdd", "Read gd_city (application)", applicationPlainData(), singleAccessMode("gd_city"))
                gdReadButton("rdd", "Read gd_city (database)", plainDataBase(), singleAccessMode("gd_city"))
                gdResetButton("rdd")
            }
        },
        code = """
            RemoveData(
                trigger = EventTriggers.onClick(),
                deletions = {
                    addDeletion(screenPlainData(), singleAccessMode("city"))
                    addDeletion(applicationPlainData(), singleAccessMode("city"))
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "accessMode",
        signature = "AccessModeSchema · required · how much to delete",
        description = "Single deletes one id, Batch deletes a list of ids, Full wipes the source, or the segment for a segmented source.",
        points = listOf(
            "An id that is not in the source is ignored, and the event still succeeds.",
            "allowMissingData and unwrapValuesToList of a Batch only matter when reading. Deleting ignores them.",
            "Full on a flat source removes every key in it, including keys written by other screens or features.",
        ),
        demo = {
            editResult("rda")
            editButtons {
                gdWriteButton("rda")
                editButton("Single", tonal = false) {
                    RemoveData(trigger = EventTriggers.onClick(), deletions = { addDeletion(screenPlainData(), singleAccessMode("gd_city")) }, events = editOutcome("rda", success = "Single removed gd_city"))
                }
                editButton("Batch with one missing id", tonal = false) {
                    RemoveData(trigger = EventTriggers.onClick(), deletions = { addDeletion(screenPlainData(), batchAccessMode(listOf("gd_city", "gd_nope"))) }, events = editOutcome("rda", success = "Batch removed gd_city and ignored gd_nope"))
                }
                editButton("Full on the segment", tonal = false) {
                    RemoveData(trigger = EventTriggers.onClick(), deletions = { addDeletion(screenSegmentedData(GD_SEGMENT), fullAccessMode()) }, events = editOutcome("rda", success = "Wiped the segment"))
                }
                editButton("An id that is not there", tonal = false) {
                    RemoveData(trigger = EventTriggers.onClick(), deletions = { addDeletion(screenPlainData(), singleAccessMode("gd_nope")) }, events = editOutcome("rda", success = "onSuccess: nothing to remove"))
                }
                gdReadButton("rda", "Read screen plain", screenPlainData(), fullAccessMode())
                gdReadButton("rda", "Read the segment", screenSegmentedData(GD_SEGMENT), fullAccessMode())
                gdResetButton("rda")
            }
        },
        code = """
            addDeletion(screenPlainData(), singleAccessMode("city"))
            addDeletion(screenPlainData(), batchAccessMode(listOf("city", "where")))
            addDeletion(screenSegmentedData("prefs"), fullAccessMode())
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "dataSource",
        signature = "DataSourceSchema · required · where to delete",
        description = "The same six writable sources as UpdateData. Navigation data, tiles and inline maps cannot be deleted from and are ignored.",
        demo = {
            editResult("rds")
            editButtons {
                gdWriteButton("rds")
                persistentAndMemorySources.forEach { src ->
                    editButton("Remove from ${src.label}", tonal = false) {
                        RemoveData(
                            trigger = EventTriggers.onClick(),
                            deletions = { addDeletion(src.source(), singleAccessMode("gd_where")) },
                            events = editOutcome("rds", success = "Removed gd_where from ${src.label}", failure = "onFailure")
                        )
                    }
                }
                persistentAndMemorySources.forEach { src ->
                    gdReadButton("rds", "Read ${src.label}", src.source(), singleAccessMode("gd_where"))
                }
                editButton("Remove from navigation data", tonal = false) {
                    RemoveData(trigger = EventTriggers.onClick(), deletions = { addDeletion(screenNavigationData(), singleAccessMode("event")) }, events = editOutcome("rds", success = "onSuccess, and nothing was deleted"))
                }
                gdReadButton("rds", "Read navigation data", screenNavigationData(), fullAccessMode())
                gdResetButton("rds")
            }
        },
        code = """
            RemoveData(
                trigger = EventTriggers.onClick(),
                deletions = {
                    addDeletion(applicationSegmentedData("session"), fullAccessMode())
                    addDeletion(plainDataBase(), singleAccessMode("token"))
                }
            )
        """.trimIndent()
    ),
)

private fun signOutUseCase() = ShowroomUseCase(
    title = "Sign out and clear the session",
    scenario = "The signed-in user lives in a segment of the application store. Signing in writes it and signing out wipes the whole segment in one deletion, leaving everything else in the application store untouched. A read tells the status.",
    code = """
        UpdateData(
            trigger = EventTriggers.onClick(),
            updates = { update(applicationSegmentedData("session"), inlineUpdateData("user" to "Ana", "token" to "abc")) }
        )

        RemoveData(
            trigger = EventTriggers.onClick(),
            deletions = { addDeletion(applicationSegmentedData("session"), fullAccessMode()) }
        )
    """,
    demo = {
        SimpleText(id = "rdo_status", text = "Status: not checked", typography = typographyBodyMedium(), style = editFull)
        editButtons {
            editButton("Sign in") {
                UpdateData(
                    trigger = EventTriggers.onClick(),
                    updates = { update(applicationSegmentedData("gd_session"), inlineUpdateData("user" to "Ana", "token" to "abc")) },
                    events = { setText(EventTriggers.onSuccess(), "rdo_status", "Signed in") }
                )
            }
            editButton("Check", tonal = false) {
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(applicationSegmentedData("gd_session"), singleAccessMode("user")) },
                    events = {
                        setTextFromIncoming(EventTriggers.onSuccess(), "rdo_status", "Status: signed in as <||>")
                        setText(EventTriggers.onFailure(), "rdo_status", "Status: signed out")
                    }
                )
            }
            editButton("Sign out", tonal = false) {
                RemoveData(
                    trigger = EventTriggers.onClick(),
                    deletions = { addDeletion(applicationSegmentedData("gd_session"), AccessModeSchema.Full) },
                    events = { setText(EventTriggers.onSuccess(), "rdo_status", "Signed out") }
                )
            }
        }
    }
)
