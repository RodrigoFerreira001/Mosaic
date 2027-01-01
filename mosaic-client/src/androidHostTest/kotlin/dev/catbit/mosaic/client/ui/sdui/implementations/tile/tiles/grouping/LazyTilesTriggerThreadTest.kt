package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping

import android.os.Looper
import androidx.compose.ui.test.ExperimentalTestApi
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.fixedStyle
import dev.catbit.mosaic.client.test.support.Recording
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.TilesEndpoint
import dev.catbit.mosaic.core.data.schemas.event.events.tiles.ReloadLazyTilesEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyTilesTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

/** Only on Android, where the tests run over a real main thread: a trigger fired from another one can arrive after the next. */
@OptIn(ExperimentalTestApi::class)
class LazyTilesTriggerThreadTest : PlatformUiTest() {

    private val endpoint = TilesEndpoint()

    private val lazyTiles = LazyTilesTileSchema(
        id = TILE, events = null, style = fixedStyle(200, 200), searchableTerms = null, visibility = TileSchema.Visibility.VISIBLE,
        placeholderTiles = persistentListOf(), failureTiles = persistentListOf(),
        url = "https://example.test/tiles", method = HttpMethod.GET, body = null, headers = null
    )

    @Test
    fun everyTriggerOfALoadComesFromTheMainThread() = tileScreenTest {
        val answers = given {
            additionalModule = endpoint.module
            mapOf(
                "OnLoadTilesSuccessEventTrigger" to { endpoint.answersWith() },
                "OnLoadTilesFailureEventTrigger" to { endpoint.server.json("this is no list of tiles") }
            )
        }

        forEachCase(answers) { (outcome, answer) ->
            val fired = given {
                show(lazyTiles.copy(isFailureState = true))
                answer()
                Recording<Pair<String, Boolean>>().also { fired ->
                    harness.onTileTriggered = { trigger ->
                        val name = trigger::class.simpleName.orEmpty()
                        if (name.startsWith("OnLoadTiles")) fired += name to (Looper.myLooper() == Looper.getMainLooper())
                    }
                }
            }

            whenever {
                run(ReloadLazyTilesEventSchema("reload", EventTriggers.onClick(), null, TILE))
                awaitUntil { fired.size == 2 }
            }

            then { assertEquals(listOf("OnLoadTilesStartEventTrigger" to true, outcome to true), fired.toList()) }
        }
    }
}
