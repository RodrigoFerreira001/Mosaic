package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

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
import dev.catbit.mosaic.server.builder.event.builders.file.platformFile
import dev.catbit.mosaic.server.builder.event.builders.file.singleFile
import dev.catbit.mosaic.server.builder.event.builders.networking.DownloadFile
import dev.catbit.mosaic.server.builder.event.builders.networking.DownloadFileToDisk
import dev.catbit.mosaic.server.builder.event.builders.networking.DownloadFileToMemory
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.SetIncomingDataToNetworkParamsHolderUrl
import dev.catbit.mosaic.server.builder.event.builders.networking.UploadFile
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.event.builders.networking.httpPost
import dev.catbit.mosaic.server.builder.event.builders.networking.httpPut
import dev.catbit.mosaic.server.builder.event.builders.networking.timeout
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal fun networkingTransferEventsEditorial() = mapOf(
    "DownloadFileToMemory" to downloadToMemoryEditorial(),
    "DownloadFileToDisk" to downloadToDiskEditorial(),
    "DownloadFile" to downloadFileEditorial(),
    "UploadFile" to uploadFileEditorial(),
    "SetIncomingDataToNetworkParamsHolderUrl" to stagedUrlEditorial(),
)

private fun sampleFileUrl(kilobytes: Int, millis: Int = 1200) = BuildConfig.BASE_URL + "/sample-file?kb=$kilobytes&ms=$millis"

private const val UPLOAD_SOURCE_FILE = "net_upload_source.bin"

private fun downloadFlow(prefix: String): EventSchemaBuilderScope.() -> Unit = {
    setText(EventTriggers.onStart(), "${prefix}_result", "onStart")
    setTextFromIncoming(EventTriggers.onDownloadProgress(), "${prefix}_result", "onDownloadProgress · <||>")
    setTextFromIncoming(EventTriggers.onDownloadFinish(), "${prefix}_result", "onDownloadFinish · <||>")
    setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_result", "onSuccess · <||>")
    setTextFromIncoming(EventTriggers.onDownloadFailure(), "${prefix}_result", "onDownloadFailure · <||>")
    setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "onFailure · <||>")
}

private fun TileSchemaBuilderScope.reset(prefix: String) {
    editButton("Reset", tonal = false) { setText(EventTriggers.onClick(), "${prefix}_result", "Nothing sent yet") }
}

private val downloadTriggers = listOf("onStart", "onDownloadProgress", "onDownloadFinish", "onSuccess", "onDownloadFailure", "onFailure")

private fun TileSchemaBuilderScope.triggerBoard(prefix: String, names: List<String> = downloadTriggers) {
    names.forEach { name ->
        SimpleText(id = "${prefix}_t_$name", text = "$name: not fired", typography = typographyBodyMedium(), style = editFull)
    }
}

private fun resetBoard(prefix: String, names: List<String> = downloadTriggers): EventSchemaBuilderScope.() -> Unit = {
    names.forEach { name -> setText(EventTriggers.onClick(), "${prefix}_t_$name", "$name: not fired") }
}

private fun boardFlow(prefix: String, withDiskSpace: Boolean = false): EventSchemaBuilderScope.() -> Unit = {
    setText(EventTriggers.onStart(), "${prefix}_t_onStart", "onStart: fired")
    setTextFromIncoming(EventTriggers.onDownloadProgress(), "${prefix}_t_onDownloadProgress", "onDownloadProgress: last value <||>")
    setTextFromIncoming(EventTriggers.onDownloadFinish(), "${prefix}_t_onDownloadFinish", "onDownloadFinish: <||>")
    setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_t_onSuccess", "onSuccess: <||>")
    setTextFromIncoming(EventTriggers.onDownloadFailure(), "${prefix}_t_onDownloadFailure", "onDownloadFailure: <||>")
    setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_t_onFailure", "onFailure: <||>")
}

private fun downloadToMemoryEditorial() = ShowroomEditorial(
    summary = "Downloads a file into memory and reports the progress on the way.",
    overview = "DownloadFileToMemory fetches the URL and keeps the whole content in memory, without writing anything to disk. While it runs, onDownloadProgress fires repeatedly with the progress as a number from 0 to 1.\n\n" +
        "When it finishes, onDownloadFinish and then onSuccess fire, both carrying the downloaded content as a ByteArray. If it fails, onDownloadFailure and then onFailure fire, both carrying the Throwable.",
    use = listOf(
        "The content is small and is used right away, such as an image or a JSON file to show.",
        "The file must not be left on the device.",
        "A progress bar is needed while the content arrives.",
    ),
    avoid = listOf(
        "Large files: all of the content sits in memory at once. Use DownloadFileToDisk.",
        "The file has to be kept for later: it is lost when the app closes.",
        "A plain API call with no progress: SendNetworkRequest is simpler.",
    ),
    mainDemo = {
        editResult("dfm")
        editButtons {
            editButton("Download 256 KB") {
                DownloadFileToMemory(trigger = EventTriggers.onClick(), url = sampleFileUrl(256), method = httpGet(), events = downloadFlow("dfm"))
            }
            reset("dfm")
        }
    },
    replacesVariations = true,
    propertyGuide = downloadToMemoryGuides(),
    useCases = listOf(progressBarUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "On the web the download runs on XMLHttpRequest, which only has a whole-request timeout: of the timeouts, only requestTimeoutMillis applies, and without it the download has no timeout."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "The progress only moves when the server sends the size of the file. Without it the progress never fires and you only get onStart and the result."
        ),
    ),
    related = listOf(
        eventRelation("DownloadFileToDisk", "Keep the file in the app's storage"),
        eventRelation("DownloadFile", "Hand the file to the user's Downloads"),
        eventRelation("SendNetworkRequest", "A request without progress"),
    ),
)

private fun downloadToMemoryGuides() = listOf(
    ShowroomPropertyGuide(
        name = "url",
        signature = "String? · default null",
        description = "The address downloaded. A status outside 2xx, an unreachable address or a timeout ends the download with onDownloadFailure and onFailure. When it is null, the URL staged by SetIncomingDataToNetworkParamsHolderUrl is used; with neither, the download fails with a MissingRequestUrlException. A url written in the event wins over a staged one.",
        demo = {
            editResult("dmu")
            editButtons {
                editButton("A file that exists") {
                    DownloadFileToMemory(trigger = EventTriggers.onClick(), url = sampleFileUrl(64, 600), method = httpGet(), events = downloadFlow("dmu"))
                }
                editButton("Status 404", tonal = false) {
                    DownloadFileToMemory(trigger = EventTriggers.onClick(), url = BuildConfig.BASE_URL + "/status/404", method = httpGet(), events = downloadFlow("dmu"))
                }
                editButton("Nobody answers", tonal = false) {
                    DownloadFileToMemory(trigger = EventTriggers.onClick(), url = "http://localhost:1/nothing", method = httpGet(), events = downloadFlow("dmu"))
                }
                editButton("No url, one staged", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("v" to sampleFileUrl(64, 600)), singleAccessMode("v")) },
                        events = {
                            SetIncomingDataToNetworkParamsHolderUrl(
                                trigger = EventTriggers.onSuccess(),
                                events = { DownloadFileToMemory(trigger = EventTriggers.onSuccess(), method = httpGet(), events = downloadFlow("dmu")) }
                            )
                        }
                    )
                }
                editButton("No url, none staged", tonal = false) {
                    DownloadFileToMemory(trigger = EventTriggers.onClick(), method = httpGet(), events = downloadFlow("dmu"))
                }
                reset("dmu")
            }
        },
        code = """
            DownloadFileToMemory(
                trigger = EventTriggers.onClick(),
                url = "https://cdn.example.com/photo.jpg",
                method = httpGet()
            )

            SetIncomingDataToNetworkParamsHolderUrl(
                trigger = EventTriggers.onSuccess(),
                events = { DownloadFileToMemory(trigger = EventTriggers.onSuccess(), method = httpGet()) }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "method, body and headers",
        signature = "HttpMethod · Any? · Map<String, String>?",
        description = "They shape the request just like in SendNetworkRequest. A GET with a body fails with a GetRequestWithBodyException before anything is sent, and the staged body, headers and query parameters are picked up too.",
        demo = {
            editResult("dmb")
            editButtons {
                editButton("POST with a body") {
                    DownloadFileToMemory(
                        trigger = EventTriggers.onClick(),
                        url = BuildConfig.BASE_URL + "/echo",
                        method = httpPost(),
                        body = mapOf("report" to "monthly"),
                        headers = mapOf("x-demo-note" to "download"),
                        events = downloadFlow("dmb")
                    )
                }
                editButton("GET with a body", tonal = false) {
                    DownloadFileToMemory(
                        trigger = EventTriggers.onClick(),
                        url = sampleFileUrl(64, 600),
                        method = httpGet(),
                        body = mapOf("report" to "monthly"),
                        events = downloadFlow("dmb")
                    )
                }
                reset("dmb")
            }
        },
        code = """
            DownloadFileToMemory(
                trigger = EventTriggers.onClick(),
                url = "https://api.example.com/reports/export",
                method = httpPost(),
                body = mapOf("report" to "monthly"),
                headers = mapOf("Authorization" to "Bearer abc123")
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "timeouts",
        signature = "TimeoutsSchema? · default null",
        description = "A download that exceeds the request timeout ends with onDownloadFailure and onFailure. On the web only requestTimeoutMillis applies.",
        demo = {
            editResult("dmt")
            editButtons {
                editButton("Takes 3s, limit 1s") {
                    DownloadFileToMemory(
                        trigger = EventTriggers.onClick(),
                        url = sampleFileUrl(64, 3000),
                        method = httpGet(),
                        timeouts = timeout(requestTimeoutMillis = 1000),
                        events = downloadFlow("dmt")
                    )
                }
                editButton("Takes 1s, limit 5s", tonal = false) {
                    DownloadFileToMemory(
                        trigger = EventTriggers.onClick(),
                        url = sampleFileUrl(64, 1000),
                        method = httpGet(),
                        timeouts = timeout(requestTimeoutMillis = 5000),
                        events = downloadFlow("dmt")
                    )
                }
                reset("dmt")
            }
        },
        code = """
            DownloadFileToMemory(
                trigger = EventTriggers.onClick(),
                url = "https://cdn.example.com/video.mp4",
                method = httpGet(),
                timeouts = timeout(requestTimeoutMillis = 120_000)
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "events",
        signature = "onStart, onDownloadProgress, onDownloadFinish, onSuccess, onDownloadFailure, onFailure",
        description = "onStart comes first. Then onDownloadProgress repeats, and the end is either onDownloadFinish followed by onSuccess, or onDownloadFailure followed by onFailure.",
        points = listOf(
            "onDownloadProgress carries the progress as a number from 0 to 1.",
            "onDownloadFinish and onSuccess carry the same value: the downloaded content as a ByteArray.",
            "onDownloadFailure and onFailure carry the same Throwable, and the error is logged.",
        ),
        demo = {
            triggerBoard("dme")
            editButtons {
                editButton("Download 512 KB") {
                    resetBoard("dme")()
                    DownloadFileToMemory(trigger = EventTriggers.onClick(), url = sampleFileUrl(512, 2000), method = httpGet(), events = boardFlow("dme"))
                }
                editButton("Status 404", tonal = false) {
                    resetBoard("dme")()
                    DownloadFileToMemory(trigger = EventTriggers.onClick(), url = BuildConfig.BASE_URL + "/status/404", method = httpGet(), events = boardFlow("dme"))
                }
                editButton("Reset", tonal = false) { resetBoard("dme")() }
            }
        },
        code = """
            DownloadFileToMemory(
                trigger = EventTriggers.onClick(),
                url = "https://cdn.example.com/photo.jpg",
                method = httpGet(),
                events = {
                    UpdateTiles(trigger = EventTriggers.onDownloadProgress(), updates = { update("bar", mappedIncomingTileUpdateData("progress" to "<||>")) })
                    UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("status", inlineTileUpdateData("text" to "Done")) })
                    UpdateTiles(trigger = EventTriggers.onFailure(), updates = { update("status", inlineTileUpdateData("text" to "Failed")) })
                }
            )
        """.trimIndent()
    ),
)

private fun progressBarUseCase() = ShowroomUseCase(
    title = "A download with a progress label",
    scenario = "A download of a large image shows how far it is while it runs and says when it is done.",
    code = """
        DownloadFileToMemory(
            trigger = EventTriggers.onClick(),
            url = "https://cdn.example.com/poster.png",
            method = httpGet(),
            events = {
                UpdateTiles(trigger = EventTriggers.onDownloadProgress(), updates = { update("label", mappedIncomingTileUpdateData("text" to "Downloading <||>")) })
                UpdateTiles(trigger = EventTriggers.onSuccess(), updates = { update("label", inlineTileUpdateData("text" to "Ready")) })
            }
        )
    """.trimIndent(),
    demo = {
        editResult("dmc")
        editButtons {
            editButton("Download 1 MB") {
                DownloadFileToMemory(
                    trigger = EventTriggers.onClick(),
                    url = sampleFileUrl(1024, 2500),
                    method = httpGet(),
                    events = {
                        setTextFromIncoming(EventTriggers.onDownloadProgress(), "dmc_result", "Downloading, progress <||>")
                        setText(EventTriggers.onSuccess(), "dmc_result", "Ready")
                        setText(EventTriggers.onFailure(), "dmc_result", "Could not download")
                    }
                )
            }
            reset("dmc")
        }
    }
)

private fun downloadToDiskEditorial() = ShowroomEditorial(
    summary = "Downloads a file into the app's own storage and reports the progress.",
    overview = "DownloadFileToDisk saves the file under targetFileName in the client's file storage, where GetFile and DeleteFiles can reach it afterwards. The file stays after the app closes.\n\n" +
        "onDownloadProgress fires while it downloads. At the end onDownloadFinish and then onSuccess fire, both carrying targetFileName. A failure fires onDownloadFailure and then onFailure with the Throwable. A device out of space fires onInsufficientDiskSpace instead of both failure triggers.",
    use = listOf(
        "The file is used later or more than once: a PDF, a database, an update package.",
        "The file is too large to keep in memory.",
    ),
    avoid = listOf(
        "The file must reach the user's Downloads folder: use DownloadFile.",
        "The content is small and used once: DownloadFileToMemory leaves nothing behind.",
    ),
    mainDemo = {
        editResult("dfd")
        editButtons {
            editButton("Download 256 KB") {
                DownloadFileToDisk(trigger = EventTriggers.onClick(), url = sampleFileUrl(256), method = httpGet(), targetFileName = "net_demo_disk.bin", events = downloadFlow("dfd"))
            }
            editButton("Delete the file", tonal = false) {
                DeleteFiles(
                    trigger = EventTriggers.onClick(),
                    target = singleFile("net_demo_disk.bin"),
                    events = {
                        setText(EventTriggers.onSuccess(), "dfd_result", "File deleted")
                        setTextFromIncoming(EventTriggers.onFailure(), "dfd_result", "Could not delete · <||>")
                    }
                )
            }
            reset("dfd")
        }
    },
    replacesVariations = true,
    propertyGuide = downloadToDiskGuides(),
    useCases = listOf(downloadThenReadUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "On the web the file goes into the browser's private file system, not into the user's Downloads. The XHR download reads the whole answer before writing, so the file appears only at the end."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "When the device runs out of space, onInsufficientDiskSpace fires instead of onDownloadFailure and onFailure, and the partial file is deleted. Wire it if the screen has to react to this case. It could not be forced in the demos."
        ),
    ),
    related = listOf(
        eventRelation("GetFile", "Read the saved file back"),
        eventRelation("DeleteFiles", "Remove it"),
        eventRelation("DownloadFile", "Hand the file to the user's Downloads"),
        eventRelation("DownloadFileToMemory", "Keep the content in memory"),
    ),
)

private fun downloadToDiskGuides() = listOf(
    ShowroomPropertyGuide(
        name = "targetFileName",
        signature = "String · required",
        description = "The name the file is saved under. onDownloadFinish and onSuccess carry this same name, so a child event can read the file with GetFile.",
        demo = {
            editResult("ddn")
            editButtons {
                editButton("Save as report.bin") {
                    DownloadFileToDisk(trigger = EventTriggers.onClick(), url = sampleFileUrl(64, 600), method = httpGet(), targetFileName = "net_report.bin", events = downloadFlow("ddn"))
                }
                editButton("Save as photo.bin", tonal = false) {
                    DownloadFileToDisk(trigger = EventTriggers.onClick(), url = sampleFileUrl(64, 600), method = httpGet(), targetFileName = "net_photo.bin", events = downloadFlow("ddn"))
                }
                editButton("Delete both", tonal = false) {
                    DeleteFiles(
                        trigger = EventTriggers.onClick(),
                        target = dev.catbit.mosaic.server.builder.event.builders.file.multipleFiles(listOf("net_report.bin", "net_photo.bin")),
                        events = { setText(EventTriggers.onSuccess(), "ddn_result", "Files deleted") }
                    )
                }
                reset("ddn")
            }
        },
        code = """
            DownloadFileToDisk(
                trigger = EventTriggers.onClick(),
                url = "https://cdn.example.com/manual.pdf",
                method = httpGet(),
                targetFileName = "manual.pdf"
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "url, method, body, headers and timeouts",
        signature = "the same as in DownloadFileToMemory",
        description = "They shape the request exactly like in DownloadFileToMemory, including the staged body, headers and query parameters. A null url uses the staged URL, and with none staged the download fails with a MissingRequestUrlException.",
        demo = {
            editResult("ddu")
            editButtons {
                editButton("Status 404") {
                    DownloadFileToDisk(trigger = EventTriggers.onClick(), url = BuildConfig.BASE_URL + "/status/404", method = httpGet(), targetFileName = "net_missing.bin", events = downloadFlow("ddu"))
                }
                editButton("Takes 3s, limit 1s", tonal = false) {
                    DownloadFileToDisk(
                        trigger = EventTriggers.onClick(),
                        url = sampleFileUrl(64, 3000),
                        method = httpGet(),
                        targetFileName = "net_slow.bin",
                        timeouts = timeout(requestTimeoutMillis = 1000),
                        events = downloadFlow("ddu")
                    )
                }
                editButton("No url, one staged", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("v" to sampleFileUrl(64, 600)), singleAccessMode("v")) },
                        events = {
                            SetIncomingDataToNetworkParamsHolderUrl(
                                trigger = EventTriggers.onSuccess(),
                                events = { DownloadFileToDisk(trigger = EventTriggers.onSuccess(), method = httpGet(), targetFileName = "net_staged.bin", events = downloadFlow("ddu")) }
                            )
                        }
                    )
                }
                editButton("No url, none staged", tonal = false) {
                    DownloadFileToDisk(trigger = EventTriggers.onClick(), method = httpGet(), targetFileName = "net_staged.bin", events = downloadFlow("ddu"))
                }
                reset("ddu")
            }
        },
        code = """
            DownloadFileToDisk(
                trigger = EventTriggers.onClick(),
                url = "https://cdn.example.com/manual.pdf",
                method = httpGet(),
                targetFileName = "manual.pdf",
                timeouts = timeout(requestTimeoutMillis = 120_000)
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "events",
        signature = "onStart, onDownloadProgress, onDownloadFinish, onSuccess, onDownloadFailure, onFailure, onInsufficientDiskSpace",
        description = "The same triggers as DownloadFileToMemory, with two differences: the data of the success triggers is the file name, and onInsufficientDiskSpace exists.",
        points = listOf(
            "onInsufficientDiskSpace replaces onDownloadFailure and onFailure when the device is out of space, carrying the InsufficientDiskSpaceException. The partial file is deleted.",
            "The out-of-space detection matches the platform's error message. An unrecognized message falls back to the regular failure triggers.",
        ),
        demo = {
            triggerBoard("dde")
            editButtons {
                editButton("Download 512 KB") {
                    resetBoard("dde")()
                    DownloadFileToDisk(trigger = EventTriggers.onClick(), url = sampleFileUrl(512, 2000), method = httpGet(), targetFileName = "net_events.bin", events = boardFlow("dde"))
                }
                editButton("Status 404", tonal = false) {
                    resetBoard("dde")()
                    DownloadFileToDisk(trigger = EventTriggers.onClick(), url = BuildConfig.BASE_URL + "/status/404", method = httpGet(), targetFileName = "net_events_missing.bin", events = boardFlow("dde"))
                }
                editButton("Reset", tonal = false) { resetBoard("dde")() }
            }
        },
        code = """
            DownloadFileToDisk(
                trigger = EventTriggers.onClick(),
                url = "https://cdn.example.com/map.pack",
                method = httpGet(),
                targetFileName = "map.pack",
                events = {
                    DisplaySnackbar(trigger = EventTriggers.onInsufficientDiskSpace(), message = "Free some space and try again")
                    DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Map saved")
                }
            )
        """.trimIndent()
    ),
)

private fun downloadThenReadUseCase() = ShowroomUseCase(
    title = "Save a file, then read it back",
    scenario = "A download saves the file and its onSuccess hands the file name to GetFile, which reads the content from storage.",
    code = """
        DownloadFileToDisk(
            trigger = EventTriggers.onClick(),
            url = "https://cdn.example.com/avatar.png",
            method = httpGet(),
            targetFileName = "avatar.png",
            events = {
                GetFile(trigger = EventTriggers.onSuccess(), fileName = "avatar.png", outputType = base64())
            }
        )
    """.trimIndent(),
    demo = {
        editResult("ddc")
        editButtons {
            editButton("Download and read it back") {
                DownloadFileToDisk(
                    trigger = EventTriggers.onClick(),
                    url = sampleFileUrl(1, 400),
                    method = httpGet(),
                    targetFileName = "net_read_back.bin",
                    events = {
                        GetFile(
                            trigger = EventTriggers.onSuccess(),
                            fileName = "net_read_back.bin",
                            events = {
                                setText(EventTriggers.onSuccess(), "ddc_result", "Saved, and read back from storage")
                                setTextFromIncoming(EventTriggers.onFailure(), "ddc_result", "Could not read · <||>")
                            }
                        )
                        setText(EventTriggers.onFailure(), "ddc_result", "Could not download")
                    }
                )
            }
            editButton("Delete the file", tonal = false) {
                DeleteFiles(trigger = EventTriggers.onClick(), target = singleFile("net_read_back.bin"), events = { setText(EventTriggers.onSuccess(), "ddc_result", "File deleted") })
            }
            reset("ddc")
        }
    }
)

private fun downloadFileEditorial() = ShowroomEditorial(
    summary = "Downloads a file and hands it to the device's own Downloads destination.",
    overview = "DownloadFile saves the file where the user expects downloads to be. On the web the browser starts its normal download; on Android the system DownloadManager does it; on desktop and iOS the platform's download location is used. targetFileName is the name shown to the user and mimeType describes the content.\n\n" +
        "The events are the same as DownloadFileToDisk, with onCancelled in place of the disk-space trigger: when the user cancels the download, only onCancelled fires, with no data, and neither failure trigger.",
    use = listOf(
        "The user asked to keep the file: a receipt, an export, a report.",
        "The file is meant to be opened by other apps.",
    ),
    avoid = listOf(
        "The app itself reads the file afterwards: it cannot reach the user's Downloads folder, use DownloadFileToDisk.",
        "The content is shown right away: DownloadFileToMemory is enough.",
    ),
    mainDemo = {
        editResult("dff")
        editButtons {
            editButton("Download 64 KB (saves a file)") {
                DownloadFile(
                    trigger = EventTriggers.onClick(),
                    url = sampleFileUrl(64, 800),
                    method = httpGet(),
                    targetFileName = "mosaic-sample.bin",
                    mimeType = "application/octet-stream",
                    events = downloadFlow("dff")
                )
            }
            editButton("Status 404", tonal = false) {
                DownloadFile(
                    trigger = EventTriggers.onClick(),
                    url = BuildConfig.BASE_URL + "/status/404",
                    method = httpGet(),
                    targetFileName = "missing.bin",
                    events = downloadFlow("dff")
                )
            }
            reset("dff")
        }
    },
    replacesVariations = true,
    propertyGuide = downloadFileGuides(),
    useCases = listOf(exportUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "On Android the transfer is handed to the system DownloadManager, which ignores timeouts. On the web only requestTimeoutMillis applies, and mimeType is not used: the browser infers the type from the extension of targetFileName."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "On the web the browser decides what to do with the file: it may save it, ask where, or block it. The event only knows that the bytes were handed over."
        ),
    ),
    related = listOf(
        eventRelation("DownloadFileToDisk", "Keep the file inside the app"),
        eventRelation("DownloadFileToMemory", "Keep the content in memory"),
        eventRelation("SendNetworkRequest", "A request without a file"),
    ),
)

private fun downloadFileGuides() = listOf(
    ShowroomPropertyGuide(
        name = "targetFileName and mimeType",
        signature = "String · String? (default null)",
        description = "targetFileName is the name the user sees and is passed on as the data of onDownloadFinish and onSuccess. mimeType describes the content to the platform and may be null.",
        demo = {
            editResult("dfn")
            editButtons {
                editButton("Status 404 with a name") {
                    DownloadFile(
                        trigger = EventTriggers.onClick(),
                        url = BuildConfig.BASE_URL + "/status/404",
                        method = httpGet(),
                        targetFileName = "invoice.pdf",
                        mimeType = "application/pdf",
                        events = downloadFlow("dfn")
                    )
                }
                reset("dfn")
            }
        },
        code = """
            DownloadFile(
                trigger = EventTriggers.onClick(),
                url = "https://api.example.com/invoices/42.pdf",
                method = httpGet(),
                targetFileName = "invoice-42.pdf",
                mimeType = "application/pdf"
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "url, method, body, headers and timeouts",
        signature = "the same as in DownloadFileToMemory",
        description = "They shape the request exactly like in DownloadFileToMemory, including the staged body, headers and query parameters. A POST with a body is how an export with filters is requested. A null url uses the staged URL, and with none staged the download fails with a MissingRequestUrlException. In the demo below the staged URL answers 404, so the proof that it was used is the 404 and no file is saved.",
        demo = {
            editResult("dfu")
            editButtons {
                editButton("Takes 3s, limit 1s") {
                    DownloadFile(
                        trigger = EventTriggers.onClick(),
                        url = sampleFileUrl(64, 3000),
                        method = httpGet(),
                        targetFileName = "slow.bin",
                        timeouts = timeout(requestTimeoutMillis = 1000),
                        events = downloadFlow("dfu")
                    )
                }
                editButton("GET with a body", tonal = false) {
                    DownloadFile(
                        trigger = EventTriggers.onClick(),
                        url = sampleFileUrl(64, 600),
                        method = httpGet(),
                        body = mapOf("a" to 1),
                        targetFileName = "body.bin",
                        events = downloadFlow("dfu")
                    )
                }
                editButton("No url, one staged", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("v" to BuildConfig.BASE_URL + "/status/404"), singleAccessMode("v")) },
                        events = {
                            SetIncomingDataToNetworkParamsHolderUrl(
                                trigger = EventTriggers.onSuccess(),
                                events = { DownloadFile(trigger = EventTriggers.onSuccess(), method = httpGet(), targetFileName = "staged.bin", events = downloadFlow("dfu")) }
                            )
                        }
                    )
                }
                editButton("No url, none staged", tonal = false) {
                    DownloadFile(trigger = EventTriggers.onClick(), method = httpGet(), targetFileName = "staged.bin", events = downloadFlow("dfu"))
                }
                reset("dfu")
            }
        },
        code = """
            DownloadFile(
                trigger = EventTriggers.onClick(),
                url = "https://api.example.com/reports/export",
                method = httpPost(),
                body = mapOf("from" to "2026-01-01"),
                targetFileName = "report.csv",
                mimeType = "text/csv"
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "events",
        signature = "onStart, onDownloadProgress, onDownloadFinish, onSuccess, onDownloadFailure, onFailure, onCancelled",
        description = "The same as DownloadFileToDisk, with the data of the success triggers being targetFileName.",
        points = listOf(
            "onCancelled fires when the user cancels the download. It carries no data, and neither onDownloadFailure nor onFailure fires.",
            "The browser does not report a cancel to the page, so onCancelled does not happen on the web.",
        ),
        demo = {
            editResult("dfe")
            editButtons {
                editButton("Status 500") {
                    DownloadFile(
                        trigger = EventTriggers.onClick(),
                        url = BuildConfig.BASE_URL + "/status/500",
                        method = httpGet(),
                        targetFileName = "broken.bin",
                        events = downloadFlow("dfe")
                    )
                }
                reset("dfe")
            }
        },
        code = """
            DownloadFile(
                trigger = EventTriggers.onClick(),
                url = "https://api.example.com/invoices/42.pdf",
                method = httpGet(),
                targetFileName = "invoice-42.pdf",
                events = {
                    DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Saved to Downloads")
                    DisplaySnackbar(trigger = EventTriggers.onCancelled(), message = "Download cancelled")
                }
            )
        """.trimIndent()
    ),
)

private fun exportUseCase() = ShowroomUseCase(
    title = "Export a report",
    scenario = "The user taps Export, the server builds a CSV from the filters sent in the body, and the file lands in Downloads with a message.",
    code = """
        DownloadFile(
            trigger = EventTriggers.onClick(),
            url = "https://api.example.com/reports/export",
            method = httpPost(),
            body = mapOf("from" to "2026-01-01", "to" to "2026-01-31"),
            targetFileName = "report-january.csv",
            mimeType = "text/csv",
            events = {
                DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Report saved")
                DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Could not export")
            }
        )
    """.trimIndent(),
    demo = {
        editResult("dfc")
        editButtons {
            editButton("Export with a server error") {
                DownloadFile(
                    trigger = EventTriggers.onClick(),
                    url = BuildConfig.BASE_URL + "/status/500",
                    method = httpPost(),
                    body = mapOf("from" to "2026-01-01", "to" to "2026-01-31"),
                    targetFileName = "report-january.csv",
                    mimeType = "text/csv",
                    events = {
                        setText(EventTriggers.onSuccess(), "dfc_result", "Report saved")
                        setText(EventTriggers.onFailure(), "dfc_result", "Could not export")
                    }
                )
            }
            reset("dfc")
        }
    }
)

private fun EventSchemaBuilderScope.uploadSourceFile(events: EventSchemaBuilderScope.() -> Unit) {
    DownloadFileToDisk(
        trigger = EventTriggers.onClick(),
        url = sampleFileUrl(64, 300),
        method = httpGet(),
        targetFileName = UPLOAD_SOURCE_FILE,
        events = {
            GetFile(trigger = EventTriggers.onSuccess(), fileName = UPLOAD_SOURCE_FILE, outputType = platformFile(), events = events)
            setText(EventTriggers.onFailure(), "ulp_result", "Could not prepare the file")
        }
    )
}

private fun uploadOutcome(prefix: String): EventSchemaBuilderScope.() -> Unit = {
    setText(EventTriggers.onStart(), "${prefix}_result", "onStart")
    setTextFromIncoming(EventTriggers.onUploadProgress(), "${prefix}_result", "onUploadProgress · <||>")
    setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_result", "onSuccess · <|method|> · <|receivedBytes|> bytes · <|contentType|>")
    setText(EventTriggers.onFailure(), "${prefix}_result", "onFailure, no data was passed")
    setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "onFailure · <||>")
}

private fun uploadFileEditorial() = ShowroomEditorial(
    summary = "Uploads the file in the incoming data to a URL and reports the progress.",
    overview = "UploadFile takes the PlatformFile that reaches it, sends it to the URL and reports progress while it goes. The file comes from OpenFilePicker or GetFile with the PlatformFile output.\n\n" +
        "When it ends, the response is handled like in SendNetworkRequest: a JSON answer is parsed into maps, lists and primitives and anything else stays as bytes. The demos below prepare a small file with DownloadFileToDisk and GetFile, then upload it to the sample server's upload-sink endpoint, which answers how many bytes it received.",
    use = listOf(
        "Sending a photo or a document chosen by the user to a pre-signed storage URL.",
        "Large files: the upload streams the file and reports progress.",
    ),
    avoid = listOf(
        "Small JSON payloads: SendNetworkRequest is simpler.",
        "The data is not a file: the event fails when the incoming data is not a PlatformFile.",
    ),
    mainDemo = {
        editResult("ulp")
        editButtons {
            editButton("Upload a 64 KB file") {
                uploadSourceFile {
                    UploadFile(trigger = EventTriggers.onSuccess(), url = uploadSinkUrl, method = httpPut(), contentType = "application/octet-stream", events = uploadOutcome("ulp"))
                }
            }
            editButton("Without a file", tonal = false) {
                UploadFile(trigger = EventTriggers.onClick(), url = uploadSinkUrl, events = uploadOutcome("ulp"))
            }
            editButton("Reset", tonal = false) {
                DeleteFiles(trigger = EventTriggers.onClick(), target = singleFile(UPLOAD_SOURCE_FILE), events = { setText(EventTriggers.inline(), "ulp_result", "Nothing sent yet") })
                setText(EventTriggers.onClick(), "ulp_result", "Nothing sent yet")
            }
        }
    },
    replacesVariations = true,
    propertyGuide = uploadFileGuides(),
    useCases = listOf(profilePhotoUseCase()),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "When the incoming data is not a PlatformFile, onFailure fires before onStart and with no data. No request is sent."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "The default request timeout covers the whole upload, so large files need a higher requestTimeoutMillis. On the web only requestTimeoutMillis applies, and without it there is no timeout."
        ),
    ),
    related = listOf(
        eventRelation("OpenFilePicker", "Let the user choose the file"),
        eventRelation("GetFile", "Read a saved file as a PlatformFile"),
        eventRelation("SetIncomingDataToNetworkParamsHolderUrl", "Stage the upload address"),
        eventRelation("SendNetworkRequest", "A request without a file"),
    ),
)

private fun uploadFileGuides() = listOf(
    ShowroomPropertyGuide(
        name = "incomingData",
        signature = "required · PlatformFile",
        description = "The file that is uploaded. Anything else, or no data, fires onFailure before onStart and logs the error.",
        demo = {
            editResult("uli")
            editButtons {
                editButton("A PlatformFile") {
                    uploadSourceFile {
                        UploadFile(trigger = EventTriggers.onSuccess(), url = uploadSinkUrl, events = uploadOutcome("uli"))
                    }
                }
                editButton("No data", tonal = false) {
                    UploadFile(trigger = EventTriggers.onClick(), url = uploadSinkUrl, events = uploadOutcome("uli"))
                }
                editButton("A String", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("v" to "not a file"), singleAccessMode("v")) },
                        events = {
                            UploadFile(trigger = EventTriggers.onSuccess(), url = uploadSinkUrl, events = uploadOutcome("uli"))
                        }
                    )
                }
                reset("uli")
            }
        },
        code = """
            OpenFilePicker(
                trigger = EventTriggers.onClick(),
                events = {
                    UploadFile(trigger = EventTriggers.onSuccess(), url = "https://storage.example.com/upload/abc", method = httpPut())
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "url",
        signature = "String? · default null",
        description = "Where the file is sent. When it is null, the URL staged by SetIncomingDataToNetworkParamsHolderUrl is used; with neither, the upload fails with a MissingRequestUrlException.",
        demo = {
            editResult("ulu")
            editButtons {
                editButton("With a URL") {
                    uploadSourceFile { UploadFile(trigger = EventTriggers.onSuccess(), url = uploadSinkUrl, events = uploadOutcome("ulu")) }
                }
                editButton("No URL and none staged", tonal = false) {
                    uploadSourceFile { UploadFile(trigger = EventTriggers.onSuccess(), events = uploadOutcome("ulu")) }
                }
                editButton("A URL that answers 404", tonal = false) {
                    uploadSourceFile { UploadFile(trigger = EventTriggers.onSuccess(), url = BuildConfig.BASE_URL + "/status/404", events = uploadOutcome("ulu")) }
                }
                reset("ulu")
            }
        },
        code = """
            UploadFile(
                trigger = EventTriggers.onSuccess(),
                url = "https://storage.example.com/upload/abc",
                method = httpPut()
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "method, headers and contentType",
        signature = "HttpMethod · default PUT, Map<String, String>?, String?",
        description = "The method defaults to PUT, which is what pre-signed storage URLs expect; GET is rejected with a GetRequestWithBodyException. contentType is sent as the Content-Type of the body, and the headers are added to the request.",
        points = listOf(
            "With a null contentType the web client sets no Content-Type of its own and the browser decides; in the demos the server received application/octet-stream.",
        ),
        demo = {
            editResult("ulm")
            editButtons {
                editButton("PUT, octet-stream") {
                    uploadSourceFile {
                        UploadFile(trigger = EventTriggers.onSuccess(), url = uploadSinkUrl, method = httpPut(), contentType = "application/octet-stream", events = uploadOutcome("ulm"))
                    }
                }
                editButton("POST, image/png", tonal = false) {
                    uploadSourceFile {
                        UploadFile(trigger = EventTriggers.onSuccess(), url = uploadSinkUrl, method = httpPost(), contentType = "image/png", events = uploadOutcome("ulm"))
                    }
                }
                editButton("GET", tonal = false) {
                    uploadSourceFile {
                        UploadFile(trigger = EventTriggers.onSuccess(), url = uploadSinkUrl, method = httpGet(), events = uploadOutcome("ulm"))
                    }
                }
                reset("ulm")
            }
        },
        code = """
            UploadFile(
                trigger = EventTriggers.onSuccess(),
                url = "https://storage.example.com/upload/abc",
                method = httpPut(),
                headers = mapOf("x-amz-acl" to "private"),
                contentType = "image/png"
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "timeouts",
        signature = "TimeoutsSchema? · default null",
        description = "Per-upload limits built with timeout(). The default request timeout covers the whole upload.",
        demo = {
            editResult("ult")
            editButtons {
                editButton("Limit of 1 ms") {
                    uploadSourceFile {
                        UploadFile(trigger = EventTriggers.onSuccess(), url = uploadSinkUrl, timeouts = timeout(requestTimeoutMillis = 1), events = uploadOutcome("ult"))
                    }
                }
                reset("ult")
            }
        },
        code = """
            UploadFile(
                trigger = EventTriggers.onSuccess(),
                url = "https://storage.example.com/upload/abc",
                timeouts = timeout(requestTimeoutMillis = 300_000)
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "events",
        signature = "onStart, onUploadProgress, onNetworkResponse(status), onNetworkFailure(status), onSuccess, onFailure",
        description = "onStart comes after the file was checked. onUploadProgress repeats with a number from 0 to 1. The answer fires one outcome: the status-specific event when declared, or onSuccess or onFailure.",
        demo = {
            editResult("ule")
            editButtons {
                editButton("Declare onNetworkResponse(200)") {
                    uploadSourceFile {
                        UploadFile(
                            trigger = EventTriggers.onSuccess(),
                            url = uploadSinkUrl,
                            events = {
                                setTextFromIncoming(EventTriggers.onNetworkResponse(200), "ule_result", "onNetworkResponse(200), onSuccess did not fire · <|receivedBytes|> bytes")
                                setText(EventTriggers.onSuccess(), "ule_result", "onSuccess")
                            }
                        )
                    }
                }
                editButton("Declare onNetworkFailure(404)", tonal = false) {
                    uploadSourceFile {
                        UploadFile(
                            trigger = EventTriggers.onSuccess(),
                            url = BuildConfig.BASE_URL + "/status/404",
                            events = {
                                setText(EventTriggers.onNetworkFailure(404), "ule_result", "onNetworkFailure(404), onFailure did not fire")
                                setText(EventTriggers.onFailure(), "ule_result", "onFailure")
                            }
                        )
                    }
                }
                reset("ule")
            }
        },
        code = """
            UploadFile(
                trigger = EventTriggers.onSuccess(),
                url = "https://storage.example.com/upload/abc",
                events = {
                    UpdateTiles(trigger = EventTriggers.onUploadProgress(), updates = { update("bar", mappedIncomingTileUpdateData("progress" to "<||>")) })
                    DisplaySnackbar(trigger = EventTriggers.onNetworkFailure(403), message = "The link expired")
                    DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Uploaded")
                }
            )
        """.trimIndent()
    ),
)

private fun profilePhotoUseCase() = ShowroomUseCase(
    title = "Upload a profile photo",
    scenario = "The user picks a photo and it is sent to a pre-signed URL. A 403 means the link expired and gets its own message.",
    code = """
        OpenFilePicker(
            trigger = EventTriggers.onClick(),
            events = {
                UploadFile(
                    trigger = EventTriggers.onSuccess(),
                    url = "https://storage.example.com/upload/abc",
                    contentType = "image/jpeg",
                    events = {
                        DisplaySnackbar(trigger = EventTriggers.onNetworkFailure(403), message = "The link expired")
                        DisplaySnackbar(trigger = EventTriggers.onSuccess(), message = "Photo updated")
                        DisplaySnackbar(trigger = EventTriggers.onFailure(), message = "Upload failed")
                    }
                )
            }
        )
    """.trimIndent(),
    demo = {
        editResult("ulc")
        editButtons {
            editButton("Upload with a valid link") {
                uploadSourceFile {
                    UploadFile(
                        trigger = EventTriggers.onSuccess(),
                        url = uploadSinkUrl,
                        events = {
                            setText(EventTriggers.onNetworkFailure(403), "ulc_result", "The link expired")
                            setText(EventTriggers.onSuccess(), "ulc_result", "Photo updated")
                            setText(EventTriggers.onFailure(), "ulc_result", "Upload failed")
                        }
                    )
                }
            }
            editButton("Upload with an expired link", tonal = false) {
                uploadSourceFile {
                    UploadFile(
                        trigger = EventTriggers.onSuccess(),
                        url = BuildConfig.BASE_URL + "/status/403",
                        events = {
                            setText(EventTriggers.onNetworkFailure(403), "ulc_result", "The link expired")
                            setText(EventTriggers.onSuccess(), "ulc_result", "Photo updated")
                            setText(EventTriggers.onFailure(), "ulc_result", "Upload failed")
                        }
                    )
                }
            }
            reset("ulc")
        }
    }
)

private fun stagedUrlEditorial() = ShowroomEditorial(
    summary = "Keeps the incoming String as the address of the next upload.",
    overview = "The incoming data must be a String. It is stored as the URL, and the next network event that has no url of its own uses it: SendNetworkRequest, DownloadFile, DownloadFileToDisk, DownloadFileToMemory or UploadFile.\n\n" +
        "A request that has its own url ignores the staged one. With no url anywhere, the request fails with a MissingRequestUrlException.",
    use = listOf(
        "The address is not known when the screen is built: a pre-signed URL that a SendNetworkRequest returns.",
    ),
    avoid = listOf(
        "A fixed address: write it in the url of the event.",
        "Staging a URL and then leaving it unused: the next request of any kind clears it, used or not.",
    ),
    mainDemo = {
        editResult("sdu")
        editButtons {
            editButton("Stage a URL, then upload") {
                uploadSourceFile {
                    GetData(
                        trigger = EventTriggers.onSuccess(),
                        readings = { reading(inlineData("v" to uploadSinkUrl), singleAccessMode("v")) },
                        events = {
                            SetIncomingDataToNetworkParamsHolderUrl(
                                trigger = EventTriggers.onSuccess(),
                                events = {
                                    GetFile(
                                        trigger = EventTriggers.onSuccess(),
                                        fileName = UPLOAD_SOURCE_FILE,
                                        outputType = platformFile(),
                                        events = { UploadFile(trigger = EventTriggers.onSuccess(), events = uploadOutcome("sdu")) }
                                    )
                                }
                            )
                        }
                    )
                }
            }
            reset("sdu")
        }
    },
    replacesVariations = true,
    propertyGuide = stagedUrlGuides(),
    useCases = listOf(
        ShowroomUseCase(
            title = "Upload to a link the server just issued",
            scenario = "A request asks the server for an upload link. The link is staged and the upload that follows uses it without knowing it in advance.",
            code = """
                SendNetworkRequest(
                    trigger = EventTriggers.onClick(),
                    url = "https://api.example.com/upload-link",
                    method = httpGet(),
                    events = {
                        TransformData(trigger = EventTriggers.onSuccess(), template = "<|url|>", events = {
                            SetIncomingDataToNetworkParamsHolderUrl(
                                trigger = EventTriggers.onSuccess(),
                                events = {
                                    GetFile(
                                        trigger = EventTriggers.onSuccess(),
                                        fileName = "avatar.jpg",
                                        outputType = platformFile(),
                                        events = { UploadFile(trigger = EventTriggers.onSuccess(), contentType = "image/jpeg") }
                                    )
                                }
                            )
                        })
                    }
                )
            """.trimIndent(),
            demo = {
                editResult("sdc1")
                editButtons {
                    editButton("Stage a link, then upload") {
                        uploadSourceFile {
                            GetData(
                                trigger = EventTriggers.onSuccess(),
                                readings = { reading(inlineData("v" to uploadSinkUrl), singleAccessMode("v")) },
                                events = {
                                    SetIncomingDataToNetworkParamsHolderUrl(
                                        trigger = EventTriggers.onSuccess(),
                                        events = {
                                            GetFile(
                                                trigger = EventTriggers.onSuccess(),
                                                fileName = UPLOAD_SOURCE_FILE,
                                                outputType = platformFile(),
                                                events = { UploadFile(trigger = EventTriggers.onSuccess(), events = uploadOutcome("sdc1")) }
                                            )
                                        }
                                    )
                                }
                            )
                        }
                    }
                    reset("sdc1")
                }
            }
        ),
    ),
    callouts = listOf(
        ShowroomCalloutContent(
            ShowroomCalloutKind.WARNING,
            "No data is passed on after staging, so a child receives no incoming data. A PlatformFile has to be read again after this event, as the demos do with GetFile."
        ),
        ShowroomCalloutContent(
            ShowroomCalloutKind.INFO,
            "An event with its own url ignores the staged one, and the next request of any kind clears it."
        ),
    ),
    related = listOf(
        eventRelation("UploadFile", "Sends a file to the staged URL"),
        eventRelation("SendNetworkRequest", "Requests the staged URL"),
        eventRelation("GetFile", "Reads the file to upload"),
    ),
)

private fun stagedUrlGuides() = listOf(
    ShowroomPropertyGuide(
        name = "incomingData",
        signature = "required · String",
        description = "The address, stored as it is. A value that is not a String, or no value, fires onFailure, stores nothing and logs the error.",
        demo = {
            editResult("sui")
            editButtons {
                editButton("A String") {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("v" to uploadSinkUrl), singleAccessMode("v")) },
                        events = {
                            SetIncomingDataToNetworkParamsHolderUrl(trigger = EventTriggers.onSuccess(), events = {
                                setText(EventTriggers.onSuccess(), "sui_result", "onSuccess, the URL was staged")
                                setText(EventTriggers.onFailure(), "sui_result", "onFailure, nothing was staged")
                            })
                        }
                    )
                }
                editButton("A map", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("v" to mapOf("url" to uploadSinkUrl)), singleAccessMode("v")) },
                        events = {
                            SetIncomingDataToNetworkParamsHolderUrl(trigger = EventTriggers.onSuccess(), events = {
                                setText(EventTriggers.onSuccess(), "sui_result", "onSuccess, the URL was staged")
                                setText(EventTriggers.onFailure(), "sui_result", "onFailure, nothing was staged")
                            })
                        }
                    )
                }
                editButton("Nothing to stage", tonal = false) {
                    SetIncomingDataToNetworkParamsHolderUrl(trigger = EventTriggers.onClick(), events = {
                        setText(EventTriggers.onSuccess(), "sui_result", "onSuccess, the URL was staged")
                        setText(EventTriggers.onFailure(), "sui_result", "onFailure, nothing was staged")
                    })
                }
                reset("sui")
            }
        },
        code = """
            SendNetworkRequest(
                trigger = EventTriggers.onClick(),
                url = "https://api.example.com/upload-link",
                method = httpGet(),
                events = {
                    SetIncomingDataToNetworkParamsHolderUrl(trigger = EventTriggers.onSuccess())
                }
            )
        """.trimIndent()
    ),
    ShowroomPropertyGuide(
        name = "Who uses the staged URL",
        signature = "every network event with a null url",
        description = "A SendNetworkRequest without url sends to the staged URL, and with its own url it ignores it. The same holds for the downloads and UploadFile. No data is passed on after staging, so the child receives no incoming data, not a file.",
        demo = {
            editResult("suw")
            editButtons {
                editButton("Request without url") {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("v" to BuildConfig.BASE_URL + "/echo?staged=yes"), singleAccessMode("v")) },
                        events = {
                            SetIncomingDataToNetworkParamsHolderUrl(
                                trigger = EventTriggers.onSuccess(),
                                events = {
                                    SendNetworkRequest(
                                        trigger = EventTriggers.onSuccess(),
                                        method = httpGet(),
                                        events = {
                                            setTextFromIncoming(EventTriggers.onSuccess(), "suw_result", "Sent to the staged URL, the query it received was <|query|>")
                                            setText(EventTriggers.onFailure(), "suw_result", "onFailure")
                                        }
                                    )
                                }
                            )
                        }
                    )
                }
                editButton("Request with its own url", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("v" to BuildConfig.BASE_URL + "/echo?staged=yes"), singleAccessMode("v")) },
                        events = {
                            SetIncomingDataToNetworkParamsHolderUrl(
                                trigger = EventTriggers.onSuccess(),
                                events = {
                                    SendNetworkRequest(
                                        trigger = EventTriggers.onSuccess(),
                                        url = BuildConfig.BASE_URL + "/status/404",
                                        method = httpGet(),
                                        events = {
                                            setText(EventTriggers.onSuccess(), "suw_result", "Sent to the staged URL, which the request should have ignored")
                                            setText(EventTriggers.onFailure(), "suw_result", "Sent to its own url, which answered 404. The staged URL was ignored")
                                        }
                                    )
                                }
                            )
                        }
                    )
                }
                editButton("UploadFile right after staging", tonal = false) {
                    GetData(
                        trigger = EventTriggers.onClick(),
                        readings = { reading(inlineData("v" to uploadSinkUrl), singleAccessMode("v")) },
                        events = {
                            SetIncomingDataToNetworkParamsHolderUrl(
                                trigger = EventTriggers.onSuccess(),
                                events = {
                                    UploadFile(
                                        trigger = EventTriggers.onSuccess(),
                                        events = {
                                            setText(EventTriggers.onSuccess(), "suw_result", "Uploaded")
                                            setText(EventTriggers.onFailure(), "suw_result", "onFailure, no data is forwarded after staging, so UploadFile received no file")
                                        }
                                    )
                                }
                            )
                        }
                    )
                }
                reset("suw")
            }
        },
        code = """
            SetIncomingDataToNetworkParamsHolderUrl(
                trigger = EventTriggers.onSuccess(),
                events = {
                    SendNetworkRequest(
                        trigger = EventTriggers.onSuccess(),
                        url = "https://api.example.com/other",
                        method = httpGet()
                    )
                }
            )
        """.trimIndent()
    ),
)
