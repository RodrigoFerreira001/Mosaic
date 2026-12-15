package dev.catbit.mosaic.sample.server.endpoints.screen.screens.style

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DOC_ENTRY_BASIS
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.HubTone
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubCards
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubScaffold
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubTitle
import dev.catbit.mosaic.sample.server.endpoints.screen.ScreenBuilder
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDocHub
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.docs.styleHubGroups
import io.ktor.server.routing.RoutingCall

object StyleScreenBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = screenId == "style"

    override suspend fun RoutingCall.build() = Screen(id = "style") {
        ShowroomHubScaffold(id = "style_screen_root") {
            ShowroomHubHero(
                eyebrow = "Reference",
                iconName = "palette",
                title = "Style",
                text = "Every tile takes a style block: size, spacing, position, fill, shape, effects and insets. Each topic has its own page: " +
                    "the idea, a live demo, what goes wrong and the code. The recipes combine them.",
            )
            ShowroomDocHub(styleHubGroups)
        }
    }
}
