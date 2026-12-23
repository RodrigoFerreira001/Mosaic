package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.BuildConfig
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomEditorial
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomPropertyGuide
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomUseCase
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.server.builder.data.inlineData
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.file.DeleteFiles
import dev.catbit.mosaic.server.builder.event.builders.file.GetFile
import dev.catbit.mosaic.server.builder.event.builders.file.ListFiles
import dev.catbit.mosaic.server.builder.event.builders.file.SaveFile
import dev.catbit.mosaic.server.builder.event.builders.file.OpenFilePicker
import dev.catbit.mosaic.server.builder.event.builders.file.fileFileType
import dev.catbit.mosaic.server.builder.event.builders.file.imageAndVideoFileType
import dev.catbit.mosaic.server.builder.event.builders.file.imageFileType
import dev.catbit.mosaic.server.builder.event.builders.file.singlePickMode
import dev.catbit.mosaic.server.builder.event.builders.file.videoFileType
import dev.catbit.mosaic.server.builder.event.builders.file.arrayOfBytes
import dev.catbit.mosaic.server.builder.event.builders.file.base64
import dev.catbit.mosaic.server.builder.event.builders.file.flowOfBytes
import dev.catbit.mosaic.server.builder.event.builders.file.mapObject
import dev.catbit.mosaic.server.builder.event.builders.file.multipleFiles
import dev.catbit.mosaic.server.builder.event.builders.file.platformFile
import dev.catbit.mosaic.server.builder.event.builders.file.singleFile
import dev.catbit.mosaic.server.builder.event.builders.networking.DownloadFileToMemory
import dev.catbit.mosaic.server.builder.event.builders.networking.UploadFile
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

internal fun fileSystemEventsEditorial() = mapOf(
    "SaveFile" to saveFileEditorial(),
    "GetFile" to getFileEditorial(),
    "DeleteFiles" to deleteFilesEditorial(),
    "ListFiles" to listFilesEditorial(),
    "OpenFilePicker" to openFilePickerEditorial(),
)

private const val DIR = "fs_demo"

private fun EventSchemaBuilderScope.noteBytes(
    note: String,
    trigger: EventTrigger = EventTriggers.onClick(),
    events: EventSchemaBuilderScope.() -> Unit
) {
    DownloadFileToMemory(trigger = trigger, url = BuildConfig.BASE_URL + "/echo?note=$note", method = httpGet(), events = events)
}

private fun EventSchemaBuilderScope.binaryBytes(trigger: EventTrigger = EventTriggers.onClick(), events: EventSchemaBuilderScope.() -> Unit) {
    DownloadFileToMemory(trigger = trigger, url = BuildConfig.BASE_URL + "/sample-file?kb=1&ms=0", method = httpGet(), events = events)
}

private fun EventSchemaBuilderScope.readNote(prefix: String, fileName: String, label: String, trigger: EventTrigger = EventTriggers.onSuccess()) {
    GetFile(
        trigger = trigger,
        fileName = fileName,
        outputType = mapObject(),
        events = {
            setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_result", "$label <|query.note|>")
            setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "GetFile onFailure · <||>")
        }
    )
}

private fun EventSchemaBuilderScope.failureShown(prefix: String, label: String = "onFailure") {
    setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "$label · <||>")
}

private fun TileSchemaBuilderScope.cleanButton(prefix: String, files: List<String>) {
    editButton("Reset", tonal = false) {
        DeleteFiles(
            trigger = EventTriggers.onClick(),
            target = multipleFiles(files),
            events = {
                setText(EventTriggers.onSuccess(), "${prefix}_result", "Nothing sent yet")
                setText(EventTriggers.onFailure(), "${prefix}_result", "Nothing sent yet")
            }
        )
    }
}

private fun EventSchemaBuilderScope.saveThenRead(
    prefix: String,
    note: String,
    fileName: String,
    overrideIfExists: Boolean,
    label: String,
    trigger: EventTrigger = EventTriggers.onClick(),
) {
    noteBytes(note, trigger) {
        SaveFile(
            trigger = EventTriggers.onSuccess(),
            fileName = fileName,
            overrideIfExists = overrideIfExists,
            events = {
                readNote(prefix, fileName, label)
                failureShown(prefix, "SaveFile onFailure")
            }
        )
    }
}

private fun saveFileEditorial() = ShowroomEditorial(
    summary = "Writes the incoming bytes to a file in the app's own storage.",
    overview = "SaveFile takes the ByteArray that reaches it as incomingData and writes it to the file fileName, in the storage that belongs to the app. The file stays there between runs, and GetFile, ListFiles and DeleteFiles work on the same storage.\n\n" +
        "overrideIfExists decides what happens when the file is already there: true writes over it, false refuses and fires onFailure. The demos get their bytes from the sample server with DownloadFileToMemory, because that event hands a ByteArray to its children.",
    use = listOf(
        "Keeping something received from the server for later, such as a report or a document to read offline.",
        "Storing a value between runs without a database.",
        "Writing the result of a DownloadFileToMemory or of a GetFile.",
    ),
    avoid = listOf(
        "Large files: SaveFile receives the whole content as one ByteArray. DownloadFileToDisk streams to the storage instead.",
        "Values the app already keeps with UpdateData: a plain value does not need a file.",
        "Sharing a file with the user: the storage is private to the app.",
    ),
    mainDemo = {
        editResult("sfm")
        editButtons {
            editButton("Save a note") {
                saveThenRead("sfm", "hello", "$DIR/note.json", true, "Saved. The file holds note =")
            }
            cleanButton("sfm", listOf("$DIR/note.json"))
        }
    },
    replacesVariations = true,
    propertyGuide = saveFileGuides(),
    useCases = listOf(offlineReportUseCase(), firstReceiptUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "Every failure fires onFailure with a Throwable and logs it: a wrong incomingData gives an IllegalArgumentException, an existing file with overrideIfExists false gives an IllegalStateException."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "On success no data is passed on to the child events."),
    ),
    related = listOf(
        eventRelation("GetFile", "Read the file back"),
        eventRelation("DeleteFiles", "Remove it"),
        eventRelation("ListFiles", "See what is stored"),
        eventRelation("DownloadFileToMemory", "A source of bytes"),
    ),
)

private fun saveFileGuides() = listOf(
    ShowroomPropertyGuide(
        name = "incomingData",
        signature = "required · ByteArray",
        description = "The content that is written. Anything that is not a ByteArray, or no value, fires onFailure with an IllegalArgumentException, writes nothing and logs the error.",
        demo = {
            editResult("sfi")
            editButtons {
                editButton("Bytes") {
                    noteBytes("bytes") {
                        SaveFile(
                            trigger = EventTriggers.onSuccess(),
                            fileName = "$DIR/in.json",
                            overrideIfExists = true,
                            events = {
                                setText(EventTriggers.onSuccess(), "sfi_result", "onSuccess, the bytes were written")
                                failureShown("sfi")
                            }
                        )
                    }
                }
                editButton("A String", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("v" to "just text"), singleAccessMode("v")) },
                        events = {
                            SaveFile(
                                trigger = EventTriggers.onSuccess(),
                                fileName = "$DIR/in.json",
                                overrideIfExists = true,
                                events = {
                                    setText(EventTriggers.onSuccess(), "sfi_result", "onSuccess, the bytes were written")
                                    failureShown("sfi")
                                }
                            )
                        }
                    )
                }
                editButton("No data", tonal = false) {
                    SaveFile(
                        trigger = EventTriggers.onClick(),
                        fileName = "$DIR/in.json",
                        overrideIfExists = true,
                        events = {
                            setText(EventTriggers.onSuccess(), "sfi_result", "onSuccess, the bytes were written")
                            failureShown("sfi")
                        }
                    )
                }
                cleanButton("sfi", listOf("$DIR/in.json"))
            }
        },
        code = """
            DownloadFileToMemory(
                trigger = EventTriggers.onClick(),
                url = "https://api.example.com/report.json",
                method = httpGet(),
                events = {
                    SaveFile(
                        trigger = EventTriggers.onSuccess(),
                        fileName = "report.json",
                        overrideIfExists = true
                    )
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "fileName",
        signature = "String · required",
        description = "The path of the file in the app's storage. GetFile, DeleteFiles and ListFiles take the same path. A blank name fails with onFailure and an IllegalArgumentException, and nothing is written.",
        demo = {
            editResult("sfn")
            editButtons {
                editButton("A plain name") {
                    saveThenRead("sfn", "plain", "$DIR/plain.json", true, "Read back from fs_demo/plain.json, note =")
                }
                editButton("Inside a folder", tonal = false) {
                    saveThenRead("sfn", "deep", "$DIR/inner/deep.json", true, "Read back from fs_demo/inner/deep.json, note =")
                }
                editButton("An empty name", tonal = false) {
                    noteBytes("empty") {
                        SaveFile(
                            trigger = EventTriggers.onSuccess(),
                            fileName = "",
                            overrideIfExists = true,
                            events = {
                                setText(EventTriggers.onSuccess(), "sfn_result", "onSuccess")
                                failureShown("sfn")
                            }
                        )
                    }
                }
                cleanButton("sfn", listOf("$DIR/plain.json", "$DIR/inner/deep.json"))
            }
        },
        code = """
            SaveFile(
                trigger = EventTriggers.onSuccess(),
                fileName = "reports/2026/january.json",
                overrideIfExists = true
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "overrideIfExists",
        signature = "Boolean · required",
        description = "true writes over a file that is already there. false reads the file first and, when something is there, fires onFailure with an IllegalStateException and writes nothing.",
        demo = {
            editResult("sfo")
            editButtons {
                editButton("true: first, then second") {
                    noteBytes("first") {
                        SaveFile(
                            trigger = EventTriggers.onSuccess(),
                            fileName = "$DIR/over.json",
                            overrideIfExists = true,
                            events = {
                                noteBytes("second", EventTriggers.onSuccess()) {
                                    SaveFile(
                                        trigger = EventTriggers.onSuccess(),
                                        fileName = "$DIR/over.json",
                                        overrideIfExists = true,
                                        events = {
                                            readNote("sfo", "$DIR/over.json", "After two saves the file holds note =")
                                            failureShown("sfo", "Second SaveFile onFailure")
                                        }
                                    )
                                }
                            }
                        )
                    }
                }
                editButton("false: first, then second", tonal = false) {
                    noteBytes("first") {
                        SaveFile(
                            trigger = EventTriggers.onSuccess(),
                            fileName = "$DIR/keep.json",
                            overrideIfExists = false,
                            events = {
                                noteBytes("second", EventTriggers.onSuccess()) {
                                    SaveFile(
                                        trigger = EventTriggers.onSuccess(),
                                        fileName = "$DIR/keep.json",
                                        overrideIfExists = false,
                                        events = {
                                            readNote("sfo", "$DIR/keep.json", "Second save succeeded, the file holds note =")
                                            failureShown("sfo", "Second SaveFile onFailure")
                                        }
                                    )
                                }
                            }
                        )
                    }
                }
                cleanButton("sfo", listOf("$DIR/over.json", "$DIR/keep.json"))
            }
        },
        code = """
            SaveFile(
                trigger = EventTriggers.onSuccess(),
                fileName = "receipt.json",
                overrideIfExists = false,
                events = {
                    DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Already stored")
                }
            )
        """.trimIndent()
    ),
)

private fun offlineReportUseCase() = ShowroomUseCase(
    title = "Keep the last report for offline",
    scenario = "The app fetches a report and stores it. Later, with no network, the screen reads the stored copy.",
    code = """
        DownloadFileToMemory(
            trigger = EventTriggers.onClick(),
            url = "https://api.example.com/report.json",
            method = httpGet(),
            events = {
                SaveFile(trigger = EventTriggers.onSuccess(), fileName = "report.json", overrideIfExists = true)
            }
        )

        GetFile(
            trigger = EventTriggers.onClick(),
            fileName = "report.json",
            outputType = mapObject(),
            events = {
                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("title", mappedIncomingTileUpdateData("text" to "<|title|>")) })
            }
        )
    """.trimIndent(),
    demo = {
        editResult("sfu1")
        editButtons {
            editButton("Fetch and store") {
                noteBytes("report-42") {
                    SaveFile(
                        trigger = EventTriggers.onSuccess(),
                        fileName = "$DIR/report.json",
                        overrideIfExists = true,
                        events = {
                            setText(EventTriggers.onSuccess(), "sfu1_result", "Stored for offline")
                            failureShown("sfu1")
                        }
                    )
                }
            }
            editButton("Read it offline", tonal = false) {
                GetFile(
                    trigger = EventTriggers.onClick(),
                    fileName = "$DIR/report.json",
                    outputType = mapObject(),
                    events = {
                        setTextFromIncoming(EventTriggers.onSuccess(), "sfu1_result", "From the stored copy: report <|query.note|>")
                        setText(EventTriggers.onFailure(), "sfu1_result", "Nothing stored yet")
                    }
                )
            }
            cleanButton("sfu1", listOf("$DIR/report.json"))
        }
    }
)

private fun firstReceiptUseCase() = ShowroomUseCase(
    title = "Keep only the first receipt",
    scenario = "A receipt must never be replaced once stored. A second save of the same receipt is refused and the user is told.",
    code = """
        SaveFile(
            trigger = EventTriggers.onSuccess(),
            fileName = "receipt-1001.json",
            overrideIfExists = false,
            events = {
                DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Receipt stored")
                DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Already stored, keeping the first")
            }
        )
    """.trimIndent(),
    demo = {
        editResult("sfu2")
        editButtons {
            editButton("Store receipt A") {
                noteBytes("receipt-A") {
                    SaveFile(
                        trigger = EventTriggers.onSuccess(),
                        fileName = "$DIR/receipt.json",
                        overrideIfExists = false,
                        events = {
                            setText(EventTriggers.onSuccess(), "sfu2_result", "Receipt A stored")
                            setText(EventTriggers.onFailure(), "sfu2_result", "Already stored, keeping the first")
                        }
                    )
                }
            }
            editButton("Store receipt B", tonal = false) {
                noteBytes("receipt-B") {
                    SaveFile(
                        trigger = EventTriggers.onSuccess(),
                        fileName = "$DIR/receipt.json",
                        overrideIfExists = false,
                        events = {
                            setText(EventTriggers.onSuccess(), "sfu2_result", "Receipt B stored")
                            setText(EventTriggers.onFailure(), "sfu2_result", "Already stored, keeping the first")
                        }
                    )
                }
            }
            editButton("Show the stored one", tonal = false) {
                readNote("sfu2", "$DIR/receipt.json", "The stored receipt is", EventTriggers.onClick())
            }
            cleanButton("sfu2", listOf("$DIR/receipt.json"))
        }
    }
)

private fun getFileEditorial() = ShowroomEditorial(
    summary = "Reads a file from the app's own storage and hands its content to the next events.",
    overview = "GetFile reads the file fileName from the app's storage and passes the content to the events that follow as incomingData. outputType decides the shape: the raw bytes, a stream of chunks, the platform file handle, a JSON map or a Base64 string.\n\n" +
        "When the file does not exist, or cannot be read, onFailure fires with the Throwable. The demos save a small JSON note first, with SaveFile, so there is always something to read.",
    use = listOf(
        "Reading back something that SaveFile or a download stored.",
        "Turning a stored JSON document into a map that the tiles can use with mapped data.",
        "Getting a PlatformFile to hand to UploadFile.",
    ),
    avoid = listOf(
        "Large files read as ArrayOfBytes, Base64 or MapObject: the whole file is loaded into memory.",
        "Content that is not stored in the app: OpenFilePicker lets the user choose a file.",
    ),
    mainDemo = {
        editResult("gfm")
        editButtons {
            editButton("Save a note and read it") {
                saveThenRead("gfm", "hello", "$DIR/get.json", true, "Read as a map, note =")
            }
            cleanButton("gfm", listOf("$DIR/get.json"))
        }
    },
    replacesVariations = true,
    propertyGuide = getFileGuides(),
    useCases = listOf(draftUseCase(), storedUploadUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "A flow of bytes has no event that consumes it in the framework: it is meant for a custom EventRunner that processes a large file chunk by chunk."),
    ),
    related = listOf(
        eventRelation("SaveFile", "Write a file"),
        eventRelation("ListFiles", "Find what is stored"),
        eventRelation("UploadFile", "Send the file to a server"),
        eventRelation("OpenFilePicker", "Let the user choose a file"),
    ),
)

private fun EventSchemaBuilderScope.saveNoteThenGet(
    prefix: String,
    fileName: String,
    outputType: dev.catbit.mosaic.core.data.schemas.event.events.file.FileOutputType,
    success: String,
) {
    noteBytes(prefix) {
        SaveFile(
            trigger = EventTriggers.onSuccess(),
            fileName = fileName,
            overrideIfExists = true,
            events = {
                GetFile(
                    trigger = EventTriggers.onSuccess(),
                    fileName = fileName,
                    outputType = outputType,
                    events = {
                        setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_result", success)
                        failureShown(prefix, "GetFile onFailure")
                    }
                )
            }
        )
    }
}

private fun getFileGuides() = listOf(
    ShowroomPropertyGuide(
        name = "fileName",
        signature = "String · required",
        description = "The path of the file in the app's storage, the same one SaveFile wrote. A file that does not exist fires onFailure with a NoSuchElementException that names it.",
        demo = {
            editResult("gfn")
            editButtons {
                editButton("An existing file") {
                    saveThenRead("gfn", "found", "$DIR/found.json", true, "Found, note =")
                }
                editButton("Inside a folder", tonal = false) {
                    saveThenRead("gfn", "deep", "$DIR/inner/deep.json", true, "Found in a folder, note =")
                }
                editButton("A missing file", tonal = false) {
                    GetFile(
                        trigger = EventTriggers.onClick(),
                        fileName = "$DIR/missing.json",
                        events = {
                            setText(EventTriggers.onSuccess(), "gfn_result", "onSuccess")
                            failureShown("gfn")
                        }
                    )
                }
                editButton("An empty name", tonal = false) {
                    GetFile(
                        trigger = EventTriggers.onClick(),
                        fileName = "",
                        events = {
                            setText(EventTriggers.onSuccess(), "gfn_result", "onSuccess")
                            failureShown("gfn")
                        }
                    )
                }
                cleanButton("gfn", listOf("$DIR/found.json", "$DIR/inner/deep.json"))
            }
        },
        code = """
            GetFile(
                trigger = EventTriggers.onClick(),
                fileName = "reports/2026/january.json",
                events = {
                    DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Not stored yet")
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "outputType: ArrayOfBytes",
        signature = "FileOutputType · default arrayOfBytes()",
        description = "The default. The whole file reaches the next events as a ByteArray, which is what SaveFile takes as incomingData. The demo can only print the object itself (kotlin.ByteArray@…): a text placeholder cannot turn bytes into text, not even </ />.",
        demo = {
            editResult("gfa")
            editButtons {
                editButton("Read as bytes") {
                    saveNoteThenGet("gfa", "$DIR/bytes.json", arrayOfBytes(), "onSuccess · <||>")
                }
                cleanButton("gfa", listOf("$DIR/bytes.json"))
            }
        },
        code = """
            GetFile(
                trigger = EventTriggers.onClick(),
                fileName = "note.json",
                outputType = arrayOfBytes()
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "outputType: FlowOfBytes",
        signature = "flowOfBytes()",
        description = "The content arrives as a Flow of ByteArray chunks, read as the flow is collected. It does not load the whole file at once. The demo prints the flow object itself, since a flow has no text form.",
        demo = {
            editResult("gff")
            editButtons {
                editButton("Read as a flow") {
                    saveNoteThenGet("gff", "$DIR/flow.json", flowOfBytes(), "onSuccess · <||>")
                }
                cleanButton("gff", listOf("$DIR/flow.json"))
            }
        },
        code = """
            GetFile(
                trigger = EventTriggers.onClick(),
                fileName = "video.mp4",
                outputType = flowOfBytes()
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "outputType: PlatformFile",
        signature = "platformFile()",
        description = "The platform file handle, which UploadFile takes as incomingData to send the file without loading it all into memory.",
        demo = {
            editResult("gfp")
            editButtons {
                editButton("Read as a file handle") {
                    saveNoteThenGet("gfp", "$DIR/handle.json", platformFile(), "onSuccess · <||>")
                }
                cleanButton("gfp", listOf("$DIR/handle.json"))
            }
        },
        code = """
            GetFile(
                trigger = EventTriggers.onSuccess(),
                fileName = "photo.jpg",
                outputType = platformFile(),
                events = { UploadFile(trigger = EventTriggers.onSuccess(), url = "https://storage.example.com/photo") }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "outputType: MapObject",
        signature = "mapObject()",
        description = "The bytes are decoded as a JSON object and arrive as a map, ready for mapped data such as <|query.note|>. A file that is not a JSON object fires onFailure with the decoding error.",
        demo = {
            editResult("gfj")
            editButtons {
                editButton("A JSON file") {
                    saveNoteThenGet("gfj", "$DIR/map.json", mapObject(), "onSuccess · query.note = <|query.note|>")
                }
                editButton("A file that is not JSON", tonal = false) {
                    binaryBytes {
                        SaveFile(
                            trigger = EventTriggers.onSuccess(),
                            fileName = "$DIR/binary.bin",
                            overrideIfExists = true,
                            events = {
                                GetFile(
                                    trigger = EventTriggers.onSuccess(),
                                    fileName = "$DIR/binary.bin",
                                    outputType = mapObject(),
                                    events = {
                                        setText(EventTriggers.onSuccess(), "gfj_result", "onSuccess")
                                        failureShown("gfj")
                                    }
                                )
                            }
                        )
                    }
                }
                cleanButton("gfj", listOf("$DIR/map.json", "$DIR/binary.bin"))
            }
        },
        code = """
            GetFile(
                trigger = EventTriggers.onClick(),
                fileName = "profile.json",
                outputType = mapObject(),
                events = {
                    UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("name", mappedIncomingTileUpdateData("text" to "<|name|>")) })
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "outputType: Base64",
        signature = "base64()",
        description = "The bytes are encoded as a Base64 String, for a JSON body or a text field that cannot carry raw bytes.",
        demo = {
            editResult("gfb")
            editButtons {
                editButton("Read as Base64") {
                    saveNoteThenGet("gfb", "$DIR/b64.json", base64(), "onSuccess · <||>")
                }
                cleanButton("gfb", listOf("$DIR/b64.json"))
            }
        },
        code = """
            GetFile(
                trigger = EventTriggers.onClick(),
                fileName = "avatar.png",
                outputType = base64()
            )
        """.trimIndent()
    ),
)

private fun draftUseCase() = ShowroomUseCase(
    title = "Restore a draft or start empty",
    scenario = "A form saved a draft before it was closed. When it opens, a stored draft fills the screen, and without one the form starts empty.",
    code = """
        GetFile(
            trigger = EventTriggers.onDisplay(),
            fileName = "draft.json",
            outputType = mapObject(),
            events = {
                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("title", mappedIncomingTileUpdateData("text" to "<|title|>")) })
                UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("title", inlineTileUpdateData("text" to "")) })
            }
        )
    """.trimIndent(),
    demo = {
        editResult("gfu1")
        editButtons {
            editButton("Save a draft") {
                noteBytes("my-draft") {
                    SaveFile(
                        trigger = EventTriggers.onSuccess(),
                        fileName = "$DIR/draft.json",
                        overrideIfExists = true,
                        events = { setText(EventTriggers.onSuccess(), "gfu1_result", "Draft saved") }
                    )
                }
            }
            editButton("Open the form", tonal = false) {
                GetFile(
                    trigger = EventTriggers.onClick(),
                    fileName = "$DIR/draft.json",
                    outputType = mapObject(),
                    events = {
                        setTextFromIncoming(EventTriggers.onSuccess(), "gfu1_result", "Form filled with the draft: <|query.note|>")
                        setText(EventTriggers.onFailure(), "gfu1_result", "No draft, the form starts empty")
                    }
                )
            }
            cleanButton("gfu1", listOf("$DIR/draft.json"))
        }
    }
)

private fun storedUploadUseCase() = ShowroomUseCase(
    title = "Upload a stored file",
    scenario = "A file saved earlier is sent to a server without loading it into memory: GetFile hands the file handle to UploadFile.",
    code = """
        GetFile(
            trigger = EventTriggers.onClick(),
            fileName = "photo.jpg",
            outputType = platformFile(),
            events = {
                UploadFile(
                    trigger = EventTriggers.onSuccess(),
                    url = "https://storage.example.com/upload/abc",
                    contentType = "image/jpeg"
                )
            }
        )
    """.trimIndent(),
    demo = {
        editResult("gfu2")
        editButtons {
            editButton("Store and upload") {
                noteBytes("upload-me") {
                    SaveFile(
                        trigger = EventTriggers.onSuccess(),
                        fileName = "$DIR/up.json",
                        overrideIfExists = true,
                        events = {
                            GetFile(
                                trigger = EventTriggers.onSuccess(),
                                fileName = "$DIR/up.json",
                                outputType = platformFile(),
                                events = {
                                    UploadFile(
                                        trigger = EventTriggers.onSuccess(),
                                        url = BuildConfig.BASE_URL + "/upload-sink",
                                        events = {
                                            setTextFromIncoming(EventTriggers.onSuccess(), "gfu2_result", "Uploaded: <|method|> · <|receivedBytes|> bytes")
                                            failureShown("gfu2", "UploadFile onFailure")
                                        }
                                    )
                                }
                            )
                        }
                    )
                }
            }
            cleanButton("gfu2", listOf("$DIR/up.json"))
        }
    }
)

private fun EventSchemaBuilderScope.listLeft(prefix: String, dir: String, trigger: EventTrigger, label: String) {
    ListFiles(
        trigger = trigger,
        directory = dir,
        events = {
            setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_result", "$label · onSuccess · <||>")
            setText(EventTriggers.onEmptyDir(), "${prefix}_result", "$label · onEmptyDir")
            failureShown(prefix, "$label · onFailure")
        }
    )
}

private fun deleteFilesEditorial() = ShowroomEditorial(
    summary = "Deletes one or several files from the app's own storage.",
    overview = "DeleteFiles removes the files chosen by target from the app's storage. target is either a single file name or a list of names. With a list, every file is attempted, even after one fails.\n\n" +
        "When every deletion finishes, onSuccess fires with no data. When at least one fails, onFailure fires once, after all were attempted, carrying the first Throwable. The demos create three files and use ListFiles to show what is left.",
    use = listOf(
        "Cleaning up a file that is no longer needed, such as a draft that was sent.",
        "Clearing several files in one step, such as a cache.",
        "Resetting what a SaveFile created.",
    ),
    avoid = listOf(
        "Removing the data of a screen: UpdateData and RemoveData handle values, not files.",
        "Files that must be kept: there is no confirmation and no way back.",
    ),
    mainDemo = {
        editResult("dlm")
        editButtons {
            editButton("Create three files") {
                createThreeThen("$DIR/del", "dlm", "Created a.json, b.json and c.json")
            }
            editButton("Delete a.json", tonal = false) {
                DeleteFiles(
                    trigger = EventTriggers.onClick(),
                    target = singleFile("$DIR/del/a.json"),
                    events = {
                        listLeft("dlm", "$DIR/del", EventTriggers.onSuccess(), "Deleted")
                        failureShown("dlm", "DeleteFiles onFailure")
                    }
                )
            }
            editButton("Show what is left", tonal = false) { listLeft("dlm", "$DIR/del", EventTriggers.onClick(), "Left") }
            cleanButton("dlm", listOf("$DIR/del/a.json", "$DIR/del/b.json", "$DIR/del/c.json"))
        }
    },
    replacesVariations = true,
    propertyGuide = deleteFilesGuides(),
    useCases = listOf(discardDraftUseCase(), clearCacheUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "A file that does not exist is an error: onFailure fires with a NoSuchElementException that names it, the same as GetFile."),
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "With multipleFiles, a failure on one file does not stop the others. onFailure fires once, after every file was attempted, and carries the first error."),
    ),
    related = listOf(
        eventRelation("SaveFile", "Create a file"),
        eventRelation("ListFiles", "See what is stored"),
        eventRelation("GetFile", "Read a file"),
    ),
)

private fun EventSchemaBuilderScope.deleteThenList(
    prefix: String,
    dir: String,
    target: dev.catbit.mosaic.core.data.schemas.event.events.file.DeleteFilesEventSchema.DeleteTarget,
    label: String,
    trigger: EventTrigger = EventTriggers.onClick(),
) {
    DeleteFiles(
        trigger = trigger,
        target = target,
        events = {
            listLeft(prefix, dir, EventTriggers.onSuccess(), "$label · onSuccess, left")
            failureShown(prefix, "$label · DeleteFiles onFailure")
        }
    )
}

private fun EventSchemaBuilderScope.createThreeThen(dir: String, prefix: String, message: String) {
    noteBytes("x") {
        SaveFile(trigger = EventTriggers.onSuccess(), fileName = "$dir/a.json", overrideIfExists = true)
        SaveFile(trigger = EventTriggers.onSuccess(), fileName = "$dir/b.json", overrideIfExists = true)
        SaveFile(
            trigger = EventTriggers.onSuccess(),
            fileName = "$dir/c.json",
            overrideIfExists = true,
            events = { setText(EventTriggers.onSuccess(), "${prefix}_result", message) }
        )
    }
}

private fun deleteFilesGuides() = listOf(
    ShowroomPropertyGuide(
        name = "target: Single",
        signature = "singleFile(fileName: String)",
        description = "Deletes the one file named by fileName. A file that does not exist fires onFailure with a NoSuchElementException. The demo creates a.json, b.json and c.json in a folder, deletes b.json and lists the folder.",
        demo = {
            editResult("dls")
            editButtons {
                editButton("Create three files") { createThreeThen("$DIR/dls", "dls", "Created a.json, b.json and c.json") }
                editButton("Delete b.json", tonal = false) {
                    deleteThenList("dls", "$DIR/dls", singleFile("$DIR/dls/b.json"), "Single")
                }
                editButton("Delete a missing file", tonal = false) {
                    deleteThenList("dls", "$DIR/dls", singleFile("$DIR/dls/missing.json"), "Single missing")
                }
                cleanButton("dls", listOf("$DIR/dls/a.json", "$DIR/dls/b.json", "$DIR/dls/c.json"))
            }
        },
        code = """
            DeleteFiles(
                trigger = EventTriggers.onClick(),
                target = singleFile("drafts/b.json"),
                events = {
                    DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Deleted")
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "target: Multiple",
        signature = "multipleFiles(fileNames: List<String>)",
        description = "Deletes every file of the list. All of them are attempted even if one fails, and onFailure fires once at the end with the first error. In the demo, the list with a missing file still deletes c.json and then fires onFailure.",
        demo = {
            editResult("dlm2")
            editButtons {
                editButton("Create three files") { createThreeThen("$DIR/dlm2", "dlm2", "Created a.json, b.json and c.json") }
                editButton("Delete a and b", tonal = false) {
                    deleteThenList("dlm2", "$DIR/dlm2", multipleFiles(listOf("$DIR/dlm2/a.json", "$DIR/dlm2/b.json")), "Multiple")
                }
                editButton("Delete c and a missing one", tonal = false) {
                    deleteThenList("dlm2", "$DIR/dlm2", multipleFiles(listOf("$DIR/dlm2/missing.json", "$DIR/dlm2/c.json")), "Multiple with a missing file")
                }
                editButton("An empty list", tonal = false) {
                    deleteThenList("dlm2", "$DIR/dlm2", multipleFiles(emptyList()), "Empty list")
                }
                cleanButton("dlm2", listOf("$DIR/dlm2/a.json", "$DIR/dlm2/b.json", "$DIR/dlm2/c.json"))
            }
        },
        code = """
            DeleteFiles(
                trigger = EventTriggers.onClick(),
                target = multipleFiles(listOf("cache/a.bin", "cache/b.bin", "cache/c.bin"))
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "Paths stay inside the root",
        signature = "../  \\  ./",
        description = "Every event resolves its path against the storage root, which is the folder the app owns. A backslash counts as a slash, dots and empty segments are dropped, and \"..\" never climbs above the root, so \"a/../../x\" is the file \"x\". Nothing can reach outside the root, and the framework's local database lives in a separate folder, so no path names it: asking for a file called like the database just means a file that does not exist.",
        demo = {
            editResult("dlp")
            editButtons {
                editButton("Save ../../fs_demo_escaped.json") {
                    noteBytes("x") {
                        SaveFile(
                            trigger = EventTriggers.onSuccess(),
                            fileName = "../../fs_demo_escaped.json",
                            overrideIfExists = true,
                            events = {
                                listLeft("dlp", "", EventTriggers.onSuccess(), "Saved, the root holds")
                                failureShown("dlp")
                            }
                        )
                    }
                }
                editButton("Create a root file", tonal = false) {
                    noteBytes("x") {
                        SaveFile(
                            trigger = EventTriggers.onSuccess(),
                            fileName = "fs_demo_root.json",
                            overrideIfExists = true,
                            events = { setText(EventTriggers.onSuccess(), "dlp_result", "Created fs_demo_root.json") }
                        )
                    }
                }
                editButton("Read a/../fs_demo_root.json", tonal = false) {
                    GetFile(
                        trigger = EventTriggers.onClick(),
                        fileName = "a/../fs_demo_root.json",
                        events = {
                            setText(EventTriggers.onSuccess(), "dlp_result", "onSuccess, the same file as fs_demo_root.json")
                            failureShown("dlp")
                        }
                    )
                }
                editButton("Read the database name", tonal = false) {
                    GetFile(
                        trigger = EventTriggers.onClick(),
                        fileName = "MosaicSample_database.db",
                        events = {
                            setText(EventTriggers.onSuccess(), "dlp_result", "onSuccess")
                            failureShown("dlp")
                        }
                    )
                }
                editButton("Delete the root", tonal = false) {
                    DeleteFiles(
                        trigger = EventTriggers.onClick(),
                        target = singleFile("/"),
                        events = {
                            listLeft("dlp", "", EventTriggers.onSuccess(), "Root deleted, the root now holds")
                            failureShown("dlp", "DeleteFiles onFailure")
                        }
                    )
                }
                editButton("List the root", tonal = false) { listLeft("dlp", "", EventTriggers.onClick(), "Root") }
                cleanButton("dlp", listOf("fs_demo_root.json", "fs_demo_escaped.json"))
            }
        },
        code = """
            SaveFile(trigger = EventTriggers.onSuccess(), fileName = "../../x.json", overrideIfExists = true)
            GetFile(trigger = EventTriggers.onClick(), fileName = "a/../x.json")
        """.trimIndent()
    ),
)

private fun discardDraftUseCase() = ShowroomUseCase(
    title = "Discard a draft after it was sent",
    scenario = "A draft is stored while the user writes. Once it is sent to the server, the stored copy is deleted so it does not come back.",
    code = """
        GetFile(
            trigger = EventTriggers.onClick(),
            fileName = "draft.json",
            outputType = platformFile(),
            events = {
                UploadFile(
                    trigger = EventTriggers.onSuccess(),
                    url = "https://api.example.com/drafts",
                    events = {
                        DeleteFiles(trigger = EventTriggers.onSuccess(), target = singleFile("draft.json"))
                    }
                )
            }
        )
    """.trimIndent(),
    demo = {
        editResult("dlu1")
        editButtons {
            editButton("Store a draft") {
                noteBytes("draft") {
                    SaveFile(
                        trigger = EventTriggers.onSuccess(),
                        fileName = "$DIR/sent.json",
                        overrideIfExists = true,
                        events = { setText(EventTriggers.onSuccess(), "dlu1_result", "Draft stored") }
                    )
                }
            }
            editButton("Send and discard", tonal = false) {
                GetFile(
                    trigger = EventTriggers.onClick(),
                    fileName = "$DIR/sent.json",
                    outputType = platformFile(),
                    events = {
                        UploadFile(
                            trigger = EventTriggers.onSuccess(),
                            url = BuildConfig.BASE_URL + "/upload-sink",
                            events = {
                                DeleteFiles(
                                    trigger = EventTriggers.onSuccess(),
                                    target = singleFile("$DIR/sent.json"),
                                    events = {
                                        setText(EventTriggers.onSuccess(), "dlu1_result", "Sent, and the stored draft was deleted")
                                        failureShown("dlu1", "DeleteFiles onFailure")
                                    }
                                )
                                failureShown("dlu1", "UploadFile onFailure")
                            }
                        )
                        setText(EventTriggers.onFailure(), "dlu1_result", "No draft stored, nothing to send")
                    }
                )
            }
            cleanButton("dlu1", listOf("$DIR/sent.json"))
        }
    }
)

private fun clearCacheUseCase() = ShowroomUseCase(
    title = "Clear a cache folder",
    scenario = "Three cached files are removed in one step with a list, and the folder is checked afterwards.",
    code = """
        DeleteFiles(
            trigger = EventTriggers.onClick(),
            target = multipleFiles(listOf("cache/a.json", "cache/b.json", "cache/c.json")),
            events = {
                ListFiles(
                    trigger = EventTriggers.onSuccess(),
                    directory = "cache",
                    events = {
                        DisplaySnackbar(trigger = EventTriggers.onEmptyDir(), message = "Cache cleared")
                    }
                )
            }
        )
    """.trimIndent(),
    demo = {
        editResult("dlu2")
        editButtons {
            editButton("Fill the cache") { createThreeThen("$DIR/cache", "dlu2", "Cache filled with three files") }
            editButton("Clear the cache", tonal = false) {
                DeleteFiles(
                    trigger = EventTriggers.onClick(),
                    target = multipleFiles(listOf("$DIR/cache/a.json", "$DIR/cache/b.json", "$DIR/cache/c.json")),
                    events = {
                        ListFiles(
                            trigger = EventTriggers.onSuccess(),
                            directory = "$DIR/cache",
                            events = {
                                setTextFromIncoming(EventTriggers.onSuccess(), "dlu2_result", "Some files are still there: <||>")
                                setText(EventTriggers.onEmptyDir(), "dlu2_result", "Cache cleared, the folder is empty")
                                failureShown("dlu2", "ListFiles onFailure")
                            }
                        )
                        failureShown("dlu2", "DeleteFiles onFailure")
                    }
                )
            }
            cleanButton("dlu2", listOf("$DIR/cache/a.json", "$DIR/cache/b.json", "$DIR/cache/c.json"))
        }
    }
)

private fun listFilesEditorial() = ShowroomEditorial(
    summary = "Lists the files inside a folder of the app's own storage.",
    overview = "ListFiles reads the folder directory of the app's storage and reports what is inside. When the folder holds files, onSuccess fires with a List of their paths, in the form that GetFile and DeleteFiles take. When the folder exists but holds no files, onEmptyDir fires with no data. When the folder does not exist, onFailure fires with a DirNotFoundException.\n\n" +
        "The listing is not recursive: sub-folders are not listed and not entered, and the paths come sorted alphabetically.",
    use = listOf(
        "Showing what is stored, such as downloaded documents.",
        "Deciding what to do with a folder: show an empty state when there is nothing, or a list when there is.",
        "Checking that a SaveFile or DeleteFiles did what was expected.",
    ),
    avoid = listOf(
        "Checking if one file exists: GetFile fires onFailure when it does not.",
        "Walking a tree of folders: each ListFiles looks at a single folder.",
        "Walking into sub-folders: they are skipped.",
    ),
    mainDemo = {
        editResult("lsm")
        editButtons {
            editButton("Create three files") { createThreeThen("$DIR/ls", "lsm", "Created three files") }
            editButton("List the folder", tonal = false) { listLeft("lsm", "$DIR/ls", EventTriggers.onClick(), "Folder") }
            cleanButton("lsm", listOf("$DIR/ls/a.json", "$DIR/ls/b.json", "$DIR/ls/c.json"))
        }
    },
    replacesVariations = true,
    propertyGuide = listFilesGuides(),
    useCases = listOf(storedDocumentsUseCase(), emptyStateUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "Every path in the list is relative to the storage root, so each one can be given as it is to GetFile or DeleteFiles."),
    ),
    related = listOf(
        eventRelation("SaveFile", "Create a file"),
        eventRelation("GetFile", "Read one of the listed files"),
        eventRelation("DeleteFiles", "Delete files"),
    ),
)

private fun listFilesGuides() = listOf(
    ShowroomPropertyGuide(
        name = "directory",
        signature = "String · required",
        description = "The folder to list, relative to the storage root. A folder with files gives onSuccess, a folder that exists without files gives onEmptyDir, and a folder that does not exist gives onFailure. A folder that only holds other folders counts as empty. A folder that was emptied with DeleteFiles still exists, so it gives onEmptyDir, not onFailure.",
        demo = {
            editResult("lsd")
            editButtons {
                editButton("Create three files") { createThreeThen("$DIR/lsd", "lsd", "Created three files") }
                editButton("List the folder", tonal = false) { listLeft("lsd", "$DIR/lsd", EventTriggers.onClick(), "Folder") }
                editButton("List a folder with only sub-folders", tonal = false) { listLeft("lsd", DIR, EventTriggers.onClick(), "fs_demo") }
                editButton("List a missing folder", tonal = false) { listLeft("lsd", "$DIR/nothing_here", EventTriggers.onClick(), "Missing folder") }
                cleanButton("lsd", listOf("$DIR/lsd/a.json", "$DIR/lsd/b.json", "$DIR/lsd/c.json"))
            }
        },
        code = """
            ListFiles(
                trigger = EventTriggers.onClick(),
                directory = "reports/2026",
                events = {
                    UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("list", mappedIncomingTileUpdateData("text" to "<||>")) })
                    DisplaySnackbar(trigger = EventTriggers.onEmptyDir(), message = "No reports yet")
                    DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Folder not found")
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "The root and the empty name",
        signature = "\"\" or \"/\"",
        description = "An empty name or a slash lists the storage root. The root holds only the files the app saved; the local database is kept in a separate folder and never shows up. Deleting the root removes the files saved directly in it, including those other demos created; files inside folders stay.",
        demo = {
            editResult("lsr")
            editButtons {
                editButton("List \"\"") { listLeft("lsr", "", EventTriggers.onClick(), "Empty name") }
                editButton("List \"/\"", tonal = false) { listLeft("lsr", "/", EventTriggers.onClick(), "Slash") }
                cleanButton("lsr", listOf())
            }
        },
        code = """
            ListFiles(
                trigger = EventTriggers.onClick(),
                directory = ""
            )
        """.trimIndent()
    ),
)

private fun storedDocumentsUseCase() = ShowroomUseCase(
    title = "Show the stored documents",
    scenario = "A screen lists what was downloaded to a folder, and each entry can be opened with GetFile using the same path.",
    code = """
        ListFiles(
            trigger = EventTriggers.onDisplay(),
            directory = "documents",
            events = {
                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("documents", mappedIncomingTileUpdateData("text" to "<||>")) })
            }
        )
    """.trimIndent(),
    demo = {
        editResult("lsu1")
        editButtons {
            editButton("Download a document") {
                noteBytes("doc") {
                    SaveFile(
                        trigger = EventTriggers.onSuccess(),
                        fileName = "$DIR/documents/doc.json",
                        overrideIfExists = true,
                        events = { setText(EventTriggers.onSuccess(), "lsu1_result", "Document downloaded") }
                    )
                }
            }
            editButton("Show the documents", tonal = false) { listLeft("lsu1", "$DIR/documents", EventTriggers.onClick(), "Documents") }
            editButton("Open the first one", tonal = false) { readNote("lsu1", "$DIR/documents/doc.json", "Opened, note =", EventTriggers.onClick()) }
            cleanButton("lsu1", listOf("$DIR/documents/doc.json"))
        }
    }
)

private fun emptyStateUseCase() = ShowroomUseCase(
    title = "An empty state when there is nothing",
    scenario = "The same listing feeds a list when there are files and an invitation to download when there are none.",
    code = """
        ListFiles(
            trigger = EventTriggers.onDisplay(),
            directory = "documents",
            events = {
                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("documents", mappedIncomingTileUpdateData("text" to "<||>")) })
                UpdateTiles(trigger = EventTriggers.onEmptyDir(), updates = { update("documents", inlineTileUpdateData("text" to "Nothing downloaded yet")) })
                UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("documents", inlineTileUpdateData("text" to "Nothing downloaded yet")) })
            }
        )
    """.trimIndent(),
    demo = {
        editResult("lsu2")
        editButtons {
            editButton("Add a document") {
                noteBytes("doc") {
                    SaveFile(
                        trigger = EventTriggers.onSuccess(),
                        fileName = "$DIR/inbox/doc.json",
                        overrideIfExists = true,
                        events = { setText(EventTriggers.onSuccess(), "lsu2_result", "Document added") }
                    )
                }
            }
            editButton("Open the screen", tonal = false) {
                ListFiles(
                    trigger = EventTriggers.onClick(),
                    directory = "$DIR/inbox",
                    events = {
                        setTextFromIncoming(EventTriggers.onSuccess(), "lsu2_result", "Documents: <||>")
                        setText(EventTriggers.onEmptyDir(), "lsu2_result", "Nothing downloaded yet")
                        setText(EventTriggers.onFailure(), "lsu2_result", "Nothing downloaded yet")
                    }
                )
            }
            editButton("Remove the document", tonal = false) {
                DeleteFiles(
                    trigger = EventTriggers.onClick(),
                    target = singleFile("$DIR/inbox/doc.json"),
                    events = { setText(EventTriggers.onSuccess(), "lsu2_result", "Document removed") }
                )
            }
            cleanButton("lsu2", listOf("$DIR/inbox/doc.json"))
        }
    }
)

private fun EventSchemaBuilderScope.pick(
    prefix: String,
    fileType: dev.catbit.mosaic.core.data.schemas.event.events.file.OpenFilePickerEventSchema.FileType,
    success: String,
    outputType: dev.catbit.mosaic.core.data.schemas.event.events.file.FileOutputType = platformFile(),
) {
    OpenFilePicker(
        trigger = EventTriggers.onClick(),
        fileType = fileType,
        outputType = outputType,
        events = {
            setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_result", success)
            setText(EventTriggers.onCancelled(), "${prefix}_result", "onCancelled, no file was chosen")
            failureShown(prefix)
        }
    )
}

private fun TileSchemaBuilderScope.resetOnly(prefix: String) {
    editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "${prefix}_result", "Nothing sent yet") }
}

private fun openFilePickerEditorial() = ShowroomEditorial(
    summary = "Opens the device's file picker and hands the chosen file to the next events.",
    overview = "OpenFilePicker shows the platform's own file picker. fileType restricts what can be chosen, and outputType decides what the next events receive: the file handle, its bytes, a stream of chunks, a JSON map or a Base64 string.\n\n" +
        "Three outcomes exist. onSuccess fires with the content when a file was chosen and read. onCancelled fires with no data when the picker is closed without a choice. onFailure fires with the Throwable when a JSON map cannot be decoded or the picker itself fails.\n\n" +
        "The demos on this page open the picker of your browser: what you choose stays on your device and is only read by the page.",
    use = listOf(
        "Letting the user attach a document, photo or video to a form.",
        "Importing a JSON file to fill a screen.",
        "Copying a user's file into the app's storage with SaveFile.",
    ),
    avoid = listOf(
        "Choosing a file that the app already stores: use GetFile or ListFiles.",
        "Taking a new photo: TakePicture opens the camera.",
        "Picking several files: only a single choice is offered.",
    ),
    mainDemo = {
        editResult("fpm")
        editButtons {
            editButton("Choose any file") { pick("fpm", fileFileType(), "onSuccess · <||>") }
            resetOnly("fpm")
        }
    },
    replacesVariations = true,
    propertyGuide = openFilePickerGuides(),
    useCases = listOf(attachDocumentUseCase(), importJsonUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(ShowroomCalloutKind.INFO, "No data is passed to onCancelled. The incoming data of OpenFilePicker itself is not used."),
    ),
    related = listOf(
        eventRelation("UploadFile", "Send the chosen file"),
        eventRelation("SaveFile", "Copy it into the app's storage"),
        eventRelation("TakePicture", "Take a new photo instead"),
        eventRelation("GetImageFromGallery", "Choose an image from the gallery"),
    ),
)

private fun openFilePickerGuides() = listOf(
    ShowroomPropertyGuide(
        name = "fileType",
        signature = "FileType · required",
        description = "What the picker offers: imageFileType() images only, videoFileType() videos only, imageAndVideoFileType() both, fileFileType(vararg types) any file narrowed by the extensions given, for example fileFileType(\"json\", \"txt\"). Without types, fileFileType() accepts any file. On the web the filter reaches the browser's picker as its accept list (image/*, video/*, both, or .json,.txt) and the file that comes back is not checked again.",
        demo = {
            editResult("fpt")
            editButtons {
                editButton("Image") { pick("fpt", imageFileType(), "Image · onSuccess · <||>") }
                editButton("Video", tonal = false) { pick("fpt", videoFileType(), "Video · onSuccess · <||>") }
                editButton("Image and video", tonal = false) { pick("fpt", imageAndVideoFileType(), "Image and video · onSuccess · <||>") }
                editButton("JSON or text", tonal = false) { pick("fpt", fileFileType("json", "txt"), "File · onSuccess · <||>") }
                resetOnly("fpt")
            }
        },
        code = """
            OpenFilePicker(
                trigger = EventTriggers.onClick(),
                fileType = fileFileType("json", "txt")
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "pickMode",
        signature = "PickMode · default singlePickMode()",
        description = "How many files can be chosen. Only singlePickMode() exists, so a single file reaches onSuccess each time.",
        demo = {
            editResult("fpp")
            editButtons {
                editButton("Choose one file") { pick("fpp", fileFileType(), "Single · onSuccess · <||>") }
                resetOnly("fpp")
            }
        },
        code = """
            OpenFilePicker(
                trigger = EventTriggers.onClick(),
                fileType = fileFileType(),
                pickMode = singlePickMode()
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "outputType",
        signature = "FileOutputType · default platformFile()",
        description = "The shape of what onSuccess carries. platformFile() is the file handle, which UploadFile takes as it is. arrayOfBytes() reads the whole file into a ByteArray, which SaveFile takes. flowOfBytes() streams it in chunks. mapObject() decodes it as a JSON object and fails with onFailure when it is not one. base64() encodes the bytes as a String.",
        demo = {
            editResult("fpo")
            editButtons {
                editButton("File handle") { pick("fpo", fileFileType(), "platformFile · <||>", platformFile()) }
                editButton("Bytes", tonal = false) { pick("fpo", fileFileType(), "arrayOfBytes · <||>", arrayOfBytes()) }
                editButton("Flow", tonal = false) { pick("fpo", fileFileType(), "flowOfBytes · <||>", flowOfBytes()) }
                editButton("JSON map", tonal = false) { pick("fpo", fileFileType(), "mapObject · <||>", mapObject()) }
                editButton("Base64", tonal = false) { pick("fpo", fileFileType(), "base64 · <||>", base64()) }
                resetOnly("fpo")
            }
        },
        code = """
            OpenFilePicker(
                trigger = EventTriggers.onClick(),
                fileType = fileFileType("json"),
                outputType = mapObject(),
                events = {
                    UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("name", mappedIncomingTileUpdateData("text" to "<|name|>")) })
                    DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Not a JSON object")
                }
            )
        """.trimIndent()
    ),
)

private fun attachDocumentUseCase() = ShowroomUseCase(
    title = "Attach a document and send it",
    scenario = "The user chooses a file and it is sent to the server as it is, without reading it into memory.",
    code = """
        OpenFilePicker(
            trigger = EventTriggers.onClick(),
            fileType = fileFileType(),
            events = {
                UploadFile(
                    trigger = EventTriggers.onSuccess(),
                    url = "https://api.example.com/attachments",
                    events = {
                        DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Attached")
                    }
                )
                DisplaySnackbar(trigger = EventTriggers.onCancelled(), message = "Nothing attached")
            }
        )
    """.trimIndent(),
    demo = {
        editResult("fpu1")
        editButtons {
            editButton("Choose and send") {
                OpenFilePicker(
                    trigger = EventTriggers.onClick(),
                    fileType = fileFileType(),
                    events = {
                        UploadFile(
                            trigger = EventTriggers.onSuccess(),
                            url = BuildConfig.BASE_URL + "/upload-sink",
                            events = {
                                setTextFromIncoming(EventTriggers.onSuccess(), "fpu1_result", "Sent: <|receivedBytes|> bytes arrived")
                                failureShown("fpu1", "UploadFile onFailure")
                            }
                        )
                        setText(EventTriggers.onCancelled(), "fpu1_result", "Nothing attached")
                        failureShown("fpu1")
                    }
                )
            }
            resetOnly("fpu1")
        }
    }
)

private fun importJsonUseCase() = ShowroomUseCase(
    title = "Import a JSON file",
    scenario = "The user chooses a JSON file and its content becomes data that the screen can use. A file that is not a JSON object is reported instead.",
    code = """
        OpenFilePicker(
            trigger = EventTriggers.onClick(),
            fileType = fileFileType("json"),
            outputType = mapObject(),
            events = {
                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("summary", mappedIncomingTileUpdateData("text" to "<||>")) })
                DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "That is not a JSON object")
            }
        )
    """.trimIndent(),
    demo = {
        editResult("fpu2")
        editButtons {
            editButton("Choose a JSON file") {
                OpenFilePicker(
                    trigger = EventTriggers.onClick(),
                    fileType = fileFileType("json"),
                    outputType = mapObject(),
                    events = {
                        setTextFromIncoming(EventTriggers.onSuccess(), "fpu2_result", "Imported: <||>")
                        setText(EventTriggers.onCancelled(), "fpu2_result", "Nothing imported")
                        failureShown("fpu2", "That is not a JSON object")
                    }
                )
            }
            resetOnly("fpu2")
        }
    }
)
