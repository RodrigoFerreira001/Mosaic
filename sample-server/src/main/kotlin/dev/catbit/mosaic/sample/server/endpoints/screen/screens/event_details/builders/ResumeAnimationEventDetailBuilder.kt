package dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.EventDetailBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

object ResumeAnimationEventDetailBuilder : EventDetailBuilder {

    override fun canBuild(eventName: String) = eventName == "ResumeAnimation"

    override fun TileSchemaBuilderScope.buildDetail(eventName: String) {
        ShowroomDetail(
            name = eventName,
            kind = ShowroomKind.EVENT,
            overview = "Continues a paused AnimatedTransform from where it stopped, by broadcast.",
            code = "ResumeAnimation(trigger = EventTriggers.onClick(), tileId = \"badge\")",
            related = listOf(eventRelation("PlayAnimation"), eventRelation("PauseAnimation")),
        )
    }
}
