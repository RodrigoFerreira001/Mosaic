package dev.catbit.mosaic.core.triggers

/** Whether a node of a [TriggerRegistry] is a tile or an event. */
enum class NodeKind {
    /** A [dev.catbit.mosaic.core.data.schemas.tile.TileSchema]. */
    TILE,

    /** An [dev.catbit.mosaic.core.data.schemas.event.EventSchema]. */
    EVENT,
}

/**
 * A trigger a node fires, by its wire name.
 *
 * @property trigger the `@SerialName` of the trigger class, the same string as the `type` of the trigger in JSON (`OnClick`, `OnNetworkFailure`).
 * @property itemList for a trigger that carries the id of an item (`OnMenuItemClick`), the `@SerialName` of the list of the node that holds the items; `null` for any other trigger.
 */
data class FiredTrigger(val trigger: String, val itemList: String? = null)

/**
 * What a tile or an event fires: its [kind] and its [fired] triggers, in the order the schema's `@Triggers` declares them.
 */
data class NodeTriggers(val kind: NodeKind, val fired: List<FiredTrigger>)

/**
 * Which triggers each tile and event fires, generated from the `@Triggers` and `@ItemTrigger` annotations of the schemas by the `mosaic-ksp` processor, and readable on every target. `mosaic-core` publishes the registry of the built-in schemas as
 * [BuiltInTriggerRegistry]; a host that applies the processor to its own schemas combines the two with [plus].
 *
 * @property nodes the nodes by wire name (the `@SerialName` of the schema, the same string as the `type` of the node in JSON).
 */
open class TriggerRegistry(val nodes: Map<String, NodeTriggers>) {

    /** The node with the wire name [wireName], or `null` when no module declared it. */
    operator fun get(wireName: String): NodeTriggers? = nodes[wireName]

    /** The registry of both; on a wire name in both, the node of [other] wins. */
    operator fun plus(other: TriggerRegistry): TriggerRegistry = TriggerRegistry(nodes + other.nodes)

    /** Every trigger name any node fires, once each, in the order they are first seen. */
    val known: List<String> by lazy { nodes.values.flatMap { node -> node.fired.map { it.trigger } }.distinct() }

    override fun toString(): String = "TriggerRegistry(${nodes.size} nodes)"
}
