package dev.catbit.mosaic.sample.server.endpoints.screen

import dev.catbit.mosaic.sample.server.endpoints.screen.screens.about.AboutScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.event_details.EventDetailsScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.events.EventsScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.extend.ExtendScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.get_started.GetStartedScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.home.HomeScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.mechanisms.MechanismsScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.navigation_lab.NavigationLabScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.overlay_drawer_demo.OverlayDrawerDemoScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.pagination_sample.PaginationSampleScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.screen_demo.ScreenBrokenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.screen_demo.ScreenDemoBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.docs.DocPageScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.style.StyleScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailsScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.TestingScreenBuilder
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tiles.TilesScreenBuilder
import dev.catbit.mosaic.sample.server.exceptions.UnknownScreenException
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.RoutingCall
import io.ktor.server.routing.get
import io.ktor.server.routing.post

private val screenBuilderManager = ScreenBuilderManager(
    builders = listOf(
        HomeScreenBuilder,
        AboutScreenBuilder,
        StyleScreenBuilder,
        DocPageScreenBuilder,
        TilesScreenBuilder,
        EventsScreenBuilder,
        EventDetailsScreenBuilder,
        TileDetailsScreenBuilder,
        GetStartedScreenBuilder,
        ExtendScreenBuilder,
        MechanismsScreenBuilder,
        TestingScreenBuilder,
        PaginationSampleScreenBuilder,
        NavigationLabScreenBuilder,
        OverlayDrawerDemoScreenBuilder,
        ScreenDemoBuilder,
        ScreenBrokenBuilder,
    )
)

fun Route.screen() {
    get("screens/{screenId}") { respondScreen(call) }
    post("screens/{screenId}") { respondScreen(call) }
}

private suspend fun respondScreen(call: RoutingCall) {
    val screenId = call.pathParameters["screenId"] ?: return

    try {
        call.respond(
            with(screenBuilderManager) {
                call.build(screenId)
            }
        )
    } catch (_: UnknownScreenException) {
        call.respond(HttpStatusCode.NotFound)
    }
}
