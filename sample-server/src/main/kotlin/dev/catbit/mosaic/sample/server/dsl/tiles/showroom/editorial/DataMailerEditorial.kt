package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.data.tile
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.CheckForReceivedData
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.data.SendData
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.inputs.TextField
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun dataMailerEventsEditorial() = mapOf(
    "SendData" to sendDataEditorial(),
    "CheckForReceivedData" to checkForReceivedDataEditorial(),
)

private fun TileSchemaBuilderScope.sendButton(prefix: String, key: String, label: String, value: Any?) {
    editButton(label) {
        SendData(
            trigger = EventTriggers.onClick(),
            dataKey = key,
            data = value,
            events = editOutcome(prefix, success = "Sent ${label.removePrefix("Send ")} under $key")
        )
    }
}

private fun TileSchemaBuilderScope.readButton(prefix: String, key: String, label: String = "Read $key") {
    editButton(label, tonal = false) {
        CheckForReceivedData(
            trigger = EventTriggers.onClick(),
            dataKey = key,
            events = {
                setTextFromIncoming(EventTriggers.onDataReceived(), "${prefix}_result", "$key holds: <||>")
                setText(EventTriggers.onFailure(), "${prefix}_result", "$key is empty")
            }
        )
    }
}

private fun TileSchemaBuilderScope.clearButton(prefix: String, keys: List<String>) {
    editButton("Empty the mailbox", tonal = false) {
        keys.forEach { key ->
            CheckForReceivedData(trigger = EventTriggers.onClick(), dataKey = key)
        }
        setText(EventTriggers.onClick(), "${prefix}_result", "Nothing sent yet")
    }
}

private fun sendDataEditorial() = ShowroomEditorial(
    summary = "Puts a value in the app-wide mailbox under a key, where CheckForReceivedData can pick it up later, from any screen.",
    overview = "SendData writes one value into the DataMailer under dataKey. The mailbox lives as long as the app does and is shared by every screen, so it is the way to hand a value to a screen that has not been built yet, without putting it in the navigation arguments.\n\n" +
        "Sending again under the same key overwrites the previous value, whether or not anyone read it. The value to send is the literal data when given, otherwise the incomingData of the chain. If both are missing there is nothing to send and onFailure fires.",
    use = listOf(
        "A screen has to hand a result to the screen that opens next, or to the one that gets back to, such as a picked address or a chosen filter.",
        "A value produced in one chain has to be read later by a chain that has no link to it.",
    ),
    avoid = listOf(
        "The value has to survive a restart: the mailbox is not persisted. Use a local database.",
        "The value has to be read more than once: a read removes it. Use the application or screen data holders.",
        "Several readers need the same value: the first one to read takes it away.",
    ),
    mainDemo = {
        editResult("sdm")
        editButtons {
            sendButton("sdm", "sd_main", "Send first", "first")
            sendButton("sdm", "sd_main", "Send second", "second")
            readButton("sdm", "sd_main")
            clearButton("sdm", listOf("sd_main"))
        }
    },
    replacesVariations = true,
    propertyGuide = sendDataGuides(),
    useCases = listOf(pickedPlanUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onSuccess fires after the value is stored, with no data. onFailure fires when data is null and the chain carries no incomingData; the error is logged and no data is passed."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "The mailbox is one for the whole app. Two parts of the app using the same key overwrite each other, so give keys a name that says who owns them."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "After a restart or a page reload the mailbox is empty. Screens that reload and run their initial events again are what fill it back."
        ),
    ),
    related = listOf(
        eventRelation("CheckForReceivedData", "Take the value out"),
        eventRelation("GetData", "Read the value to send"),
        eventRelation("UpdateData", "Keep a value that is read many times"),
        eventRelation("Navigate", "Usually sent just before navigating"),
    ),
)

private fun sendDataGuides() = listOf(
    ShowroomPropertyGuide(
        name = "dataKey",
        signature = "String · required · the name of the slot in the mailbox",
        description = "The key the value is stored under. Only a CheckForReceivedData with the same key reads it.",
        points = listOf(
            "Keys are independent: a value under one key does not touch another.",
            "Sending again under a key that still holds a value replaces it. The first value is lost.",
            "Keys are compared as they are written, so Key and key are different slots.",
        ),
        demo = {
            editResult("sdk")
            editButtons {
                sendButton("sdk", "sdk_a", "Send A", "value A")
                sendButton("sdk", "sdk_b", "Send B", "value B")
                sendButton("sdk", "sdk_a", "Send A again", "value A, newer")
                readButton("sdk", "sdk_a")
                readButton("sdk", "sdk_b")
                readButton("sdk", "SDK_A", label = "Read SDK_A (other case)")
                clearButton("sdk", listOf("sdk_a", "sdk_b"))
            }
        },
        code = """
            SendData(trigger = EventTriggers.onClick(), dataKey = "pickedAddress", data = "Rua A, 10")
            SendData(trigger = EventTriggers.onClick(), dataKey = "pickedAddress", data = "Rua B, 20")
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "data",
        signature = "AnySerializable? · null · the literal value to send",
        description = "The value placed in the mailbox. It can be text, a number, a boolean, a list or a map, and it arrives with the same type at the reader. When it is null, the incomingData of the chain is sent instead.",
        points = listOf(
            "A false, a 0 and an empty text are values like any other and are sent.",
            "A literal value wins over the incomingData: when both exist, the incomingData is ignored.",
            "With data null and no incomingData, nothing is stored and onFailure fires.",
        ),
        demo = {
            editResult("sdd")
            editButtons {
                sendButton("sdd", "sdd_v", "Send 0", 0)
                sendButton("sdd", "sdd_v", "Send false", false)
                sendButton("sdd", "sdd_v", "Send an empty text", "")
                sendButton("sdd", "sdd_v", "Send a list", listOf("a", "b"))
                editButton("Send nothing", tonal = false) {
                    SendData(
                        trigger = EventTriggers.onClick(),
                        dataKey = "sdd_v",
                        events = editOutcome("sdd", success = "onSuccess", failure = "onFailure: no data and no incomingData")
                    )
                }
                readButton("sdd", "sdd_v")
                clearButton("sdd", listOf("sdd_v"))
            }
        },
        code = """
            SendData(trigger = EventTriggers.onClick(), dataKey = "k", data = 0)
            SendData(trigger = EventTriggers.onClick(), dataKey = "k", data = false)
            SendData(trigger = EventTriggers.onClick(), dataKey = "k", data = listOf("a", "b"))
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "incomingData",
        signature = "What the previous event passed · used when data is null",
        description = "When data is not set, SendData sends whatever the chain carries. This is how a value that was just read, typed or computed is handed over without writing it into the event.",
        points = listOf(
            "Here GetData reads the text field and passes the text down; SendData stores it.",
            "A blank field makes GetData fail, so SendData never runs and the mailbox is left alone.",
            "With a literal data set, the text the chain carries is ignored: the literal is what the mailbox receives.",
        ),
        demo = {
            TextField(id = "sdi_field", label = "Message to send", style = editFull)
            editResult("sdi")
            editButtons {
                editButton("Send the text") {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(dataSource = tile("sdi_field", "value"), accessMode = singleAccessMode("value")) },
                        events = {
                            SendData(
                                trigger = EventTriggers.onSuccess(),
                                dataKey = "sdi_key",
                                events = editOutcome("sdi", success = "Sent the text")
                            )
                            setText(EventTriggers.onFailure(), "sdi_result", "Nothing to send: the field is empty")
                        }
                    )
                }
                editButton("Send a literal instead", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(dataSource = tile("sdi_field", "value"), accessMode = singleAccessMode("value")) },
                        events = {
                            SendData(
                                trigger = EventTriggers.onSuccess(),
                                dataKey = "sdi_key",
                                data = "literal wins",
                                events = editOutcome("sdi", success = "Sent the literal, not the text")
                            )
                        }
                    )
                }
                readButton("sdi", "sdi_key")
                clearButton("sdi", listOf("sdi_key"))
            }
        },
        code = """
            GetData(
                trigger = EventTriggers.onClick(),
                readings = { reading(dataSource = tile("field", "value"), accessMode = singleAccessMode("value")) },
                events = {
                    SendData(trigger = EventTriggers.onSuccess(), dataKey = "message")
                }
            )
        """.trimIndent()
    ),
)

private fun pickedPlanUseCase() = ShowroomUseCase(
    title = "Hand a choice to the next screen",
    scenario = "A plan picker sends the chosen plan under a key and then navigates. The checkout screen, built later, reads the key when it shows and fills its summary. Neither screen knows the other. Here both sides are on this page: picking sends, and Open checkout reads.",
    code = """
        SendData(trigger = EventTriggers.onClick(), dataKey = "plan", data = "Pro")

        CheckForReceivedData(
            trigger = EventTriggers.onDisplay(),
            dataKey = "plan",
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onDataReceived(),
                    updates = { update("summary", mappedIncomingTileUpdateData("text" to "Plan: <||>")) }
                )
            }
        )
    """,
    demo = {
        SimpleText(id = "pp_summary", text = "Checkout: no plan chosen", typography = typographyBodyMedium(), style = editFull)
        editButtons {
            listOf("Basic", "Pro", "Team").forEach { plan ->
                editButton("Choose $plan") {
                    SendData(trigger = EventTriggers.onClick(), dataKey = "pp_plan", data = plan)
                }
            }
            editButton("Open checkout", tonal = false) {
                CheckForReceivedData(
                    trigger = EventTriggers.onClick(),
                    dataKey = "pp_plan",
                    events = {
                        setTextFromIncoming(EventTriggers.onDataReceived(), "pp_summary", "Checkout: plan <||>")
                        setText(EventTriggers.onFailure(), "pp_summary", "Checkout: no plan chosen")
                    }
                )
            }
        }
    }
)

private fun checkForReceivedDataEditorial() = ShowroomEditorial(
    summary = "Takes a value out of the app-wide mailbox and branches on whether there was one.",
    overview = "CheckForReceivedData looks under dataKey in the DataMailer. If a value is there, it removes it and fires onDataReceived and then onSuccess, both carrying the value. If the slot is empty, it fires onFailure with no data.\n\n" +
        "The read is destructive: it is a one-shot mailbox. A second read of the same key finds nothing until someone sends again. That is what makes it safe to run on every display of a screen: the value is handled once.",
    use = listOf(
        "A screen has to pick up what another screen left for it, usually on its onDisplay.",
        "A chain has to run something only when a value was handed over.",
    ),
    avoid = listOf(
        "The value has to be read again later: the first read removes it. Keep it in the application or screen data instead.",
        "The value has to survive a restart: the mailbox is not persisted.",
    ),
    mainDemo = {
        editResult("cfm")
        editButtons {
            sendButton("cfm", "cf_main", "Send a message", "hello")
            readButton("cfm", "cf_main")
            clearButton("cfm", listOf("cf_main"))
        }
    },
    replacesVariations = true,
    propertyGuide = checkGuides2(),
    useCases = listOf(welcomeBannerUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "onDataReceived and onSuccess both fire when there is a value, in that order, with the same value. Attach the follow-up to either. onFailure fires only when the slot is empty, with no data."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "incomingData is not used. The key is the only input."
        ),
    ),
    related = listOf(
        eventRelation("SendData", "Put the value in"),
        eventRelation("UpdateTiles", "Show what arrived"),
        eventRelation("GetData", "Read a value that stays"),
    ),
)

private fun checkGuides2() = listOf(
    ShowroomPropertyGuide(
        name = "dataKey",
        signature = "String · required · the slot to read",
        description = "The key to take. The slot is emptied by the read.",
        points = listOf(
            "A key that was never sent, or already read, fires onFailure.",
            "Reading twice in a row: the first finds the value, the second finds nothing.",
            "Sent twice before the read: the read finds only the latest value.",
        ),
        demo = {
            editResult("cfk")
            editButtons {
                sendButton("cfk", "cfk_a", "Send first", "first")
                sendButton("cfk", "cfk_a", "Send second", "second")
                readButton("cfk", "cfk_a")
                readButton("cfk", "cfk_never", label = "Read a key never sent")
                clearButton("cfk", listOf("cfk_a"))
            }
        },
        code = """
            CheckForReceivedData(
                trigger = EventTriggers.onClick(),
                dataKey = "message",
                events = {
                    UpdateTiles(
                        trigger = EventTriggers.onDataReceived(),
                        updates = { update("label", mappedIncomingTileUpdateData("text" to "<||>")) }
                    )
                    UpdateTiles(
                        trigger = EventTriggers.onFailure(),
                        updates = { update("label", inlineTileUpdateData("text" to "Mailbox empty")) }
                    )
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "onDataReceived and onSuccess",
        signature = "Two triggers for the same moment",
        description = "When the slot had a value, the event fires onDataReceived and then onSuccess, each with the value as incomingData. They are the same moment under two names, so one chain can use the one that reads better. Here each trigger writes its own line.",
        points = listOf(
            "The value keeps its type: a number arrives as a number, a list as a list.",
            "A false, a 0 and an empty text are values, and fire both triggers.",
        ),
        demo = {
            SimpleText(id = "cft_received", text = "onDataReceived: not fired", typography = typographyBodyMedium(), style = editFull)
            SimpleText(id = "cft_success", text = "onSuccess: not fired", typography = typographyBodyMedium(), style = editFull)
            SimpleText(id = "cft_failure", text = "onFailure: not fired", typography = typographyBodyMedium(), style = editFull)
            editButtons {
                editButton("Send 0") { SendData(trigger = EventTriggers.onClick(), dataKey = "cft_v", data = 0) }
                editButton("Send false") { SendData(trigger = EventTriggers.onClick(), dataKey = "cft_v", data = false) }
                editButton("Send a list") { SendData(trigger = EventTriggers.onClick(), dataKey = "cft_v", data = listOf("a", "b")) }
                editButton("Read", tonal = false) {
                    CheckForReceivedData(
                        trigger = EventTriggers.onClick(),
                        dataKey = "cft_v",
                        events = {
                            setTextFromIncoming(EventTriggers.onDataReceived(), "cft_received", "onDataReceived: <||>")
                            setTextFromIncoming(EventTriggers.onSuccess(), "cft_success", "onSuccess: <||>")
                            setText(EventTriggers.onFailure(), "cft_failure", "onFailure: the mailbox was empty")
                        }
                    )
                }
                editButton("Reset", tonal = false) {
                    CheckForReceivedData(trigger = EventTriggers.onClick(), dataKey = "cft_v")
                    setText(EventTriggers.onClick(), "cft_received", "onDataReceived: not fired")
                    setText(EventTriggers.onClick(), "cft_success", "onSuccess: not fired")
                    setText(EventTriggers.onClick(), "cft_failure", "onFailure: not fired")
                }
            }
        },
        code = """
            CheckForReceivedData(
                trigger = EventTriggers.onDisplay(),
                dataKey = "value",
                events = {
                    UpdateTiles(
                        trigger = EventTriggers.onDataReceived(),
                        updates = { update("label", mappedIncomingTileUpdateData("text" to "<||>")) }
                    )
                    UpdateTiles(
                        trigger = EventTriggers.onFailure(),
                        updates = { update("label", inlineTileUpdateData("text" to "Nothing was sent")) }
                    )
                }
            )
        """.trimIndent()
    ),
)

private fun welcomeBannerUseCase() = ShowroomUseCase(
    title = "Show a banner once",
    scenario = "After an action on another screen, a message is left in the mailbox. The home screen checks for it when it shows, displays the banner if there is one, and because the read removes it, the banner does not come back the next time the screen shows.",
    code = """
        CheckForReceivedData(
            trigger = EventTriggers.onDisplay(),
            dataKey = "flash",
            events = {
                UpdateTiles(
                    trigger = EventTriggers.onDataReceived(),
                    updates = {
                        update("banner", mappedIncomingTileUpdateData("text" to "<||>"))
                        update("banner", inlineTileUpdateData("visibility" to "VISIBLE"))
                    }
                )
            }
        )
    """,
    demo = {
        SimpleText(id = "wb_banner", text = "No message", typography = typographyBodyMedium(), style = editFull)
        editButtons {
            editButton("Leave a message") {
                SendData(trigger = EventTriggers.onClick(), dataKey = "wb_flash", data = "Profile saved")
            }
            editButton("Show the screen", tonal = false) {
                CheckForReceivedData(
                    trigger = EventTriggers.onClick(),
                    dataKey = "wb_flash",
                    events = {
                        setTextFromIncoming(EventTriggers.onDataReceived(), "wb_banner", "Banner: <||>")
                        setText(EventTriggers.onFailure(), "wb_banner", "No message")
                    }
                )
            }
        }
    }
)
