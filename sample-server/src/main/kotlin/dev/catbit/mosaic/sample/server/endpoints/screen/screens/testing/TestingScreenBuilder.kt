package dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDocHub
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubHero
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomHubScaffold
import dev.catbit.mosaic.sample.server.endpoints.screen.ScreenBuilder
import dev.catbit.mosaic.server.builder.screen.Screen
import io.ktor.server.routing.RoutingCall

object TestingScreenBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = screenId == "testing"

    override suspend fun RoutingCall.build() = Screen(id = "testing") {
        ShowroomHubScaffold(id = "testing_screen_root") {
            ShowroomHubHero(
                eyebrow = "Testing guide",
                iconName = "science",
                title = "Testing",
                text = "mosaic-server-test runs the real Mosaic client offscreen in a JVM unit test, against your backend in memory. " +
                    "These pages document every part of it a test uses, with the code that uses it and what it reports. " +
                    "Nothing here runs a test: every sample is compiled and run by the sample server's own tests.",
            )
            ShowroomDocHub(testingHubGroups)
        }
    }
}
