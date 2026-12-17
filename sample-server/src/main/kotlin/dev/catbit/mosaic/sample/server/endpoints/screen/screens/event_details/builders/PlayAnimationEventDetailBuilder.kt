package dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.EventDetailBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

object PlayAnimationEventDetailBuilder : EventDetailBuilder {

    override fun canBuild(eventName: String) = eventName == "PlayAnimation"

    override fun TileSchemaBuilderScope.buildDetail(eventName: String) {
        ShowroomDetail(
            name = eventName,
            kind = ShowroomKind.EVENT,
            overview = "Starts an AnimatedTransform, or shows or hides an AnimatedVisibility, by broadcast.",
            code = "PlayAnimation(trigger = EventTriggers.onClick(), tileId = \"badge\", reverse = false, speed = 2f)",
            related = listOf(eventRelation("PauseAnimation"), eventRelation("ResumeAnimation")),
        )
    }
}
