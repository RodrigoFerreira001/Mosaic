package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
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
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.data.ProcessData
import dev.catbit.mosaic.server.builder.event.builders.data.TransformData
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

internal fun dataTransformEventsEditorial() = mapOf(
    "TransformData" to transformDataEditorial(),
    "ProcessData" to processDataEditorial(),
)

private val tdOrder = mapOf(
    "user" to mapOf("name" to "Ana", "city" to "Lisbon"),
    "items" to listOf(
        mapOf("name" to "Tea", "price" to 3),
        mapOf("name" to "Coffee", "price" to 4),
    ),
    "count" to 2,
    "paid" to true,
)

private fun TileSchemaBuilderScope.transformButton(
    prefix: String,
    label: String,
    template: Any,
    applyPerItem: Boolean = false,
    tonal: Boolean = false,
    items: Boolean = false,
) {
    editButton(label, tonal) {
        GetData(
            trigger = EventTriggers.onClick(),
            readings = {
                if (items) reading(inlineData(tdOrder), singleAccessMode("items"))
                else reading(inlineData(tdOrder), fullAccessMode())
            },
            events = {
                TransformData(
                    trigger = EventTriggers.onSuccess(),
                    template = template,
                    applyPerItem = applyPerItem,
                    events = {
                        setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_result", "$label: <||>")
                        setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "$label failed: <||>")
                    }
                )
            }
        )
    }
}

private fun transformDataEditorial() = ShowroomEditorial(
    summary = "Rewrites the value flowing through the chain into a new shape, with no round trip.",
    overview = "TransformData takes the incomingData, applies a template to it and passes the result down. The template is any literal value: text, a map, a list. Wherever a string in it holds a placeholder such as <|user.name|>, the placeholder is replaced by the matching part of the incomingData.\n\n" +
        "It is how a payload from a network response or a read becomes what the next event expects: a text for a tile, the body of a request, an event to run. It never changes the incoming value itself; the result is a new value.",
    use = listOf(
        "The next event needs a different shape than what arrived, such as a request body built from a form.",
        "Part of a response has to be shown as text, with surrounding words.",
        "Every item of a list has to be reshaped before it is shown or sent.",
        "An event has to be assembled from data and run with ProcessData.",
    ),
    avoid = listOf(
        "You need conditions, arithmetic or comparisons: use EvaluateData.",
        "You only want to put a value in a tile: UpdateTiles already accepts mapped incoming data with the same placeholders.",
        "The logic needs the platform: use ProcessData with your own processor.",
    ),
    mainDemo = {
        editResult("tdm")
        editButtons {
            transformButton("tdm", "Greeting", "Hello <|user.name|> from <|user.city|>", tonal = true)
            transformButton("tdm", "Rebuild as a map", mapOf("customer" to "<|user.name|>", "total" to "<|count|>"))
            transformButton("tdm", "Whole value", "<||>")
        }
    },
    replacesVariations = true,
    propertyGuide = transformDataGuides(),
    useCases = listOf(requestBodyUseCase(), receiptUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess carries the transformed value. onFailure carries the exception and the error is logged. The most common cause is a path that does not exist in the incomingData."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "A path that is missing from the data fails the whole event. A text that mixes a placeholder with other words also fails when the placeholder resolves to null."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.TIP,
            "UpdateTiles with mappedIncomingTileUpdateData uses the same placeholders. When the result only goes into a tile, skip TransformData."
        ),
    ),
    related = listOf(
        eventRelation("EvaluateData", "Compute values and conditions"),
        eventRelation("ProcessData", "Run a value on the client"),
        eventRelation("GetData", "Produce the incoming value"),
        eventRelation("UpdateTiles", "Show a value, with the same placeholders"),
    ),
)

private fun transformDataGuides() = listOf(
    ShowroomPropertyGuide(
        name = "template",
        signature = "AnySerializable · required · the shape of the result",
        description = "Any literal value. Strings are scanned for placeholders. A map is rebuilt with the same keys and each value transformed. A list is transformed item by item. A number, boolean or null is returned as it is.",
        points = listOf(
            "A string without placeholders is returned unchanged.",
            "Map keys are never transformed, only values, and nesting is followed all the way down.",
        ),
        demo = {
            editResult("tdt")
            editButtons {
                transformButton("tdt", "Plain text", "Order received", tonal = true)
                transformButton("tdt", "A number", 42)
                transformButton("tdt", "A map", mapOf("who" to "<|user.name|>", "where" to mapOf("city" to "<|user.city|>")))
                transformButton("tdt", "A list", listOf("<|user.name|>", "<|count|>", "fixed"))
                transformButton("tdt", "Nothing to replace", mapOf("a" to 1, "b" to listOf(true, "x")))
            }
        },
        code = """
            TransformData(
                trigger = EventTriggers.onSuccess(),
                template = mapOf(
                    "who" to "<|user.name|>",
                    "where" to mapOf("city" to "<|user.city|>")
                )
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "placeholders",
        signature = "<|path|> raw · </path/> text · path with dots and [index]",
        description = "A placeholder names a part of the incomingData. An empty path means the whole value. Dots go into maps, and [n] picks an item of a list, counting from zero.",
        reference = listOf(
            ShowroomProperty("<||>", "raw", "", "The whole incomingData, with its own type."),
            ShowroomProperty("<|user.name|>", "raw", "", "A key of a map inside a map."),
            ShowroomProperty("<|items[1].name|>", "raw", "", "The name of the second item of a list."),
            ShowroomProperty("</count/>", "text", "", "Same path rules, but the result is always converted to a string, even when it is the whole template."),
            ShowroomProperty("Hello <|user.name|>", "mixed", "", "A placeholder inside other text. The result is always a string."),
        ),
        referenceHeaders = Triple("Placeholder", "Kind", "What it gives"),
        points = listOf(
            "A raw placeholder that is the entire template keeps the native type: a number stays a number, a map stays a map.",
            "A text placeholder, written with slashes, always turns the value into a string. Use it when the destination wants a string and the value is not one.",
            "Both forms behave the same inside other text. Mixed delimiters such as <|path/> are not placeholders and are left as they are.",
            "The demos print every result as text, so a raw number and a text number look the same there. The difference shows when the value feeds something typed, such as a number in a request body.",
        ),
        demo = {
            editResult("tdp")
            editButtons {
                transformButton("tdp", "Whole value", "<||>", tonal = true)
                transformButton("tdp", "Nested key", "<|user.name|>")
                transformButton("tdp", "List item", "<|items[1].name|>")
                transformButton("tdp", "Raw number", "<|count|>")
                transformButton("tdp", "Text number", "</count/>")
                transformButton("tdp", "Inside text", "Total: <|count|> items for <|user.name|>")
                transformButton("tdp", "Mixed delimiters", "<|user.name/>")
            }
        },
        code = """
            TransformData(trigger = EventTriggers.onSuccess(), template = "<||>")
            TransformData(trigger = EventTriggers.onSuccess(), template = "<|items[1].name|>")
            TransformData(trigger = EventTriggers.onSuccess(), template = "</count/>")
            TransformData(trigger = EventTriggers.onSuccess(), template = "Total: <|count|> items")
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "placeholders: when the path is wrong",
        signature = "onFailure with the exception",
        description = "A path that cannot be followed fails the event. The exception says why.",
        reference = listOf(
            ShowroomProperty("A key that is not in the map", "NoSuchElementException", "", "Key 'x' not found in map."),
            ShowroomProperty("A key step on something that is not a map", "IllegalArgumentException", "", "Expected a Map for key 'x'."),
            ShowroomProperty("An index step on something that is not a list", "IllegalArgumentException", "", "Expected a List for index [n]."),
            ShowroomProperty("An index past the end", "IndexOutOfBoundsException", "", "Index n out of bounds for list of size m."),
            ShowroomProperty("An index that is not a number", "IllegalArgumentException", "", "Invalid array index."),
            ShowroomProperty("Inside text, a value that is null", "IllegalArgumentException", "", "Path resolved to null in mixed-content string."),
        ),
        referenceHeaders = Triple("Situation", "Exception", "Message"),
        demo = {
            editResult("tdw")
            editButtons {
                transformButton("tdw", "Missing key", "<|user.phone|>", tonal = true)
                transformButton("tdw", "Key on a text", "<|user.name.first|>")
                transformButton("tdw", "Index on a map", "<|user[0]|>")
                transformButton("tdw", "Index past the end", "<|items[5].name|>")
                transformButton("tdw", "Bad index", "<|items[x]|>")
            }
        },
        code = """
            TransformData(
                trigger = EventTriggers.onSuccess(),
                template = "<|user.phone|>",
                events = { DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "The data has no phone") }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "applyPerItem",
        signature = "Boolean · false · transform a list item by item",
        description = "With false, the template is applied once to the whole incomingData. With true and an incomingData that is a list, the template is applied to each item on its own, and the result is the list of the outcomes, in order.",
        points = listOf(
            "Inside the template, <||> is now the item and <|name|> a field of the item.",
            "An empty list gives an empty list.",
            "When the incomingData is not a list the flag is ignored and the value is transformed as a whole.",
        ),
        demo = {
            editResult("tdi")
            editButtons {
                transformButton("tdi", "Per item", "<|name|> costs <|price|>", applyPerItem = true, tonal = true, items = true)
                transformButton("tdi", "Whole list", "<|[0].name|> and <|[1].name|>", items = true)
                transformButton("tdi", "Per item, to maps", mapOf("label" to "<|name|>"), applyPerItem = true, items = true)
                transformButton("tdi", "Not a list", "<|user.name|>", applyPerItem = true)
            }
        },
        code = """
            TransformData(
                trigger = EventTriggers.onSuccess(),
                template = "<|name|> costs <|price|>",
                applyPerItem = true
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "eventTemplate",
        signature = "block · alternative to template · build the template with the event DSL",
        description = "A second form of TransformData takes eventTemplate, a block that declares events, instead of a literal. The declared events become the template, so the result is an event assembled from the incomingData. A single declared event is the template itself, several are kept as a list.",
        points = listOf(
            "Placeholders inside the event's text fields are resolved like in any template.",
            "The result is a serialized event. ProcessData with EVENT_RUNNER is what runs it.",
        ),
        demo = {
            editResult("tde")
            editButtons {
                editButton("Build a snackbar event") {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData(tdOrder), fullAccessMode()) },
                        events = {
                            TransformData(
                                trigger = EventTriggers.onSuccess(),
                                eventTemplate = {
                                    DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Thanks <|user.name|>")
                                },
                                events = {
                                    setTextFromIncoming(EventTriggers.onSuccess(), "tde_result", "Built: <||>")
                                    setTextFromIncoming(EventTriggers.onFailure(), "tde_result", "Failed: <||>")
                                }
                            )
                        }
                    )
                }
            }
        },
        code = """
            TransformData(
                trigger = EventTriggers.onSuccess(),
                eventTemplate = {
                    DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Thanks <|user.name|>")
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess and onFailure",
        signature = "Two triggers",
        description = "onSuccess carries the transformed value. onFailure carries the exception.",
        points = listOf(
            "When there is no incomingData, a template of <||> gives null and still succeeds, while a template with placeholders in other text fails.",
        ),
        demo = {
            editResult("tdg")
            editButtons {
                transformButton("tdg", "Succeeds", "<|user.name|>", tonal = true)
                transformButton("tdg", "Fails", "<|nope|>")
                editButton("No incoming data, whole value", tonal = false) {
                    TransformData(
                        trigger = EventTriggers.onClick(),
                        template = "<||>",
                        events = {
                            setText(EventTriggers.onSuccess(), "tdg_result", "onSuccess, the result is null")
                            setText(EventTriggers.onFailure(), "tdg_result", "onFailure")
                        }
                    )
                }
                editButton("No incoming data, inside text", tonal = false) {
                    TransformData(
                        trigger = EventTriggers.onClick(),
                        template = "Hello <||>",
                        events = {
                            setText(EventTriggers.onSuccess(), "tdg_result", "onSuccess")
                            setText(EventTriggers.onFailure(), "tdg_result", "onFailure")
                        }
                    )
                }
            }
        },
        code = """
            TransformData(
                trigger = EventTriggers.onSuccess(),
                template = "<|user.name|>",
                events = {
                    UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("who", mappedIncomingTileUpdateData("text" to "<||>")) })
                    DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Could not read the data")
                }
            )
        """.trimIndent()
    ),
)

private fun requestBodyUseCase() = ShowroomUseCase(
    title = "Build a request body from what was read",
    scenario = "A read gives a nested order. The next step needs a flat body with other names. TransformData rewrites it in one step, keeping numbers as numbers, and the result is ready to hand to the next event.",
    code = """
        GetData(
            trigger = EventTriggers.onClick(),
            readings = { reading(screenPlainData(), fullAccessMode()) },
            events = {
                TransformData(
                    trigger = EventTriggers.onSuccess(),
                    template = mapOf(
                        "customer" to "<|user.name|>",
                        "city" to "<|user.city|>",
                        "quantity" to "<|count|>"
                    )
                )
            }
        )
    """,
    demo = {
        editResult("tdu1")
        editButtons {
            transformButton(
                "tdu1", "Build the body",
                mapOf("customer" to "<|user.name|>", "city" to "<|user.city|>", "quantity" to "<|count|>"),
                tonal = true
            )
        }
    }
)

private fun receiptUseCase() = ShowroomUseCase(
    title = "Turn a list into receipt lines",
    scenario = "An order has a list of items. With applyPerItem each one becomes a line of text, in order. The list of lines can then be shown, joined or sent.",
    code = """
        TransformData(
            trigger = EventTriggers.onSuccess(),
            template = "<|name|>: <|price|>",
            applyPerItem = true
        )
    """,
    demo = {
        editResult("tdu2")
        editButtons {
            transformButton("tdu2", "Receipt lines", "<|name|>: <|price|>", applyPerItem = true, tonal = true, items = true)
        }
    }
)

private fun processDataEditorial() = ShowroomEditorial(
    summary = "Hands the incoming value to a processor registered on the client.",
    overview = "ProcessData passes the incomingData to a DataProcessor, found by the id given in processWith. What the processor does is up to it: the framework only delivers the value and reports whether it worked.\n\n" +
        "The framework registers one processor, EVENT_RUNNER, which treats the value as a serialized event, or a list of them, and runs it right away. This is how an event that arrives as data, from a response or a push, gets executed. Apps can register their own processors for logic the DSL cannot express.",
    use = listOf(
        "The server sends an event inside a response and it has to run, such as the next step of a flow.",
        "A native capability or custom logic has to receive a value, through a processor of your own.",
    ),
    avoid = listOf(
        "The value only has to be reshaped: use TransformData.",
        "The server already knows which event to run: declare it as a child event.",
        "Nothing is registered under the id you pass: the event always fails.",
    ),
    mainDemo = {
        editResult("pdm")
        editButtons {
            processEventButton("pdm", "Run a delivered event", tonal = true)
        }
    },
    replacesVariations = true,
    propertyGuide = processDataGuides(),
    useCases = listOf(deliveredEventUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess carries no data. onFailure carries the Throwable only when the processor itself failed. A missing incomingData, or no processor under processWith, fires onFailure with no data."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "Two processors with the same id: only one of them is reachable, and which one is up to Koin. Keep ids unique."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "EVENT_RUNNER accepts a value that is neither an object nor a list of objects, does nothing with it and the event still succeeds."
        ),
    ),
    related = listOf(
        eventRelation("TransformData", "Build the event or reshape the value"),
        eventRelation("RunEvents", "Run events declared in the screen"),
        eventRelation("GetData", "Produce the incoming value"),
    ),
)

private fun TileSchemaBuilderScope.processEventButton(prefix: String, label: String, tonal: Boolean = false) {
    editButton(label, tonal) {
        GetData(
            trigger = EventTriggers.onClick(),
            readings = { reading(inlineData(tdOrder), fullAccessMode()) },
            events = {
                TransformData(
                    trigger = EventTriggers.onSuccess(),
                    eventTemplate = {
                        DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Delivered for <|user.name|>")
                    },
                    events = {
                        ProcessData(
                            trigger = EventTriggers.onSuccess(),
                            processWith = "EVENT_RUNNER",
                            events = editOutcome(prefix, success = "$label: onSuccess", failure = "$label: onFailure")
                        )
                    }
                )
            }
        )
    }
}

private fun processDataGuides() = listOf(
    ShowroomPropertyGuide(
        name = "processWith",
        signature = "String · required · id of the processor",
        description = "Names the DataProcessor to use. The runner looks through every processor registered in the app and takes the first whose id matches.",
        points = listOf(
            "EVENT_RUNNER is the only id the framework registers.",
            "An id that nobody registered fires onFailure, with no data.",
            "The comparison is exact: EVENT_RUNNER and event_runner are different ids.",
        ),
        demo = {
            editResult("pdw")
            editButtons {
                processEventButton("pdw", "EVENT_RUNNER", tonal = true)
                editButton("Unknown id", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData(tdOrder), fullAccessMode()) },
                        events = {
                            ProcessData(
                                trigger = EventTriggers.onSuccess(),
                                processWith = "NOBODY",
                                events = editOutcome("pdw", success = "Unknown id: onSuccess", failure = "Unknown id: onFailure, no processor")
                            )
                        }
                    )
                }
                editButton("Lower case id", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData(tdOrder), fullAccessMode()) },
                        events = {
                            ProcessData(
                                trigger = EventTriggers.onSuccess(),
                                processWith = "event_runner",
                                events = editOutcome("pdw", success = "Lower case: onSuccess", failure = "Lower case: onFailure")
                            )
                        }
                    )
                }
            }
        },
        code = """
            ProcessData(
                trigger = EventTriggers.onSuccess(),
                processWith = "EVENT_RUNNER"
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "incomingData",
        signature = "Required · what the processor receives",
        description = "ProcessData has no field for the value. It uses the incomingData of the event that triggered it. EVENT_RUNNER expects it to be a serialized event, as a map, or a list of such maps.",
        points = listOf(
            "Without incomingData the event fails before looking for the processor.",
            "A map that is not a valid event makes EVENT_RUNNER fail, and onFailure carries the exception.",
            "A value that is neither a map nor a list, such as a number or a text, is accepted and ignored: onSuccess fires and nothing runs.",
            "The event it decodes runs right away, as if it had been declared there. Its own trigger is not matched against anything.",
        ),
        demo = {
            editResult("pdi")
            editButtons {
                processEventButton("pdi", "A valid event", tonal = true)
                editButton("A map that is not an event", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData(tdOrder), singleAccessMode("user")) },
                        events = {
                            ProcessData(
                                trigger = EventTriggers.onSuccess(),
                                processWith = "EVENT_RUNNER",
                                events = {
                                    setText(EventTriggers.onSuccess(), "pdi_result", "Not an event: onSuccess")
                                    setTextFromIncoming(EventTriggers.onFailure(), "pdi_result", "Not an event: onFailure <||>")
                                }
                            )
                        }
                    )
                }
                editButton("A number", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData(tdOrder), singleAccessMode("count")) },
                        events = {
                            ProcessData(
                                trigger = EventTriggers.onSuccess(),
                                processWith = "EVENT_RUNNER",
                                events = editOutcome("pdi", success = "A number: onSuccess, nothing ran", failure = "A number: onFailure")
                            )
                        }
                    )
                }
                editButton("No incoming data", tonal = false) {
                    ProcessData(
                        trigger = EventTriggers.onClick(),
                        processWith = "EVENT_RUNNER",
                        events = editOutcome("pdi", success = "No data: onSuccess", failure = "No data: onFailure")
                    )
                }
            }
        },
        code = """
            TransformData(
                trigger = EventTriggers.onSuccess(),
                eventTemplate = { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Delivered") },
                events = { ProcessData(trigger = EventTriggers.onSuccess(), processWith = "EVENT_RUNNER") }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onSuccess and onFailure",
        signature = "Two triggers",
        description = "onSuccess fires when the processor returned successfully, with no data. onFailure fires when the processor failed, with the Throwable, or when the value is missing or no processor has the id, with no data.",
        demo = {
            editResult("pdg")
            editButtons {
                processEventButton("pdg", "Succeeds", tonal = true)
                editButton("Fails with no data", tonal = false) {
                    ProcessData(
                        trigger = EventTriggers.onClick(),
                        processWith = "EVENT_RUNNER",
                        events = editOutcome("pdg", success = "onSuccess", failure = "onFailure, nothing to process")
                    )
                }
            }
        },
        code = """
            ProcessData(
                trigger = EventTriggers.onSuccess(),
                processWith = "EVENT_RUNNER",
                events = { DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Could not run it") }
            )
        """.trimIndent()
    ),
)

private fun deliveredEventUseCase() = ShowroomUseCase(
    title = "Run an event the server delivered as data",
    scenario = "A response carries the next step as an event. The client does not know it in advance: it receives it as data and ProcessData runs it. Here the event is assembled from a read and shows a snackbar addressed to the user, the same way a push or a network response could carry it.",
    code = """
        GetData(
            trigger = EventTriggers.onClick(),
            readings = { reading(screenPlainData(), fullAccessMode()) },
            events = {
                TransformData(
                    trigger = EventTriggers.onSuccess(),
                    eventTemplate = {
                        DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Delivered for <|user.name|>")
                    },
                    events = {
                        ProcessData(trigger = EventTriggers.onSuccess(), processWith = "EVENT_RUNNER")
                    }
                )
            }
        )
    """,
    demo = {
        editResult("pdu")
        editButtons {
            processEventButton("pdu", "Deliver and run", tonal = true)
        }
    }
)
