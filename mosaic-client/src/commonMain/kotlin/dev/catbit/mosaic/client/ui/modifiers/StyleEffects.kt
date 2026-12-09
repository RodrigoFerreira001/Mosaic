package dev.catbit.mosaic.client.ui.modifiers

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.DefaultShadowColor
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurEdgeTreatmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurRadiusSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BlurStopSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.OffsetSchema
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

private const val MIN_BLUR_STOPS = 2
private const val MAX_BLUR_STOPS = 16

@Composable
internal fun Modifier.styleBlur(style: StyleSchema): Modifier {
    val blur = style.blur ?: return this
    val edgeTreatment = when (val edge = blur.edgeTreatment) {
        null, BlurEdgeTreatmentSchema.Rectangle -> BlurredEdgeTreatment.Rectangle
        BlurEdgeTreatmentSchema.Unbounded -> BlurredEdgeTreatment.Unbounded
        is BlurEdgeTreatmentSchema.Shape -> BlurredEdgeTreatment(edge.shape.toComposeShape())
    }
    return when (val radius = blur.radius) {
        is BlurRadiusSchema.Uniform -> uniformBlur(radius, edgeTreatment)
        is BlurRadiusSchema.VerticalGradient -> gradientBlur(radius.stops, edgeTreatment) { stops, _ ->
            BlurRadiusSpec.verticalGradient(stops)
        }
        is BlurRadiusSchema.HorizontalGradient -> gradientBlur(radius.stops, edgeTreatment) { stops, _ ->
            BlurRadiusSpec.horizontalGradient(stops)
        }
        is BlurRadiusSchema.LinearGradient -> gradientBlur(radius.stops, edgeTreatment) { stops, size ->
            BlurRadiusSpec.linearGradient(
                start = radius.start.toDpOffset(fallback = DpOffset.Zero),
                end = (radius.end ?: OffsetSchema.Infinite).toDpOffset(fallback = DpOffset(size.width, size.height)),
                stops = stops
            )
        }
        is BlurRadiusSchema.RadialGradient -> gradientBlur(radius.stops, edgeTreatment) { stops, size ->
            BlurRadiusSpec.radialGradient(
                stops = stops,
                center = (radius.center ?: OffsetSchema.Infinite).toDpOffset(fallback = DpOffset(size.width / 2, size.height / 2)),
                fallOffRadius = radius.fallOffRadius?.coerceAtLeast(0)?.dp ?: (maxOf(size.width, size.height) / 2)
            )
        }
    }
}

private fun Modifier.uniformBlur(radius: BlurRadiusSchema.Uniform, edgeTreatment: BlurredEdgeTreatment): Modifier {
    if (radius.radius <= 0) return this
    val radiusY = radius.radiusY ?: return blur(radius = radius.radius.dp, edgeTreatment = edgeTreatment)
    if (radiusY <= 0) return this
    return blur(radiusX = radius.radius.dp, radiusY = radiusY.dp, edgeTreatment = edgeTreatment)
}

private fun Modifier.gradientBlur(
    stops: List<BlurStopSchema>,
    edgeTreatment: BlurredEdgeTreatment,
    spec: (stops: List<BlurStop>, size: DpSize) -> BlurRadiusSpec
): Modifier {
    if (stops.size !in MIN_BLUR_STOPS..MAX_BLUR_STOPS) return this
    val blurStops = stops.map { BlurStop(fraction = it.fraction, radius = it.radius.coerceAtLeast(0).dp) }
    return blur {
        blurRadiusSpec = spec(blurStops, size)
        this.edgeTreatment = edgeTreatment
    }
}

private fun OffsetSchema.toDpOffset(fallback: DpOffset) = DpOffset(
    x = x?.dp ?: fallback.x,
    y = y?.dp ?: fallback.y
)
