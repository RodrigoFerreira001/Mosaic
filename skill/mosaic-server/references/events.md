# Mosaic — Event Catalog

Complete, field-by-field reference for every `EventSchema` shipped in `mosaic-core`. Every entry below was written directly from that schema's KDoc (the primary source of truth) and cross-checked against its `mosaic-server` DSL builder — not paraphrased from any other document. If the framework's actual behavior ever needs re-verifying, re-read the schema in `mosaic-core/.../data/schemas/event/events/` and the matching builder in `mosaic-server/.../builder/event/builders/`.

Every event shares 3 base fields, always available and not repeated per entry below:

| Field | Type | Default | What it's for |
|---|---|---|---|
| `id` | `String` | random id | Unique identifier — how `TriggerEvent`/`UpdateEvents` address this event by id. |
| `trigger` | `EventTrigger` | required | The condition that must occur for this event to run — see §6 "Event Chaining" below. |
| `events` | `List<EventSchema>?` | `null` | This event's children, each declaring which of *this* event's outgoing triggers runs it. |

For the underlying mechanics — trigger matching, `incomingData` propagation, the `field ?: incomingData` fallback convention, `GetScreen`/`ChangeScreenState`'s split — see §6 "Event Chaining" and §7 "Data Flow" in the main `SKILL.md`. This reference documents *what* each event does, *what parameters it takes*, and *what triggers it fires*, not the dispatch machinery itself.

---

## Animation

All five events below address a tile by `tileId` through the screen's broadcast channel, the same fire-and-forget mechanism as `ScrollColumnTile`: each broadcasts its command, then fires `OnSuccess`, and does nothing visible when no tile with that id is mounted. `AnimatedTransform` reacts to all five; `AnimatedVisibility` reacts only to `PlayAnimation`; `AnimatedContent` to none.

### `PlayAnimation`

Starts the `AnimatedTransform` identified by `tileId`, or shows (`reverse = false`) or hides (`reverse = true`) an `AnimatedVisibility`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tileId` | `String` | required | Target tile. |
| `fromStart` | `Boolean` | `true` | `true` restarts from the beginning in every state. `false`: a running animation is left alone, a paused one resumes, an idle one continues from its current progress and a finished one restarts. |
| `reverse` | `Boolean` | `false` | Runs backwards; on an `AnimatedVisibility` hides instead of showing. |
| `speed` | `Float` | `1f` | Multiplier of a tween's timing; ignored by a spring; 0, negative or NaN counts as 1. |

**DSL example:**
```kotlin
PlayAnimation(trigger = EventTriggers.onClick(), tileId = "badge", reverse = false, speed = 2f)
```

**Triggers fired:** `OnSuccess` — always, fire-and-forget, fires even when no tile carries `tileId`.

**Notes:** the target tile fires `OnAnimationStart` when a run starts.

### `PauseAnimation`

Freezes the `AnimatedTransform` `tileId` at its current progress.

**Parameters:** `tileId` (`String`, required).

**DSL example:**
```kotlin
PauseAnimation(trigger = EventTriggers.onClick(), tileId = "badge")
```

**Triggers fired:** `OnSuccess` — always.

**Notes:** does nothing unless the animation is running; fires no animation trigger on the tile.

### `ResumeAnimation`

Continues a paused `AnimatedTransform` from where it stopped, with the time it had left.

**Parameters:** `tileId` (`String`, required).

**DSL example:**
```kotlin
ResumeAnimation(trigger = EventTriggers.onClick(), tileId = "badge")
```

**Triggers fired:** `OnSuccess` — always.

**Notes:** does nothing unless the animation is paused; does not fire `OnAnimationStart`. A paused state also results from a `SeekAnimation`.

### `StopAnimation`

Stops a running or paused `AnimatedTransform`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tileId` | `String` | required | Target tile. |
| `reset` | `Boolean` | `true` | `true` returns to the `from` values; `false` keeps the progress reached. |

**DSL example:**
```kotlin
StopAnimation(trigger = EventTriggers.onClick(), tileId = "badge", reset = false)
```

**Triggers fired:** `OnSuccess` — always.

**Notes:** the tile fires `OnAnimationCancel` when it was running or paused; a second stop does nothing.

### `SeekAnimation`

Moves an `AnimatedTransform` to a point of the iteration without playing it.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tileId` | `String` | required | Target tile. |
| `fraction` | `Float` | required | Time position within the iteration, clamped to 0..1 (NaN counts as 0). The easing of the spec still shapes the drawn progress. |

**DSL example:**
```kotlin
SeekAnimation(trigger = EventTriggers.onClick(), tileId = "badge", fraction = 0.5f)
```

**Triggers fired:** `OnSuccess` — always.

**Notes:** leaves the animation paused, so `ResumeAnimation` continues from there; fires no animation trigger on the tile.

## Data

### `CheckForReceivedData`

Reads a one-shot value from the client's `DataMailer` under `dataKey` and branches on whether it was there.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `dataKey` | `String` | required | Key looked up in `DataMailer`. |

**DSL example:**
```kotlin
CheckForReceivedData(
    trigger = EventTriggers.onDisplay(),
    dataKey = "upload_result"
)
```

**Triggers fired:** `OnDataReceived` (value exists, passed as incoming data) then `OnSuccess` (same value) — both fire together when found. `OnFailure` (no incoming data) when nothing is there.

**Notes:** `incomingData` not consumed. `DataMailer` is a one-shot channel — reading removes the entry, so a second `CheckForReceivedData` for the same key gets `OnFailure`.

### `EvaluateData`

Evaluates the boolean `expression` and branches on the result. Runs on the IO dispatcher.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `expression` | `Expression` | required | Boolean expression tree — see below. |

`Expression` composes `not(expr)`, `expr1 and expr2`, `expr1 or expr2` over leaf comparisons. A leaf starts from a `Data` source — `incomingData()` or `dataSourceData(dataSource, accessMode)` — and calls a comparison function on it: `isEqualsTo`, `isSmallerThan`/`isBiggerThan` (+ `OrEquals` variants, for `Int`/`Long`/`Float`/`Double`), string ops (`matchesRegex`, `containsSubstring`, `startsWith`, `endsWith`, `equalsIgnoreCase`, `isBlank`/`isNotBlank`, `isLength*`), `isTrue`/`isFalse`, map ops (`containsKey`, `containsValue`, `isMapEmpty`/`isMapNotEmpty`, `isMapSize*`, `valueAtKeyEquals`, `valueAtKey(key)` — chainable, itself returns a `KeyedData` supporting most of the same operations, recursively), list ops (`listContains`, `inList`, `isListEmpty`/`isListNotEmpty`, `isListSize*`, `listContainsAll`, `listContainsAny`), and date ops (`isEqualTo`/`isBefore`/`isAfter`, `isWeekend`/`isWeekday`).

**DSL example:**
```kotlin
EvaluateData(
    trigger = EventTriggers.onDisplay(),
    expression = incomingData().valueAtKey("age").isBiggerThanOrEquals(18) and
        dataSourceData(screenPlainData(), singleAccessMode("consent")).isTrue()
)
```

**Triggers fired:** `OnSuccess` (expression is `true`, `incomingData` forwarded unchanged), `OnFailure` (expression is `false`, `incomingData` forwarded — or evaluation threw, in which case the `Throwable` is passed instead and the error is logged).

**Notes:** an operation applied to a value of the wrong runtime type (e.g. `isBiggerThan` on a `String`) evaluates to `false`, it never throws. The date operations (`isWeekend`, `isWeekday`, `isBefore`, `isAfter`, `isEqualTo(dateTime)`) read the value as a `LocalDateTime` or as an ISO-8601 local date-time string such as `2026-12-14T10:30:00`; any other text is `false`. `incomingData` is read by any `incomingData()` leaf and always forwarded downstream regardless of which branch fires.

### `GetData`

Reads one or more values from data sources and emits them downstream. Runs on the IO dispatcher.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `readings` | block, one entry per `reading(dataSource, accessMode)` | required | Values to read — see below. |

Each reading pairs a `dataSource` (`inlineData(...)`, `applicationPlainData()`, `applicationSegmentedData(id)`, `screenPlainData()`, `screenSegmentedData(id)`, `screenNavigationData()`, `plainDataBase()`, `segmentedDataBase(id)`, or `tile(tileId, dataKey)`) with an `accessMode` (`singleAccessMode(id)`, `batchAccessMode(ids, allowMissingData, unwrapValuesToList)`, or `fullAccessMode()`). Readings are processed in order into a single accumulator — a later reading overwrites an earlier one on key collision.

**DSL example:**
```kotlin
GetData(
    trigger = EventTriggers.onDisplay(),
    readings = {
        reading(dataSource = screenNavigationData(), accessMode = singleAccessMode("userId"))
        reading(dataSource = plainDataBase(), accessMode = singleAccessMode("theme"))
    }
)
```

**Triggers fired:** `OnStart` (before any reading runs), `OnSuccess` (all readings resolved, assembled result as incoming data), `OnFailure` (aborts on the first problem — a `Single` reading resolving to `null`, a missing `Batch` id with `allowMissingData = false`, or a `Full` database read error — a failed `Single`/`Batch` database read is treated as a missing value).

**Notes:** result shape depends on the mix of access modes — `Full`, and `Batch` without `unwrapValuesToList`, produce a map keyed by data id; `Batch` with `unwrapValuesToList` produces a list; with only `Single` readings, one reading emits the bare value and several emit a list. A map result wins over a list result when the two mix. A `Tile` source resolves through its `dataKey`; the id in the access mode only names the entry in the result, and an empty `TextField` exposes nothing, so it reads as missing. `incomingData` not consumed.

### `ProcessData`

Hands the event's `incomingData` to the `DataProcessor` registered by the client under the id `processWith`. Processors are supplied by the host application — what the processing actually does is opaque to the framework.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `processWith` | `String` | required | Id of the registered `DataProcessor` to invoke. |

**DSL example:**
```kotlin
ProcessData(trigger = EventTriggers.onSuccess(), processWith = "EVENT_RUNNER")
```

**Triggers fired:** `OnSuccess` (processor returned successfully, no data forwarded), `OnFailure` (processor returned failure — `Throwable` as incoming data; or no processor registered under `processWith`; or `incomingData` was `null` — no data in either of those two cases).

**Notes:** `incomingData` is **required** — the event fails immediately if it's `null`, without even looking up the processor. The framework registers one processor, `EVENT_RUNNER`, which decodes `incomingData` as an event (a map) or a list of events and runs them inline, without trigger matching; a map that is not a valid event makes it fail with the decoding exception, and a value that is neither a map nor a list is accepted and ignored (`OnSuccess` still fires).

### `RemoveData`

Deletes values from data sources. Runs on the IO dispatcher.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `deletions` | block, one entry per `addDeletion(dataSource, accessMode)` | required | Values to remove. |

Supported sources: application/screen plain and segmented holders, plus the plain and segmented local databases. Deletions targeting navigation data, a tile, or an inline source are silently ignored.

**DSL example:**
```kotlin
RemoveData(
    trigger = EventTriggers.onClick(),
    deletions = {
        addDeletion(dataSource = plainDataBase(), accessMode = singleAccessMode("draft"))
    }
)
```

**Triggers fired:** `OnSuccess` (every deletion completed, no data forwarded), `OnFailure` (at least one database deletion failed — fired once at the end, after every deletion was attempted).

**Notes:** all deletions are attempted regardless of earlier failures — there's no early abort. `accessMode = fullAccessMode()` wipes the entire source. `incomingData` not consumed.

### `SendData`

Posts a value into the client's `DataMailer` under `dataKey`, where a later `CheckForReceivedData` can pick it up — the way to hand a value to another screen.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `dataKey` | `String` | required | Key the value is stored under. |
| `data` | `AnySerializable?` | `null` | Value to send; falls back to `incomingData` when omitted. |

**DSL example:**
```kotlin
SendData(trigger = EventTriggers.onSuccess(), dataKey = "upload_result")
```

**Triggers fired:** `OnSuccess` (value posted, no data forwarded), `OnFailure` (both `data` and `incomingData` are `null` — nothing to send, error logged).

**Notes:** the value sent is `data` when it's non-null, otherwise `incomingData` — the `field ?: incomingData` fallback convention (see §7 "Data Flow").

### `TransformData`

Reshapes `incomingData` into a new value by applying `template` through the client's template engine — a payload rewritten mid-chain, no round trip.

**Parameters (2 overloads):**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `template` | `AnySerializable` | required (1st overload) | Template applied to `incomingData` — string, map or list, with `<\|path\|>`/`</path/>` placeholders. |
| `eventTemplate` | block | `{}` (2nd overload) | Alternate form — see Notes. |
| `applyPerItem` | `Boolean` | `false` | When `true` and `incomingData` is a list, applies the template to each item separately (placeholders resolve against the item: `<||>` is the item, `<|name|>` a field of it) and delivers the list of results. An `incomingData` that isn't a list ignores the flag; an empty list yields an empty list. |

**DSL example:**
```kotlin
TransformData(
    trigger = EventTriggers.onClick(),
    template = mapOf("event" to "<|name|>")
)
```

**Triggers fired:** `OnSuccess` (template applied, transformed value as incoming data), `OnFailure` (applying the template threw — `Throwable` as incoming data, error logged).

**Notes:** `incomingData` is the input the template is applied to — required for the placeholders to resolve against anything. There are two DSL overloads: one taking a literal `template` value, another taking `eventTemplate` (an `EventSchemaBuilderScope` block) — used when the template itself needs to be built from nested event-builder helpers rather than a plain literal. Placeholders: `<|path|>` keeps the native type when it is the whole template string; `</path/>` always yields a string; text around a placeholder yields a string. A path uses dots for map keys and `[n]` for list items, and an empty path is the whole value. A missing key, a key step on a non-map, an index step on a non-list, an index out of range, an invalid index, or a null resolved inside surrounding text throws and fires `OnFailure`. **`applyPerItem`:** turns one template into a list of results — e.g. a list of file paths into a list of `DeleteFiles` events (`eventTemplate = { DeleteFiles(trigger = EventTriggers.inline(), target = singleFile("<||>")) }`) that `ProcessData(processWith = "EVENT_RUNNER")` then runs.

### `UpdateData`

Writes values into data sources. Runs on the IO dispatcher.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `updates` | block, one entry per `update(dataSource, updateData)` | required | Writes to perform. |

`updateData` is one of: `incomingUpdateData()` (spreads `incomingData` when it's a map), `inlineUpdateData(map)` / `inlineUpdateData(vararg pairs)` (a literal map), `explicitUpdateData(dataId, value)` (writes one known id to a literal value), `explicitIncomingUpdateData(dataId)` (writes one known id, value from `incomingData`), or `explicitNullUpdateData(dataId)` (writes one known id to `null`).

**DSL example:**
```kotlin
UpdateData(
    trigger = EventTriggers.onSuccess(),
    updates = {
        update(
            dataSource = applicationSegmentedData("auth"),
            updateData = explicitIncomingUpdateData(dataId = "session")
        )
    }
)
```

**Triggers fired:** `OnSuccess` (every write completed, no data forwarded), `OnFailure` (at least one database write failed — fired once at the end, after every write was attempted, each failure logged).

**Notes:** in-memory data holders accept `null` (stored as a `null` entry: a `Single` read reports it missing, a `Full` read lists it as `null`); the local databases **don't support `null` yet** — entries resolving to `null` are silently skipped there instead of written. Updates targeting navigation data, a tile, or an inline source are silently ignored. `incoming*` variants are the only ones that read `incomingData`. Explicit variants are the only way to write a value that is itself a map/record intact under one key — the other variants would spread its keys instead.

## Event orchestration

### `RunEvents`

Runs this event's own `events` list inline, in order, each receiving this event's `incomingData` — the way to fan a single trigger out into several events, or group events for reuse.

**Parameters:** none beyond the base fields — `events` here **is the payload**, not a downstream chain (see Notes).

**DSL example:**
```kotlin
RunEvents(trigger = EventTriggers.onClick()) {
    BroadcastToSystem(
        trigger = EventTriggers.inline(),
        broadcastId = "cart_updated",
        data = incomingBroadcastData()
    )
    UpdateData(trigger = EventTriggers.inline(), updates = { /* ... */ })
}
```

**Triggers fired:** `OnSuccess` (every event in the list ran without throwing, no data forwarded), `OnFailure` (at least one threw — fired once at the end, after all were attempted, each failure logged).

**Notes:** unlike every other event in this catalog, `RunEvents.events` is not filtered by trigger before running — every entry runs, unconditionally, in order. Each one is run guarded, so one failing event doesn't stop the rest. The event manager already catches and logs whatever a built-in event throws, so with built-in events `OnFailure` effectively never fires. An entry that itself declares `OnSuccess` or `OnFailure` runs **twice**: once in the list with the incoming data, and once more when `RunEvents` fires that trigger, without data — declare entries with `EventTriggers.inline()`.

### `RunCancellableEvents`

Runs this event's own `events` list inside a cancellable coroutine job, registered in the client's `CancellableEventsHolder` under `cancellableEventId`. A later `CancelEvents` carrying the same id stops the job mid-flight. Starting a new job under an id that is still running cancels the previous one first, so the id always refers to the latest job.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `cancellableEventId` | `String` | required | Key the job is registered under — a **global namespace**, not scoped per screen — a global `CancellableEventsHolder` keyed by this id, see the `mosaic-client` skill's explicit-mechanisms table. |
| `tieToScreenLifecycle` | `Boolean` | `false` | `false`: the job is independent of the screen and keeps running after the user left, until it ends or a `CancelEvents` stops it. `true`: the job belongs to the screen that started it and is cancelled, and removed from the holder, when that screen is removed from the back stack (a screen only covered by another one keeps its jobs). |

**DSL example:**
```kotlin
RunCancellableEvents(trigger = EventTriggers.onDisplay(), cancellableEventId = "poll_status", tieToScreenLifecycle = true) {
    StartTimeLoop(trigger = EventTriggers.inline(), timeData = seconds(delay = 5))
}
```

**Triggers fired:** `OnSuccess` (as soon as the job is **registered**, not when the events finish — fire-and-forget), `OnFailure` (`events` is `null`, nothing to run).

**Notes:** same "events is the payload, not a chain" behavior as `RunEvents`. Runs in its own coroutine scope, so this event returns immediately after registering the job — it never waits for the wrapped events to complete. An entry that declares `OnSuccess` runs **twice** (at registration without data, and inside the job) — declare entries with `EventTriggers.inline()`. Its own `incomingData` is forwarded to the wrapped events. Without `tieToScreenLifecycle`, a countdown or loop inside the job keeps firing after the user left the screen (and a countdown still fires `OnTimeFinish`); with `tieToScreenLifecycle = true` they stop with the screen and a countdown never fires `OnTimeFinish` afterwards. Starting the same id again replaces the previous job together with its setting.

### `CancelEvents`

Cancels the coroutine job registered under `cancellableEventId`, stopping whatever `RunCancellableEvents` started with that id.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `cancellableEventId` | `String` | required | Key of the job to cancel. |

**DSL example:**
```kotlin
CancelEvents(trigger = EventTriggers.onClick(), cancellableEventId = "poll_status")
```

**Triggers fired:** `OnSuccess` (a running job was found and cancelled, no data forwarded), `OnFailure` (nothing registered under that id — either it never ran or already finished; a `NoSuchElementException` is passed as incoming data).

**Notes:** `incomingData` not consumed. Cancelling an id that already finished on its own is a normal `OnFailure`, not an exceptional case to guard against separately.

### `TriggerEvent`

Looks up the event registered on the screen under `eventId` and runs it inline — lets one event chain re-use another that lives on a different tile.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `eventId` | `String` | required | Id of the target event, looked up anywhere in the screen's tile tree. |

**DSL example:**
```kotlin
TriggerEvent(trigger = EventTriggers.onClick(), eventId = "shared_logout_flow")
```

**Triggers fired:** `OnSuccess` (target event ran, no data forwarded), `OnFailure` (no event registered under `eventId` — no data, logged). A target that throws is caught and logged by the event manager, so `TriggerEvent` still fires `OnSuccess`.

**Notes:** `incomingData` is forwarded unchanged to the event being run. The lookup searches the whole screen's tile tree (recursively, including nested navigation graphs' parent screens), not just the current tile.

### `UpdateEvents`

Patches events already registered on the screen — the event-level equivalent of `UpdateTiles`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `updates` | block, one entry per `update(eventId, data)` | required | Patches to apply. |

**DSL example:**
```kotlin
UpdateEvents(
    trigger = EventTriggers.onSuccess(),
    updates = {
        update(eventId = "retry_upload", data = mapOf("url" to "<|newUrl|>"))
    }
)
```

**Triggers fired:** `OnSuccess` (every update applied, no data forwarded), `OnFailure` (at least one update failed — no event carries that id, or the patch produced an event that cannot be decoded (wrong value type) — fired once at the end, after all updates were attempted).

**Notes:** `data` is merged into the target event's own parameters as a shallow JSON patch, the same mechanism `UpdateTiles` uses on tiles. All updates are attempted regardless of earlier failures. `incomingData` not consumed. This is also how infinite-scroll pagination advances the page: a `SendNetworkRequest`'s own `url` gets rewritten to the next page from inside its own success response — see this skill's §9.

## File system

### `DeleteFiles`

Deletes the file or files selected by `target` from the client's own file storage.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `target` | `DeleteTarget` | required | Which files to delete — `singleFile(fileName)` for one, `multipleFiles(fileNames)` for a list. |

**DSL example:**
```kotlin
DeleteFiles(trigger = EventTriggers.onClick(), target = singleFile("draft.json"))

DeleteFiles(trigger = EventTriggers.onClick(), target = multipleFiles(listOf("a.glb", "b.glb")))
```

**Triggers fired:** `OnSuccess` (every deletion completed, no data forwarded), `OnFailure` (at least one deletion failed — fired once, after all were attempted; the first `Throwable` as incoming data, every error logged).

**Notes:** `incomingData` not consumed. With `multipleFiles` every file is attempted even after one fails. A file that does not exist counts as a failure (`NoSuchElementException`). To delete a list only known at runtime (e.g. the result of `ListFiles`), build one `DeleteFiles` per item with `TransformData(applyPerItem = true)` and run them with `ProcessData(processWith = "EVENT_RUNNER")` — see `ListFiles`. Deleting the root (`""` or `/`) deletes the files directly inside it and keeps the root; subdirectories and the files inside them stay. Paths are relative to the storage root `/` and normalised (`\` counts as `/`, `..` never climbs above the root); the app's local database lives in a separate directory that no path reaches.

### `GetFile`

Reads the file stored under `fileName` and emits its content downstream, in the shape chosen by `outputType`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `fileName` | `String` | required | File to read. |
| `outputType` | `FileOutputType` | `arrayOfBytes()` | Shape of the emitted content — `arrayOfBytes()` (raw `ByteArray`), `flowOfBytes()` (streamed chunks, for large files), `platformFile()` (platform file handle), `mapObject()` (bytes decoded as JSON map), `base64()` (base64 string). |

**DSL example:**
```kotlin
GetFile(
    trigger = EventTriggers.onClick(),
    fileName = "avatar.png",
    outputType = platformFile()
)
```

**Triggers fired:** `OnSuccess` (content in the chosen shape as incoming data), `OnFailure` (read failed, no file exists under `fileName` — `NoSuchElementException` — or `MapObject` decoding failed; `Throwable` as incoming data, logged).

**Notes:** `incomingData` not consumed. Paths are relative to the storage root `/` and normalised (`\` counts as `/`, `..` never climbs above the root); the app's local database lives in a separate directory that no path reaches.

### `ListFiles`

Lists the files directly inside `directory` in the client's own file storage. Not recursive: subdirectories and the files inside them are skipped.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `directory` | `String` | required | Directory to list, relative to the storage root. |

**DSL example:**
```kotlin
ListFiles(
    trigger = EventTriggers.onClick(),
    directory = "models",
    events = {
        DeleteFiles(trigger = EventTriggers.onSuccess(), target = multipleFiles(listOf("models/old.glb")))
    }
)
```

**Triggers fired:** `OnSuccess` (the directory holds files — `List<String>` of paths as incoming data), `OnEmptyDir` (the directory exists but holds no files — no data), `OnFailure` (the directory doesn't exist — `DirNotFoundException` — or listing failed; `Throwable` as incoming data, logged).

**Notes:** `incomingData` not consumed. Returned paths are relative to the storage root, so they can be passed directly to `GetFile`/`DeleteFiles` as file names. The paths are sorted alphabetically, and an empty `directory` or `/` lists the storage root. A directory that only holds subdirectories fires `OnEmptyDir`. Typical use: after `DownloadFileToDisk` fires `OnInsufficientDiskSpace`, list the cached files to let the user pick what to clear. To delete all of them at once: `ListFiles` → `TransformData(applyPerItem = true, eventTemplate = { DeleteFiles(trigger = EventTriggers.inline(), target = singleFile("<||>")) })` → `ProcessData(processWith = "EVENT_RUNNER")`. Paths are relative to the storage root `/` and normalised (`\` counts as `/`, `..` never climbs above the root); the app's local database lives in a separate directory that no path reaches.

### `OpenFilePicker`

Opens the platform's native file picker and emits the chosen file downstream.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `fileType` | `FileType` | required | What can be picked — `imageFileType()`, `videoFileType()`, `imageAndVideoFileType()`, or `fileFileType(vararg extensions)` for arbitrary files narrowed by extension. |
| `pickMode` | `PickMode` | required | Currently only `singlePickMode()` exists. |
| `outputType` | `FileOutputType` | `platformFile()` | Shape of the emitted content — same 5 options as `GetFile`, different default. |

**DSL example:**
```kotlin
OpenFilePicker(
    trigger = EventTriggers.onClick(),
    fileType = imageFileType(),
    pickMode = singlePickMode(),
    outputType = platformFile()
)
```

**Triggers fired:** `OnSuccess` (file picked and read, content as incoming data), `OnCancelled` (user dismissed the picker without choosing, no data), `OnFailure` (`MapObject` decoding failed, or the picker itself threw — `Throwable` as incoming data).

**Notes:** on the web `fileType` reaches the browser as its accept list and the chosen file is not checked again. Default `outputType` is `platformFile()` here, but `arrayOfBytes()` on `GetFile` — the two events share the `FileOutputType` enum but not its default. `incomingData` not consumed.

### `SaveFile`

Writes the event's `incomingData` to `fileName` in the client's own file storage.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `fileName` | `String` | required | File to write. |
| `overrideIfExists` | `Boolean` | required (no default) | When `false`, the event first checks whether `fileName` already exists and refuses to write if so. |

**DSL example:**
```kotlin
SaveFile(
    trigger = EventTriggers.onSuccess(),
    fileName = "cache.bin",
    overrideIfExists = true
)
```

**Triggers fired:** `OnSuccess` (written, no data forwarded), `OnFailure` — three distinct causes, all logged: `incomingData` missing or not a `ByteArray` (`IllegalArgumentException`), `overrideIfExists = false` and the file already exists (`IllegalStateException`), or the write itself failed (its own `Throwable`).

**Notes:** `incomingData` is **required** and must be a `ByteArray` — this is the only way content reaches the event, there's no literal-content parameter. A blank `fileName` fails with an `IllegalArgumentException`. Paths are relative to the storage root `/` and normalised (`\` counts as `/`, `..` never climbs above the root); the app's local database lives in a separate directory that no path reaches.

## Image

### `TakePicture`

Opens the camera through the client's `CameraManager` and emits the captured photo downstream. Runs on the IO dispatcher.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `compression` | `CompressionScheme?` | `null` | `byQuality(percent)` or `byTargetSize(kb)` — when set, re-encodes the capture to WebP, upright (EXIF orientation applied). `byTargetSize` gives the best quality found that fits in the size, or quality 0 when none fits. `null` emits the original bytes untouched. |
| `resize` | `ImageResizeOptions?` | `null` | `imageResizeOptions(maxLongEdgePx = 2560, downscaleOnly = true, maintainAspectRatio = true)`. Only takes effect alongside a non-null `compression`; default resize options apply when left `null` there. `maxLongEdgePx = null` keeps the original size. `downscaleOnly = false` enlarges a smaller image to the limit. `maintainAspectRatio = false` applies the limit to each side on its own (with `downscaleOnly = false` too, the result is a square). |
| `outputType` | `OutputType` (`ArrayOfBytes`/`Base64`) | `pictureArrayOfBytes()` | Shape of the emitted image — `pictureArrayOfBytes()`/`pictureBase64()`. |

**DSL example:**
```kotlin
TakePicture(
    trigger = EventTriggers.onClick(),
    compression = byQuality(qualityPercent = 80f),
    outputType = pictureArrayOfBytes()
)
```

**Triggers fired:** `OnSuccess` (image in the chosen shape as incoming data), `OnCancelled` (camera returned nothing, e.g. user backed out), `OnFailure` (capturing or compressing threw — `Throwable` as incoming data).

**Notes:** `incomingData` not consumed. `resize` is silently a no-op if `compression` is `null`. On the web the camera is a full-screen browser preview; a missing camera or a refused permission fires `OnFailure` with the browser's error, and only the Cancelar button fires `OnCancelled`.

### `GetImageFromGallery`

Opens the platform picker restricted to images and emits the chosen image downstream. Same compression/resize contract as `TakePicture`. Runs on the IO dispatcher.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `compression` | `CompressionScheme?` | `null` | Same as `TakePicture` — re-encodes when set. |
| `resize` | `ImageResizeOptions?` | `null` | Same as `TakePicture` — only effective alongside `compression`. |
| `outputType` | `OutputType` (`ArrayOfBytes`/`Base64`) | `galleryArrayOfBytes()` | `galleryArrayOfBytes()`/`galleryBase64()`. |

**DSL example:**
```kotlin
GetImageFromGallery(
    trigger = EventTriggers.onClick(),
    compression = byQuality(qualityPercent = 80f),
    resize = imageResizeOptions(maxLongEdgePx = 1024),
    outputType = galleryArrayOfBytes()
)
```

**Triggers fired:** `OnSuccess` (image as incoming data), `OnCancelled` (picker dismissed without a choice), `OnFailure` (reading or compressing threw — `Throwable` as incoming data).

**Notes:** its `OutputType`/compression helpers are separate functions from `TakePicture`'s (`gallery*` vs. `picture*` prefix) even though the underlying types have the same shape — not shared between the two events. `incomingData` not consumed. Without `compression` the picked file is not checked and is emitted as bytes; with it, a file that is not an image ends in `OnFailure`.

## Menu & popup

### `ToggleMenu`

Flips the open/closed state of the `Menu` tile identified by `menuId`. Since the tile only closes on dismissal by itself, this is how a menu is opened from the server side — and, wired onto a menu item's click, how it's closed after acting on a selection.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `menuId` | `String` | required | Id of the target `Menu` tile. |

**DSL example:**
```kotlin
ToggleMenu(trigger = EventTriggers.onClick(), menuId = "item_menu")
```

**Triggers fired:** `OnSuccess` (signal reached the tile, no data forwarded), `OnFailure` (no tile with `menuId` currently mounted — `Throwable` as incoming data, logged).

**Notes:** `incomingData` not consumed. Picking an item does not close the menu: wire a `ToggleMenu` onto the item's click. A tap outside an open menu only dismisses it; in the web client it did not reach the tile underneath. If the id belongs to a tile of another type, the toggle is ignored and `OnSuccess` still fires.

### `TogglePopup`

Flips the open/closed state of the `Popup` tile identified by `popupId` — the same mechanism as `ToggleMenu`, for popups.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `popupId` | `String` | required | Id of the target `Popup` tile. |

**DSL example:**
```kotlin
TogglePopup(trigger = EventTriggers.onClick(), popupId = "info_popup")
```

**Triggers fired:** `OnSuccess` (signal reached the tile, no data forwarded), `OnFailure` (no tile with `popupId` currently mounted — `Throwable` as incoming data, logged).

**Notes:** `incomingData` not consumed. Wired to the anchor's click, it needs the `Popup` to be `focusable = true`: with the default `false`, the tap that dismisses an open popup also reaches the anchor and this event reopens it. With `focusable = true`, a tap outside an open popup only dismisses it; in the web client it did not reach the tile underneath. If the id belongs to a tile of another type, the toggle is ignored and `OnSuccess` still fires.

## Navigation

### `Navigate`

Navigates the graph registered under `navigatorId` to `destination`, pushing it onto the back stack.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `destination` | `String` | required | Screen id to navigate to. |
| `navigatorId` | `String` | required (no default anywhere in the framework) | Which registered navigator's back stack to push onto (`"root"` is the app's own, by convention). |
| `popUpTo` | `PopUpTo?` — `poppingUpTo(destination, inclusive)` | `null` | Pops entries up to `destination` before pushing the new one; a `destination` not in the back stack pops nothing. |
| `launchSingleTop` | `Boolean` | `true` | Does nothing when the destination is already the current entry; with `false`, a new entry of it is pushed with its own data. |
| `data` | `Map<String, AnySerializable>?` | `null` | Literal navigation arguments — wins over `incomingData` on key collision. Takes no `null` value. |

**DSL example:**
```kotlin
Navigate(
    trigger = EventTriggers.onSuccess(),
    destination = "product_details",
    navigatorId = "root",
    data = mapOf("productId" to "<|id|>")
)
```

**Triggers fired:** `OnSuccess` (navigation performed, no data forwarded), `OnFailure` (no navigator registered under `navigatorId`, or the navigator's graph does not declare `destination` — nothing is pushed, no data, logged).

**Notes:** navigation arguments the destination receives are `incomingData` merged with `data`, `data` winning on key collision — only map-shaped `incomingData` contributes, and its `null` values are dropped (navigation arguments are never `null`); `data` itself takes no `null` — the DSL does not compile one, and a `null` in the JSON makes the event fail to decode. With `launchSingleTop` (the default), navigating to the screen already on top does nothing at all — no push, no `popUpTo`, no new data — and `OnSuccess` still fires. The destination's `GetScreen`/`RefreshScreen` sends them as query parameters of its request, so values for the next screen go here and are not staged beforehand.

### `NavigateUp`

Pops the back stack of the graph registered under `navigatorId`, going back one entry.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `navigatorId` | `String` | required | Which registered navigator to pop. |

**DSL example:**
```kotlin
NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "root")
```

**Triggers fired:** `OnSuccess` (entry popped, no data forwarded), `OnFailure` (no navigator registered, or its back stack has a single entry (the last entry is never popped) — nothing is popped, no data, logged).

**Notes:** `incomingData` not consumed.

### `NavigateClearingStack`

Navigates the graph registered under `navigatorId` to `destination`, clearing the whole back stack so the destination becomes the only entry — the usual move after login or logout.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `destination` | `String` | required | Screen id to navigate to. |
| `navigatorId` | `String` | required | Which registered navigator's back stack to clear and push onto. |
| `launchSingleTop` | `Boolean` | `true` | Avoids stacking a second copy when the destination is already the current entry. |
| `data` | `Map<String, AnySerializable>?` | `null` | Same merge-with-`incomingData` semantics as `Navigate`. |

**DSL example:**
```kotlin
NavigateClearingStack(
    trigger = EventTriggers.onSuccess(),
    destination = "home",
    navigatorId = "root"
)
```

**Triggers fired:** `OnSuccess` (navigation performed, no data forwarded), `OnFailure` (no navigator registered, or the destination is not declared by the graph — nothing is pushed, no data, logged).

**Notes:** `launchSingleTop` works as in `Navigate`: with `true`, clearing to the screen already on top does nothing and `OnSuccess` still fires. Same `incomingData`+`data` merge rule as `Navigate`. The destination's `GetScreen`/`RefreshScreen` sends them as query parameters of its request, so values for the next screen go here and are not staged beforehand.

## Networking

### `DownloadFile`

Downloads `url` and hands the result to the platform's own download destination — the user's Downloads folder or equivalent.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `url` | `String?` | `null` | Endpoint — falls back to the URL staged in `NetworkParametersHolder` (see `SetIncomingDataToNetworkParamsHolderUrl`) when omitted; with neither, fails with `MissingRequestUrlException`. |
| `method` | `HttpMethod` | required | HTTP method — `httpGet()`, `httpPost()`, `httpPut()`, `httpDelete()`, `httpPatch()`, `httpHead()`, `httpOptions()`, `httpTrace()`, `httpQuery()`. |
| `body` | `AnySerializable?` | `null` | Request body. |
| `headers` | `Map<String, String>?` | `null` | Request headers. |
| `targetFileName` | `String` | required | Name the downloaded file is saved under. |
| `mimeType` | `String?` | `null` | Content type describing the saved file. |
| `timeouts` | `TimeoutsSchema?` | `null` | Request, connect and socket timeout overrides, built with `timeout(requestTimeoutMillis, connectTimeoutMillis, socketTimeoutMillis)`; `null` fields keep the client default. |

**DSL example:**
```kotlin
DownloadFile(
    trigger = EventTriggers.onClick(),
    url = "/api/reports/latest",
    method = httpGet(),
    targetFileName = "report.pdf",
    mimeType = "application/pdf"
)
```

**Triggers fired:** `OnStart` (before the download begins), `OnDownloadProgress` (repeatedly, progress as incoming data), then either `OnDownloadFinish` + `OnSuccess` (both carrying `targetFileName`) or `OnDownloadFailure` + `OnFailure` (both carrying the `Throwable`, logged) — or `OnCancelled` alone (user cancelled; neither failure trigger fires in that case).

**Notes:** the only one of the 3 download events with an `OnCancelled` trigger — it's the only one whose destination (the platform's public download UI) can be interactively cancelled by the user. `incomingData` not consumed. **Timeouts:** same as `UploadFile` — set `timeouts` for large files. On Android this event goes through the system `DownloadManager`, which ignores `timeouts`; on the web only `requestTimeoutMillis` applies, and without it the transfer gets the client's default of 20 seconds.

### `DownloadFileToDisk`

Downloads `url` into the client's own private file storage under `targetFileName` — `GetFile`/`DeleteFiles` can reach it afterwards.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `url` | `String?` | `null` | Endpoint — falls back to the URL staged in `NetworkParametersHolder` (see `SetIncomingDataToNetworkParamsHolderUrl`) when omitted; with neither, fails with `MissingRequestUrlException`. |
| `method` | `HttpMethod` | required | HTTP method — `httpGet()`, `httpPost()`, `httpPut()`, `httpDelete()`, `httpPatch()`, `httpHead()`, `httpOptions()`, `httpTrace()`, `httpQuery()`. |
| `body` | `AnySerializable?` | `null` | Request body. |
| `headers` | `Map<String, String>?` | `null` | Request headers. |
| `targetFileName` | `String` | required | Name the file is saved under, in the app's private storage. |
| `timeouts` | `TimeoutsSchema?` | `null` | Request, connect and socket timeout overrides, built with `timeout(requestTimeoutMillis, connectTimeoutMillis, socketTimeoutMillis)`; `null` fields keep the client default. |

**DSL example:**
```kotlin
DownloadFileToDisk(
    trigger = EventTriggers.onClick(),
    url = "/api/offline-data",
    method = httpGet(),
    targetFileName = "offline_cache.json"
)
```

**Triggers fired:** `OnStart`, `OnDownloadProgress` (progress as incoming data), then `OnDownloadFinish` + `OnSuccess` (both carrying `targetFileName`) or `OnDownloadFailure` + `OnFailure` (both carrying the `Throwable`, logged) — except when the device ran out of storage, where only `OnInsufficientDiskSpace` fires (carrying the `Throwable`, logged). No `OnCancelled` — private storage writes aren't interactively cancellable.

**Notes:** `incomingData` not consumed. **Timeouts:** same as `UploadFile` — set `timeouts` for large files; on the web only `requestTimeoutMillis` applies, and without it the transfer gets the client's default of 20 seconds. **Disk full:** `OnInsufficientDiskSpace` replaces `OnDownloadFailure`/`OnFailure` for that failure and the partially written file is deleted first; the failure is detected by matching the platform's error message, so an unrecognized message falls back to the regular failure triggers.

### `DownloadFileToMemory`

Downloads `url` without touching the filesystem, keeping the content in memory.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `url` | `String?` | `null` | Endpoint — falls back to the URL staged in `NetworkParametersHolder` (see `SetIncomingDataToNetworkParamsHolderUrl`) when omitted; with neither, fails with `MissingRequestUrlException`. |
| `method` | `HttpMethod` | required | HTTP method — `httpGet()`, `httpPost()`, `httpPut()`, `httpDelete()`, `httpPatch()`, `httpHead()`, `httpOptions()`, `httpTrace()`, `httpQuery()`. |
| `body` | `AnySerializable?` | `null` | Request body. |
| `headers` | `Map<String, String>?` | `null` | Request headers. |
| `timeouts` | `TimeoutsSchema?` | `null` | Request, connect and socket timeout overrides, built with `timeout(requestTimeoutMillis, connectTimeoutMillis, socketTimeoutMillis)`; `null` fields keep the client default. |

**DSL example:**
```kotlin
DownloadFileToMemory(
    trigger = EventTriggers.onClick(),
    url = "/api/thumbnail",
    method = httpGet()
)
```

**Triggers fired:** `OnStart`, `OnDownloadProgress` (progress as incoming data), then `OnDownloadFinish` + `OnSuccess` (both carrying the downloaded content as a `ByteArray`, not a file name) or `OnDownloadFailure` + `OnFailure` (both carrying the `Throwable`, logged).

**Notes:** the only download event that never touches the filesystem. `incomingData` not consumed. **Timeouts:** same as `UploadFile` — set `timeouts` for large files; on the web only `requestTimeoutMillis` applies, and without it the transfer gets the client's default of 20 seconds.

### `SendNetworkRequest`

Sends an HTTP request to `url` and emits the response downstream — the general-purpose way to talk to a backend from inside an event chain.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `url` | `String?` | `null` | Endpoint — falls back to the URL staged in `NetworkParametersHolder` (see `SetIncomingDataToNetworkParamsHolderUrl`) when omitted; with neither, fails with `MissingRequestUrlException`. |
| `method` | `HttpMethod` | required | HTTP method — `httpGet()`, `httpPost()`, `httpPut()`, `httpDelete()`, `httpPatch()`, `httpHead()`, `httpOptions()`, `httpTrace()`, `httpQuery()`. |
| `body` | `AnySerializable?` | `null` | Request body. |
| `headers` | `Map<String, String>?` | `null` | Request headers. |
| `timeouts` | `TimeoutsSchema?` | `null` | Request, connect and socket timeout overrides, built with `timeout(requestTimeoutMillis, connectTimeoutMillis, socketTimeoutMillis)`; `null` fields keep the client default. |

**DSL example:**
```kotlin
SendNetworkRequest(
    trigger = EventTriggers.onClick(),
    url = "/api/login",
    method = httpPost()
)
```

**Triggers fired:** `OnStart` (before sending) — then exactly one outcome trigger per response: `OnNetworkResponse`/`OnNetworkFailure` (only if this event has a child wired to that **exact** HTTP status code — the first for 2xx, the second for the rest, parsed body as incoming data), otherwise `OnSuccess` (2xx) or `OnFailure` (non-2xx, parsed body as incoming data — or the request itself failed, e.g. timeout/no connectivity, `Throwable` as incoming data, logged).

**Notes:** response body is auto-parsed — JSON content types become plain maps/lists/primitives, everything else stays a raw `ByteArray`; a JSON body that fails to parse yields `null` rather than throwing. `incomingData` not consumed by this event, but its parsed response becomes the next event's `incomingData`. For slow endpoints set `timeouts = timeout(requestTimeoutMillis = …, socketTimeoutMillis = …)`: the socket timeout also bounds the wait for the response headers, and on Android (OkHttp) it otherwise defaults to the client's global value.

### `SetIncomingDataToNetworkParamsHolderBody`

Stores the event's `incomingData` as the request body in the client's `NetworkParametersHolder`, so a later request in the chain picks it up instead of carrying the body on its own schema.

**Parameters:** none beyond the base fields.

**DSL example:**
```kotlin
SetIncomingDataToNetworkParamsHolderBody(trigger = EventTriggers.onSuccess())
```

**Triggers fired:** `OnSuccess` (stored, no data forwarded), `OnFailure` (`incomingData` is `null`, logged).

**Notes:** `incomingData` is **required** — any non-null value is accepted as-is, no type validation. See the `mosaic-client` skill's explicit-mechanisms table for `NetworkParametersHolder`'s "whoever consumes it first wins" behavior — this event only stages the value, it doesn't guarantee which subsequent network event reads it.

### `SetIncomingDataToNetworkParamsHolderHeaders`

Same staging mechanism as the Body variant, for request headers.

**Parameters:** none beyond the base fields.

**DSL example:**
```kotlin
SetIncomingDataToNetworkParamsHolderHeaders(trigger = EventTriggers.onSuccess())
```

**Triggers fired:** `OnSuccess` (stored, no data forwarded), `OnFailure` (`incomingData` missing, not a map, or holds no `String` value at all — logged).

**Notes:** `incomingData` must be a map holding **at least one** `String` value — entries whose value isn't a `String` are silently dropped rather than failing the whole event.

### `SetIncomingDataToNetworkParamsHolderQueryParameters`

Same staging mechanism, for query parameters.

**Parameters:** none beyond the base fields.

**DSL example:**
```kotlin
SetIncomingDataToNetworkParamsHolderQueryParameters(trigger = EventTriggers.onSuccess())
```

**Triggers fired:** `OnSuccess` (stored, no data forwarded), `OnFailure` (`incomingData` missing or not a map — logged).

**Notes:** unlike the Headers variant, there's no "at least one valid value" requirement here — any map keyed by `String` is accepted, values aren't validated.

### `SetIncomingDataToNetworkParamsHolderUrl`

Same staging mechanism, for the URL.

**Parameters:** none beyond the base fields.

**DSL example:**
```kotlin
SetIncomingDataToNetworkParamsHolderUrl(trigger = EventTriggers.onSuccess())
```

**Triggers fired:** `OnSuccess` (stored, no data forwarded), `OnFailure` (`incomingData` missing or not a `String` — logged).

**Notes:** the next network event whose own `url` is `null` (`SendNetworkRequest`, `DownloadFile`, `DownloadFileToDisk`, `DownloadFileToMemory`, `UploadFile`) uses the staged URL, and one with its own `url` ignores it. With no URL anywhere the event fails with `MissingRequestUrlException`. No data is forwarded after staging, so a `PlatformFile` has to be read again (for example with `GetFile`) before an `UploadFile`.

### `UploadFile`

Uploads the file carried in the event's `incomingData` to `url`, reporting progress as it goes. Pair with `OpenFilePicker` or `GetFile` using their `PlatformFile` output.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `url` | `String?` | `null` | Endpoint — falls back to the URL staged in `NetworkParametersHolder` (see `SetIncomingDataToNetworkParamsHolderUrl`) when omitted; with neither, fails with `MissingRequestUrlException`. |
| `method` | `HttpMethod` | `httpPut()` | HTTP method — the only networking event with a non-required default here. |
| `headers` | `Map<String, String>?` | `null` | Request headers. |
| `contentType` | `String?` | `null` | Content type of the uploaded file. |
| `timeouts` | `TimeoutsSchema?` | `null` | Request, connect and socket timeout overrides, built with `timeout(requestTimeoutMillis, connectTimeoutMillis, socketTimeoutMillis)`; `null` fields keep the client default. |

**DSL example:**
```kotlin
UploadFile(
    trigger = EventTriggers.onSuccess(),
    url = "<|signedUrl|>",
    contentType = "image/png"
)
```

**Triggers fired:** `OnStart` (after `incomingData` was validated, before the upload begins), `OnUploadProgress` (repeatedly, progress as incoming data), then `OnNetworkResponse`/`OnNetworkFailure` (only if a child is wired to the exact status) or `OnSuccess` (parsed body as incoming data) — or `OnFailure`, three distinct causes: `incomingData` not a `PlatformFile` (fires **before** `OnStart`, no data), non-2xx response with no status-specific child (parsed body as incoming data), or the upload itself failing (`Throwable`).

**Notes:** `incomingData` is **required** and must be a `PlatformFile`. Response parsing follows the same JSON-or-raw-bytes rule as `SendNetworkRequest`. **Timeouts:** the client default request timeout (20s) covers the whole transfer, so set `timeouts` for large files — e.g. `timeout(requestTimeoutMillis = 15 * 60_000, socketTimeoutMillis = 60_000)` keeps slow-but-progressing uploads alive while still failing a stalled one. On the web only `requestTimeoutMillis` applies (mapped to `XMLHttpRequest.timeout`), and without it the upload gets the client's default of 20 seconds.

## Overlays

Two structurally different groups: `BottomSheet`/`ModalBottomSheet`/`Dialog` are addressed by an id you choose and can fail (`OnFailure` exists); `NavigationDrawer`/`Snackbar` are pure fire-and-forget broadcasts with no id (one drawer/snackbar per screen) and no `OnFailure` at all.

### `DisplayBottomSheet`

Shows a **non-modal** bottom sheet built from `tiles`, registered under `bottomSheetId` — doesn't dim or block the content behind it.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `bottomSheetId` | `String` | required | Id this sheet is registered under, for `DismissBottomSheet` to target later. |
| `tiles` | `List<TileSchema>` | required | Sheet content. |
| `isCancellable` | `Boolean` | required | Whether the user can dismiss it by gesture. |
| `fill` | `Boolean` | required | Whether the sheet takes the full height. |
| `allowsPartialExpansion` | `Boolean` | required | Whether it stops at a half-expanded state before reaching full height. |
| `appearance` | `SheetAppearanceSchema?` | `null` | `sheetAppearance(shape, containerColor, contentColor, tonalElevation, scrimColor, maxWidth, dragHandle)`. A value left out keeps the current look. `scrimColor` does not apply to this non-modal sheet. `maxWidth` is dp (default 400). `dragHandle`: `true` always draws the handle, `false` draws neither handle nor spacer, absent keeps the rule (handle when cancellable, 44dp spacer otherwise). |

**DSL example:**
```kotlin
DisplayBottomSheet(
    trigger = EventTriggers.onClick(),
    bottomSheetId = "filters",
    isCancellable = true,
    fill = false,
    allowsPartialExpansion = true,
    tiles = { Column { /* filter controls */ } }
)
```

**Triggers fired:** `OnSuccess` (added, no data forwarded), `OnFailure` (couldn't be added — typically `bottomSheetId` already in use — `Throwable` as incoming data), `OnDisplay` (fires once, when the sheet actually enters composition on screen — later than `OnSuccess`, which fires as soon as it's registered), `OnDismiss` (fires once, after the sheet has left the screen however it was closed — its Dismiss event, a gesture, a scrim tap or back, or a new state of the screen while it was open; by then it was removed and `bottomSheetId` is free again. Only for a sheet that was shown, never when the screen itself goes away; no data forwarded).

**Notes:** `incomingData` not consumed. The id is unique per kind: while an overlay of this kind is open or still closing under it, a new display fires `OnFailure` (`OverlayAlreadyAddedException`: `Overlay <id> already added`); a dialog, a bottom sheet and a modal bottom sheet can use the same id at once, each closed by its own Dismiss. An overlay the user closes by gesture, scrim or back is removed without running any Dismiss event, and `OnDismiss` fires either way. A new state of the screen (`ChangeScreenState`, `GetScreen`, `RefreshScreen`) removes every overlay at once.

### `DismissBottomSheet`

Closes the bottom sheet registered under `bottomSheetId`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `bottomSheetId` | `String` | required | Id of the sheet to close. |

**DSL example:**
```kotlin
DismissBottomSheet(trigger = EventTriggers.onClick(), bottomSheetId = "filters")
```

**Triggers fired:** `OnSuccess` (the overlay started closing, no data forwarded), `OnFailure` (no sheet showing under that id — `Throwable` as incoming data).

**Notes:** dismissal here starts the two-phase animation handshake described in §6 "Event Chaining" — the overlay isn't actually gone from the tree the instant this event succeeds. Only an overlay of this event's own kind is found: the id of a dialog, or of the other kind of sheet, fires `OnFailure` (`Overlay <id> not exists`) and leaves that overlay open. Dismissing an overlay that is already closing still succeeds. Once it has left the screen (by a dismiss, a gesture, a scrim tap or back), a later dismiss fires `OnFailure`, and the Display event that showed it fires `OnDismiss`.

### `DisplayModalBottomSheet`

Shows a **modal** bottom sheet built from `tiles`, registered under `modalBottomSheetId` — unlike the plain variant, this one dims and blocks the content behind it.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `modalBottomSheetId` | `String` | required | Id this sheet is registered under. |
| `tiles` | `List<TileSchema>` | required | Sheet content. |
| `isCancellable` | `Boolean` | required | Whether the user can dismiss it by gesture or scrim tap. |
| `fill` | `Boolean` | required | Whether the sheet takes the full height. |
| `allowsPartialExpansion` | `Boolean` | required | Whether it stops at a half-expanded state. |
| `appearance` | `SheetAppearanceSchema?` | `null` | `sheetAppearance(shape, containerColor, contentColor, tonalElevation, scrimColor, maxWidth, dragHandle)`. A value left out keeps the current look. `scrimColor` is the color of the area behind the sheet. `maxWidth` is dp (default 400). `dragHandle`: `true` always draws the handle, `false` draws neither handle nor spacer, absent keeps the rule (handle when cancellable, 44dp spacer otherwise). |

**DSL example:**
```kotlin
DisplayModalBottomSheet(
    trigger = EventTriggers.onClick(),
    modalBottomSheetId = "share_sheet",
    isCancellable = true,
    fill = false,
    allowsPartialExpansion = false,
    tiles = { /* share options */ }
)
```

**Triggers fired:** `OnSuccess` (added, no data forwarded), `OnFailure` (couldn't be added, typically `modalBottomSheetId` already in use — `Throwable` as incoming data), `OnDisplay` (fires once, when the sheet actually enters composition on screen — later than `OnSuccess`, which fires as soon as it's registered), `OnDismiss` (fires once, after the sheet has left the screen however it was closed — its Dismiss event, a gesture, a scrim tap or back, or a new state of the screen while it was open; by then it was removed and `modalBottomSheetId` is free again. Only for a sheet that was shown, never when the screen itself goes away; no data forwarded).

**Notes:** `incomingData` not consumed. The id is unique per kind: while an overlay of this kind is open or still closing under it, a new display fires `OnFailure` (`OverlayAlreadyAddedException`: `Overlay <id> already added`); a dialog, a bottom sheet and a modal bottom sheet can use the same id at once, each closed by its own Dismiss. An overlay the user closes by gesture, scrim or back is removed without running any Dismiss event, and `OnDismiss` fires either way. A new state of the screen (`ChangeScreenState`, `GetScreen`, `RefreshScreen`) removes every overlay at once.

### `DismissModalBottomSheet`

Closes the modal bottom sheet registered under `modalBottomSheetId`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `modalBottomSheetId` | `String` | required | Id of the sheet to close. |

**DSL example:**
```kotlin
DismissModalBottomSheet(trigger = EventTriggers.onClick(), modalBottomSheetId = "share_sheet")
```

**Triggers fired:** `OnSuccess` (the overlay started closing, no data forwarded), `OnFailure` (nothing showing under that id — `Throwable` as incoming data).

**Notes:** same two-phase dismissal handshake as `DismissBottomSheet`. Only an overlay of this event's own kind is found: the id of a dialog, or of the other kind of sheet, fires `OnFailure` (`Overlay <id> not exists`) and leaves that overlay open. Dismissing an overlay that is already closing still succeeds. Once it has left the screen (by a dismiss, a gesture, a scrim tap or back), a later dismiss fires `OnFailure`, and the Display event that showed it fires `OnDismiss`.

### `DisplayDialog`

Shows a dialog built from `tiles`, registered under `dialogId`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `dialogId` | `String` | required | Id this dialog is registered under. |
| `tiles` | `List<TileSchema>` | required | Dialog content. |
| `isCancellable` | `Boolean` | required | Whether the back gesture or a scrim tap dismisses it. |
| `usePlatformDefaultWidth` | `Boolean` | required | `false` sizes the dialog from its content: at least 280 dp, at most 560 dp or the whole window when it is narrower; a tile that fills the width makes it that wide. `true` takes the platform's default width whatever the content: up to 560 dp, with a margin at the sides of a narrow window where the platform leaves one. |
| `appearance` | `DialogAppearanceSchema?` | `null` | `dialogAppearance(shape, containerColor, contentColor, tonalElevation)` for the dialog's surface. A value left out keeps the current look (large shape, `surface` color, no elevation). |

**DSL example:**
```kotlin
DisplayDialog(
    trigger = EventTriggers.onClick(),
    dialogId = "confirm_delete",
    isCancellable = true,
    usePlatformDefaultWidth = true,
    tiles = { /* confirmation content */ }
)
```

**Triggers fired:** `OnSuccess` (added, no data forwarded), `OnFailure` (couldn't be added, typically `dialogId` already in use — `Throwable` as incoming data), `OnDisplay` (fires once, when the dialog actually enters composition on screen — later than `OnSuccess`, which fires as soon as it's registered), `OnDismiss` (fires once, after the dialog has left the screen however it was closed — its Dismiss event, a gesture, a scrim tap or back, or a new state of the screen while it was open; by then it was removed and `dialogId` is free again. Only for a dialog that was shown, never when the screen itself goes away; no data forwarded).

**Notes:** `incomingData` not consumed. Unlike the two bottom sheet variants, `Dialog`'s dismissal has **no exit animation to wait for** — its two-phase handshake resolves instantly. The id is unique per kind: while an overlay of this kind is open or still closing under it, a new display fires `OnFailure` (`OverlayAlreadyAddedException`: `Overlay <id> already added`); a dialog, a bottom sheet and a modal bottom sheet can use the same id at once, each closed by its own Dismiss. An overlay the user closes by gesture, scrim or back is removed without running any Dismiss event, and `OnDismiss` fires either way. A new state of the screen (`ChangeScreenState`, `GetScreen`, `RefreshScreen`) removes every overlay at once.

### `DismissDialog`

Closes the dialog registered under `dialogId`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `dialogId` | `String` | required | Id of the dialog to close. |

**DSL example:**
```kotlin
DismissDialog(trigger = EventTriggers.onClick(), dialogId = "confirm_delete")
```

**Triggers fired:** `OnSuccess` (the overlay started closing, no data forwarded), `OnFailure` (nothing showing under that id — `Throwable` as incoming data).

**Notes:** `incomingData` not consumed. Only an overlay of this event's own kind is found: the id of a dialog, or of the other kind of sheet, fires `OnFailure` (`Overlay <id> not exists`) and leaves that overlay open. Dismissing an overlay that is already closing still succeeds. Once it has left the screen (by a dismiss, a gesture, a scrim tap or back), a later dismiss fires `OnFailure`, and the Display event that showed it fires `OnDismiss`.

### `DisplayNavigationDrawer`

Opens the screen's navigation drawer, by broadcasting an open command on the screen's broadcast channel. The drawer's content is declared on the screen itself (`ScreenTileSchema.navigationDrawerTiles`), so this event carries no parameters — there's only ever one drawer per screen.

**Parameters:** none beyond the base fields.

**DSL example:**
```kotlin
DisplayNavigationDrawer(trigger = EventTriggers.onClick())
```

**Triggers fired:** `OnSuccess` — always, right after the broadcast, fire-and-forget. Fires even when the screen declares no drawer at all.

**Notes:** no `OnFailure` exists for this event — see the group note above. `incomingData` not consumed.

### `DismissNavigationDrawer`

Closes the screen's navigation drawer, by broadcasting a close command.

**Parameters:** none beyond the base fields.

**DSL example:**
```kotlin
DismissNavigationDrawer(trigger = EventTriggers.onClick())
```

**Triggers fired:** `OnSuccess` — always, fire-and-forget. Fires even when no drawer is open.

**Notes:** `incomingData` not consumed.

### `DisplaySnackbar`

Shows a snackbar with `message`, by broadcasting a display command on the screen's broadcast channel.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `message` | `String` | required | Snackbar text. |
| `duration` | `SnackbarDuration` (`Short`/`Long`/`Indefinite`) | `Short` — `snackbarShortDuration()`/`snackbarLongDuration()`/`snackbarIndefiniteDuration()` | How long it stays visible. |
| `actionLabel` | `String?` | `null` | Adds an action button when non-null. |
| `appearance` | `SnackbarAppearanceSchema?` | `null` | `snackbarAppearance(containerColor, contentColor, actionContentColor, dismissActionContentColor, shape)`. A value left out keeps the Material 3 default. `actionContentColor` paints the text of the action button; `dismissActionContentColor` is for a close button this snackbar does not have, so it changes nothing. `OnSnackbarAction` and `OnSnackbarDismissed` fire as before. |

**DSL example:**
```kotlin
DisplaySnackbar(
    trigger = EventTriggers.onFailure(),
    message = "Login failed",
    duration = snackbarShortDuration()
)
```

**Triggers fired:** `OnSuccess` (right after the broadcast, before the snackbar has actually resolved — fire-and-forget), then, **later, asynchronously**: `OnSnackbarAction` (user pressed the action button) or `OnSnackbarDismissed` (it went away without the action being pressed).

**Notes:** `incomingData` not consumed. `OnSuccess` firing doesn't mean the snackbar was seen or resolved — it only confirms the broadcast was sent; `OnSnackbarAction`/`OnSnackbarDismissed` are the events that reflect what actually happened, and can fire well after `OnSuccess` already ran downstream events.

### `DismissSnackbar`

Hides the snackbar currently showing on the screen, by broadcasting a dismiss command.

**Parameters:** none beyond the base fields.

**DSL example:**
```kotlin
DismissSnackbar(trigger = EventTriggers.onClick())
```

**Triggers fired:** `OnSuccess` — always, fire-and-forget. Fires even when no snackbar is showing.

**Notes:** `incomingData` not consumed.

## Pull to refresh

### `StopRefreshing`

Stops the loading indicator of the `PullToRefresh` tile identified by `tileId`. The tile never hides its own spinner — this event has to close every refresh flow, on the success branch and the failure branch alike (see `references/tiles.md`'s `PullToRefresh` entry).

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tileId` | `String` | required | Id of the target `PullToRefresh` tile. |

**DSL example:**
```kotlin
RefreshScreen(
    trigger = EventTriggers.onPull(),
    events = {
        StopRefreshing(trigger = EventTriggers.onSuccess(), tileId = "list")
        StopRefreshing(trigger = EventTriggers.onFailure(), tileId = "list")
    }
)
```

**Triggers fired:** `OnSuccess` (signal reached the tile, no data forwarded), `OnFailure` (no tile with `tileId` currently mounted — `Throwable` as incoming data).

**Notes:** `incomingData` not consumed. Forgetting to chain this on the failure branch is the single most common way a `PullToRefresh` spinner gets stuck. Stopping a tile that is not refreshing changes nothing and `OnSuccess` still fires. If the id belongs to a tile of another type, the event is ignored and `OnSuccess` still fires.

## Screen

### `GetScreen`

Fetches the payload of the screen this event lives in and emits it downstream **without applying it**. Pair with `ChangeScreenState` to decide when and how the fetched content is installed.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `method` | `HttpMethod` | `httpGet()` | HTTP method for the fetch. |
| `body` | `AnySerializable?` | `null` | Request body, sent as JSON. A `GET` cannot carry one (see notes). |
| `headers` | `Map<String, String>?` | `null` | Request headers. |
| `timeouts` | `TimeoutsSchema?` | `null` | Request, connect and socket timeout overrides, built with `timeout(requestTimeoutMillis, connectTimeoutMillis, socketTimeoutMillis)`; `null` fields keep the client default. |
| `sendNavigationData` | `Boolean` | `true` | Whether the arguments this screen was opened with are sent as query parameters of the request. |
| `navigationDataKeys` | `List<String>?` | `null` | When set, only these navigation argument keys are sent. |

**DSL example:**
```kotlin
GetScreen(
    trigger = EventTriggers.onDisplay(),
    events = { ChangeScreenState(trigger = EventTriggers.onSuccess(), state = successState()) }
)
```

**Triggers fired:** `OnStart` (before the request), `OnSuccess` (the fetched `ScreenModel` as incoming data, ready for `ChangeScreenState`), `OnNetworkFailure` (only if this event has a child wired to the exact HTTP status of the failure), otherwise `OnFailure` (every other failure — `Throwable` as incoming data, logged).

**Notes:** the request always targets **this screen's own id** — there's no way to fetch a different screen's content through this event; fetching another screen is always navigation (`Navigate`/`NavigateClearingStack`). This is exactly the pair the `initialEvents` default of every `entry{}` uses. `incomingData` not consumed. **Navigation arguments:** the arguments the screen was opened with (the `data` of the `Navigate` that opened it, or values captured by a deep link) are sent as query parameters, so the same screen id and arguments always produce the same request however the entry was created — no staging before `Navigate` is needed. Only strings, booleans and numbers are sent (lists and maps are skipped); parameters staged by the `SetIncomingDataToNetworkParamsHolder*` events are applied on top and win on a shared key. **Cache:** the client keeps the last response of each screen. When a request fails for a reason other than an HTTP error (a timeout, being offline) and a copy is cached, that copy is returned and `OnSuccess` fires with it; the failure only reaches `OnFailure` when that screen was never fetched with the same arguments and body. An HTTP error is never replaced by the cache. While the cached copy's `ttl` (set on `Screen`) is in the future, it is returned without a request. A `GET` that carries a body, its own or one staged by `SetIncomingDataToNetworkParamsHolderBody`, fails with a `GetRequestWithBodyException` before anything is sent; the staged parameters are still cleared and `onFailure` fires with the error.

### `RefreshScreen`

Refetches the screen this event lives in **and applies the result to it** — `GetScreen` + `ChangeScreenState` fused into one step. The screen moves to its initial (loading) state, then to success with the new content or to its failure state.

**Parameters:** identical to `GetScreen` — `method` (default `httpGet()`), `body`, `headers`, `timeouts`, `sendNavigationData` (default `true`), `navigationDataKeys` (default `null`); the screen's navigation arguments are sent as query parameters exactly as `GetScreen` does.

**DSL example:**
```kotlin
RefreshScreen(trigger = EventTriggers.onPull())
```

**Triggers fired:** `OnSuccess` (fetched and applied, `ScreenModel` as incoming data), `OnNetworkFailure` (status-specific child exists), otherwise `OnFailure` (every other failure — `Throwable` as incoming data, logged; the screen is left in its failure state either way).

**Notes:** unlike `GetScreen`, no extra event is needed to install what came back — but that also means it always flashes the screen back to its loading state first, even if the previous content is still valid. `incomingData` not consumed. **Cache:** the client keeps the last response of each screen. When a request fails for a reason other than an HTTP error (a timeout, being offline) and a copy is cached, that copy is returned and `OnSuccess` fires with it; the failure only reaches `OnFailure` when that screen was never fetched with the same arguments and body. An HTTP error is never replaced by the cache. While the cached copy's `ttl` (set on `Screen`) is in the future, it is returned without a request. The screen is moved to its new state (Success or Failure) before the child events run, so a child can update the tiles of the new state. A `GET` with a body (its own or a staged one) fails before anything is sent, exactly as in `GetScreen`: the screen goes to its failure state and `onFailure` fires with the `GetRequestWithBodyException`.

### `ChangeScreenState`

Moves the screen this event lives in to another state, with no network call involved.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `state` | `State` — `initialState()`, `failureState()`, or `successState(data?)` | required | Target state. `Success.data` (tiles/navigationDrawerTiles/events) is optional. |

**DSL example:**
```kotlin
ChangeScreenState(trigger = EventTriggers.onSuccess(), state = successState())
```

**Triggers fired:** `OnSuccess` (state applied, no data forwarded), `OnFailure` (applying the state threw — including `Success` with no declared data and no `ScreenModel` in `incomingData` — no data, logged).

**Notes:** for `Success`, content comes from `state`'s own `data` when passed to `successState(data)`, otherwise from `incomingData`, which must then be a `ScreenModel` — typically the one produced by a preceding `GetScreen`. `successState()` with no argument (the default used by every `entry{}`) always relies on `incomingData`. Every state change rebuilds the screen's tiles from scratch, also when the state is the one the screen is already in, so anything set on the tiles is lost. The `ScreenData.events` of a `Success` are the screen's own events: their `OnDisplay` events run each time the screen displays a state, and `navigationDrawerTiles` becomes the screen's drawer. The event acts on the screen that holds it, never on another one. A child event runs after the state is applied, so it can update the tiles of the new state.

## Scroll

### `ScrollColumnTile`

Scrolls the `Column` or `LazyColumn` tile identified by `tileId`, by broadcasting a scroll command on the screen's broadcast channel.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tileId` | `String` | required | Target tile. |
| `where` | `Where` — `scrollColumnToTop()`, `scrollColumnTo(index)`, `scrollColumnToBottom()` | required | Scroll destination. |
| `smoothly` | `Boolean` | required | Animated vs. immediate jump. |

**DSL example:**
```kotlin
ScrollColumnTile(
    trigger = EventTriggers.onClick(),
    tileId = "list",
    where = scrollColumnToTop(),
    smoothly = true
)
```

**Triggers fired:** `OnSuccess` — always, fire-and-forget, fires even when no tile carries `tileId`.

**Notes:** `where`'s `To(index)` is read as a **pixel offset** by a plain `Column` and as a **child index** by a `LazyColumn` — same field, different meaning depending on which tile receives it. `incomingData` not consumed, no `OnFailure` exists. A LazyColumn clamps an index past its end to the last child (scrollColumnTo(200) over 20 children lands on the last one); a Column clamps the pixel offset to its scroll range. Does nothing on a Column built with scrollable = false.

### `ScrollRowTile`

Horizontal counterpart of `ScrollColumnTile`, for `Row`/`LazyRow`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tileId` | `String` | required | Target tile. |
| `where` | `Where` — `scrollRowToStart()`, `scrollRowTo(index)`, `scrollRowToEnd()` | required | Scroll destination. |
| `smoothly` | `Boolean` | required | Animated vs. immediate jump. |

**DSL example:**
```kotlin
ScrollRowTile(
    trigger = EventTriggers.onClick(),
    tileId = "tabs_row",
    where = scrollRowTo(index = 3),
    smoothly = true
)
```

**Triggers fired:** `OnSuccess` — always, fire-and-forget.

**Notes:** same pixel-offset-vs-index distinction as `ScrollColumnTile`, on the horizontal axis. No `OnFailure`. A LazyRow clamps an index past its end to the last child; a Row clamps the pixel offset to its scroll range. Does nothing on a Row built with scrollable = false.

### `ScrollPagerTile`

Moves the `Pager` or `Carousel` tile identified by `tileId` to another page/item.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `tileId` | `String` | required | Target tile. |
| `where` | `Where` — `scrollPageToBegin()`, `scrollPageToPreviousPage()`, `scrollPageToNextPage()`, `scrollPageToEnd()` | required | Scroll destination. |
| `smoothly` | `Boolean` | required | Animated vs. immediate jump. |

**DSL example:**
```kotlin
ScrollPagerTile(
    trigger = EventTriggers.onClick(),
    tileId = "onboarding",
    where = scrollPageToNextPage(),
    smoothly = true
)
```

**Triggers fired:** `OnSuccess` — always, fire-and-forget.

**Notes:** unlike the other two, there's no `To(index)` variant — only relative navigation (begin/end/next/previous). The receiving tile clamps the result, so requesting the next page on the last one is a no-op, not an error. Shared by both `Pager` and `Carousel` (they use the same broadcast). No `OnFailure`. Obeyed by Pager, VerticalPager, Carousel and HorizontalCenteredHeroCarousel; a Previous on the first page and a Next on the last leave the tile where it is and onSuccess fires anyway.

## Security & system

### `RequestPermission`

Asks the platform for the runtime permissions listed in `permissions`, through the client's `PermissionManager`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `permissions` | `List<Permissions>` | required | Requested permissions — `cameraPermission()`, `galleryPermission()`, `storagePermission()`, `microphonePermission()`, `locationPermission()`, `notificationPermission()`, `contactsPermission()`. |

**DSL example:**
```kotlin
RequestPermission(
    trigger = EventTriggers.onClick(),
    permissions = listOf(cameraPermission(), microphonePermission())
)
```

**Triggers fired:** `OnPermissionsAcquired` then `OnSuccess` (every requested permission granted), `OnPermissionsDenied` then `OnFailure` (denied), `OnPermissionRationale` (platform wants a rationale shown before asking again — chain the explanation onto this and request once more). No data passed in any case.

**Notes:** `incomingData` not consumed. `Rationale` is Android-only in practice (per platform permission APIs); other platforms only ever produce `Granted`/`Denied`. Permissions are asked in list order and the first one not granted ends the request; an empty list is granted. In the browser client camera, microphone, location and notification open the browser prompt (any error or refusal is denied) while gallery, storage and contacts count as granted without asking; the desktop client grants everything.

### `BroadcastToSystem`

Publishes a value on the client's system broadcast channel under `broadcastId` — the outbound half of the bridge between server-declared flows and native app code (push notifications, connectivity changes, etc. can be the *inbound* half via `SystemBroadcastListener`).

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `broadcastId` | `String` | required | Channel id — matched against `OnSystemBroadcast(broadcastId)` on the receiving end. |
| `data` | `BroadcastData` — `incomingBroadcastData()` or `inlineBroadcastData(value)` | required | Payload: `incomingBroadcastData()` publishes `incomingData`; `inlineBroadcastData(value)` publishes a literal. |

**DSL example:**
```kotlin
BroadcastToSystem(
    trigger = EventTriggers.onSuccess(),
    broadcastId = "cart_updated",
    data = incomingBroadcastData()
)
```

**Triggers fired:** `OnSuccess` (published, no data forwarded), `OnFailure` (only in the `incomingBroadcastData()` case, when `incomingData` is `null` — nothing to publish).

**Notes:** app-wide, not screen-scoped. Only a mounted `SystemBroadcastListener` tile and the events declared on a screen itself receive `OnSystemBroadcast` (an ordinary tile or button never does). The channel has no replay: a listener mounted after the broadcast never sees it, and with no listener the event still ends in `OnSuccess`. `broadcastId` is compared case-sensitively.

### `CheckIfHasInternetConnection`

Asks the client's network layer whether the device currently has an internet connection, and branches on the answer. Runs on the IO dispatcher.

**Parameters:** none beyond the base fields.

**DSL example:**
```kotlin
CheckIfHasInternetConnection(trigger = EventTriggers.onDisplay())
```

**Triggers fired:** `OnStart` (before the check), `OnSuccess` (connected, no data), `OnFailure` (not connected, no data).

**Notes:** `incomingData` not consumed. It asks `GET {baseUrl}/version` of the Mosaic server with a 5 s limit: success status is connected, any exception (server down, offline, timeout) is not connected. It does not test the internet in general.

### `DropCaches`

Clears the client's local caches, selectively.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `dropScreensCache` | `Boolean` | required | Clears cached screen payloads. |
| `dropInitialGraphCache` | `Boolean` | required | Clears the cached initial navigation graph. |
| `dropVersionCache` | `Boolean` | required | Clears the cached version marker used to decide whether cached content is still valid. |

**DSL example:**
```kotlin
DropCaches(
    trigger = EventTriggers.onClick(),
    dropScreensCache = true,
    dropInitialGraphCache = false,
    dropVersionCache = false
)
```

**Triggers fired:** `OnSuccess` (dropped, no data forwarded), `OnFailure` (dropping failed — `Throwable` as incoming data, logged).

**Notes:** all 3 flags are required, no defaults — forces the author to decide each one explicitly rather than silently clearing everything. The screens flag is visible at once (a later fetch that fails for a non-HTTP reason has no stored copy to fall back on). The graph and version flags act at the next start: without a stored version the client treats its copies as outdated and refetches; without the stored graph a start without the server has nothing to show. All three false clears nothing and still ends in `OnSuccess`.

### `OpenExternalLink`

Hands `url` to the platform so it opens outside the app — the system browser, or whichever app claims the scheme.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `url` | `String` | required | URL or URI scheme to open. |

**DSL example:**
```kotlin
OpenExternalLink(trigger = EventTriggers.onClick(), url = "https://example.com/terms")
```

**Triggers fired:** `OnSuccess` (platform accepted the request, no data forwarded), `OnFailure` (opening threw, e.g. nothing handles the URL — `Throwable` as incoming data, logged).

**Notes:** `incomingData` not consumed. Accepting the request isn't proof the URL actually opened something meaningful — a scheme with no registered handler can still fail silently depending on the platform. In the browser client the event calls `window.open(url, "_blank")`, which never throws, so even an unreachable host ends in `OnSuccess` (the new tab shows the browser's own error).

## Theme

### `SetTheme`

Overrides the app's Material color schemes at runtime — every Material 3 color role, from `primary` through the surface-container and fixed-accent families.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `colorsScheme` | `ColorsScheme` — `colorsScheme(light, dark)` | required | A full light **and** full dark `ColorScheme`, each built via `colorScheme(...)` (48 hex-string parameters, one per Material 3 role — no partial overrides, every role must be specified). |

**DSL example:**
```kotlin
SetTheme(
    trigger = EventTriggers.onSuccess(),
    colorsScheme = colorsScheme(
        lightColorScheme = colorScheme(primary = "#6750A4", onPrimary = "#FFFFFF", primaryContainer = "#EADDFF", ...),
        darkColorScheme = colorScheme(primary = "#D0BCFF", onPrimary = "#381E72", primaryContainer = "#4F378B", ...)
    )
)
```

**Triggers fired:** `OnSuccess` — always, after both schemes are applied. No `OnFailure` exists.

**Notes:** `incomingData` not consumed. Both light and dark are always applied together in one call — there's no way to override just one; the app keeps following the system's light/dark setting, only the values each mode resolves to change. There's no partial/incremental theming — every one of the 48 roles must be supplied on every call. Each role is a hex string (`#` optional; 6 digits opaque, 8 digits `AARRGGBB`); any other text, including hex of another length such as `#FFF`, becomes an unspecified color with no error and `OnSuccess` still fires. Applying a second pair replaces the first completely. The theme is held in memory: it survives navigation and is gone on reload or restart.

### `ResetTheme`

Drops any color scheme previously installed by `SetTheme`, putting the app back on the color scheme it was built with.

**Parameters:** none beyond the base fields.

**DSL example:**
```kotlin
ResetTheme(trigger = EventTriggers.onClick())
```

**Triggers fired:** `OnSuccess` — always, after the reset. No `OnFailure` exists.

**Notes:** `incomingData` not consumed. Only the colors are reset: a color mode set by `SetColorMode` stays (chain `SetColorMode(colorModeSystemDefault())` onto `OnSuccess` to reset both). With no earlier `SetTheme` it changes nothing and still fires `OnSuccess`. It restores the colors the client app was built with, which the server does not know.

### `SetColorMode`

Sets the app's color mode — light, dark, or following the system setting — overriding whatever was set before. Unlike `SetTheme`, which swaps the Material color roles themselves, this only decides which of the already-installed light/dark schemes is active.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `colorMode` | `SetColorModeEventSchema.ColorMode` — `colorModeLight()` / `colorModeDark()` / `colorModeSystemDefault()` | `colorModeSystemDefault()` | Which color mode to apply. |

**DSL example:**
```kotlin
SetColorMode(trigger = EventTriggers.onClick(), colorMode = colorModeDark())
```

**Triggers fired:** `OnSuccess` — always, after the color mode is applied. No `OnFailure` exists.

**Notes:** `incomingData` not consumed. The mode is global and held in memory (back to `SystemDefault` on reload or restart). `Light`/`Dark` ignore the system; `SystemDefault` follows it live. Only the active half of the `SetTheme` pair changes: the colors are not touched.

## Tile management

### `AddTiles`

Appends `tiles` as children of the grouping tile identified by `groupingTileId`, without rebuilding the rest of the screen.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `groupingTileId` | `String` | required | Target container tile. It has to be a container, a tile with a single list of children: `Row`, `Column`, `Box`, `FlowRow`, `FlexBox`, `Grid`, the lazy columns, rows and grids, the pagers and carousels, `Card`, `Surface`, `Shimmer`, `SelectionContainer`, `PullToRefresh`, `AnimatedTransform`, `AnimatedVisibility`, `AdaptiveVisibility`, `SystemBroadcastListener`, `Menu` and `Tooltip` (their anchor), `FlexibleBottomAppBar` and the screen. A tile that takes tiles in slots is not a target: `Popup`, `AnimatedContent`, `LazyTiles`, the other app bars, the navigation drawers and rails, the search bars, the list items, and the badge or avatar of an icon, button, chip or drawer item. Put a container in the slot and use its id. |
| `tiles` | `List<TileSchema>` | required | Tiles to insert. |
| `position` | `InsertionPosition` — `insertAtStart()`, `insertAtEnd()`, `insertBeforeTile(id)`, `insertAfterTile(id)`, `insertAtIndex(i)` | `insertAtEnd()` | Where to insert. A reference id that is not a child, or an index past the end, inserts at the end; a negative index inserts at the start. |

**DSL example:**
```kotlin
AddTiles(
    trigger = EventTriggers.onSuccess(),
    groupingTileId = "results",
    position = insertAtEnd(),
    tiles = { items.forEach { Card(id = it.id) { SimpleText(text = it.title) } } }
)
```

**Triggers fired:** `OnSuccess` (added, no data forwarded), `OnFailure` (no grouping tile carries `groupingTileId` — `Throwable` as incoming data, logged). A tile with no children list (text, button) is not a failure: nothing is inserted and `OnSuccess` still fires.

**Notes:** `incomingData` not consumed. `tiles` is a DSL block, but it's evaluated exactly once, when the screen is built server-side — any `id`/`randomId()` calls inside it resolve to fixed values baked into the served schema. If this same `AddTiles` fires more than once (e.g. a repeatable trigger like `onScrollThresholdReached` firing again after the list grows), it re-inserts the *same* ids, which crashes list renderers that key by id (`LazyColumn`/`LazyRow`). For pagination that needs to fire repeatedly, fetch each page over the network instead (fresh ids generated per response) rather than relying on a single static `AddTiles`, or disable further firing after one page (e.g. patch the source tile's `scrollThreshold` to `null` via `UpdateTiles` once the list is exhausted).

### `CheckIfTileContainsChildren`

Tests whether the grouping tile identified by `groupingTileId` currently has every id listed in `childrenIds` among its direct children.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `groupingTileId` | `String` | required | Container tile to inspect. |
| `childrenIds` | `List<String>` | required | Ids expected to be present. |

**DSL example:**
```kotlin
CheckIfTileContainsChildren(
    trigger = EventTriggers.onDisplay(),
    groupingTileId = "cart_items",
    childrenIds = listOf("item_1", "item_2")
)
```

**Triggers fired:** `OnSuccess` (every listed id is a direct child, no data), `OnFailure` (at least one listed id is not a direct child, no grouping tile carries `groupingTileId`, or the tile has no children list — no data in any case, so the causes are indistinguishable downstream).

**Notes:** `incomingData` not consumed. Only direct children count: the id of a nested tile does not match. Children that are not listed are ignored, so this tests "contains all", not "contains exactly". An empty `childrenIds` succeeds on any container, even an empty one, and fails on a tile with no children list.

### `GetTileChildrenCount`

Reads how many children the grouping tile identified by `groupingTileId` currently holds.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `groupingTileId` | `String` | required | Container tile to inspect. |

**DSL example:**
```kotlin
GetTileChildrenCount(trigger = EventTriggers.onDisplay(), groupingTileId = "cart_items")
```

**Triggers fired:** `OnSuccess` (count as incoming data, an `Int`), `OnFailure` (no grouping tile carries `groupingTileId`, or it can't hold children — no data).

**Notes:** `incomingData` not consumed.

### `ReloadLazyTiles`

Resets the `LazyTiles` tile identified by `lazyTileId` back to its loading state, making it fire its network request again — the way to retry after a failed load.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `lazyTileId` | `String` | required | Target `LazyTiles` tile. |

**DSL example:**
```kotlin
ReloadLazyTiles(trigger = EventTriggers.onClick(), lazyTileId = "recommendations")
```

**Triggers fired:** `OnSuccess` (signal reached the tile, no data forwarded), `OnFailure` (no tile with `lazyTileId` currently mounted — `Throwable` as incoming data).

**Notes:** `incomingData` not consumed. `OnSuccess` here reports the reset signal reaching the tile, **not** the outcome of the reload that follows — that arrives later through the `LazyTiles` tile's own `OnLoadTilesSuccess`/`OnLoadTilesFailure` triggers, not through this event. A tile that exists but is not a `LazyTiles` ignores the signal and `OnSuccess` still fires.

### `RemoveTiles`

Removes the children listed in `tileIds` from the grouping tile identified by `groupingTileId`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `groupingTileId` | `String` | required | Target container tile. It has to be a container, a tile with a single list of children: `Row`, `Column`, `Box`, `FlowRow`, `FlexBox`, `Grid`, the lazy columns, rows and grids, the pagers and carousels, `Card`, `Surface`, `Shimmer`, `SelectionContainer`, `PullToRefresh`, `AnimatedTransform`, `AnimatedVisibility`, `AdaptiveVisibility`, `SystemBroadcastListener`, `Menu` and `Tooltip` (their anchor), `FlexibleBottomAppBar` and the screen. A tile that takes tiles in slots is not a target: `Popup`, `AnimatedContent`, `LazyTiles`, the other app bars, the navigation drawers and rails, the search bars, the list items, and the badge or avatar of an icon, button, chip or drawer item. Put a container in the slot and use its id. |
| `tileIds` | `List<String>` | required | Ids to remove. |

**DSL example:**
```kotlin
RemoveTiles(
    trigger = EventTriggers.onClick(),
    groupingTileId = "cart_items",
    tileIds = listOf("item_2")
)
```

**Triggers fired:** `OnSuccess` (removal completed, no data forwarded), `OnFailure` (no grouping tile carries `groupingTileId` — `Throwable` as incoming data, logged). A tile with that id that has no children list (a text, a button) is not a failure: nothing changes and `OnSuccess` fires.

**Notes:** ids in `tileIds` that aren't among the container's actual children are silently ignored — not a failure. `incomingData` not consumed.

### `ReplaceTiles`

Swaps the whole children list of the grouping tile identified by `groupingTileId` for `tiles`.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `groupingTileId` | `String` | required | Target container tile. It has to be a container, a tile with a single list of children: `Row`, `Column`, `Box`, `FlowRow`, `FlexBox`, `Grid`, the lazy columns, rows and grids, the pagers and carousels, `Card`, `Surface`, `Shimmer`, `SelectionContainer`, `PullToRefresh`, `AnimatedTransform`, `AnimatedVisibility`, `AdaptiveVisibility`, `SystemBroadcastListener`, `Menu` and `Tooltip` (their anchor), `FlexibleBottomAppBar` and the screen. A tile that takes tiles in slots is not a target: `Popup`, `AnimatedContent`, `LazyTiles`, the other app bars, the navigation drawers and rails, the search bars, the list items, and the badge or avatar of an icon, button, chip or drawer item. Put a container in the slot and use its id. |
| `tiles` | `List<TileSchema>` | required | New complete children list. |

**DSL example:**
```kotlin
ReplaceTiles(
    trigger = EventTriggers.onSuccess(),
    groupingTileId = "results",
    tiles = { items.forEach { Card(id = it.id) { SimpleText(text = it.title) } } }
)
```

**Triggers fired:** `OnSuccess` (replaced, no data forwarded), `OnFailure` (no grouping tile carries `groupingTileId` — `Throwable` as incoming data, logged). A tile with that id that has no children list (a text, a button) is not a failure: nothing changes and `OnSuccess` fires.

**Notes:** `incomingData` not consumed.

### `UpdateTiles`

Patches tiles in place — the primary way to change what's on screen without refetching it.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `updates` | block, one entry per `update(tileId, updateData)` | required | Patches to apply. |

`updateData` is one of: `incomingTileUpdateData()` (uses `incomingData` as-is when it's a map), `inlineTileUpdateData(map)` / `inlineTileUpdateData(vararg pairs)` (a literal map), or `mappedIncomingTileUpdateData(patterns)` (one template per field, each resolved against `incomingData` via the `<|path|>` template engine).

**DSL example:**
```kotlin
UpdateTiles(
    trigger = EventTriggers.onSuccess(),
    updates = {
        update(tileId = "progress", updateData = mappedIncomingTileUpdateData("progress" to "<|percent|>"))
    }
)
```

**Triggers fired:** `OnSuccess` (every update applied, no data forwarded), `OnFailure` (at least one update failed — no tile carries that id, a `Mapped` template threw, an `Incoming` update got non-map `incomingData`, or the patch produced a tile that cannot be decoded (wrong value type, the tile keeps its previous state) — fired once at the end, each failure logged).

**Notes:** the merge is per-field — only listed fields change, and `style` is merged (not replaced wholesale) the same way the rest of the tile is. All updates are attempted regardless of earlier failures.

### `WipeTiles`

Removes every child of the grouping tile identified by `groupingTileId`, leaving it empty.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `groupingTileId` | `String` | required | Container tile to empty. It has to be a container, a tile with a single list of children: `Row`, `Column`, `Box`, `FlowRow`, `FlexBox`, `Grid`, the lazy columns, rows and grids, the pagers and carousels, `Card`, `Surface`, `Shimmer`, `SelectionContainer`, `PullToRefresh`, `AnimatedTransform`, `AnimatedVisibility`, `AdaptiveVisibility`, `SystemBroadcastListener`, `Menu` and `Tooltip` (their anchor), `FlexibleBottomAppBar` and the screen. A tile that takes tiles in slots is not a target: `Popup`, `AnimatedContent`, `LazyTiles`, the other app bars, the navigation drawers and rails, the search bars, the list items, and the badge or avatar of an icon, button, chip or drawer item. Put a container in the slot and use its id. |

**DSL example:**
```kotlin
WipeTiles(trigger = EventTriggers.onClick(), groupingTileId = "cart_items")
```

**Triggers fired:** `OnSuccess` (children removed, no data forwarded), `OnFailure` (no grouping tile carries `groupingTileId` — `Throwable` as incoming data, logged). A tile with that id that has no children list (a text, a button) is not a failure: nothing changes and `OnSuccess` fires.

**Notes:** `incomingData` not consumed.

## Time

### `StartCountdownTimer`

Starts a countdown in a coroutine launched from the running event's context, ticking down from `initial` to `step` in `step`-sized decrements, waiting one step between ticks.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `timerData` | `TimerData` — `milliseconds(initial, step)` or `seconds(initial, step)` | required | Countdown range and unit. |

**DSL example:**
```kotlin
StartCountdownTimer(trigger = EventTriggers.onDisplay(), timerData = seconds(initial = 60, step = 1))
```

**Triggers fired:** `OnTimeTick` (once per tick, remaining amount as incoming data), `OnTimeFinish` (once, after the last tick, no data). **Neither success nor failure is reported.**

**Notes:** the event returns immediately after launching the countdown — the chain continues while the timer runs in the background. It stops on its own when the countdown ends; to stop it early, launch it from inside `RunCancellableEvents` and cancel that id with `CancelEvents` (see the `mosaic-client` skill's explicit-mechanisms table for `CancellableEventsHolder`). `incomingData` not consumed. The first tick fires at once with `initial`, the last tick is the smallest value not below `step` (`step` itself when `initial` is a multiple of it; never 0), and `OnTimeFinish` fires one step after it. An `initial` below `step` fires no tick and `OnTimeFinish` at once. `step` must be positive: `milliseconds`/`seconds` reject `0` when the screen is built (a `0` sent by hand makes the client throw when the countdown starts). To show 0 on screen, write it from `OnTimeFinish`. A plain countdown stops with the screen; inside `RunCancellableEvents` it keeps running after the screen is left and still fires `OnTimeFinish` unless the wrapper sets `tieToScreenLifecycle = true`, while a cancelled one fires no `OnTimeFinish`. The waits use the client's `MosaicEventClock` when the host binds one (`mosaic-server-test` binds its virtual clock, moved by `advanceTimeBy`); otherwise they are real time.

### `StartTimeLoop`

Starts an endless loop in a coroutine launched from the running event's context, firing once per period.

**Parameters:**

| Parameter | Type | Default | What it's for |
|---|---|---|---|
| `timeData` | `TimeData` — `milliseconds(delay)` or `seconds(delay)` | required | Loop period and unit. |

**DSL example:**
```kotlin
StartTimeLoop(trigger = EventTriggers.onDisplay(), timeData = seconds(delay = 30))
```

**Triggers fired:** `OnTimeLoop` — once per period, indefinitely, no data. **Neither success nor failure is reported.**

**Notes:** the first fire happens **after** the first delay, not immediately. Runs forever by design — the only way to stop it is the same `RunCancellableEvents`/`CancelEvents` pairing as `StartCountdownTimer`. `incomingData` not consumed. A plain loop stops with the screen; inside `RunCancellableEvents` it keeps running after the screen is left until a `CancelEvents` stops it (or, with `tieToScreenLifecycle = true`, until the screen leaves the back stack); `CancelEvents` with nothing running fires `OnFailure`. The waits use the client's `MosaicEventClock` when the host binds one (`mosaic-server-test` binds its virtual clock, moved by `advanceTimeBy`); otherwise they are real time.
