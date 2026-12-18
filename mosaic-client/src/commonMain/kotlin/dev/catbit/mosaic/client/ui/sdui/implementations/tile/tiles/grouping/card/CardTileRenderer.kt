package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.grouping.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.OnDisplayEffect
import dev.catbit.mosaic.client.extensions.onClick
import dev.catbit.mosaic.client.extensions.onLongPress
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.resolveElevated
import dev.catbit.mosaic.client.extensions.resolveFilled
import dev.catbit.mosaic.client.extensions.resolveOutlined
import dev.catbit.mosaic.client.extensions.toBorderStroke
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalBoxScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalColumnScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalLazyItemScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.CardTileSchema

object CardTileRenderer : TileRenderer<CardTileSchema> {

    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: CardTileSchema,
    ) {

        OnDisplayEffect()

        with(tileSchema) {

            val cardShape = shape?.toComposeShape() ?: when (kind) {
                CardTileSchema.Kind.DEFAULT -> CardDefaults.shape
                CardTileSchema.Kind.ELEVATED -> CardDefaults.elevatedShape
                CardTileSchema.Kind.OUTLINED -> CardDefaults.outlinedShape
            }
            val isEnabled = enabled ?: true
            val cardBorder: BorderStroke? = border?.toBorderStroke()

            val onClick = onClick(events)
            val onLongClick = onLongPress(events)

            val baseModifier = Modifier
                .visible(isVisible())
                .testTag(tileSchema.id)
                .styledWith(style)

            val modifier = if (onLongClick != null) {
                baseModifier
                    .clip(cardShape)
                    .combinedClickable(
                        enabled = isEnabled,
                        onClick = { onClick?.invoke() },
                        onLongClick = onLongClick
                    )
            } else {
                baseModifier
            }

            val content: @Composable ColumnScope.() -> Unit = {
                CompositionLocalProvider(
                    LocalColumnScope provides this,
                    LocalLazyItemScope provides null,
                    LocalBoxScope provides null
                ) {
                    RenderChildren(tiles)
                }
            }

            val clickable = onLongClick == null && onClick != null

            when (kind) {
                CardTileSchema.Kind.DEFAULT -> {
                    val cardColors = colors.resolve(CardDefaults.cardColors())
                    val cardElevation = elevation?.resolveFilled() ?: CardDefaults.cardElevation()
                    if (clickable) {
                        Card(
                            onClick = onClick!!,
                            modifier = modifier,
                            enabled = isEnabled,
                            shape = cardShape,
                            colors = cardColors,
                            elevation = cardElevation,
                            border = cardBorder,
                            content = content
                        )
                    } else {
                        Card(
                            modifier = modifier,
                            shape = cardShape,
                            colors = cardColors,
                            elevation = cardElevation,
                            border = cardBorder,
                            content = content
                        )
                    }
                }

                CardTileSchema.Kind.ELEVATED -> {
                    val cardColors = colors.resolve(CardDefaults.elevatedCardColors())
                    val cardElevation = elevation?.resolveElevated() ?: CardDefaults.elevatedCardElevation()
                    if (clickable) {
                        ElevatedCard(
                            onClick = onClick!!,
                            modifier = modifier,
                            enabled = isEnabled,
                            shape = cardShape,
                            colors = cardColors,
                            elevation = cardElevation,
                            content = content
                        )
                    } else {
                        ElevatedCard(
                            modifier = modifier,
                            shape = cardShape,
                            colors = cardColors,
                            elevation = cardElevation,
                            content = content
                        )
                    }
                }

                CardTileSchema.Kind.OUTLINED -> {
                    val cardColors = colors.resolve(CardDefaults.outlinedCardColors())
                    val cardElevation = elevation?.resolveOutlined() ?: CardDefaults.outlinedCardElevation()
                    val outlineBorder = cardBorder ?: CardDefaults.outlinedCardBorder(isEnabled)
                    if (clickable) {
                        OutlinedCard(
                            onClick = onClick!!,
                            modifier = modifier,
                            enabled = isEnabled,
                            shape = cardShape,
                            colors = cardColors,
                            elevation = cardElevation,
                            border = outlineBorder,
                            content = content
                        )
                    } else {
                        OutlinedCard(
                            modifier = modifier,
                            shape = cardShape,
                            colors = cardColors,
                            elevation = cardElevation,
                            border = outlineBorder,
                            content = content
                        )
                    }
                }
            }
        }
    }
}
