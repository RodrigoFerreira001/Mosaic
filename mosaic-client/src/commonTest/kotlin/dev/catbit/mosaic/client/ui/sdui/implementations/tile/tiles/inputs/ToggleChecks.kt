package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import dev.catbit.mosaic.client.test.support.RedColor
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.CheckboxColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ToggleableStateSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.serialization.PolymorphicSerializer

/** The pixels per dp the small controls are drawn at, so that their lines have pixels of a single color. */
const val ZOOM = 4f

/** The parts of a checkbox that have a color of their own. */
enum class CheckboxPart { BOX, BORDER, MARK }

/** The states a checkbox has colors for. */
enum class CheckboxState(val enabled: Boolean, val toggle: ToggleableStateSchema) {
    ON(true, ToggleableStateSchema.ON), OFF(true, ToggleableStateSchema.OFF), INDETERMINATE(true, ToggleableStateSchema.INDETERMINATE),
    DISABLED_ON(false, ToggleableStateSchema.ON), DISABLED_OFF(false, ToggleableStateSchema.OFF),
    DISABLED_INDETERMINATE(false, ToggleableStateSchema.INDETERMINATE)
}

/** The color [x] and [y] dp away from the center, in a capture at [ZOOM]. */
fun PixelMap.fromCenter(x: Float, y: Float): Color = at((width / 2 + x * ZOOM).toInt(), (height / 2 + y * ZOOM).toInt())

/** The color of each part of the checkbox shown now, at [ZOOM]. */
fun TileScreen.checkboxColors(): Map<CheckboxPart, Color> = pixels().let {
    mapOf(CheckboxPart.BOX to it.fromCenter(-5f, -5f), CheckboxPart.BORDER to it.fromCenter(-9f, 0f), CheckboxPart.MARK to it.fromCenter(2f, 0f))
}

/**
 * A red for each of the checkbox colors. Material draws the mark in the checked color in every state that has one, so
 * the unchecked and the disabled checkmark colors paint nothing.
 */
val checkboxReds: List<RedColor<CheckboxColorsSchema, CheckboxPart, CheckboxState>> = ColorSchema.Hex("#FF0000").let { red ->
    val marked = setOf(CheckboxState.ON, CheckboxState.INDETERMINATE)
    val off = setOf(CheckboxState.OFF)
    val disabledMarked = setOf(CheckboxState.DISABLED_ON, CheckboxState.DISABLED_INDETERMINATE)
    val mark = setOf(CheckboxPart.MARK)
    val box = setOf(CheckboxPart.BOX)
    val emptyBox = setOf(CheckboxPart.BOX, CheckboxPart.MARK)
    val border = setOf(CheckboxPart.BORDER)
    listOf(
        RedColor("checkedCheckmarkColor", CheckboxColorsSchema(checkedCheckmarkColor = red), mark, marked + disabledMarked),
        RedColor("uncheckedCheckmarkColor", CheckboxColorsSchema(uncheckedCheckmarkColor = red), mark, emptySet()),
        RedColor("disabledCheckmarkColor", CheckboxColorsSchema(disabledCheckmarkColor = red), mark, emptySet()),
        RedColor("checkedBoxColor", CheckboxColorsSchema(checkedBoxColor = red), box, marked),
        RedColor("uncheckedBoxColor", CheckboxColorsSchema(uncheckedBoxColor = red), emptyBox, off),
        RedColor("disabledCheckedBoxColor", CheckboxColorsSchema(disabledCheckedBoxColor = red), box, setOf(CheckboxState.DISABLED_ON)),
        RedColor("disabledUncheckedBoxColor", CheckboxColorsSchema(disabledUncheckedBoxColor = red), emptyBox, setOf(CheckboxState.DISABLED_OFF)),
        RedColor("disabledIndeterminateBoxColor", CheckboxColorsSchema(disabledIndeterminateBoxColor = red), box, setOf(CheckboxState.DISABLED_INDETERMINATE)),
        RedColor("checkedBorderColor", CheckboxColorsSchema(checkedBorderColor = red), border, marked),
        RedColor("uncheckedBorderColor", CheckboxColorsSchema(uncheckedBorderColor = red), border, off),
        RedColor("disabledBorderColor", CheckboxColorsSchema(disabledBorderColor = red), border, setOf(CheckboxState.DISABLED_ON)),
        RedColor("disabledUncheckedBorderColor", CheckboxColorsSchema(disabledUncheckedBorderColor = red), border, setOf(CheckboxState.DISABLED_OFF)),
        RedColor("disabledIndeterminateBorderColor", CheckboxColorsSchema(disabledIndeterminateBorderColor = red), border, setOf(CheckboxState.DISABLED_INDETERMINATE))
    )
}

/** A translucent border lies over the box. */
val borderOverBox = mapOf(CheckboxPart.BOX to setOf(CheckboxPart.BORDER))

/** Decodes a tile payload with only [fields] besides what every tile has. */
fun plainPayload(type: String, fields: String): TileSchema = MosaicSerializer().decodeFromString(
    PolymorphicSerializer(TileSchema::class),
    """{"type":"$type","id":"tile","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE",$fields}"""
)
