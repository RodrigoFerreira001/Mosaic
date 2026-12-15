package dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.EventDetailBuilder
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

object SetIncomingDataToNetworkParamsHolderUrlEventDetailBuilder : EventDetailBuilder {

    override fun canBuild(eventName: String) = eventName == "SetIncomingDataToNetworkParamsHolderUrl"

    override fun TileSchemaBuilderScope.buildDetail(eventName: String) {
        ShowroomDetail(
            name = eventName,
            kind = ShowroomKind.EVENT,
            overview = "Stores the incomingData (must be a String) as the request URL in the " +
                    "NetworkParametersHolder, used by the next network event whose url is null (SendNetworkRequest, " +
                    "DownloadFile, DownloadFileToDisk, DownloadFileToMemory or UploadFile); an event with its own url " +
                    "ignores it. A typical " +
                    "pattern: the server issues a signed URL (SendNetworkRequest), the URL is extracted from the " +
                    "response (TransformData) and stored here, and then the file is read again (GetFile) and " +
                    "handed to an UploadFile with no url, which reads the stored one. No data is forwarded after " +
                    "staging, so the file cannot come from the incomingData of this event. A null incomingData " +
                    "or one that isn't a String fires onFailure.",
            code = """
                TransformData(trigger = EventTriggers.onSuccess(), template = "<|uploadUrl|>", events = {
                    SetIncomingDataToNetworkParamsHolderUrl(trigger = EventTriggers.onSuccess(), events = {
                        GetFile(trigger = EventTriggers.onSuccess(), fileName = "video.mp4", outputType = platformFile(), events = {
                            UploadFile(trigger = EventTriggers.onSuccess(), method = httpPut(), contentType = "video/mp4")
                        })
                    })
                })
                """,
            related = listOf(
            eventRelation("UploadFile"),
            eventRelation("SendNetworkRequest"),
            eventRelation("TransformData"),
            eventRelation("GetFile"),
            ),
            variations = {
            
            }
        )
    }
}
