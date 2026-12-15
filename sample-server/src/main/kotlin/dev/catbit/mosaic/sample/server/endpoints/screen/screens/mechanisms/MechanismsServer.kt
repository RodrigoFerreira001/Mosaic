package dev.catbit.mosaic.sample.server.endpoints.screen.screens.mechanisms

import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocEntry
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocExample
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocPageSection
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.table

private val plainText = CodeViewerTileSchema.Language.DEFAULT

internal fun serverMechanismEntries() = listOf(
    buildContextEntry(),
    genericBuilderEntry(),
    triggersEntry(),
    styleOrderEntry(),
)

private fun buildContextEntry() = DocEntry(
    title = "BuildContext",
    text = "A CompositionLocal for build time: a value set by an outer block reaches a builder several levels deep.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "BuildContext is a ThreadLocal holding a map of CompositionLocal to value, modeled on Compose. CompositionLocalProvider overrides values for the nested DSL calls, and restores the previous ones when its block returns or throws. current() reads the value, or the default when nothing provided one.",
                "build() may run later, and at a different depth, than the DSL call that registered the builder. So addBuilder snapshots the active values into the builder at the moment of the call, and GenericBuilderScope.build restores that snapshot around the builder's own build.",
            ),
            examples = listOf(
                DocExample(
                    title = "Providing and reading a local",
                    intro = "The declaration, the provider block and the read.",
                    code = """
                        private val LocalString = compositionLocalOf { "default" }

                        Column {
                            CompositionLocalProvider(LocalString provides "from the parent") {
                                val value = LocalString.current()
                            }
                        }
                    """.trimIndent(),
                ),
            ),
        ),
        DocPageSection(
            title = "The rules",
            table = table(
                "Rule" to 4, "Why" to 6,
                rows = listOf(
                    listOf("Capture before addBuilder", "By the time a lazy lambda runs, the provider block may already have restored the previous value."),
                    listOf("Read with current()", "It returns the provided value, or the default when none was provided."),
                    listOf("Two compositionLocalOf calls", "Are two distinct keys, even with the same type."),
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.WARNING to "Never call snapshotLocals inside a lazy lambda. Capture the snapshot before addBuilder.",
            ),
        ),
    ),
)

private fun genericBuilderEntry() = DocEntry(
    title = "GenericBuilder",
    text = "The base of every tile and event builder, and the scope that collects them.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "GenericBuilder is the abstract class every TileSchemaBuilder and EventSchemaBuilder derives from. There is one instance per DSL call, and its build() produces the schema that call compiles down to. It keeps the snapshot of BuildContext captured when it was registered.",
                "GenericBuilderScope is the receiver of the trailing lambdas. Each nested DSL call constructs its builder and registers it with addBuilder. The enclosing call finishes with build(), which builds every builder in registration order, each with its own snapshot restored.",
                "Third parties extend GenericBuilder for custom nested sub-builders too.",
            ),
        ),
        DocPageSection(
            title = "Who does what",
            table = table(
                "Piece" to 4, "Responsibility" to 6,
                rows = listOf(
                    listOf("GenericBuilder.build", "Produces the concrete schema of one DSL call."),
                    listOf("GenericBuilderScope.addBuilder", "Registers a child and snapshots the active locals."),
                    listOf("GenericBuilderScope.build", "Builds the children in order, restoring each snapshot."),
                ),
            ),
        ),
    ),
)

private fun triggersEntry() = DocEntry(
    title = "@Triggers and the trigger registry",
    text = "Every schema declares the triggers it fires, and a processor turns that into a registry.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "Every schema declares the triggers it fires with @Triggers, in documentation order. A schema that fires nothing declares an empty list. A trigger that carries the id of an item of the schema's own list is also named as an ItemTrigger.",
                "The mosaic-ksp processor turns the annotations into a TriggerRegistry, published for the built-ins as BuiltInTriggerRegistry. A host can apply the processor to its own module and combine registries with +.",
            ),
            examples = listOf(
                DocExample(
                    title = "Reading the registry",
                    intro = "A node is looked up by its wire name.",
                    code = """
                        BuiltInTriggerRegistry["Button"]
                        BuiltInTriggerRegistry + MyHostRegistry
                    """.trimIndent(),
                ),
            ),
        ),
        DocPageSection(
            title = "The registry API",
            table = table(
                "Member" to 3, "Returns" to 7,
                rows = listOf(
                    listOf("registry[wireName]", "The node with that wire name, with its kind and fired triggers, or null when no module declared it."),
                    listOf("registry + other", "The registry of both. On a wire name in both, the node of the other wins."),
                    listOf("known", "Every trigger name any node fires, once each, in the order first seen."),
                ),
            ),
            callouts = listOf(
                ShowroomCalloutKind.INFO to "Nothing reads the registry at runtime in mosaic-client. It exists for backends and tools, such as a validator that checks that a child waits for a trigger its parent fires.",
            ),
        ),
    ),
)

private fun styleOrderEntry() = DocEntry(
    title = "StyleSchema application order",
    text = "Style fields are optional and independent, and the client applies them in one fixed sequence.",
    sections = listOf(
        DocPageSection(
            title = "What it is",
            paragraphs = listOf(
                "Modifier.styledWith applies the fields in the order below, on every tile, so the same style always gives the same result. Margin sits outside the background and padding inside the border. The transforms apply around the tile's own box after margin and size, so the margin never moves and a click lands where the tile is drawn.",
            ),
            examples = listOf(
                DocExample(
                    title = "The order",
                    intro = "From the first modifier to the last.",
                    code = """
                        windowInsets -> margin -> size -> aspectRatio -> align / matchParentSize -> zIndex
                        -> graphicsLayer (alpha, rotate, scale, translate) -> blur -> shadow -> clip
                        -> background -> onClick -> border -> padding
                    """.trimIndent(),
                    language = plainText,
                ),
            ),
        ),
        DocPageSection(
            title = "What the order means",
            table = table(
                "Pair" to 4, "Consequence" to 6,
                rows = listOf(
                    listOf("margin, then size", "The margin is outside the size."),
                    listOf("shadow, then clip, then background", "The clip and the background stay inside the shadow's shape."),
                    listOf("blur before shadow", "The blur covers the shadow, clip, background, border and content."),
                    listOf("border, then padding", "The padding is between the border and the content."),
                ),
            ),
        ),
    ),
)
