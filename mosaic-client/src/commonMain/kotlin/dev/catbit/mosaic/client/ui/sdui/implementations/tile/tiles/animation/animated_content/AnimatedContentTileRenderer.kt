package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation.animated_content

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.visible
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.OnDisplayEffect
import dev.catbit.mosaic.client.extensions.onClick
import dev.catbit.mosaic.client.extensions.onLongPress
import dev.catbit.mosaic.client.extensions.toCombinedEnterTransition
import dev.catbit.mosaic.client.extensions.toCombinedExitTransition
import dev.catbit.mosaic.client.extensions.toSizeTransform
import dev.catbit.mosaic.client.logger.MosaicLogger
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.animation.ObserveTransitionTriggers
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedContentTileSchema
import org.koin.compose.koinInject

object AnimatedContentTileRenderer : TileRenderer<AnimatedContentTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: AnimatedContentTileSchema
    ) {

        OnDisplayEffect()

        with(tileSchema) {
            val logger = koinInject<MosaicLogger>()
            val state = remember(id) { MutableTransitionState(currentKey) }
            state.targetState = currentKey

            val sink by rememberUpdatedState(this@Render)
            ObserveTransitionTriggers(
                state = state,
                onStart = { sink.triggerEvent(EventTriggers.onAnimationStart()) },
                onEnd = { sink.triggerEvent(EventTriggers.onAnimationEnd()) },
                onCancel = { sink.triggerEvent(EventTriggers.onAnimationCancel()) },
            )

            val swap = rememberTransition(state)

            Box(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(
                        style = style,
                        onClick = onClick(events),
                        onLongClick = onLongPress(events)
                    )
            ) {
                swap.AnimatedContent(
                    transitionSpec = {
                        (transition.enter.toCombinedEnterTransition() togetherWith transition.exit.toCombinedExitTransition())
                            .using(animateSize?.toSizeTransform() ?: (null as SizeTransform?))
                    }
                ) { key ->
                    val entry = contents.firstOrNull { it.key == key }
                    if (entry == null) {
                        LaunchedEffect(key) { logger.warn("AnimatedContentTileRenderer: no entry for key '$key' in tile '$id'") }
                    } else {
                        CompositionLocalProvider(LocalBoxScope provides null) {
                            RenderChildren(entry.tiles)
                        }
                    }
                }
            }
        }
    }
}
