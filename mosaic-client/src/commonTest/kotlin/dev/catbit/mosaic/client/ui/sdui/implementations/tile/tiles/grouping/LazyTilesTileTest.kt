package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import kotlin.test.assertNotNull
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.CheckboxTileSchema
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.TilesEndpoint
import dev.catbit.mosaic.client.test.support.bodyText
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.ReloadLazyTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.UpdateTilesEventSchema.Update
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyTilesTileSchema
import dev.catbit.mosaic.test.TestCase
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CompletableDeferred
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class LazyTilesTileTest : PlatformUiTest() {

    private val endpoint = TilesEndpoint()

    @Test
    fun itAsksForItsTilesOnceAndPutsThemInItsPlace() = lazyTilesTest {
        whenever {
            endpoint.answersWith(square("a"), square("b"))
            show(lazyTiles(body = mapOf("page" to 1), headers = mapOf("X-Shelf" to "books")))
            awaitUntil { "loaded" in fired() }
        }

        then {
            assertEquals("0,0 50x50", place("a"))
            assertEquals("0,50 50x50", place("b"))
            node("placeholder").assertDoesNotExist()
            assertEquals(listOf("started", "loaded"), fired())
            with(endpoint.server.requests.single()) {
                assertEquals("https://example.test/tiles", url.toString())
                assertEquals("POST", method.value)
                assertEquals("books", headers["X-Shelf"])
                assertEquals("""{"page":1}""", bodyText)
            }
        }
    }

    @Test
    fun itShowsThePlaceholderWhileLoading() = lazyTilesTest {
        val answer = given { CompletableDeferred<Unit>() }

        given {
            endpoint.server.answer = {
                answer.await()
                respond("[]", headers = headersOf("Content-Type", "application/json"))
            }
            show(lazyTiles())
            awaitUntil { endpoint.server.requests.isNotEmpty() }
            node("placeholder").assertExists()
            assertEquals(listOf("started"), fired())
        }

        whenever {
            answer.complete(Unit)
            awaitUntil { "loaded" in fired() }
        }

        then { node("placeholder").assertDoesNotExist() }
    }

    @Test
    fun theLoadedTilesAlreadyExistWhenOnLoadTilesSuccessFires() = lazyTilesTest {
        whenever {
            endpoint.answersWith(square("a"), square("b"))
            show(lazyTiles(UpdateTilesEventSchema(
                "hide", EventTriggers.onLoadTilesSuccess(), outcomes().toPersistentList(),
                persistentListOf(Update("a", Update.UpdateData.Inline(mapOf("visibility" to "GONE"))))
            )))
            awaitUntil { harness.received.size == 3 }
        }

        then {
            assertEquals(listOf("started", "loaded", "onSuccess"), fired().sortedBy { listOf("started", "loaded", "onSuccess").indexOf(it) })
            node("a").assertDoesNotExist()
            assertEquals("0,0 50x50", place("b"))
        }
    }

    @Test
    fun aFailedRequestShowsTheFailureTilesAndFiresWithTheCause() = lazyTilesTest {
        forEachCase(mapOf<String, () -> Unit>(
            "no network" to { endpoint.server.answer = { error("no network") } },
            "not a list of tiles" to { endpoint.server.json("this is no list of tiles") },
        )) { (name, fail) ->
            given { fail() }

            whenever {
                show(lazyTiles())
                awaitUntil { "failed" in fired() }
            }

            then {
                node("failure").assertExists()
                node("placeholder").assertDoesNotExist()
                assertEquals(listOf("started", "failed"), fired(), name)
                assertIs<Throwable>(harness.received.last().second, name)
            }
        }
    }

    @Test
    fun aReloadFromOnLoadTilesFailureAsksAgain() = lazyTilesTest {
        var failures = 0

        whenever {
            endpoint.server.answer = {
                if (failures++ < 3) respond("busy", HttpStatusCode.OK)
                else respond("[]", headers = headersOf("Content-Type", "application/json"))
            }
            show(lazyTiles(ReloadLazyTilesEventSchema("retry", EventTriggers.onLoadTilesFailure(), null, TILE)))
            awaitUntil { "loaded" in fired() }
        }

        then {
            assertEquals(4, endpoint.server.requests.size)
            assertEquals(List(3) { listOf("started", "failed") }.flatten() + listOf("started", "loaded"), fired())
            node("failure").assertDoesNotExist()
        }
    }

    @Test
    fun aReloadReplacesWhatWasLoaded() = lazyTilesTest {
        given {
            endpoint.answersWith(square("a"))
            show(lazyTiles())
            awaitUntil { "loaded" in fired() }
        }

        forEachCase(List(3) { it }) { round ->
            whenever {
                endpoint.answersWith(square("new$round"))
                run(ReloadLazyTilesEventSchema("reload", EventTriggers.onClick(), null, TILE))
                awaitUntil { fired().count { it == "loaded" } == round + 2 }
            }

            then {
                node("new$round").assertExists()
                node("a").assertDoesNotExist()
            }
        }
    }

    @Test
    fun leavingWhileLoadingIsNotAFailure() = lazyTilesTest {
        val answer = given { CompletableDeferred<Unit>() }

        given {
            endpoint.server.answer = {
                answer.await()
                respond("[]", headers = headersOf("Content-Type", "application/json"))
            }
            show(lazyTiles())
            awaitUntil { endpoint.server.requests.isNotEmpty() }
            update("visibility" to "GONE")
            answer.complete(Unit)
            waitForIdle()
            assertEquals(listOf("started"), fired())
        }

        whenever {
            update("visibility" to "VISIBLE")
            awaitUntil { "loaded" in fired() }
        }

        then { assertEquals(listOf("started", "started", "loaded"), fired()) }
    }

    @Test
    fun tilesTheServerAlreadySentAreNotRequested() = lazyTilesTest {
        given {
            show(lazyTiles().copy(tiles = persistentListOf(square("a"))))
            node("a").assertExists()
        }

        whenever { show(lazyTiles().copy(isFailureState = true)) }

        then {
            node("failure").assertExists()
            assertEquals(emptyList(), harness.received)
            assertEquals(0, endpoint.server.requests.size)
        }
    }

    @Test
    fun anEventReachesTheTilesTheServerAlreadySentAndKeepsThem() = lazyTilesTest {
        given { show(lazyTiles().copy(tiles = persistentListOf(checkbox("sent"), checkbox("other")))) }

        whenever { update("checked" to true, id = "sent") }

        then {
            val tiles = assertNotNull((harness.screen.find(TILE) as LazyTilesTileSchema).tiles)
            assertEquals(listOf("sent" to true, "other" to false), tiles.map { it.id to (it as CheckboxTileSchema).checked })
            assertEquals(0, endpoint.server.requests.size)
        }
    }

    @Test
    fun itStacksItsTilesInAColumnTheyCanShareTheHeightOf() = lazyTilesTest {
        val rest = given {
            inBox(id = "rest", style = StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Fixed(10), SizeSchema.Behavior.Vertical.Weight(1f))))
        }

        whenever { show(lazyTiles().copy(tiles = persistentListOf(square("a"), rest))) }

        then { assertEquals("0,50 10x150", place("rest")) }
    }

    private fun TileScreen.fired() = harness.received.map { it.first }

    private fun lazyTilesTest(block: suspend TestCase<TileScreen>.() -> Unit) = tileScreenTest {
        given { additionalModule = endpoint.module }
        block()
    }

    private fun lazyTiles(vararg events: EventSchema, body: Map<String, Any>? = null, headers: Map<String, String>? = null) = LazyTilesTileSchema(
        id = TILE, events = (listOf(
            listener("started", EventTriggers.onLoadTilesStart()),
            listener("loaded", EventTriggers.onLoadTilesSuccess()),
            listener("failed", EventTriggers.onLoadTilesFailure())
        ) + events).toPersistentList(),
        style = fixedStyle(200, 200), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        placeholderTiles = persistentListOf(square("placeholder")), failureTiles = persistentListOf(square("failure")),
        url = "https://example.test/tiles", method = if (body == null) HttpMethod.GET else HttpMethod.POST, body = body, headers = headers
    )
}
