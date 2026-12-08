package dev.catbit.mosaic.server.builder.tile.builders.buttons

import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.BorderStrokeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SegmentedButtonColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SegmentedButtonItemSchema
import dev.catbit.mosaic.server.builder.GenericBuilder
import dev.catbit.mosaic.server.builder.GenericBuilderScope

class SegmentedButtonItemSchemaBuilder(
    private val id: String,
    private val label: String?,
    private val icon: IconSchema?,
    private val enabled: Boolean?,
    private val colors: SegmentedButtonColorsSchema?,
    private val border: BorderStrokeSchema?,
    private val contentPadding: PaddingSchema?
) : GenericBuilder<SegmentedButtonItemSchema>() {

    override fun build() = SegmentedButtonItemSchema(
        id = id,
        label = label,
        icon = icon,
        enabled = enabled,
        colors = colors,
        border = border,
        contentPadding = contentPadding
    )
}

class SegmentedButtonItemSchemaBuilderScope :
    GenericBuilderScope<SegmentedButtonItemSchema, SegmentedButtonItemSchemaBuilder>() {

    /**
     * Declares one segment of a segmented button row.
     *
     * @param id Identifier matched against the row's selection and carried by `onSegmentedButtonItemClick` when tapped.
     * @param label Text of the segment. Defaults to none.
     * @param icon Icon drawn while the segment is not selected; a check mark replaces it when selected. Defaults to the check mark alone.
     * @param enabled `false` turns the segment off: it fires nothing. Defaults to `null`, which is `true`.
     * @param colors Color overrides; see `segmentedButtonColors`. Defaults to the Compose colors.
     * @param border Outline. Defaults to the Compose border.
     * @param contentPadding Inner padding. Defaults to the Compose padding.
     */
    fun item(
        id: String,
        label: String? = null,
        icon: IconSchema? = null,
        enabled: Boolean? = null,
        colors: SegmentedButtonColorsSchema? = null,
        border: BorderStrokeSchema? = null,
        contentPadding: PaddingSchema? = null
    ) {
        addBuilder(SegmentedButtonItemSchemaBuilder(id, label, icon, enabled, colors, border, contentPadding))
    }
}
