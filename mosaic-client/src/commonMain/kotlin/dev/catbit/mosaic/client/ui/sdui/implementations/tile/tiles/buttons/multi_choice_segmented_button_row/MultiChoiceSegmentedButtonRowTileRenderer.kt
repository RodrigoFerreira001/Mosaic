package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.multi_choice_segmented_button_row

import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.extensions.borderColorFor
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.toBorderStroke
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.MultiChoiceSegmentedButtonRowTileSchema

object MultiChoiceSegmentedButtonRowTileRenderer : TileRenderer<MultiChoiceSegmentedButtonRowTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: MultiChoiceSegmentedButtonRowTileSchema,
    ) {
        with(tileSchema) {
            val checkedIds = checkedItemIds.orEmpty()
            MultiChoiceSegmentedButtonRow(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style),
                space = space?.dp ?: SegmentedButtonDefaults.BorderWidth
            ) {
                items.forEachIndexed { index, item ->
                    val checked = item.id in checkedIds
                    val isEnabled = item.enabled ?: true
                    val colors = item.colors.resolve(SegmentedButtonDefaults.colors())
                    SegmentedButton(
                        modifier = Modifier.testTag(itemTestTag(tileId, item.id)),
                        checked = checked,
                        onCheckedChange = { isChecked ->
                            triggerEvent(EventTriggers.onSegmentedButtonItemClick(item.id))
                            triggerEvent(
                                trigger = if (isChecked) EventTriggers.onCheck() else EventTriggers.onUncheck(),
                                data = item.id
                            )
                            triggerEvent(trigger = EventTriggers.onCheckChanged(), data = item.id)
                            dispatchEvent(MultiChoiceSegmentedButtonRowTileEvents.OnSegmentCheckChanged(item.id, isChecked))
                        },
                        shape = SegmentedButtonDefaults.itemShape(index, items.size),
                        enabled = isEnabled,
                        colors = colors,
                        border = item.border?.toBorderStroke()
                            ?: SegmentedButtonDefaults.borderStroke(colors.borderColorFor(isEnabled, checked)),
                        contentPadding = item.contentPadding?.toPaddingValues() ?: SegmentedButtonDefaults.ContentPadding,
                        icon = {
                            val inactiveIcon = item.icon
                            if (checked || inactiveIcon == null) {
                                SegmentedButtonDefaults.Icon(active = checked)
                            } else {
                                val iconSize = inactiveIcon.size ?: SegmentedButtonDefaults.IconSize.value.toInt()
                                Box(
                                    modifier = Modifier.size(iconSize.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(inactiveIcon.copy(size = iconSize))
                                }
                            }
                        },
                        label = { item.label?.let { Text(it) } }
                    )
                }
            }
        }
    }
}
