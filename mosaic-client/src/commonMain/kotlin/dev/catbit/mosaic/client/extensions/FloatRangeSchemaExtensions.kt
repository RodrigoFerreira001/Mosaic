package dev.catbit.mosaic.client.extensions

import dev.catbit.mosaic.core.data.schemas.tile.style.FloatRangeSchema

private val DefaultValueRange = 0f..1f

/** The `valueRange` of a slider: this range when its start is below its end, otherwise Compose's default `0f..1f`. */
fun FloatRangeSchema?.toValueRange(): ClosedFloatingPointRange<Float> =
    this?.takeIf { it.start < it.end }?.let { it.start..it.end } ?: DefaultValueRange
