package dev.catbit.mosaic.sample.server.dsl.tiles.showroom

fun eventCatalogData(name: String): ShowroomCatalogData? = when (name) {
    "CheckForReceivedData" -> eventCheckForReceivedData()
    "EvaluateData" -> eventEvaluateData()
    "GetData" -> eventGetData()
    "ProcessData" -> eventProcessData()
    "RemoveData" -> eventRemoveData()
    "SendData" -> eventSendData()
    "TransformData" -> eventTransformData()
    "UpdateData" -> eventUpdateData()
    "RunEvents" -> eventRunEvents()
    "RunCancellableEvents" -> eventRunCancellableEvents()
    "CancelEvents" -> eventCancelEvents()
    "TriggerEvent" -> eventTriggerEvent()
    "UpdateEvents" -> eventUpdateEvents()
    "DeleteFiles" -> eventDeleteFiles()
    "GetFile" -> eventGetFile()
    "ListFiles" -> eventListFiles()
    "OpenFilePicker" -> eventOpenFilePicker()
    "SaveFile" -> eventSaveFile()
    "TakePicture" -> eventTakePicture()
    "GetImageFromGallery" -> eventGetImageFromGallery()
    "ToggleMenu" -> eventToggleMenu()
    "TogglePopup" -> eventTogglePopup()
    "Navigate" -> eventNavigate()
    "NavigateUp" -> eventNavigateUp()
    "NavigateClearingStack" -> eventNavigateClearingStack()
    "DownloadFile" -> eventDownloadFile()
    "DownloadFileToDisk" -> eventDownloadFileToDisk()
    "DownloadFileToMemory" -> eventDownloadFileToMemory()
    "SendNetworkRequest" -> eventSendNetworkRequest()
    "SetIncomingDataToNetworkParamsHolderBody" -> eventSetIncomingDataToNetworkParamsHolderBody()
    "SetIncomingDataToNetworkParamsHolderHeaders" -> eventSetIncomingDataToNetworkParamsHolderHeaders()
    "SetIncomingDataToNetworkParamsHolderQueryParameters" -> eventSetIncomingDataToNetworkParamsHolderQueryParameters()
    "SetIncomingDataToNetworkParamsHolderUrl" -> eventSetIncomingDataToNetworkParamsHolderUrl()
    "UploadFile" -> eventUploadFile()
    "DisplayBottomSheet" -> eventDisplayBottomSheet()
    "DismissBottomSheet" -> eventDismissBottomSheet()
    "DisplayModalBottomSheet" -> eventDisplayModalBottomSheet()
    "DismissModalBottomSheet" -> eventDismissModalBottomSheet()
    "DisplayDialog" -> eventDisplayDialog()
    "DismissDialog" -> eventDismissDialog()
    "DisplayNavigationDrawer" -> eventDisplayNavigationDrawer()
    "DismissNavigationDrawer" -> eventDismissNavigationDrawer()
    "DisplaySnackbar" -> eventDisplaySnackbar()
    "DismissSnackbar" -> eventDismissSnackbar()
    "StopRefreshing" -> eventStopRefreshing()
    "GetScreen" -> eventGetScreen()
    "RefreshScreen" -> eventRefreshScreen()
    "ChangeScreenState" -> eventChangeScreenState()
    "PlayAnimation" -> eventPlayAnimation()
    "PauseAnimation" -> eventPauseAnimation()
    "ResumeAnimation" -> eventResumeAnimation()
    "StopAnimation" -> eventStopAnimation()
    "SeekAnimation" -> eventSeekAnimation()
    "ScrollColumnTile" -> eventScrollColumnTile()
    "ScrollRowTile" -> eventScrollRowTile()
    "ScrollPagerTile" -> eventScrollPagerTile()
    "RequestPermission" -> eventRequestPermission()
    "BroadcastToSystem" -> eventBroadcastToSystem()
    "CheckIfHasInternetConnection" -> eventCheckIfHasInternetConnection()
    "DropCaches" -> eventDropCaches()
    "OpenExternalLink" -> eventOpenExternalLink()
    "SetTheme" -> eventSetTheme()
    "ResetTheme" -> eventResetTheme()
    "SetColorMode" -> eventSetColorMode()
    "AddTiles" -> eventAddTiles()
    "CheckIfTileContainsChildren" -> eventCheckIfTileContainsChildren()
    "GetTileChildrenCount" -> eventGetTileChildrenCount()
    "ReloadLazyTiles" -> eventReloadLazyTiles()
    "RemoveTiles" -> eventRemoveTiles()
    "ReplaceTiles" -> eventReplaceTiles()
    "UpdateTiles" -> eventUpdateTiles()
    "WipeTiles" -> eventWipeTiles()
    "StartCountdownTimer" -> eventStartCountdownTimer()
    "StartTimeLoop" -> eventStartTimeLoop()
    else -> null
}

private fun eventCheckForReceivedData() = ShowroomCatalogData(
    category = "Data",
    properties = listOf(
        ShowroomProperty("dataKey", "String", "required", "Key looked up in DataMailer."),
    ),
    triggers = "OnDataReceived (value exists, passed as incoming data) then OnSuccess (same value) — both fire together when found. OnFailure (no incoming data) when nothing is there.",
    notes = "incomingData not consumed. DataMailer is a one-shot channel — reading removes the entry, so a second CheckForReceivedData for the same key gets OnFailure.",
)

private fun eventEvaluateData() = ShowroomCatalogData(
    category = "Data",
    properties = listOf(
        ShowroomProperty("expression", "Expression", "required", "Boolean expression tree — see below."),
    ),
    triggers = "OnSuccess (expression is true, incomingData forwarded unchanged), OnFailure (expression is false, incomingData forwarded — or evaluation threw, in which case the Throwable is passed instead and the error is logged).",
    notes = "an operation applied to a value of the wrong runtime type (e.g. isBiggerThan on a String) evaluates to false, it never throws. incomingData is read by any incomingData() leaf and always forwarded downstream regardless of which branch fires.",
)

private fun eventGetData() = ShowroomCatalogData(
    category = "Data",
    properties = listOf(
        ShowroomProperty("readings", "block, one entry per reading(dataSource, accessMode)", "required", "Values to read — see below."),
    ),
    triggers = "OnStart (before any reading runs), OnSuccess (all readings resolved, assembled result as incoming data), OnFailure (aborts on the first problem — a Single reading resolving to null, a missing Batch id with allowMissingData = false, or a Full database read error — a failed Single/Batch database read is treated as a missing value).",
    notes = "result shape depends on the mix of access modes — Full, and Batch without unwrapValuesToList, produce a map keyed by data id; Batch with unwrapValuesToList produces a list; with only Single readings, one reading emits the bare value and several emit a list. A map result wins over a list result when the two mix. A Tile source resolves through its dataKey; the id in the access mode only names the entry in the result, and an empty TextField exposes nothing, so it reads as missing. incomingData not consumed.",
)

private fun eventProcessData() = ShowroomCatalogData(
    category = "Data",
    properties = listOf(
        ShowroomProperty("processWith", "String", "required", "Id of the registered DataProcessor to invoke."),
    ),
    triggers = "OnSuccess (processor returned successfully, no data forwarded), OnFailure (processor returned failure — Throwable as incoming data; or no processor registered under processWith; or incomingData was null — no data in either of those two cases).",
    notes = "incomingData is required — the event fails immediately if it's null, without even looking up the processor. The framework registers one processor, EVENT_RUNNER, which decodes incomingData as an event (a map) or a list of events and runs them inline, without trigger matching; a map that is not a valid event makes it fail with the decoding exception, and a value that is neither a map nor a list is accepted and ignored (OnSuccess still fires).",
)

private fun eventRemoveData() = ShowroomCatalogData(
    category = "Data",
    properties = listOf(
        ShowroomProperty("deletions", "block, one entry per addDeletion(dataSource, accessMode)", "required", "Values to remove."),
    ),
    triggers = "OnSuccess (every deletion completed, no data forwarded), OnFailure (at least one database deletion failed — fired once at the end, after every deletion was attempted).",
    notes = "all deletions are attempted regardless of earlier failures — there's no early abort. accessMode = fullAccessMode() wipes the entire source. incomingData not consumed.",
)

private fun eventSendData() = ShowroomCatalogData(
    category = "Data",
    properties = listOf(
        ShowroomProperty("dataKey", "String", "required", "Key the value is stored under."),
        ShowroomProperty("data", "AnySerializable?", "null", "Value to send; falls back to incomingData when omitted."),
    ),
    triggers = "OnSuccess (value posted, no data forwarded), OnFailure (both data and incomingData are null — nothing to send, error logged).",
    notes = "the value sent is data when it's non-null, otherwise incomingData — the field ?: incomingData fallback convention (see architecture.md §5).",
)

private fun eventTransformData() = ShowroomCatalogData(
    category = "Data",
    properties = listOf(
        ShowroomProperty("template", "AnySerializable", "required (1st overload)", "Template applied to incomingData — string, map or list, with <|path|>/</path/> placeholders."),
        ShowroomProperty("eventTemplate", "block", "{} (2nd overload)", "Alternate form — see Notes."),
        ShowroomProperty("applyPerItem", "Boolean", "false", "When true and incomingData is a list, applies the template to each item separately (placeholders resolve against the item: <"),
    ),
    triggers = "OnSuccess (template applied, transformed value as incoming data), OnFailure (applying the template threw — Throwable as incoming data, error logged).",
    notes = "incomingData is the input the template is applied to — required for the placeholders to resolve against anything. Placeholders: <|path|> keeps the native type when it is the whole template string; </path/> always yields a string; text around a placeholder yields a string. A path uses dots for map keys and [n] for list items, and an empty path is the whole value. A missing key, a key step on a non-map, an index step on a non-list, an index out of range, an invalid index, or a null resolved inside surrounding text throws and fires OnFailure. There are two DSL overloads: one taking a literal template value, another taking eventTemplate (an EventSchemaBuilderScope block) — used when the template itself needs to be built from nested event-builder helpers rather than a plain literal. applyPerItem: turns one template into a list of results — e.g. a list of file paths into a list of DeleteFiles events (eventTemplate = { DeleteFiles(trigger = EventTriggers.inline(), target = singleFile(\"<||>\")) }) that ProcessData(processWith = \"EVENT_RUNNER\") then runs.",
)

private fun eventUpdateData() = ShowroomCatalogData(
    category = "Data",
    properties = listOf(
        ShowroomProperty("updates", "block, one entry per update(dataSource, updateData)", "required", "Writes to perform."),
    ),
    triggers = "OnSuccess (every write completed, no data forwarded), OnFailure (at least one database write failed — fired once at the end, after every write was attempted, each failure logged).",
    notes = "in-memory data holders accept null (stored as a null entry: a Single read reports it missing, a Full read lists it as null); the local databases don't support null yet — entries resolving to null are silently skipped there instead of written. Updates targeting navigation data, a tile, or an inline source are silently ignored. incoming* variants are the only ones that read incomingData. Explicit variants are the only way to write a value that is itself a map/record intact under one key — the other variants would spread its keys instead.",
)

private fun eventRunEvents() = ShowroomCatalogData(
    category = "Event orchestration",
    properties = listOf(
    ),
    triggers = "OnSuccess (every event in the list ran without throwing, no data forwarded), OnFailure (at least one threw — fired once at the end, after all were attempted, each failure logged).",
    notes = "unlike every other event in this catalog, RunEvents.events is not filtered by trigger before running — every entry runs, unconditionally, in order. Each one is run guarded, so one failing event doesn't stop the rest. The event manager already catches and logs whatever a built-in event throws, so with built-in events OnFailure effectively never fires. An entry that declares OnSuccess or OnFailure runs twice: once in the list with the incoming data, and once more when RunEvents fires that trigger, without data — declare entries with EventTriggers.inline().",
)

private fun eventRunCancellableEvents() = ShowroomCatalogData(
    category = "Event orchestration",
    properties = listOf(
        ShowroomProperty("cancellableEventId", "String", "required", "Key the job is registered under — a global namespace, not scoped per screen (see architecture.md §4)."),
        ShowroomProperty("tieToScreenLifecycle", "Boolean", "false", "false: the job keeps running after the user left the screen, until it ends or a CancelEvents stops it. true: it is cancelled and removed when the screen that started it leaves the back stack (a screen only covered by another one keeps its jobs)."),
    ),
    triggers = "OnSuccess (as soon as the job is registered, not when the events finish — fire-and-forget), OnFailure (events is null, nothing to run).",
    notes = "same \"events is the payload, not a chain\" behavior as RunEvents. Runs in its own coroutine scope, so this event returns immediately after registering the job — it never waits for the wrapped events to complete. An entry that declares OnSuccess runs twice (at registration without data, and inside the job): declare entries with EventTriggers.inline(). Without tieToScreenLifecycle a countdown or loop inside the job keeps firing after the user left the screen, and a countdown still fires OnTimeFinish; with it they stop with the screen. Starting the same id again replaces the previous job together with its setting.",
)

private fun eventCancelEvents() = ShowroomCatalogData(
    category = "Event orchestration",
    properties = listOf(
        ShowroomProperty("cancellableEventId", "String", "required", "Key of the job to cancel."),
    ),
    triggers = "OnSuccess (a running job was found and cancelled, no data forwarded), OnFailure (nothing registered under that id — either it never ran or already finished; a NoSuchElementException is passed as incoming data).",
    notes = "incomingData not consumed. Cancelling an id that already finished on its own is a normal OnFailure, not an exceptional case to guard against separately.",
)

private fun eventTriggerEvent() = ShowroomCatalogData(
    category = "Event orchestration",
    properties = listOf(
        ShowroomProperty("eventId", "String", "required", "Id of the target event, looked up anywhere in the screen's tile tree."),
    ),
    triggers = "OnSuccess (target event ran, no data forwarded), OnFailure (no event registered under eventId — no data, logged). A target that throws is caught and logged by the event manager, so TriggerEvent still fires OnSuccess.",
    notes = "incomingData is forwarded unchanged to the event being run. The lookup searches the whole screen's tile tree (recursively, including nested navigation graphs' parent screens), not just the current tile.",
)

private fun eventUpdateEvents() = ShowroomCatalogData(
    category = "Event orchestration",
    properties = listOf(
        ShowroomProperty("updates", "block, one entry per update(eventId, data)", "required", "Patches to apply."),
    ),
    triggers = "OnSuccess (every update applied, no data forwarded), OnFailure (at least one update failed, typically because no event carries that id — fired once at the end, after all updates were attempted).",
    notes = "data is merged into the target event's own parameters as a shallow JSON patch, the same mechanism UpdateTiles uses on tiles. All updates are attempted regardless of earlier failures. incomingData not consumed. This is also how infinite-scroll pagination advances the page: a SendNetworkRequest's own url gets rewritten to the next page from inside its own success response — see skill/mosaic-server/SKILL.md §9.",
)

private fun eventDeleteFiles() = ShowroomCatalogData(
    category = "File system",
    properties = listOf(
        ShowroomProperty("target", "DeleteTarget", "required", "Which files to delete — singleFile(fileName) for one, multipleFiles(fileNames) for a list."),
    ),
    triggers = "OnSuccess (every deletion completed, no data forwarded), OnFailure (at least one deletion failed — fired once, after all were attempted; the first Throwable as incoming data, every error logged).",
    notes = "incomingData not consumed. With multipleFiles every file is attempted even after one fails. A file that does not exist counts as a failure (NoSuchElementException). Deleting the root (an empty name or /) deletes the files directly inside it and keeps the root; subdirectories and the files inside them stay. Paths are relative to the storage root and normalised (a backslash counts as a slash, \"..\" never climbs above the root); the app's local database lives in a separate directory that no path reaches. To delete a list only known at runtime (e.g. the result of ListFiles), build one DeleteFiles per item with TransformData(applyPerItem = true) and run them with ProcessData(processWith = \"EVENT_RUNNER\") — see ListFiles.",
)

private fun eventGetFile() = ShowroomCatalogData(
    category = "File system",
    properties = listOf(
        ShowroomProperty("fileName", "String", "required", "File to read."),
        ShowroomProperty("outputType", "FileOutputType", "arrayOfBytes()", "Shape of the emitted content — arrayOfBytes() (raw ByteArray), flowOfBytes() (streamed chunks, for large files), platformFile() (platform file handle), mapObject() (bytes decoded as JSON map), base64() (base64 string)."),
    ),
    triggers = "OnSuccess (content in the chosen shape as incoming data), OnFailure (read failed, no file exists under fileName — NoSuchElementException — or MapObject decoding failed; Throwable as incoming data, logged).",
    notes = "incomingData not consumed.",
)

private fun eventListFiles() = ShowroomCatalogData(
    category = "File system",
    properties = listOf(
        ShowroomProperty("directory", "String", "required", "Directory to list, relative to the storage root."),
    ),
    triggers = "OnSuccess (the directory holds files — List<String> of paths as incoming data), OnEmptyDir (the directory exists but holds no files — no data), OnFailure (the directory doesn't exist — DirNotFoundException — or listing failed; Throwable as incoming data, logged).",
    notes = "incomingData not consumed. Returned paths are relative to the storage root, so they can be passed directly to GetFile/DeleteFiles as file names. The paths are sorted alphabetically, and an empty directory or / lists the storage root. A directory that only holds subdirectories fires OnEmptyDir. Paths are normalised like any other (\"..\" never climbs above the root) and the app's local database lives in a separate directory, so it is never listed. Typical use: after DownloadFileToDisk fires OnInsufficientDiskSpace, list the cached files to let the user pick what to clear. To delete all of them at once: ListFiles → TransformData(applyPerItem = true, eventTemplate = { DeleteFiles(trigger = EventTriggers.inline(), target = singleFile(\"<||>\")) }) → ProcessData(processWith = \"EVENT_RUNNER\").",
)

private fun eventOpenFilePicker() = ShowroomCatalogData(
    category = "File system",
    properties = listOf(
        ShowroomProperty("fileType", "FileType", "required", "What can be picked — imageFileType(), videoFileType(), imageAndVideoFileType(), or fileFileType(vararg extensions) for arbitrary files narrowed by extension."),
        ShowroomProperty("pickMode", "PickMode", "required", "Currently only singlePickMode() exists."),
        ShowroomProperty("outputType", "FileOutputType", "platformFile()", "Shape of the emitted content — same 5 options as GetFile, different default."),
    ),
    triggers = "OnSuccess (file picked and read, content as incoming data), OnCancelled (user dismissed the picker without choosing, no data), OnFailure (MapObject decoding failed, or the picker itself threw — Throwable as incoming data).",
    notes = "on the web fileType reaches the browser as its accept list and the chosen file is not checked again. Default outputType is platformFile() here, but arrayOfBytes() on GetFile — the two events share the FileOutputType enum but not its default. incomingData not consumed.",
)

private fun eventSaveFile() = ShowroomCatalogData(
    category = "File system",
    properties = listOf(
        ShowroomProperty("fileName", "String", "required", "File to write."),
        ShowroomProperty("overrideIfExists", "Boolean", "required (no default)", "When false, the event first checks whether fileName already exists and refuses to write if so."),
    ),
    triggers = "OnSuccess (written, no data forwarded), OnFailure — three distinct causes, all logged: incomingData missing or not a ByteArray (IllegalArgumentException), overrideIfExists = false and the file already exists (IllegalStateException), or the write itself failed (its own Throwable).",
    notes = "incomingData is required and must be a ByteArray — this is the only way content reaches the event, there's no literal-content parameter. A blank fileName fails with an IllegalArgumentException. Paths are relative to the storage root and normalised (a backslash counts as a slash, \"..\" never climbs above the root); the app's local database lives in a separate directory that no path reaches.",
)

private fun eventTakePicture() = ShowroomCatalogData(
    category = "Image",
    properties = listOf(
        ShowroomProperty("compression", "CompressionScheme?", "null", "byQuality(percent) or byTargetSize(kb) — when set, re-encodes the capture to WebP, upright (EXIF orientation applied). byTargetSize gives the best quality found that fits in the size, or quality 0 when none fits. null emits the original bytes untouched."),
        ShowroomProperty("resize", "ImageResizeOptions?", "null", "imageResizeOptions(maxLongEdgePx = 2560, downscaleOnly = true, maintainAspectRatio = true). Only takes effect alongside a non-null compression; default resize options apply when left null there. maxLongEdgePx = null keeps the original size. downscaleOnly = false enlarges a smaller image to the limit. maintainAspectRatio = false applies the limit to each side on its own (with downscaleOnly = false too, the result is a square)."),
        ShowroomProperty("outputType", "OutputType (ArrayOfBytes/Base64)", "pictureArrayOfBytes()", "Shape of the emitted image — pictureArrayOfBytes()/pictureBase64()."),
    ),
    triggers = "OnSuccess (image in the chosen shape as incoming data), OnCancelled (camera returned nothing, e.g. user backed out), OnFailure (capturing or compressing threw — Throwable as incoming data).",
    notes = "incomingData not consumed. resize is silently a no-op if compression is null. On the web the camera is a full-screen browser preview; a missing camera or a refused permission fires OnFailure with the browser's error, and only the Cancelar button fires OnCancelled.",
)

private fun eventGetImageFromGallery() = ShowroomCatalogData(
    category = "Image",
    properties = listOf(
        ShowroomProperty("compression", "CompressionScheme?", "null", "Same as TakePicture — re-encodes when set."),
        ShowroomProperty("resize", "ImageResizeOptions?", "null", "Same as TakePicture — only effective alongside compression."),
        ShowroomProperty("outputType", "OutputType (ArrayOfBytes/Base64)", "galleryArrayOfBytes()", "galleryArrayOfBytes()/galleryBase64()."),
    ),
    triggers = "OnSuccess (image as incoming data), OnCancelled (picker dismissed without a choice), OnFailure (reading or compressing threw — Throwable as incoming data).",
    notes = "its OutputType/compression helpers are separate functions from TakePicture's (gallery* vs. picture* prefix) even though the underlying types have the same shape — not shared between the two events. incomingData not consumed. Without compression the picked file is not checked and is emitted as bytes; with it, a file that is not an image ends in OnFailure.",
)

private fun eventToggleMenu() = ShowroomCatalogData(
    category = "Menu & popup",
    properties = listOf(
        ShowroomProperty("menuId", "String", "required", "Id of the target Menu tile."),
    ),
    triggers = "OnSuccess (signal reached the tile, no data forwarded), OnFailure (no tile with menuId currently mounted — Throwable as incoming data, logged).",
    notes = "incomingData not consumed. Picking an item does not close the menu: wire a ToggleMenu onto the item's click. A tap outside an open menu only dismisses it; in the web client it did not reach the tile underneath. If the id belongs to a tile of another type, the toggle is ignored and OnSuccess still fires.",
)

private fun eventTogglePopup() = ShowroomCatalogData(
    category = "Menu & popup",
    properties = listOf(
        ShowroomProperty("popupId", "String", "required", "Id of the target Popup tile."),
    ),
    triggers = "OnSuccess (signal reached the tile, no data forwarded), OnFailure (no tile with popupId currently mounted — Throwable as incoming data, logged).",
    notes = "incomingData not consumed. Wired to the anchor's click, it needs the Popup to be focusable = true: with the default false, the tap that dismisses an open popup also reaches the anchor and this event reopens it. With focusable = true, a tap outside an open popup only dismisses it; in the web client it did not reach the tile underneath. If the id belongs to a tile of another type, the toggle is ignored and OnSuccess still fires.",
)

private fun eventNavigate() = ShowroomCatalogData(
    category = "Navigation",
    properties = listOf(
        ShowroomProperty("destination", "String", "required", "Screen id to navigate to."),
        ShowroomProperty("navigatorId", "String", "required (no default anywhere in the framework — see architecture.md §4)", "Which registered navigator's back stack to push onto (\"root\" is the app's own, by convention)."),
        ShowroomProperty("popUpTo", "PopUpTo? — poppingUpTo(destination, inclusive)", "null", "Pops entries up to destination before pushing the new one; a destination not in the back stack pops nothing."),
        ShowroomProperty("launchSingleTop", "Boolean", "true", "Does nothing when the destination is already the current entry; with false, a new entry of it is pushed with its own data."),
        ShowroomProperty("data", "Map<String, AnySerializable>?", "null", "Literal navigation arguments — wins over incomingData on key collision. Takes no null value."),
    ),
    triggers = "OnSuccess (navigation performed, no data forwarded), OnFailure (no navigator registered under navigatorId, or the navigator's graph does not declare destination — nothing is pushed, no data, logged).",
    notes = "navigation arguments the destination receives are incomingData merged with data, data winning on key collision — only map-shaped incomingData contributes, and its null values are dropped (navigation arguments are never null); data itself takes no null — the DSL does not compile one, and a null in the JSON makes the event fail to decode. With launchSingleTop (the default), navigating to the screen already on top does nothing at all — no push, no popUpTo, no new data — and OnSuccess still fires. The destination's GetScreen/RefreshScreen sends them as query parameters of its request, so values for the next screen go here and are not staged beforehand.",
)

private fun eventNavigateUp() = ShowroomCatalogData(
    category = "Navigation",
    properties = listOf(
        ShowroomProperty("navigatorId", "String", "required", "Which registered navigator to pop."),
    ),
    triggers = "OnSuccess (entry popped, no data forwarded), OnFailure (no navigator registered, or its back stack has a single entry (the last entry is never popped) — nothing is popped, no data, logged).",
    notes = "incomingData not consumed.",
)

private fun eventNavigateClearingStack() = ShowroomCatalogData(
    category = "Navigation",
    properties = listOf(
        ShowroomProperty("destination", "String", "required", "Screen id to navigate to."),
        ShowroomProperty("navigatorId", "String", "required", "Which registered navigator's back stack to clear and push onto."),
        ShowroomProperty("launchSingleTop", "Boolean", "true", "Avoids stacking a second copy when the destination is already the current entry."),
        ShowroomProperty("data", "Map<String, AnySerializable>?", "null", "Same merge-with-incomingData semantics as Navigate."),
    ),
    triggers = "OnSuccess (navigation performed, no data forwarded), OnFailure (no navigator registered, or refused — no data, logged).",
    notes = "launchSingleTop works as in Navigate: with true, clearing to the screen already on top does nothing and OnSuccess still fires. Same incomingData+data merge rule as Navigate. The destination's GetScreen/RefreshScreen sends them as query parameters of its request, so values for the next screen go here and are not staged beforehand.",
)

private fun eventDownloadFile() = ShowroomCatalogData(
    category = "Networking",
    properties = listOf(
        ShowroomProperty("url", "String?", "null", "Endpoint — falls back to the URL staged in NetworkParametersHolder (see SetIncomingDataToNetworkParamsHolderUrl) when omitted; with neither, fails with MissingRequestUrlException."),
        ShowroomProperty("method", "HttpMethod", "required", "HTTP method — httpGet(), httpPost(), httpPut(), httpDelete(), httpPatch(), httpHead(), httpOptions(), httpTrace(), httpQuery()."),
        ShowroomProperty("body", "AnySerializable?", "null", "Request body."),
        ShowroomProperty("headers", "Map<String, String>?", "null", "Request headers."),
        ShowroomProperty("targetFileName", "String", "required", "Name the downloaded file is saved under."),
        ShowroomProperty("mimeType", "String?", "null", "Content type describing the saved file."),
        ShowroomProperty("timeouts", "TimeoutsSchema?", "null", "Request, connect and socket timeout overrides, built with timeout(requestTimeoutMillis, connectTimeoutMillis, socketTimeoutMillis); null fields keep the client default."),
    ),
    triggers = "OnStart (before the download begins), OnDownloadProgress (repeatedly, progress as incoming data), then either OnDownloadFinish + OnSuccess (both carrying targetFileName) or OnDownloadFailure + OnFailure (both carrying the Throwable, logged) — or OnCancelled alone (user cancelled; neither failure trigger fires in that case).",
    notes = "the only one of the 3 download events with an OnCancelled trigger — it's the only one whose destination (the platform's public download UI) can be interactively cancelled by the user. incomingData not consumed. Timeouts: same as UploadFile — set timeouts for large files. On Android this event goes through the system DownloadManager, which ignores timeouts; on the web only requestTimeoutMillis applies, and without it the transfer gets the client's default of 20 seconds.",
)

private fun eventDownloadFileToDisk() = ShowroomCatalogData(
    category = "Networking",
    properties = listOf(
        ShowroomProperty("url", "String?", "null", "Endpoint — falls back to the URL staged in NetworkParametersHolder (see SetIncomingDataToNetworkParamsHolderUrl) when omitted; with neither, fails with MissingRequestUrlException."),
        ShowroomProperty("method", "HttpMethod", "required", "HTTP method — httpGet(), httpPost(), httpPut(), httpDelete(), httpPatch(), httpHead(), httpOptions(), httpTrace(), httpQuery()."),
        ShowroomProperty("body", "AnySerializable?", "null", "Request body."),
        ShowroomProperty("headers", "Map<String, String>?", "null", "Request headers."),
        ShowroomProperty("targetFileName", "String", "required", "Name the file is saved under, in the app's private storage."),
        ShowroomProperty("timeouts", "TimeoutsSchema?", "null", "Request, connect and socket timeout overrides, built with timeout(requestTimeoutMillis, connectTimeoutMillis, socketTimeoutMillis); null fields keep the client default."),
    ),
    triggers = "OnStart, OnDownloadProgress (progress as incoming data), then OnDownloadFinish + OnSuccess (both carrying targetFileName) or OnDownloadFailure + OnFailure (both carrying the Throwable, logged) — except when the device ran out of storage, where only OnInsufficientDiskSpace fires (carrying the Throwable, logged). No OnCancelled — private storage writes aren't interactively cancellable.",
    notes = "incomingData not consumed. Timeouts: same as UploadFile — set timeouts for large files; on the web only requestTimeoutMillis applies, and without it the transfer gets the client's default of 20 seconds. Disk full: OnInsufficientDiskSpace replaces OnDownloadFailure/OnFailure for that failure and the partially written file is deleted first; the failure is detected by matching the platform's error message, so an unrecognized message falls back to the regular failure triggers.",
)

private fun eventDownloadFileToMemory() = ShowroomCatalogData(
    category = "Networking",
    properties = listOf(
        ShowroomProperty("url", "String?", "null", "Endpoint — falls back to the URL staged in NetworkParametersHolder (see SetIncomingDataToNetworkParamsHolderUrl) when omitted; with neither, fails with MissingRequestUrlException."),
        ShowroomProperty("method", "HttpMethod", "required", "HTTP method — httpGet(), httpPost(), httpPut(), httpDelete(), httpPatch(), httpHead(), httpOptions(), httpTrace(), httpQuery()."),
        ShowroomProperty("body", "AnySerializable?", "null", "Request body."),
        ShowroomProperty("headers", "Map<String, String>?", "null", "Request headers."),
        ShowroomProperty("timeouts", "TimeoutsSchema?", "null", "Request, connect and socket timeout overrides, built with timeout(requestTimeoutMillis, connectTimeoutMillis, socketTimeoutMillis); null fields keep the client default."),
    ),
    triggers = "OnStart, OnDownloadProgress (progress as incoming data), then OnDownloadFinish + OnSuccess (both carrying the downloaded content as a ByteArray, not a file name) or OnDownloadFailure + OnFailure (both carrying the Throwable, logged).",
    notes = "the only download event that never touches the filesystem. incomingData not consumed. Timeouts: same as UploadFile — set timeouts for large files; on the web only requestTimeoutMillis applies, and without it the transfer gets the client's default of 20 seconds.",
)

private fun eventSendNetworkRequest() = ShowroomCatalogData(
    category = "Networking",
    properties = listOf(
        ShowroomProperty("url", "String?", "null", "Endpoint — falls back to the URL staged in NetworkParametersHolder (see SetIncomingDataToNetworkParamsHolderUrl) when omitted; with neither, fails with MissingRequestUrlException."),
        ShowroomProperty("method", "HttpMethod", "required", "HTTP method — httpGet(), httpPost(), httpPut(), httpDelete(), httpPatch(), httpHead(), httpOptions(), httpTrace(), httpQuery()."),
        ShowroomProperty("body", "AnySerializable?", "null", "Request body."),
        ShowroomProperty("headers", "Map<String, String>?", "null", "Request headers."),
        ShowroomProperty("timeouts", "TimeoutsSchema?", "null", "Request, connect and socket timeout overrides, built with timeout(requestTimeoutMillis, connectTimeoutMillis, socketTimeoutMillis); null fields keep the client default."),
    ),
    triggers = "OnStart (before sending) — then exactly one outcome trigger per response: OnNetworkResponse/OnNetworkFailure (only if this event has a child wired to that exact HTTP status code — the first for 2xx, the second for the rest, parsed body as incoming data), otherwise OnSuccess (2xx) or OnFailure (non-2xx, parsed body as incoming data — or the request itself failed, e.g. timeout/no connectivity, Throwable as incoming data, logged).",
    notes = "response body is auto-parsed — JSON content types become plain maps/lists/primitives, everything else stays a raw ByteArray; a JSON body that fails to parse yields null rather than throwing. incomingData not consumed by this event, but its parsed response becomes the next event's incomingData. For slow endpoints set timeouts = timeout(requestTimeoutMillis = …, socketTimeoutMillis = …): the socket timeout also bounds the wait for the response headers, and on Android (OkHttp) it otherwise defaults to the client's global value.",
)

private fun eventSetIncomingDataToNetworkParamsHolderBody() = ShowroomCatalogData(
    category = "Networking",
    properties = listOf(
    ),
    triggers = "OnSuccess (stored, no data forwarded), OnFailure (incomingData is null, logged).",
    notes = "incomingData is required — any non-null value is accepted as-is, no type validation. See architecture.md §4 for NetworkParametersHolder's \"whoever consumes it first wins\" behavior — this event only stages the value, it doesn't guarantee which subsequent network event reads it.",
)

private fun eventSetIncomingDataToNetworkParamsHolderHeaders() = ShowroomCatalogData(
    category = "Networking",
    properties = listOf(
    ),
    triggers = "OnSuccess (stored, no data forwarded), OnFailure (incomingData missing, not a map, or holds no String value at all — logged).",
    notes = "incomingData must be a map holding at least one String value — entries whose value isn't a String are silently dropped rather than failing the whole event.",
)

private fun eventSetIncomingDataToNetworkParamsHolderQueryParameters() = ShowroomCatalogData(
    category = "Networking",
    properties = listOf(
    ),
    triggers = "OnSuccess (stored, no data forwarded), OnFailure (incomingData missing or not a map — logged).",
    notes = "unlike the Headers variant, there's no \"at least one valid value\" requirement here — any map keyed by String is accepted, values aren't validated.",
)

private fun eventSetIncomingDataToNetworkParamsHolderUrl() = ShowroomCatalogData(
    category = "Networking",
    properties = listOf(
    ),
    triggers = "OnSuccess (stored, no data forwarded), OnFailure (incomingData missing or not a String — logged).",
    notes = "The next network event whose own url is null (SendNetworkRequest, DownloadFile, DownloadFileToDisk, DownloadFileToMemory, UploadFile) uses the staged URL, and one with its own url ignores it. With no URL anywhere the event fails with MissingRequestUrlException. No data is forwarded after staging, so a PlatformFile has to be read again (for example with GetFile) before an UploadFile.",
)

private fun eventUploadFile() = ShowroomCatalogData(
    category = "Networking",
    properties = listOf(
        ShowroomProperty("url", "String?", "null", "Endpoint — falls back to the URL staged in NetworkParametersHolder (see SetIncomingDataToNetworkParamsHolderUrl) when omitted; with neither, fails with MissingRequestUrlException."),
        ShowroomProperty("method", "HttpMethod", "httpPut()", "HTTP method — the only networking event with a non-required default here."),
        ShowroomProperty("headers", "Map<String, String>?", "null", "Request headers."),
        ShowroomProperty("contentType", "String?", "null", "Content type of the uploaded file."),
        ShowroomProperty("timeouts", "TimeoutsSchema?", "null", "Request, connect and socket timeout overrides, built with timeout(requestTimeoutMillis, connectTimeoutMillis, socketTimeoutMillis); null fields keep the client default."),
    ),
    triggers = "OnStart (after incomingData was validated, before the upload begins), OnUploadProgress (repeatedly, progress as incoming data), then OnNetworkResponse/OnNetworkFailure (only if a child is wired to the exact status) or OnSuccess (parsed body as incoming data) — or OnFailure, three distinct causes: incomingData not a PlatformFile (fires before OnStart, no data), non-2xx response with no status-specific child (parsed body as incoming data), or the upload itself failing (Throwable).",
    notes = "incomingData is required and must be a PlatformFile. Response parsing follows the same JSON-or-raw-bytes rule as SendNetworkRequest. Timeouts: the client default request timeout (20s) covers the whole transfer, so set timeouts for large files — e.g. timeout(requestTimeoutMillis = 15 * 60_000, socketTimeoutMillis = 60_000) keeps slow-but-progressing uploads alive while still failing a stalled one. On the web only requestTimeoutMillis applies (mapped to XMLHttpRequest.timeout), and without it the upload gets the client's default of 20 seconds.",
)

private fun eventDisplayBottomSheet() = ShowroomCatalogData(
    category = "Overlays",
    properties = listOf(
        ShowroomProperty("bottomSheetId", "String", "required", "Id this sheet is registered under, for DismissBottomSheet to target later."),
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Sheet content."),
        ShowroomProperty("isCancellable", "Boolean", "required", "Whether the user can dismiss it by gesture."),
        ShowroomProperty("fill", "Boolean", "required", "Whether the sheet takes the full height."),
        ShowroomProperty("allowsPartialExpansion", "Boolean", "required", "Whether it stops at a half-expanded state before reaching full height."),
        ShowroomProperty("appearance", "SheetAppearanceSchema?", "null", "sheetAppearance(shape, containerColor, contentColor, tonalElevation, scrimColor, maxWidth, dragHandle). A value left out keeps the current look. scrimColor does not apply to this non-modal sheet. maxWidth is dp (default 400). dragHandle: true always draws the handle, false draws neither handle nor spacer, absent keeps the rule (handle when cancellable, 44dp spacer otherwise)."),
    ),
    triggers = "OnSuccess (added, no data forwarded), OnFailure (couldn't be added — typically bottomSheetId already in use — Throwable as incoming data), OnDisplay (fires once, when the sheet actually enters composition on screen — later than OnSuccess, which fires as soon as it's registered), OnDismiss (fires once, after the sheet has left the screen however it was closed — its Dismiss event, a gesture, a scrim tap or back, or a new state of the screen while it was open; by then it was removed and bottomSheetId is free again. Only for a sheet that was shown, never when the screen itself goes away; no data forwarded).",
    notes = "incomingData not consumed.",
)

private fun eventDismissBottomSheet() = ShowroomCatalogData(
    category = "Overlays",
    properties = listOf(
        ShowroomProperty("bottomSheetId", "String", "required", "Id of the sheet to close."),
    ),
    triggers = "OnSuccess (the overlay started closing, no data forwarded), OnFailure (no sheet showing under that id — Throwable as incoming data).",
    notes = "dismissal here starts the two-phase animation handshake described in architecture.md §5 — the overlay isn't actually gone from the tree the instant this event succeeds.",
)

private fun eventDisplayModalBottomSheet() = ShowroomCatalogData(
    category = "Overlays",
    properties = listOf(
        ShowroomProperty("modalBottomSheetId", "String", "required", "Id this sheet is registered under."),
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Sheet content."),
        ShowroomProperty("isCancellable", "Boolean", "required", "Whether the user can dismiss it by gesture or scrim tap."),
        ShowroomProperty("fill", "Boolean", "required", "Whether the sheet takes the full height."),
        ShowroomProperty("allowsPartialExpansion", "Boolean", "required", "Whether it stops at a half-expanded state."),
        ShowroomProperty("appearance", "SheetAppearanceSchema?", "null", "sheetAppearance(shape, containerColor, contentColor, tonalElevation, scrimColor, maxWidth, dragHandle). A value left out keeps the current look. scrimColor is the color of the area behind the sheet. maxWidth is dp (default 400). dragHandle: true always draws the handle, false draws neither handle nor spacer, absent keeps the rule (handle when cancellable, 44dp spacer otherwise)."),
    ),
    triggers = "OnSuccess (added, no data forwarded), OnFailure (couldn't be added, typically modalBottomSheetId already in use — Throwable as incoming data), OnDisplay (fires once, when the sheet actually enters composition on screen — later than OnSuccess, which fires as soon as it's registered), OnDismiss (fires once, after the sheet has left the screen however it was closed — its Dismiss event, a gesture, a scrim tap or back, or a new state of the screen while it was open; by then it was removed and modalBottomSheetId is free again. Only for a sheet that was shown, never when the screen itself goes away; no data forwarded).",
    notes = "incomingData not consumed.",
)

private fun eventDismissModalBottomSheet() = ShowroomCatalogData(
    category = "Overlays",
    properties = listOf(
        ShowroomProperty("modalBottomSheetId", "String", "required", "Id of the sheet to close."),
    ),
    triggers = "OnSuccess (the overlay started closing, no data forwarded), OnFailure (nothing showing under that id — Throwable as incoming data).",
    notes = "same two-phase dismissal handshake as DismissBottomSheet.",
)

private fun eventDisplayDialog() = ShowroomCatalogData(
    category = "Overlays",
    properties = listOf(
        ShowroomProperty("dialogId", "String", "required", "Id this dialog is registered under."),
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Dialog content."),
        ShowroomProperty("isCancellable", "Boolean", "required", "Whether the back gesture or a scrim tap dismisses it."),
        ShowroomProperty("usePlatformDefaultWidth", "Boolean", "required", "false sizes the dialog from its content: at least 280 dp, at most 560 dp or the whole window when it is narrower; a tile that fills the width makes it that wide. true takes the platform's default width whatever the content: up to 560 dp, with a margin at the sides of a narrow window where the platform leaves one."),
        ShowroomProperty("appearance", "DialogAppearanceSchema?", "null", "dialogAppearance(shape, containerColor, contentColor, tonalElevation) for the dialog's surface. A value left out keeps the current look (large shape, surface color, no elevation)."),
    ),
    triggers = "OnSuccess (added, no data forwarded), OnFailure (couldn't be added, typically dialogId already in use — Throwable as incoming data), OnDisplay (fires once, when the dialog actually enters composition on screen — later than OnSuccess, which fires as soon as it's registered), OnDismiss (fires once, after the dialog has left the screen however it was closed — its Dismiss event, a gesture, a scrim tap or back, or a new state of the screen while it was open; by then it was removed and dialogId is free again. Only for a dialog that was shown, never when the screen itself goes away; no data forwarded).",
    notes = "incomingData not consumed. Unlike the two bottom sheet variants, Dialog's dismissal has no exit animation to wait for — its two-phase handshake resolves instantly (see architecture.md §5).",
)

private fun eventDismissDialog() = ShowroomCatalogData(
    category = "Overlays",
    properties = listOf(
        ShowroomProperty("dialogId", "String", "required", "Id of the dialog to close."),
    ),
    triggers = "OnSuccess (the overlay started closing, no data forwarded), OnFailure (nothing showing under that id — Throwable as incoming data).",
    notes = "incomingData not consumed.",
)

private fun eventDisplayNavigationDrawer() = ShowroomCatalogData(
    category = "Overlays",
    properties = listOf(
    ),
    triggers = "OnSuccess — always, right after the broadcast, fire-and-forget. Fires even when the screen declares no drawer at all.",
    notes = "no OnFailure exists for this event — see the group note above. incomingData not consumed.",
)

private fun eventDismissNavigationDrawer() = ShowroomCatalogData(
    category = "Overlays",
    properties = listOf(
    ),
    triggers = "OnSuccess — always, fire-and-forget. Fires even when no drawer is open.",
    notes = "incomingData not consumed.",
)

private fun eventDisplaySnackbar() = ShowroomCatalogData(
    category = "Overlays",
    properties = listOf(
        ShowroomProperty("message", "String", "required", "Snackbar text."),
        ShowroomProperty("duration", "SnackbarDuration (Short/Long/Indefinite)", "Short — snackbarShortDuration()/snackbarLongDuration()/snackbarIndefiniteDuration()", "How long it stays visible."),
        ShowroomProperty("actionLabel", "String?", "null", "Adds an action button when non-null."),
        ShowroomProperty("appearance", "SnackbarAppearanceSchema?", "null", "snackbarAppearance(containerColor, contentColor, actionContentColor, dismissActionContentColor, shape). A value left out keeps the Material 3 default. actionContentColor paints the text of the action button; dismissActionContentColor is for a close button this snackbar does not have, so it changes nothing. OnSnackbarAction and OnSnackbarDismissed fire as before."),
    ),
    triggers = "OnSuccess (right after the broadcast, before the snackbar has actually resolved — fire-and-forget), then, later, asynchronously: OnSnackbarAction (user pressed the action button) or OnSnackbarDismissed (it went away without the action being pressed).",
    notes = "incomingData not consumed. OnSuccess firing doesn't mean the snackbar was seen or resolved — it only confirms the broadcast was sent; OnSnackbarAction/OnSnackbarDismissed are the events that reflect what actually happened, and can fire well after OnSuccess already ran downstream events.",
)

private fun eventDismissSnackbar() = ShowroomCatalogData(
    category = "Overlays",
    properties = listOf(
    ),
    triggers = "OnSuccess — always, fire-and-forget. Fires even when no snackbar is showing.",
    notes = "incomingData not consumed.",
)

private fun eventStopRefreshing() = ShowroomCatalogData(
    category = "Pull to refresh",
    properties = listOf(
        ShowroomProperty("tileId", "String", "required", "Id of the target PullToRefresh tile."),
    ),
    triggers = "OnSuccess (signal reached the tile, no data forwarded), OnFailure (no tile with tileId currently mounted — Throwable as incoming data).",
    notes = "incomingData not consumed. Forgetting to chain this on the failure branch is the single most common way a PullToRefresh spinner gets stuck. Stopping a tile that is not refreshing changes nothing and OnSuccess still fires. If the id belongs to a tile of another type, the event is ignored and OnSuccess still fires.",
)

private fun eventGetScreen() = ShowroomCatalogData(
    category = "Screen",
    properties = listOf(
        ShowroomProperty("method", "HttpMethod", "httpGet()", "HTTP method for the fetch."),
        ShowroomProperty("body", "AnySerializable?", "null", "Request body, sent as JSON. A GET cannot carry one (see notes)."),
        ShowroomProperty("headers", "Map<String, String>?", "null", "Request headers."),
        ShowroomProperty("timeouts", "TimeoutsSchema?", "null", "Request, connect and socket timeout overrides, built with timeout(requestTimeoutMillis, connectTimeoutMillis, socketTimeoutMillis); null fields keep the client default."),
        ShowroomProperty("sendNavigationData", "Boolean", "true", "Whether the arguments this screen was opened with are sent as query parameters of the request."),
        ShowroomProperty("navigationDataKeys", "List<String>?", "null", "When set, only these navigation argument keys are sent."),
    ),
    triggers = "OnStart (before the request), OnSuccess (the fetched ScreenModel as incoming data, ready for ChangeScreenState), OnNetworkFailure (only if this event has a child wired to the exact HTTP status of the failure), otherwise OnFailure (every other failure — Throwable as incoming data, logged).",
    notes = "the request always targets this screen's own id — there's no way to fetch a different screen's content through this event; fetching another screen is always navigation (Navigate/NavigateClearingStack). This is exactly the pair the initialEvents default of every entry{} uses (see architecture.md §5). incomingData not consumed. Navigation arguments: the arguments the screen was opened with (the data of the Navigate that opened it, or values captured by a deep link) are sent as query parameters, so the same screen id and arguments always produce the same request however the entry was created — no staging before Navigate is needed. Only strings, booleans and numbers are sent (lists and maps are skipped); parameters staged by the SetIncomingDataToNetworkParamsHolder* events are applied on top and win on a shared key. Cache: when a request fails for a reason other than an HTTP error (a timeout, being offline) and a copy of the screen is cached, that copy is returned and OnSuccess fires with it. An HTTP error is never replaced by the cache. While the cached copy's ttl (set on Screen) is in the future, it is returned without a request. A GET that carries a body, its own or one staged by SetIncomingDataToNetworkParamsHolderBody, fails with a GetRequestWithBodyException before anything is sent; the staged parameters are still cleared and onFailure fires with the error.",
)

private fun eventRefreshScreen() = ShowroomCatalogData(
    category = "Screen",
    properties = listOf(
    ),
    triggers = "OnSuccess (fetched and applied, ScreenModel as incoming data), OnNetworkFailure (status-specific child exists), otherwise OnFailure (every other failure — Throwable as incoming data, logged; the screen is left in its failure state either way).",
    notes = "unlike GetScreen, no extra event is needed to install what came back — but that also means it always flashes the screen back to its loading state first, even if the previous content is still valid. incomingData not consumed. Cache: when a request fails for a reason other than an HTTP error (a timeout, being offline) and a copy of the screen is cached, that copy is returned and OnSuccess fires with it. An HTTP error is never replaced by the cache. While the cached copy's ttl (set on Screen) is in the future, it is returned without a request. A GET with a body (its own or a staged one) fails before anything is sent, exactly as in GetScreen: the screen goes to its failure state and onFailure fires with the GetRequestWithBodyException.",
)

private fun eventChangeScreenState() = ShowroomCatalogData(
    category = "Screen",
    properties = listOf(
        ShowroomProperty("state", "State — initialState(), failureState(), or successState(data?)", "required", "Target state. Success.data (tiles, navigationDrawerTiles, events) is optional."),
    ),
    triggers = "OnSuccess (state applied, no data forwarded), OnFailure (applying the state threw — including Success with no declared data and no ScreenModel in incomingData — no data, logged).",
    notes = "for Success, content comes from state's own data when passed to successState(data), otherwise from incomingData, which must then be a ScreenModel — typically the one produced by a preceding GetScreen. successState() with no argument (the default used by every entry{}) always relies on incomingData. Every state change rebuilds the screen's tiles from scratch, also when the state is the one the screen is already in. The events of a Success's data are the screen's own events: their OnDisplay events run each time the screen displays a state. The event acts on the screen that holds it.",
)

private fun eventScrollColumnTile() = ShowroomCatalogData(
    category = "Scroll",
    properties = listOf(
        ShowroomProperty("tileId", "String", "required", "Target tile."),
        ShowroomProperty("where", "Where — scrollColumnToTop(), scrollColumnTo(index), scrollColumnToBottom()", "required", "Scroll destination."),
        ShowroomProperty("smoothly", "Boolean", "required", "Animated vs. immediate jump."),
    ),
    triggers = "OnSuccess — always, fire-and-forget, fires even when no tile carries tileId.",
    notes = "where's To(index) is read as a pixel offset by a plain Column and as a child index by a LazyColumn — same field, different meaning depending on which tile receives it. incomingData not consumed, no OnFailure exists. A LazyColumn clamps an index past its end to the last child; a Column clamps the pixel offset to its scroll range. Does nothing on a Column built with scrollable = false.",
)

private fun eventScrollRowTile() = ShowroomCatalogData(
    category = "Scroll",
    properties = listOf(
        ShowroomProperty("tileId", "String", "required", "Target tile."),
        ShowroomProperty("where", "Where — scrollRowToStart(), scrollRowTo(index), scrollRowToEnd()", "required", "Scroll destination."),
        ShowroomProperty("smoothly", "Boolean", "required", "Animated vs. immediate jump."),
    ),
    triggers = "OnSuccess — always, fire-and-forget.",
    notes = "same pixel-offset-vs-index distinction as ScrollColumnTile, on the horizontal axis. No OnFailure. A LazyRow clamps an index past its end to the last child; a Row clamps the pixel offset to its scroll range. Does nothing on a Row built with scrollable = false.",
)

private fun eventScrollPagerTile() = ShowroomCatalogData(
    category = "Scroll",
    properties = listOf(
        ShowroomProperty("tileId", "String", "required", "Target tile."),
        ShowroomProperty("where", "Where — scrollPageToBegin(), scrollPageToPreviousPage(), scrollPageToNextPage(), scrollPageToEnd()", "required", "Scroll destination."),
        ShowroomProperty("smoothly", "Boolean", "required", "Animated vs. immediate jump."),
    ),
    triggers = "OnSuccess — always, fire-and-forget.",
    notes = "unlike the other two, there's no To(index) variant — only relative navigation (begin/end/next/previous). The receiving tile clamps the result, so requesting the next page on the last one is a no-op, not an error. Shared by both Pager and Carousel (they use the same broadcast). No OnFailure. Obeyed by Pager, VerticalPager, Carousel and HorizontalCenteredHeroCarousel; Previous on the first page and Next on the last leave the tile where it is and onSuccess fires anyway.",
)

private fun eventRequestPermission() = ShowroomCatalogData(
    category = "Security & system",
    properties = listOf(
        ShowroomProperty("permissions", "List<Permissions>", "required", "Requested permissions — cameraPermission(), galleryPermission(), storagePermission(), microphonePermission(), locationPermission(), notificationPermission(), contactsPermission()."),
    ),
    triggers = "OnPermissionsAcquired then OnSuccess (every requested permission granted), OnPermissionsDenied then OnFailure (denied), OnPermissionRationale (platform wants a rationale shown before asking again — chain the explanation onto this and request once more). No data passed in any case.",
    notes = "incomingData not consumed. Rationale is Android-only in practice (per platform permission APIs — see architecture.md §7); other platforms only ever produce Granted/Denied. Permissions are asked in list order and the first one not granted ends the request; an empty list is granted. In the browser client camera, microphone, location and notification open the browser prompt (any error or refusal is denied) while gallery, storage and contacts count as granted without asking; the desktop client grants everything.",
)

private fun eventBroadcastToSystem() = ShowroomCatalogData(
    category = "Security & system",
    properties = listOf(
        ShowroomProperty("broadcastId", "String", "required", "Channel id — matched against OnSystemBroadcast(broadcastId) on the receiving end."),
        ShowroomProperty("data", "BroadcastData — incomingBroadcastData() or inlineBroadcastData(value)", "required", "Payload: incomingBroadcastData() publishes incomingData; inlineBroadcastData(value) publishes a literal."),
    ),
    triggers = "OnSuccess (published, no data forwarded), OnFailure (only in the incomingBroadcastData() case, when incomingData is null — nothing to publish).",
    notes = "app-wide, not screen-scoped. Only a mounted SystemBroadcastListener tile and the events declared on a screen itself receive OnSystemBroadcast; an ordinary tile or button never does. The channel has no replay: a listener mounted after the broadcast never sees it, and with no listener the event still ends in OnSuccess. broadcastId is compared case-sensitively.",
)

private fun eventCheckIfHasInternetConnection() = ShowroomCatalogData(
    category = "Security & system",
    properties = listOf(
    ),
    triggers = "OnStart (before the check), OnSuccess (connected, no data), OnFailure (not connected, no data).",
    notes = "incomingData not consumed. It asks GET {baseUrl}/version of the Mosaic server with a 5 s limit: success status is connected, any exception (server down, offline, timeout) is not connected. It does not test the internet in general.",
)

private fun eventDropCaches() = ShowroomCatalogData(
    category = "Security & system",
    properties = listOf(
        ShowroomProperty("dropScreensCache", "Boolean", "required", "Clears cached screen payloads."),
        ShowroomProperty("dropInitialGraphCache", "Boolean", "required", "Clears the cached initial navigation graph."),
        ShowroomProperty("dropVersionCache", "Boolean", "required", "Clears the cached version marker used to decide whether cached content is still valid."),
    ),
    triggers = "OnSuccess (dropped, no data forwarded), OnFailure (dropping failed — Throwable as incoming data, logged).",
    notes = "all 3 flags are required, no defaults — forces the author to decide each one explicitly rather than silently clearing everything. The screens flag is visible at once (a later fetch that fails for a non-HTTP reason has no stored copy to fall back on). The graph and version flags act at the next start: without a stored version the client treats its copies as outdated and refetches; without the stored graph a start without the server has nothing to show. All three false clears nothing and still ends in OnSuccess.",
)

private fun eventOpenExternalLink() = ShowroomCatalogData(
    category = "Security & system",
    properties = listOf(
        ShowroomProperty("url", "String", "required", "URL or URI scheme to open."),
    ),
    triggers = "OnSuccess (platform accepted the request, no data forwarded), OnFailure (opening threw, e.g. nothing handles the URL — Throwable as incoming data, logged).",
    notes = "incomingData not consumed. Accepting the request isn't proof the URL actually opened something meaningful — a scheme with no registered handler can still fail silently depending on the platform. In the browser client the event calls window.open(url, \"_blank\"), which never throws, so even an unreachable host ends in OnSuccess (the new tab shows the browser's own error).",
)

private fun eventSetTheme() = ShowroomCatalogData(
    category = "Theme",
    properties = listOf(
        ShowroomProperty("colorsScheme", "ColorsScheme — colorsScheme(light, dark)", "required", "A full light and full dark ColorScheme, each built via colorScheme(...) (48 hex-string parameters, one per Material 3 role — no partial overrides, every role must be specified)."),
    ),
    triggers = "OnSuccess — always, after both schemes are applied. No OnFailure exists.",
    notes = "incomingData not consumed. Both light and dark are always applied together in one call — there's no way to override just one; the app keeps following the system's light/dark setting, only the values each mode resolves to change. There's no partial/incremental theming — every one of the 48 roles must be supplied on every call. Each role is a hex string (# optional; 6 digits opaque, 8 digits AARRGGBB); any other text, including hex of another length such as #FFF, becomes an unspecified color with no error and OnSuccess still fires. Applying a second pair replaces the first completely. The theme is held in memory: it survives navigation and is gone on reload or restart.",
)

private fun eventResetTheme() = ShowroomCatalogData(
    category = "Theme",
    properties = listOf(
    ),
    triggers = "OnSuccess — always, after the reset. No OnFailure exists.",
    notes = "incomingData not consumed. Only the colors are reset: a color mode set by SetColorMode stays. With no earlier SetTheme it changes nothing and still fires OnSuccess. It restores the colors the client app was built with, which the server does not know.",
)

private fun eventSetColorMode() = ShowroomCatalogData(
    category = "Theme",
    properties = listOf(
        ShowroomProperty("colorMode", "SetColorModeEventSchema.ColorMode — colorModeLight() / colorModeDark() / colorModeSystemDefault()", "colorModeSystemDefault()", "Which color mode to apply."),
    ),
    triggers = "OnSuccess — always, after the color mode is applied. No OnFailure exists.",
    notes = "incomingData not consumed. The mode is global and held in memory (back to SystemDefault on reload or restart). Light and Dark ignore the system; SystemDefault follows it live. Only the active half of the SetTheme pair changes: the colors are not touched.",
)

private fun eventAddTiles() = ShowroomCatalogData(
    category = "Tile management",
    properties = listOf(
        ShowroomProperty("groupingTileId", "String", "required", "Target container tile. It has to be a container, a tile with a single list of children: Row, Column, Box, FlowRow, FlexBox, Grid, the lazy columns, rows and grids, the pagers and carousels, Card, Surface, Shimmer, SelectionContainer, PullToRefresh, AnimatedTransform, AnimatedVisibility, AdaptiveVisibility, SystemBroadcastListener, Menu and Tooltip (their anchor), FlexibleBottomAppBar and the screen. A tile that takes tiles in slots is not a target: Popup, AnimatedContent, LazyTiles, the other app bars, the navigation drawers and rails, the search bars, the list items, and the badge or avatar of an icon, button, chip or drawer item. Put a container in the slot and use its id."),
        ShowroomProperty("tiles", "List<TileSchema>", "required", "Tiles to insert."),
        ShowroomProperty("position", "InsertionPosition — insertAtStart(), insertAtEnd(), insertBeforeTile(id), insertAfterTile(id), insertAtIndex(i)", "insertAtEnd()", "Where to insert."),
    ),
    triggers = "OnSuccess (added, no data forwarded), OnFailure (no grouping tile carries groupingTileId — Throwable as incoming data, logged). A tile with no children list is not a failure: nothing is inserted and OnSuccess still fires.",
    notes = "incomingData not consumed. tiles is a DSL block, but it's evaluated exactly once, when the screen is built server-side — any id/randomId() calls inside it resolve to fixed values baked into the served schema. If this same AddTiles fires more than once (e.g. a repeatable trigger like onScrollThresholdReached firing again after the list grows), it re-inserts the *same* ids, which crashes list renderers that key by id (LazyColumn/LazyRow). For pagination that needs to fire repeatedly, fetch each page over the network instead (fresh ids generated per response) rather than relying on a single static AddTiles, or disable further firing after one page (e.g. patch the source tile's scrollThreshold to null via UpdateTiles once the list is exhausted).",
)

private fun eventCheckIfTileContainsChildren() = ShowroomCatalogData(
    category = "Tile management",
    properties = listOf(
        ShowroomProperty("groupingTileId", "String", "required", "Container tile to inspect."),
        ShowroomProperty("childrenIds", "List<String>", "required", "Ids expected to be present."),
    ),
    triggers = "OnSuccess (every listed id is a direct child, no data), OnFailure (at least one listed id is not a direct child, no grouping tile carries groupingTileId, or the tile has no children list — no data in any case).",
    notes = "incomingData not consumed. Only direct children count, and children that are not listed are ignored. An empty list succeeds on any container.",
)

private fun eventGetTileChildrenCount() = ShowroomCatalogData(
    category = "Tile management",
    properties = listOf(
        ShowroomProperty("groupingTileId", "String", "required", "Container tile to inspect."),
    ),
    triggers = "OnSuccess (count as incoming data, an Int), OnFailure (no grouping tile carries groupingTileId, or it can't hold children — no data).",
    notes = "incomingData not consumed.",
)

private fun eventReloadLazyTiles() = ShowroomCatalogData(
    category = "Tile management",
    properties = listOf(
        ShowroomProperty("lazyTileId", "String", "required", "Target LazyTiles tile."),
    ),
    triggers = "OnSuccess (signal reached the tile, no data forwarded), OnFailure (no tile with lazyTileId currently mounted — Throwable as incoming data).",
    notes = "incomingData not consumed. OnSuccess here reports the reset signal reaching the tile, not the outcome of the reload that follows — that arrives later through the LazyTiles tile's own OnLoadTilesSuccess/OnLoadTilesFailure triggers, not through this event. A tile that exists but is not a LazyTiles ignores the signal and OnSuccess still fires.",
)

private fun eventRemoveTiles() = ShowroomCatalogData(
    category = "Tile management",
    properties = listOf(
        ShowroomProperty("groupingTileId", "String", "required", "Target container tile. It has to be a container, a tile with a single list of children: Row, Column, Box, FlowRow, FlexBox, Grid, the lazy columns, rows and grids, the pagers and carousels, Card, Surface, Shimmer, SelectionContainer, PullToRefresh, AnimatedTransform, AnimatedVisibility, AdaptiveVisibility, SystemBroadcastListener, Menu and Tooltip (their anchor), FlexibleBottomAppBar and the screen. A tile that takes tiles in slots is not a target: Popup, AnimatedContent, LazyTiles, the other app bars, the navigation drawers and rails, the search bars, the list items, and the badge or avatar of an icon, button, chip or drawer item. Put a container in the slot and use its id."),
        ShowroomProperty("tileIds", "List<String>", "required", "Ids to remove."),
    ),
    triggers = "OnSuccess (removal completed, no data forwarded), OnFailure (no grouping tile carries groupingTileId — Throwable as incoming data, logged). A tile with that id that has no children list (a text, a button) is not a failure: nothing changes and OnSuccess fires.",
    notes = "ids in tileIds that aren't among the container's actual children are silently ignored — not a failure. incomingData not consumed.",
)

private fun eventReplaceTiles() = ShowroomCatalogData(
    category = "Tile management",
    properties = listOf(
        ShowroomProperty("groupingTileId", "String", "required", "Target container tile. It has to be a container, a tile with a single list of children: Row, Column, Box, FlowRow, FlexBox, Grid, the lazy columns, rows and grids, the pagers and carousels, Card, Surface, Shimmer, SelectionContainer, PullToRefresh, AnimatedTransform, AnimatedVisibility, AdaptiveVisibility, SystemBroadcastListener, Menu and Tooltip (their anchor), FlexibleBottomAppBar and the screen. A tile that takes tiles in slots is not a target: Popup, AnimatedContent, LazyTiles, the other app bars, the navigation drawers and rails, the search bars, the list items, and the badge or avatar of an icon, button, chip or drawer item. Put a container in the slot and use its id."),
        ShowroomProperty("tiles", "List<TileSchema>", "required", "New complete children list."),
    ),
    triggers = "OnSuccess (replaced, no data forwarded), OnFailure (no grouping tile carries groupingTileId — Throwable as incoming data, logged). A tile with that id that has no children list (a text, a button) is not a failure: nothing changes and OnSuccess fires.",
    notes = "incomingData not consumed.",
)

private fun eventUpdateTiles() = ShowroomCatalogData(
    category = "Tile management",
    properties = listOf(
        ShowroomProperty("updates", "block, one entry per update(tileId, updateData)", "required", "Patches to apply."),
    ),
    triggers = "OnSuccess (every update applied, no data forwarded), OnFailure (at least one update failed — no tile carries that id, a Mapped template threw, or an Incoming update got non-map incomingData — fired once at the end, each failure logged).",
    notes = "the merge is per-field — only listed fields change, and style is merged (not replaced wholesale) the same way the rest of the tile is. All updates are attempted regardless of earlier failures.",
)

private fun eventWipeTiles() = ShowroomCatalogData(
    category = "Tile management",
    properties = listOf(
        ShowroomProperty("groupingTileId", "String", "required", "Container tile to empty. It has to be a container, a tile with a single list of children: Row, Column, Box, FlowRow, FlexBox, Grid, the lazy columns, rows and grids, the pagers and carousels, Card, Surface, Shimmer, SelectionContainer, PullToRefresh, AnimatedTransform, AnimatedVisibility, AdaptiveVisibility, SystemBroadcastListener, Menu and Tooltip (their anchor), FlexibleBottomAppBar and the screen. A tile that takes tiles in slots is not a target: Popup, AnimatedContent, LazyTiles, the other app bars, the navigation drawers and rails, the search bars, the list items, and the badge or avatar of an icon, button, chip or drawer item. Put a container in the slot and use its id."),
    ),
    triggers = "OnSuccess (children removed, no data forwarded), OnFailure (no grouping tile carries groupingTileId — Throwable as incoming data, logged). A tile with that id that has no children list (a text, a button) is not a failure: nothing changes and OnSuccess fires.",
    notes = "incomingData not consumed.",
)

private fun eventStartCountdownTimer() = ShowroomCatalogData(
    category = "Time",
    properties = listOf(
        ShowroomProperty("timerData", "TimerData — milliseconds(initial, step) or seconds(initial, step)", "required", "Countdown range and unit."),
    ),
    triggers = "OnTimeTick (once per tick, remaining amount as incoming data), OnTimeFinish (once, after the last tick, no data). Neither success nor failure is reported.",
    notes = "the event returns immediately after launching the countdown — the chain continues while the timer runs in the background. It stops on its own when the countdown ends; to stop it early, launch it from inside RunCancellableEvents and cancel that id with CancelEvents (see architecture.md §4, CancellableEventsHolder). incomingData not consumed. The first tick fires at once with initial, the last tick is the smallest value not below step (step itself when initial is a multiple of it; never 0), and OnTimeFinish fires one step after it. An initial below step fires no tick and OnTimeFinish at once. step must be positive: milliseconds/seconds reject 0 when the screen is built (a 0 sent by hand makes the client throw when the countdown starts). To show 0 on screen, write it from OnTimeFinish. A plain countdown stops with the screen; inside RunCancellableEvents it keeps running after the screen is left and still fires OnTimeFinish unless the wrapper sets tieToScreenLifecycle = true, while a cancelled one fires no OnTimeFinish. The waits use the client's MosaicEventClock when the host binds one (mosaic-server-test binds its virtual clock, moved by advanceTimeBy); otherwise they are real time.",
)

private fun eventStartTimeLoop() = ShowroomCatalogData(
    category = "Time",
    properties = listOf(
        ShowroomProperty("timeData", "TimeData — milliseconds(delay) or seconds(delay)", "required", "Loop period and unit."),
    ),
    triggers = "OnTimeLoop — once per period, indefinitely, no data. Neither success nor failure is reported.",
    notes = "the first fire happens after the first delay, not immediately. Runs forever by design — the only way to stop it is the same RunCancellableEvents/CancelEvents pairing as StartCountdownTimer. incomingData not consumed. A plain loop stops with the screen; inside RunCancellableEvents it keeps running after the screen is left until a CancelEvents stops it (or, with tieToScreenLifecycle = true, until the screen leaves the back stack); CancelEvents with nothing running fires OnFailure. The waits use the client's MosaicEventClock when the host binds one (mosaic-server-test binds its virtual clock, moved by advanceTimeBy); otherwise they are real time.",
)

private fun eventPlayAnimation() = ShowroomCatalogData(
    category = "Animation",
    properties = listOf(
        ShowroomProperty("tileId", "String", "required", "Target tile."),
        ShowroomProperty("fromStart", "Boolean", "true", "true restarts from the beginning in every state; false leaves a running animation alone, resumes a paused one, continues an idle one from its progress and restarts a finished one."),
        ShowroomProperty("reverse", "Boolean", "false", "Runs backwards; on an AnimatedVisibility hides instead of showing."),
        ShowroomProperty("speed", "Float", "1f", "Multiplier of a tween's timing; ignored by a spring; 0, negative or NaN counts as 1."),
    ),
    triggers = "OnSuccess — always, fire-and-forget, fires even when no tile carries tileId.",
    notes = "The target tile fires OnAnimationStart when a run starts.",
)

private fun eventPauseAnimation() = ShowroomCatalogData(
    category = "Animation",
    properties = listOf(
        ShowroomProperty("tileId", "String", "required", "Target tile."),
    ),
    triggers = "OnSuccess — always, fire-and-forget, fires even when no tile carries tileId.",
    notes = "Does nothing unless the animation is running; fires no animation trigger on the tile.",
)

private fun eventResumeAnimation() = ShowroomCatalogData(
    category = "Animation",
    properties = listOf(
        ShowroomProperty("tileId", "String", "required", "Target tile."),
    ),
    triggers = "OnSuccess — always, fire-and-forget, fires even when no tile carries tileId.",
    notes = "Does nothing unless the animation is paused; does not fire OnAnimationStart. A paused state also results from a SeekAnimation.",
)

private fun eventStopAnimation() = ShowroomCatalogData(
    category = "Animation",
    properties = listOf(
        ShowroomProperty("tileId", "String", "required", "Target tile."),
        ShowroomProperty("reset", "Boolean", "true", "true returns to the from values; false keeps the progress reached."),
    ),
    triggers = "OnSuccess — always, fire-and-forget, fires even when no tile carries tileId.",
    notes = "The tile fires OnAnimationCancel when it was running or paused; a second stop does nothing.",
)

private fun eventSeekAnimation() = ShowroomCatalogData(
    category = "Animation",
    properties = listOf(
        ShowroomProperty("tileId", "String", "required", "Target tile."),
        ShowroomProperty("fraction", "Float", "required", "Time position within the iteration, clamped to 0..1 (NaN counts as 0)."),
    ),
    triggers = "OnSuccess — always, fire-and-forget, fires even when no tile carries tileId.",
    notes = "Leaves the animation paused, so ResumeAnimation continues from there; fires no animation trigger on the tile.",
)
