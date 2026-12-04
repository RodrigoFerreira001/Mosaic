package dev.catbit.mosaic.client.extensions

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShapeDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import dev.catbit.mosaic.core.data.schemas.tile.style.CornerPercentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema

/** Converts a [ShapeSchema] into its Compose `Shape` counterpart without needing a composition. Negative dp
 * sizes resolve as `0` and percents are clamped to `0..100`, so an out-of-range value from a backend never
 * fails rendering. [ShapeSchema.Theme] resolves to the Material 3 default shapes (`ShapeDefaults`); to follow
 * a host that customized `MaterialTheme.shapes`, use [toComposeShape] from a composable. */
fun ShapeSchema.toShape(): Shape = when (this) {
    ShapeSchema.Circle -> CircleShape
    ShapeSchema.Rectangle -> RectangleShape
    is ShapeSchema.RoundedCornerRectangle -> radius.toShape()
    is ShapeSchema.CutCornerRectangle -> radius.toCutCornerShape()
    is ShapeSchema.RoundedCornerPercentRectangle -> percent.toRoundedCornerShape()
    is ShapeSchema.CutCornerPercentRectangle -> percent.toCutCornerShape()
    is ShapeSchema.Theme -> value.toDefaultShape()
}

/** Converts a [ShapeSchema] into its Compose `Shape` counterpart, reading [ShapeSchema.Theme] tokens from
 * `MaterialTheme.shapes` so they follow the host's theme — used by `Modifier.styledWith` to apply
 * `style.clip`. Every other variant resolves as in [toShape]. */
@Composable
fun ShapeSchema.toComposeShape(): Shape = when (this) {
    is ShapeSchema.Theme -> value.toThemeShape()
    else -> toShape()
}

private fun CornerPercentSchema.toRoundedCornerShape() = RoundedCornerShape(
    topStartPercent = topStart.coerceIn(0, 100),
    topEndPercent = topEnd.coerceIn(0, 100),
    bottomEndPercent = bottomEnd.coerceIn(0, 100),
    bottomStartPercent = bottomStart.coerceIn(0, 100)
)

private fun CornerPercentSchema.toCutCornerShape() = CutCornerShape(
    topStartPercent = topStart.coerceIn(0, 100),
    topEndPercent = topEnd.coerceIn(0, 100),
    bottomEndPercent = bottomEnd.coerceIn(0, 100),
    bottomStartPercent = bottomStart.coerceIn(0, 100)
)

private fun ShapeSchema.Theme.Shape.toDefaultShape(): Shape = when (this) {
    ShapeSchema.Theme.Shape.EXTRA_SMALL -> ShapeDefaults.ExtraSmall
    ShapeSchema.Theme.Shape.SMALL -> ShapeDefaults.Small
    ShapeSchema.Theme.Shape.MEDIUM -> ShapeDefaults.Medium
    ShapeSchema.Theme.Shape.LARGE -> ShapeDefaults.Large
    ShapeSchema.Theme.Shape.LARGE_INCREASED -> ShapeDefaults.LargeIncreased
    ShapeSchema.Theme.Shape.EXTRA_LARGE -> ShapeDefaults.ExtraLarge
    ShapeSchema.Theme.Shape.EXTRA_LARGE_INCREASED -> ShapeDefaults.ExtraLargeIncreased
    ShapeSchema.Theme.Shape.EXTRA_EXTRA_LARGE -> ShapeDefaults.ExtraExtraLarge
}

@Composable
private fun ShapeSchema.Theme.Shape.toThemeShape(): Shape {
    val shapes = MaterialTheme.shapes
    return when (this) {
        ShapeSchema.Theme.Shape.EXTRA_SMALL -> shapes.extraSmall
        ShapeSchema.Theme.Shape.SMALL -> shapes.small
        ShapeSchema.Theme.Shape.MEDIUM -> shapes.medium
        ShapeSchema.Theme.Shape.LARGE -> shapes.large
        ShapeSchema.Theme.Shape.LARGE_INCREASED -> shapes.largeIncreased
        ShapeSchema.Theme.Shape.EXTRA_LARGE -> shapes.extraLarge
        ShapeSchema.Theme.Shape.EXTRA_LARGE_INCREASED -> shapes.extraLargeIncreased
        ShapeSchema.Theme.Shape.EXTRA_EXTRA_LARGE -> shapes.extraExtraLarge
    }
}
