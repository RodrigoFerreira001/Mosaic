package dev.catbit.mosaic.sample.server.endpoints.screen.screens.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.DocVariant
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorOutline
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.radius
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeMedium
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyLabelLarge

typealias Demo = TileSchemaBuilderScope.() -> Unit

fun variant(title: String, text: String, code: String, demo: Demo? = null) = DocVariant(title, text, code.trimIndent(), demo)

fun TileSchemaBuilderScope.DemoStack(content: Demo) {
    Column(
        style = { size(width = fillHorizontally(), height = wrapVertically()) },
        arrangement = arrangeVerticallySpacedBy(12),
        tiles = content
    )
}

fun TileSchemaBuilderScope.DemoLine(content: Demo) {
    Row(
        style = { size(width = fillHorizontally(), height = wrapVertically()) },
        arrangement = arrangeHorizontallySpacedBy(12),
        alignment = alignVerticallyToCenter(),
        tiles = content
    )
}

fun TileSchemaBuilderScope.DemoNote(text: String) {
    SimpleText(
        text = text,
        typography = typographyBodyMedium(),
        color = color(themeColorOnSurfaceVariant()),
        style = { size(width = fillHorizontally(), height = wrapVertically()) }
    )
}

fun TileSchemaBuilderScope.DemoBlock(
    label: String,
    container: ColorSchema.Theme.Color = themeColorPrimaryContainer(),
    content: ColorSchema.Theme.Color = themeColorOnPrimaryContainer(),
    style: StyleSchemaBuilderScope.() -> Unit = {},
) {
    Box(
        alignment = alignToCenter(),
        style = {
            size(width = wrapHorizontally(), height = wrapVertically())
            clip(themeShape(themeShapeMedium()))
            background(color(container))
            padding(horizontal = 12, vertical = 10)
            style()
        }
    ) {
        SimpleText(text = label, typography = typographyLabelLarge(), color = color(content))
    }
}

fun TileSchemaBuilderScope.DemoFrame(content: Demo) {
    Box(
        style = {
            size(width = fillHorizontally(), height = wrapVertically())
            clip(themeShape(themeShapeMedium()))
            border(color = color(themeColorOutline()), thickness = 1, radius = radius(12, 12, 12, 12))
        },
        tiles = content
    )
}
