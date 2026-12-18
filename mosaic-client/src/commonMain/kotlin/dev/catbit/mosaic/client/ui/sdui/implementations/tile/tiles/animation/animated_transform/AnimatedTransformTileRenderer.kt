package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.animation.animated_transform

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.visible
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.OnDisplayEffect
import dev.catbit.mosaic.client.extensions.observeScreenTileBroadcastChannel
import dev.catbit.mosaic.client.extensions.onClick
import dev.catbit.mosaic.client.extensions.onLongPress
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.animation.AnimationController
import dev.catbit.mosaic.client.ui.sdui.foundation.animation.AnimationScreenTilesBroadcastData
import dev.catbit.mosaic.client.ui.sdui.foundation.animation.resolveTransform
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.animation.AnimatedTransformTileSchema

object AnimatedTransformTileRenderer : TileRenderer<AnimatedTransformTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: AnimatedTransformTileSchema
    ) {

        OnDisplayEffect()

        with(tileSchema) {
            val scope = rememberCoroutineScope()
            val fire by rememberUpdatedState<(EventTrigger, Any?) -> Unit> { trigger, data -> triggerEvent(trigger, data) }
            val config = AnimationController.Config(
                spec = spec,
                iterations = iterations,
                direction = direction,
                delayMillis = delayMillis
            )
            val controller = remember(id) {
                AnimationController(
                    scope = scope,
                    config = config,
                    onStart = { fire(EventTriggers.onAnimationStart(), null) },
                    onRepeat = { iteration -> fire(EventTriggers.onAnimationRepeat(), iteration) },
                    onEnd = { fire(EventTriggers.onAnimationEnd(), null) },
                    onCancel = { fire(EventTriggers.onAnimationCancel(), null) },
                )
            }
            SideEffect { controller.config = config }

            DisposableEffect(controller) {
                onDispose { controller.dispose() }
            }

            LaunchedEffect(controller) {
                if (autoPlay) controller.play()
            }

            observeScreenTileBroadcastChannel<AnimationScreenTilesBroadcastData> { data ->
                when (data) {
                    is AnimationScreenTilesBroadcastData.Play ->
                        controller.play(fromStart = data.fromStart, reverse = data.reverse, speed = data.speed)

                    is AnimationScreenTilesBroadcastData.Pause -> controller.pause()
                    is AnimationScreenTilesBroadcastData.Resume -> controller.resume()
                    is AnimationScreenTilesBroadcastData.Stop -> controller.stop(reset = data.reset)
                    is AnimationScreenTilesBroadcastData.Seek -> controller.seek(data.fraction)
                }
            }

            Box(
                modifier = Modifier
                    .graphicsLayer {
                        val frame = resolveTransform(from, to, keyframes, controller.progress)
                        transformOrigin = TransformOrigin(transformOriginX, transformOriginY)
                        frame.alpha?.let { alpha = it.coerceIn(0f, 1f) }
                        frame.rotationX?.let { rotationX = it }
                        frame.rotationY?.let { rotationY = it }
                        frame.rotationZ?.let { rotationZ = it }
                        frame.scaleX?.let { scaleX = it }
                        frame.scaleY?.let { scaleY = it }
                        frame.translationX?.let { translationX = it * density }
                        frame.translationY?.let { translationY = it * density }
                    }
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(
                        style = style,
                        onClick = onClick(events),
                        onLongClick = onLongPress(events)
                    )
            ) {
                CompositionLocalProvider(LocalBoxScope provides this) {
                    RenderChildren(tiles)
                }
            }
        }
    }
}
