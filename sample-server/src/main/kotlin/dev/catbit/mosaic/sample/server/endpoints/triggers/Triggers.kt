package dev.catbit.mosaic.sample.server.endpoints.triggers

import dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry
import dev.catbit.mosaic.core.triggers.NodeTriggers
import dev.catbit.mosaic.sample.core.triggers.SampleTriggerRegistry
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import kotlinx.serialization.Serializable

@Serializable
private data class FiredTriggerResponse(val trigger: String, val itemList: String? = null)

@Serializable
private data class NodeTriggersResponse(val kind: String, val fired: List<FiredTriggerResponse>)

private fun NodeTriggers.toResponse() = NodeTriggersResponse(kind.name, fired.map { FiredTriggerResponse(it.trigger, it.itemList) })

fun Route.triggers() {
    get("/triggers") {
        val registry = BuiltInTriggerRegistry + SampleTriggerRegistry
        call.respond(registry.nodes.mapValues { (_, node) -> node.toResponse() })
    }
}
