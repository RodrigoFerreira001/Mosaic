package dev.catbit.mosaic.server.builder.event.builders

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.image.CompressionScheme
import dev.catbit.mosaic.core.data.schemas.event.events.image.GetImageFromGalleryEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.image.ImageResizeOptions
import dev.catbit.mosaic.core.data.schemas.event.events.image.TakePictureEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.networking.DownloadFileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.networking.DownloadFileToDiskEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.networking.DownloadFileToMemoryEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.networking.SendNetworkRequestEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.networking.SetIncomingDataToNetworkParamsHolderBodyEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.networking.SetIncomingDataToNetworkParamsHolderHeadersEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.networking.SetIncomingDataToNetworkParamsHolderQueryParametersEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.networking.SetIncomingDataToNetworkParamsHolderUrlEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.networking.UploadFileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.bottom_sheet.DismissBottomSheetEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog.DismissDialogEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.modal_bottom_sheet.DismissModalBottomSheetEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.navigation_drawer.DismissNavigationDrawerEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.navigation_drawer.DisplayNavigationDrawerEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.snackbar.DismissSnackbarEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.snackbar.DisplaySnackbarEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.screen.ChangeScreenStateEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.screen.ChangeScreenStateEventSchema.State
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.column.ScrollColumnTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.pager.ScrollPagerTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.scroll.row.ScrollRowTileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.time.StartCountdownTimerEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.time.StartCountdownTimerEventSchema.TimerData
import dev.catbit.mosaic.core.data.schemas.event.events.time.StartTimeLoopEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.time.StartTimeLoopEventSchema.TimeData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import dev.catbit.mosaic.server.builder.event.builders.image.GetImageFromGallery
import dev.catbit.mosaic.server.builder.event.builders.image.TakePicture
import dev.catbit.mosaic.server.builder.event.builders.image.byQuality
import dev.catbit.mosaic.server.builder.event.builders.image.byTargetSize
import dev.catbit.mosaic.server.builder.event.builders.image.galleryArrayOfBytes
import dev.catbit.mosaic.server.builder.event.builders.image.galleryBase64
import dev.catbit.mosaic.server.builder.event.builders.image.imageResizeOptions
import dev.catbit.mosaic.server.builder.event.builders.image.pictureArrayOfBytes
import dev.catbit.mosaic.server.builder.event.builders.image.pictureBase64
import dev.catbit.mosaic.server.builder.event.builders.networking.DownloadFile
import dev.catbit.mosaic.server.builder.event.builders.networking.DownloadFileToDisk
import dev.catbit.mosaic.server.builder.event.builders.networking.DownloadFileToMemory
import dev.catbit.mosaic.server.builder.event.builders.networking.SendNetworkRequest
import dev.catbit.mosaic.server.builder.event.builders.networking.SetIncomingDataToNetworkParamsHolderBody
import dev.catbit.mosaic.server.builder.event.builders.networking.SetIncomingDataToNetworkParamsHolderHeaders
import dev.catbit.mosaic.server.builder.event.builders.networking.SetIncomingDataToNetworkParamsHolderQueryParameters
import dev.catbit.mosaic.server.builder.event.builders.networking.SetIncomingDataToNetworkParamsHolderUrl
import dev.catbit.mosaic.server.builder.event.builders.networking.UploadFile
import dev.catbit.mosaic.server.builder.event.builders.networking.httpDelete
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.event.builders.networking.httpHead
import dev.catbit.mosaic.server.builder.event.builders.networking.httpOptions
import dev.catbit.mosaic.server.builder.event.builders.networking.httpPatch
import dev.catbit.mosaic.server.builder.event.builders.networking.httpPost
import dev.catbit.mosaic.server.builder.event.builders.networking.httpPut
import dev.catbit.mosaic.server.builder.event.builders.networking.httpQuery
import dev.catbit.mosaic.server.builder.event.builders.networking.httpTrace
import dev.catbit.mosaic.server.builder.event.builders.networking.timeout
import dev.catbit.mosaic.server.builder.event.builders.overlays.bottom_sheet.DismissBottomSheet
import dev.catbit.mosaic.server.builder.event.builders.overlays.dialog.DismissDialog
import dev.catbit.mosaic.server.builder.event.builders.overlays.modal_bottom_sheet.DismissModalBottomSheet
import dev.catbit.mosaic.server.builder.event.builders.overlays.navigation_drawer.DismissNavigationDrawer
import dev.catbit.mosaic.server.builder.event.builders.overlays.navigation_drawer.DisplayNavigationDrawer
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DismissSnackbar
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.snackbarIndefiniteDuration
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.snackbarLongDuration
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.snackbarShortDuration
import dev.catbit.mosaic.server.builder.event.builders.screen.ChangeScreenState
import dev.catbit.mosaic.server.builder.event.builders.screen.failureState
import dev.catbit.mosaic.server.builder.event.builders.screen.initialState
import dev.catbit.mosaic.server.builder.event.builders.scroll.column.ScrollColumn
import dev.catbit.mosaic.server.builder.event.builders.scroll.column.scrollColumnTo
import dev.catbit.mosaic.server.builder.event.builders.scroll.column.scrollColumnToBottom
import dev.catbit.mosaic.server.builder.event.builders.scroll.column.scrollColumnToTop
import dev.catbit.mosaic.server.builder.event.builders.scroll.pager.ScrollPager
import dev.catbit.mosaic.server.builder.event.builders.scroll.pager.scrollPageToBegin
import dev.catbit.mosaic.server.builder.event.builders.scroll.pager.scrollPageToEnd
import dev.catbit.mosaic.server.builder.event.builders.scroll.pager.scrollPageToNextPage
import dev.catbit.mosaic.server.builder.event.builders.scroll.pager.scrollPageToPreviousPage
import dev.catbit.mosaic.server.builder.event.builders.scroll.row.ScrollRow
import dev.catbit.mosaic.server.builder.event.builders.scroll.row.scrollRowTo
import dev.catbit.mosaic.server.builder.event.builders.scroll.row.scrollRowToEnd
import dev.catbit.mosaic.server.builder.event.builders.scroll.row.scrollRowToStart
import dev.catbit.mosaic.server.builder.event.builders.time.StartCountdownTimer
import dev.catbit.mosaic.server.builder.event.builders.time.StartTimeLoop
import dev.catbit.mosaic.server.builder.event.builders.time.milliseconds
import dev.catbit.mosaic.server.builder.event.builders.time.seconds
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MediaAndScreenEventBuildersTest {

    private fun build(block: EventSchemaBuilderScope.() -> Unit) = EventSchemaBuilderScope().apply(block).build()

    private val child = TriggerEventEventSchema(id = "next", trigger = EventTriggers.onSuccess(), events = persistentListOf(), eventId = "save")

    private val children: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "next", trigger = EventTriggers.onSuccess(), eventId = "save")
    }

    private val timeouts = TimeoutsSchema(requestTimeoutMillis = 1, connectTimeoutMillis = 2, socketTimeoutMillis = 3)

    @Test
    fun theNetworkingEventsCarryEveryParameter() = testCase {
        val result = whenever {
            build {
                    DownloadFile(
                        id = "download", trigger = EventTriggers.onClick(), events = children, url = "https://a.test/f", method = httpPost(),
                        body = mapOf("q" to 1), headers = mapOf("A" to "1"), targetFileName = "f.pdf", mimeType = "application/pdf", timeouts = timeouts
                    )
                    DownloadFileToDisk(
                        id = "disk", trigger = EventTriggers.onClick(), events = children, url = "https://a.test/d", method = httpPut(),
                        body = "raw", headers = mapOf("B" to "2"), targetFileName = "d.zip", timeouts = timeouts
                    )
                    DownloadFileToMemory(
                        id = "memory", trigger = EventTriggers.onClick(), events = children, url = "https://a.test/m", method = httpPatch(),
                        body = listOf(1), headers = mapOf("C" to "3"), timeouts = timeouts
                    )
                    SendNetworkRequest(
                        id = "send", trigger = EventTriggers.onClick(), events = children, url = "https://a.test/s", method = httpDelete(),
                        body = true, headers = mapOf("D" to "4"), timeouts = timeouts
                    )
                    UploadFile(
                        id = "upload", trigger = EventTriggers.onClick(), events = children, url = "https://a.test/u", method = httpPost(),
                        headers = mapOf("E" to "5"), contentType = "image/png", timeouts = timeouts
                    )
                    SetIncomingDataToNetworkParamsHolderBody(id = "body", trigger = EventTriggers.onClick(), events = children)
                    SetIncomingDataToNetworkParamsHolderHeaders(id = "headers", trigger = EventTriggers.onClick(), events = children)
                    SetIncomingDataToNetworkParamsHolderQueryParameters(id = "query", trigger = EventTriggers.onClick(), events = children)
                    SetIncomingDataToNetworkParamsHolderUrl(id = "url", trigger = EventTriggers.onClick(), events = children)
                }
        }

        then {
            assertEquals(listOf<EventSchema>(
                    DownloadFileEventSchema(
                        id = "download", trigger = EventTriggers.onClick(), events = persistentListOf(child), url = "https://a.test/f", method = HttpMethod.POST,
                        body = mapOf("q" to 1), headers = mapOf("A" to "1"), targetFileName = "f.pdf", mimeType = "application/pdf", timeouts = timeouts
                    ),
                    DownloadFileToDiskEventSchema(
                        id = "disk", trigger = EventTriggers.onClick(), events = persistentListOf(child), url = "https://a.test/d", method = HttpMethod.PUT,
                        body = "raw", headers = mapOf("B" to "2"), targetFileName = "d.zip", timeouts = timeouts
                    ),
                    DownloadFileToMemoryEventSchema(
                        id = "memory", trigger = EventTriggers.onClick(), events = persistentListOf(child), url = "https://a.test/m", method = HttpMethod.PATCH,
                        body = listOf(1), headers = mapOf("C" to "3"), timeouts = timeouts
                    ),
                    SendNetworkRequestEventSchema(
                        id = "send", trigger = EventTriggers.onClick(), events = persistentListOf(child), url = "https://a.test/s", method = HttpMethod.DELETE,
                        body = true, headers = mapOf("D" to "4"), timeouts = timeouts
                    ),
                    UploadFileEventSchema(
                        id = "upload", trigger = EventTriggers.onClick(), events = persistentListOf(child), url = "https://a.test/u", method = HttpMethod.POST,
                        headers = mapOf("E" to "5"), contentType = "image/png", timeouts = timeouts
                    ),
                    SetIncomingDataToNetworkParamsHolderBodyEventSchema(id = "body", trigger = EventTriggers.onClick(), events = persistentListOf(child)),
                    SetIncomingDataToNetworkParamsHolderHeadersEventSchema(id = "headers", trigger = EventTriggers.onClick(), events = persistentListOf(child)),
                    SetIncomingDataToNetworkParamsHolderQueryParametersEventSchema(id = "query", trigger = EventTriggers.onClick(), events = persistentListOf(child)),
                    SetIncomingDataToNetworkParamsHolderUrlEventSchema(id = "url", trigger = EventTriggers.onClick(), events = persistentListOf(child))
                ), result)
        }
    }

    @Test
    fun theNetworkingEventsSendNothingOptionalByDefaultAndUploadsUsePut() = testCase {
        val events = whenever {
            build {
                DownloadFile(trigger = EventTriggers.onClick(), method = httpGet(), targetFileName = "f")
                DownloadFileToDisk(trigger = EventTriggers.onClick(), method = httpGet(), targetFileName = "d")
                DownloadFileToMemory(trigger = EventTriggers.onClick(), method = httpGet())
                SendNetworkRequest(trigger = EventTriggers.onClick(), method = httpGet())
                UploadFile(trigger = EventTriggers.onClick())
            }
        }

        then {
            assertEquals(
                listOf<EventSchema>(
                    DownloadFileEventSchema(id = events[0].id, trigger = EventTriggers.onClick(), events = persistentListOf(), url = null, method = HttpMethod.GET, body = null, headers = null, targetFileName = "f", mimeType = null, timeouts = null),
                    DownloadFileToDiskEventSchema(id = events[1].id, trigger = EventTriggers.onClick(), events = persistentListOf(), url = null, method = HttpMethod.GET, body = null, headers = null, targetFileName = "d", timeouts = null),
                    DownloadFileToMemoryEventSchema(id = events[2].id, trigger = EventTriggers.onClick(), events = persistentListOf(), url = null, method = HttpMethod.GET, body = null, headers = null, timeouts = null),
                    SendNetworkRequestEventSchema(id = events[3].id, trigger = EventTriggers.onClick(), events = persistentListOf(), url = null, method = HttpMethod.GET, body = null, headers = null, timeouts = null),
                    UploadFileEventSchema(id = events[4].id, trigger = EventTriggers.onClick(), events = persistentListOf(), url = null, method = HttpMethod.PUT, headers = null, contentType = null, timeouts = null)
                ),
                events
            )
        }
    }

    @Test
    fun everyHttpMethodAndTimeoutHelperBuildsItsValue() = testCase {
        val results = whenever {
            listOf(
                listOf(httpGet(), httpPost(), httpPut(), httpDelete(), httpPatch(), httpHead(), httpOptions(), httpTrace(), httpQuery()),
                timeout(requestTimeoutMillis = 1, connectTimeoutMillis = 2, socketTimeoutMillis = 3),
                timeout()
            )
        }

        then {
            assertEquals(
                listOf(
                    listOf(HttpMethod.GET, HttpMethod.POST, HttpMethod.PUT, HttpMethod.DELETE, HttpMethod.PATCH, HttpMethod.HEAD, HttpMethod.OPTIONS, HttpMethod.TRACE, HttpMethod.QUERY),
                    TimeoutsSchema(requestTimeoutMillis = 1, connectTimeoutMillis = 2, socketTimeoutMillis = 3),
                    TimeoutsSchema(requestTimeoutMillis = null, connectTimeoutMillis = null, socketTimeoutMillis = null)
                ),
                results
            )
        }
    }

    @Test
    fun theImageEventsCarryEveryParameterAndReadBytesWithoutProcessingByDefault() = testCase {
        val resize = given { ImageResizeOptions(maxLongEdgePx = 800, downscaleOnly = false, maintainAspectRatio = false) }

        val events = whenever {
            build {
                GetImageFromGallery(id = "gallery", trigger = EventTriggers.onClick(), compression = byQuality(0.5f), resize = resize, outputType = galleryBase64(), events = children)
                TakePicture(id = "camera", trigger = EventTriggers.onClick(), compression = byTargetSize(200), resize = resize, outputType = pictureBase64(), events = children)
                GetImageFromGallery(id = "plainGallery", trigger = EventTriggers.onClick())
                TakePicture(id = "plainCamera", trigger = EventTriggers.onClick())
            }
        }

        then {
            assertEquals(
                listOf<EventSchema>(
                    GetImageFromGalleryEventSchema(id = "gallery", trigger = EventTriggers.onClick(), events = persistentListOf(child), compression = CompressionScheme.ByQuality(0.5f), resize = resize, outputType = GetImageFromGalleryEventSchema.OutputType.Base64),
                    TakePictureEventSchema(id = "camera", trigger = EventTriggers.onClick(), events = persistentListOf(child), compression = CompressionScheme.ByTargetSize(200), resize = resize, outputType = TakePictureEventSchema.OutputType.Base64),
                    GetImageFromGalleryEventSchema(id = "plainGallery", trigger = EventTriggers.onClick(), events = persistentListOf(), compression = null, resize = null, outputType = GetImageFromGalleryEventSchema.OutputType.ArrayOfBytes),
                    TakePictureEventSchema(id = "plainCamera", trigger = EventTriggers.onClick(), events = persistentListOf(), compression = null, resize = null, outputType = TakePictureEventSchema.OutputType.ArrayOfBytes)
                ),
                events
            )
            assertEquals(GetImageFromGalleryEventSchema.OutputType.ArrayOfBytes, galleryArrayOfBytes())
            assertEquals(TakePictureEventSchema.OutputType.ArrayOfBytes, pictureArrayOfBytes())
        }
    }

    @Test
    fun imageResizeOptionsDownscalesTo2560KeepingTheAspectRatioByDefault() = testCase {
        val results = whenever {
            listOf(
                imageResizeOptions(),
                imageResizeOptions(maxLongEdgePx = null, downscaleOnly = false),
                imageResizeOptions(maxLongEdgePx = 640, maintainAspectRatio = false)
            )
        }

        then {
            assertEquals(
                listOf(
                    ImageResizeOptions(maxLongEdgePx = 2560, downscaleOnly = true, maintainAspectRatio = true),
                    ImageResizeOptions(maxLongEdgePx = null, downscaleOnly = false, maintainAspectRatio = true),
                    ImageResizeOptions(maxLongEdgePx = 640, downscaleOnly = true, maintainAspectRatio = false)
                ),
                results
            )
        }
    }

    @Test
    fun theTimeEventsCarryTheirTiming() = testCase {
        val result = whenever {
            build {
                    StartCountdownTimer(id = "countdown", trigger = EventTriggers.onClick(), events = children, timerData = seconds(initial = 10, step = 2))
                    StartCountdownTimer(id = "fast", trigger = EventTriggers.onClick(), timerData = milliseconds(initial = 900, step = 300))
                    StartTimeLoop(id = "loop", trigger = EventTriggers.onClick(), events = children, timeData = seconds(delay = 4))
                    StartTimeLoop(id = "tick", trigger = EventTriggers.onClick(), timeData = milliseconds(delay = 250))
                }
        }

        then {
            assertEquals(listOf<EventSchema>(
                    StartCountdownTimerEventSchema(id = "countdown", trigger = EventTriggers.onClick(), events = persistentListOf(child), timerData = TimerData.Seconds(initial = 10, step = 2)),
                    StartCountdownTimerEventSchema(id = "fast", trigger = EventTriggers.onClick(), events = persistentListOf(), timerData = TimerData.Milliseconds(initial = 900, step = 300)),
                    StartTimeLoopEventSchema(id = "loop", trigger = EventTriggers.onClick(), events = persistentListOf(child), timeData = TimeData.Seconds(delay = 4)),
                    StartTimeLoopEventSchema(id = "tick", trigger = EventTriggers.onClick(), events = persistentListOf(), timeData = TimeData.Milliseconds(delay = 250))
                ), result)
        }
    }

    @Test
    fun aTimingThatIsNotPositiveOrAStepNotBelowTheStartIsRejected() = testCase {
        forEachCase(listOf(
            { seconds(initial = 0, step = 1) } to "initial must be a positive value, was 0",
            { seconds(initial = 5, step = -1) } to "step must be a positive value, was -1",
            { seconds(initial = 5, step = 5) } to "step (5) must be less than initial (5)",
            { milliseconds(initial = -1, step = 1) } to "initial must be a positive value, was -1",
            { milliseconds(initial = 500, step = 0) } to "step must be a positive value, was 0",
            { milliseconds(initial = 500, step = 600) } to "step (600) must be less than initial (500)",
            { seconds(delay = 0) } to "delay must be a positive value, was 0",
            { milliseconds(delay = -5) } to "delay must be a positive value, was -5"
        )) { (build, message) ->
            val result = whenever { assertFailsWith<IllegalArgumentException> { build() }.message }

            then { assertEquals(message, result, "the case of: $message") }
        }
    }

    @Test
    fun theScrollEventsCarryEveryParameterAndScrollSmoothlyByDefault() = testCase {
        val events = whenever {
            build {
                ScrollColumn(id = "column", trigger = EventTriggers.onClick(), events = children, tileId = "list", where = scrollColumnTo(3), smoothly = false)
                ScrollRow(id = "row", trigger = EventTriggers.onClick(), events = children, tileId = "carousel", where = scrollRowTo(4), smoothly = false)
                ScrollPager(id = "pager", trigger = EventTriggers.onClick(), events = children, tileId = "pages", where = scrollPageToNextPage(), smoothly = false)
                ScrollColumn(id = "plainColumn", trigger = EventTriggers.onClick(), tileId = "list", where = scrollColumnToTop())
                ScrollRow(id = "plainRow", trigger = EventTriggers.onClick(), tileId = "carousel", where = scrollRowToStart())
                ScrollPager(id = "plainPager", trigger = EventTriggers.onClick(), tileId = "pages", where = scrollPageToBegin())
            }
        }

        then {
            assertEquals(
                listOf<EventSchema>(
                    ScrollColumnTileEventSchema(id = "column", trigger = EventTriggers.onClick(), events = persistentListOf(child), tileId = "list", where = ScrollColumnTileEventSchema.Where.To(3), smoothly = false),
                    ScrollRowTileEventSchema(id = "row", trigger = EventTriggers.onClick(), events = persistentListOf(child), tileId = "carousel", where = ScrollRowTileEventSchema.Where.To(4), smoothly = false),
                    ScrollPagerTileEventSchema(id = "pager", trigger = EventTriggers.onClick(), events = persistentListOf(child), tileId = "pages", where = ScrollPagerTileEventSchema.Where.NextPage, smoothly = false),
                    ScrollColumnTileEventSchema(id = "plainColumn", trigger = EventTriggers.onClick(), events = persistentListOf(), tileId = "list", where = ScrollColumnTileEventSchema.Where.Top, smoothly = true),
                    ScrollRowTileEventSchema(id = "plainRow", trigger = EventTriggers.onClick(), events = persistentListOf(), tileId = "carousel", where = ScrollRowTileEventSchema.Where.Start, smoothly = true),
                    ScrollPagerTileEventSchema(id = "plainPager", trigger = EventTriggers.onClick(), events = persistentListOf(), tileId = "pages", where = ScrollPagerTileEventSchema.Where.Begin, smoothly = true)
                ),
                events
            )
        }
    }

    @Test
    fun everyScrollTargetHelperBuildsItsTarget() = testCase {
        val results = whenever {
            listOf(
                listOf(scrollColumnToTop(), scrollColumnTo(1), scrollColumnToBottom()),
                listOf(scrollRowToStart(), scrollRowTo(2), scrollRowToEnd()),
                listOf(scrollPageToBegin(), scrollPageToPreviousPage(), scrollPageToNextPage(), scrollPageToEnd())
            )
        }

        then {
            assertEquals(
                listOf(
                    listOf(ScrollColumnTileEventSchema.Where.Top, ScrollColumnTileEventSchema.Where.To(1), ScrollColumnTileEventSchema.Where.Bottom),
                    listOf(ScrollRowTileEventSchema.Where.Start, ScrollRowTileEventSchema.Where.To(2), ScrollRowTileEventSchema.Where.End),
                    listOf(ScrollPagerTileEventSchema.Where.Begin, ScrollPagerTileEventSchema.Where.PreviousPage, ScrollPagerTileEventSchema.Where.NextPage, ScrollPagerTileEventSchema.Where.End)
                ),
                results
            )
        }
    }

    @Test
    fun theOverlayDismissAndDrawerEventsCarryEveryParameter() = testCase {
        val result = whenever {
            build {
                    DismissBottomSheet(id = "sheet", trigger = EventTriggers.onClick(), events = children, bottomSheetId = "filters")
                    DismissDialog(id = "dialog", trigger = EventTriggers.onClick(), events = children, dialogId = "confirm")
                    DismissModalBottomSheet(id = "modal", trigger = EventTriggers.onClick(), events = children, modalBottomSheetId = "share")
                    DismissNavigationDrawer(id = "close", trigger = EventTriggers.onClick(), events = children)
                    DisplayNavigationDrawer(id = "open", trigger = EventTriggers.onClick(), events = children)
                    DismissSnackbar(id = "snack", trigger = EventTriggers.onClick(), events = children)
                }
        }

        then {
            assertEquals(listOf<EventSchema>(
                    DismissBottomSheetEventSchema(id = "sheet", trigger = EventTriggers.onClick(), events = persistentListOf(child), bottomSheetId = "filters"),
                    DismissDialogEventSchema(id = "dialog", trigger = EventTriggers.onClick(), events = persistentListOf(child), dialogId = "confirm"),
                    DismissModalBottomSheetEventSchema(id = "modal", trigger = EventTriggers.onClick(), events = persistentListOf(child), modalBottomSheetId = "share"),
                    DismissNavigationDrawerEventSchema(id = "close", trigger = EventTriggers.onClick(), events = persistentListOf(child)),
                    DisplayNavigationDrawerEventSchema(id = "open", trigger = EventTriggers.onClick(), events = persistentListOf(child)),
                    DismissSnackbarEventSchema(id = "snack", trigger = EventTriggers.onClick(), events = persistentListOf(child))
                ), result)
        }
    }

    @Test
    fun everySnackbarDurationAndScreenStateHelperBuildsItsValue() = testCase {
        val values = whenever { listOf(snackbarShortDuration(), snackbarLongDuration(), snackbarIndefiniteDuration(), initialState(), failureState()) }

        then {
            assertEquals(
                listOf<Any>(
                    DisplaySnackbarEventSchema.SnackbarDuration.Short, DisplaySnackbarEventSchema.SnackbarDuration.Long,
                    DisplaySnackbarEventSchema.SnackbarDuration.Indefinite, State.Initial, State.Failure
                ),
                values
            )
        }
    }

    @Test
    fun changeScreenStateCarriesItsState() = testCase {
        val event = whenever { build { ChangeScreenState(trigger = EventTriggers.onClick(), state = failureState()) }.single() }

        then { assertEquals(State.Failure, assertIs<ChangeScreenStateEventSchema>(event).state) }
    }

    @Test
    fun withOnlyTheRequiredParametersEachEventGetsARandomIdAndNoChildren() = testCase {
        val events = whenever {
            build {
                DownloadFile(trigger = EventTriggers.onClick(), method = httpGet(), targetFileName = "f")
                DownloadFileToDisk(trigger = EventTriggers.onClick(), method = httpGet(), targetFileName = "d")
                DownloadFileToMemory(trigger = EventTriggers.onClick(), method = httpGet())
                SendNetworkRequest(trigger = EventTriggers.onClick(), method = httpGet())
                UploadFile(trigger = EventTriggers.onClick())
                SetIncomingDataToNetworkParamsHolderBody(trigger = EventTriggers.onClick())
                SetIncomingDataToNetworkParamsHolderHeaders(trigger = EventTriggers.onClick())
                SetIncomingDataToNetworkParamsHolderQueryParameters(trigger = EventTriggers.onClick())
                SetIncomingDataToNetworkParamsHolderUrl(trigger = EventTriggers.onClick())
                GetImageFromGallery(trigger = EventTriggers.onClick())
                TakePicture(trigger = EventTriggers.onClick())
                StartCountdownTimer(trigger = EventTriggers.onClick(), timerData = seconds(initial = 3, step = 1))
                StartTimeLoop(trigger = EventTriggers.onClick(), timeData = seconds(delay = 1))
                ScrollColumn(trigger = EventTriggers.onClick(), tileId = "a", where = scrollColumnToBottom())
                ScrollRow(trigger = EventTriggers.onClick(), tileId = "a", where = scrollRowToEnd())
                ScrollPager(trigger = EventTriggers.onClick(), tileId = "a", where = scrollPageToEnd())
                DismissBottomSheet(trigger = EventTriggers.onClick(), bottomSheetId = "a")
                DismissDialog(trigger = EventTriggers.onClick(), dialogId = "a")
                DismissModalBottomSheet(trigger = EventTriggers.onClick(), modalBottomSheetId = "a")
                DismissNavigationDrawer(trigger = EventTriggers.onClick())
                DisplayNavigationDrawer(trigger = EventTriggers.onClick())
                DismissSnackbar(trigger = EventTriggers.onClick())
                DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Saved")
                ChangeScreenState(trigger = EventTriggers.onClick(), state = initialState())
            }
        }

        then {
            assertTrue(events.all { it.id.isNotBlank() && it.events == emptyList<EventSchema>() }, events.toString())
            assertEquals(events.size, events.map { it.id }.toSet().size)
            val snackbar = events.filterIsInstance<DisplaySnackbarEventSchema>().single()
            assertEquals(DisplaySnackbarEventSchema.SnackbarDuration.Short, snackbar.duration)
            assertNull(snackbar.actionLabel)
            assertNull(snackbar.appearance)
        }
    }
}
