package dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.EventDetailBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

object PauseAnimationEventDetailBuilder : EventDetailBuilder {

    override fun canBuild(eventName: String) = eventName == "PauseAnimation"

    override fun TileSchemaBuilderScope.buildDetail(eventName: String) {
        ShowroomDetail(
            name = eventName,
            kind = ShowroomKind.EVENT,
            overview = "Freezes an AnimatedTransform at its current progress, by broadcast.",
            code = "PauseAnimation(trigger = EventTriggers.onClick(), tileId = \"badge\")",
            related = listOf(eventRelation("PlayAnimation"), eventRelation("ResumeAnimation")),
        )
    }
}
