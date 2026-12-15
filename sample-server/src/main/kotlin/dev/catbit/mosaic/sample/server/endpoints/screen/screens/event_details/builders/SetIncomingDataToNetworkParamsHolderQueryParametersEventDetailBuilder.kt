package dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.EventDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.data.TransformData
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.networking.SetIncomingDataToNetworkParamsHolderQueryParameters
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton

object SetIncomingDataToNetworkParamsHolderQueryParametersEventDetailBuilder : EventDetailBuilder {

    override fun canBuild(eventName: String) = eventName == "SetIncomingDataToNetworkParamsHolderQueryParameters"

    override fun TileSchemaBuilderScope.buildDetail(eventName: String) {
        ShowroomDetail(
            name = eventName,
            kind = ShowroomKind.EVENT,
            overview = "Stores the incomingData as the query parameters of the chain's next network " +
                    "request — including the automatic GetScreen fired by a navigation. Use it for values that are not " +
                    "arguments of a screen, such as a filter for a SendNetworkRequest. Values meant for the " +
                    "screen you are navigating to belong in Navigate(data = ...) instead: the destination's " +
                    "GetScreen sends the navigation arguments as query parameters by itself, and they survive " +
                    "a reload or a deep link, unlike a staged value. This sample's catalog cards work that way " +
                    "(Navigate(data = mapOf(\"event\" to name))); staged values still win over an argument " +
                    "with the same name.",
            code = """
                // Staging by hand; this app's CatalogItem.kt and ShowroomComponents.kt use Navigate(data = ...) instead
                TransformData(
                    trigger = EventTriggers.onClick(),
                    template = mapOf("event" to name),
                    events = {
                        SetIncomingDataToNetworkParamsHolderQueryParameters(
                            trigger = EventTriggers.onSuccess(),
                            events = {
                                Navigate(
                                    trigger = EventTriggers.onSuccess(),
                                    navigatorId = "root",
                                    destination = destination
                                )
                            }
                        )
                    }
                )
                """,
            related = listOf(
            eventRelation("Navigate"),
            eventRelation("TransformData"),
            eventRelation("SetIncomingDataToNetworkParamsHolderBody"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Stage a query parameter, then navigate") {
                    ShowroomNote(
                        "The catalog cards and \"Related\" chips that brought you here pass their value with " +
                            "Navigate(data = ...) instead. The button below stages the same value by hand, " +
                            "so the destination's GetScreen sends it as a staged query parameter."
                    )
                    Button(
                        text = "View the Button tile",
                        buttonType = outlinedButton(),
                        events = {
                            TransformData(
                                trigger = EventTriggers.onClick(),
                                template = mapOf("event" to "Button"),
                                events = {
                                    SetIncomingDataToNetworkParamsHolderQueryParameters(
                                        trigger = EventTriggers.onSuccess(),
                                        events = {
                                            Navigate(
                                                trigger = EventTriggers.onSuccess(),
                                                navigatorId = "root",
                                                destination = "tileDetails"
                                            )
                                        }
                                    )
                                }
                            )
                        }
                    )
                }

            
            }
        )
    }
}
