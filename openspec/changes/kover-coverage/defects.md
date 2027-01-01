# Defects found by the tests

Every defect below is fixed, and the class on the right covers it. The reasons, and the documentation corrected on the way, are in `design.md`.

## Engine, network and storage

| Defect | Test |
|---|---|
| Leaving a screen with two cancellable jobs threw on iOS and leaked the second job | `CancellableEventsHolderTest` |
| A cancelled event logged an error, and the events after it still ran | `UtilityExtensionsTest` |
| Cancelling a file picker, a camera, a gallery or a download fired a failure | `OpenFilePickerEventTest`, `TakePictureEventTest`, `GetImageFromGalleryEventTest`, `DownloadFileToMemoryEventTest` |
| A valid answer that could not be decoded stopped the app's start, instead of using the cached copy | `MosaicNetworkTest` |
| `ttl` worked backwards: an expired screen was served for ever | `MosaicRepositoryTest` |
| Removing a tile from a missing group blamed the tile | `TilesManagerTest` |
| A hex color of a wrong length became a random color | `SetThemeEventTest` |
| A second overlay with the same id took the `OnDisplay` of the first | `DisplayDialogEventTest` |
| The transitions declared on a screen were never applied | `ScreenTransitionTest` |
| An error thrown by a tile's own state code was lost without a log | `MosaicScreenStateHolderTest` |
| `updateAs` threw on a null value on the web | `MutableStateFlowExtensionsTest` |
| Image compression failed on Desktop, did nothing on iOS and ignored some options (library replaced) | `ImageCompressionTest` |
| The SQLite worker was never stopped on the web, and its first database never closed | `SqliteWasmWorkerTest` |

## Tiles

| Defect | Test |
|---|---|
| Bars, rails, `Tabs`, `Surface`, `ButtonGroup`, segmented rows, list items and search bars fired their events before keeping the new value | `TabsTileTest`, `NavigationBarTileTest`, `SurfaceTileTest`, `ButtonGroupTileTest`, `ListItemTileTest`, `SearchBarTileTest` |
| `ButtonGroup` threw when its items did not fit | `ButtonGroupTileTest` |
| A selected segment without a label was blank | `SingleChoiceSegmentedButtonRowTileTest` |
| The leading icon of `SplitButton` covered the label | `SplitButtonTileTest` |
| `FloatingActionButtonMenu` ignored the color of its icons | `FloatingActionButtonMenuTileTest` |
| A base64 that is not an image took the screen down, and a late error drawable stayed blank | `AsyncImageTileTest` |
| A time such as `25:70` crashed `TimeInput` and `TimePicker` | `TimeInputTileTest`, `TimePickerTileTest` |
| A `yearRange` that ends before it starts crashed the date pickers | `DatePickerTileTest`, `DateRangePickerTileTest` |
| `TimeInput` and `DateRangePicker` missed a return to the first value, and took a server update for a choice of the user | `TimeInputTileTest`, `DateRangePickerTileTest` |
| `DateRangePicker` ignored a new `yearRange` or `displayMode` | `DateRangePickerTileTest` |
| `TimeInput` took the focus when shown, which scrolled the page and opened the keyboard | `TimeInputTileTest` |
| A second quick tap outside opened a closing `Menu` or `Popup` again | `MenuTileTest`, `PopupDismissalTest` |
| `ExpandedFullScreenSearchBar` lost letters typed in a hurry | `ExpandedFullScreenSearchBarTileTest` |
| `SearchBar.contentColor` painted only the suggestions | `SearchBarTileTest` |
| The actions of `TopAppBar` and `BottomAppBar` ignored weight and alignment | `TopAppBarTileTest`, `BottomAppBarTileTest` |
| `ShortNavigationBar` ignored the width of its style | `ShortNavigationBarTileTest` |
| A drawer did not open again from its own `OnDrawerClose` | `ModalNavigationDrawerTileTest` |
| `OnScrolled` repeated a direction, and took tiles added above for a scroll | `LazyColumnTileTest` |
| `Column` and `Row` obeyed scroll commands when not scrollable | `ColumnTileTest`, `RowTileTest` |
| A `Grid` child kept only one of its two spans | `GridTileTest` |
| A lazy grid in reverse layout with few items left its end | `LazyVerticalGridTileTest` |
| `Surface`, `ListItem` and `SegmentedListItem` did not expose `checked` | `SurfaceTileTest`, `ListItemTileTest`, `SegmentedListItemTileTest` |
| Several smooth "next page" commands advanced one page | `PagerTileTest`, `CarouselTileTest` |
| `LazyTiles` lost the tiles the server had already sent | `LazyTilesTileTest`, `DeclaredTilesTest` |
| `LazyTiles` fired `OnLoadTilesStart` from another thread, so it could arrive after the result of the load | `LazyTilesTriggerThreadTest` |
| The color of the snackbar's action did nothing | `ScreenOverlayLooksTest` |
| A dialog filled the width instead of following its content | `NarrowDialogJvmTest` |

## Platforms

| Platform | Defect | Test |
|---|---|---|
| Android | Mirrored photos came out wrong, an unreadable photo was told as cancelled, and a cancelled event left its launcher registered | `AndroidCameraManagerTest` |
| iOS | Asking for a location already decided crashed the app | Sample app on the simulator, not automated |
| iOS | `OpenExternalLink` told success without opening, and a missing or refused camera was told as cancelled | Sample app on the simulator, not automated |
| Desktop | Closing the camera window never ended the event, and no camera was told as cancelled | `JvmCameraManagerTest` |
| Web | Cancelling left the camera on | `WasmJsCameraManagerTest` |
| Web | A blocked tab was told as opened | `OpenExternalLinkWasmJsTest` |
| Web | A failed download lost the body of the answer | `DownloadPlatformFileWasmJsTest` |
| Web | The time zone was `SYSTEM` | `PlatformWasmJsTest` |
| Web | Erasing in a text field took the page down (a defect of Compose, guarded here) | `MosaicApplicationWasmJsTest` |
| Desktop, web | The camera's texts were fixed in Portuguese | `JvmCameraManagerTest`, `WasmJsCameraManagerTest` |

## Test library

| Defect | Test |
|---|---|
| `mosaic-server-test` could not find the title of a medium or large top bar by its id | `CollapsingBarTitleTest` |
