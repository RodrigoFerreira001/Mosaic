package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.list

import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.ProvideParentScope
import androidx.compose.foundation.layout.visible
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import dev.catbit.mosaic.client.extensions.onClick
import dev.catbit.mosaic.client.extensions.onLongPress
import dev.catbit.mosaic.client.extensions.resolve
import dev.catbit.mosaic.client.extensions.toComposeShape
import dev.catbit.mosaic.client.extensions.toDp
import dev.catbit.mosaic.client.extensions.toAlignment
import dev.catbit.mosaic.client.extensions.toPaddingValues
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemColorsSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ListItemShapesSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.PaddingSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TileRenderingScope.RenderListItemFamily(
    segmented: Boolean,
    isVisible: Boolean,
    events: List<EventSchema>?,
    style: StyleSchema,
    headline: TileSchema,
    overline: TileSchema?,
    supporting: TileSchema?,
    leading: TileSchema?,
    trailing: TileSchema?,
    colors: ListItemColorsSchema?,
    tonalElevation: ElevationSchema?,
    shadowElevation: ElevationSchema?,
    elevation: ListItemElevationSchema?,
    shapes: ListItemShapesSchema?,
    enabled: Boolean?,
    selected: Boolean?,
    checked: Boolean?,
    verticalAlignment: AlignmentSchema.Vertical?,
    contentPadding: PaddingSchema?,
    onLongClickLabel: String?
) {
    val modifier = Modifier
        .visible(isVisible)
        .testTag(tileId)
        .styledWith(style)
    val headlineContent: @Composable () -> Unit = { ProvideParentScope { RenderChild(headline) } }
    val overlineContent: (@Composable () -> Unit)? = overline?.let { { ProvideParentScope { RenderChild(it) } } }
    val supportingContent: (@Composable () -> Unit)? = supporting?.let { { ProvideParentScope { RenderChild(it) } } }
    val leadingContent: (@Composable () -> Unit)? = leading?.let { { ProvideParentScope { RenderChild(it) } } }
    val trailingContent: (@Composable () -> Unit)? = trailing?.let { { ProvideParentScope { RenderChild(it) } } }
    val onClick = onClick(events)
    val onLongClick = onLongPress(events)
    val interactive = segmented || checked != null || selected != null || onClick != null || onLongClick != null
    if (!interactive) {
        ListItem(
            headlineContent = headlineContent,
            modifier = modifier,
            overlineContent = overlineContent,
            supportingContent = supportingContent,
            leadingContent = leadingContent,
            trailingContent = trailingContent,
            colors = colors.resolve(ListItemDefaults.colors()),
            tonalElevation = tonalElevation?.toDp() ?: ListItemDefaults.Elevation,
            shadowElevation = shadowElevation?.toDp() ?: ListItemDefaults.Elevation
        )
        return
    }
    val isEnabled = enabled ?: true
    val rowColors = colors.resolve(if (segmented) ListItemDefaults.segmentedColors() else ListItemDefaults.colors())
    val rowShapes = shapes.resolve(ListItemDefaults.shapes())
    val rowElevation = elevation.resolve(ListItemDefaults.elevation())
    val rowAlignment = verticalAlignment?.toAlignment() ?: ListItemDefaults.verticalAlignment()
    val rowPadding = contentPadding?.toPaddingValues() ?: ListItemDefaults.ContentPadding
    val click = onClick ?: {}
    val onCheckedChange: (Boolean) -> Unit = { newChecked ->
        dispatchEvent(ListItemTileEvents.OnCheckChanged(newChecked))
        triggerEvent(if (newChecked) EventTriggers.onCheck() else EventTriggers.onUncheck())
        triggerEvent(EventTriggers.onCheckChanged())
    }
    when {
        segmented && checked != null -> SegmentedListItem(
            checked = checked!!, onCheckedChange = onCheckedChange, shapes = rowShapes, modifier = modifier,
            enabled = isEnabled, leadingContent = leadingContent, trailingContent = trailingContent,
            overlineContent = overlineContent, supportingContent = supportingContent, verticalAlignment = rowAlignment,
            onLongClick = onLongClick, onLongClickLabel = onLongClickLabel, colors = rowColors, elevation = rowElevation,
            contentPadding = rowPadding, content = headlineContent
        )
        segmented && selected != null -> SegmentedListItem(
            selected = selected!!, onClick = click, shapes = rowShapes, modifier = modifier,
            enabled = isEnabled, leadingContent = leadingContent, trailingContent = trailingContent,
            overlineContent = overlineContent, supportingContent = supportingContent, verticalAlignment = rowAlignment,
            onLongClick = onLongClick, onLongClickLabel = onLongClickLabel, colors = rowColors, elevation = rowElevation,
            contentPadding = rowPadding, content = headlineContent
        )
        segmented -> SegmentedListItem(
            onClick = click, shapes = rowShapes, modifier = modifier,
            enabled = isEnabled, leadingContent = leadingContent, trailingContent = trailingContent,
            overlineContent = overlineContent, supportingContent = supportingContent, verticalAlignment = rowAlignment,
            onLongClick = onLongClick, onLongClickLabel = onLongClickLabel, colors = rowColors, elevation = rowElevation,
            contentPadding = rowPadding, content = headlineContent
        )
        checked != null -> ListItem(
            checked = checked!!, onCheckedChange = onCheckedChange, modifier = modifier,
            enabled = isEnabled, leadingContent = leadingContent, trailingContent = trailingContent,
            overlineContent = overlineContent, supportingContent = supportingContent, verticalAlignment = rowAlignment,
            onLongClick = onLongClick, onLongClickLabel = onLongClickLabel, shapes = rowShapes, colors = rowColors,
            elevation = rowElevation, contentPadding = rowPadding, content = headlineContent
        )
        selected != null -> ListItem(
            selected = selected!!, onClick = click, modifier = modifier,
            enabled = isEnabled, leadingContent = leadingContent, trailingContent = trailingContent,
            overlineContent = overlineContent, supportingContent = supportingContent, verticalAlignment = rowAlignment,
            onLongClick = onLongClick, onLongClickLabel = onLongClickLabel, shapes = rowShapes, colors = rowColors,
            elevation = rowElevation, contentPadding = rowPadding, content = headlineContent
        )
        else -> ListItem(
            onClick = click, modifier = modifier,
            enabled = isEnabled, leadingContent = leadingContent, trailingContent = trailingContent,
            overlineContent = overlineContent, supportingContent = supportingContent, verticalAlignment = rowAlignment,
            onLongClick = onLongClick, onLongClickLabel = onLongClickLabel, shapes = rowShapes, colors = rowColors,
            elevation = rowElevation, contentPadding = rowPadding, content = headlineContent
        )
    }
}
