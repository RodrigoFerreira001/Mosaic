package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.client.triggers.ClientTriggerRegistry
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry
import dev.catbit.mosaic.core.triggers.NodeKind
import dev.catbit.mosaic.core.triggers.TriggerRegistry
import kotlin.test.fail
import kotlinx.serialization.KSerializer
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * One tile or event of a built screen, found in the JSON the framework serializer produces for it.
 *
 * @property type the node's wire name (`Button`, `SendNetworkRequest`).
 * @property kind whether the [registry][SchemaTree.registry] knows it as a tile or an event.
 * @property id the node's id.
 * @property path where the node is, from the screen down: `screen 'home' > Column 'root' > Button 'save'`.
 * @property field the JSON field that holds the node under its parent (`tiles[1]`, `events[0]`).
 * @property parent the tile or event the node is nested in, `null` at the top of the screen or of a
 * nested graph entry.
 * @property scope the screen the node belongs to: the screen itself, or a graph entry nested in a
 * navigation tile (`screen 'home' > ... > entry 'tiles'.initialTiles`), which the client shows as a
 * screen of its own, its initial and failure content never shown together.
 * @property inPayload whether the node is content an event carries (`AddTiles`, `ReplaceTiles`…)
 * rather than part of the screen as it is first shown.
 */
class SchemaNode internal constructor(
    val type: String,
    val kind: NodeKind,
    val id: String,
    val path: String,
    val field: String,
    val parent: SchemaNode?,
    val scope: String,
    val inPayload: Boolean,
    internal val json: JsonObject
) {
    /** For an event, the wire name of the trigger it waits for (`OnClick`); `null` for a tile. */
    val trigger: String?
        get() = ((json["trigger"] as? JsonObject)?.get("type") as? JsonPrimitive)?.contentOrNull

    override fun toString() = path
}

/**
 * The tiles and events of a built screen, walked through the screen's JSON so every nested
 * container, item content and event chain is covered the way the client receives it. Nodes are
 * recognized by their wire name in [registry]; give a registry that includes your own schemas
 * (`BuiltInTriggerRegistry + MyTriggerRegistry`) to walk custom tiles and events too.
 */
class SchemaTree internal constructor(
    val screenId: String,
    val nodes: List<SchemaNode>,
    val registry: TriggerRegistry,
    private val serializer: MosaicSerializer
) {
    /** Every tile, in document order. */
    val tiles: List<SchemaNode> get() = nodes.filter { it.kind == NodeKind.TILE }

    /** Every event, in document order. */
    val events: List<SchemaNode> get() = nodes.filter { it.kind == NodeKind.EVENT }

    /** The node with [id], of either kind; fails listing the ids the screen has. */
    fun node(id: String): SchemaNode = nodes.firstOrNull { it.id == id }
        ?: fail("No tile or event '$id' on screen '$screenId'. Ids on the screen: ${nodes.map { it.id }.distinct()}")

    /** The tile with [id] decoded as [T]; fails listing the tile ids, or naming the actual type. */
    inline fun <reified T : TileSchema> tile(id: String): T = decodeTile(id).let {
        it as? T ?: fail("Tile '$id' on screen '$screenId' is a ${it::class.simpleName}, not a ${T::class.simpleName}")
    }

    /** The event with [id] decoded as [T]; fails listing the event ids, or naming the actual type. */
    inline fun <reified T : EventSchema> event(id: String): T = decodeEvent(id).let {
        it as? T ?: fail("Event '$id' on screen '$screenId' is a ${it::class.simpleName}, not a ${T::class.simpleName}")
    }

    @PublishedApi
    internal fun decodeTile(id: String): TileSchema {
        val node = tiles.firstOrNull { it.id == id }
            ?: fail("No tile '$id' on screen '$screenId'. Tile ids on the screen: ${tiles.map { it.id }.distinct()}")
        return serializer.json.decodeFromJsonElement(PolymorphicSerializer(TileSchema::class), node.json)
    }

    @PublishedApi
    internal fun decodeEvent(id: String): EventSchema {
        val node = events.firstOrNull { it.id == id }
            ?: fail("No event '$id' on screen '$screenId'. Event ids on the screen: ${events.map { it.id }.distinct()}")
        return serializer.json.decodeFromJsonElement(PolymorphicSerializer(EventSchema::class), node.json)
    }
}

/**
 * Walks this screen as the client receives it. Fails, naming the schema, when the screen cannot be
 * encoded because a schema is missing from [serializer].
 */
fun ScreenResponse.tree(
    serializer: MosaicSerializer = MosaicSerializer(),
    registry: TriggerRegistry = BuiltInTriggerRegistry
): SchemaTree {
    val element = encode(this, ScreenResponse.serializer(), serializer, "screen '$id'")
    val nodes = mutableListOf<SchemaNode>()
    collect(element, field = "", parent = null, path = "screen '$id'", scope = "screen '$id'", registry = registry, into = nodes)
    return SchemaTree(id, nodes, registry, serializer)
}

/**
 * Fails unless this screen encodes to JSON and decodes back to an equal screen with [serializer]:
 * the check that every schema in it is registered and survives the trip to the client.
 */
fun ScreenResponse.assertRoundTrip(serializer: MosaicSerializer = MosaicSerializer()) =
    assertRoundTrip(this, ScreenResponse.serializer(), serializer, "screen '$id'")

/** Fails unless this graph encodes to JSON and decodes back to an equal graph with [serializer]. */
fun GraphResponse.assertRoundTrip(serializer: MosaicSerializer = MosaicSerializer()) =
    assertRoundTrip(this, GraphResponse.serializer(), serializer, "graph")

/**
 * Fails when two tiles, or two events, of this screen share an id, listing each duplicated id with
 * the path of every node that carries it. A tile and an event may share an id; each graph entry
 * nested in a navigation tile is a screen of its own; and content that events carry (`AddTiles`,
 * `ReplaceTiles`…) is not counted, since two branches may add the same tile.
 */
fun ScreenResponse.assertNoDuplicateIds(
    serializer: MosaicSerializer = MosaicSerializer(),
    registry: TriggerRegistry = BuiltInTriggerRegistry
) {
    val duplicates = tree(serializer, registry).nodes
        .filter { !it.inPayload }
        .groupBy { Triple(it.scope, it.kind, it.id) }
        .filterValues { it.size > 1 }
    if (duplicates.isEmpty()) return
    fail(
        "Screen '$id' has duplicate ids:\n" + duplicates.entries.joinToString("\n") { (key, nodes) ->
            "  ${key.second.name.lowercase()} '${key.third}' at:\n" + nodes.joinToString("\n") { "    ${it.path}" }
        }
    )
}

/**
 * Fails when an event waits for a trigger its parent never fires, according to [registry] (the
 * `@Triggers` of every schema). Each problem names the event, the parent and the trigger.
 *
 * Not checked, because the client runs them without matching their trigger: the entries of
 * `RunEvents` and `RunCancellableEvents` (their list is the payload they run), and events that a
 * `TriggerEvent` of the same screen targets by id. The screen's own `events`, and a nested graph
 * entry's `initialEvents`/`failureEvents`, are checked against the triggers a screen fires:
 * `OnDisplay`, `OnScreenStart`, `OnScreenStop`, `OnResume`, `OnPause` and `OnSystemBroadcast`. Only events in their parent's `events`
 * list are checked, and nodes the registry does not know are skipped; pass a registry with your
 * schemas to cover them.
 *
 * @param allowed accepts an event that waits for a trigger its parent never fires on purpose, a demo
 * showing that `OnFailure` never comes, for instance. It receives the event, whose `parent` is set.
 */
fun ScreenResponse.assertValidEventChains(
    serializer: MosaicSerializer = MosaicSerializer(),
    registry: TriggerRegistry = BuiltInTriggerRegistry,
    allowed: (event: SchemaNode) -> Boolean = { false }
) {
    val tree = tree(serializer, registry)
    val targetedByTriggerEvent = tree.events
        .filter { it.type == TRIGGER_EVENT }
        .map { it.json.getValue("eventId").jsonPrimitive.content }
        .toSet()
    val screenTriggers = ClientTriggerRegistry.nodes.getValue(SCREEN_NODE).fired.map { it.trigger }
    val problems = tree.events.mapNotNull { event ->
        val trigger = event.json.getValue("trigger").jsonObject.getValue("type").jsonPrimitive.content
        if (event.id in targetedByTriggerEvent) return@mapNotNull null
        val parent = event.parent ?: return@mapNotNull if (SCREEN_EVENT.matches(event.field) && trigger !in screenTriggers && !allowed(event)) {
            "  ${event.type} '${event.id}' waits for $trigger, which the screen never fires (it fires $screenTriggers)\n    at ${event.path}"
        } else null
        if (!DIRECT_EVENT.matches(event.field)) return@mapNotNull null
        if (parent.type in PAYLOAD_RUNNERS) return@mapNotNull null
        val fired = registry.nodes.getValue(parent.type).fired.map { it.trigger }
        if (trigger in fired || allowed(event)) null
        else "  ${event.type} '${event.id}' waits for $trigger, which ${parent.type} '${parent.id}' never fires " +
            "(it fires ${fired.ifEmpty { listOf("nothing") }})\n    at ${event.path}"
    }
    if (problems.isNotEmpty()) fail("Screen '$id' has events that never run:\n" + problems.joinToString("\n"))
}

/**
 * Every check at once: round trip, duplicate ids and event chains, with [allowedChains] passed to
 * [assertValidEventChains] as its `allowed`.
 */
fun ScreenResponse.assertValid(
    serializer: MosaicSerializer = MosaicSerializer(),
    registry: TriggerRegistry = BuiltInTriggerRegistry,
    allowedChains: (event: SchemaNode) -> Boolean = { false }
) {
    assertRoundTrip(serializer)
    assertNoDuplicateIds(serializer, registry)
    assertValidEventChains(serializer, registry, allowedChains)
}

private const val TRIGGER_EVENT = "TriggerEvent"
private val DIRECT_EVENT = Regex("""events\[\d+]""")
private val SCREEN_EVENT = Regex("""(events|initialEvents|failureEvents)\[\d+]""")
private const val SCREEN_NODE = "Screen"
private val PAYLOAD_RUNNERS = setOf("RunEvents", "RunCancellableEvents")

private fun <T> encode(value: T, strategy: KSerializer<T>, serializer: MosaicSerializer, what: String): JsonElement =
    try {
        serializer.json.encodeToJsonElement(strategy, value)
    } catch (error: SerializationException) {
        fail("The $what cannot be encoded: ${error.message}. Register the schema in the MosaicSerializer the server uses.")
    }

private fun <T> assertRoundTrip(value: T, strategy: KSerializer<T>, serializer: MosaicSerializer, what: String) {
    val text = try {
        serializer.json.encodeToString(strategy, value)
    } catch (error: SerializationException) {
        fail("The $what cannot be encoded: ${error.message}. Register the schema in the MosaicSerializer the server uses.")
    }
    val decoded = try {
        serializer.json.decodeFromString(strategy, text)
    } catch (error: SerializationException) {
        fail("The $what was encoded but cannot be decoded: ${error.message}")
    }
    if (decoded != value) {
        fail("The $what changed on the way through JSON.\nSent:    $value\nDecoded: $decoded\nJSON: $text")
    }
}

private fun collect(
    element: JsonElement,
    field: String,
    parent: SchemaNode?,
    path: String,
    scope: String,
    registry: TriggerRegistry,
    into: MutableList<SchemaNode>
) {
    when (element) {
        is JsonArray -> element.forEachIndexed { index, child -> collect(child, "$field[$index]", parent, path, scope, registry, into) }
        is JsonObject -> {
            val type = (element["type"] as? JsonPrimitive)?.contentOrNull
            val known = type?.let { registry[it] }
            val id = (element["id"] as? JsonPrimitive)?.contentOrNull
            val entryScreen = (element["screenId"] as? JsonPrimitive)?.contentOrNull?.takeIf { known == null }
            val node = if (known != null && id != null) {
                val inPayload = parent != null && ((parent.kind == NodeKind.EVENT && known.kind == NodeKind.TILE) || parent.inPayload)
                SchemaNode(type, known.kind, id, "$path > $type '$id'", field, parent, scope, inPayload, element).also { into += it }
            } else null
            val childPath = when {
                node != null -> node.path
                entryScreen != null -> "$path > entry '$entryScreen'"
                else -> path
            }
            val childScope = if (entryScreen != null) childPath else scope
            val childParent = if (entryScreen != null) null else node ?: parent
            element.forEach { (key, child) ->
                if (key == "trigger") return@forEach
                collect(
                    element = child,
                    field = if (node != null || entryScreen != null || field.isEmpty()) key else "$field.$key",
                    parent = childParent,
                    path = childPath,
                    scope = if (entryScreen != null) "$childScope.$key" else childScope,
                    registry = registry,
                    into = into
                )
            }
        }
        else -> Unit
    }
}
