package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.buttons.button_group

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.IconButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.toAlignment
import dev.catbit.mosaic.client.extensions.toArrangement
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.buttons.ButtonGroupTileSchema
import androidx.compose.ui.Alignment

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
object ButtonGroupTileRenderer : TileRenderer<ButtonGroupTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: ButtonGroupTileSchema,
    ) {
        with(tileSchema) {
            ButtonGroup(
                overflowIndicator = { menuState ->
                    IconButton(onClick = { if (menuState.isShowing) menuState.dismiss() else menuState.show() }) {
                        Icon(name = "more_vert")
                    }
                },
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style)
                    .layout { measurable, constraints ->
                        val fits = measurable.maxIntrinsicWidth(constraints.maxHeight) <= constraints.maxWidth
                        val placeable = measurable.measure(if (fits) constraints else constraints.copy(minWidth = 0))
                        layout(placeable.width.coerceAtLeast(constraints.minWidth), placeable.height) { placeable.place(0, 0) }
                    },
                expandedRatio = expandedRatio ?: ButtonGroupDefaults.ExpandedRatio,
                horizontalArrangement = arrangement?.toArrangement() ?: ButtonGroupDefaults.HorizontalArrangement,
                verticalAlignment = verticalAlignment?.toAlignment() ?: Alignment.Top
            ) {
                items.forEach { item ->
                    val icon: (@Composable () -> Unit)? = item.icon?.let { schema -> { Icon(schema.copy(size = schema.size ?: ButtonDefaults.iconSizeFor(ButtonDefaults.MinHeight).value.toInt())) } }
                    val weight = item.weight ?: Float.NaN
                    val isEnabled = item.enabled ?: true
                    val checked = item.checked
                    if (checked == null) {
                        clickableItem(
                            onClick = { triggerEvent(EventTriggers.onButtonGroupItemClick(item.id)) },
                            label = item.label,
                            icon = icon,
                            weight = weight,
                            enabled = isEnabled
                        )
                    } else {
                        toggleableItem(
                            checked = checked,
                            label = item.label,
                            onCheckedChange = { isChecked ->
                                dispatchEvent(ButtonGroupTileEvents.OnItemCheckChanged(item.id, isChecked))
                                triggerEvent(EventTriggers.onButtonGroupItemClick(item.id))
                                triggerEvent(
                                    trigger = if (isChecked) EventTriggers.onCheck() else EventTriggers.onUncheck(),
                                    data = item.id
                                )
                                triggerEvent(trigger = EventTriggers.onCheckChanged(), data = item.id)
                            },
                            icon = icon,
                            weight = weight,
                            enabled = isEnabled
                        )
                    }
                }
            }
        }
    }
}
