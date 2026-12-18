package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.inputs.dropdown_list

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.hasErrorState
import dev.catbit.mosaic.client.extensions.iconOrNull
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.toBorderStroke
import dev.catbit.mosaic.client.extensions.toComposeColor
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.extensions.textOrNull
import dev.catbit.mosaic.client.ui.modifiers.itemTestTag
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.DropdownListTileSchema

@OptIn(ExperimentalMaterial3Api::class)
object DropdownListTileRenderer : TileRenderer<DropdownListTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: DropdownListTileSchema
    ) {
        with(tileSchema) {

            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)

            val selectedOptionLabel = options
                .firstOrNull { it.id == selectedOptionId }
                ?.label
                .orEmpty()

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = {
                    dispatchEvent(DropdownListTileEvents.OnDropdownListToggle)
                    triggerEvent(if (expanded) EventTriggers.onDropdownListClose() else EventTriggers.onDropdownListOpen())
                }
            ) {
                when (kind) {
                    DropdownListTileSchema.Kind.FILLED -> {
                        TextField(
                            modifier = modifier.menuAnchor(
                                type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                                enabled = enabled
                            ),
                            value = selectedOptionLabel,
                            shape = shape?.toComposeShape() ?: TextFieldDefaults.shape,
                            colors = colors.resolve(ExposedDropdownMenuDefaults.textFieldColors()),
                            label = label.textOrNull(),
                            placeholder = placeholder.textOrNull(),
                            onValueChange = {},
                            readOnly = true,
                            enabled = enabled,
                            isError = hasErrorState(),
                            supportingText = supportingText.textOrNull(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                        )
                    }

                    DropdownListTileSchema.Kind.OUTLINED -> {
                        OutlinedTextField(
                            modifier = modifier.menuAnchor(
                                type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                                enabled = enabled
                            ),
                            value = selectedOptionLabel,
                            shape = shape?.toComposeShape() ?: OutlinedTextFieldDefaults.shape,
                            colors = colors.resolve(ExposedDropdownMenuDefaults.outlinedTextFieldColors()),
                            label = label.textOrNull(),
                            placeholder = placeholder.textOrNull(),
                            onValueChange = {},
                            readOnly = true,
                            enabled = enabled,
                            isError = hasErrorState(),
                            supportingText = supportingText.textOrNull(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                        )
                    }
                }

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = {
                        dispatchEvent(DropdownListTileEvents.OnDropdownListDismissRequest)
                        triggerEvent(EventTriggers.onDropdownListClose())
                    },
                    matchAnchorWidth = menuMatchAnchorWidth ?: true,
                    shape = menuShape?.toComposeShape() ?: MenuDefaults.shape,
                    containerColor = menuContainerColor?.toComposeColor() ?: MenuDefaults.containerColor,
                    tonalElevation = menuTonalElevation?.toDp() ?: MenuDefaults.TonalElevation,
                    shadowElevation = menuShadowElevation?.toDp() ?: MenuDefaults.ShadowElevation,
                    border = menuBorder?.toBorderStroke()
                ) {
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = {
                                dispatchEvent(DropdownListTileEvents.OnItemSelected(option.id))
                                triggerEvent(EventTriggers.onDropdownListItemSelected(option.id))
                                triggerEvent(EventTriggers.onDropdownListClose())
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(itemTestTag(tileId, option.id)),
                            leadingIcon = option.leadingIcon.iconOrNull(),
                            trailingIcon = option.trailingIcon.iconOrNull(),
                            colors = itemColors.resolve(MenuDefaults.itemColors()),
                            contentPadding = itemContentPadding?.toPaddingValues() ?: MenuDefaults.DropdownMenuItemContentPadding
                        )
                    }
                }
            }
        }
    }
}
