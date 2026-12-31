package dev.catbit.mosaic.sample.server

import dev.catbit.mosaic.sample.client.sdui.tiles.code.code_viewer.CodeViewerTileDefinition
import dev.catbit.mosaic.sample.client.sdui.tiles.navigation.adaptive_navigation.AdaptiveNavigationTileDefinition
import dev.catbit.mosaic.sample.client.sdui.triggers.OnAdaptiveNavigationItemClickEventTriggerDefinition
import dev.catbit.mosaic.server.test.DeviceProfile
import dev.catbit.mosaic.server.test.MosaicTestOptions
import dev.catbit.mosaic.server.test.MosaicTestSession
import dev.catbit.mosaic.server.test.NetworkProfile
import dev.catbit.mosaic.server.test.ktorServer
import dev.catbit.mosaic.server.test.mosaicTest
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase
import io.ktor.server.application.Application

/** Runs [block] as a [TestCase] whose phases run on a session of the showroom. */
internal fun sampleTest(
    network: NetworkProfile = NetworkProfile.wifi,
    device: DeviceProfile = DeviceProfile.phone(),
    initialDeepLink: String? = null,
    block: TestCase<MosaicTestSession>.() -> Unit
) = mosaicTest(
    server = ktorServer(Application::module),
    device = device,
    network = network,
    options = MosaicTestOptions(
        tileDefinitions = listOf(AdaptiveNavigationTileDefinition, CodeViewerTileDefinition),
        eventTriggerDefinitions = listOf(OnAdaptiveNavigationItemClickEventTriggerDefinition),
        initialDeepLink = initialDeepLink,
        idleTimeoutMillis = 60_000
    )
) { testCase(this) { block() } }
