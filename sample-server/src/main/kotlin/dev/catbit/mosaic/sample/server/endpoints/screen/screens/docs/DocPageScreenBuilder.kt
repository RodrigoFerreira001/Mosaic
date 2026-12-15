package dev.catbit.mosaic.sample.server.endpoints.screen.screens.docs

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomNavigation
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDocPageContent
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubScaffold
import dev.catbit.mosaic.sample.server.endpoints.screen.ScreenBuilder
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateUp
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.app_bars.TopAppBar
import dev.catbit.mosaic.server.builder.tile.builders.buttons.IconButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import io.ktor.server.routing.RoutingCall

object DocPageScreenBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = ShowroomNavigation.baseOf(screenId) == "docPage"

    override suspend fun RoutingCall.build(): ScreenResponse =
        ShowroomNavigation.building(pathParameters["screenId"].orEmpty()) { buildScreen() }

    private fun RoutingCall.buildScreen(): ScreenResponse {
        val page = docPagesById[request.queryParameters["page"]]
        return Screen(id = "docPage") {
            Column(style = { size(width = fillHorizontally(), height = fillVertically()) }) {
                TopAppBar(
                    style = { size(width = fillHorizontally()) },
                    navigationIcon = {
                        IconButton(
                            icon = icon("arrow_back"),
                            events = { NavigateUp(trigger = EventTriggers.onClick(), navigatorId = "root") }
                        )
                    },
                    title = { SimpleText(text = page?.title ?: "Not found") }
                )
                ShowroomHubScaffold(id = "doc_page_root") {
                    if (page != null) ShowroomDocPageContent(page) else SimpleText(text = "This page does not exist.")
                }
            }
        }
    }
}
