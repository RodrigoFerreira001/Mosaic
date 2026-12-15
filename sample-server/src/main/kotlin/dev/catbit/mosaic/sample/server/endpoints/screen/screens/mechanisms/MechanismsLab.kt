package dev.catbit.mosaic.sample.server.endpoints.screen.screens.mechanisms

import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.filledTonalButton
import dev.catbit.mosaic.server.builder.tile.builders.buttons.textButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium

internal val full: StyleSchemaBuilderScope.() -> Unit = {
    size(width = fillHorizontally(), height = wrapVertically())
}

internal fun TileSchemaBuilderScope.buttons(content: TileSchemaBuilderScope.() -> Unit) {
    FlowRow(
        style = full,
        horizontalArrangement = arrangeHorizontallySpacedBy(8),
        verticalArrangement = arrangeVerticallySpacedBy(8),
        tiles = content
    )
}

internal fun TileSchemaBuilderScope.labButton(text: String, tonal: Boolean = true, events: EventSchemaBuilderScope.() -> Unit) {
    Button(text = text, buttonType = if (tonal) filledTonalButton() else textButton(), events = events)
}

internal fun TileSchemaBuilderScope.line(id: String, text: String) {
    SimpleText(id = id, text = text, typography = typographyBodyMedium(), style = full)
}

