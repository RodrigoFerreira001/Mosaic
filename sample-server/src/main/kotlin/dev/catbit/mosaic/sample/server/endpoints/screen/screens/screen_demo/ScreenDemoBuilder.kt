package dev.catbit.mosaic.sample.server.endpoints.screen.screens.screen_demo

import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.editButton
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.editButtons
import dev.catbit.mosaic.sample.server.endpoints.screen.ScreenBuilder
import dev.catbit.mosaic.server.builder.event.builders.screen.ChangeScreenState
import dev.catbit.mosaic.server.builder.event.builders.screen.RefreshScreen
import dev.catbit.mosaic.server.builder.event.builders.screen.initialState
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium
import io.ktor.server.request.header
import io.ktor.server.request.httpMethod
import io.ktor.server.request.receiveText
import io.ktor.server.routing.RoutingCall
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter

const val SCREEN_DEMO_ID = "showroomScreenDemo"
const val SCREEN_BROKEN_ID = "showroomScreenBroken"

object ScreenDemoBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = screenId == SCREEN_DEMO_ID

    override suspend fun RoutingCall.build(): ScreenResponse {
        request.header("X-Demo-Delay-Ms")?.toLongOrNull()?.let { delay(it) }
        val method = request.httpMethod.value
        val arguments = request.queryParameters.entries()
            .sortedBy { it.key }
            .joinToString(", ") { (key, values) -> "$key=${values.joinToString("|")}" }
            .ifEmpty { "none" }
        val mode = request.header("X-Demo-Mode") ?: "none"
        val body = if (method == "GET") "none" else receiveText().ifBlank { "empty" }
        val time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS"))

        return Screen(id = SCREEN_DEMO_ID) {
            Column(style = { size(width = fillHorizontally(), height = wrapVertically()); padding(16) }) {
                SimpleText(text = "Fetched from the server", typography = typographyTitleMedium())
                SimpleText(id = "sd_time", text = "Fetched at $time", typography = typographyBodyMedium())
                SimpleText(id = "sd_method", text = "Method: $method", typography = typographyBodyMedium())
                SimpleText(id = "sd_arguments", text = "Query arguments: $arguments", typography = typographyBodyMedium())
                SimpleText(id = "sd_header", text = "Header X-Demo-Mode: $mode", typography = typographyBodyMedium())
                SimpleText(id = "sd_body", text = "Body: $body", typography = typographyBodyMedium())
                editButtons {
                    editButton("Refresh") {
                        RefreshScreen(trigger = EventTriggers.onClick(), headers = mapOf("X-Demo-Delay-Ms" to "1000"))
                    }
                    editButton("Back to initial", tonal = false) {
                        ChangeScreenState(trigger = EventTriggers.onClick(), state = initialState())
                    }
                }
            }
        }
    }
}

object ScreenBrokenBuilder : ScreenBuilder {

    override fun canBuild(screenId: String) = screenId == SCREEN_BROKEN_ID

    override suspend fun RoutingCall.build(): ScreenResponse = error("The sample server fails this screen on purpose")
}
