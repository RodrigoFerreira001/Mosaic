package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips.suggestion_chip

import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ElevatedSuggestionChip
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.iconOrNull
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.resolveElevatedSuggestion
import dev.catbit.mosaic.client.extensions.resolveSuggestion
import dev.catbit.mosaic.client.extensions.toArrangement
import dev.catbit.mosaic.client.extensions.toBorderStroke
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.SuggestionChipTileSchema

object SuggestionChipTileRenderer : TileRenderer<SuggestionChipTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: SuggestionChipTileSchema,
    ) {
        with(tileSchema) {
            val modifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)

            val label: @Composable () -> Unit = { Text(text) }
            val leadingIcon: @Composable (() -> Unit)? = icon?.iconOrNull()
            val onClick = { triggerEvent(EventTriggers.onClick()) }
            val customShape = shape?.toComposeShape()
            val customBorder = border?.toBorderStroke()
            val customArrangement = horizontalArrangement?.toArrangement()
            val customPadding = contentPadding?.toPaddingValues()

            when (variant) {
                SuggestionChipTileSchema.Variant.DEFAULT ->
                    SuggestionChip(
                        modifier = modifier,
                        onClick = onClick,
                        label = label,
                        enabled = enabled,
                        icon = leadingIcon,
                        shape = customShape ?: SuggestionChipDefaults.shape,
                        colors = colors.resolve(SuggestionChipDefaults.suggestionChipColors()),
                        elevation = elevation?.resolveSuggestion() ?: SuggestionChipDefaults.suggestionChipElevation(),
                        border = customBorder ?: SuggestionChipDefaults.suggestionChipBorder(enabled),
                        horizontalArrangement = customArrangement ?: SuggestionChipDefaults.horizontalArrangement(),
                        contentPadding = customPadding ?: SuggestionChipDefaults.ContentPadding,
                    )

                SuggestionChipTileSchema.Variant.ELEVATED ->
                    ElevatedSuggestionChip(
                        modifier = modifier,
                        onClick = onClick,
                        label = label,
                        enabled = enabled,
                        icon = leadingIcon,
                        shape = customShape ?: SuggestionChipDefaults.shape,
                        colors = colors.resolve(SuggestionChipDefaults.elevatedSuggestionChipColors()),
                        elevation = elevation?.resolveElevatedSuggestion() ?: SuggestionChipDefaults.elevatedSuggestionChipElevation(),
                        border = customBorder,
                        horizontalArrangement = customArrangement ?: SuggestionChipDefaults.horizontalArrangement(),
                        contentPadding = customPadding ?: SuggestionChipDefaults.ContentPadding,
                    )
            }
        }
    }
}
