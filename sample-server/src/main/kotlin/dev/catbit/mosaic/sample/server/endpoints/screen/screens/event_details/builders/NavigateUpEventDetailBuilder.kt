package dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.navigateUpLastEntryDemo
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.eventRelation
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNote
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomParagraph
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.EventDetailBuilder
import dev.catbit.mosaic.server.builder.event.builders.navigation.Navigate
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton

object NavigateUpEventDetailBuilder : EventDetailBuilder {

    override fun canBuild(eventName: String) = eventName == "NavigateUp"

    override fun TileSchemaBuilderScope.buildDetail(eventName: String) {
        ShowroomDetail(
            name = eventName,
            kind = ShowroomKind.EVENT,
            overview = "Pops the current destination off a navigator's stack — equivalent to the " +
                    "system back button, scoped to that navigator. Use it to close screens navigated to as a " +
                    "destination (full-screen dialogs, sub-flows) or to implement a custom back button in a " +
                    "top bar — this is exactly the pattern the \"eventDetails\" screen itself uses: the " +
                    "TopAppBar's back icon calls NavigateUp on the \"root\" navigator. The last entry of a stack is " +
                    "never popped: with a single entry, onFailure fires and nothing changes.",
            code = """
                // Real usage in this app: EventDetailsScreenBuilder.kt, the TopAppBar's back button
                IconButton(
                    icon = icon("arrow_back"),
                    events = {
                        NavigateUp(
                            trigger = EventTriggers.onClick(),
                            navigatorId = "root"
                        )
                    }
                )
                """,
            related = listOf(
            eventRelation("Navigate"),
            eventRelation("NavigateClearingStack"),
            ),
            variations = {
                ShowroomSubheading("Interactive demo")
                ShowroomDemoCard(title = "Navigate to a tile's page, then come back with NavigateUp") {
                    ShowroomParagraph(
                        "First navigate to the Button tile's page; this very page's TopAppBar uses NavigateUp " +
                            "on its back button — the same event being documented here."
                    )
                    Button(
                        text = "View the Button tile",
                        buttonType = filledButton(),
                        events = {
                            Navigate(
                                trigger = EventTriggers.onClick(),
                                destination = "tileDetails",
                                navigatorId = "root",
                                data = mapOf("event" to "Button")
                            )
                        }
                    )
                    Button(
                        text = "Go back directly with NavigateUp",
                        buttonType = outlinedButton(),
                        events = {
                            NavigateUp(
                                trigger = EventTriggers.onClick(),
                                navigatorId = "root"
                            )
                        }
                    )
                }

                ShowroomDemoCard(title = "NavigateUp on the last entry of a graph") {
                    ShowroomParagraph(
                        "The graph below starts on screen a. With only that entry on its stack, NavigateUp is refused: " +
                            "nothing is popped and onFailure fires. After opening b there is an entry to return to, and onSuccess fires."
                    )
                    navigateUpLastEntryDemo()
                }
            }
        )
    }
}
