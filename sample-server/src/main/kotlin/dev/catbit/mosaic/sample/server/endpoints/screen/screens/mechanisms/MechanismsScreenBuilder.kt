package dev.catbit.mosaic.sample.server.endpoints.screen.screens.mechanisms

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocAction
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocEntry
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocExample
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocGroup
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomRelation
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomCalloutKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDocHub
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubHero
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.docs.mechanismHubGroups
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubScaffold
import dev.catbit.mosaic.sample.server.endpoints.screen.ScreenBuilder
import dev.catbit.mosaic.server.builder.screen.Screen
import io.ktor.server.routing.RoutingCall

private val plain = CodeViewerTileSchema.Language.DEFAULT

private val dataGroup = DocGroup(
    iconName = "database",
    title = "Data",
    description = "Where values live, how long they live, and how they move between screens and events.",
    entries = dataMechanismEntries()
)

private val eventsGroup = DocGroup(
    iconName = "bolt",
    title = "Events",
    description = "How a chain of events runs, what each one receives, and in which order things finish.",
    entries = eventsMechanismEntries()
)

private val tilesGroup = DocGroup(
    iconName = "widgets",
    title = "Tiles",
    description = "How a tile is rendered, edited, sized and coordinated with the rest of the tree.",
    entries = tilesMechanismEntries()
)

private val navigationGroup = DocGroup(
    iconName = "explore",
    title = "Navigation",
    description = "Back stacks, deep links, browser history and what survives a restart.",
    entries = navigationMechanismEntries()
)

private val overlaysGroup = DocGroup(
    iconName = "layers",
    title = "Overlays",
    description = "Dialogs, bottom sheets and snackbars: how they stack, animate and get their look.",
    entries = overlaysMechanismEntries()
)

private val serverGroup = DocGroup(
    iconName = "code",
    title = "Server and DSL",
    description = "What happens on the backend while a screen is being built.",
    entries = serverMechanismEntries()
)

private val infraGroup = DocGroup(
    iconName = "settings",
    title = "Infrastructure",
    description = "The plumbing a host app configures once and then forgets.",
    entries = infraMechanismEntries()
)

val mechanismGroups = listOf(dataGroup, eventsGroup, tilesGroup, navigationGroup, overlaysGroup, serverGroup, infraGroup)

object MechanismsScreenBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = screenId == "mechanisms"

    override suspend fun RoutingCall.build() = Screen(id = "mechanisms") {
        ShowroomHubScaffold(id = "mechanisms_screen_root") {
            ShowroomHubHero(
                eyebrow = "Runtime reference",
                iconName = "hub",
                title = "Mechanisms",
                text = "Underneath the tiles and events DSL are named classes and unwritten conventions that explain how " +
                    "data flows and how the tile tree changes. Each mechanism has its own page, written from the real code.",
            )
            ShowroomDocHub(mechanismHubGroups)
        }
    }
}
