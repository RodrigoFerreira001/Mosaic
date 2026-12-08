package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.single_choice_segmented_button_row

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.borderColorFor
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.toBorderStroke
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.SingleChoiceSegmentedButtonRowTileSchema

object SingleChoiceSegmentedButtonRowTileRenderer : TileRenderer<SingleChoiceSegmentedButtonRowTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: SingleChoiceSegmentedButtonRowTileSchema,
    ) {
        with(tileSchema) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .visible(isVisible())
                    .styledWith(style),
                space = space?.dp ?: SegmentedButtonDefaults.BorderWidth
            ) {
                items.forEachIndexed { index, item ->
                    val selected = item.id == selectedItemId
                    val isEnabled = item.enabled ?: true
                    val colors = item.colors.resolve(SegmentedButtonDefaults.colors())
                    SegmentedButton(
                        selected = selected,
                        onClick = {
                            triggerEvent(EventTriggers.onSegmentedButtonItemClick(item.id))
                            dispatchEvent(SingleChoiceSegmentedButtonRowTileEvents.OnSegmentSelected(item.id))
                        },
                        shape = SegmentedButtonDefaults.itemShape(index, items.size),
                        enabled = isEnabled,
                        colors = colors,
                        border = item.border?.toBorderStroke()
                            ?: SegmentedButtonDefaults.borderStroke(colors.borderColorFor(isEnabled, selected)),
                        contentPadding = item.contentPadding?.toPaddingValues() ?: SegmentedButtonDefaults.ContentPadding,
                        icon = {
                            SegmentedButtonDefaults.Icon(
                                active = selected,
                                inactiveContent = item.icon?.let { schema -> { Icon(schema.copy(size = schema.size ?: SegmentedButtonDefaults.IconSize.value.toInt())) } }
                            )
                        },
                        label = { item.label?.let { Text(it) } }
                    )
                }
            }
        }
    }
}
