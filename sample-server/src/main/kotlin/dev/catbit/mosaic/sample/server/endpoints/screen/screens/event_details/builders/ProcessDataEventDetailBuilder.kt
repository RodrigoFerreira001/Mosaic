package dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.EventDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

object ProcessDataEventDetailBuilder : EventDetailBuilder {

    override fun canBuild(eventName: String) = eventName == "ProcessData"

    override fun TileSchemaBuilderScope.buildDetail(eventName: String) {
        ShowroomDetail(
            name = eventName,
            kind = ShowroomKind.EVENT,
            overview = "Hands incomingData off to a DataProcessor registered on the client, identified " +
                    "by processWith — opens the door to native logic that doesn't fit the DSL. Use it when the " +
                    "server needs to request processing that only exists on the client and can't be expressed " +
                    "by the event DSL — encrypting a value before persisting it locally, applying a platform-" +
                    "specific transform, or triggering a native capability registered under an id " +
                    "(processWith). The event itself does nothing on its own: it just delivers incomingData for " +
                    "the right processor to find and react to.",
            code = """
                ProcessData(
                    trigger = EventTriggers.onSuccess(),
                    processWith = "EVENT_RUNNER"
                )
                """,
            related = listOf(
            eventRelation("TransformData"),
            eventRelation("EvaluateData"),
            eventRelation("GetData"),
            ),
            variations = {
            
            }
        )
    }
}
