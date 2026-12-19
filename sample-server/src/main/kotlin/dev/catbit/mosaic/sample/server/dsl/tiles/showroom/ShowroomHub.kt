package dev.catbit.mosaic.sample.server.dsl.tiles.showroom

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.FieldUpdate
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial.patch
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimary
import dev.catbit.mosaic.server.builder.color.themeColorOnPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnSecondary
import dev.catbit.mosaic.server.builder.color.themeColorOnSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiary
import dev.catbit.mosaic.server.builder.color.themeColorOnTertiaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.color.themeColorPrimaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSecondary
import dev.catbit.mosaic.server.builder.color.themeColorSecondaryContainer
import dev.catbit.mosaic.server.builder.color.themeColorSurface
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerLow
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.color.themeColorTertiary
import dev.catbit.mosaic.server.builder.color.themeColorTertiaryContainer
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.navigation.NavigateClearingStack
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignHorizontallyToCenter
import dev.catbit.mosaic.server.builder.placement.alignToCenter
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.style.circleShape
import dev.catbit.mosaic.server.builder.style.themeShape
import dev.catbit.mosaic.server.builder.style.themeShapeExtraLarge
import dev.catbit.mosaic.server.builder.style.themeShapeExtraExtraLarge
import dev.catbit.mosaic.server.builder.text.boldFontWeight
import dev.catbit.mosaic.server.builder.text.ellipsisTextOverflow
import dev.catbit.mosaic.server.builder.text.semiBoldFontWeight
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.builders.grouping.AdaptiveVisibility
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Box
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlexBox
import dev.catbit.mosaic.server.builder.tile.builders.grouping.FlowRow
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexAlignItemsStretch
import dev.catbit.mosaic.server.builder.tile.builders.grouping.flexWrap
import dev.catbit.mosaic.server.builder.tile.builders.buttons.Button
import dev.catbit.mosaic.server.builder.tile.builders.buttons.elevatedButton
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleFromMedium
import dev.catbit.mosaic.server.builder.tile.builders.grouping.widthVisibleUntilMedium
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodyLarge
import dev.catbit.mosaic.server.builder.typography.typographyBodyMedium
import dev.catbit.mosaic.server.builder.typography.typographyDisplayLarge
import dev.catbit.mosaic.server.builder.typography.typographyDisplaySmall
import dev.catbit.mosaic.server.builder.typography.typographyHeadlineMedium
import dev.catbit.mosaic.server.builder.typography.typographyHeadlineSmall
import dev.catbit.mosaic.server.builder.typography.typographyLabelLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleLarge
import dev.catbit.mosaic.server.builder.typography.typographyTitleMedium

const val SHOWROOM_HUB_MAX_WIDTH = 1400
private const val FILLERS = 3
private val hubBasis = ThreadLocal.withInitial { 280 }

enum class HubTone(
    val container: ColorSchema.Theme.Color,
    val onContainer: ColorSchema.Theme.Color,
    val accent: ColorSchema.Theme.Color,
    val onAccent: ColorSchema.Theme.Color,
) {
    PRIMARY(themeColorPrimaryContainer(), themeColorOnPrimaryContainer(), themeColorPrimary(), themeColorOnPrimary()),
    SECONDARY(themeColorSecondaryContainer(), themeColorOnSecondaryContainer(), themeColorSecondary(), themeColorOnSecondary()),
    TERTIARY(themeColorTertiaryContainer(), themeColorOnTertiaryContainer(), themeColorTertiary(), themeColorOnTertiary());

    companion object {
        fun cycle(index: Int) = entries[index % entries.size]
    }
}

fun TileSchemaBuilderScope.ShowroomHubScaffold(id: String, content: TileSchemaBuilderScope.() -> Unit) {
    Column(
        id = id,
        style = {
            size(width = fillHorizontally(), height = fillVertically())
            windowInsets(windowInsetsSystemBars())
            background(color(themeColorSurface()))
        },
        alignment = alignHorizontallyToCenter(),
        scrollable = true
    ) {
        Column(
            style = {
                size(width = fillHorizontally(max = SHOWROOM_HUB_MAX_WIDTH), height = wrapVertically())
                padding(horizontal = 20, top = 8, bottom = 56)
            },
            arrangement = arrangeVerticallySpacedBy(40),
            tiles = content
        )
    }
}

private fun TileSchemaBuilderScope.heroTexts(
    eyebrow: String,
    iconName: String,
    title: String,
    text: String,
    ctaLabel: String?,
    ctaEntry: String?,
    expanded: Boolean,
) {
    Row(
        style = {
            clip(circleShape())
            background(color(themeColorTertiaryContainer()))
            padding(horizontal = 14, vertical = 8)
        },
        arrangement = arrangeHorizontallySpacedBy(8),
        alignment = alignVerticallyToCenter()
    ) {
        Icon(icon = icon(name = iconName, size = 18, color = color(themeColorOnTertiaryContainer())))
        SimpleText(text = eyebrow, typography = typographyLabelLarge(), fontWeight = boldFontWeight(), color = color(themeColorOnTertiaryContainer()))
    }
    SimpleText(
        text = title,
        typography = if (expanded) typographyDisplayLarge() else typographyDisplaySmall(),
        fontWeight = boldFontWeight(),
        color = color(themeColorOnPrimary())
    )
    SimpleText(
        text = text,
        typography = typographyBodyLarge(),
        color = color(themeColorOnPrimary()),
        style = { size(width = fillHorizontally(), height = wrapVertically()) }
    )
    if (ctaLabel != null && ctaEntry != null) {
        Button(
            text = ctaLabel,
            buttonType = elevatedButton(),
            icon = icon(name = "arrow_forward", size = 18),
            iconPosition = dev.catbit.mosaic.server.builder.tile.builders.buttons.iconAtEnd(),
            events = { goToHomeTab(ctaEntry) }
        )
    }
}

fun TileSchemaBuilderScope.ShowroomHubHero(
    eyebrow: String,
    iconName: String,
    title: String,
    text: String,
    ctaLabel: String? = null,
    ctaEntry: String? = null,
) {
    AdaptiveVisibility(
        widthVisibility = widthVisibleUntilMedium(),
        style = { size(width = fillHorizontally(), height = wrapVertically()) }
    ) {
        Column(
            style = {
                size(width = fillHorizontally(), height = wrapVertically())
                clip(themeShape(themeShapeExtraLarge()))
                background(color(themeColorPrimary()))
                padding(horizontal = 20, vertical = 24)
            },
            arrangement = arrangeVerticallySpacedBy(14)
        ) {
            heroTexts(eyebrow, iconName, title, text, ctaLabel, ctaEntry, expanded = false)
        }
    }
    AdaptiveVisibility(
        widthVisibility = widthVisibleFromMedium(),
        style = { size(width = fillHorizontally(), height = wrapVertically()) }
    ) {
        Row(
            style = {
                size(width = fillHorizontally(), height = wrapVertically())
                clip(themeShape(themeShapeExtraExtraLarge()))
                background(color(themeColorPrimary()))
                padding(horizontal = 48, vertical = 48)
            },
            arrangement = arrangeHorizontallySpacedBy(48),
            alignment = alignVerticallyToCenter()
        ) {
            Column(
                style = { size(width = weightHorizontally(1f), height = wrapVertically()) },
                arrangement = arrangeVerticallySpacedBy(20)
            ) {
                heroTexts(eyebrow, iconName, title, text, ctaLabel, ctaEntry, expanded = true)
            }
        }
    }
}

fun TileSchemaBuilderScope.ShowroomHubCards(id: String? = null, basis: Int = 280, fillRow: Boolean = false, content: TileSchemaBuilderScope.() -> Unit) {
    val previous = hubBasis.get()
    hubBasis.set(basis)
    FlexBox(
        id = id ?: dev.catbit.mosaic.core.extensions.randomId(),
        style = { size(width = fillHorizontally(), height = wrapVertically()) },
        wrap = flexWrap(),
        alignItems = flexAlignItemsStretch(),
        columnGap = 16,
        rowGap = 16
    ) {
        content()
        if (!fillRow) repeat(FILLERS) {
            Box(style = { size(width = flexHorizontally(grow = 1f, basis = flexBasisFixed(basis)), height = fixedVertically(0)) })
        }
    }
    hubBasis.set(previous)
}

private fun TileSchemaBuilderScope.badge(iconName: String, tone: HubTone, size: Int = 40) {
    Box(
        alignment = alignToCenter(),
        style = {
            size(width = fixedHorizontally(size), height = fixedVertically(size))
            clip(circleShape())
            background(color(tone.accent))
        }
    ) {
        Icon(icon = icon(name = iconName, size = size / 2, color = color(tone.onAccent)))
    }
}

fun TileSchemaBuilderScope.ShowroomHubCard(
    id: String = dev.catbit.mosaic.core.extensions.randomId(),
    iconName: String,
    title: String,
    text: String,
    tone: HubTone = HubTone.PRIMARY,
    basis: Int = hubBasis.get(),
    textMaxLines: Int? = null,
    searchableTerms: List<String>? = null,
    events: EventSchemaBuilderScope.() -> Unit = {},
) {
    Column(
        id = id,
        searchableTerms = searchableTerms,
        style = {
            size(width = flexHorizontally(grow = 1f, basis = flexBasisFixed(basis), alignSelf = flexAlignSelfStretch()), height = fillVertically())
            clip(themeShape(themeShapeExtraLarge()))
            background(color(tone.container))
            padding(horizontal = 24, vertical = 24)
        },
        arrangement = arrangeVerticallySpacedBy(12),
        events = events
    ) {
        Row(arrangement = arrangeHorizontallySpacedBy(14), alignment = alignVerticallyToCenter()) {
            badge(iconName, tone, 48)
            SimpleText(
                text = title,
                typography = if (title.length > LONG_HUB_TITLE) typographyTitleMedium() else typographyTitleLarge(),
                fontWeight = boldFontWeight(),
                color = color(tone.onContainer),
                maxLines = 2,
                overflow = ellipsisTextOverflow(),
                style = { size(width = weightHorizontally(1f), height = wrapVertically()) }
            )
        }
        SimpleText(
            text = text,
            typography = typographyBodyLarge(),
            color = color(tone.onContainer),
            maxLines = textMaxLines,
            overflow = if (textMaxLines != null) ellipsisTextOverflow() else null,
            style = { size(width = fillHorizontally(), height = wrapVertically()) }
        )
    }
}

fun TileSchemaBuilderScope.ShowroomHubIllustratedCard(
    id: String = dev.catbit.mosaic.core.extensions.randomId(),
    iconName: String,
    title: String,
    text: String,
    tone: HubTone,
    basis: Int = hubBasis.get(),
    searchableTerms: List<String>? = null,
    events: EventSchemaBuilderScope.() -> Unit = {},
) {
    Column(
        id = id,
        searchableTerms = searchableTerms,
        style = {
            size(width = flexHorizontally(grow = 1f, basis = flexBasisFixed(basis), alignSelf = flexAlignSelfStretch()), height = wrapVertically())
            clip(themeShape(themeShapeExtraLarge()))
            background(color(themeColorSurfaceContainerLow()))
        },
        events = events
    ) {
        Box(
            alignment = alignToCenter(),
            style = {
                size(width = fillHorizontally(), height = fixedVertically(132))
                background(color(tone.container))
            }
        ) {
            Box(
                alignment = alignToCenter(),
                style = {
                    size(width = fixedHorizontally(72), height = fixedVertically(72))
                    clip(themeShape(themeShapeExtraLarge()))
                    background(color(tone.accent))
                }
            ) {
                Icon(icon = icon(name = iconName, size = 36, color = color(tone.onAccent)))
            }
        }
        Column(
            style = { size(width = fillHorizontally(), height = fixedVertically(128)); padding(horizontal = 20, vertical = 16) },
            arrangement = arrangeVerticallySpacedBy(8)
        ) {
            SimpleText(
                text = title,
                typography = typographyTitleMedium(),
                fontWeight = boldFontWeight(),
                maxLines = 1,
                overflow = ellipsisTextOverflow(),
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            )
            SimpleText(
                text = text,
                typography = typographyBodyMedium(),
                color = color(themeColorOnSurfaceVariant()),
                maxLines = 3,
                overflow = ellipsisTextOverflow(),
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            )
        }
    }
}

fun EventSchemaBuilderScope.goToHomeTab(entryId: String) {
    NavigateClearingStack(trigger = EventTriggers.onClick(), navigatorId = "home", destination = entryId)
    patch(EventTriggers.onClick(), FieldUpdate("home_adaptive_navigation", "selectedEntryId", entryId))
}

fun TileSchemaBuilderScope.ShowroomHubTitle(text: String, description: String? = null, iconName: String? = null, tone: HubTone = HubTone.PRIMARY) {
    Column(style = { size(width = fillHorizontally(), height = wrapVertically()) }, arrangement = arrangeVerticallySpacedBy(8)) {
        Row(arrangement = arrangeHorizontallySpacedBy(14), alignment = alignVerticallyToCenter()) {
            if (iconName != null) badge(iconName, tone, size = 48)
            SimpleText(
                text = text,
                typography = typographyHeadlineMedium(),
                fontWeight = boldFontWeight(),
                style = { size(width = weightHorizontally(1f), height = wrapVertically()) }
            )
        }
        description?.let {
            SimpleText(
                text = it,
                typography = typographyBodyLarge(),
                color = color(themeColorOnSurfaceVariant()),
                style = { size(width = fillHorizontally(), height = wrapVertically()) }
            )
        }
    }
}

private const val LONG_HUB_TITLE = 14
