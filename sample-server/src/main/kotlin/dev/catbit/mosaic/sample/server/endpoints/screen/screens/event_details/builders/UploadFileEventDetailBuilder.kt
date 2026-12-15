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

object UploadFileEventDetailBuilder : EventDetailBuilder {

    override fun canBuild(eventName: String) = eventName == "UploadFile"

    override fun TileSchemaBuilderScope.buildDetail(eventName: String) {
        ShowroomDetail(
            name = eventName,
            kind = ShowroomKind.EVENT,
            overview = "Uploads the PlatformFile carried in incomingData to a URL, reporting progress as " +
                    "it goes — the natural pair for a pre-signed URL from your own backend, so the file lands " +
                    "straight in a storage bucket (GCS/S3) without passing through your servers.",
            code = """
                UploadFile(
                    trigger = EventTriggers.onSuccess(), // incomingData = PlatformFile, from OpenFilePicker or GetFile
                    url = null, // resolved from the NetworkParamsHolder, set via SetIncomingDataToNetworkParamsHolderUrl
                    method = httpPut(),
                    contentType = "image/jpeg",
                    timeouts = timeout(requestTimeoutMillis = 15 * 60_000, socketTimeoutMillis = 60_000)
                )
                """,
            related = listOf(
            eventRelation("SetIncomingDataToNetworkParamsHolderUrl"),
            eventRelation("OpenFilePicker"),
            eventRelation("GetFile"),
            ),
            variations = {
            
            }
        )
    }
}
