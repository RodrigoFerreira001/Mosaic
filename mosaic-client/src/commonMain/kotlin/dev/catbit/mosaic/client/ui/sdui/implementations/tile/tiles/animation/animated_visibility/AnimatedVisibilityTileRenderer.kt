package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation.animated_visibility

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.visible
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.OnDisplayEffect
import dev.catbit.mosaic.client.extensions.observeScreenTileBroadcastChannel
import dev.catbit.mosaic.client.extensions.onClick
import dev.catbit.mosaic.client.extensions.onLongPress
import dev.catbit.mosaic.client.extensions.toCombinedEnterTransition
import dev.catbit.mosaic.client.extensions.toCombinedExitTransition
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.animation.AnimationScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.animation.ObserveTransitionTriggers
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedVisibilityTileSchema

object AnimatedVisibilityTileRenderer : TileRenderer<AnimatedVisibilityTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: AnimatedVisibilityTileSchema
    ) {

        OnDisplayEffect()

        with(tileSchema) {
            var shown by remember(id) { mutableStateOf(visible) }
            LaunchedEffect(visible) { shown = visible }

            observeScreenTileBroadcastChannel<AnimationScreenTilesBroadcastData> { data ->
                if (data is AnimationScreenTilesBroadcastData.Play) shown = !data.reverse
            }

            val state = remember(id) { MutableTransitionState(shown) }
            state.targetState = shown

            val currentTriggerSink by rememberUpdatedState(this@Render)
            ObserveTransitionTriggers(
                state = state,
                onStart = { currentTriggerSink.triggerEvent(EventTriggers.onAnimationStart()) },
                onEnd = { currentTriggerSink.triggerEvent(EventTriggers.onAnimationEnd()) },
                onCancel = { currentTriggerSink.triggerEvent(EventTriggers.onAnimationCancel()) },
            )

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
                AnimatedVisibility(
                    visibleState = state,
                    enter = enter.toCombinedEnterTransition(animateSize),
                    exit = exit.toCombinedExitTransition(animateSize),
                ) {
                    CompositionLocalProvider(LocalBoxScope provides null) {
                        RenderChildren(tiles)
                    }
                }
            }
        }
    }
}
