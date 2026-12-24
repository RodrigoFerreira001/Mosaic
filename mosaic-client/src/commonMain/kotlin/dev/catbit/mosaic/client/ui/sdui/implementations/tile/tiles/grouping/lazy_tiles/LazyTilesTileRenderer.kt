package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.lazy_tiles

import kotlinx.coroutines.ensureActive
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.visible
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.domain.send_request.SendNetworkRequestUseCase
import dev.catbit.mosaic.client.extensions.toKtorHttpMethod
import dev.catbit.mosaic.client.extensions.OnDisplayEffect
import dev.catbit.mosaic.client.logger.MosaicLogger
import dev.catbit.mosaic.client.ui.effects.SingleEffect
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.LazyTilesTileSchema
import dev.catbit.mosaic.core.domain.base.IO
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import io.ktor.client.call.body
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.builtins.ListSerializer
import org.koin.compose.koinInject

object LazyTilesTileRenderer : TileRenderer<LazyTilesTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: LazyTilesTileSchema,
    ) {

        OnDisplayEffect()

        val sendNetworkRequestUseCase = koinInject<SendNetworkRequestUseCase>()
        val mosaicSerializer = koinInject<MosaicSerializer>()
        val mosaicLogger = koinInject<MosaicLogger>()

        with(tileSchema) {
            var outcome by remember { mutableStateOf<LoadOutcome?>(null) }

            LaunchedEffect(outcome, tiles != null, isFailureState) {
                when (val current = outcome) {
                    LoadOutcome.Success -> if (tiles != null) {
                        outcome = null
                        triggerEvent(EventTriggers.onLoadTilesSuccess())
                    }

                    is LoadOutcome.Failure -> if (isFailureState) {
                        outcome = null
                        triggerEvent(EventTriggers.onLoadTilesFailure(), data = current.cause)
                    }

                    null -> Unit
                }
            }

            Column(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style)
            ) {
                ProvideParentScope(columnScope = this) {
                    tiles?.let { RenderChildren(it) } ?: run {
                        if (isFailureState) {
                            RenderChildren(failureTiles)
                        } else {
                            SingleEffect {
                                withContext(Dispatchers.IO) {
                                    triggerEvent(EventTriggers.onLoadTilesStart())
                                    try {
                                        val response = sendNetworkRequestUseCase(
                                            SendNetworkRequestUseCase.Params(
                                                url = url,
                                                httpMethod = method.toKtorHttpMethod(),
                                                headers = headers,
                                                body = body
                                            )
                                        ).getOrThrow()
                                        val loadedTiles = mosaicSerializer.decodeFromJsonElement(
                                            deserializer = ListSerializer(PolymorphicSerializer(TileSchema::class)),
                                            element = response.body()
                                        )
                                        outcome = LoadOutcome.Success
                                        dispatchEvent(LazyTilesTileEvents.OnTilesLoadedSuccessfully(tiles = loadedTiles))
                                    } catch (e: Throwable) {
                                        ensureActive()
                                        mosaicLogger.error("LazyTilesTileRenderer: ${e.stackTraceToString()}")
                                        outcome = LoadOutcome.Failure(e)
                                        dispatchEvent(LazyTilesTileEvents.OnTilesLoadFailure)
                                    }
                                }
                            }

                            RenderChildren(placeholderTiles)
                        }
                    }
                }
            }
        }
    }

    private sealed interface LoadOutcome {
        data object Success : LoadOutcome
        class Failure(val cause: Throwable) : LoadOutcome
    }
}
