package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.screen

import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.FakeServer
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.core.data.responses.screen.ScreenResponse
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.TestCase
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.test.TestScope

/** Runs [block] on a screen over the real storage, with the global Koin context, whose server is [FakeServer]. */
fun screenTest(
    navigationData: Map<String, Any>? = null,
    block: suspend TestCase<TestScope>.(EventHarness, FakeServer) -> Unit
) = run {
    val server = FakeServer()
    eventTest(storage = true, additionalModule = server.module, navigationData = navigationData) { harness -> block(harness, server) }
}

/** Makes [server] answer every request with the screen `home` holding [tiles]. */
fun EventHarness.serve(server: FakeServer, vararg tiles: TileSchema, ttl: String? = null) = server.json(
    screen.koin.get<MosaicSerializer>().encodeToString(
        ScreenResponse(id = "home", tiles = tiles.toList().toPersistentList(), navigationDrawerTiles = null, events = null, ttl = ttl)
    )
)

val EventHarness.rootTileIds get() = screen.root.tiles.map { it.id }
