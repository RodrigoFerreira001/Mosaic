package dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.EventDetailBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

object StopAnimationEventDetailBuilder : EventDetailBuilder {

    override fun canBuild(eventName: String) = eventName == "StopAnimation"

    override fun TileSchemaBuilderScope.buildDetail(eventName: String) {
        ShowroomDetail(
            name = eventName,
            kind = ShowroomKind.EVENT,
            overview = "Stops a running or paused AnimatedTransform, by broadcast.",
            code = "StopAnimation(trigger = EventTriggers.onClick(), tileId = \"badge\", reset = false)",
            related = listOf(eventRelation("PlayAnimation"), eventRelation("PauseAnimation")),
        )
    }
}
