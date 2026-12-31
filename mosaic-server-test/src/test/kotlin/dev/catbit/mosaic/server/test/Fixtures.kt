package dev.catbit.mosaic.server.test

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.server.builder.graph.Graph
import dev.catbit.mosaic.server.builder.screen.Screen
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing

internal val json = MosaicSerializer().json

internal fun graphOf(vararg screens: String, configure: dev.catbit.mosaic.server.builder.graph.GraphEntryBuilderScope.() -> Unit = { screens.forEach { entry(it) } }): GraphResponse =
    Graph(startEntryId = screens.first(), entries = configure)

internal fun screenOf(id: String, tiles: TileSchemaBuilderScope.() -> Unit): ScreenResponse =
    Screen(id = id) { Column(id = "${id}_root", tiles = tiles) }

internal fun request(method: String, path: String, body: String? = null) = TestRequest(
    method = method,
    path = path,
    query = emptyMap(),
    headers = emptyMap(),
    body = body?.encodeToByteArray()
)

internal fun ktorModuleOf(graph: GraphResponse, screens: Map<String, ScreenResponse>): Application.() -> Unit = {
    install(ContentNegotiation) { json(json) }
    routing {
        get("/initialGraph") { call.respond(graph) }
        get("/version") { call.respond(dev.catbit.mosaic.core.data.responses.version.VersionResponse(1)) }
        get("/screens/{id}") {
            screens[call.parameters["id"]]?.let { call.respond(it) } ?: call.respond(HttpStatusCode.NotFound)
        }
        post("/screens/{id}") {
            screens[call.parameters["id"]]?.let { call.respond(it) } ?: call.respond(HttpStatusCode.NotFound)
        }
    }
}

/** Runs [block] as a [TestCase] whose phases run on a [mosaicTest] session. */
internal fun mosaicTestCase(
    server: MosaicTestServer,
    device: DeviceProfile = DeviceProfile.phone(),
    network: NetworkProfile = NetworkProfile.wifi,
    resources: DeviceResources = DeviceResources(),
    options: MosaicTestOptions = MosaicTestOptions(),
    block: TestCase<MosaicTestSession>.() -> Unit
) = mosaicTest(server, device, network, resources, options) { testCase(this) { block() } }

/** Runs [block] as a [TestCase] whose phases run on a Compose UI test. */
@OptIn(ExperimentalTestApi::class)
internal fun composeTestCase(block: suspend TestCase<ComposeUiTest>.() -> Unit) = runComposeUiTest { testCase(this) { block() } }
