package dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.EventDetailBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

object SeekAnimationEventDetailBuilder : EventDetailBuilder {

    override fun canBuild(eventName: String) = eventName == "SeekAnimation"

    override fun TileSchemaBuilderScope.buildDetail(eventName: String) {
        ShowroomDetail(
            name = eventName,
            kind = ShowroomKind.EVENT,
            overview = "Moves an AnimatedTransform to a point of its iteration without playing it, by broadcast.",
            code = "SeekAnimation(trigger = EventTriggers.onClick(), tileId = \"badge\", fraction = 0.5f)",
            related = listOf(eventRelation("PlayAnimation"), eventRelation("PauseAnimation")),
        )
    }
}
