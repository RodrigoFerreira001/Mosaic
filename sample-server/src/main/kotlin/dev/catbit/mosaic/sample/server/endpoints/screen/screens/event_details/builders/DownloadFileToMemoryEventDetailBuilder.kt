package dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.EventDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.networking.DownloadFileToMemory
import dev.catbit.mosaic.server.builder.event.builders.networking.httpGet
import dev.catbit.mosaic.server.builder.event.builders.tiles.UpdateTiles
import dev.catbit.mosaic.server.builder.event.builders.tiles.inlineTileUpdateData
import dev.catbit.mosaic.server.builder.event.builders.tiles.mappedIncomingTileUpdateData
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText

object DownloadFileToMemoryEventDetailBuilder : EventDetailBuilder {

    override fun canBuild(eventName: String) = eventName == "DownloadFileToMemory"

    override fun TileSchemaBuilderScope.buildDetail(eventName: String) {
        ShowroomDetail(
            name = eventName,
            kind = ShowroomKind.EVENT,
            overview = "Downloads a URL into memory only — never touches the filesystem. Use it when " +
                    "the content is only needed transiently in the current event chain (a small JSON/config " +
                    "fetched to be parsed and discarded, warming a cache without persisting it). onSuccess and " +
                    "onDownloadFinish carry the downloaded content as a ByteArray, so the next events in the chain " +
                    "can use it right away.",
            code = """
                DownloadFileToMemory(
                    trigger = EventTriggers.onClick(),
                    url = "https://api.example.com/warmup",
                    method = httpGet(),
                    timeouts = timeout(requestTimeoutMillis = 60_000),
                    events = {
                        UpdateTiles(trigger = EventTriggers.onSuccess(), updates = {
                            update("bytes_label", mappedIncomingTileUpdateData("text" to "Warmed up <||> bytes"))
                        })
                    }
                )
                """,
            related = listOf(
            eventRelation("DownloadFileToDisk"),
            eventRelation("DownloadFile"),
            eventRelation("SendNetworkRequest"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Real download — nothing is written to disk") {
                    SimpleText(
                        id = "download_to_memory_status",
                        text = "Tap the button to download a real file straight into memory."
                    )
                    Button(
                        text = "Download hello-world-readme.txt to memory",
                        events = {
                            DownloadFileToMemory(
                                trigger = EventTriggers.onClick(),
                                url = "https://raw.githubusercontent.com/octocat/Hello-World/master/README",
                                method = httpGet(),
                                events = {
                                    UpdateTiles(
                                        trigger = EventTriggers.onStart(),
                                        updates = {
                                            update("download_to_memory_status", inlineTileUpdateData("text" to "onStart · downloading to memory..."))
                                        }
                                    )
                                    UpdateTiles(
                                        trigger = EventTriggers.onSuccess(),
                                        updates = {
                                            update(
                                                tileId = "download_to_memory_status",
                                                updateData = mappedIncomingTileUpdateData("text" to "onSuccess · <||> bytes downloaded, never written to disk")
                                            )
                                        }
                                    )
                                    UpdateTiles(
                                        trigger = EventTriggers.onFailure(),
                                        updates = {
                                            update("download_to_memory_status", inlineTileUpdateData("text" to "onFailure · request failed"))
                                        }
                                    )
                                }
                            )
                        }
                    )
                    ShowroomNote(
                        "Try GetFile with fileName = \"hello-world-readme.txt\" right after this demo — it fails, " +
                            "proving nothing was persisted. Compare with the DownloadFileToDisk demo, which does " +
                            "leave a file GetFile can find."
                    )
                }

            
            }
        )
    }
}
