# Roadmap

Open work only: what is done is in the git history and in `openspec/changes/archive/`. Decisions already taken are in `docs/decisions.md`.

## Now

- **`kover-coverage`**: the framework tested on the four platforms, with coverage gates and a CI workflow. Progress in `openspec/changes/kover-coverage/tasks.md`.

## Next

- **`observability-logger`**: `MosaicLogger` accepts a `Throwable` (non-fatal reporting) next to `display`, the 20 event runners that fire an error trigger without logging, the swallowed errors in Room, the repository, payload decoding and HTTP non-2xx, the platform actuals, `runSafely`'s silent default, and a severity policy.
- **Compress traffic between client and server**: screen payloads are sent uncompressed. `mosaic-client/.../extensions/CompressionSchemeExtensions.kt` is a starting point; the open work is negotiating the scheme and wiring it through both sides.
- **Review visibility** of every class and file (public/internal/private).
- **`SecureTextField`**: waiting for the maintainer's decision; it has the same purpose as `TextField` with a password transformation.

## Known defects

- **`TimeInput` on the web:** erasing and retyping the hour sometimes takes the page down with `Failed to execute 'setBaseAndExtent' on 'Selection'`. The stack is Compose 1.13.0 only (`DomInputStrategy.updateState`). The tests type through semantics, so they do not catch it.
- **`ExpandedFullScreenSearchBar` on the web:** selecting all the text of the open bar and erasing it takes the page down with the same error. `DockedSearchBar` and `SearchBar` did not.

## Not verified

- `ExpandIn` alone on Wasm, and the `animate-size` demos at 390x844.
- A fast upward swipe on a half-height sheet on a real iPhone (in the simulator test it settles back).
- `OnAnimationRepeat` and seeking inside `AnimatedVisibility`/`AnimatedContent` transitions have less test coverage than `AnimatedTransform`.
- On iOS, answering the location prompt and taking a photo: the prompt, the decided statuses, a refused camera and an external link were seen in the sample app on the simulator, but nothing taps its screen from a script.
- Exporting a download to the Files app on iOS (`DownloadFileToDisk` to the device).
