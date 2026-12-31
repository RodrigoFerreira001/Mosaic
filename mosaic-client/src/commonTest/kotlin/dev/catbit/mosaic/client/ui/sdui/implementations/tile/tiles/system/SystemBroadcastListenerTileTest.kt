package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.system

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.ui.sdui.foundation.system_broadcast.SystemBroadcastChannel
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.REQUIRED
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.app_bars.decodeTile
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.Base
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.Gestures
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.isAContainer
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.place
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.sized
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.square
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.system.BroadcastToSystemEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.system.BroadcastToSystemEventSchema.BroadcastData
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.system.SystemBroadcastListenerTileSchema
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SystemBroadcastListenerTileTest : PlatformUiTest() {

    private val onCart = listener("cart", EventTriggers.onSystemBroadcast("cart"))
    private val onPush = listener("push", EventTriggers.onSystemBroadcast("push"))

    private fun hearing(base: Base = Base(listOf(square("i0", 20)), listOf(onCart, onPush), style = sized()), id: String = TILE) = SystemBroadcastListenerTileSchema(
        id = id, tiles = base.tiles.toPersistentList(), events = base.events.toPersistentList(), style = base.style,
        searchableTerms = null, visibility = base.visibility
    )

    private fun broadcast(id: String, data: Any): EventSchema =
        BroadcastToSystemEventSchema("broadcast", EventTriggers.onClick(), null, id, BroadcastData.Inline(data))

    @Test
    fun itIsAContainerThatFiresNoGesture() = tileScreenTest {
        isAContainer(Gestures.NONE, displays = false) { hearing(it) }
    }

    @Test
    fun itStacksItsChildren() = tileScreenTest {
        whenever { show(hearing(Base(listOf(square("i0", 20), square("i1", 40)), style = sized()))) }

        then { assertEquals(listOf("0,0 20x20", "0,0 40x40"), List(2) { place("i$it") }) }
    }

    @Test
    fun eachBroadcastFiresTheTriggerOfItsIdWithItsData() = tileScreenTest {
        given { show(hearing()) }

        whenever { run(broadcast("cart", mapOf("items" to 2)), broadcast("push", "hello"), broadcast("nobody", 1), broadcast("cart", false)) }

        then {
            assertEquals<List<Pair<String, Any?>>>(listOf("cart" to mapOf("items" to 2), "push" to "hello", "cart" to false), harness.received)
        }
    }

    @Test
    fun itHearsWhatTheHostAppPublishes() = tileScreenTest {
        given { show(hearing()) }

        whenever {
            CoroutineScope(Dispatchers.Main).launch { harness.screen.koin.get<SystemBroadcastChannel>().broadcast("push", "from the app") }
            awaitUntil { harness.received.isNotEmpty() }
        }

        then { assertEquals(listOf<Pair<String, Any?>>("push" to "from the app"), harness.received) }
    }

    @Test
    fun everyListenerHearsTheSameBroadcast() = tileScreenTest {
        val inner = given {
            hearing(Base(emptyList(), listOf(listener("inner", EventTriggers.onSystemBroadcast("cart"))), style = sized()), id = "inner tile")
        }

        val beside = given {
            hearing(Base(emptyList(), listOf(listener("beside", EventTriggers.onSystemBroadcast("cart"))), style = sized()), id = "beside tile")
        }

        given { show(column("root", hearing(Base(listOf(inner), listOf(onCart), style = sized())), beside)) }

        whenever { run(broadcast("cart", 1)) }

        then {
            assertEquals(setOf("cart", "inner", "beside"), harness.ran.toSet())
            assertEquals(3, harness.ran.size)
        }
    }

    @Test
    fun itOnlyHearsWhileItIsOnTheScreen() = tileScreenTest {
        fun TileScreen.heardWhile(visibility: String): List<String> {
            update("visibility" to visibility)
            harness.received.clear()
            run(broadcast("cart", visibility))
            return harness.ran
        }

        whenever { show(hearing()) }

        then {
            assertEquals(listOf("cart"), heardWhile("INVISIBLE"))
            assertEquals(emptyList(), heardWhile("GONE"))
            assertEquals(listOf("cart"), heardWhile("VISIBLE"), "and what was sent meanwhile is lost")
        }
    }

    @Test
    fun aPayloadWithOnlyTheRequiredFieldsIsShown() = tileScreenTest {
        val tile = given { decodeTile("""{"type":"SystemBroadcastListener",$REQUIRED,"tiles":[]}""") }

        given { assertEquals(hearing(Base(emptyList(), style = tile.style)).copy(events = null), tile) }

        whenever { show(tile) }

        then { node().assertExists() }
    }
}
