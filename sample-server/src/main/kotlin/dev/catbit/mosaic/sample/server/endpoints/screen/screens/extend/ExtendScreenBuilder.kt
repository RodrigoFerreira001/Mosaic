package dev.catbit.mosaic.sample.server.endpoints.screen.screens.extend

import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocEntry
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocGroup
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDocScreenContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubScaffold
import dev.catbit.mosaic.sample.server.endpoints.screen.ScreenBuilder
import dev.catbit.mosaic.server.builder.screen.Screen
import io.ktor.server.routing.RoutingCall

private val plain = CodeViewerTileSchema.Language.DEFAULT

private val modelGroup = DocGroup(
    iconName = "layers",
    title = "The model",
    description = "Every tile and event, built-in or yours, is split across the same layers. Nothing in the built-in vocabulary is privileged.",
    entries = listOf(
        DocEntry(
            title = "The layers",
            text = "Schema and Builder live on the server side of the contract; Definition, Renderer or Runner, Holder " +
                "and HolderBuilder live in the client. Definition, Renderer, Runner and HolderBuilder are stateless " +
                "objects. The Holder is a class: one live instance per tile or event in the tree.",
            code = """
                Schema         mosaic-core     data class, @Serializable        the wire contract
                Builder        mosaic-server   internal class + public fun      the DSL function you call
                Definition     mosaic-client   object                           binds the schema's KClass to the rest
                Renderer       mosaic-client   object (tiles)                   Compose rendering
                Runner         mosaic-client   object (events)                  execution logic
                Holder         mosaic-client   class                            one live instance in the tree
                HolderBuilder  mosaic-client   object                           builds a Holder from a schema
            """.trimIndent(),
            language = plain
        ),
        DocEntry(
            title = "What you do not have to touch",
            text = "There is no serializer to edit and no internal list to append to. MosaicSerializer is built for you from " +
                "exactly the definitions you pass at startup.",
            callouts = listOf(
                ShowroomCalloutKind.TIP to "The code samples on this page are rendered by CodeViewer, a third-party tile registered exactly like a built-in one."
            )
        ),
    )
)

private val tileGroup = DocGroup(
    iconName = "widgets",
    title = "A custom tile",
    description = "Checkbox, from its real source. It has local state and fires a remote trigger, the most complete case to learn from.",
    entries = listOf(
        DocEntry(
            title = "Definition",
            text = "TileDefinition requires exactly these three properties.",
            code = """
                object CheckboxTileDefinition : TileDefinition<CheckboxTileSchema> {
                    override val tileSchemaClass = CheckboxTileSchema::class
                    override val tileRenderer = CheckboxTileRenderer
                    override val tileHolderBuilder = CheckboxTileHolderBuilder
                }
            """.trimIndent()
        ),
        DocEntry(
            title = "Holder",
            text = "onTileEvent is where the tile's own local, instantly visible state lives: applied synchronously, " +
                "independent of whatever the remote trigger chain does. produceValueWithKey exposes the same state to " +
                "GetData and EvaluateData through the Tile data source.",
            code = """
                class CheckboxTileHolder(
                    override val id: String,
                    override var tile: CheckboxTileSchema,
                    override val events: MutableList<EventHolder<*>>,
                    override val tiles: MutableList<TileHolder<*>>? = null
                ) : TileHolder<CheckboxTileSchema>() {

                    override fun getTileSchema() = tile.copy(
                        events = events.immutableMapTo { it.get() }
                    )

                    override fun TileEventScope.onTileEvent(event: TileEvent) {
                        when (event) {
                            is CheckboxTileEvents.OnCheckChanged -> {
                                tile = tile.copy(checked = event.isChecked)
                            }
                        }
                    }

                    override fun produceValueWithKey(key: String) = mapOf(key to tile.checked)
                }
            """.trimIndent()
        ),
        DocEntry(
            title = "Renderer",
            text = "A stateful tile fires both on the same interaction: triggerEvent, the remote trigger, scheduled on the " +
                "screen's coroutine scope, and dispatchEvent, the local event, resolved synchronously. The local update " +
                "always finishes first. Modifier.styledWith(style) is the helper behind every built-in tile's spacing, " +
                "click and border, so prefer it to a hand-written modifier chain.",
            code = """
                object CheckboxTileRenderer : TileRenderer<CheckboxTileSchema> {

                    @Composable
                    override fun TileRenderingScope.Render(tileSchema: CheckboxTileSchema) {
                        with(tileSchema) {
                            Checkbox(
                                modifier = Modifier
                                    .visible(isVisible())
                                    .styledWith(style),
                                enabled = enabled,
                                checked = checked,
                                colors = colors.resolve(CheckboxDefaults.colors()),
                                onCheckedChange = { checked ->
                                    triggerEvent(if (checked) EventTriggers.onCheck() else EventTriggers.onUncheck())
                                    triggerEvent(EventTriggers.onCheckChanged())
                                    dispatchEvent(CheckboxTileEvents.OnCheckChanged(checked))
                                }
                            )
                        }
                    }
                }
            """.trimIndent(),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Nothing calls both for you. A custom stateful tile has to fire the local event and the remote trigger explicitly."
            )
        ),
    )
)

private val eventGroup = DocGroup(
    iconName = "bolt",
    title = "A custom event",
    description = "OpenExternalLink, from its real source: the simple, synchronous template.",
    entries = listOf(
        DocEntry(
            title = "Definition and Runner",
            text = "Wrap the real work in runSafely, route a failure to the onFailure trigger and a success to onSuccess. " +
                "Every built-in runner follows this shape. runSafely lets a cancellation through, so a cancelled job stops instead of reporting onFailure. Work that touches the network or the disk wraps the body in " +
                "withContext(Dispatchers.IO) instead; runEvent is already suspend, so nothing else is needed.",
            code = """
                object OpenExternalLinkEventDefinition : EventDefinition<OpenExternalLinkEventSchema> {
                    override val eventSchemaClass = OpenExternalLinkEventSchema::class
                    override val eventRunner = OpenExternalLinkEventRunner
                    override val eventHolderBuilder = OpenExternalLinkEventHolderBuilder
                }

                object OpenExternalLinkEventRunner : EventRunner<OpenExternalLinkEventSchema> {
                    override suspend fun EventRunningScope.runEvent(event: OpenExternalLinkEventSchema) {
                        runSafely(
                            onError = { throwable ->
                                onTrigger(EventTriggers.onFailure(), data = throwable)
                                logError(tag = "OpenExternalLinkEventRunner", throwable = throwable)
                            }
                        ) {
                            openExternalLink(event.url)
                            onTrigger(EventTriggers.onSuccess())
                        }
                    }
                }
            """.trimIndent()
        ),
    )
)

private val registerGroup = DocGroup(
    iconName = "app_registration",
    title = "Register and reach",
    description = "Hand the definitions to the app, then use the mechanisms the framework already provides.",
    entries = listOf(
        DocEntry(
            title = "Registering with the framework",
            text = "The registration call of this very app. Custom triggers register the same way, and drawable names " +
                "for the Image tile ride along.",
            code = """
                MosaicApplication(
                    applicationId = "MosaicSample",
                    baseUrl = BuildConfig.BASE_URL,
                    dependencyInjectionConfig = mosaicDependencyInjectionConfig(
                        tileDefinitions = listOf(
                            AdaptiveNavigationTileDefinition,
                            CodeViewerTileDefinition,
                        ),
                        eventTriggerDefinition = listOf(
                            OnAdaptiveNavigationItemClickEventTriggerDefinition
                        ),
                        drawableResources = mapOf(
                            "mosaic_logo" to Res.drawable.ic_mosaic_logo
                        )
                    ),
                )
            """.trimIndent(),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "A schema left out of the serializers is silently ignored: it compiles, serializes, and never renders."
            )
        ),
        DocEntry(
            title = "Mechanisms a custom tile or event can reach",
            text = "Most mechanisms are plain Koin singles. Reach them with get from an EventRunningScope, or koinInject from " +
                "a composable in a TileRenderingScope. The Mechanisms page explains each one.",
            code = """
                get<NetworkParametersHolder>()
                get<DataMailer>()
                get<CancellableEventsHolder>()
                get<NavigatorsHolder>()
                get<NavigationLinkHandler>()
                get<SystemBroadcastChannel>()
                getAll<DataProcessor>()
            """.trimIndent(),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "ScreenDataHolder is already EventRunningScope.screenDataHolder, and some mechanisms, such as MosaicColors and TemplateProcessor, are internal and cannot be reached."
            )
        ),
        DocEntry(
            title = "Real extensions in this repository",
            text = "sample-client ships two tiles built exactly this way, registered through the call above. CodeViewer is " +
                "the minimal case with no custom trigger. AdaptiveNavigation is the complex one and ships its own EventTrigger.",
            code = """
                CodeViewer
                  sample-core/.../schemas/tiles/code/CodeViewerTileSchema.kt
                  sample-server/.../dsl/tiles/code/CodeViewerTileSchemaBuilder.kt
                  sample-client/.../sdui/tiles/code/code_viewer/

                AdaptiveNavigation
                  sample-core/.../schemas/tiles/navigation/AdaptiveNavigationTileSchema.kt
                  sample-core/.../schemas/triggers/OnAdaptiveNavigationItemClickEventTrigger.kt
                  sample-server/.../dsl/tiles/navigation/AdaptiveNavigationTileSchemaBuilder.kt
                  sample-client/.../sdui/tiles/navigation/adaptive_navigation/
                  sample-client/.../sdui/triggers/OnAdaptiveNavigationItemClickEventTriggerDefinition.kt
            """.trimIndent(),
            language = plain
        ),
    )
)

private val groups = listOf(modelGroup, tileGroup, eventGroup, registerGroup)

object ExtendScreenBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = screenId == "extend"

    override suspend fun RoutingCall.build() = Screen(id = "extend") {
        ShowroomHubScaffold(id = "extend_root") {
            ShowroomDocScreenContent(
                eyebrow = "Documentation",
                iconName = "extension",
                title = "Extend Mosaic",
                text = "Add your own tiles and events to an app that depends on Mosaic, without touching the framework. " +
                    "The pattern is the same one every built-in follows, shown here from the real source.",
                groups = groups,
            )
        }
    }
}
