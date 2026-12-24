package dev.catbit.mosaic.sample.server.endpoints.screen.screens.mechanisms

import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocAction
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocEntry
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocExample
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.table

private val plainText = CodeViewerTileSchema.Language.DEFAULT

internal fun infraMechanismEntries() = listOf(
    serializerEntry(),
    headersEntry(),
    dataProcessorEntry(),
    resourcesEntry(),
    colorsEntry(),
    paginationEntry(),
    platformsEntry(),
)

private fun serializerEntry() = DocEntry(
    title = "MosaicSerializer",
    text = "Decides which concrete type incoming JSON becomes when many tiles and events share only an interface.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "A polymorphic registry of KClass to serializer for tiles, events and triggers. It is built from the built-in definitions plus whatever the host adds, never by editing the class. The built-in catalog is public through defaultTileSerializers, defaultEventSerializers and defaultEventTriggerSerializers.",
            ),
        ),
        DocPageSection(
            title = "The three catalogs",
            table = table(
                "Property" to 5, "Holds" to 5,
                rows = listOf(
                    listOf("defaultTileSerializers", "Every built-in TileSchema."),
                    listOf("defaultEventSerializers", "Every built-in EventSchema."),
                    listOf("defaultEventTriggerSerializers", "Every built-in trigger."),
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "A schema missing from the registry is not an error. Its type field is silently ignored.",
            ),
        ),
    ),
)

private fun headersEntry() = DocEntry(
    title = "MosaicHeadersPlugin",
    text = "A Ktor client plugin that stamps nine x-mosaic headers on every request the client sends.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "Installed once, on the single HttpClient that MosaicModules.dataModule builds for MosaicNetworkImpl. Every network operation goes through that client: SendNetworkRequest, UploadFile, the three download events, GetScreen, RefreshScreen, the initial graph fetch and the cache version check. So all of them carry the headers, with no per-request opt-out and no DSL flag to suppress it. The values are read live from Platform on each request.",
            ),
        ),
        DocPageSection(
            title = "The nine headers",
            table = table(
                "Header" to 5, "From" to 5,
                rows = listOf(
                    listOf("x-mosaic-platform-name", "Platform.name"),
                    listOf("x-mosaic-device", "Platform.device"),
                    listOf("x-mosaic-os-version", "Platform.osVersion"),
                    listOf("x-mosaic-extra-info", "Platform.extraInfo, flattened to a comma-separated key=value list. It is not JSON."),
                    listOf("x-mosaic-screen-size", "Platform.screenSize. \"unknown\" on a JVM without a display (java.awt.headless=true)."),
                    listOf("x-mosaic-screen-density", "Platform.screenDensity. \"unknown\" on a JVM without a display."),
                    listOf("x-mosaic-locale", "Platform.locale"),
                    listOf("x-mosaic-timezone", "Platform.timezone"),
                    listOf("x-mosaic-dark-mode", "Platform.darkMode"),
                ),
            ),
            paragraphs = listOf(
                "A tenth header, x-mosaic-app-version, carries the version of the host app. It is sent only when the app passes appVersion to MosaicApplication, as in MosaicApplication(applicationId = \"MyApp\", baseUrl = url, appVersion = \"1.4.2\"). A null or blank appVersion omits the header, so a backend must read it as nullable.",
            ),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "A custom event that opens its own HttpClient instead of using MosaicNetwork does not get these headers.",
            ),
        ),
    ),
)

private fun dataProcessorEntry() = DocEntry(
    title = "DataProcessor",
    text = "The extension point behind ProcessData(processWith = id).",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "A named handler that ProcessData dispatches incomingData to. What processing means is defined by each implementation. The runner resolves every bound DataProcessor with getAll and picks the first whose id matches processWith.",
                "The framework registers one, EVENT_RUNNER. It decodes incomingData as one event (a JSON object) or several (a JSON array of objects) and runs each inline, bypassing trigger matching. It is how an event delivered by a push notification or a system broadcast gets executed. Any other JSON shape is accepted silently and does nothing.",
                "A host adds its own with plain Koin multibinding in the additionalKoinModule, with no Definition.",
            ),
            examples = listOf(
                DocExample(
                    title = "Registering a processor",
                    intro = "The binding, on the client.",
                    code = "single { MyProcessor } bind DataProcessor::class",
                ),
            ),
        ),
        DocPageSection(
            title = "What ProcessData fires",
            table = table(
                "Situation" to 5, "Trigger" to 5,
                rows = listOf(
                    listOf("incomingData is null", "onFailure"),
                    listOf("No processor has that id", "onFailure"),
                    listOf("The processor returns a failure", "onFailure, carrying the error"),
                    listOf("The processor returns success", "onSuccess"),
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Two processors with the same id leave only one reachable, decided by Koin and not by the framework.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("ProcessData", ShowroomKind.EVENT, "Dispatches to a processor by id."),
    ),
)

private fun resourcesEntry() = DocEntry(
    title = "DrawableResourcesHolder and CameraManager",
    text = "Two collaborators the host supplies once: the drawables an Image tile can name, and the device camera.",
    sections = listOf(
        DocPageSection(
            title = "What they are",
            paragraphs = listOf(
                "DrawableResourcesHolder resolves the plain name that an Image tile's resourceName references to a drawable the host app bundles. It is a Koin single, built once at startup from MosaicDependencyInjectionConfig.drawableResources. AsyncImage does not need it, because it loads from a URL or bytes.",
                "CameraManager hides the device camera behind one takePicture, bound once per platform target in that target's platform module. TakePicture reaches it with get<CameraManager>(), so it needs no platform code. Compression and resize are applied afterward by the runner, never by an implementation. takePicture returns null when the user cancels and throws when the camera cannot be used, so TakePicture fires onCancelled for the first and onFailure for the second.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("Image", ShowroomKind.TILE, "Names a drawable with resourceName."),
        ShowroomRelation("TakePicture", ShowroomKind.EVENT, "Uses the CameraManager."),
    ),
)

private fun colorsEntry() = DocEntry(
    title = "MosaicColors",
    text = "Holds the current light and dark color schemes and lets them change at runtime.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "A holder with the light and the dark scheme as observable state, created with the default pair. setColorSchemes replaces both and resetColorScheme goes back to the defaults. A white-label app can pull brand colors from the server this way, without recomposing from the root.",
            ),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "It is internal to mosaic-client. SetTheme and ResetTheme are the only way to affect it.",
            ),
        ),
    ),
    related = listOf(
        ShowroomRelation("SetTheme", ShowroomKind.EVENT, "Swaps both schemes."),
        ShowroomRelation("ResetTheme", ShowroomKind.EVENT, "Goes back to the defaults."),
    ),
)

private fun paginationEntry() = DocEntry(
    title = "ThresholdReachedEffect and pagination",
    text = "Infinite scroll has no dedicated event: a request nested in the lazy tile fetches the next page.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "A SendNetworkRequest nested in the lazy tile and fired by OnScrollThresholdReached fetches the next page. Its response swaps the loading placeholder for content and rewrites the request's own url to the page after this one.",
                "ThresholdReachedEffect watches the list. The threshold is reached when the distance between the last visible index and the item count is at most scrollThreshold. It then fires when the item count is larger than the count of the previous firing, plus one when the loading item at the end is considered, and again on each growth while the end stays that close, so short pages chain by themselves. A failed page, which adds no items, does not fire again until the user scrolls away from the end and back.",
            ),
            examples = listOf(
                DocExample(
                    title = "A paginated LazyColumn",
                    intro = "The request rewrites its own url on success.",
                    code = """
                        LazyColumn(
                            id = "PAGINATED_LIST",
                            scrollThreshold = 10,
                            events = {
                                SendNetworkRequest(
                                    id = "PAGINATION_EVENT",
                                    trigger = EventTriggers.onScrollThresholdReached(),
                                    url = "https://.../pagination?page=1",
                                    method = httpGet(),
                                    events = {
                                        AddTiles(trigger = EventTriggers.onStart(), groupingTileId = "PAGINATED_LIST") { }
                                        ProcessData(trigger = EventTriggers.onSuccess(), processWith = "EVENT_RUNNER")
                                    }
                                )
                            }
                        ) { }
                    """.trimIndent(),
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Skip the url rewrite and every scroll refetches the same page. Give the lazy tile a bounded height (fixed, fillVertically, or weightVertically inside a Column): with a wrapped height inside a scrollable parent the end is always in view, and it asks for page after page.",
            ),
        ),
    ),
    action = DocAction("Open the live pagination sample", "paginationSample"),
    related = listOf(
        ShowroomRelation("LazyColumn", ShowroomKind.TILE, "Takes scrollThreshold."),
    ),
)

private fun platformsEntry() = DocEntry(
    title = "Platforms",
    text = "mosaic-client targets Android, iOS, Desktop and WasmJS through expect and actual.",
    sections = listOf(
        DocPageSection(
            title = "What differs",
            table = table(
                "Area" to 3, "Difference" to 7,
                rows = listOf(
                    listOf("Camera, gallery, permissions", "Implemented per platform."),
                    listOf("Downloads to public storage", "Silent on Android, one tap on iOS."),
                    listOf("WasmJS downloads", "Always buffer the whole response in memory."),
                    listOf("Local persistence", "Room everywhere. Only the SQLite driver changes, and on WasmJS it runs in a Web Worker."),
                    listOf("Navigation state", "In memory on Android and Desktop, sessionStorage on the web."),
                ),
            ),
        ),
    ),
)
