package dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.EventDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.system.OpenExternalLink
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button

object OpenExternalLinkEventDetailBuilder : EventDetailBuilder {

    override fun canBuild(eventName: String) = eventName == "OpenExternalLink"

    override fun TileSchemaBuilderScope.buildDetail(eventName: String) {
        ShowroomDetail(
            name = eventName,
            kind = ShowroomKind.EVENT,
            overview = "Opens a URL outside the app — the system browser, or whatever app is registered " +
                    "to handle it — without leaving the Mosaic event chain. This is exactly the mechanism " +
                    "behind the \"Open code reference\" button in this page's own app bar.",
            code = """
                OpenExternalLink(
                    trigger = EventTriggers.onClick(),
                    url = "https://www.google.com"
                )
                """,
            related = listOf(
            eventRelation("Navigate"),
            eventRelation("SendNetworkRequest"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Open a real page in the system browser") {
                    Button(
                        text = "Open Google",
                        events = {
                            OpenExternalLink(
                                trigger = EventTriggers.onClick(),
                                url = "https://www.google.com"
                            )
                        }
                    )
                }

            
            }
        )
    }
}
