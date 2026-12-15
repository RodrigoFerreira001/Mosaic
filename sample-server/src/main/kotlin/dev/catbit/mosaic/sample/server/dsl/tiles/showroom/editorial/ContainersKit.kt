package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDemoCard
import dev.catbit.mosaic.server.builder.event.builders.scroll.pager.ScrollPager
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.placement.arrangeToCenter
import dev.catbit.mosaic.server.builder.event.builders.scroll.pager.scrollPageToNextPage
import dev.catbit.mosaic.server.builder.event.builders.scroll.pager.scrollPageToPreviousPage
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.outlinedButton
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomSubheading
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToCenter
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.colorPainter
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.image.AsyncImage
import dev.catbit.mosaic.server.builder.tile.builders.image.cropContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.urlImageModel
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.text.centerTextAlign
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyTitleSmall

internal class Contact(val initials: String, val name: String, val role: String)

internal val contacts = listOf(
    Contact("AM", "Ana Martins", "Product designer"),
    Contact("BO", "Bruno Oliveira", "Backend engineer"),
    Contact("CF", "Carla Ferreira", "Engineering manager"),
    Contact("DS", "Diego Santos", "Mobile engineer"),
    Contact("EL", "Elisa Lima", "QA analyst"),
    Contact("FR", "Felipe Ramos", "Data scientist"),
    Contact("GN", "Gabriela Nunes", "UX researcher"),
    Contact("HC", "Henrique Costa", "DevOps engineer"),
)

internal class Place(val photoId: Int, val name: String, val detail: String)

internal val places = listOf(
    Place(10, "Serra da Mantiqueira", "Trail, 12 km"),
    Place(11, "Praia do Rosa", "Beach, 3 km"),
    Place(12, "Lençóis Maranhenses", "Dunes, 25 km"),
    Place(13, "Chapada Diamantina", "Canyon, 18 km"),
    Place(14, "Fernando de Noronha", "Island, 8 km"),
    Place(15, "Bonito", "Rivers, 6 km"),
)

internal fun photoUrl(photoId: Int, width: Int, height: Int) = "https://picsum.photos/id/$photoId/$width/$height"

internal fun TileSchemaBuilderScope.photo(
    photoId: Int,
    width: Int,
    height: Int,
    description: String,
    id: String = randomId(),
    style: StyleSchemaBuilderScope.() -> Unit = {},
    events: EventSchemaBuilderScope.() -> Unit = {},
) {
    AsyncImage(
        id = id,
        model = urlImageModel(photoUrl(photoId, width * 2, height * 2)),
        contentDescription = description,
        contentScale = cropContentScale(),
        placeholder = colorPainter(color(themeColorSurfaceContainerHighest())),
        error = colorPainter(color(themeColorSurfaceContainerHighest())),
        style = style,
        events = events
    )
}

private val avatarTints: List<Pair<ColorSchema, ColorSchema>> = listOf(
    color(themeColorPrimaryContainer()) to color(themeColorOnPrimaryContainer()),
    color(themeColorSecondaryContainer()) to color(themeColorOnSecondaryContainer()),
    color(themeColorTertiaryContainer()) to color(themeColorOnTertiaryContainer()),
)

internal fun TileSchemaBuilderScope.avatar(initials: String, tint: Int, size: Int = 40) {
    val (container, content) = avatarTints[tint % avatarTints.size]
    Box(
        alignment = alignToCenter(),
        style = {
            size(width = fixedHorizontally(size), height = fixedVertically(size))
            background(container)
            clip(circleShape())
        }
    ) {
        SimpleText(text = initials, typography = typographyTitleSmall(), color = content)
    }
}

internal fun TileSchemaBuilderScope.contactRow(contact: Contact, tint: Int, id: String = randomId()) {
    Row(
        id = id,
        searchableTerms = listOf(contact.name, contact.role),
        arrangement = arrangeHorizontallySpacedBy(12),
        alignment = alignVerticallyToCenter(),
        style = { size(width = fillHorizontally(), height = wrapVertically()); padding(horizontal = 4, vertical = 6) }
    ) {
        avatar(contact.initials, tint)
        Column(arrangement = arrangeVerticallySpacedBy(2)) {
            SimpleText(text = contact.name, typography = typographyTitleSmall())
            SimpleText(text = contact.role, typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()))
        }
    }
}

internal fun TileSchemaBuilderScope.centered(content: TileSchemaBuilderScope.() -> Unit) {
    Column(
        alignment = alignHorizontallyToCenter(),
        arrangement = arrangeVerticallySpacedBy(8),
        style = { size(width = fillHorizontally(), height = wrapVertically()) },
        tiles = content
    )
}

internal fun TileSchemaBuilderScope.caption(text: String) {
    SimpleText(text = text, typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant()), textAlign = centerTextAlign())
}

internal fun TileSchemaBuilderScope.ShowroomSubheadingLocal(text: String) {
    ShowroomSubheading(text)
}

internal fun TileSchemaBuilderScope.ShowroomDemoCardLocal(title: String, content: TileSchemaBuilderScope.() -> Unit) {
    ShowroomDemoCard(title = title, content = content)
}

internal fun TileSchemaBuilderScope.captionOverlay(title: String, subtitle: String? = null) {
    Column(
        arrangement = arrangeVerticallySpacedBy(2),
        style = {
            background(color(themeColorSurfaceContainerHighest()), 0.9f)
            clip(roundedCornerShape(12))
            padding(horizontal = 12, vertical = 8)
        }
    ) {
        SimpleText(text = title, typography = typographyTitleSmall())
        subtitle?.let { SimpleText(text = it, typography = typographyBodyMedium(), color = color(themeColorOnSurfaceVariant())) }
    }
}

internal fun TileSchemaBuilderScope.pagerControls(tileId: String) {
    Row(arrangement = arrangeToCenter(), style = { size(width = fillHorizontally(), height = wrapVertically()) }) {
        Row(arrangement = arrangeHorizontallySpacedBy(8)) {
            Button(
                text = "Previous",
                buttonType = outlinedButton(),
                events = { ScrollPager(trigger = EventTriggers.onClick(), tileId = tileId, where = scrollPageToPreviousPage(), smoothly = true) }
            )
            Button(
                text = "Next",
                buttonType = outlinedButton(),
                events = { ScrollPager(trigger = EventTriggers.onClick(), tileId = tileId, where = scrollPageToNextPage(), smoothly = true) }
            )
        }
    }
}
