package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomProperty
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.data.batchAccessMode
import dev.catbit.mosaic.server.builder.data.fullAccessMode
import dev.catbit.mosaic.server.builder.data.inlineData
import dev.catbit.mosaic.server.builder.data.screenNavigationData
import dev.catbit.mosaic.server.builder.data.screenPlainData
import dev.catbit.mosaic.server.builder.data.screenSegmentedData
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.data.segmentedDataBase
import dev.catbit.mosaic.server.builder.data.tile
import dev.catbit.mosaic.server.builder.event.builders.data.RemoveData
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.event.builders.data.explicitIncomingUpdateData
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun getDataEventsEditorial() = mapOf("GetData" to getDataEditorial())

private fun TileSchemaBuilderScope.readingsButton(prefix: String, label: String, readings: dev.catbit.mosaic.server.builder.event.builders.data.GetDataReadingBuilderScope.() -> Unit) {
    editButton(label, tonal = false) {
        GetData(
            trigger = EventTriggers.onClick(),
            readings = readings,
            events = {
                setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_result", "$label: <||>")
                setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "$label failed: <||>")
            }
        )
    }
}

private fun getDataEditorial() = ShowroomEditorial(
    summary = "Reads one or more values from data sources and passes them down the chain.",
    overview = "GetData is how a chain looks something up. Each reading pairs a data source, which says where to look, with an access mode, which says how much to take. When every reading has resolved, onSuccess fires with the assembled result as incomingData, ready for the next events.\n\n" +
        "Nine kinds of source exist: a literal map, the application and screen data holders, the local databases, the arguments the screen was opened with, and the live value of another tile. A reading that cannot find what it asks for stops the whole event with onFailure.",
    use = listOf(
        "A chain needs a value that lives somewhere else: a saved preference, the text of a field, an argument of the screen.",
        "Several values have to be gathered into one result before the next step, such as the fields of a form.",
        "A value has to be checked for existence: onFailure is the answer when it is missing.",
    ),
    avoid = listOf(
        "The value is known when the screen is built: write it in the tile or the event instead of reading it back.",
        "You only need to branch on a value: EvaluateData reads and compares in one step.",
        "The data comes from the network: use SendNetworkRequest.",
    ),
    mainDemo = {
        editResult("gdm")
        editButtons {
            gdWriteButton("gdm")
            gdReadButton("gdm", "Read gd_city (screen plain)", screenPlainData(), singleAccessMode("gd_city"))
            gdReadButton("gdm", "Read everything (screen plain)", screenPlainData(), fullAccessMode())
            gdReadButton("gdm", "Read a key that is not there", screenPlainData(), singleAccessMode("gd_missing"))
            gdResetButton("gdm")
        }
    },
    replacesVariations = true,
    propertyGuide = getDataGuides(),
    useCases = listOf(requiredFieldsUseCase(), savedNameUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onStart fires before any reading. onSuccess carries the result. onFailure aborts on the first problem and carries the exception as incomingData: a DataNotFoundException for a missing value."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "incomingData is not used: GetData ignores what the previous event passed."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "A database that fails to read is only reported as such by fullAccessMode, which fires onFailure with the exception. With singleAccessMode or batchAccessMode the failure is read as a missing value."
        ),
    ),
    related = listOf(
        eventRelation("UpdateData", "Write what GetData reads"),
        eventRelation("RemoveData", "Delete values"),
        eventRelation("EvaluateData", "Read and branch in one step"),
        eventRelation("TransformData", "Reshape the result"),
        eventRelation("ProcessData", "Run a processor over the result"),
    ),
)

private fun getDataGuides() = readingsGuide() + dataSourceGuide() + accessModeGuide() + tileSourceGuide() + triggersGuide()

private fun readingsGuide() = listOf(
    ShowroomPropertyGuide(
        name = "readings",
        signature = "block, one reading(dataSource, accessMode) per entry · required",
        description = "The list of lookups. They run in order into one result, and the shape of that result depends on which access modes were used.",
        points = listOf(
            "One Single reading emits the bare value. Several Single readings emit a list of values in reading order.",
            "Full, or Batch without unwrapValuesToList, produce a map keyed by data id. A map result wins over a list result when readings are mixed.",
            "Two readings that produce the same key: the later one overwrites the earlier.",
            "A block with no readings is a success with an empty list.",
        ),
        demo = {
            editResult("gdr")
            editButtons {
                gdWriteButton("gdr")
                readingsButton("gdr", "One Single") { reading(screenPlainData(), singleAccessMode("gd_city")) }
                readingsButton("gdr", "Two Singles") {
                    reading(screenPlainData(), singleAccessMode("gd_city"))
                    reading(screenPlainData(), singleAccessMode("gd_where"))
                }
                readingsButton("gdr", "Full") { reading(screenPlainData(), fullAccessMode()) }
                readingsButton("gdr", "Single and Full") {
                    reading(screenPlainData(), singleAccessMode("gd_city"))
                    reading(screenPlainData(), fullAccessMode())
                }
                readingsButton("gdr", "Same key twice") {
                    reading(screenPlainData(), fullAccessMode())
                    reading(screenSegmentedData(GD_SEGMENT), fullAccessMode())
                }
                readingsButton("gdr", "No readings") { }
                gdResetButton("gdr")
            }
        },
        code = """
            GetData(
                trigger = EventTriggers.onClick(),
                readings = {
                    reading(dataSource = screenPlainData(), accessMode = singleAccessMode("city"))
                    reading(dataSource = screenPlainData(), accessMode = singleAccessMode("where"))
                },
                events = {
                    UpdateTiles(
                        trigger = EventTriggers.onSuccess(),
                        updates = { update("result", mappedIncomingTileUpdateData("text" to "<||>")) }
                    )
                }
            )
        """.trimIndent()
    ),
)

private fun dataSourceGuide() = listOf(
    ShowroomPropertyGuide(
        name = "dataSource",
        signature = "DataSourceSchema · required · where a reading looks",
        description = "Nine kinds of source, built with the helpers of the data package. Six hold values you write yourself with UpdateData; three are read-only and come from the screen definition or from another tile.",
        reference = listOf(
            ShowroomProperty("applicationPlainData()", "memory", "app", "Flat key-value store shared by every screen. Lives as long as the app process and starts empty after a restart."),
            ShowroomProperty("applicationSegmentedData(segmentId)", "memory", "app", "The same store with a namespace: the same data id under two segments holds two values. A segment never written to reads as empty."),
            ShowroomProperty("screenPlainData()", "memory", "screen", "Flat store of one screen. Discarded when the screen leaves the back stack, so two screens never see each other's values."),
            ShowroomProperty("screenSegmentedData(segmentId)", "memory", "screen", "A namespaced store of one screen, with the same lifetime."),
            ShowroomProperty("plainDataBase()", "database", "device", "Flat key-value store in the local database. Survives restarts. A read that finds nothing is a missing value."),
            ShowroomProperty("segmentedDataBase(segmentId)", "database", "device", "The local database with a namespace."),
            ShowroomProperty("screenNavigationData()", "read-only", "screen", "The arguments the screen was opened with. There is no way to write them."),
            ShowroomProperty("inlineData(map)", "read-only", "event", "A literal map written in the event. Useful to feed a reading without a store."),
            ShowroomProperty("tile(tileId, dataKey)", "read-only", "live", "The value a tile exposes right now, such as the text of a field. See the next card."),
        ),
        referenceHeaders = Triple("Source", "Kind", "Scope and notes"),
        demo = {
            editResult("gds")
            editButtons {
                gdWriteButton("gds")
                persistentAndMemorySources.forEach { src ->
                    gdReadButton("gds", src.label, src.source(), singleAccessMode("gd_where"))
                }
                gdReadButton("gds", "Inline", inlineData("gd_where" to "Inline"), singleAccessMode("gd_where"))
                gdReadButton("gds", "Navigation data", screenNavigationData(), fullAccessMode())
                gdResetButton("gds")
            }
        },
        code = """
            UpdateData(
                trigger = EventTriggers.onClick(),
                updates = { update(screenPlainData(), inlineUpdateData("where" to "Screen plain")) },
                events = {
                    GetData(
                        trigger = EventTriggers.onSuccess(),
                        readings = { reading(screenPlainData(), singleAccessMode("where")) }
                    )
                }
            )
        """.trimIndent()
    ),
)

private fun accessModeGuide() = listOf(
    ShowroomPropertyGuide(
        name = "accessMode",
        signature = "AccessModeSchema · required · how much of the source to take",
        description = "Single takes one id, Batch takes a list of ids, Full takes everything the source holds.",
        reference = listOf(
            ShowroomProperty("singleAccessMode(dataId)", "Single", "", "One id. A missing value fails the whole event."),
            ShowroomProperty("batchAccessMode(dataIds, allowMissingData = false, unwrapValuesToList = false)", "Batch", "", "Several ids. With allowMissingData false a missing id fails with a DataNotFoundException. With true it is left out of the result. With unwrapValuesToList the result is a list of values in the order of dataIds instead of a map, unless another reading already produced a map."),
            ShowroomProperty("fullAccessMode()", "Full", "", "Every entry of the source as a map. An empty or never-written source gives an empty map, not a failure."),
        ),
        referenceHeaders = Triple("Helper", "Mode", "Behavior"),
        demo = {
            editResult("gda")
            editButtons {
                gdWriteButton("gda")
                gdReadButton("gda", "Single", screenPlainData(), singleAccessMode("gd_city"))
                gdReadButton("gda", "Single, missing", screenPlainData(), singleAccessMode("gd_nope"))
                gdReadButton("gda", "Batch", screenPlainData(), batchAccessMode(listOf("gd_where", "gd_city")))
                gdReadButton("gda", "Batch, one missing", screenPlainData(), batchAccessMode(listOf("gd_where", "gd_nope")))
                gdReadButton("gda", "Batch, one missing, allowed", screenPlainData(), batchAccessMode(listOf("gd_where", "gd_nope"), allowMissingData = true))
                gdReadButton("gda", "Batch, unwrapped", screenPlainData(), batchAccessMode(listOf("gd_city", "gd_where"), unwrapValuesToList = true))
                gdReadButton("gda", "Batch, all missing, allowed", screenPlainData(), batchAccessMode(listOf("gd_nope"), allowMissingData = true))
                gdReadButton("gda", "Full, empty segment", screenSegmentedData("gd_empty"), fullAccessMode())
                gdResetButton("gda")
            }
        },
        code = """
            reading(screenPlainData(), singleAccessMode("city"))
            reading(screenPlainData(), batchAccessMode(listOf("city", "where"), allowMissingData = true))
            reading(screenPlainData(), batchAccessMode(listOf("city", "where"), unwrapValuesToList = true))
            reading(screenPlainData(), fullAccessMode())
        """.trimIndent()
    ),
)

private fun tileSourceGuide() = listOf(
    ShowroomPropertyGuide(
        name = "tile(tileId, dataKey)",
        signature = "the live value of another tile",
        description = "Reads what a tile exposes at this moment: the text of a field, whether a checkbox is checked. Each tile decides which keys it answers to. A tile that exposes nothing, or an id that is not on screen, is a missing value.",
        points = listOf(
            "The value is read when the event runs, so it is what the user has typed so far.",
            "The key you ask for is the dataKey of the tile source. The id in the access mode only names the entry in the result.",
            "A tile that is not an input, such as a text, exposes nothing and the reading fails.",
            "An empty text field exposes nothing either, so reading it fails like a missing value. This is what makes GetData a natural check for a required field.",
            "With fullAccessMode on a tile that exposes nothing, the result is an empty map and not a failure.",
        ),
        demo = {
            TextField(id = "gdt_field", label = "Type something", style = editFull)
            SimpleText(id = "gdt_label", text = "A text tile", typography = typographyBodyMedium(), style = editFull)
            editResult("gdt")
            editButtons {
                gdReadButton("gdt", "Field value", tile("gdt_field", "value"), singleAccessMode("value"))
                gdReadButton("gdt", "Field value, named other", tile("gdt_field", "value"), singleAccessMode("other"))
                gdReadButton("gdt", "Field, Full", tile("gdt_field", "value"), fullAccessMode())
                gdReadButton("gdt", "A text tile", tile("gdt_label", "value"), singleAccessMode("value"))
                gdReadButton("gdt", "A tile that does not exist", tile("gdt_ghost", "value"), singleAccessMode("value"))
            }
        },
        code = """
            GetData(
                trigger = EventTriggers.onClick(),
                readings = { reading(tile("field", "value"), singleAccessMode("value")) }
            )
        """.trimIndent()
    ),
)

private fun triggersGuide() = listOf(
    ShowroomPropertyGuide(
        name = "onStart, onSuccess and onFailure",
        signature = "Three triggers",
        description = "onStart fires first, before any reading, with no data. Then either onSuccess fires with the result, or onFailure fires with the exception on the first reading that cannot be satisfied. Readings after a failing one are not run.",
        points = listOf(
            "Use onStart to show a loading state, and onSuccess or onFailure to leave it.",
        ),
        demo = {
            SimpleText(id = "gdg_start", text = "onStart: not fired", typography = typographyBodyMedium(), style = editFull)
            SimpleText(id = "gdg_success", text = "onSuccess: not fired", typography = typographyBodyMedium(), style = editFull)
            SimpleText(id = "gdg_failure", text = "onFailure: not fired", typography = typographyBodyMedium(), style = editFull)
            editButtons {
                gdWriteButton("gdg")
                triggerProbe("Read a value that exists", "gd_city")
                triggerProbe("Read a value that is missing", "gd_nope")
                editButton("Reset", tonal = false) {
                    setText(EventTriggers.onClick(), "gdg_start", "onStart: not fired")
                    setText(EventTriggers.onClick(), "gdg_success", "onSuccess: not fired")
                    setText(EventTriggers.onClick(), "gdg_failure", "onFailure: not fired")
                    removeSampleFromAllSources(EventTriggers.onClick())
                }
            }
        },
        code = """
            GetData(
                trigger = EventTriggers.onClick(),
                readings = { reading(screenPlainData(), singleAccessMode("city")) },
                events = {
                    UpdateTiles(trigger = EventTriggers.onStart(), updates = { update("status", inlineTileUpdateData("text" to "Loading")) })
                    UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", mappedIncomingTileUpdateData("text" to "<||>")) })
                    UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("status", inlineTileUpdateData("text" to "Not found")) })
                }
            )
        """.trimIndent()
    ),
)

private fun TileSchemaBuilderScope.triggerProbe(label: String, key: String) {
    editButton(label, tonal = false) {
        GetData(
            trigger = EventTriggers.onClick(),
            readings = { reading(screenPlainData(), singleAccessMode(key)) },
            events = {
                setText(EventTriggers.onStart(), "gdg_start", "onStart: fired")
                setText(EventTriggers.onStart(), "gdg_success", "onSuccess: not fired")
                setText(EventTriggers.onStart(), "gdg_failure", "onFailure: not fired")
                setTextFromIncoming(EventTriggers.onSuccess(), "gdg_success", "onSuccess: <||>")
                setTextFromIncoming(EventTriggers.onFailure(), "gdg_failure", "onFailure: <||>")
            }
        )
    }
}

private fun requiredFieldsUseCase() = ShowroomUseCase(
    title = "Require every field before submitting",
    scenario = "A form must not be sent with an empty field. The submit button reads both fields with one GetData. An empty field exposes nothing, so the reading fails and onFailure explains what is missing. Only when both have text does onSuccess fire, with the values in reading order.",
    code = """
        GetData(
            trigger = EventTriggers.onClick(),
            readings = {
                reading(tile("name", "value"), singleAccessMode("name"))
                reading(tile("email", "value"), singleAccessMode("email"))
            },
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onSuccess(),
                    updates = { update("status", mappedIncomingTileUpdateData("text" to "Sending <||>")) }
                )
                UpdateTiles(
                    trigger = EventTriggers.onFailure(),
                    updates = { update("status", inlineTileUpdateData("text" to "Fill in every field")) }
                )
            }
        )
    """,
    demo = {
        TextField(id = "gdu_name", label = "Name", style = editFull)
        TextField(id = "gdu_email", label = "Email", style = editFull)
        SimpleText(id = "gdu_status", text = "Nothing sent yet", typography = typographyBodyMedium(), style = editFull)
        editButtons {
            editButton("Submit") {
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = {
                        reading(tile("gdu_name", "value"), singleAccessMode("name"))
                        reading(tile("gdu_email", "value"), singleAccessMode("email"))
                    },
                    events = {
                        setTextFromIncoming(EventTriggers.onSuccess(), "gdu_status", "Sending <||>")
                        setText(EventTriggers.onFailure(), "gdu_status", "Fill in every field")
                    }
                )
            }
        }
    }
)

private fun savedNameUseCase() = ShowroomUseCase(
    title = "Remember a name between visits",
    scenario = "A name typed in a field is saved in the local database. A later read, even after the page or the app was closed and opened again, finds it and greets the user. The write takes the text from a GetData on the field, and the greeting is a GetData on the database.",
    code = """
        GetData(
            trigger = EventTriggers.onClick(),
            readings = { reading(tile("name", "value"), singleAccessMode("name")) },
            events = {
                UpdateData(
                    trigger = EventTriggers.onSuccess(),
                    updates = { update(segmentedDataBase("profile"), explicitIncomingUpdateData("name")) }
                )
            }
        )

        GetData(
            trigger = EventTriggers.onDisplay(),
            readings = { reading(segmentedDataBase("profile"), singleAccessMode("name")) },
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onSuccess(),
                    updates = { update("greeting", mappedIncomingTileUpdateData("text" to "Welcome back, <||>")) }
                )
            }
        )
    """,
    demo = {
        TextField(id = "gdn_name", label = "Your name", style = editFull)
        SimpleText(id = "gdn_greeting", text = "Nobody saved yet", typography = typographyBodyMedium(), style = editFull)
        editButtons {
            editButton("Save the name") {
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(tile("gdn_name", "value"), singleAccessMode("name")) },
                    events = {
                        UpdateData(
                            trigger = EventTriggers.onSuccess(),
                            updates = { update(segmentedDataBase("gdn_profile"), explicitIncomingUpdateData("name")) },
                            events = { setText(EventTriggers.onSuccess(), "gdn_greeting", "Saved") }
                        )
                        setText(EventTriggers.onFailure(), "gdn_greeting", "Type a name first")
                    }
                )
            }
            editButton("Greet", tonal = false) {
                GetData(
                    trigger = EventTriggers.onClick(),
                    readings = { reading(segmentedDataBase("gdn_profile"), singleAccessMode("name")) },
                    events = {
                        setTextFromIncoming(EventTriggers.onSuccess(), "gdn_greeting", "Welcome back, <||>")
                        setText(EventTriggers.onFailure(), "gdn_greeting", "Nobody saved yet")
                    }
                )
            }
            editButton("Forget", tonal = false) {
                RemoveData(
                    trigger = EventTriggers.onClick(),
                    deletions = { addDeletion(segmentedDataBase("gdn_profile"), AccessModeSchema.Full) },
                    events = { setText(EventTriggers.onSuccess(), "gdn_greeting", "Nobody saved yet") }
                )
            }
        }
    }
)
