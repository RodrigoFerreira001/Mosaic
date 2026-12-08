package dev.catbit.mosaic.client.ui.modifiers

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.DefaultShadowColor
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.core.data.schemas.tile.style.ShadowSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema

internal fun Modifier.styleTransforms(style: StyleSchema): Modifier {
    val alpha = style.alpha?.coerceIn(0f, 1f)
    val rotate = style.rotate
    val scale = style.scale
    val translate = style.translate
    if (alpha == null && rotate == null && scale == null && translate == null) return this
    return graphicsLayer {
        if (alpha != null) this.alpha = alpha
        if (rotate != null) rotationZ = rotate
        if (scale != null) {
            scaleX = scale.x
            scaleY = scale.y ?: scale.x
        }
        if (translate != null) {
            translationX = translate.x.dp.toPx()
            translationY = translate.y.dp.toPx()
        }
    }
}

@Composable
internal fun Modifier.styleShadow(style: StyleSchema): Modifier {
    val shadow: ShadowSchema = style.shadow ?: return this
    val elevation: Dp = shadow.elevation.toDp()
    val shape = shadow.shape?.toComposeShape() ?: style.clip?.shape?.toComposeShape() ?: RectangleShape
    return shadow(
        elevation = elevation,
        shape = shape,
        clip = shadow.clip ?: (elevation > 0.dp),
        ambientColor = shadow.ambientColor?.toComposeColor() ?: DefaultShadowColor,
        spotColor = shadow.spotColor?.toComposeColor() ?: DefaultShadowColor
    )
}

internal fun Modifier.styleZIndex(style: StyleSchema): Modifier = style.zIndex?.let { zIndex(it) } ?: this
